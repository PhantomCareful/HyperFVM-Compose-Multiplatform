package com.careful.hyperfvm.compose.screen.dataCenter.weaponGem

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerActionsSheet
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerItem
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardanim.CardAnimations
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.weaponGem.WeaponAppearanceData
import com.careful.hyperfvm.compose.data.weaponGem.WeaponDetail
import com.careful.hyperfvm.compose.data.weaponGem.WeaponGemData
import com.careful.hyperfvm.compose.data.weaponGem.WeaponMissingDataImage
import com.careful.hyperfvm.compose.data.weaponGem.WeaponNoteSection
import com.careful.hyperfvm.compose.data.weaponGem.WeaponStatRow
import com.careful.hyperfvm.compose.data.weaponGem.detailOf
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.rememberComposableImageRenderer
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.cardDetail.ContentSidePadding
import com.careful.hyperfvm.compose.screen.cardDetail.NoteSectionCard
import com.careful.hyperfvm.compose.screen.cardDetail.StatCellGap
import com.careful.hyperfvm.compose.screen.cardDetail.StatCellTextPadding
import com.careful.hyperfvm.compose.screen.cardDetail.StatHeaderText
import com.careful.hyperfvm.compose.screen.cardDetail.StatHorizontalScroll
import com.careful.hyperfvm.compose.screen.cardDetail.StatLabelCell
import com.careful.hyperfvm.compose.screen.cardDetail.StatStarCell
import com.careful.hyperfvm.compose.screen.cardDetail.StatTableRowHeight
import com.careful.hyperfvm.compose.screen.cardDetail.StatValueCell
import com.careful.hyperfvm.compose.screen.cardDetail.StatsSidePadding
import com.careful.hyperfvm.compose.screen.cardDetail.rememberStatCellWidth
import com.careful.hyperfvm.compose.screen.cardDetail.useRowDirectionTable
import com.careful.hyperfvm.compose.ui.AppBottomBar
import com.careful.hyperfvm.compose.ui.AppBottomBarItem
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.TagLabel
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/**
 * 武器主图的展示尺寸：图床武器图统一 70×70，按原始像素尺寸展示（像素数当 dp 用），不缩放。
 */
internal val WeaponHeroImageSize = 70.dp

/**
 * 宝石图的展示尺寸：数据包里的宝石图取 0x14 低清版（44×44，无四周透明留白），
 * 按原始像素尺寸展示（像素数当 dp 用）。宝石表头与宽屏行头共用这一个尺寸。
 */
internal val WeaponGemImageSize = 44.dp

/** 类型气泡距基础信息卡右上角的内缩：与左侧标题的内容边距（16dp）一致。 */
private val WeaponTypeBadgeInset = 16.dp

/** 类型气泡占用的横向宽度：在原先 12dp 内缩的基础上随内缩加 4dp，给武器名留 6dp 间隙。 */
private val WeaponTypeBadgeGap = 66.dp

/** 表格首列 / 左上角格的标题：与星级表、品阶表同一口径。 */
internal const val WeaponLevelHeader = "等级"

/** 等级列：无宝石基准 + 0~15 级（共 17 格），0~15 级画防御卡星级数据表同款星级图。 */
internal val WeaponLevelLabels: List<String> = listOf("无宝石") + (0..15).map { it.toString() }

/**
 * 手机竖屏表头里宝石图与数据名的间距，以及标题行占的高度：
 * 单行标题 30dp，带 `\n` 限定说明的两行标题 40dp（放得下 title4 与 body2 两行）。
 */
private val WeaponStatHeaderGap = 2.dp
private val WeaponStatHeaderTitleHeight = 30.dp
private val WeaponStatHeaderTitleTwoLineHeight = 40.dp

/**
 * 宽屏转置表行头行首的宝石图与数据名间距。
 */
private val WeaponRowHeaderImageGap = 8.dp

/**
 * 行头列的左右留白：与数值格的文字留白同一口径，左侧与右侧对称，
 * 列宽只额外加取整余量，不再像早期居中版那样在两侧堆出多余空白。
 */
private val WeaponRowHeaderSidePadding = StatCellTextPadding

/** 行头列宽的取整余量：贴着自然字宽走，只留极小一点防止测量取整造成缩字。 */
private val WeaponRowHeaderTextSlack = 2.dp

/**
 * 宽屏转置表的数据行高：行头的宝石图按原始尺寸 44dp 展示，上下各留 4dp，
 * 数值格与行头同高逐行对齐。导出图的宽表沿用同一口径。
 */
internal val WeaponTableRowHeight = WeaponGemImageSize + 8.dp

