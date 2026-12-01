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
 * 「假期特惠」的数据源：周氪、单笔特惠、兑换清单三个版块。
 *
 * 游戏的 `rechargeActivity.xml` 没有独立文件（单独请求会被 CDN 403），只能整包下载
 * `config/config.data`（约 1.6 MB 的加密 zip）解密后取出——累计充值、单笔特惠、
 * 兑换清单三个版块都在这一个 XML 里，共用这一份缓存。
 *
 * 取数顺序：
 * 1. 内存缓存（同一次运行内只解析一次）；
 * 2. 磁盘缓存（`cache/recharge_activity.xml`，[CacheMaxAgeMs] 内视为新鲜，不再联网）；
 * 3. 在线拉取：下载 → 解密 → 解 zip → 解析 → 写磁盘缓存，任何一步失败就回退磁盘缓存
 *    并把 [RechargeActivityState.Ready.stale] 置为 true。
 *
 * 配置里同时存着历史上各期，[currentPeriod] 按当前时间挑出正在进行的那一期：
 * 两期之间的空档取最近开过的一期，全都还没开始则取最早的一期；兑换清单不按期，
 * 而是逐条按自己的起止时间过滤。
 *
 * 三个版块同源：一次下载同时带回全部内容，任意一页刷新成功，其它页拿到的
 * 也是同一份新数据；[state] 把结果共享给所有正在显示的页面，不必各拉各的。
 *
 * 配置包里还带着最新的 `card_desc.xml`：[fetch] 顺手抽出活动引用道具的名称，
 * 补数据包那份道具表的滞后（见 [RechargeConfig.itemNames]）。
 */
object RechargeActivityRepository {

    /** 配置包地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/config.data"

    /** 配置包里的目标条目（zip 内为平铺结构）。 */
    private const val ZipEntryName = "rechargeActivity.xml"

    /** 配置包里的道具表：补丁层的数据源，只抽活动引用到的那些名称。 */
    private const val CardDescEntryName = "card_desc.xml"

    /** 累计充值（周氪）那套活动的标签名。 */
    private const val WeeklyTag = "HolidayRechargeActivity"

    /**
     * 单笔充值（单笔特惠）那套活动的标签名。
     *
     * 游戏自己把这个标签拼成了 `HoliSingle...`（写错的 Holi），按原样匹配。
     */
    private const val SingleTag = "HoliSingleRechargeActivity"

    /** 兑换清单里每一条的标签名（都在 `<HolidayExchange>` 下面）。 */
    private const val ExchangeTag = "exchange"

    /** 兑换清单只展示的 type：1 节日 / 2 限时 / 3 长期 / 4 其他。 */
    private val ShownExchangeTypes = 1..4

    /** 磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "recharge_activity.xml"

    /** 名称补丁的落盘文件名，与活动表同时写入、同时读回。 */
    private const val NamesCacheName = "recharge_item_names.txt"

    /** 磁盘缓存的保鲜期：配置一周换一次，3 小时内重复打开不必再下 1.6 MB。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取假期特惠配置失败，请检查网络后重试"

    private const val SecondsPerDay = 86_400L

    /**
     * 补丁层从 `card_desc.xml` 抽名称用的正则。
     *
     * 用正则逐条扫而不是 DOM：那张表 5 MB、一万五千多条，整棵 DOM 在手机上太占内存，
     * 与道具查询解析数据包时的口径一致。
     */
    private val CardDescItemRegex = Regex("<item\\s[^>]*/>")
    private val IdAttrRegex = Regex("\\bid=\"([^\"]*)\"")
    private val NameAttrRegex = Regex("\\bname=\"([^\"]*)\"")

