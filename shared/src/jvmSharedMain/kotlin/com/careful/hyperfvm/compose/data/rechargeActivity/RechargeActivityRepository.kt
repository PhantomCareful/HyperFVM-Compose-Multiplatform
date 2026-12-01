package com.careful.hyperfvm.compose.data.rechargeActivity

import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.zip.ZipInputStream
import kotlin.random.Random

/**
 * 「假期特惠 · 周氪」的数据源。
 *
 * 游戏的 `rechargeActivity.xml` 没有独立文件（单独请求会被 CDN 403），只能整包下载
 * `config/config.data`（约 1.6 MB 的加密 zip）解密后取出——累计充值、单笔特惠、
 * 兑换清单三个版块都在这一个 XML 里，后续两页可以直接复用这份缓存。
 *
 * 取数顺序：
 * 1. 内存缓存（同一次运行内只解析一次）；
 * 2. 磁盘缓存（`cache/recharge_activity.xml`，[CacheMaxAgeMs] 内视为新鲜，不再联网）；
 * 3. 在线拉取：下载 → 解密 → 解 zip → 解析 → 写磁盘缓存，任何一步失败就回退磁盘缓存
 *    并把 [RechargeActivityState.Ready.stale] 置为 true。
 *
 * 配置里同时存着历史上各期，[currentPeriod] 按当前时间挑出正在进行的那一期：
 * 两期之间的空档取最近开过的一期，全都还没开始则取最早的一期。
 *
 * 周氪与单笔特惠同源：一次下载同时带回两套活动，任意一页刷新成功，另一页拿到的
 * 也是同一份新数据；[state] 把结果共享给所有正在显示的页面，不必各拉各的。
 */
object RechargeActivityRepository {

    /** 配置包地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/config.data"

    /** 配置包里的目标条目（zip 内为平铺结构）。 */
    private const val ZipEntryName = "rechargeActivity.xml"

    /** 累计充值（周氪）那套活动的标签名。 */
    private const val WeeklyTag = "HolidayRechargeActivity"

    /**
     * 单笔充值（单笔特惠）那套活动的标签名。
     *
     * 游戏自己把这个标签拼成了 `HoliSingle...`（写错的 Holi），按原样匹配。
     */
    private const val SingleTag = "HoliSingleRechargeActivity"

    /** 磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "recharge_activity.xml"

    /** 磁盘缓存的保鲜期：配置一周换一次，3 小时内重复打开不必再下 1.6 MB。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取假期特惠配置失败，请检查网络后重试"

    private const val SecondsPerDay = 86_400L

    /**
     * 上一次取到的结果，周氪与单笔特惠共用一份。
     *
     * 一次下载就同时带回两套活动，所以任一页刷新成功都会推到这里；正在显示的
     * 另一页通过 [state] 跟着换数据，不会出现一页新一页旧。
     */
    private val _state = MutableStateFlow<RechargeActivityState.Ready?>(null)

    val state: StateFlow<RechargeActivityState.Ready?> = _state.asStateFlow()

    fun cached(): RechargeActivityState.Ready? = _state.value

    /**
     * 首次取数：内存 → 新鲜磁盘缓存 → 在线拉取 → 旧磁盘缓存。
     *
     * 只有连磁盘缓存都没有时才返回 [RechargeActivityState.Failed]。
     */
    suspend fun load(env: AppEnv): RechargeActivityState {
        _state.value?.let { return it }
        return withContext(Dispatchers.IO) {
            _state.value ?: run {
                val disk = readDisk(env)
                if (disk != null && !disk.stale) {
                    _state.value = disk
                    return@run disk
                }
                val online = fetch(env)
                when {
                    online != null -> {
                        _state.value = online
                        online
                    }

                    disk != null -> {
                        _state.value = disk
                        disk
                    }

                    else -> RechargeActivityState.Failed(FailureMessage)
                }
            }
        }
    }

    /**
     * 下拉刷新：无条件重新拉取，一次带回周氪与单笔两套活动；
     * 失败时保留已有数据（内存或磁盘），不把界面清空。
     */
    suspend fun refresh(env: AppEnv): RechargeActivityState = withContext(Dispatchers.IO) {
        val online = fetch(env)
        if (online != null) {
            _state.value = online
            return@withContext online
        }
        _state.value ?: readDisk(env)?.also { _state.value = it } ?: RechargeActivityState.Failed(FailureMessage)
    }

    /** 下载 → 解密 → 解包 → 解析 → 写缓存；任何一步失败返回 null。 */
    private fun fetch(env: AppEnv): RechargeActivityState.Ready? {
        val packageBytes = download() ?: return null
        val plain = RechargeActivityCipher.decrypt(packageBytes) ?: return null
        val xml = unzip(plain) ?: return null
        val activities = pick(parse(xml) ?: return null) ?: return null
        writeDisk(env, xml)
        return RechargeActivityState.Ready(activities, stale = false)
    }

