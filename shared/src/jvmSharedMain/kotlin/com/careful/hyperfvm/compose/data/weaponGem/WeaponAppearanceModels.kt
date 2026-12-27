package com.careful.hyperfvm.compose.data.weaponGem

import com.careful.hyperfvm.compose.data.cardanim.CardAnimations

/**
 * 星级区间的展示文字：起止相同只写一个星级（「15」），否则写「9-14」。
 *
 * 变身外观卡片标题与动态图卡片标题共用，避免出现「15-15」这种重复写法。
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
 * 动态图叠加舞台里的一层：某个 SWF 根角色的动图，按 [left] / [top] / [width] / [height]
 * 摆在公共舞台上（坐标单位是 SWF 像素，相对舞台左上角）。
 *
 * [width] / [height] 取该层动画所有帧可见像素并集包围盒的宽高，与 CardAnimations 裁剪后的
 * 公共画布口径一致，因此层容器按此宽高比 Fit 后动画恰好填满该矩形；单层样式用默认 0 值即可。
 *
 * [frameStartLabel] / [frameEndLabel] 是该 SWF 根角色时间轴上的帧标签，用于只播放其中一段
 * （如爆破专家的 4 条投掷路径共用同一条 128 帧时间轴，每档只取「路径N」到下一路径标签之间的
 * 32 帧）：起始标签含其所在帧，结束标签不含其所在帧，只给起始标签则播到片尾；都为 null 播放整段。
 *
 * [additive] 为 true 时该层按加色（Plus）混合到舞台上：游戏里诸神之盾光球等特效的 MovieClip
 * 设了 `blendMode = BlendMode.ADD`，其 SWF 里用来占位的黑色底图在加色下贡献为 0（视觉上透明），
 * 用普通 SrcOver 会把黑底画出来，所以这些层必须加色合成。
 */
internal class WeaponAnimLayer(
    val swfId: String,
    val rootSymbol: String,
    val left: Float = 0f,
    val top: Float = 0f,
    val width: Float = 0f,
    val height: Float = 0f,
    val additive: Boolean = false,
    val frameStartLabel: String? = null,
    val frameEndLabel: String? = null,
) {
    /** 递给 [CardAnimations] 的动图 id，格式为 `shot:<SWF id>:<根角色名>`，带帧区间时追加 `#起始~结束`。 */
    val animationId: String
        get() = CardAnimations.shotFormId(swfId, rootSymbol, frameStartLabel, frameEndLabel)
}

/**
 * 一种动态图样式（单层动画，或多层按舞台叠加合成的动画）。
 *
 * [label] 是卡片上方 SmallTitle 的内容（「无宝石」「魔影圣衣（0-5）」「星之闪（15）」、
 * 诸神之盾的「集齐前3个宝石\n且总等级为0-23」等，允许 `\n` 两行）；
 * [layers] 是参与叠加的层，按绘制顺序从下到上（如诸神之盾光球先底环、后顶光）；
 * 单层样式可用二级构造直接传 [swfId] + [rootSymbol]（可再带帧标签区间 [frameStartLabel] / [frameEndLabel]）；
 * [sizeScale] 是单层样式的展示尺寸缩放系数：默认 1 即整档按 120dp 方框 Fit（宽卡分节为整卡宽 ×
 * 240dp 的框），个别档位在画布里占比偏大（如海神镖枪无宝石没有爆炸特效、弹体占满画布）时
 * 单独缩小一档，保持与其它档位视觉大小一致；
 * [stageWidth] / [stageHeight] 是叠加舞台的宽高（SWF 像素），多层样式按它等比例 Fit 进卡片方框。
 */
internal class WeaponAnimStyle(
    val label: String,
    val layers: List<WeaponAnimLayer>,
    val sizeScale: Float = 1f,
    val stageWidth: Float = 0f,
    val stageHeight: Float = 0f,
) {
    constructor(
        label: String,
        swfId: String,
        rootSymbol: String,
        sizeScale: Float = 1f,
        frameStartLabel: String? = null,
        frameEndLabel: String? = null,
    ) : this(
        label = label,
        layers = listOf(
            WeaponAnimLayer(
                swfId = swfId,
                rootSymbol = rootSymbol,
                frameStartLabel = frameStartLabel,
                frameEndLabel = frameEndLabel,
            ),
        ),
        sizeScale = sizeScale,
    )

    /** 单层样式的动图 id；叠加样式请用 [animationIds]。 */
    val animationId: String get() = layers.first().animationId

    /** 这张卡片用到的全部动图 id（叠加样式有每一层各一个）。 */
    val animationIds: List<String> get() = layers.map { it.animationId }

    /** 是否按舞台叠加展示（超过一层）。 */
    val isOverlay: Boolean get() = layers.size > 1
}

/**
 * 外显页里的一组动态图：分组标题（「子弹样式」「光球样式」「阵法外观」等）与组内样式。
 *
 * [wide] 为 true 时这一节的卡片按大卡展示（卡宽 = 两个普通动图卡 + 中间间距，画面框高也翻倍到 240dp）：
 * 用于横向特别长的子弹动画（如 10 周年许愿精灵的「穿透魔法」、爆破专家的 4 条投掷路径）。
 * 窄屏每行只放一张、正好占满整行；宽屏按 2 × 180dp + 12dp = 372dp 自然宽多列。
 * 卡内画面改在整卡宽 × 240dp 的大框里 Fit 居中：这些动画的宽高比都不到 1.7，仍按 120dp 高
 * 会被高度卡住、画面几乎不变大，高度翻倍后画面才能随宽卡一起放大。
 */
internal class WeaponAnimSection(
    val title: String,
    val styles: List<WeaponAnimStyle>,
    val wide: Boolean = false,
)

/**
 * 一把武器的外显：变身外观（静态图，每套男女两件）与若干组动态图（不分男女）。
 */
internal class WeaponAppearance(
    val sets: List<WeaponAppearanceSet> = emptyList(),
    val sections: List<WeaponAnimSection> = emptyList(),
) {
    /** 这把武器外显用到的全部动图 id（含叠加样式的每一层），用于预热与释放。 */
    val animationIds: List<String>
        get() = sections.flatMap { section -> section.styles.flatMap { style -> style.animationIds } }
}
