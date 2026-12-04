package com.careful.hyperfvm.compose.data.newYear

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
 * 「幸运转转兑换商店」的数据源：游戏配置里的 `animals_card.xml`。
 *
 * 游戏客户端把这份配置挂在 `TDExchangeShopUI` 这个 SWF 上（反编译代码见
 * `ExchangeShopConfig.as` 的 `a_2040`），文件本身按名字就能直接请求：
 * `<exchange>` 是兑换项、`<decompose>` 是分解所得、`<call>` 是召唤链。
 *
 * 与 [NewYearRepository] 同一套做法：内存 → 新鲜磁盘缓存（`cache/animals_card.xml`，
 * [CacheMaxAgeMs] 内视为新鲜）→ 在线拉取 → 旧磁盘缓存；只有连缓存都没有时才返回失败。
 * 刷新同样由内容直达的年活动大卡触发。
 */
object ExchangeShopRepository {

    /** 配置地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/animals_card.xml"

    /** 磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "animals_card.xml"

    /** 与缓存配套的元信息文件：记下服务端给的更新时间，读回时与在线拉取口径一致。 */
    private const val MetaName = "animals_card.xml.meta"

    /** 磁盘缓存的保鲜期：与年活动配置一致，3 小时内重复打开不必再联网。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取兑换商店配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<ExchangeShopState.Ready?>(null)

    /** 当前手里的配置：目录页的刷新与商店页共读这一份。 */
    val state: StateFlow<ExchangeShopState.Ready?> = _state.asStateFlow()

    fun cached(): ExchangeShopState.Ready? = _state.value