/**
 * 缺数据格占位图（`card_data_x`，数据包里是 44×44 的红叉）的展示尺寸：
 * 画 24dp 与 title4 的数值文字大小相近，不会把数据格撑满。
 */
private val WeaponMissingImageSize = 24.dp

/** 详情页的版块；[Appearance]（外观&子弹）只在收录了外显数据的武器上出现。 */
private enum class WeaponDetailTab(val label: String) {
    Base("基本资料"),
    Stats("各种数据"),
    Appearance("外观&子弹"),
}

/** 所有武器都有的两项；有外显数据的武器在后面补上「外观&子弹」。 */
private val BaseWeaponDetailTabs: List<WeaponDetailTab> = listOf(
    WeaponDetailTab.Base,
    WeaponDetailTab.Stats,
)

/**
 * 版块对应的底栏项：与防御卡详情页同一套图标（基础 24dp + 玻璃 28dp），换主题时底栏样式完全一致。
 */
private fun WeaponDetailTab.bottomBarItem(): AppBottomBarItem = when (this) {
    WeaponDetailTab.Base -> AppBottomBarItem(label, AppIcons.Album, AppIcons.GlassAlbum)
    WeaponDetailTab.Stats -> AppBottomBarItem(label, AppIcons.Notes, AppIcons.GlassNotes)
    WeaponDetailTab.Appearance -> AppBottomBarItem(label, AppIcons.Create, AppIcons.GlassCreate)
}

/**
 * 单把武器的数据详情页。
 *
 * 布局参照防御卡详情页：顶栏固定小标题，底栏切成「基本资料」与「各种数据」两版块，
 * 收录了外显数据的武器（四把主武器与诸神之盾 / 主宰之盾 / 荆棘玫瑰 / 国王披萨盾）再补一个「外观&子弹」版块。
 * 内容从静态的 [WeaponGemData] 按武器图 id 取，目录页点卡时只把这张图传进来；
 * 还没收录详情的武器显示一句居中提示。
 *
 * 「基本资料」自上而下：武器静态图 → 基础信息（名称 / 描述 + 右上角类型气泡）→
 * 30 天 / 永久续费卡（没有价格的卡不显示）→ 可镶嵌的宝石（与目录页同一张卡）。
 * 「各种数据」只有一张表：手机竖屏等级做左侧固定列，每条数据一列、表头（宝石图在上
 * 数据名在下）吸顶停在顶栏下方；宽屏整表转置、行头行首是宝石图。表下方是「附加说明」，
 * 每颗宝石一张卡：手机竖屏单列，宽屏双列瀑布流；宝石 11~15 级这类没有数据的格画
 * 数据包里的占位图 `card_data_x`（[WeaponMissingDataImage]），不写横杠。
 * 「外观&子弹」见 [WeaponAppearanceTab]：变身外观的静态图与各节动态图（单层或按舞台叠加）。
 * 右上角导出按钮把「基本资料 / 各种数据」（有外显数据时连同下方的「变身外观」与动态图各节）
 * 离屏渲染成一张长图（见 [exportWeaponImage]）。
 */
