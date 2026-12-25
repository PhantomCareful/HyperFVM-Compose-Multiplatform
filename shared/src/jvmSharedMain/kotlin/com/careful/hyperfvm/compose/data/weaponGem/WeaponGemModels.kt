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
 * （取自 `card_desc.xml` 中 `type="宝石"` 的条目），[image] 为图床 0x24 高清档图片 id。
 */
internal class WeaponGemSocket(
    val name: String,
    val description: String,
    val image: String,
)

/**
 * 武器数据表的一行数据。
 *
 * [gemName] / [gemImage] 说明这一行来自哪颗宝石（表头要画宝石图）；
 * [values] 第一格是「无宝石」基准值，之后依次为 0~15 级（共 17 格），
 * 数据表里没有数据的格写「——」（[WeaponGemData.MissingValue]）。
 */
internal class WeaponStatRow(
    val gemName: String,
    val gemImage: String,
    val title: String,
    val values: List<String>,
)

/**
 * 武器数据表下方「附加说明」的一张卡：一颗宝石的备注条目。
 *
 * [entries] 的每一条对应数据表里用 `|` 分开的一句说明，页面上按 Markdown 列表项逐条展示。
 */
internal class WeaponNoteSection(
    val gemName: String,
    val entries: List<String>,
)

/**
 * 一把武器的数据详情（随数据包逐步补齐，目前收录主武器表「无专属宝石の武器」分组的 7 把）。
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
