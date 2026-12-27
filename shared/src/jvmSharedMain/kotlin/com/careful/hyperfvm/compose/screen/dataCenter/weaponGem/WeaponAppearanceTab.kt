package com.careful.hyperfvm.compose.screen.dataCenter.weaponGem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.image.AnimatedCardImage
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAnimLayer
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAnimStyle
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearance
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearanceSet
import com.careful.hyperfvm.compose.data.weaponGem.starRangeText
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import kotlin.math.min
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 网格列间距、卡片之间与页面左右两侧的间距：与婚礼页同一套节奏。 */
internal val GridSpacing = 12.dp

/** 卡片内容的内缩：外观卡里的图片与动态图卡里的画面都按 6dp 贴边。 */
private val CardInset = 6.dp

/** 外观卡内男女两张预览图之间的间距：与婚礼页一致。 */
private val AppearanceCardImageGap = 4.dp

/** 手机竖屏的固定列数：变身外观与动态图各节都每行两个。 */
private const val PortraitColumns = 2

/** 预览图的宽高比（142×184），图片按它占位。 */
private const val AppearanceImageAspect = 142f / 184f

/** 宽屏下一张外观卡按原始尺寸展示的宽度：两张 142dp 预览图 + 中间 4dp + 两侧各 6dp 留白。 */
internal val AppearanceCardNaturalWidth = 300.dp

/**
 * 宽屏下一张动态图卡按自然尺寸展示的宽度：120dp 动图 + 两侧各 6dp 卡片内缩，
 * 再多留一段让 14sp 的「魔影圣衣（10-15）」「天神之影（0-5）」这类标题保持单行。
 */
internal val AnimCardNaturalWidth = 180.dp

/**
 * 宽卡分节（[com.careful.hyperfvm.compose.data.weaponGem.WeaponAnimSection.wide]）的卡片自然宽度：
 * 两个普通动图卡 + 中间间距（2 × 180dp + 12dp = 372dp）。窄屏两列网格下每行只放一张，
 * 正好等价于占满一整行的两张普通卡；画面框高度同时按两倍取（见 [WeaponAnimWideSize]）。
 */
internal val AnimWideCardNaturalWidth = AnimCardNaturalWidth * 2 + GridSpacing

/** 卡片圆角，与婚礼页的预览卡一致。 */
private val CardCornerRadius = 16.dp

/**
 * 卡片上方 SmallTitle 的内缩：标题整体居中显示，上下沿用 miuix 默认的 8dp，
 * 水平只留 8dp 防窄卡片里的标题换行。
 */
private val CellTitleMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp)

/** 各分节标题的上下留白。 */
internal val AppearanceTitleVerticalPadding = 8.dp

/** 相邻两节（变身外观与动态图各组）之间的间距。 */
internal val AppearanceSectionGap = 12.dp

/** 动态图的固定展示尺寸：120dp 见方，单层样式统一按此方框 Fit 居中，叠加样式在框内按舞台比例摆放。 */
internal val WeaponAnimSize = 120.dp

/**
 * 宽卡分节（[com.careful.hyperfvm.compose.data.weaponGem.WeaponAnimSection.wide]）的画面框高度：
 * 普通卡片的两倍（120dp → 240dp）。这些长动画的画面宽高比都在 1.7 以下，如果仍按 120dp 高 Fit，
 * 画面会被高度卡住、两侧白留一半；高度跟着翻倍后画面才能在「整卡宽 × 240dp」的大框里真正放大。
 */
internal val WeaponAnimWideSize = WeaponAnimSize * 2

