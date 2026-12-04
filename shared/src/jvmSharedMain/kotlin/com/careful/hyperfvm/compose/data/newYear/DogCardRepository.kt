package com.careful.hyperfvm.compose.data.newYear

import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * 「幸运转转 / 豪华转转」的数据源：游戏配置里的 `dog_card.xml`。
 *
 * 两页共用这一份配置：
 * - `<choujiang>`：幸运转转，只取 `<pool id="2">`~`<pool id="4">`（常规奖池与两级保底），
 *   `<discount>` 是限时折扣；
 * - `<super_choujiang>`：豪华转转，只有一个 `<pool>`，每条带直接兑换的幸运星数；
 * - `<rules>`：两页的规则说明，`<normal>` 给幸运转转、`<advanc>` 给豪华转转。
 *
 * 与 [NewYearRepository] 同一套做法：内存 → 新鲜磁盘缓存（`cache/dog_card.xml`，
 * [CacheMaxAgeMs] 内视为新鲜）→ 在线拉取 → 旧磁盘缓存；只有连缓存都没有时才返回失败。
 * 刷新同样由内容直达的年活动大卡触发。
 */
object DogCardRepository {

    /** 配置地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/dog_card.xml"

    /** 磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "dog_card.xml"

    /** 与缓存配套的元信息文件：记下服务端给的更新时间，读回时与在线拉取口径一致。 */
    private const val MetaName = "dog_card.xml.meta"

    /** 磁盘缓存的保鲜期：与年活动配置一致，3 小时内重复打开不必再联网。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取幸运转转配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<DogCardState.Ready?>(null)

    /** 当前手里的配置：主界面刷新与两页二级页共读这一份。 */
    val state: StateFlow<DogCardState.Ready?> = _state.asStateFlow()

    fun cached(): DogCardState.Ready? = _state.value