    private fun download(): ByteArray? = try {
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
            if (connection.responseCode !in 200..299) {
                null
            } else {
                connection.inputStream.use { it.readBytes() }
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }

    /** 从解密后的 zip 里取出 [ZipEntryName]（兼容被放进子目录的情况）。 */
    private fun unzip(packageBytes: ByteArray): String? = runCatching {
        ZipInputStream(ByteArrayInputStream(packageBytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (entry.name.substringAfterLast('/') == ZipEntryName) {
                    return@use zip.readBytes().toString(Charsets.UTF_8)
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
            null
        }
    }.getOrNull()

    /**
     * 解析两套活动的全部期数；一份都解不出来时返回 null。
     *
     * 单期里个别档位或道具缺字段只丢那一项，不连累整期。
     */
    internal fun parse(xml: String): ParsedActivities? {
        val document = XmlDom.parse(xml) ?: return null
        val weekly = XmlDom.elements(document, WeeklyTag)
            .mapNotNull(::parsePeriod)
        val single = XmlDom.elements(document, SingleTag)
            .mapNotNull(::parsePeriod)
        return ParsedActivities(weekly = weekly, single = single)
            .takeIf { weekly.isNotEmpty() || single.isNotEmpty() }
    }

    /**
     * 从全部历史里挑出本页要展示的两套本期活动。
     *
     * 周氪那套一期都没有时算配置不可用（返回 null）；单笔那套允许缺失，对应页面会提示。
     */
    private fun pick(parsed: ParsedActivities): RechargeActivitySet? {
        val weekly = currentPeriod(parsed.weekly) ?: return null
        return RechargeActivitySet(weekly = weekly, single = currentPeriod(parsed.single))
    }

    private fun parsePeriod(element: Element): RechargeActivity? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val start = XmlDom.attr(element, "startTime")?.toLongOrNull() ?: return null
        val end = XmlDom.attr(element, "endTime")?.toLongOrNull() ?: return null
        val tiers = element.childElements("item").mapNotNull(::parseTier)
        if (tiers.isEmpty()) return null
        return RechargeActivity(
            id = id,
            startEpochSecond = start,
            endEpochSecond = end,
            tiers = tiers,
            // 属性名是游戏自己拼错的 acticityDesc，按原样取；
            // 里面用 `|` 分句，逐句换行在 [RechargeActivity.descriptionText] 里做。
            description = XmlDom.attr(element, "acticityDesc")?.trim()?.takeIf { it.isNotEmpty() },
        )
    }

    private fun parseTier(element: Element): RechargeTier? {
        val point = XmlDom.attr(element, "rechargePoint")?.toIntOrNull() ?: return null
        val items = element.childElements("element").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return RechargeTier(
            posId = XmlDom.attr(element, "posID")?.toIntOrNull() ?: 0,
            rechargePoint = point,
            items = items,
        )
    }

    private fun parseItem(element: Element): RechargeItem? {
        val itemId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return null
        // time 是有效期（秒），-1 表示没有；向上取整成天数，2592000 → 30 天。
        val seconds = XmlDom.attr(element, "time")?.toLongOrNull() ?: -1L
        return RechargeItem(
            itemId = itemId,
            level = XmlDom.attr(element, "level")?.toIntOrNull() ?: 0,
            num = XmlDom.attr(element, "num")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            days = if (seconds < 0) null else ((seconds + SecondsPerDay - 1) / SecondsPerDay).toInt(),
            bound = XmlDom.attr(element, "isBind") == "1",
            sex = XmlDom.attr(element, "sex")?.toIntOrNull() ?: 0,
        )
    }

    /** 配置里的 itemID（`0x13b12630`）统一成数据包与图床用的 `x13b12630`。 */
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

    /**
     * 挑出当前这一期：取开始时间不晚于现在的最晚一期；一期都没开始时取最早的一期。
     */
    private fun currentPeriod(
        periods: List<RechargeActivity>,
        now: Long = System.currentTimeMillis() / 1000L,
    ): RechargeActivity? {
        val started = periods.filter { it.startEpochSecond <= now }
        return started.maxByOrNull { it.startEpochSecond } ?: periods.minByOrNull { it.startEpochSecond }
    }

    private fun cacheFile(env: AppEnv): File = File(env.cacheDir, CacheName)

    /**
     * 读磁盘缓存；文件缺失、内容解析不出任何一期都当作没有缓存。
     *
     * 超过 [CacheMaxAgeMs] 仍然可用，只是标记为 stale。
     */
    private fun readDisk(env: AppEnv): RechargeActivityState.Ready? {
        val file = cacheFile(env)
        val body = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val activities = pick(parse(body) ?: return null) ?: return null
        val fresh = System.currentTimeMillis() - file.lastModified() <= CacheMaxAgeMs
        return RechargeActivityState.Ready(activities, stale = !fresh)
    }

    /** 写磁盘缓存：先写临时文件再改名，写一半被杀掉不会留下半个 XML。 */
    private fun writeDisk(env: AppEnv, xml: String) {
        val target = cacheFile(env)
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            temp.writeText(xml)
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
    }
}

/**
 * 解析结果：两套活动的全部历史期，还没按时间挑本期。
 *
 * 只在 [RechargeActivityRepository] 内部流转：解析一次，两套各挑各的。
 */
internal data class ParsedActivities(
    val weekly: List<RechargeActivity>,
    val single: List<RechargeActivity>,
)
