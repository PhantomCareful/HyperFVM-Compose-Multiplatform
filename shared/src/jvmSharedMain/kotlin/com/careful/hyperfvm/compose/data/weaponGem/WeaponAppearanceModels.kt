package com.careful.hyperfvm.compose.data.weaponGem

import com.careful.hyperfvm.compose.data.cardanim.CardAnimations

/**
 * 武器外显里的一套变身外观（魔影圣衣 / 魔影迅疾在某个星级区间的样子）。
 *
 * [name] 是宝石名（魔影圣衣 / 魔影迅疾），[startStar] / [endStar] 是该外观适用的起始 / 结束星级，
 * 卡片标题写「魔影圣衣（0-5）」；[maleImage] / [femaleImage] 是套装道具 id（`x` + 十六进制，
 * 如 `x14d02610`），对应 `card_desc.xml` 里的条目，取图床 0x14 档静态图（套装类 0x24 档反而更糊），
 * 由 CatalogRepository 按需下载并走 CatalogImages 解码缓存。
 */
internal class WeaponAppearanceSet(
    val name: String,
    val startStar: Int,
    val endStar: Int,
    val maleImage: String,
    val femaleImage: String,
)

/**
 * 一种子弹样式的动态图。
 *
 * [label] 是页面上方 SmallTitle 的内容（「无宝石」「魔影圣衣（0-5）」等）；
 * [swfId] 是子弹所在 SWF 的道具 id，[rootSymbol] 是 SWF 的 SymbolClass 根角色名
 * （同一份 SWF 里并存着多个武器 / 多个星级的子弹角色，必须按名指定根）；
 * [sizeScale] 是展示尺寸的缩放系数：无宝石子弹没有爆炸特效、弹体在画布里占比更大，
 * 单独缩小一点，和其它档位的视觉大小保持一致。
 */
internal class WeaponBulletStyle(
    val label: String,
    val swfId: String,
    val rootSymbol: String,
    val sizeScale: Float = 1f,
) {
    /** 递给 [CardAnimations] 的子弹动图 id，格式为 `shot:<SWF id>:<根角色名>`。 */
    val animationId: String get() = CardAnimations.shotFormId(swfId, rootSymbol)
}

/**
 * 一把武器的外显：变身外观（静态图，每套男女两件）与子弹样式（动态图，不分男女）。
 */
internal class WeaponAppearance(
    val sets: List<WeaponAppearanceSet>,
    val bullets: List<WeaponBulletStyle>,
)
