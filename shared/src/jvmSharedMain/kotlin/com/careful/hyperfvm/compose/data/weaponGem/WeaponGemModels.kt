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