@Composable
internal fun WeaponDetailScreen(image: String, onBack: () -> Unit) {
    val detail = remember(image) { WeaponGemData.detailOf(image) }
    // 外显数据目前收录了四把主武器与四把副武器（见 WeaponAppearanceData）；没有时底栏不加第三项，翻页也停在两项。
    val appearance = remember(image) { WeaponAppearanceData.appearanceOf(image) }
    val tabs = remember(appearance) {
        if (appearance != null) BaseWeaponDetailTabs + WeaponDetailTab.Appearance else BaseWeaponDetailTabs
    }
    val bottomBarItems = remember(tabs) { tabs.map { it.bottomBarItem() } }
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    // 导出为图片：离屏渲染器、当前外观设置与失败提示。
    val renderer = rememberComposableImageRenderer()
    val env = LocalAppEnv.current
    val appSettings = LocalAppSettings.current
    val toaster = LocalToaster.current
    // 导出进行中禁用按钮防重入；导出走完拉起与数据图查看器共用的保存 / 分享面板。
    var exportBusy by remember(image) { mutableStateOf(false) }
    var exportItem by remember(image) { mutableStateOf<DataImageViewerItem?>(null) }
    var showExportActions by remember(image) { mutableStateOf(false) }
    // 退出页面后这些图不再显示：释放数据包图片缓存与动态图的帧内存缓存，
    // 磁盘上的图片 / 渲染结果保留，下次进入按需重新解码。
    DisposableEffect(image) {
        onDispose {
            PackImages.clearCache()
            appearance?.let { CardAnimations.release(it.animationIds) }
        }
    }
    // 导出图「各种数据」列宽由数值实测决定：17 个等级列横排时按最长数值撑宽。
    val exportStatsColumnWidth = rememberWeaponExportStatsColumnWidth(detail)

    ScreenScaffold(
        title = detail?.name ?: "武器",
        // 两个版块各有一份滚动位置、顶栏状态却只有一份：固定小标题，
        // 切页后标题与模糊不会和内容位置对不上。
        compactTitle = true,
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            if (detail != null) {
                AppTopBarIconButton(
                    onClick = {
                        if (!exportBusy) {
                            exportBusy = true
                            scope.launch {
                                try {
                                    val file = exportWeaponImage(
                                        renderer = renderer,
                                        env = env,
                                        settings = appSettings,
                                        detail = detail,
                                        statsColumnWidth = exportStatsColumnWidth,
                                    )
                                    if (file != null) {
                                        exportItem = DataImageViewerItem(
                                            file = file,
                                            title = detail.name,
                                            name = file.name,
                                        )
                                        showExportActions = true
                                    } else {
                                        toaster.show("导出失败，请稍后重试")
                                    }
                                } catch (t: Throwable) {
                                    env.log("WeaponExport", "export failed: ${t.stackTraceToString()}")
                                    toaster.show("导出失败，请稍后重试")
                                } finally {
                                    exportBusy = false
                                }
                            }
                        }
                    },
                    enabled = !exportBusy,
                ) {
                    if (exportBusy) {
                        // 导出耗时较长：进行中把图标换成细环，与防御卡详情页同一套做法。
                        InfiniteProgressIndicator(color = LocalContentColor.current)
                    } else {
                        AppTopBarIcon(
                            base = AppIcons.Image,
                            glass = AppIcons.GlassImage,
                            contentDescription = "导出为图片",
                        )
                    }
                }
            }
        },
        // 版块切换放底栏：与防御卡详情页一致，横滑翻页已在 Pager 上关闭，只能点底栏切换。
        bottomBar = {
            AppBottomBar(
                items = bottomBarItems,
                selectedIndex = pagerState.targetPage,
                onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
                backdrop = LocalBlurBackdrop.current,
            )
        },
    ) { padding ->
        if (detail == null) {
            // 目录页只在收录了详情的武器上跳转，这里兜住存档恢复失败之类的极端情况。
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "这把武器的数据详情还在整理中",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
            return@ScreenScaffold
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                snapAnimationSpec = PagerNavigationSpringSpec,
            ),
            key = { it },
        ) { page ->
            when (tabs.getOrElse(page) { WeaponDetailTab.Base }) {
                WeaponDetailTab.Base -> WeaponBaseInfoTab(detail = detail, padding = padding)
                WeaponDetailTab.Stats -> WeaponStatsTab(detail = detail, padding = padding)
                WeaponDetailTab.Appearance ->
                    if (appearance != null) WeaponAppearanceTab(appearance = appearance, padding = padding)
            }
        }
        DataImageViewerActionsSheet(
            item = exportItem,
            show = showExportActions,
            onDismiss = { showExportActions = false },
        )
    }
}

/**
 * 「基本资料」版块：武器静态图 → 基础信息 → 续费卡（有价格才显示）→ 可镶嵌的宝石。
 *
 * 宝石顺序沿用数据表（先专用宝石，再通用宝石），每颗一张卡，与目录页的武器入口卡同款。
 */
@Composable
private fun WeaponBaseInfoTab(detail: WeaponDetail, padding: PaddingValues) {
    LazyColumn(
        // 铺满内容区：内容不满一屏时空白处的手势也能进列表，顶栏折叠与回弹才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            bottom = padding.calculateBottomPadding() + 12.dp,
        ),
    ) {
        item(key = "weaponImage") {
            WeaponHeroImage(
                image = detail.image,
                name = detail.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ContentSidePadding)
                    .padding(bottom = 12.dp),
            )
        }
        item(key = "baseInfoTitle") { SmallTitle("基础信息") }
        item(key = "baseInfo") { WeaponBaseInfoCard(detail) }
        if (detail.renewal30Days.isNotEmpty() || detail.renewalPermanent.isNotEmpty()) {
            item(key = "renewal") { WeaponRenewalCards(detail) }
        }
        if (detail.gems.isNotEmpty()) {
            item(key = "gemsTitle") { SmallTitle("可镶嵌的宝石") }
            items(detail.gems, key = { it.image }) { gem ->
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
}

/** 武器静态图：居中展示，不提供动图（动图没有收录的必要）。页面与导出图共用。 */
@Composable
internal fun WeaponHeroImage(
    image: String,
    name: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        PackImage(
            id = image,
            modifier = Modifier.size(WeaponHeroImageSize),
            contentDescription = name,
            contentScale = ContentScale.Fit,
        )
    }
}

