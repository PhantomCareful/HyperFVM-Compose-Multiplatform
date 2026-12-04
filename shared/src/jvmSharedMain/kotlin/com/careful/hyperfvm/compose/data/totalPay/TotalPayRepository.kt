package com.careful.hyperfvm.compose.data.totalPay

import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * 「累计充值」的数据源：游戏配置里的 `pay_award.xml`。
 *
 * 与假期特惠不同，这份配置是独立的 25 KB XML，可以直接按文件名请求，不必绕道下载
 * 并解密 1.6 MB 的配置包。真正要的只有 `<total_pay>` 这一块：每个 `<award>` 是
 * 一档，`amount` 是累计充值多少点券，`<element>` 是奖品（`id` / `count` / `level`，
 * 绑定与有效期与累充无关，直接忽略）。
 *
 * 取数顺序：内存 → 新鲜磁盘缓存（`cache/pay_award.xml`，[CacheMaxAgeMs] 内视为
 * 新鲜）→ 在线拉取 → 旧磁盘缓存；只有连缓存都没有时才返回失败。
 * 目录页的刷新按钮走 [refresh]，无条件下载一次（文件小，不必先探版本）。
 */
object TotalPayRepository {

    /** 配置地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/pay_award.xml"

    /** 磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "pay_award.xml"

    /** 与缓存配套的元信息文件：记下服务端给的更新时间，重启后摘要才能还原它。 */
    private const val MetaName = "pay_award.xml.meta"

    /** 磁盘缓存的保鲜期：累充档位很少变，3 小时内重复打开不必再联网。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取累计充值配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<TotalPayState.Ready?>(null)

    /** 当前手里的配置：页面与目录页都读这一份，刷新成功后一起换新。 */
    val state: StateFlow<TotalPayState.Ready?> = _state.asStateFlow()

    fun cached(): TotalPayState.Ready? = _state.value

    /**
     * 首次取数：内存（未过期）→ 新鲜磁盘缓存 → 在线拉取 → 旧磁盘缓存。
     *
     * 只有连磁盘缓存都没有时才返回 [TotalPayState.Failed]。
     */
    suspend fun load(env: AppEnv): TotalPayState = withContext(Dispatchers.IO) {
        val memory = _state.value
        if (memory != null && !memory.expired()) return@withContext memory
        val disk = readDisk(env)
        if (disk != null && !disk.expired()) {
            _state.value = disk
            return@withContext disk
        }
        val online = fetch(env)
        when {
            online != null -> {
                _state.value = online
                online
            }

            // 联网失败：手里那份旧数据继续用，只是不再新鲜。
            memory != null -> memory
            disk != null -> {
                _state.value = disk
                disk
            }

            else -> TotalPayState.Failed(FailureMessage)
        }
    }

    /** 主动刷新：无条件下载并解析；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): TotalPayState = withContext(Dispatchers.IO) {
        val online = fetch(env)
        if (online != null) {
            _state.value = online
            online
        } else {
            _state.value ?: readDisk(env)?.also { _state.value = it } ?: TotalPayState.Failed(FailureMessage)
        }
    }

    /** 缓存是否过了保鲜期；[TotalPayState.Ready.config] 的时间戳是秒级。 */
    private fun TotalPayState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /** 下载 → 解析 → 写盘；任何一步失败返回 null（不写盘，旧缓存原样保留）。 */
    private fun fetch(env: AppEnv): TotalPayState.Ready? {
        val downloaded = download() ?: return null
        val tiers = parse(downloaded.body) ?: return null
        val fetchedAt = System.currentTimeMillis() / 1000L
        val updatedAt = parseHttpDateSeconds(downloaded.lastModified) ?: fetchedAt
        if (!writeFileAtomically(cacheFile(env), downloaded.body)) return null
        // 服务端更新时间另存一份：缓存文件的修改时间只表示「什么时候取到」，
        // 重启后靠它才能还原「更新于 …」，而不是拿本机时间冒充服务器时间。
        writeMeta(env, updatedAt)
        return TotalPayState.Ready(
            TotalPayConfig(
                tiers = tiers,
                fetchedAtEpochSecond = fetchedAt,
                updatedAtEpochSecond = updatedAt,
            ),
        )
    }

    /**
     * 解析 `<total_pay>`：只取它的直接子节点 `<award>`，按 `level` 升序。
     *
     * 单档缺 `level` / `amount`，或档位里一个奖品都解析不出来时，只丢那一档，
     * 不连累整份配置；整块缺失或一档都没有时返回 null。
     */
    internal fun parse(xml: String): List<TotalPayTier>? {
        val document = XmlDom.parse(xml.removePrefix("\uFEFF")) ?: return null
        val totalPay = XmlDom.elements(document, "total_pay").firstOrNull() ?: return null
        val tiers = totalPay.childElements("award")
            .mapNotNull(::parseAward)
            .sortedBy { it.level }
        return tiers.takeIf { it.isNotEmpty() }
    }

