package com.careful.hyperfvm.compose.data.itemQuery

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URI

/**
 * 礼包描述名称纠正表 `card_desc_fix`：给 `card_desc.xml` 里写错的礼包道具名兜底。
 *
 * card_desc 的礼包清单是策划手写的，偶尔和道具表里的实际名字对不上
 * （如「9周年幸运扇」实为「9周年幸运草扇」、「青涩柿子」实为「青涩柿柿」），
 * 按名字反查不到道具，礼包小卡就没有图标。这张表人工维护在 Gitee 仓库根目录
 * （与合服表、数据包版本文件同一个 hyper-fvm-updater 仓库），改完提交即生效，
 * 不用发版也不用重打数据包。
 *
 * 表有三个来源：云端表（每次进程首次用到时拉一次）、上次成功拉取的本地副本、
 * 随包内置表（只读兜底）。云端拉取失败就依次退回本地副本、内置表；云端成功时顺带刷新本地副本。
 *
 * 格式是简单的纯文本，每行一条「礼包里的写法 = 道具表里的正确名字」：
 * ```
 * # 以 # 开头的是注释，空行忽略
 * 9周年幸运扇 = 9周年幸运草扇
 * 青涩柿子 = 青涩柿柿
 * ```
 * 等号半角全角都认，两侧空格自动去掉；左边的名字只写道具名本身即可——解析时
 * 先剥掉「0星」等级前缀与「（30天，绑定）」这类后缀再查表；右边的名字必须是道具表里的完整名称，
 * 找不到的条目会被忽略。卡片上展示的名字也会换成右边的正确名字，等级前缀、期限括号原样保留，
 * 星级仍按原文提取进 [BagEntry.starLevel] 给礼包小卡叠星级角标。
 */
internal object CardDescFix {

    /** 纠正表地址；与 [com.careful.hyperfvm.compose.data.datapack.DataPackRepository] 用同一个仓库。 */
    private const val Url =
        "https://raw.giteeusercontent.com/phantom-careful/hyper-fvm-updater/raw/main/card_desc_fix"

    /** 主域名被 CDN 拦截时退到这里。 */
    private const val UrlFallback =
        "https://gitee.com/phantom-careful/hyper-fvm-updater/raw/main/card_desc_fix"

    /** 云端表的本地副本；只存最近一次成功拉下来的正文。 */
    private const val CacheName = "card_desc_fix"

    private const val ConnectTimeoutMs = 5_000
    private const val ReadTimeoutMs = 8_000

    private const val UserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"

    /** 内置表：随包编译的只读兜底，内容与 `tool/card_desc_fix` 一致。 */
    private val BuiltinText = """
        # 礼包描述名称纠正表（card_desc_fix）
        #
        # card_desc 里的礼包清单是手写的，偶尔把道具名字写错，按名字反查不到图标：
        # 这里按「礼包里的写法 = 道具表里的正确名字」逐行登记，解析时作为兜底；
        # 左边只写道具名本身即可（「0星」等级前缀、「（30天，绑定）」这类后缀会自动剥掉），
        # 右边的名字必须和道具表里的 name 完全一致。
        # 以 # 开头的是注释，空行忽略，等号半角全角都认。
        #
        # 本文件放在 Gitee 仓库 hyper-fvm-updater 根目录（与 merged_servers_table.json 同级），
        # 改完提交即可生效；App 内置表也保留了一份相同内容的只读兜底。
        9周年幸运扇 = 9周年幸运草扇
        青涩柿子 = 青涩柿柿
    """.trimIndent()

    /** 解析好的纠正表：[aliases] 是「错误名 → 正确名字」，[stamp] 是正文指纹，参与解析缓存的来源标记。 */
    class Table(val aliases: Map<String, String>, val stamp: String)

    private val mutex = Mutex()

    @Volatile
    private var memo: Table? = null

    /**
     * 取一份纠正表：同一进程只拉一次云端（启动预热或首次查询时），
     * 失败依次退回本地副本、内置表，避免离线时每次查询都去等网络超时。
     */
    suspend fun load(env: AppEnv): Table {
        memo?.let { return it }
        return mutex.withLock {
            memo ?: withContext(Dispatchers.IO) { resolve(env) }.also { memo = it }
        }
    }

    /** 云端 → 本地副本 → 内置表的兜底顺序；云端拉取成功时把正文写回本地副本。 */
    private fun resolve(env: AppEnv): Table {
        val remoteText = fetchRemote()
        if (remoteText != null) {
            writeCache(env, remoteText)
            return tableOf(remoteText)
        }
        val cachedText = readCache(env)
        if (cachedText != null) return tableOf(cachedText)
        return tableOf(BuiltinText)
    }

    private fun tableOf(text: String): Table =
        Table(parse(text), "${text.length}:${Integer.toHexString(text.hashCode())}")

    /**
     * 解析纠正表正文：每行「错误名=正确名」，`#` 注释、空行与没有等号的行忽略。
     * 同一错误名多行时以最后一行为准；等号右边为空的行当作没写。
     */
    private fun parse(text: String): Map<String, String> {
        val result = LinkedHashMap<String, String>()
        for (rawLine in text.lineSequence()) {
            val line = rawLine.removePrefix("\uFEFF").trim()
            if (line.isEmpty() || line.startsWith('#')) continue
            val separator = line.indexOfFirst { it == '=' || it == '＝' }
            if (separator <= 0) continue
            val wrong = line.substring(0, separator).trim()
            val right = line.substring(separator + 1).trim()
            if (wrong.isEmpty() || right.isEmpty()) continue
            result[wrong] = right
        }
        return result
    }

    private fun fetchRemote(): String? {
        for (url in listOf(Url, UrlFallback)) {
            try {
                return downloadText(withCacheBuster(url))
            } catch (_: Exception) {
                // 换下一个域名；两个都失败就走本地副本 / 内置表。
            }
        }
        return null
    }

    /** raw.giteeusercontent 与 gitee.com/raw 都有 CDN 缓存，带时间戳才拿到刚提交的表。 */
    private fun withCacheBuster(url: String): String {
        val separator = if (url.contains('?')) '&' else '?'
        return "$url${separator}t=${System.currentTimeMillis()}"
    }

    private fun downloadText(url: String): String {
        val connection = URI.create(url).toURL().openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = "GET"
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", UserAgent)
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun cacheFile(env: AppEnv): File = File(env.filesDir, CacheName)

    private fun readCache(env: AppEnv): String? = runCatching {
        cacheFile(env).takeIf { it.isFile }?.readText()
    }.getOrNull()

    private fun writeCache(env: AppEnv, text: String) {
        if (readCache(env) == text) return
        runCatching { cacheFile(env).writeText(text) }
    }
}