/**
 * 基础信息卡：排版参考积分商城物品卡——左侧 headline1 Medium 武器名 + body2 描述（游戏内原文），
 * 右上角挂一枚 [TagLabel] 写武器类型（主武器 / 副武器 / 超级武器）。
 * 气泡只压第一行：武器名右侧让出气泡宽度，描述行仍用满宽。
 */
@Composable
internal fun WeaponBaseInfoCard(detail: WeaponDetail, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
    ) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            insideMargin = BasicComponentDefaults.InsideMargin,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            // 空 onClick 只为拿按压反馈：基础信息卡没有跳转目标。
            onClick = {},
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = detail.name,
                    modifier = Modifier.padding(
                        end = if (detail.type.isNotEmpty()) WeaponTypeBadgeGap else 0.dp,
                    ),
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (detail.description.isNotEmpty()) {
                    Text(
                        text = detail.description,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (detail.type.isNotEmpty()) {
            TagLabel(
                text = detail.type,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = WeaponTypeBadgeInset, end = WeaponTypeBadgeInset),
            )
        }
    }
}

/**
 * 续费卡一行：30 天续费 / 永久续费并排，排版参考防御卡详情页的体力与冷却时间卡
 * （没有强调色，用普通 Card 配色）。数据表里写 `/` 或为空的一侧整张卡不显示；
 * 两张都没有时调用方连这一行都不画。
 */
@Composable
internal fun WeaponRenewalCards(detail: WeaponDetail, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (detail.renewal30Days.isNotEmpty()) {
            WeaponRenewalCard(
                title = "30天续费",
                price = detail.renewal30Days,
                modifier = Modifier.weight(1f),
            )
        }
        if (detail.renewalPermanent.isNotEmpty()) {
            WeaponRenewalCard(
                title = "永久续费",
                price = detail.renewalPermanent,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** 单张续费卡：标题 15sp 次要色，价格 20sp Bold 完整显示，不缩字、不截断。 */
@Composable
private fun WeaponRenewalCard(title: String, price: String, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // showIndication = true 时必须给一个 onClick，按压反馈才会出现。
        onClick = {},
        cornerRadius = 20.dp,
    ) {
        Column {
            Text(
                text = title,
                modifier = Modifier.padding(bottom = 2.dp),
                fontSize = 15.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
            Text(
                text = "${price}点券",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Unspecified,
            )
        }
    }
}

/**
 * 「各种数据」版块：只有一张数据表（不设「--XX数据--」小节标题，也没有售后服务计算），
 * 表下方是「附加说明」——每颗宝石的大意按 Markdown 列表写成一张 Card。
 *
 * 手机竖屏的数据表很长，滚下去表头会移出屏幕、分不清哪一列是哪颗宝石的数据：
 * 表头拆出来做成列表的吸顶项（`stickyHeader`），表体是紧跟着的一个普通项。
 * 吸顶表头自己带顶栏高度（[topInset]）与 12dp 留白，所以列表顶部不再留 contentPadding；
 * 整块吸顶项（含顶栏高度那一截）都铺页面底色：数据行滑到表头上沿就被截断，
 * 不会穿到表头与顶栏后面；表格滚完、表头被推走后，「附加说明」照旧从顶栏后面滑过。
 * 表体之后再用一个 0 高的吸顶占位把表头推走，表格滚出屏幕后表头不会压住「附加说明」。
 * 宽屏表转置后只有几条数据、不会滚很远，仍是一整项直接放进列表；
 * 宽屏的「附加说明」卡片按双列瀑布流铺开，与导出长图一致。
 */
@Composable
private fun WeaponStatsTab(detail: WeaponDetail, padding: PaddingValues) {
    val topInset = padding.calculateTopPadding()
    val rowDirection = useRowDirectionTable()
    val statsScrollState = rememberScrollState()
    val hasStickyHeader = !rowDirection && detail.stats.isNotEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = if (hasStickyHeader) 0.dp else topInset + 12.dp,
            bottom = padding.calculateBottomPadding() + 12.dp,
        ),
    ) {
        if (detail.stats.isNotEmpty()) {
            if (rowDirection) {
                item(key = "statsTable") { WeaponStatsTable(stats = detail.stats) }
            } else {
                stickyHeader(key = "statsHeader") {
                    WeaponStatsStickyHeader(
                        stats = detail.stats,
                        topInset = topInset,
                        scrollState = statsScrollState,
                    )
                }
                item(key = "statsBody") {
                    WeaponStatsBody(stats = detail.stats, scrollState = statsScrollState)
                }
                // 0 高的吸顶占位：把表头顶走，表格滚出屏幕后表头不会停在「附加说明」上方。
                stickyHeader(key = "statsHeaderEnd") {
                    Spacer(modifier = Modifier.height(0.dp))
                }
            }
        }
        if (detail.notes.isNotEmpty()) {
            item(key = "notesTitle") { SmallTitle("附加说明") }
            if (rowDirection) {
                // 宽屏布局上方数据表横铺很宽，附加说明改双列瀑布流，卡片不被拉成很长一条。
                item(key = "notesGrid") { WeaponNoteCards(notes = detail.notes) }
            } else {
                itemsIndexed(detail.notes, key = { index, _ -> "note-$index" }) { _, section ->
                    NoteSectionCard(
                        section = weaponNoteMarkdown(section),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ContentSidePadding)
                            .padding(bottom = 10.dp),
                    )
                }
            }
        }
    }
}

