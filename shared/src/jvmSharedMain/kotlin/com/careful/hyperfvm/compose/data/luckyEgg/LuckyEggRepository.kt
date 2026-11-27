package com.careful.hyperfvm.compose.data.luckyEgg

import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * 欢乐扭蛋的数据源：读数据包里的 `data/active_egg.xml`。
 *
 * 这份配置强依赖数据包：活动基本都会带新道具，只有和 card_desc.xml 同一版的
 * 活动配置，奖品的名称、礼包内容与图片才能全部对上，所以不再单独从 CDN 拉——
 * 活动配置换新只走数据包更新这一条路（打包见 `tool/build_data_pack.py`）。
 *
 * 包内没有这份文件（旧数据包 / 数据被清理 / 解析失败）时返回
 * [LuckyEggState.Missing]，界面据此在卡片右侧提示「请更新数据包」；
 * 有配置但活动已结束时仍正常展示，只是卡片右侧写「暂无」，等下一次数据包更新。
 *
 * 解析口径：
 * - `<time>` 的四个时间戳是秒级的，按北京时间展示；
 * - `<rules>` 每行一条 CDATA 文案，去掉 `<font>` 这类网页标签后按行拼成一段；
 * - `<ShowList>` 的 `itemID` 统一成 `x` + 十六进制，与图床 / 数据包文件名同一套写法；
 * - `<awards>` 的礼包 id 同样转换，具体内容在累计好礼页去 card_desc.xml 里查。
 */
object LuckyEggRepository {

    /** 数据包内的文件名（zip 与本地都放在 `data/` 下）。 */
    private const val FileName = "active_egg.xml"

    /** 上一次读取的结果：仪表盘与二级页共用一份，[clear] 之后重新读。 */
    @Volatile
    private var cache: LuckyEggState? = null

    fun cached(): LuckyEggState? = cache

    /**
     * 读并解析数据包内的活动配置，结果同时写进 [cache]。
     *
     * 文件缺失、读取失败或格式对不上都归到 [LuckyEggState.Missing]：
     * 界面只区分「有配置」与「该更新数据包」，不必知道具体是哪种原因。
     */
    suspend fun load(env: AppEnv): LuckyEggState = withContext(Dispatchers.IO) {
        cache ?: read(env).also { cache = it }
    }

    /** 数据包换新后调用（见 DataPackRepository.installIndex）：下次 [load] 重新读。 */
    fun clear() {
        cache = null
    }

    private fun read(env: AppEnv): LuckyEggState {
        val file = DataPackRepository.dataFile(env, FileName) ?: return LuckyEggState.Missing
        val body = runCatching { file.readText() }.getOrNull() ?: return LuckyEggState.Missing
        val activity = parse(body) ?: return LuckyEggState.Missing
        return LuckyEggState.Ready(activity)
    }

    /** 除换行外的其余 HTML 标签（如 `<font color=...>`），只保留里面的文字。 */
    private val HtmlTagRegex = Regex("</?[a-zA-Z][^<>]*>")

    /** 行内连续空白（含 CDATA 里的制表符与换行）压成一个空格。 */
    private val WhitespaceRegex = Regex("\\s+")

