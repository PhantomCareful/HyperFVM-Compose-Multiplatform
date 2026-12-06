package com.careful.hyperfvm.compose.data.catalog

/** 合集条目共用的性别：套装、翅膀有男、女两档；成就徽章没有性别（[CatalogItem.sex] 为 null）。 */
enum class CatalogSex(val label: String) {
    Male("男"),
    Female("女"),
}

/**
 * 一档续费：[duration] 是档位名（7天 / 30天 / 永久），[price] 是 market_item.xml 里
 * 这一档的售价（货币单位已拼进字符串，如「1000点券」）。
 */
data class CatalogRenewal(
    val duration: String,
    val price: String,
)

/**
 * 徽章的一条加成：[label] 是属性名（详情里用气泡包住），[value] 是带正号与百分号的
 * 数值（如「+20」「+15%」），写在气泡右侧。
 */
data class CatalogEffect(
    val label: String,
    val value: String,
)

/**
 * 合集里的一条内容：套装、翅膀与成就徽章共用同一套列表 / 详情布局。
 *
 * [id] 是道具 id 对应的图片文件名（如 x14d00110）：全局唯一，兼做列表 key——
 * Android 上 Lazy 列表的 key 必须能存进 Bundle，不能拿图片对象当 key。
 * 预览图不在包里，运行时按 [id] 从道具 CDN 下载到本地缓存，见
 * [com.careful.hyperfvm.compose.data.catalog.CatalogRepository]。
 *
 * [name] 取自 card_desc 的 name（同名变体已按末尾 1/2/3 区分）；[hp] 是它的体力加成；
 * [description] 是 card_desc 的 desc，个别条目在源数据里没有描述，为 null；
 * [renewals] 按 7天 / 30天 / 永久 排列，market_item.xml 查不到的条目为空列表。
 *
 * 成就徽章与项链戒指的 [sex] 为 null、[hp] 为 0，另有 [category] / [level] 展示 type 里的
 * 类型与等级（如「角色成就徽章」「1级」）；加成拆进 [effects] 逐行展示，
 * 不发售续费（玩家拿到的都是永久有效，源数据里的续费档只是占位），[renewals] 恒为空。
 * 纪念指环的描述是「十四周年，事事如意」这类纯文本，留在 [description]；
 * 其余饰品的描述是加成编码，[description] 为 null。
 * 服装 / 翅膀的 [category] / [level] / [effects] 为空。
 */
data class CatalogItem(
    val id: String,
    val name: String,
    val sex: CatalogSex?,
    val hp: Int,
    val description: String?,
    val renewals: List<CatalogRenewal>,
    val category: String? = null,
    val level: String? = null,
    val effects: List<CatalogEffect> = emptyList(),
)

/**
 * 合集种类：四套合集共用同一套「下载 → 解析 → 缓存 → 展示」管线，
 * 区别只在筛选规则、图片前缀与界面文案。
 *
 * [idPrefix] 是 card_desc 里的道具 id 前缀（不含 `0x`），徽章不按前缀筛（留空）——
 * 成就徽章与爱情徽章共用 0x14c 段，按 type 字段区分筛选范围。
 * [noun] / [unit] 用于标题与计数文案；[maleLabel] / [femaleLabel] 用于更新完成弹窗的
 * 「男装新增X套」，徽章与项链戒指没有性别，两者留空。
 * [detailTitle] 是无性别条目详情弹层的标题；套装 / 翅膀直接用条目名当标题，不需要它。
 */
enum class CatalogKind(
    val noun: String,
    val unit: String,
    val maleLabel: String,
    val femaleLabel: String,
    val idPrefix: String,
    val detailTitle: String? = null,
) {
    Clothing("套装", "套", "男装", "女装", "14d"),
    Wing("翅膀", "件", "男款", "女款", "14b"),
    Badge("成就徽章", "枚", "", "", "", detailTitle = "徽章详情"),
    NecklaceRing("项链戒指", "件", "", "", "140", detailTitle = "项链戒指详情");

    /** 条目是否分男女两档：决定顶栏要不要出现性别筛选。 */
    val splitsBySex: Boolean get() = maleLabel.isNotEmpty()
}

/**
 * 商城类页面用：道具 id 属于哪套分性别的合集——套装（14d 段）或翅膀（14b 段）。
 *
 * 积分商城 / 商城抢购里售卖的服饰与翅膀走合集详情弹层（见
 * [CatalogRepository.cachedOutfitItem]），省得回到合集里才看得到预览图、体力和续费；
 * 其它道具（包括同在这些商城里的徽章、饰品）返回 null，走通用道具详情。
 */
fun outfitKindOf(itemId: String): CatalogKind? = when {
    itemId.startsWith("x14d") -> CatalogKind.Clothing
    itemId.startsWith("x14b") -> CatalogKind.Wing
    else -> null
}
