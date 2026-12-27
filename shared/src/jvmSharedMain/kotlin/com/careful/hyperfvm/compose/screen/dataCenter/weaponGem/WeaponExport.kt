package com.careful.hyperfvm.compose.screen.dataCenter.weaponGem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.image.AnimatedCardPoster
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalogDataVersion
import com.careful.hyperfvm.compose.data.cardanim.CardAnimPoster
import com.careful.hyperfvm.compose.data.cardanim.CardAnimations
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.data.settings.AppSettings
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAnimSection
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearance
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearanceData
import com.careful.hyperfvm.compose.data.weaponGem.WeaponDetail
import com.careful.hyperfvm.compose.data.weaponGem.WeaponGemData
import com.careful.hyperfvm.compose.data.weaponGem.WeaponMissingDataImage
import com.careful.hyperfvm.compose.data.weaponGem.WeaponStatRow
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.ComposableImageRenderer
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.cardDetail.ContentSidePadding
import com.careful.hyperfvm.compose.screen.cardDetail.ExportColumnGap
import com.careful.hyperfvm.compose.screen.cardDetail.ExportSideColumnWidth
import com.careful.hyperfvm.compose.screen.cardDetail.ExportStatsColumnWidth
import com.careful.hyperfvm.compose.screen.cardDetail.StatCellMinWidth
import com.careful.hyperfvm.compose.screen.cardDetail.StatCellTextPadding
import com.careful.hyperfvm.compose.screen.cardDetail.StatHeaderText
import com.careful.hyperfvm.compose.screen.cardDetail.StatsSidePadding
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.ic_rodent
import com.careful.hyperfvm.compose.ui.LocalInOverlayPanel
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_SYSTEM
import com.careful.hyperfvm.compose.ui.theme.HyperFVMTheme
import com.careful.hyperfvm.compose.ui.theme.keyColorFor
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 宽屏表格的格子间距：17 个等级列横排时收紧缝隙，把宽度留给数据格。 */
private val WeaponExportCellGap = 4.dp

/** 导出图的行高：与页面宽屏数据表的行高一致（行头宝石图按原始尺寸 70dp）。 */
private val WeaponExportRowHeight = WeaponTableRowHeight

/** 导出图的像素密度：固定 3x，不随窗口缩放与系统字体大小变化。 */
private const val WeaponExportDensity = 3f

/** 导出图缓存的子目录名：与 FileProvider 的 `card_exports/` 路径一致（防御卡与武器共用）。 */
private const val WeaponExportCacheDirName = "card_exports"

/** 旧导出图的保留时长：超过 24 小时的缓存文件在下次导出时清理。 */
private const val WeaponOldExportAgeMillis = 24L * 60 * 60 * 1000

/** 顶部水印的图标与文字规格：与防御卡导出图同一套视觉。 */
private val WeaponWatermarkIconSize = 32.dp
private val WeaponWatermarkIconCornerRadius = 8.dp
private val WeaponWatermarkGlyphSize = 20.dp
private val WeaponWatermarkTitleSize = 22.sp
private val WeaponWatermarkVersionSize = 16.sp
private val WeaponWatermarkSidePadding = 24.dp
private val WeaponWatermarkVerticalPadding = 14.dp

/**
 * 导出长图的完整内容：上方两栏——左栏「基本资料」（武器图 → 基础信息 → 续费卡 → 可镶嵌的宝石），
 * 右栏「各种数据」（宽屏转置数据表 + 附加说明）；下方「变身外观」与动态图各节
 * （仅收录了外显数据的武器有，见 [WeaponExportAppearanceSections]）。
 *
 * 与页面不同，这里不使用 `LazyColumn`、不读取窗口尺寸，也不挂任何跳转回调：
 * 内容一次性铺开，由离屏渲染器按实际高度测量后画到一张 PNG 上。
 * 左栏沿用手机竖屏宽度（[ExportSideColumnWidth]），右栏按宽屏布局排布（17 个等级列横向铺开），
 * 列宽 [statsColumnWidth] 由数值实测决定；右栏的「附加说明」卡片按双列瀑布流铺开。
 * 下方的外观与动态图各节横跨整张导出图宽度，按自然卡宽动态多列，每行卡片居中排布。
 * 整张长图最上方是一条完全不透明的顶部水印。
 */
