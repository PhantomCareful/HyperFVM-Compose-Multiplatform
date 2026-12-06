package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URI

/**
 * 合服表：哪些区服共用同一份榜单数据。
 *
 * 合服的区服是同一批玩家（如 4399 的 2~6 服、129~192 服），榜单内容基本相同，但同组内
 * 各服的数值、个别名次会实时抖动，靠内容比对无法稳定识别——之前按「逐条完全一致」识别，
 * 只要组里有一个服抓取失败，整组就会被拆成两段（2~3 与 5~6）。所以改成人工维护一张表：
 * 抓取时每组只请求代表区服（最小区服号），其余成员直接沿用这一份数据。
 *
 * 表有三个来源，按 `version` 取最新的一份：
 * - 内置表：随包编译，只读兜底，任何时候都不会被覆盖；
 * - 本地表：上次从云端拉到的新表，存在 files 目录；
 * - 云端表：Gitee 仓库根目录，改完提交即生效，不用发版也不用重打数据包。
 *
 * 每次抓榜都会拉一次云端表比对版本；云端表更新时用它抓取并覆盖本地表，
 * 拉取失败则依次退回本地表、内置表。
 *
 * 格式（`version` 是「日期 + 当日序号」，如 2026113001 表示 2026-11-30 的第 1 版；
 * 区间写 `a-b`，组与组不重叠，表里没有出现的区服就是独立服）：
 * ```
 * { "version": 2026120601, "platforms": { "hl4399": ["2-6", "129-192"], "qqZone": ["1-8"], "7k7k": ["1-21"] } }
 * ```
 *
 * 生成与核对用 `tool/scan_merged_servers.py`（按相邻区服的角色重合度切组）。
 */
object HonorMergedServers {

    /** 合服表地址；与 [com.careful.hyperfvm.compose.data.datapack.DataPackRepository] 用同一个仓库。 */
    const val Url =
        "https://raw.giteeusercontent.com/phantom-careful/hyper-fvm-updater/raw/main/merged_servers_table.json"

    /** 主域名被 CDN 拦截时退到这里。 */
    private const val UrlFallback =
        "https://gitee.com/phantom-careful/hyper-fvm-updater/raw/main/merged_servers_table.json"

    /** 云端表的本地副本；只存比内置表新的那一份。 */
    private const val CacheName = "merged_servers_table.json"

    private const val ConnectTimeoutMs = 5_000
    private const val ReadTimeoutMs = 8_000

    /** 区服号上限：表里写错一个超大数字时不至于把区间展开撑爆内存（4399 探测兜底是 16384）。 */
    private const val MaxServerNumber = 16_384

    private const val UserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"

    /**
     * 取一份合服表用于抓取：内置、本地、云端三者取 `version` 最大的那份。
     *
     * 云端表更新时顺带覆盖本地表；内置表是只读兜底，不会被写入或修改。
     * 拉取失败就退回本地表，本地也没有就用内置表。
     */
    suspend fun load(env: AppEnv): List<MergedServerGroup> = withContext(Dispatchers.IO) {
        val builtin = parse(BuiltinJson)
        val cached = parse(readCache(env))
        val remoteText = fetchRemote()
        val remote = remoteText?.let(::parse)
        val best = listOfNotNull(builtin, cached, remote).maxByOrNull { it.version }
        if (remoteText != null && remote != null && best === remote && remote.version > (cached?.version ?: 0L)) {
            writeCache(env, remoteText)
        }
        best?.groups.orEmpty()
    }

    private fun fetchRemote(): String? {
        for (url in listOf(Url, UrlFallback)) {
            try {
                return downloadText(withCacheBuster(url))
            } catch (_: Exception) {
                // 换下一个域名；两个都失败就走本地表 / 内置表。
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
        runCatching { cacheFile(env).writeText(text) }
    }

    /**
     * 解析合服表；不是合法 JSON 或没有 `platforms` 时返回 null。
     *
     * 没有 `version` 的老格式按 0 处理，永远不会盖过带版本号的表。
     * 跨组重复的区服号只算先出现的那一组；展开后不足两个成员的「组」直接丢掉。
     */
    private fun parse(text: String?): Table? {
        if (text.isNullOrBlank()) return null
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return null
        val platforms = root.optJSONObject("platforms") ?: return null
        val groups = ArrayList<MergedServerGroup>()
        HonorPlatform.entries.forEach { platform ->
            val ranges = platforms.optJSONArray(platform.id) ?: return@forEach
            val taken = HashSet<Int>()
            for (index in 0 until ranges.length()) {
                val servers = parseServerRange(ranges.optString(index)).filter { taken.add(it) }
                if (servers.size > 1) groups += MergedServerGroup(platform = platform, servers = servers)
            }
        }
        return Table(version = root.optLong("version", 0L), groups = groups)
    }

    /** `2-6` / `2~6` / `2` 展开成升序区服号；写法非法时返回空列表，不让一条坏配置拖垮整张表。 */
    private fun parseServerRange(text: String): List<Int> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()
        val separator = when {
            '-' in trimmed -> '-'
            '~' in trimmed -> '~'
            else -> return listOfNotNull(trimmed.toIntOrNull()?.takeIf { it in 1..MaxServerNumber })
        }
        val parts = trimmed.split(separator)
        if (parts.size != 2) return emptyList()
        val start = parts[0].trim().toIntOrNull() ?: return emptyList()
        val end = parts[1].trim().toIntOrNull() ?: return emptyList()
        if (start < 1 || end < start || end > MaxServerNumber) return emptyList()
        return (start..end).toList()
    }

    /** 一张解析好的合服表：版本代号 + 分组。 */
    private class Table(val version: Long, val groups: List<MergedServerGroup>)

    /** 内置表：随包编译的只读兜底，内容与 `tool/merged_servers_table.json` 一致；发版前与云端表对齐版本号。 */
    private val BuiltinJson = """
        {
         "version": 2026120601,
         "platforms": {
          "hl4399": [
           "2-6", "7-10", "11-14", "15-18", "19-22", "23-26", "27-30",
           "31-38", "39-46", "47-54", "55-58", "59-66", "67-74", "75-82",
           "83-90", "91-98", "99-114", "115-128", "129-192", "193-208",
           "209-256", "257-268", "269-326", "327-356", "357-384", "385-404",
           "405-420", "421-447", "448-463", "464-479", "480-512", "513-528",
           "529-560", "561-592", "593-608", "609-624", "625-640", "641-688",
           "689-704", "705-720", "721-736", "737-752", "753-768", "769-784",
           "785-800", "801-816"
          ],
          "qqZone": ["1-8", "9-12", "13-26"],
          "t3366": ["1-3", "4-5"],
          "qqGame": ["6-8"],
          "7k7k": ["1-21"]
         }
        }
    """.trimIndent()
}