    /** 正则扫出的属性值不会自动解实体（如 `3星卡包&lt;美味岛&gt;`）。 */
    private val EntityRegex = Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]*);")

    private val NamedEntities = mapOf(
        "lt" to "<",
        "gt" to ">",
        "amp" to "&",
        "quot" to "\"",
        "apos" to "'",
    )

    /**
     * 上一次取到的结果，三个版块共用一份。
     *
     * 一次下载就同时带回全部内容，所以任一页刷新成功都会推到这里；正在显示的
     * 其它页通过 [state] 跟着换数据，不会出现一页新一页旧。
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
     * 下拉刷新：无条件重新拉取，一次带回周氪、单笔特惠与兑换清单；
     * 失败时保留已有数据（内存或磁盘）并把结果标成 stale，不把界面清空。
     */
    suspend fun refresh(env: AppEnv): RechargeActivityState = withContext(Dispatchers.IO) {
        val online = fetch(env)
        if (online != null) {
            _state.value = online
            return@withContext online
        }
        // 没拉到新配置：内存里那份不改（其它页不必跟着抖），只在返回值上标记本次刷新失败。
        val fallback = _state.value ?: readDisk(env)?.also { _state.value = it }
        fallback?.copy(stale = true) ?: RechargeActivityState.Failed(FailureMessage)
    }

    /** 下载 → 解密 → 解包 → 解析 → 写缓存；任何一步失败返回 null。 */
    private fun fetch(env: AppEnv): RechargeActivityState.Ready? {
        val packageBytes = download() ?: return null
        val plain = RechargeActivityCipher.decrypt(packageBytes) ?: return null
        val packageData = unzip(plain) ?: return null
        val config = pick(parse(packageData.activityXml) ?: return null) ?: return null
        val itemNames = parseItemNames(packageData.cardDescXml, collectItemIds(config))
        writeDisk(env, packageData.activityXml, itemNames)
        return RechargeActivityState.Ready(
            config = config.copy(
                itemNames = itemNames,
                fetchedAtEpochSecond = System.currentTimeMillis() / 1000L,
            ),
            stale = false,
        )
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

    /**
     * 配置包里要取的两个条目：活动表必取，道具表（补丁层）能取到就一起带回。
     */
    private class ConfigPackage(val activityXml: String, val cardDescXml: String?)

    /** 从解密后的 zip 里取出 [ZipEntryName] 与 [CardDescEntryName]（兼容被放进子目录的情况）。 */
    private fun unzip(packageBytes: ByteArray): ConfigPackage? = runCatching {
        var activity: String? = null
        var cardDesc: String? = null
        ZipInputStream(ByteArrayInputStream(packageBytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                when (entry.name.substringAfterLast('/')) {
                    ZipEntryName -> activity = zip.readBytes().toString(Charsets.UTF_8)
                    CardDescEntryName -> cardDesc = zip.readBytes().toString(Charsets.UTF_8)
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        activity?.let { ConfigPackage(it, cardDesc) }
    }.getOrNull()

    /**
     * 解析两套活动与兑换清单的全部条目；一份都解不出来时返回 null。
     *
     * 单期里个别档位或道具缺字段只丢那一项，不连累整期；
     * 兑换清单里 type 5~10 的条目（甜蜜岛 / 暗金商店等）不对用户展示，这里就丢掉。
     */
    internal fun parse(xml: String): ParsedActivities? {
        val document = XmlDom.parse(xml) ?: return null
        val weekly = XmlDom.elements(document, WeeklyTag)
            .mapNotNull(::parsePeriod)
        val single = XmlDom.elements(document, SingleTag)
            .mapNotNull(::parsePeriod)
        val exchanges = XmlDom.elements(document, ExchangeTag)
            .mapNotNull(::parseExchange)
            .filter { it.type in ShownExchangeTypes }
        return ParsedActivities(weekly = weekly, single = single, exchanges = exchanges)
            .takeIf { weekly.isNotEmpty() || single.isNotEmpty() || exchanges.isNotEmpty() }
    }

    /**
     * 从全部历史里挑出本页要展示的内容。
     *
     * 周氪那套一期都没有时算配置不可用（返回 null）；单笔那套允许缺失，对应页面会提示。
     * 兑换清单在解析时已经按 type 筛过，这里再按各自的起止时间过滤一遍——
     * 磁盘缓存每次读都会重新走这里，过期条目的剔除不依赖联网。
     */
    private fun pick(
        parsed: ParsedActivities,
        now: Long = System.currentTimeMillis() / 1000L,
    ): RechargeConfig? {
        val weekly = currentPeriod(parsed.weekly, now) ?: return null
        return RechargeConfig(
            weekly = weekly,
            single = currentPeriod(parsed.single, now),
            exchanges = parsed.exchanges.filter { now in it.startEpochSecond..it.endEpochSecond },
        )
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

    /** 解析一个 `<exchange>`：need 里至少得有一项消耗，award 里那唯一一件拿不到就整条丢掉。 */
    private fun parseExchange(element: Element): ExchangeEntry? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val start = XmlDom.attr(element, "startTime")?.toLongOrNull() ?: return null
        val end = XmlDom.attr(element, "endTime")?.toLongOrNull() ?: return null
        val type = XmlDom.attr(element, "type")?.toIntOrNull() ?: return null
        val award = element.childElements("award")
            .firstOrNull()
            ?.childElements("item")
            ?.firstOrNull()
            ?.let(::parseItem)
            ?: return null
        val costs = element.childElements("need").flatMap(::parseCosts)
        if (costs.isEmpty()) return null
        return ExchangeEntry(
            id = id,
            startEpochSecond = start,
            endEpochSecond = end,
            type = type,
            // 整份配置只有 11 条目录锚点带这个属性，其余条目为 null。
            tab = XmlDom.attr(element, "exchangeTab")?.toIntOrNull(),
            count = XmlDom.attr(element, "count")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            costs = costs,
            award = award,
        )
    }

    /**
     * 解析一个 `<need>`：`<item>` 与 `<point>` 可以混排，按配置顺序收集，
     * 界面上的「A+B=C」才和游戏内一致。
     */
    private fun parseCosts(need: Element): List<ExchangeCost> {
        val nodes = need.childNodes
        return (0 until nodes.length).mapNotNull { index ->
            val child = nodes.item(index) as? Element ?: return@mapNotNull null
            when (child.tagName) {
                "item" -> parseNeedItem(child)
                "point" -> parsePoint(child)
                else -> null
            }
        }
    }

    /** 货币消耗：`type` 决定币种，`itemID` 直接拿来显示图标，`value` 是数量。 */
    private fun parsePoint(element: Element): ExchangeCost.Point? {
        val type = XmlDom.attr(element, "type")?.toIntOrNull() ?: return null
        val itemId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return null
        val value = XmlDom.attr(element, "value")?.toIntOrNull() ?: return null
        return ExchangeCost.Point(type = type, itemId = itemId, value = value)
    }

    /** 道具消耗：没有等级与有效期，数量默认 1。 */
    private fun parseNeedItem(element: Element): ExchangeCost.Item? {
        val itemId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return null
        return ExchangeCost.Item(
            itemId = itemId,
            num = XmlDom.attr(element, "num")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            bound = XmlDom.attr(element, "isBind") == "1",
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

    /** 活动里引用到的全部道具 id：周氪与单笔的奖品、兑换的需求与奖励。 */
    private fun collectItemIds(config: RechargeConfig): Set<String> = buildSet {
        fun addActivity(activity: RechargeActivity?) {
            activity?.tiers?.forEach { tier -> tier.items.forEach { add(it.itemId) } }
        }
        addActivity(config.weekly)
        addActivity(config.single)
        config.exchanges.forEach { entry ->
            entry.costs.forEach { add(it.itemId) }
            add(entry.award.itemId)
        }
    }

    /**
     * 从配置包的 `card_desc.xml` 里抽出活动引用道具的名称。
     *
     * 名单在一万五千多条里只占一小撮，所以扫一遍全表、只留命中的那几条；
     * 命中后就地取 name，不建结构、不在内存里留整表。
     */
    private fun parseItemNames(xml: String?, ids: Set<String>): Map<String, String> {
        if (xml.isNullOrEmpty() || ids.isEmpty()) return emptyMap()
        val result = HashMap<String, String>(ids.size * 2)
        for (tag in CardDescItemRegex.findAll(xml)) {
            val text = tag.value
            val id = IdAttrRegex.find(text)?.groupValues?.get(1)?.let(::itemIdOf) ?: continue
            if (id !in ids) continue
            val name = NameAttrRegex.find(text)?.groupValues?.get(1)
                ?.let(::decodeXmlEntities)?.trim()?.takeIf { it.isNotEmpty() }
                ?: continue
            result[id] = name
        }
        return result
    }

    /** 正则在属性值里拿到的实体原样保留，这里把 `&lt;` / `&#10;` 这类还原。 */
    private fun decodeXmlEntities(text: String): String {
        if ('&' !in text) return text
        return EntityRegex.replace(text) { match ->
            val body = match.groupValues[1]
            when {
                body.startsWith("#x") -> body.drop(2).toIntOrNull(16)?.toChar()?.toString() ?: match.value
                body.startsWith("#") -> body.drop(1).toIntOrNull()?.toChar()?.toString() ?: match.value
                else -> NamedEntities[body] ?: match.value
            }
        }
    }

    private fun cacheFile(env: AppEnv): File = File(env.cacheDir, CacheName)

    private fun namesFile(env: AppEnv): File = File(env.cacheDir, NamesCacheName)

    /**
     * 读磁盘缓存；文件缺失、内容解析不出任何一期都当作没有缓存。
     *
     * 超过 [CacheMaxAgeMs] 仍然可用，只是标记为 stale。
     * 名称补丁与活动表一起读回；旧版本留下的缓存没有补丁文件，此时补丁为空，不影响展示。
     */
    private fun readDisk(env: AppEnv): RechargeActivityState.Ready? {
        val file = cacheFile(env)
        val body = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val config = pick(parse(body) ?: return null) ?: return null
        val fresh = System.currentTimeMillis() - file.lastModified() <= CacheMaxAgeMs
        // 补丁只留本次活动引用到的 id：活动换期后旧名字不会一直躺在内存里。
        val ids = collectItemIds(config)
        val itemNames = readItemNames(env).filterKeys { it in ids }
        // 缓存文件的修改时间就是上次成功拉取并写盘的时刻。
        return RechargeActivityState.Ready(
            config = config.copy(
                itemNames = itemNames,
                fetchedAtEpochSecond = file.lastModified() / 1000L,
            ),
            stale = !fresh,
        )
    }

    /** 写磁盘缓存：活动表与名称补丁一起写，两者来自同一次下载，读回时天然配套。 */
    private fun writeDisk(env: AppEnv, xml: String, itemNames: Map<String, String>) {
        writeFileAtomically(cacheFile(env), xml)
        if (itemNames.isEmpty()) {
            // 配置包没带道具表：删掉旧补丁，免得上次的名字跟新活动配置串在一起。
            namesFile(env).delete()
        } else {
            val body = itemNames.entries.joinToString("\n") { (id, name) ->
                "$id\t${name.replace('\t', ' ')}"
            }
            writeFileAtomically(namesFile(env), body)
        }
    }

    /** 读名称补丁：一行一条 `id\t名称`，格式不对的行直接丢掉。 */
    private fun readItemNames(env: AppEnv): Map<String, String> {
        val body = runCatching { namesFile(env).readText() }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: return emptyMap()
        return body.lineSequence().mapNotNull { line ->
            val tab = line.indexOf('\t')
            if (tab <= 0) null else line.substring(0, tab) to line.substring(tab + 1)
        }.toMap()
    }

    /** 原子写文件：先写临时文件再改名，写一半被杀掉不会留下半个文件。 */
    private fun writeFileAtomically(target: File, body: String) {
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
    }
}

/**
 * 解析结果：两套活动的全部历史期与全部兑换条目，还没按时间挑本期。
 *
 * 只在 [RechargeActivityRepository] 内部流转：解析一次，两套各挑各的，
 * 兑换清单再按有效期过滤。
 */
internal data class ParsedActivities(
    val weekly: List<RechargeActivity>,
    val single: List<RechargeActivity>,
    val exchanges: List<ExchangeEntry> = emptyList(),
)