/** 附加说明的一节转成 Markdown：`## 宝石名称` 开头，下面每一条一个列表项。 */
internal fun weaponNoteMarkdown(section: WeaponNoteSection): String = buildString {
    append("## ")
    append(section.gemName)
    section.entries.forEach { entry ->
        append("\n- ")
        append(entry)
    }
}

/** 附加说明双列瀑布流的列间距。 */
private val WeaponNoteColumnGap = 8.dp

/**
 * 「附加说明」卡片的双列瀑布流：宽屏布局与导出长图共用。
 *
 * 每张卡占一半宽，依次放进当前较矮的一列（卡片高度参差但不会把整列拉出空档）；
 * 外层留 12dp 版心，卡片之间由卡片自身的 10dp 底部留白隔开。
 */
@Composable
internal fun WeaponNoteCards(
    notes: List<WeaponNoteSection>,
    modifier: Modifier = Modifier,
) {
    if (notes.isEmpty()) return
    val sections = remember(notes) { notes.map { weaponNoteMarkdown(it) } }
    Layout(
        content = {
            sections.forEach { section ->
                NoteSectionCard(
                    section = section,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding),
    ) { measurables, constraints ->
        val gap = WeaponNoteColumnGap.roundToPx()
        val columnWidth = (constraints.maxWidth - gap) / 2
        if (columnWidth <= 0) {
            layout(constraints.maxWidth, 0) {}
        } else {
            val placeables = measurables.map { it.measure(Constraints.fixedWidth(columnWidth)) }
            val columnHeights = IntArray(2)
            val xs = IntArray(placeables.size)
            val ys = IntArray(placeables.size)
            placeables.forEachIndexed { index, placeable ->
                val column = if (columnHeights[0] <= columnHeights[1]) 0 else 1
                xs[index] = column * (columnWidth + gap)
                ys[index] = columnHeights[column]
                columnHeights[column] = ys[index] + placeable.height
            }
            layout(constraints.maxWidth, maxOf(columnHeights[0], columnHeights[1])) {
                placeables.forEachIndexed { index, placeable ->
                    placeable.place(xs[index], ys[index])
                }
            }
        }
    }
}

/** 手机竖屏吸顶表头里，表头格上方的留白：与列表内容距顶栏的间距一致。 */
private val WeaponStickyHeaderTopPadding = 12.dp

/**
 * 手机竖屏的吸顶表头：上方垫 [topInset] 把表头让到顶栏下沿，整块（从屏幕顶直到表头下沿）
 * 都铺页面底色（surface，与 Scaffold 背景一致）。数据行滑到表头上沿就被截断，
 * 不会从表头下面穿过、更不会穿到顶栏后面；顶栏这一块拍到的就是页面底色。
 */
@Composable
private fun WeaponStatsStickyHeader(
    stats: List<WeaponStatRow>,
    topInset: Dp,
    scrollState: ScrollState,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        Spacer(modifier = Modifier.height(topInset))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = WeaponStickyHeaderTopPadding),
        ) {
            WeaponStatsHeaderRow(stats = stats, scrollState = scrollState)
        }
    }
}