/**
 * 「外观&子弹」版块（四把主武器、四把副武器与七把超级武器有数据，其余武器不显示）。
 *
 * 自上而下分节，分节标题都是带两侧细线的 [LineSectionTitle]：
 * 1. 「--变身外观--」：每行两张卡（宽屏按自然宽度多列，卡宽 300dp），卡上方写
 *    「魔影圣衣（0-5）」这类 SmallTitle（单星档写作「天神之影（15）」）；卡内左右并排男女两套外观，
 *    布局与婚礼页的套装卡一致。副武器没有变身外观，这一节不出现。
 * 2. 动态图各组（主武器的「子弹样式」、超级武器的「器灵外观 / 子弹样式 / 子弹位置」、
 *    诸神之盾与主宰之盾的「光球样式 / 阵法外观」、荆棘玫瑰的「子弹模型 / 阵法外观」、
 *    国王披萨盾的「阵法外观」等）：与变身外观同一套网格结构，
 *    每张卡上方写样式名（允许 `\n` 两行，如诸神之盾的「集齐前3个宝石 / 且总等级为0-23」），
 *    卡内居中展示 120dp 见方的动态图，多层样式（诸神之盾光球 = 底环 + 顶光）在框内按舞台叠加；
 *    手机竖屏每行两张，宽屏按自然宽度动态多列。标了 `wide` 的分节（横向很长的子弹动画，如
 *    10 周年许愿精灵的「子弹样式」与爆破专家的「子弹位置」）卡片按大卡展示：宽为普通卡的两倍、
 *    画面框高也翻倍到 240dp，手机竖屏每行一张占满整行，宽屏按 372dp 自然宽多列，卡内画面在
 *    整卡宽 × 240dp 的大框里 Fit，画面比普通卡大 1.6~2.7 倍。
 */
@Composable
internal fun WeaponAppearanceTab(appearance: WeaponAppearance, padding: PaddingValues) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = isWideGridLayout()
        // 宽屏按各自的原始尺寸现算每行放几张；手机竖屏固定两列。
        val appearanceLayout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = AppearanceCardNaturalWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        val animLayout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = AnimCardNaturalWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        val animWideLayout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = AnimWideCardNaturalWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        val appearanceColumns = appearanceLayout?.columns ?: PortraitColumns
        val appearanceGutter = appearanceLayout?.sideGutter ?: GridSpacing
        val animColumns = animLayout?.columns ?: PortraitColumns
        val animGutter = animLayout?.sideGutter ?: GridSpacing
        // 宽卡分节在手机竖屏固定每行一张；宽屏按 372dp 自然宽现算列数（偶数列时与普通节同宽）。
        val animWideColumns = animWideLayout?.columns ?: 1
        val animWideGutter = animWideLayout?.sideGutter ?: GridSpacing
        // 最后一节不再加底部间距：列表自身的 contentPadding 已经留了底部空白。
        val lastSectionIndex = appearance.sections.lastIndex
        LazyColumn(
            // 铺满内容区：内容不满一屏时空白处的手势也能进列表，顶栏折叠与回弹才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + GridSpacing,
                bottom = padding.calculateBottomPadding() + GridSpacing,
            ),
        ) {
            if (appearance.sets.isNotEmpty()) {
                item(key = "appearanceTitle") {
                    LineSectionTitle(
                        text = "变身外观",
                        horizontalPadding = appearanceGutter,
                        verticalPadding = AppearanceTitleVerticalPadding,
                    )
                }
                item(key = "appearanceGrid") {
                    AppearanceSetGrid(
                        sets = appearance.sets,
                        columns = appearanceColumns,
                        sideGutter = appearanceGutter,
                        modifier = Modifier.padding(bottom = AppearanceSectionGap),
                    )
                }
            }
            appearance.sections.forEachIndexed { index, section ->
                val sectionWide = section.wide
                val sectionColumns = if (sectionWide) animWideColumns else animColumns
                val sectionGutter = if (sectionWide) animWideGutter else animGutter
                item(key = "sectionTitle-$index") {
                    LineSectionTitle(
                        text = section.title,
                        horizontalPadding = sectionGutter,
                        verticalPadding = AppearanceTitleVerticalPadding,
                    )
                }
                item(key = "sectionGrid-$index") {
                    WeaponAnimGrid(
                        styles = section.styles,
                        columns = sectionColumns,
                        sideGutter = sectionGutter,
                        wide = sectionWide,
                        modifier = if (index != lastSectionIndex) {
                            Modifier.padding(bottom = AppearanceSectionGap)
                        } else {
                            Modifier
                        },
                    )
                }
            }
        }
    }
}

/**
 * 等宽单元格网格：每行 [columns] 个，逐行平分宽度，最后一行不足时右侧补空位。
 * 变身外观与动态图各节共用这一套排布，行距与列距都是 [GridSpacing]。
 */