    private fun parseAward(element: Element): TotalPayTier? {
        val level = XmlDom.attr(element, "level")?.toIntOrNull() ?: return null
        val amount = XmlDom.attr(element, "amount")?.toIntOrNull() ?: return null
        val items = element.childElements("element").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return TotalPayTier(level = level, amount = amount, items = items)
    }

    /**
     * 解析一个 `<element>`：`id` 是道具图片 id，`count` 是数量。
     *
     * 等级在累充配置里的默认值是 1（多数条目直接写 0），只有大于 1 才是真的高等级，
     * 展示时补「（X级）」；这里把 0 / 1 统一归成 0，复用 [RechargeItem] 的
     * `nameSuffix` 口径。`time` 全是 -1、`isBind` 与累充无关，直接忽略。
     */
    private fun parseItem(element: Element): RechargeItem? {
        val itemId = itemIdOf(XmlDom.attr(element, "id")) ?: return null
        val level = XmlDom.attr(element, "level")?.toIntOrNull() ?: 1
        return RechargeItem(
            itemId = itemId,
            level = level.takeIf { it > 1 } ?: 0,
            num = XmlDom.attr(element, "count")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
        )
    }

    /** 配置里的 id（`0x14801010`）统一成数据包与图床用的 `x14801010`。 */
    private fun itemIdOf(raw: String?): String? {
        val id = raw?.trim()?.lowercase() ?: return null
        if (id.isEmpty()) return null
        if (id.startsWith('x')) return id
        val hex = id.removePrefix("0x")
        return if (hex.isEmpty()) null else "x$hex"
    }

    /** 按标签名取直接子元素，顺序与配置一致。 */
    private fun Element.childElements(tag: String): List<Element> {
        val nodes = childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
    }

    private fun cacheFile(env: AppEnv): File = File(env.cacheDir, CacheName)

    private fun metaFile(env: AppEnv): File = File(env.cacheDir, MetaName)

    /** 读磁盘缓存；文件缺失或解析不出任何档位都当作没有缓存。 */
    private fun readDisk(env: AppEnv): TotalPayState.Ready? {
        val file = cacheFile(env)
        val body = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val tiers = parse(body) ?: return null
        // 缓存文件的修改时间就是上次成功拉取并写盘的时刻。
        val fetchedAt = file.lastModified() / 1000L
        val updatedAt = readMeta(env)
        return TotalPayState.Ready(
            TotalPayConfig(
                tiers = tiers,
                // 没有元信息的旧缓存不知道服务端更新时间，当作不新鲜，
                // 让下一次加载顺手补上；联网失败时它仍然能兜底展示。
                fetchedAtEpochSecond = if (updatedAt != null) fetchedAt else 0L,
                updatedAtEpochSecond = updatedAt ?: fetchedAt,
            ),
        )
    }

    /** 记下配置在服务器上的更新时间；写失败不影响正文缓存，读回时退回写盘时间。 */
    private fun writeMeta(env: AppEnv, updatedAtEpochSecond: Long) {
        writeFileAtomically(metaFile(env), "updatedAt=$updatedAtEpochSecond\n")
    }

    /** 读回服务端的更新时间（秒）；文件缺失或内容不认时返回 null。 */
    private fun readMeta(env: AppEnv): Long? {
        val body = runCatching { metaFile(env).readText() }.getOrNull() ?: return null
        return body.lineSequence()
            .firstOrNull { it.startsWith("updatedAt=") }
            ?.substringAfter('=')
            ?.toLongOrNull()
            ?.takeIf { it > 0L }
    }

    /** 原子写文件：先写临时文件再改名，写一半被杀掉不会留下半个文件。 */
    private fun writeFileAtomically(target: File, body: String): Boolean {
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            temp.writeText(body)
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
        return written
    }

    /**
     * 下载配置正文。URL 带随机数破 CDN 缓存——那份缓存把 `max-age` 设成了十年，
     * 不带随机数会一直命旧配置。
     */
    private fun download(): Downloaded? = try {
        val connection = URI.create("$ConfigUrl?${Random.nextInt(1, 1_000_000_000)}")
            .toURL()
            .openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "*/*")
            // CDN 只放行普通浏览器的 UA。
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            if (connection.responseCode in 200..299) {
                Downloaded(
                    body = connection.inputStream.use { it.readBytes() }.toString(Charsets.UTF_8),
                    lastModified = connection.getHeaderField("Last-Modified"),
                )
            } else {
                null
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }

    /** 一次下载的结果：正文与响应头里的版本标记。 */
    private class Downloaded(val body: String, val lastModified: String?)

    /** 响应头 `Last-Modified`（RFC 1123）→ 秒级时间戳；格式不认时返回 null。 */
    private fun parseHttpDateSeconds(value: String?): Long? {
        val text = value?.takeIf { it.isNotBlank() } ?: return null
        return runCatching {
            ZonedDateTime.parse(text, DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond()
        }.getOrNull()
    }
}