@Composable
internal fun WeaponExportContent(
    detail: WeaponDetail,
    statsColumnWidth: Dp = ExportStatsColumnWidth,
    appearance: WeaponAppearance? = null,
    animPosters: Map<String, CardAnimPoster> = emptyMap(),
) {
    val canvasWidth = ExportSideColumnWidth + ExportColumnGap + statsColumnWidth
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        WeaponExportBrandBar()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
        ) {
            Column(modifier = Modifier.width(ExportSideColumnWidth)) {
                WeaponExportBaseSection(detail)
            }
            Spacer(modifier = Modifier.width(ExportColumnGap))
            Column(modifier = Modifier.width(statsColumnWidth)) {
                WeaponExportStatsSection(detail)
            }
        }
        if (appearance != null) {
            WeaponExportAppearanceSections(
                appearance = appearance,
                canvasWidth = canvasWidth,
                animPosters = animPosters,
            )
        }
    }
}

/**
 * 导出图下方的「变身外观」与动态图各节：横跨整张导出图宽度，
 * 与页面宽屏布局同一套网格（[naturalGridLayout]），外观卡按 300dp、动态图卡按 180dp 自然宽铺开；
 * 标了 [WeaponAnimSection.wide] 的分节（横向很长的子弹动画）卡宽按双倍算 372dp、画面框高 240dp，
 * 页面窄屏下占满整行的同一张卡在这里每行按导出宽度铺多列。
 * 卡数（3 / 6 / 5 张等）撑不满整行，统一走 [ExportCenteredGrid] 每行居中，不左对齐。
 * 动态图是动图，静态导出用 [CardAnimPoster] 的代表帧代替循环播放（超级武器的器灵 / 子弹动画
 * 按帧标签跳过「出现 / 出生」等召唤前缀，取待机或攻击 / 爆炸段的画面，普通子弹仍取第 0 帧；
 * 多层样式的每一层各取一张，再由 [WeaponAnimStyleFrame] 按舞台叠加）；个别图没取到海报帧时卡内留空。
 */