@Composable
internal fun CellGrid(
    itemCount: Int,
    columns: Int,
    sideGutter: Dp,
    modifier: Modifier = Modifier,
    cell: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    if (itemCount <= 0 || columns <= 0) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = sideGutter),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
    ) {
        val rows = (itemCount + columns - 1) / columns
        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing),
            ) {
                repeat(columns) { column ->
                    val index = row * columns + column
                    if (index < itemCount) {
                        cell(index, Modifier.weight(1f))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** 变身外观网格：每张卡上方先写 SmallTitle（「魔影圣衣（0-5）」），标题在卡片外、紧贴卡片上沿。 */
@Composable
private fun AppearanceSetGrid(
    sets: List<WeaponAppearanceSet>,
    columns: Int,
    sideGutter: Dp,
    modifier: Modifier = Modifier,
) {
    CellGrid(itemCount = sets.size, columns = columns, sideGutter = sideGutter, modifier = modifier) { index, cellModifier ->
        AppearanceSetCell(set = sets[index], modifier = cellModifier)
    }
}

/** 一套外观：卡片上方是居中的分档标题，卡片内左男右女两张预览图。 */
@Composable
internal fun AppearanceSetCell(
    set: WeaponAppearanceSet,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        CellTitle(text = "${set.name}（${starRangeText(set.startStar, set.endStar)}）")
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = CardCornerRadius,
            // 图片要贴到卡片边缘，内边距由内容自己加。
            insideMargin = PaddingValues(CardInset),
            colors = CardDefaults.defaultColors(),
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            // 空 onClick 只为拿按压反馈：卡片没有跳转目标。
            onClick = {},
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppearanceCardImageGap)) {
                AppearanceImage(
                    itemId = set.maleImage,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(AppearanceImageAspect),
                )
                AppearanceImage(
                    itemId = set.femaleImage,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(AppearanceImageAspect),
                )
            }
        }
    }
}

/** 一张外观预览图：先同步取缓存，没下载过的按需拉一次；失败保持空白占位。 */
@Composable
private fun AppearanceImage(
    itemId: String,
    modifier: Modifier = Modifier,
) {
    val env = LocalAppEnv.current
    val imageFile = remember(itemId) { CatalogRepository.imageFile(env, itemId) }
    var bitmap by remember(imageFile) {
        mutableStateOf<ImageBitmap?>(CatalogImages.peek(imageFile))
    }
    LaunchedEffect(imageFile) {
        // 本地没有就先按需下载一次；下载失败不阻断卡片，下次进页再补。
        if (!imageFile.exists()) CatalogRepository.ensureImage(env, itemId)
        bitmap = CatalogImages.load(imageFile)
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/** 动态图网格：与变身外观同一套排布，每张卡上方写样式名，卡内居中放动态图（单层或叠加舞台）。 */
@Composable
private fun WeaponAnimGrid(
    styles: List<WeaponAnimStyle>,
    columns: Int,
    sideGutter: Dp,
    wide: Boolean = false,
    modifier: Modifier = Modifier,
) {
    CellGrid(itemCount = styles.size, columns = columns, sideGutter = sideGutter, modifier = modifier) { index, cellModifier ->
        WeaponAnimCell(style = styles[index], wide = wide, modifier = cellModifier)
    }
}

/** 卡片上方的居中 SmallTitle：各节共用，只负责把标题水平居中（允许 `\n` 两行）。 */
@Composable
private fun CellTitle(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        SmallTitle(text = text, insideMargin = CellTitleMargin)
    }
}

/** 一种动态图样式：标题在卡片外居中，卡片内 120dp 高的方框里居中放动图（宽卡分节为 240dp 高的大框）。 */
@Composable
private fun WeaponAnimCell(
    style: WeaponAnimStyle,
    wide: Boolean = false,
    modifier: Modifier = Modifier,
) {
    WeaponAnimCard(label = style.label, modifier = modifier, wide = wide) {
        WeaponAnimStyleFrame(style = style, wide = wide) { layer, frameModifier ->
            AnimatedCardImage(
                formId = layer.animationId,
                modifier = frameModifier,
                contentDescription = style.label,
                blendMode = if (layer.additive) BlendMode.Plus else BlendMode.SrcOver,
            )
        }
    }
}

/**
 * 动态图卡外壳：上方居中标题（SmallTitle）+ 下方圆角卡，卡内是 120dp 高的方框，内容居中摆放。
 * [wide] 为 true 时用于 [com.careful.hyperfvm.compose.data.weaponGem.WeaponAnimSection.wide] 分节：
 * 卡片宽度是普通卡的两倍、画面框高度也翻倍到 240dp（见 [WeaponAnimWideSize]），
 * 方框变成「整卡宽 × 240dp」的大框，Fit 后的画面随框一起放大。
 * 页面在框里放 [AnimatedCardImage] 循环播放，导出图改放静态海报帧，卡片尺寸两边一致。
 */
@Composable
internal fun WeaponAnimCard(
    label: String,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(modifier = modifier) {
        CellTitle(text = label)
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = CardCornerRadius,
            insideMargin = PaddingValues(CardInset),
            colors = CardDefaults.defaultColors(),
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            // 空 onClick 只为拿按压反馈：卡片没有跳转目标。
            onClick = {},
        ) {
            Box(
                // 普通卡按 120dp 占高、宽卡分节按两倍（240dp）：单层样式按 sizeScale 只缩动图，叠加样式按舞台比例占满方框。
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (wide) WeaponAnimWideSize else WeaponAnimSize),
                contentAlignment = Alignment.Center,
                content = content,
            )
        }
    }
}