/** 手机竖屏表头的一行：左侧固定列写「等级」，右侧各数据列表头与表体共用同一个横向滚动位置。 */
@Composable
private fun WeaponStatsHeaderRow(stats: List<WeaponStatRow>, scrollState: ScrollState) {
    val (levelWidth, cellWidth) = rememberWeaponStatsColumnWidths(stats)
    val titleHeight = weaponStatHeaderTitleHeight(stats)
    val headerHeight = weaponStatHeaderHeight(titleHeight)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding),
    ) {
        val dataWidth = maxWidth - levelWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            // 首列表头写「等级」，贴底放在与右侧数据名同一行的位置。
            Box(
                modifier = Modifier
                    .width(levelWidth)
                    .height(headerHeight),
                contentAlignment = Alignment.BottomCenter,
            ) {
                StatHeaderText(
                    text = WeaponLevelHeader,
                    modifier = Modifier.fillMaxWidth(),
                    height = titleHeight,
                )
            }
            StatHorizontalScroll(
                scrollState = scrollState,
                modifier = Modifier.width(dataWidth),
            ) {
                stats.forEach { row ->
                    WeaponStatHeader(
                        row = row,
                        titleHeight = titleHeight,
                        modifier = Modifier.width(cellWidth),
                    )
                }
            }
        }
    }
}

/**
 * 手机竖屏的数据表表体：等级做左侧固定列，右侧每条数据一列、只画各等级的数据格
 * （表头是上面的吸顶项，不透明且盖在表体上方，滚上来的行到表头上沿就截断）。
 * 与表头共用同一个横向滚动位置。
 */