    /**
     * 首次取数：内存（未过期）→ 新鲜磁盘缓存 → 在线拉取 → 旧磁盘缓存。
     *
     * 只有连磁盘缓存都没有时才返回 [ExchangeShopState.Failed]。
     */
    suspend fun load(env: AppEnv): ExchangeShopState = withContext(Dispatchers.IO) {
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

            else -> ExchangeShopState.Failed(FailureMessage)
        }
    }

    /** 主动刷新：无条件下载并解析；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): ExchangeShopState = withContext(Dispatchers.IO) {
        val online = fetch(env)
        if (online != null) {
            _state.value = online
            online
        } else {
            _state.value ?: readDisk(env)?.also { _state.value = it }
                ?: ExchangeShopState.Failed(FailureMessage)
        }
    }

    /** 缓存是否过了保鲜期；[ExchangeShopState.Ready.config] 的时间戳是秒级。 */
    private fun ExchangeShopState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /** 下载 → 解析 → 写盘；任何一步失败返回 null（不写盘，旧缓存原样保留）。 */
    private fun fetch(env: AppEnv): ExchangeShopState.Ready? {
        val downloaded = download() ?: return null
        val parsed = parse(downloaded.body) ?: return null
        val fetchedAt = System.currentTimeMillis() / 1000L
        val updatedAt = parseHttpDateSeconds(downloaded.lastModified) ?: fetchedAt
        if (!writeFileAtomically(cacheFile(env), downloaded.body)) return null
        // 服务端更新时间另存一份：缓存文件的修改时间只表示「什么时候取到」。
        writeMeta(env, updatedAt)
        return ExchangeShopState.Ready(
            parsed.copy(
                fetchedAtEpochSecond = fetchedAt,
                updatedAtEpochSecond = updatedAt,
            ),
        )
    }

    /**
     * 解析整份配置：三块各解析各的，一块缺失不影响另外两块；三块都是空表时返回 null。
     */
    internal fun parse(xml: String): ExchangeShopConfig? {
        val document = XmlDom.parse(xml.removePrefix("\uFEFF")) ?: return null
        val exchanges = XmlDom.elements(document, "exchange").firstOrNull()?.let(::parseExchanges).orEmpty()
        val decomposes = XmlDom.elements(document, "decompose").firstOrNull()?.let(::parseDecomposes).orEmpty()
        val callSets = XmlDom.elements(document, "call").firstOrNull()?.let(::parseCallSets).orEmpty()
        if (exchanges.isEmpty() && decomposes.isEmpty() && callSets.isEmpty()) return null
        return ExchangeShopConfig(
            exchanges = exchanges,
            decomposes = decomposes,
            callSets = callSets,
        )
    }

    /**
     * 解析 `<exchange>`：一条一个 `<item>`，`neednum` 是兑换需要的生肖宝珠数量。
     *
     * 配置里这 500 多条全是 `bind="1"`；`time` 大部分是 -1（永久），少数是 30 天。
     * 缺 `itemid` 或 `neednum` 的条目直接跳过——没有价格的兑换项在界面上没有意义。
     */
    private fun parseExchanges(element: Element): List<ShopExchangeEntry> =
        element.childElements("item").mapNotNull { item ->
            val rawId = XmlDom.attr(item, "itemid")
            val itemId = itemIdOf(rawId) ?: return@mapNotNull null
            val needNum = XmlDom.attr(item, "neednum")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            ShopExchangeEntry(
                item = rechargeItemOf(item, itemId),
                needNum = needNum,
                family = familyOf(rawId),
            )
        }

    /**
     * 解析 `<decompose>`：一条一个 `<item>`，`num` 是分解得到的生肖宝珠数量。
     *
     * 与兑换不同，这一堆条目没有 `bind` / `time`：它们本来就是玩家手里的卡。
     */
    private fun parseDecomposes(element: Element): List<ShopDecomposeEntry> =
        element.childElements("item").mapNotNull { item ->
            val rawId = XmlDom.attr(item, "itemid")
            val itemId = itemIdOf(rawId) ?: return@mapNotNull null
            val beads = XmlDom.attr(item, "num")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            ShopDecomposeEntry(
                item = RechargeItem(itemId = itemId),
                beads = beads,
                family = familyOf(rawId),
            )
        }

    /**
     * 解析 `<call>`：一组一个 `<set>`，组内按编号升序；`<preneed id>` 是前置步骤编号。
     *
     * 组按 `setid` 升序排（也就是游戏里翻页的顺序：1 派派鸡、2 激光汪、3 幻影蛇）。
     */
    private fun parseCallSets(element: Element): List<ShopCallSet> =
        element.childElements("set")
            .mapNotNull { set ->
                val setId = XmlDom.attr(set, "setid")?.toIntOrNull() ?: return@mapNotNull null
                val steps = set.childElements("item").mapNotNull(::parseCallStep).sortedBy { it.id }
                if (steps.isEmpty()) null else ShopCallSet(id = setId, steps = steps)
            }
            .sortedBy { it.id }

    private fun parseCallStep(element: Element): ShopCallStep? {
        val stepId = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val itemId = itemIdOf(XmlDom.attr(element, "itemid")) ?: return null
        val needNum = XmlDom.attr(element, "neednum")?.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val preNeedIds = element.childElements("preneed")
            .mapNotNull { XmlDom.attr(it, "id")?.toIntOrNull() }
        return ShopCallStep(
            id = stepId,
            item = rechargeItemOf(element, itemId),
            needNum = needNum,
            preNeedIds = preNeedIds,
        )
    }

    /**
     * 解析一条道具的公共属性：`time` 是有效期秒数（-1 表示永久，其余换算成天数），
     * `bind=1` 表示绑定。召唤与兑换共用这一份。
     */
    private fun rechargeItemOf(element: Element, itemId: String): RechargeItem {
        val seconds = XmlDom.attr(element, "time")?.toLongOrNull() ?: -1L
        return RechargeItem(
            itemId = itemId,
            days = seconds.takeIf { it > 0L }?.let { (it / 86_400L).toInt() }?.takeIf { it > 0 },
            bound = XmlDom.attr(element, "bind") == "1",
        )
    }

    /**
     * 道具 id 的分类位 → 类别：`0x11…` 卡片、`0x12…` 技能书、`0x13…` 转职凭证。
     *
     * 与游戏反编译代码里的 `(itemid & 0x0F000000) >> 24` 同一个口径。
     */
    private fun familyOf(rawId: String?): ShopItemFamily {
        val hex = rawId?.trim()?.lowercase()?.removePrefix("0x") ?: return ShopItemFamily.Other
        val value = hex.toLongOrNull(radix = 16) ?: return ShopItemFamily.Other
        return ShopItemFamily.ofType(((value and 0x0F000000L) shr 24).toInt())
    }

    /** 配置里的 id（`0x11122620`）统一成数据包与图床用的 `x11122620`。 */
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

    /** 读磁盘缓存；文件缺失或解析不出任何一块都当作没有缓存。 */
    private fun readDisk(env: AppEnv): ExchangeShopState.Ready? {
        val file = cacheFile(env)
        val body = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val config = parse(body) ?: return null
        // 缓存文件的修改时间就是上次成功拉取并写盘的时刻。
        val fetchedAt = file.lastModified() / 1000L
        val updatedAt = readMeta(env)
        return ExchangeShopState.Ready(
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
