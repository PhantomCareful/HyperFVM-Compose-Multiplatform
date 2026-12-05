package com.careful.hyperfvm.compose.data.wedding

import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * 婚礼的数据源：`wedding.xml` 里的 `<weddingsRegistration>`。
 *
 * 配置只读官方包 `config.data`；包不可用（首次启动没网、包还没下好）时返回
 * [WeddingState.Failed]，界面给错误与重试入口。
 *
 * 解析口径：
 * - `<dress>` 下每个 `<item dressType dressName>` 是一套婚礼套装，其下的
 *   `<element itemid sex>` 成对出现（sex=1 男 / sex=2 女），两件缺一不可；
 * - `<weddingLevel>` 下每个 `<item level weddingName needMoney canChooseMaxDress>`
 *   是一档婚礼规格；可选套装就是 dressType 不超过 `canChooseMaxDress` 的那些；
 * - itemid 统一成 `x` + 十六进制，与图床 / 数据包文件名同一套写法。
 */
object WeddingRepository {

    /** 配置文件名（config.data 包内条目名）。 */
    private const val FileName = "wedding.xml"

    /** 上一次读取的结果：进程重建后三级页自己再读一份，有缓存就直接用。 */
    @Volatile
    private var cache: WeddingState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    fun cached(): WeddingState? = cache

    /**
     * 读并解析婚礼配置，结果同时写进 [cache]。
     *
     * 读不到文件（没网、包里没这条）不缓存：下次进页还能重试；
     * 解析失败按来源标记缓存，换包后才会重读。
     */
    suspend fun load(env: AppEnv): WeddingState = withContext(Dispatchers.IO) {
        val source = GameConfigSource.read(env, FileName)
            ?: return@withContext WeddingState.Failed("没有找到 wedding.xml，请检查网络后重试")
        val stamp = source.stamp
        cache?.let { if (cacheStamp == stamp) return@withContext it }
        val config = parse(source.body)
        val state = if (config == null) {
            WeddingState.Failed("wedding.xml 内容格式不对，请稍后重试")
        } else {
            WeddingState.Ready(config)
        }
        cache = state
        cacheStamp = stamp
        state
    }

    /** 解析整份配置；关键节点缺失或格式对不上时返回 null。 */
    internal fun parse(body: String): WeddingConfig? {
        val document = XmlDom.parse(body) ?: return null
        val registration = XmlDom.elements(document, "weddingsRegistration").firstOrNull()
            ?: return null
        val dresses = parseDresses(registration)
        val levels = parseLevels(document)
        if (dresses.isEmpty() || levels.isEmpty()) return null
        return WeddingConfig(dresses = dresses, levels = levels)
    }

    /** 套装表：每个 `<item>` 取男女两件 element 的 itemid，按 dressType 升序。 */
    private fun parseDresses(registration: Element): List<WeddingDress> =
        registration.childElements("dress")
            .flatMap { it.childElements("item") }
            .mapNotNull { item ->
                val type = XmlDom.attr(item, "dressType")?.toIntOrNull() ?: return@mapNotNull null
                val name = XmlDom.attr(item, "dressName") ?: return@mapNotNull null
                val elements = item.childElements("element")
                // 男性是 sex=1，女性是 sex=2；成对出现的套装缺任何一件就跳过。
                val male = elements.firstOrNull { XmlDom.attr(it, "sex") == "1" }
                val female = elements.firstOrNull { XmlDom.attr(it, "sex") == "2" }
                WeddingDress(
                    type = type,
                    name = name,
                    maleItemId = itemIdOf(XmlDom.attr(male ?: return@mapNotNull null, "itemid"))
                        ?: return@mapNotNull null,
                    femaleItemId = itemIdOf(XmlDom.attr(female ?: return@mapNotNull null, "itemid"))
                        ?: return@mapNotNull null,
                )
            }
            .sortedBy { it.type }

    /** 四档婚礼规格，按 level 升序。 */
    private fun parseLevels(document: Document): List<WeddingLevel> {
        val container = XmlDom.elements(document, "weddingLevel").firstOrNull() ?: return emptyList()
        return container.childElements("item")
            .mapNotNull { item ->
                WeddingLevel(
                    level = XmlDom.attr(item, "level")?.toIntOrNull() ?: return@mapNotNull null,
                    name = XmlDom.attr(item, "weddingName") ?: return@mapNotNull null,
                    needMoney = XmlDom.attr(item, "needMoney")?.toIntOrNull() ?: return@mapNotNull null,
                    maxDressType = XmlDom.attr(item, "canChooseMaxDress")?.toIntOrNull()
                        ?: return@mapNotNull null,
                )
            }
            .sortedBy { it.level }
    }

    /** 配置里的 itemid（`0x14d04710`）统一成数据包与图床用的 `x14d04710`。 */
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
}