    /**
     * 首次取数：内存（未过期）→ 新鲜磁盘缓存 → 在线拉取 → 旧磁盘缓存。
     *
     * 只有连磁盘缓存都没有时才返回 [DogCardState.Failed]。
     */
    suspend fun load(env: AppEnv): DogCardState = withContext(Dispatchers.IO) {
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

            else -> DogCardState.Failed(FailureMessage)
        }
    }

    /** 主动刷新：无条件下载并解析；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): DogCardState = withContext(Dispatchers.IO) {
        val online = fetch(env)
        if (online != null) {
            _state.value = online
            online
        } else {
            _state.value ?: readDisk(env)?.also { _state.value = it }
                ?: DogCardState.Failed(FailureMessage)
        }
    }

    /** 缓存是否过了保鲜期；[DogCardState.Ready.config] 的时间戳是秒级。 */
    private fun DogCardState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /** 下载 → 解析 → 写盘；任何一步失败返回 null（不写盘，旧缓存原样保留）。 */
    private fun fetch(env: AppEnv): DogCardState.Ready? {
        val downloaded = download() ?: return null
        val parsed = parse(downloaded.body) ?: return null
        val fetchedAt = System.currentTimeMillis() / 1000L
        val updatedAt = parseHttpDateSeconds(downloaded.lastModified) ?: fetchedAt
        if (!writeFileAtomically(cacheFile(env), downloaded.body)) return null
        // 服务端更新时间另存一份：缓存文件的修改时间只表示「什么时候取到」。
        writeMeta(env, updatedAt)
        return DogCardState.Ready(
            parsed.copy(
                fetchedAtEpochSecond = fetchedAt,
                updatedAtEpochSecond = updatedAt,
            ),
        )
    }

    /**
     * 解析整份配置：两页的奖池各解析各的，一块缺失不影响另一页；两块都没有奖池时返回 null。
     *
     * 规则与折扣是附带信息，缺失时只让页面少一张提示卡，不影响奖池展示。
     */
    internal fun parse(xml: String): DogCardConfig? {
        val document = XmlDom.parse(xml.removePrefix("\uFEFF")) ?: return null
        val choujiang = XmlDom.elements(document, "choujiang").firstOrNull()
        val luckyPools = choujiang?.let(::parseLuckyPools).orEmpty()
        val discount = choujiang?.let(::parseDiscount)
        val luxuryEntries = XmlDom.elements(document, "super_choujiang").firstOrNull()
            ?.childElements("pool")
            ?.firstOrNull()
            ?.let(::parseLuxuryEntries)
            .orEmpty()
        if (luckyPools.isEmpty() && luxuryEntries.isEmpty()) return null
        val rules = XmlDom.elements(document, "rules").firstOrNull()
        return DogCardConfig(
            luckyPools = luckyPools,
            luxuryEntries = luxuryEntries,
            luckyRules = rules?.let { parseRuleRows(it, "normal") }.orEmpty(),
            luxuryRules = rules?.let { parseRuleRows(it, "advanc") }.orEmpty(),
            discount = discount,
            itemNames = parseItemNames(document),
        )
    }

    /**
     * 配置自带的道具名：`<item name="…">` 的属性，按道具 id 建表。
     *
     * 新道具可能还没进数据包，界面上拿它兜底；转盘展示（`<TableList>`）与奖池里的
     * 同一条道具名字一致，重复的取先出现的。
     */
    private fun parseItemNames(document: Document): Map<String, String> =
        buildMap {
            XmlDom.elements(document, "item").forEach { item ->
                val id = itemIdOf(XmlDom.attr(item, "itemid")) ?: return@forEach
                val name = XmlDom.attr(item, "name")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: return@forEach
                putIfAbsent(id, name)
            }
        }

    /**
     * 解析幸运转转的奖池：只收 id 2~4 的三个奖池，按 id 升序。
     *
     * id 1 是转盘上循环滚动的那几格（`itemid` 是 2 / 3 / 4 这类标记值，不是道具），
     * 界面上不展示，也不参与解析。
     */
    private fun parseLuckyPools(element: Element): List<LuckyDrawPool> =
        element.childElements("pool")
            .mapNotNull(::parseLuckyPool)
            .filter { it.id in LuckyPoolIdRange }
            .sortedBy { it.id }

    private fun parseLuckyPool(element: Element): LuckyDrawPool? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val items = element.childElements("item").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return LuckyDrawPool(
            id = id,
            needConsume = XmlDom.attr(element, "needConsume")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            items = items,
        )
    }

    /** 解析 `<discount>`：缺折数或起止时间（`startTime` / `endTime` 是秒级时间戳）时当作没有折扣。 */
    private fun parseDiscount(element: Element): LuckyDrawDiscount? {
        val discount = element.childElements("discount").firstOrNull() ?: return null
        val value = XmlDom.attr(discount, "value")?.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val start = XmlDom.attr(discount, "startTime")?.toLongOrNull()?.takeIf { it > 0L } ?: return null
        val end = XmlDom.attr(discount, "endTime")?.toLongOrNull()?.takeIf { it > 0L } ?: return null
        return LuckyDrawDiscount(value = value, startEpochSecond = start, endEpochSecond = end)
    }

    /**
     * 解析豪华转转的兑换项：`cost` 是直接兑换需要的幸运星数。
     *
     * 缺 `cost` 的条目直接跳过——没有兑换价的条目在「直接兑换需要 N 个幸运星」这行写不出来。
     */
    private fun parseLuxuryEntries(pool: Element): List<LuxuryDrawEntry> =
        pool.childElements("item").mapNotNull { item ->
            val itemId = itemIdOf(XmlDom.attr(item, "itemid")) ?: return@mapNotNull null
            val cost = XmlDom.attr(item, "cost")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            LuxuryDrawEntry(item = parseItem(item) ?: return@mapNotNull null, cost = cost)
        }

    /** 解析 `<rules><normal|advanc>`：`<row>` 一条一行，富文本标签去掉。 */
    private fun parseRuleRows(rules: Element, tag: String): List<String> =
        rules.childElements(tag)
            .firstOrNull()
            ?.childElements("row")
            ?.mapNotNull { row -> plainText(row.textContent) }
            .orEmpty()

    /**
     * 解析一个 `<item>`：`itemid` 是道具图片 id，`num` 是数量。
     *
     * `time` 是有效期秒数，-1 表示永久，其余换算成天数交给长按提示；
     * `isBind=1` 用来区分卡片配色（奖池里两种都有）。
     */
    private fun parseItem(element: Element): RechargeItem? {
        val itemId = itemIdOf(XmlDom.attr(element, "itemid")) ?: return null
        val seconds = XmlDom.attr(element, "time")?.toLongOrNull() ?: -1L
        return RechargeItem(
            itemId = itemId,
            level = XmlDom.attr(element, "level")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            num = XmlDom.attr(element, "num")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            days = seconds.takeIf { it > 0L }
                ?.let { (it / 86_400L).toInt() }
                ?.takeIf { it > 0 },
            bound = XmlDom.attr(element, "isBind") == "1",
        )
    }

    /** 配置里的 id（`0x13b8d030`）统一成数据包与图床用的 `x13b8d030`。 */
    private fun itemIdOf(raw: String?): String? {
        val id = raw?.trim()?.lowercase() ?: return null
        if (id.isEmpty()) return null
        if (id.startsWith('x')) return id
        val hex = id.removePrefix("0x")
        return if (hex.isEmpty()) null else "x$hex"
    }

    /**
     * 富文本提示 → 纯文本：去掉 `<font …>` 之类的标签，半角逗号统一成中文逗号。
     *
     * 规则里的点券数用 `<font color='#FD7DB3'>` 标了粉色，界面只关心文字本身。
     */
    private fun plainText(raw: String?): String? {
        val text = raw?.replace(InlineTagRegex, "")?.trim() ?: return null
        return text.replace(',', '，').takeIf { it.isNotEmpty() }
    }

    /** 按标签名取直接子元素，顺序与配置一致。 */
    private fun Element.childElements(tag: String): List<Element> {
        val nodes = childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
    }

    private fun cacheFile(env: AppEnv): File = File(env.cacheDir, CacheName)

    private fun metaFile(env: AppEnv): File = File(env.cacheDir, MetaName)

    /** 读磁盘缓存；文件缺失或解析不出任何一块都当作没有缓存。 */
    private fun readDisk(env: AppEnv): DogCardState.Ready? {
        val file = cacheFile(env)
        val body = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val config = parse(body) ?: return null
        // 缓存文件的修改时间就是上次成功拉取并写盘的时刻。
        val fetchedAt = file.lastModified() / 1000L
        val updatedAt = readMeta(env)
        return DogCardState.Ready(
            config.copy(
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

/** 幸运转转里界面要展示的三个奖池 id：常规奖池、小保底、大保底。 */
private val LuckyPoolIdRange = 2..4

/** 规则里的行内标签（`<font …>` 一类），只用于把富文本还原成纯文本。 */
private val InlineTagRegex = Regex("<[^>]*>")
