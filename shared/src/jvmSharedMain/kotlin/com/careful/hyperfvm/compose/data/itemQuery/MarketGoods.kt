package com.careful.hyperfvm.compose.data.itemQuery

import kotlinx.coroutines.yield

/**
 * 商城礼包表 `market_goods.xml` 里的礼包内容。
 *
 * card_desc 里的礼包描述是策划手写的，偶有和实际发放对不上的地方（如把「礼券(500D)」
 * 写成「礼券550」）；这张表是发放端的配置：`<goods g_id>` 下的每个 `<item>` 就是
 * 实际发出的道具，`<element>` 给出名称 `i_desc`、数量 `i_count` 与有效期
 * `i_expiry_date`（秒）。g_id 与 card_desc 的道具 id 同一套编号（`0x…` ↔ `x…`），
 * 解析后按这个 id 建索引，供 [ItemQueryRepository] 修正描述里认不出的礼包条目。
 *
 * 只收 g_id 能在道具表里找到的 goods；`<element>` 带 `i_comm_price` 的整条跳过——
 * 那是商城购买档位（如「9000点券1个」），不是礼包内容。
 *
 * 有效期统一写成名字前缀（「2小时双倍经验卡」）：`i_desc` 自带的「(1小时)」这类
 * 写法先剥掉再按 `i_expiry_date` 重写，同一份清单里的时长风格保持一致。
 */
internal object MarketGoods {

    /** 进度更新间隔（条）：每扫过这么多条 goods 推一次进度，不逐条写状态。 */
    private const val ParseProgressInterval = 64

    /** 解析循环每隔多少条让出一次调度权，保证换包 / 退出时能及时取消。 */
    private const val ParseYieldInterval = 512

    /** 一条 `<goods ...>` 连同内部的道具与 element。 */
    private val GoodsRegex = Regex("<goods\\b([^>]*)>(.*?)</goods>", RegexOption.DOT_MATCHES_ALL)

