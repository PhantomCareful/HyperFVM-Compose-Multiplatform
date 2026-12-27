package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 一把武器宝石的图鉴条目。
 *
 * [name]、[description] 是游戏内 `card_desc.xml` 的原文（描述已清理 HTML 片段与换行符）；
 * [image] 是数据包内的图片 id（`x` + 十六进制，如 `x14120300`），与图片文件名对应，
 * 为图床 0x24 高清档。
 */
internal class WeaponGem(
    val name: String,
    /** 游戏内的武器描述，显示在目录卡片的摘要与后续详情页。 */
    val description: String,
    val image: String,
)

/** 目录页的一个分组（主武器 / 副武器 / 超级武器）。 */
internal class WeaponGemSection(
    val title: String,
    val weapons: List<WeaponGem>,
)

/**
 * 武器详情页「可镶嵌的宝石」里的一颗宝石。
 *
 * 口径与 [WeaponGem] 一致：[name]、[description] 是游戏内宝石条目的名称与效果描述
 * （取自 `card_desc.xml` 中 `type="宝石"` / `type="海神宝石"` 的条目），[image] 为图床 0x24 高清档图片 id。
 */
internal class WeaponGemSocket(
    val name: String,
    val description: String,
    val image: String,
)

/**
 * 数据表缺数据格展示用的占位图：数据包里的红叉 `card_data_x`。
 * 数据里缺数据仍写 `——`（[WeaponGemData.MissingValue]），展示时不再画横杠，改画这张图。
 */
internal const val WeaponMissingDataImage: String = "card_data_x"

/**
 * 武器数据表的一行数据。
 *
 * [gemName] / [gemImage] 说明这一行来自哪颗宝石（表头要画宝石图）；
 * [values] 第一格是「无宝石」基准值，之后依次为 0~15 级（共 17 格），
 * 数据表里没有数据的格写「——」（[WeaponGemData.MissingValue]），展示时换成占位图 [WeaponMissingDataImage]。
 */
internal class WeaponStatRow(
    val gemName: String,
    val gemImage: String,
    val title: String,
    val values: List<String>,
)

/**
 * 武器数据表下方「附加说明」的一张卡：[gemName] 通常是一颗宝石的名字，专属分组的「备注」行
 * 没有单独写宝石，统一收在标题为「武器说明」的卡里。
 *
 * [entries] 的每一条对应数据表里用 `|` 或换行分开的一句说明（方括号里的 `|` 是枚举分隔，
 * 不拆开），页面上按 Markdown 列表项逐条展示。
 */
internal class WeaponNoteSection(
    val gemName: String,
    val entries: List<String>,
)

/**
 * 一把武器的数据详情（随数据包逐步补齐，目前收录主武器表的全部 24 把、副武器表的全部 12 把与超级武器表的全部 14 把。
 * 主武器：6 颗通用宝石（激光 / 轰炸 / 冰冻 / 神圣 / 对战轰炸 / 对战雾）所有主武器共用且数据一致；
 * 海神镖枪与海神镖枪-7周年版共用同一张表，只在描述与攻击力上分成两份；有专属皮肤外显的武器暂不收录「变身外观」行。
 * 副武器：生产 / 体力 / 反伤 3 颗通用宝石按游戏配置只作用于除诸神之盾 / 主宰之盾 / 荆棘玫瑰外的 9 把盾牌，
 * 这三把只镶各自的专属宝石）。
 *
 * [image] 与目录条目 [WeaponGem.image] 相同，是详情页的主键；
 * [type] 是武器类型（主武器 / 副武器 / 超级武器），显示在基础信息卡右上角的气泡里；
 * [renewal30Days] / [renewalPermanent] 为续费价格的点券数，数据表写 `/` 或为空时留空串，
 * 页面上整行续费卡隐藏。
 */
internal class WeaponDetail(
    val image: String,
    val name: String,
    val type: String,
    val description: String,
    val renewal30Days: String,
    val renewalPermanent: String,
    val gems: List<WeaponGemSocket>,
    val stats: List<WeaponStatRow>,
    val notes: List<WeaponNoteSection>,
)

/** 按图片 id 找武器详情；还没收录详情的武器返回 null。 */
internal fun WeaponGemData.detailOf(image: String): WeaponDetail? =
    details.firstOrNull { it.image == image }
