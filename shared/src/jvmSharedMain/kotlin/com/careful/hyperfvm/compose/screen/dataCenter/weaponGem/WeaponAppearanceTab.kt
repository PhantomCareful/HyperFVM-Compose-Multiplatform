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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.image.AnimatedCardImage
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearance
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearanceSet
import com.careful.hyperfvm.compose.data.weaponGem.WeaponBulletStyle
import com.careful.hyperfvm.compose.data.weaponGem.starRangeText
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 网格列间距、卡片之间与页面左右两侧的间距：与婚礼页同一套节奏。 */
internal val GridSpacing = 12.dp

/** 卡片内容的内缩：外观卡里的图片与子弹卡里的动图都按 6dp 贴边。 */
private val CardInset = 6.dp

/** 外观卡内男女两张预览图之间的间距：与婚礼页一致。 */
private val AppearanceCardImageGap = 4.dp

/** 手机竖屏的固定列数：变身外观与子弹样式都每行两个。 */
private const val PortraitColumns = 2

/** 预览图的宽高比（142×184），图片按它占位。 */
private const val AppearanceImageAspect = 142f / 184f

/** 宽屏下一张外观卡按原始尺寸展示的宽度：两张 142dp 预览图 + 中间 4dp + 两侧各 6dp 留白。 */
internal val AppearanceCardNaturalWidth = 300.dp

/**
 * 宽屏下一张子弹卡按自然尺寸展示的宽度：120dp 动图 + 两侧各 6dp 卡片内缩，
 * 再多留一段让 14sp 的「魔影圣衣（10-15）」「天神之影（0-5）」这类标题保持单行。
 */
internal val BulletCardNaturalWidth = 180.dp

/** 卡片圆角，与婚礼页的预览卡一致。 */
private val CardCornerRadius = 16.dp

/**
 * 卡片上方 SmallTitle 的内缩：标题整体居中显示，上下沿用 miuix 默认的 8dp，
 * 水平只留 8dp 防窄卡片里的标题换行。
 */
private val CellTitleMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp)

/** 两个分节标题的上下留白。 */
internal val AppearanceTitleVerticalPadding = 8.dp

/** 变身外观与子弹样式两节之间的间距。 */
internal val AppearanceSectionGap = 12.dp

/** 子弹动图的固定展示尺寸：120dp 见方，各档子弹统一按此方框 Fit 居中。 */
internal val WeaponBulletAnimSize = 120.dp

/**
 * 「外观&子弹」版块（海神镖枪 / 7 周年版 / 宙斯神弩 / 星之神杖有数据，其余武器不显示）。
 *
 * 自上而下两节，分节标题都是带两侧细线的 [LineSectionTitle]：
 * 1. 「--变身外观--」：每行两张卡（宽屏按自然宽度多列，卡宽 300dp），卡上方写
 *    「魔影圣衣（0-5）」这类 SmallTitle（单星档写作「天神之影（15）」）；卡内左右并排男女两套外观，
 *    布局与婚礼页的套装卡一致。
 * 2. 「--子弹样式--」：与变身外观同一套网格结构，每张卡上方写「无宝石 / 魔影圣衣（0-5）」，
 *    卡内居中展示 120dp 见方的子弹动图；手机竖屏每行两张，宽屏按自然宽度动态多列。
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
        val bulletLayout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = BulletCardNaturalWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        val appearanceColumns = appearanceLayout?.columns ?: PortraitColumns
        val appearanceGutter = appearanceLayout?.sideGutter ?: GridSpacing
        val bulletColumns = bulletLayout?.columns ?: PortraitColumns
        val bulletGutter = bulletLayout?.sideGutter ?: GridSpacing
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
            if (appearance.bullets.isNotEmpty()) {
                item(key = "bulletTitle") {
                    LineSectionTitle(
                        text = "子弹样式",
                        horizontalPadding = bulletGutter,
                        verticalPadding = AppearanceTitleVerticalPadding,
                    )
                }
                item(key = "bulletGrid") {
                    BulletStyleGrid(
                        bullets = appearance.bullets,
                        columns = bulletColumns,
                        sideGutter = bulletGutter,
                    )
                }
            }
        }
    }
}

/**
 * 等宽单元格网格：每行 [columns] 个，逐行平分宽度，最后一行不足时右侧补空位。
 * 变身外观与子弹样式共用这一套排布，行距与列距都是 [GridSpacing]。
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

/** 子弹样式网格：与变身外观同一套排布，每张卡上方写样式名，卡内居中放 120dp 动图。 */
@Composable
private fun BulletStyleGrid(
    bullets: List<WeaponBulletStyle>,
    columns: Int,
    sideGutter: Dp,
    modifier: Modifier = Modifier,
) {
    CellGrid(itemCount = bullets.size, columns = columns, sideGutter = sideGutter, modifier = modifier) { index, cellModifier ->
        BulletStyleCell(bullet = bullets[index], modifier = cellModifier)
    }
}

/** 卡片上方的居中 SmallTitle：两节共用，只负责把标题水平居中。 */
@Composable
private fun CellTitle(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        SmallTitle(text = text, insideMargin = CellTitleMargin)
    }
}

/** 一种子弹样式：标题在卡片外居中，卡片内固定 120dp 高的方框里居中放动图；按 [WeaponBulletStyle.sizeScale] 只缩动图，卡片尺寸与其它档一致。 */
@Composable
private fun BulletStyleCell(
    bullet: WeaponBulletStyle,
    modifier: Modifier = Modifier,
) {
    WeaponBulletCard(label = bullet.label, modifier = modifier) {
        AnimatedCardImage(
            formId = bullet.animationId,
            // 个别在画布里占比偏大的档位（如无宝石子弹）按 sizeScale 只缩动图，卡片尺寸不变。
            modifier = Modifier.size(WeaponBulletAnimSize * bullet.sizeScale),
            contentDescription = bullet.label,
        )
    }
}

/**
 * 子弹卡外壳：上方居中标题（SmallTitle）+ 下方圆角卡，卡内是固定 120dp 高的方框，内容居中摆放。
 * 页面在框里放 [AnimatedCardImage] 循环播放，导出图改放静态海报帧，卡片尺寸两边一致。
 */
@Composable
internal fun WeaponBulletCard(
    label: String,
    modifier: Modifier = Modifier,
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
                // 固定按 120dp 占高：无宝石动图单独缩小后卡片高度仍与其它卡对齐。
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WeaponBulletAnimSize),
                contentAlignment = Alignment.Center,
                content = content,
            )
        }
    }
}
