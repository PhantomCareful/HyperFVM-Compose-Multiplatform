package com.careful.hyperfvm.compose.data.weaponGem

import com.careful.hyperfvm.compose.data.cardanim.CardAnimations

/**
 * 星级区间的展示文字：起止相同只写一个星级（「15」），否则写「9-14」。
 *
 * 变身外观卡片标题与子弹样式文字共用，避免出现「15-15」这种重复写法。
 */
internal fun starRangeText(startStar: Int, endStar: Int): String =
    if (startStar == endStar) "$startStar" else "$startStar-$endStar"

/**
 * 武器外显里的一套变身外观（某颗变身宝石在某个星级区间的样子）。
 *
 * [name] 是宝石名（魔影圣衣 / 魔影迅疾 / 天神之影 / 星之焕 / 星之耀），
 * [startStar] / [endStar] 是该外观适用的起始 / 结束星级，卡片标题写「魔影圣衣（0-5）」
 * 或单星档「天神之影（15）」；[maleImage] / [femaleImage] 是套装道具 id（`x` + 十六进制，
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
 * [label] 是页面上方 SmallTitle 的内容（「无宝石」「魔影圣衣（0-5）」「星之闪（15）」等）；
 * [swfId] 是子弹所在 SWF 的道具 id，[rootSymbol] 是 SWF 的 SymbolClass 根角色名
 * （同一份 SWF 里并存着多个武器 / 多个星级的子弹角色，必须按名指定根）；
 * [sizeScale] 是展示尺寸的缩放系数：默认 1 即整档按 120dp 方框 Fit，个别档位在画布里
 * 占比偏大（如海神镖枪无宝石没有爆炸特效、弹体占满画布）时单独缩小一档，保持与其它档位视觉大小一致。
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