    /** XML 实体：命名实体（`&amp;`）与数字引用（`&#10;` / `&#x0a;`）。 */
    private val EntityRegex = Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]*);")

    private val NamedEntities = mapOf(
        "lt" to "<",
        "gt" to ">",
        "amp" to "&",
        "quot" to "\"",
        "apos" to "'",
        "nbsp" to " ",
    )

    /** 实体最多解三层，与道具表的清洗口径一致。 */
    private const val MaxDecodeLayers = 3

    /**
     * 解析整份配置；关键节点缺失或格式对不上时返回 null，由调用方按「需要更新数据包」处理。
     *
     * 四个分块各自兜底：奖励清单为空但活动时间正常时，卡片和说明弹层照样能用。
     */
    internal fun parse(body: String): LuckyEggActivity? {
        val document = XmlDom.parse(body) ?: return null
        val times = parseTimes(document) ?: return null
        return LuckyEggActivity(
            times = times,
            rules = parseRules(document),
            sections = parseSections(document),
            awards = parseAwards(document),
        )
    }

    private fun parseTimes(document: Document): LuckyEggTimes? {
        val element = XmlDom.elements(document, "time").firstOrNull() ?: return null
        val start = XmlDom.attr(element, "startTm")?.toLongOrNull() ?: return null
        val end = XmlDom.attr(element, "endTm")?.toLongOrNull() ?: return null
        val rechargeStart = XmlDom.attr(element, "rechargeStartTm")?.toLongOrNull() ?: return null
        val rechargeEnd = XmlDom.attr(element, "rechargeEndTm")?.toLongOrNull() ?: return null
        return LuckyEggTimes(
            startEpochSecond = start,
            endEpochSecond = end,
            rechargeStartEpochSecond = rechargeStart,
            rechargeEndEpochSecond = rechargeEnd,
        )
    }

    /**
     * 活动说明：`<rules>` 下每行 `<row>` 一条文案，去掉网页标签后按行拼接。
     */
    private fun parseRules(document: Document): String {
        val rules = XmlDom.elements(document, "rules").firstOrNull() ?: return ""
        return rules.childElements("row")
            .map { row ->
                decodeEntities(HtmlTagRegex.replace(row.textContent.orEmpty(), ""))
                    .replace(WhitespaceRegex, " ")
                    .trim()
            }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    /**
     * 奖品清单：按 `<poolTypes>` 的类别顺序分组。
     *
     * 配置里没有落到任何已声明类别的条目（新增类别但没补 poolTypes）统一收进「其它奖品」，
     * 不把奖品悄悄丢掉。
     */
    private fun parseSections(document: Document): List<LuckyEggSection> {
        val types = XmlDom.elements(document, "poolTypes").firstOrNull()
            ?.childElements("type")
            .orEmpty()
            .mapNotNull { element ->
                val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return@mapNotNull null
                val name = XmlDom.attr(element, "name") ?: return@mapNotNull null
                id to name
            }
        val showList = XmlDom.elements(document, "ShowList").firstOrNull() ?: return emptyList()
        val items = showList.childElements("item").mapNotNull { element ->
            val typeId = XmlDom.attr(element, "type")?.toIntOrNull() ?: return@mapNotNull null
            val imageId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return@mapNotNull null
            val name = XmlDom.attr(element, "name") ?: return@mapNotNull null
            LuckyEggShowItem(imageId = imageId, name = name) to typeId
        }
        if (items.isEmpty()) return emptyList()
        val sections = types.mapNotNull { (typeId, title) ->
            val grouped = items.filter { (_, id) -> id == typeId }.map { (item, _) -> item }
            if (grouped.isEmpty()) null else LuckyEggSection(typeId, title, grouped)
        }.toMutableList()
        val knownTypes = types.map { it.first }.toSet()
        val leftovers = items.filter { (_, id) -> id !in knownTypes }.map { (item, _) -> item }
        if (leftovers.isNotEmpty()) {
            sections += LuckyEggSection(typeId = 0, title = "其它奖品", items = leftovers)
        }
        return sections
    }

    /** 累计次数奖励：每档一个礼包 id，按所需次数从小到大排。 */
    private fun parseAwards(document: Document): List<LuckyEggAward> {
        val awards = XmlDom.elements(document, "awards").firstOrNull() ?: return emptyList()
        return awards.childElements("element")
            .mapNotNull { element ->
                val needed = XmlDom.attr(element, "needCost")?.toIntOrNull() ?: return@mapNotNull null
                val giftId = element.childElements("item")
                    .firstOrNull()
                    ?.let { itemIdOf(XmlDom.attr(it, "itemID")) }
                    ?: return@mapNotNull null
                LuckyEggAward(
                    posId = XmlDom.attr(element, "posID")?.toIntOrNull() ?: 0,
                    needed = needed,
                    title = XmlDom.attr(element, "des") ?: "累计扭蛋${needed}次",
                    giftId = giftId,
                )
            }
            .sortedBy { it.needed }
    }

    /** 配置里的 itemID（`0x13af8460`）统一成数据包与图床用的 `x13af8460`。 */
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

    /** 解 XML 实体，最多 [MaxDecodeLayers] 层；不认识的实体原样保留。 */
    private fun decodeEntities(text: String): String {
        var current = text
        repeat(MaxDecodeLayers) {
            val next = EntityRegex.replace(current) { match ->
                val body = match.groupValues[1]
                val decoded = when {
                    body.startsWith("#x", ignoreCase = true) ->
                        body.drop(2).toIntOrNull(16)?.let(::codePointToString)

                    body.startsWith("#") -> body.drop(1).toIntOrNull()?.let(::codePointToString)
                    else -> NamedEntities[body.lowercase()]
                }
                decoded ?: match.value
            }
            if (next == current) return current
            current = next
        }
        return current
    }

    private fun codePointToString(codePoint: Int): String? =
        if (codePoint in 1..0x10FFFF) String(Character.toChars(codePoint)) else null
}