    /** goods 内的一条道具，element 在它的正文里。 */
    private val ItemRegex = Regex("<item\\b([^>]*)>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)

    /** 道具的一条 element，给出名称、数量与有效期（自闭合标签）。 */
    private val ElementRegex = Regex("<element\\b([^>]*)/>")

    private val AttrRegex = Regex("([\\w-]+)=\"([^\"]*)\"")

    /** 名字末尾自带的时长，如「三倍经验卡(2小时)」里的「(2小时)」。 */
    private val DurationSuffixRegex = Regex("[（(]\\s*\\d+\\s*(?:天|小时|分钟|秒)\\s*[）)]\\s*$")

    /** 名字开头自带的时长，如「2小时双倍经验卡」里的「2小时」。 */
    private val DurationPrefixRegex = Regex("^\\d+\\s*(?:天|小时|分钟|秒)")

    /**
     * 解析整份 `market_goods.xml`：g_id → 礼包内容行。
     *
     * [itemsById] 是道具表的 id → 条目索引，用来判断这份 goods 是不是某个礼包的
     * 真实内容，以及给没有 element 的道具补名称。同一个 g_id 有多份 goods 时只取
     * 第一份可用的；任何一份带购买价格，整个 g_id 都不用（宁缺毋滥）。
     *
     * [onProgress] 按已扫过的字符位置报进度（0..1）：这份表有 12 MB，逐条正则匹配
     * 比道具表标签扫描还慢，没有进度的话进度卡会像卡死一样停在原地。
     */
    suspend fun parse(
        xml: String,
        itemsById: Map<String, ItemEntry>,
        onProgress: (Float) -> Unit = {},
    ): Map<String, List<BagEntry>> {
        val result = HashMap<String, List<BagEntry>>()
        val blocked = HashSet<String>()
        val length = xml.length.coerceAtLeast(1)
        var scanned = 0
        for (goods in GoodsRegex.findAll(xml)) {
            if (scanned % ParseYieldInterval == 0) yield()
            if (scanned % ParseProgressInterval == 0) {
                onProgress(goods.range.last.toFloat() / length)
            }
            scanned++
            val goodsId = normalizedId(parseAttrs(goods.groupValues[1])["g_id"]) ?: continue
            if (goodsId !in itemsById) continue
            val rows = ArrayList<BagEntry>()
            var forSale = false
            for (item in ItemRegex.findAll(goods.groupValues[2])) {
                val itemAttrs = parseAttrs(item.groupValues[1])
                val itemId = normalizedId(itemAttrs["id"]) ?: continue
                val itemCount = itemAttrs["count"]
                val elements = ElementRegex.findAll(item.groupValues[2]).toList()
                // 带价格的是商城购买档位（「9000点券1个」），不是礼包内容。
                if (elements.any { isForSale(parseAttrs(it.groupValues[1])) }) {
                    forSale = true
                    break
                }
                if (elements.isEmpty()) {
                    // 没有 element 的道具没有自己的名称，只能查道具表；查不到就不展示，
                    // 免得把十六进制 id 顶到界面上。
                    val name = itemsById[itemId]?.name ?: continue
                    rows += BagEntry(name = name, quantity = itemCount, itemId = itemId)
                    continue
                }
                for (element in elements) {
                    val attrs = parseAttrs(element.groupValues[1])
                    val desc = attrs["i_desc"]?.trim().orEmpty()
                    if (desc.isEmpty()) continue
                    rows += BagEntry(
                        name = durationPrefixedName(desc, attrs["i_expiry_date"]),
                        quantity = attrs["i_count"]?.takeIf { it.isNotBlank() } ?: itemCount,
                        itemId = itemId,
                    )
                }
            }
            if (forSale) {
                blocked += goodsId
                continue
            }
            if (rows.isEmpty() || goodsId in result) continue
            result[goodsId] = rows
        }
        blocked.forEach(result::remove)
        onProgress(1f)
        return result
    }

    /** element 的价格字段：大于 0 表示这一份 goods 是商城购买档位。 */
    private fun isForSale(attrs: Map<String, String>): Boolean =
        attrs["i_comm_price"]?.trim()?.toLongOrNull()?.let { it > 0 } == true

    /** 把 `0x13330060` 这类配置 id 统一成道具表的 `x…` 小写形式。 */
    private fun normalizedId(raw: String?): String? {
        val hex = raw?.trim()?.lowercase()?.removePrefix("0x")?.trim().orEmpty()
        return if (hex.isEmpty()) null else "x$hex"
    }

    /**
     * 道具名带上有效期前缀：`i_expiry_date` 是秒数，7200 就是「2小时」。
     * `i_desc` 已经写了时长（「(1小时)」）时先剥掉，再按配置的有效期重写，
     * 避免出现「2小时道具双爆卡(1小时)」这种前后不一致的名字。
     */
    private fun durationPrefixedName(desc: String, expiry: String?): String {
        val seconds = expiry?.trim()?.toLongOrNull() ?: return desc
        val label = durationLabel(seconds) ?: return desc
        val base = desc
            .replace(DurationSuffixRegex, "")
            .replace(DurationPrefixRegex, "")
            .trim()
        return if (base.isEmpty()) desc else label + base
    }

    /** 秒数转可读时长：整天优先（不能把 30 天写成 720 小时），其次是小时、分钟、秒。 */
    private fun durationLabel(seconds: Long): String? = when {
        seconds <= 0L -> null
        seconds % 86400L == 0L -> "${seconds / 86400L}天"
        seconds % 3600L == 0L -> "${seconds / 3600L}小时"
        seconds % 60L == 0L -> "${seconds / 60L}分钟"
        else -> "${seconds}秒"
    }

    private fun parseAttrs(tag: String): Map<String, String> =
        AttrRegex.findAll(tag).associate { it.groupValues[1] to it.groupValues[2] }
}