/**
 * 一张动态图卡片里的画面：单层样式按 [WeaponAnimStyle.sizeScale] 在 120dp 方框内居中展示
 * （让个别占比偏大的档位只缩动图、卡片尺寸不变）；[wide] 为 true（宽卡分节）时方框改为
 * 撑满卡片内容宽、高扩到 240dp × sizeScale（整卡宽 × 普通卡两倍高），画面随大框 Fit 居中放大。
 * 叠加样式铺满整框交给 [WeaponOverlayStage]。
 * 页面与导出图共用，只换渲染方式：[content] 收到每一层的 [WeaponAnimLayer] 与应占的矩形修饰
 * （由调用方按层的 `animationId` 取动图，并按 `additive` 决定是否加色混合）。
 */
@Composable
internal fun WeaponAnimStyleFrame(
    style: WeaponAnimStyle,
    wide: Boolean = false,
    content: @Composable (layer: WeaponAnimLayer, modifier: Modifier) -> Unit,
) {
    if (style.isOverlay) {
        WeaponOverlayStage(style = style, modifier = Modifier.fillMaxSize()) { layer, modifier ->
            content(layer, modifier)
        }
    } else {
        val frameModifier = if (wide) {
            Modifier
                .fillMaxWidth()
                .height(WeaponAnimWideSize * style.sizeScale)
        } else {
            Modifier.size(WeaponAnimSize * style.sizeScale)
        }
        content(style.layers.first(), frameModifier)
    }
}

/**
 * 多层动态图的叠加舞台：按 [WeaponAnimStyle.stageWidth] / [WeaponAnimStyle.stageHeight]
 * （SWF 像素）等比例 Fit 进可用区域并居中，每一层再按自己的 left / top / width / height
 * 摆成对应宽高比的矩形。层动图在 [AnimatedCardImage] / [AnimatedCardPoster] 里按公共画布
 * Fit，容器宽高比与该层可见像素并集一致时画面恰好填满该矩形，叠起来就是游戏里的相对位置。
 */
@Composable
internal fun WeaponOverlayStage(
    style: WeaponAnimStyle,
    modifier: Modifier = Modifier,
    layer: @Composable (layer: WeaponAnimLayer, modifier: Modifier) -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            style.layers.forEach { item ->
                layer(item, Modifier.fillMaxSize())
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val stageWidth = style.stageWidth
        val stageHeight = style.stageHeight
        if (width <= 0 || height <= 0 || stageWidth <= 0f || stageHeight <= 0f || measurables.size != style.layers.size) {
            return@Layout layout(width, height) {}
        }
        val fit = min(width / stageWidth, height / stageHeight)
        val originX = (width - stageWidth * fit) * 0.5f
        val originY = (height - stageHeight * fit) * 0.5f
        val placeables = style.layers.mapIndexed { index, item ->
            val layerWidth = (item.width * fit).roundToInt().coerceAtLeast(1)
            val layerHeight = (item.height * fit).roundToInt().coerceAtLeast(1)
            measurables[index].measure(Constraints.fixed(layerWidth, layerHeight))
        }
        layout(width, height) {
            style.layers.forEachIndexed { index, item ->
                val x = (originX + item.left * fit).roundToInt()
                val y = (originY + item.top * fit).roundToInt()
                placeables[index].placeRelative(x, y)
            }
        }
    }
}