@Composable
private fun WeaponExportAppearanceSections(
    appearance: WeaponAppearance,
    canvasWidth: Dp,
    animPosters: Map<String, CardAnimPoster>,
) {
    val appearanceLayout = remember(canvasWidth) {
        naturalGridLayout(
            availableWidth = canvasWidth,
            cardWidth = AppearanceCardNaturalWidth,
            spacing = GridSpacing,
            minGutter = GridSpacing,
        )
    }
    val animLayout = remember(canvasWidth) {
        naturalGridLayout(
            availableWidth = canvasWidth,
            cardWidth = AnimCardNaturalWidth,
            spacing = GridSpacing,
            minGutter = GridSpacing,
        )
    }
    val animWideLayout = remember(canvasWidth) {
        naturalGridLayout(
            availableWidth = canvasWidth,
            cardWidth = AnimWideCardNaturalWidth,
            spacing = GridSpacing,
            minGutter = GridSpacing,
        )
    }
    val lastSectionIndex = appearance.sections.lastIndex
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
    ) {
        if (appearance.sets.isNotEmpty()) {
            LineSectionTitle(
                text = "变身外观",
                horizontalPadding = appearanceLayout.sideGutter,
                verticalPadding = AppearanceTitleVerticalPadding,
            )
            ExportCenteredGrid(
                itemCount = appearance.sets.size,
                columns = appearanceLayout.columns,
                cardWidth = AppearanceCardNaturalWidth,
                sideGutter = appearanceLayout.sideGutter,
                modifier = Modifier.padding(bottom = AppearanceSectionGap),
            ) { index, cellModifier ->
                AppearanceSetCell(set = appearance.sets[index], modifier = cellModifier)
            }
        }
        appearance.sections.forEachIndexed { index, section ->
            val sectionWide = section.wide
            // 宽卡分节按 372dp 自然宽铺列，其余节按 180dp。
            val sectionLayout = if (sectionWide) animWideLayout else animLayout
            LineSectionTitle(
                text = section.title,
                horizontalPadding = sectionLayout.sideGutter,
                verticalPadding = AppearanceTitleVerticalPadding,
            )
            ExportCenteredGrid(
                itemCount = section.styles.size,
                columns = sectionLayout.columns,
                cardWidth = if (sectionWide) AnimWideCardNaturalWidth else AnimCardNaturalWidth,
                sideGutter = sectionLayout.sideGutter,
                modifier = if (index != lastSectionIndex) {
                    Modifier.padding(bottom = AppearanceSectionGap)
                } else {
                    Modifier
                },
            ) { styleIndex, cellModifier ->
                val style = section.styles[styleIndex]
                WeaponAnimCard(label = style.label, modifier = cellModifier, wide = sectionWide) {
                    WeaponAnimStyleFrame(style = style, wide = sectionWide) { layer, frameModifier ->
                        AnimatedCardPoster(
                            poster = animPosters[layer.animationId],
                            modifier = frameModifier,
                            contentDescription = style.label,
                            blendMode = if (layer.additive) BlendMode.Plus else BlendMode.SrcOver,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 导出图的外观 / 动态图网格：每张卡固定按自然宽 [cardWidth] 铺开，每行居中排布。
 *
 * 卡片按固定列数分行，不足一行时右侧不再补空位：整行用
 * [Arrangement.spacedBy]（带 [Alignment.CenterHorizontally]）居中，排满的行总宽
 * 正好等于 [naturalGridLayout] 算出的内容宽，左右边距与页面宽屏一致。
 */
@Composable
private fun ExportCenteredGrid(
    itemCount: Int,
    columns: Int,
    cardWidth: Dp,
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
            val first = row * columns
            val count = minOf(columns, itemCount - first)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing, Alignment.CenterHorizontally),
            ) {
                repeat(count) { column ->
                    cell(first + column, Modifier.width(cardWidth))
                }
            }
        }
    }
}

/**
 * 导出长图顶部的品牌水印：左侧是 App 图标与「HyperFVM - 武器宝石全能数据库」，
 * 右侧是数据来源与当前数据库版本。
 */
@Composable
private fun WeaponExportBrandBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WeaponWatermarkSidePadding, vertical = WeaponWatermarkVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(WeaponWatermarkIconSize)
                .clip(RoundedCornerShape(WeaponWatermarkIconCornerRadius))
                .background(MiuixTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier.size(WeaponWatermarkGlyphSize),
                painter = painterResource(Res.drawable.ic_rodent),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
            )
        }
        Text(
            text = "HyperFVM - 武器宝石全能数据库",
            modifier = Modifier.padding(start = 12.dp),
            color = MiuixTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            fontSize = WeaponWatermarkTitleSize,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "数据来自So陌路の，数据库版本：$CardCatalogDataVersion",
            modifier = Modifier.padding(start = 12.dp),
            color = MiuixTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Medium,
            fontSize = WeaponWatermarkVersionSize,
            maxLines = 1,
        )
    }
}

/** 「基本资料」一整栏：与页面同一套卡片，直接铺开（导出图没有折叠与懒加载）。 */
@Composable
private fun WeaponExportBaseSection(detail: WeaponDetail) {
    LineSectionTitle(text = "基本资料", horizontalPadding = ContentSidePadding)
    WeaponHeroImage(
        image = detail.image,
        name = detail.name,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 12.dp),
    )
    SmallTitle("基础信息")
    WeaponBaseInfoCard(detail)
    if (detail.renewal30Days.isNotEmpty() || detail.renewalPermanent.isNotEmpty()) {
        WeaponRenewalCards(detail)
    }
    if (detail.gems.isNotEmpty()) {
        SmallTitle("可镶嵌的宝石")
        detail.gems.forEach { gem ->
            WeaponGemCardRow(
                name = gem.name,
                description = gem.description,
                image = gem.image,
                modifier = Modifier
                    .padding(horizontal = ContentSidePadding)
                    .padding(bottom = 10.dp),
            )
        }
    }
}