@Composable
private fun WeaponStatsBody(stats: List<WeaponStatRow>, scrollState: ScrollState) {
    val normalColors = CardDefaults.defaultColors()
    val (levelWidth, cellWidth) = rememberWeaponStatsColumnWidths(stats)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding)
            // 表头与第一行之间留一个格子缝，与表内其它行的节奏一致。
            .padding(top = StatCellGap)
            .padding(bottom = 16.dp),
    ) {
        val dataWidth = maxWidth - levelWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            Column(
                modifier = Modifier.width(levelWidth),
                verticalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                WeaponLevelLabels.indices.forEach { index ->
                    WeaponLevelCell(index = index, modifier = Modifier.fillMaxWidth())
                }
            }
            StatHorizontalScroll(
                scrollState = scrollState,
                modifier = Modifier.width(dataWidth),
            ) {
                stats.forEach { row ->
                    Column(
                        modifier = Modifier.width(cellWidth),
                        verticalArrangement = Arrangement.spacedBy(StatCellGap),
                    ) {
                        WeaponLevelLabels.indices.forEach { level ->
                            WeaponStatValueCell(
                                value = row.values.getOrElse(level) { WeaponGemData.MissingValue },
                                modifier = Modifier.fillMaxWidth(),
                                colors = normalColors,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 手机竖屏表的左列「等级」列宽与每条数据列的列宽：左列只量「无宝石」（0~15 级画星级图），
 * 数据列按各数据名的每一行 / 数值实测（两行标题拆开各量各的，不把两行拼成一串长文）。
 * 表头与表体各算一次，输入相同结果必然相同，左右两列才对得齐。
 */
@Composable
private fun rememberWeaponStatsColumnWidths(stats: List<WeaponStatRow>): Pair<Dp, Dp> {
    val levelWidth = rememberStatCellWidth(labels = listOf(WeaponLevelLabels.first()), values = emptyList())
    val cellWidth = rememberStatCellWidth(
        labels = weaponStatTitleLines(stats),
        // 缺数据格改画占位图，不参与文字测宽。
        values = stats.flatMap { row -> row.values.filter { it != WeaponGemData.MissingValue } },
    )
    return levelWidth to cellWidth
}

/**
 * 武器数据表的数值格：有数据写文字（[StatValueCell]）；缺数据（[WeaponGemData.MissingValue]）
 * 不写横杠，改画数据包里的占位图 `card_data_x`（[WeaponMissingDataImage]），
 * 卡片外观与按压反馈与 [StatValueCell] 完全一致。
 */
@Composable
internal fun WeaponStatValueCell(
    value: String,
    modifier: Modifier = Modifier,
    colors: CardColors,
    height: Dp = StatTableRowHeight,
) {
    if (value != WeaponGemData.MissingValue) {
        StatValueCell(text = value, modifier = modifier, colors = colors, height = height)
        return
    }
    AppCard(
        modifier = modifier.height(height),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 12.dp,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 空 onClick 只为拿按压反馈：单元格本身没有跳转目标。
        onClick = {},
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            PackImage(
                id = WeaponMissingDataImage,
                modifier = Modifier.size(WeaponMissingImageSize),
                contentDescription = "无数据",
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/**
 * 武器数据表的等级格：第一格「无宝石」沿用文字；0~15 级直接用防御卡星级数据表的
 * 星级图（`star_image_0..15`，[StatStarCell]），手机竖屏左列、宽屏列头与导出图共用。
 */
@Composable
internal fun WeaponLevelCell(
    index: Int,
    modifier: Modifier = Modifier,
    height: Dp = StatTableRowHeight,
) {
    if (index == 0) {
        StatLabelCell(modifier = modifier, height = height) {
            Text(
                text = WeaponLevelLabels.first(),
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        StatStarCell(level = StarLevel.of(index - 1), modifier = modifier, height = height)
    }
}

/**
 * 武器数据表（宽屏）：整表转置——等级横排成列头行，每条数据各占一行、行首是宝石图 + 数据名。
 * 表头宝石图让用户一眼看出这一行数据来自哪颗宝石；
 * 数据格沿用防御卡数据表同一套单元格（[StatValueCell] / [StatStarCell]），没有强调色；
 * 缺数据的格改画占位图 `card_data_x`（[WeaponStatValueCell]）。
 */
@Composable
private fun WeaponStatsTable(stats: List<WeaponStatRow>) {
    val normalColors = CardDefaults.defaultColors()
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding)
            .padding(bottom = 16.dp),
    ) {
        // 行头列宽：左右留白 + 宝石图 + 间距 + 最长数据名的自然宽度。
        val rowHeaderWidth = rememberWeaponRowHeaderWidth(stats)
        // 列头是「无宝石」+ 0~15 级星级图：列宽按数值与「无宝石」实测，取较宽者。
        val columnWidth = rememberStatCellWidth(
            labels = emptyList(),
            // 缺数据格改画占位图，不参与文字测宽。
            values = stats.flatMap { row -> row.values.filter { it != WeaponGemData.MissingValue } } +
                WeaponLevelLabels.first(),
        )
        val dataWidth = maxWidth - rowHeaderWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            Column(
                modifier = Modifier.width(rowHeaderWidth),
                verticalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                // 左上角格写「等级」，在行头列内保持居中；其余行头是宝石图 + 数据名，逐行与右侧数值格对齐。
                StatHeaderText(
                    text = WeaponLevelHeader,
                    modifier = Modifier.fillMaxWidth(),
                    height = WeaponTableRowHeight,
                )
                stats.forEach { row ->
                    WeaponStatRowHeader(row = row, modifier = Modifier.fillMaxWidth())
                }
            }
            StatHorizontalScroll(
                scrollState = scrollState,
                modifier = Modifier.width(dataWidth),
            ) {
                repeat(WeaponLevelLabels.size) { column ->
                    Column(
                        modifier = Modifier.width(columnWidth),
                        verticalArrangement = Arrangement.spacedBy(StatCellGap),
                    ) {
                        WeaponLevelCell(
                            index = column,
                            modifier = Modifier.fillMaxWidth(),
                            height = WeaponTableRowHeight,
                        )
                        stats.forEach { row ->
                            WeaponStatValueCell(
                                value = row.values.getOrElse(column) { WeaponGemData.MissingValue },
                                modifier = Modifier.fillMaxWidth(),
                                colors = normalColors,
                                height = WeaponTableRowHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 数据行标题的主标题与副标题：源头数据表里用 `\n` 分隔，副标题写内圈 / 外圈 / 单方向这类限定。
 */
private class WeaponStatTitle(val main: String, val detail: String)

/** 把数据行标题按 `\n` 拆成主标题与副标题；没有副标题时 [WeaponStatTitle.detail] 为空串。 */
private fun splitWeaponStatTitle(title: String): WeaponStatTitle {
    val lines = title.split('\n', limit = 2)
    return WeaponStatTitle(main = lines[0], detail = lines.getOrElse(1) { "" }.trim())
}

/** 数据名的每一行（主标题与 `\n` 之后的限定说明分开）：列宽按每一行分别量，不把两行拼成一串长文。 */
private fun weaponStatTitleLines(stats: List<WeaponStatRow>): List<String> =
    stats.flatMap { row ->
        val title = splitWeaponStatTitle(row.title)
        listOf(title.main, title.detail)
    }.filter { it.isNotEmpty() }

/**
 * 手机竖屏表头的标题行高度：任一条数据名分两行写时整张表一起加高，
 * 各列宝石图与标题才逐列对齐；没有两行标题时保持单行高度。
 */
private fun weaponStatHeaderTitleHeight(stats: List<WeaponStatRow>): Dp =
    if (stats.any { it.title.contains('\n') }) WeaponStatHeaderTitleTwoLineHeight else WeaponStatHeaderTitleHeight

/** 手机竖屏表头「宝石图在上、数据名在下」的总高度：宝石图 44dp + 间距 + 标题行。 */
private fun weaponStatHeaderHeight(titleHeight: Dp): Dp =
    WeaponGemImageSize + WeaponStatHeaderGap + titleHeight

/**
 * 手机竖屏的表头格：宝石图在上、数据名在下，整格与同一行的等级格等高。
 * 数据名用 `\n` 分两行时，上行主标题、下行小一号的限定说明（与防御卡数据表同一个
 * [StatHeaderText] 口径）；每行都不换行，放不下时按阶梯字号缩字。
 */
@Composable
private fun WeaponStatHeader(row: WeaponStatRow, titleHeight: Dp, modifier: Modifier = Modifier) {
    val title = remember(row.title) { splitWeaponStatTitle(row.title) }
    Box(
        modifier = modifier.height(weaponStatHeaderHeight(titleHeight)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PackImage(
                id = row.gemImage,
                modifier = Modifier.size(WeaponGemImageSize),
                contentDescription = row.gemName,
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.height(WeaponStatHeaderGap))
            StatHeaderText(
                text = title.main,
                modifier = Modifier.fillMaxWidth(),
                height = titleHeight,
                detail = title.detail,
            )
        }
    }
}

/**
 * 量宽屏转置表行头列的内容宽度：左右留白 + 宝石图 + 间距 + 最长数据名的自然宽度。
 * 数据名用 `\n` 分两行时按主标题（title4 Medium）与副标题（body2 Normal）分别量宽，取较宽的一行。
 *
 * [density] 决定测宽时的字号缩放口径：页面传当前密度，导出图传 1x 基准密度，
 * 与导出图自身「固定 3x、不随系统字体缩放」的口径一致。
 */
internal fun measureWeaponRowHeaderWidth(
    labels: List<String>,
    textMeasurer: TextMeasurer,
    fontSize: TextUnit,
    detailFontSize: TextUnit,
    density: Density,
): Dp {
    val style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Medium)
    val detailStyle = TextStyle(fontSize = detailFontSize, fontWeight = FontWeight.Normal)
    val widest = labels.maxOfOrNull { label ->
        val title = splitWeaponStatTitle(label)
        val mainWidth = measureWeaponRowHeaderLine(title.main, style, textMeasurer, density)
        val detailWidth = if (title.detail.isEmpty()) {
            0
        } else {
            measureWeaponRowHeaderLine(title.detail, detailStyle, textMeasurer, density)
        }
        maxOf(mainWidth, detailWidth)
    } ?: 0
    return WeaponRowHeaderSidePadding * 2 +
        WeaponGemImageSize +
        WeaponRowHeaderImageGap +
        with(density) { widest.toDp() } +
        WeaponRowHeaderTextSlack
}

/** 量行头标题的一行：按传入的字号 / 字重量单行自然宽度，不换行。 */
private fun measureWeaponRowHeaderLine(
    text: String,
    style: TextStyle,
    textMeasurer: TextMeasurer,
    density: Density,
): Int = textMeasurer.measure(
    text = text,
    style = style,
    maxLines = 1,
    softWrap = false,
    density = density,
).size.width

/** 页面宽屏转置表按当前密度量行头列宽。 */
@Composable
internal fun rememberWeaponRowHeaderWidth(stats: List<WeaponStatRow>): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    val detailFontSize = MiuixTheme.textStyles.body2.fontSize
    val labels = remember(stats) { stats.map { it.title } }
    return remember(labels, density, fontSize, detailFontSize) {
        measureWeaponRowHeaderWidth(labels, textMeasurer, fontSize, detailFontSize, density)
    }
}

/**
 * 宽屏转置表的行头：宝石图在左、数据名在右，整组靠左对齐，列宽左右留白对称、紧贴最长数据名，
 * 裸排在页面底色上，高度与右侧数值格同高，逐行对齐。导出图的宽表行头也复用这一格。
 * 数据名用 `\n` 分两行时，上行主标题、下行限定说明，两行都靠左与宝石图同一列。
 */
@Composable
internal fun WeaponStatRowHeader(row: WeaponStatRow, modifier: Modifier = Modifier) {
    val title = remember(row.title) { splitWeaponStatTitle(row.title) }
    Row(
        modifier = modifier
            .height(WeaponTableRowHeight)
            .padding(horizontal = WeaponRowHeaderSidePadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PackImage(
            id = row.gemImage,
            modifier = Modifier.size(WeaponGemImageSize),
            contentDescription = row.gemName,
            contentScale = ContentScale.Fit,
        )
        Spacer(modifier = Modifier.width(WeaponRowHeaderImageGap))
        StatHeaderText(
            text = title.main,
            modifier = Modifier.weight(1f, fill = false),
            height = WeaponTableRowHeight,
            detail = title.detail,
            textAlign = TextAlign.Start,
        )
    }
}