/** 「各种数据」一整栏：宽屏转置数据表 + 有则附上的「附加说明」（卡片双列瀑布流）。 */
@Composable
private fun WeaponExportStatsSection(detail: WeaponDetail) {
    LineSectionTitle(text = "各种数据", horizontalPadding = ContentSidePadding)
    if (detail.stats.isNotEmpty()) {
        WeaponExportStatsTable(detail.stats)
    }
    if (detail.notes.isNotEmpty()) {
        SmallTitle("附加说明")
        WeaponNoteCards(notes = detail.notes)
    }
}

/**
 * 导出图的宽屏数据表：第一行是「等级 + 无宝石 / 0~15 级列头格」，
 * 往下每条数据各占一行、行首是宝石图 + 数据名；所有等级横向铺开，数据格与列头格逐列对齐。
 * 左侧行头列左右留白对称、靠左对齐；左上角「等级」保持居中；
 * 缺数据的格画占位图 `card_data_x`（[WeaponStatValueCell]），导出图与页面一致。
 */
@Composable
private fun WeaponExportStatsTable(stats: List<WeaponStatRow>) {
    val normalColors = CardDefaults.defaultColors()
    val labelWidth = rememberWeaponExportLabelWidth(stats)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StatsSidePadding)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(WeaponExportCellGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(WeaponExportCellGap),
        ) {
            StatHeaderText(
                text = WeaponLevelHeader,
                modifier = Modifier.width(labelWidth),
                height = WeaponExportRowHeight,
            )
            WeaponLevelLabels.indices.forEach { index ->
                WeaponLevelCell(
                    index = index,
                    modifier = Modifier.weight(1f),
                    height = WeaponExportRowHeight,
                )
            }
        }
        stats.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WeaponExportCellGap),
            ) {
                WeaponStatRowHeader(
                    row = row,
                    modifier = Modifier.width(labelWidth),
                )
                WeaponLevelLabels.indices.forEach { index ->
                    WeaponStatValueCell(
                        value = row.values.getOrElse(index) { WeaponGemData.MissingValue },
                        modifier = Modifier.weight(1f),
                        colors = normalColors,
                        height = WeaponExportRowHeight,
                    )
                }
            }
        }
    }
}

/**
 * 导出图宽屏表左侧行头列的宽度：与页面同一口径，左右留白 + 宝石图 + 间距 + 最长数据名的自然宽度，
 * 固定按 1x 密度测量，与导出图「固定 3x、不随系统字体缩放」的口径一致。
 */
@Composable
private fun rememberWeaponExportLabelWidth(stats: List<WeaponStatRow>): Dp {
    val textMeasurer = rememberTextMeasurer()
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    val detailFontSize = MiuixTheme.textStyles.body2.fontSize
    return remember(stats, fontSize, detailFontSize) {
        measureWeaponRowHeaderWidth(
            labels = stats.map { it.title },
            textMeasurer = textMeasurer,
            fontSize = fontSize,
            detailFontSize = detailFontSize,
            density = Density(1f, 1f),
        )
    }
}

/**
 * 导出图「各种数据」列的逻辑宽度：由数据表实测决定。
 *
 * 等级最多 17 列（无宝石 + 0~15 级，0~15 级画星级图），每格按导出字号（title4 Medium）
 * 实测最长的数值与「无宝石」，再加上文字留白与最小格宽；整列宽 = 版心留白 + 左侧行头列 +
 * 各等级数据格 + 格子间距
 * （行头与 17 个数据格之间共 17 条缝隙）。左侧行头列与页面同一口径、左右留白对称并紧贴最长数据名。
 * 不需要那么宽时不低于 [ExportStatsColumnWidth]；
 * 没有详情或没有数据时同样退回 [ExportStatsColumnWidth]。
 *
 * 测量固定用 1x 密度、1 倍字体缩放，与导出图自身「固定 3x、不随系统字体缩放」的口径一致。
 */
@Composable
internal fun rememberWeaponExportStatsColumnWidth(detail: WeaponDetail?): Dp {
    if (detail == null || detail.stats.isEmpty()) return ExportStatsColumnWidth
    val textMeasurer = rememberTextMeasurer()
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    val detailFontSize = MiuixTheme.textStyles.body2.fontSize
    return remember(detail, fontSize, detailFontSize) {
        val baseDensity = Density(1f, 1f)
        // 数值格实际用常规字重渲染，按更宽的 Medium 量宽就同时覆盖两者。
        val style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Medium)
        // 缺数据格画占位图、不写横杠，不参与文字测宽。
        val samples = detail.stats.flatMap { row ->
            row.values.filter { it != WeaponGemData.MissingValue }
        } + WeaponLevelLabels.first()
        val widest = samples.maxOfOrNull { text ->
            textMeasurer.measure(
                text = text,
                style = style,
                maxLines = 1,
                softWrap = false,
                density = baseDensity,
            ).size.width
        } ?: 0
        val cellWidth = (with(baseDensity) { widest.toDp() } + StatCellTextPadding * 2)
            .coerceAtLeast(StatCellMinWidth)
        val labelWidth = measureWeaponRowHeaderWidth(
            labels = detail.stats.map { it.title },
            textMeasurer = textMeasurer,
            fontSize = fontSize,
            detailFontSize = detailFontSize,
            density = baseDensity,
        )
        val tableWidth = StatsSidePadding * 2 +
            labelWidth +
            cellWidth * WeaponLevelLabels.size +
            WeaponExportCellGap * WeaponLevelLabels.size
        tableWidth.coerceAtLeast(ExportStatsColumnWidth)
    }
}

/**
 * 把一把武器的完整详情（基本资料 + 各种数据 + 附加说明 + 外观&子弹）离屏渲染成一张两栏宽屏长图。
 *
 * 主题固定为浅色，但跟随用户设置的主题样式：开了 Monet 的走 Monet 浅色，
 * 否则走 miuix 静态浅色；高斯模糊与界面缩放都关掉，保证不同设备上排版一致。
 * 输出无损 PNG，落在缓存目录的 `card_exports` 下，每次导出顺手清理 24 小时前的旧图。
 *
 * 组合前先把所有会出现的图片（武器图、宝石图、表头里的宝石图、缺数据格的占位图、外观套装图）并行解码进
 * 各自的缓存，预热动态图（含叠加样式的每一层）并取好静态海报帧：`PackImage` / 外观图首次组合只同步取 `peek`，
 * 缓存未命中时会先画空位并异步加载，离屏渲染在首次组合就截图，不预热会得到没有图的导出图。
 *
 * 渲染失败或产物为空时删掉残缺文件并返回 null。
 */
internal suspend fun exportWeaponImage(
    renderer: ComposableImageRenderer,
    env: AppEnv,
    settings: AppSettings,
    detail: WeaponDetail,
    statsColumnWidth: Dp = ExportStatsColumnWidth,
): File? {
    warmUpWeaponExportImages(detail)
    // 只有收录了外显数据的武器追加下方的外观与动态图各节，没数据时导出图与原先完全一致。
    val appearance = WeaponAppearanceData.appearanceOf(detail.image)
    val animPosters = if (appearance != null) {
        warmUpWeaponExportAppearance(env, appearance)
    } else {
        emptyMap()
    }
    val monet = settings.colorMode in COLOR_MODE_MONET_SYSTEM..COLOR_MODE_MONET_DARK
    val exportColorMode = if (monet) COLOR_MODE_MONET_LIGHT else COLOR_MODE_LIGHT
    // 导出图不开模糊（画面上没有可模糊的底层），界面缩放归 1 保证两栏排版稳定。
    val exportSettings = settings.copy(
        colorMode = exportColorMode,
        enableBlur = false,
        uiScale = 1f,
    )
    val now = System.currentTimeMillis()
    val outputDir = File(env.cacheDir, WeaponExportCacheDirName)
    val output = File(outputDir, "weapon_${detail.image}_$now.png")
    withContext(Dispatchers.IO) {
        outputDir.mkdirs()
        val expireBefore = now - WeaponOldExportAgeMillis
        outputDir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < expireBefore) file.delete()
        }
    }
    val canvasWidth = ExportSideColumnWidth + ExportColumnGap + statsColumnWidth
    val ok = renderer.render(
        widthPx = (canvasWidth.value * WeaponExportDensity).toInt(),
        density = WeaponExportDensity,
        outputPath = output.absolutePath,
    ) {
        HyperFVMTheme(
            colorMode = exportColorMode,
            keyColor = keyColorFor(settings.keyColorIndex),
            paletteStyle = settings.paletteStyle,
            colorSpec = settings.colorSpec,
        ) {
            CompositionLocalProvider(
                LocalAppSettings provides exportSettings,
                LocalAppEnv provides env,
                // 离屏渲染走软件 Canvas，Android 的软件 Canvas 不支持 squircle 的 AGSL RuntimeShader，
                // 导出图改用普通圆角矩形（几何样式与屏幕基本一致）。
                LocalSquircleEnabled provides false,
                LocalInOverlayPanel provides true,
            ) {
                WeaponExportContent(
                    detail = detail,
                    statsColumnWidth = statsColumnWidth,
                    appearance = appearance,
                    animPosters = animPosters,
                )
            }
        }
    }
    val success = ok && output.exists() && output.length() > 0
    if (!success) {
        env.log("WeaponExport", "export failed: ok=$ok, exists=${output.exists()}, length=${output.length()}")
        output.delete()
    }
    return if (success) output else null
}

/**
 * 预热导出内容里会用到的全部数据包图片：武器主图、可镶嵌宝石的图、数据表头里的宝石图、
 * 等级格的 0~15 星星级图，以及缺数据格用的占位图 `card_data_x`（有缺数据格时才预热）。
 * 解码失败返回 null 不抛异常，缺图的格子照常显示空位。
 */
private suspend fun warmUpWeaponExportImages(detail: WeaponDetail) {
    val ids = buildSet {
        add(detail.image)
        detail.gems.forEach { gem -> add(gem.image) }
        detail.stats.forEach { row -> add(row.gemImage) }
        // 等级格复用防御卡星级数据表的 star_image_0..15，离屏首帧就要取到。
        (0..15).forEach { level -> add("star_image_$level") }
        // 缺数据格画占位图 card_data_x，离屏首帧同样要取到。
        if (detail.stats.any { row -> row.values.any { it == WeaponGemData.MissingValue } }) {
            add(WeaponMissingDataImage)
        }
    }
    val validIds = ids.filter { it.isNotBlank() }
    coroutineScope {
        validIds.map { id -> async { runCatching { PackImages.load(id) } } }.awaitAll()
    }
}

/**
 * 预热导出图「外观&子弹」版块：
 * - 变身外观的套装图先确保落盘并解码进 [CatalogImages]，离屏首帧才能同步取到图；
 * - 动态图（含叠加样式的每一层）静态导出用 [CardAnimations.loadPoster] 挑代表帧作海报
 *   （按帧标签跳过召唤 / 等待前缀，见 [CardAnimations.selectPosterFrame]），返回「动图 id → 海报帧」；
 *   单张失败只是卡内留空，不阻断整张导出图。
 */
private suspend fun warmUpWeaponExportAppearance(
    env: AppEnv,
    appearance: WeaponAppearance,
): Map<String, CardAnimPoster> = coroutineScope {
    val imageIds = appearance.sets.flatMap { set -> listOf(set.maleImage, set.femaleImage) }
    val imageJobs = imageIds.map { id ->
        async {
            runCatching {
                val file = CatalogRepository.imageFile(env, id)
                if (!file.exists()) CatalogRepository.ensureImage(env, id)
                CatalogImages.load(file)
            }
        }
    }
    val posterJobs = appearance.animationIds.distinct().map { animationId ->
        async {
            val poster = runCatching { CardAnimations.loadPoster(env, animationId) }.getOrNull()
            animationId to poster
        }
    }
    imageJobs.awaitAll()
    posterJobs.awaitAll()
        .mapNotNull { (id, poster) -> poster?.let { id to it } }
        .toMap()
}
