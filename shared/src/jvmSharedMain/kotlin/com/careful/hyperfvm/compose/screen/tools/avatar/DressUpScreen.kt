package com.careful.hyperfvm.compose.screen.tools.avatar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.avatar.AvatarAspectRatio
import com.careful.hyperfvm.compose.component.avatar.AvatarPreview
import com.careful.hyperfvm.compose.component.avatar.rememberAvatarThumbnail
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.card.accentCardContentColor
import com.careful.hyperfvm.compose.component.card.nestedCardColors
import com.careful.hyperfvm.compose.component.card.primaryButtonCardColors
import com.careful.hyperfvm.compose.component.card.primaryButtonCardContentColor
import com.careful.hyperfvm.compose.component.card.regularCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.avatar.AvatarItem
import com.careful.hyperfvm.compose.data.avatar.AvatarOutfit
import com.careful.hyperfvm.compose.data.avatar.AvatarRepository
import com.careful.hyperfvm.compose.data.avatar.AvatarSlot
import com.careful.hyperfvm.compose.data.avatar.AvatarState
import com.careful.hyperfvm.compose.data.avatar.DressUpStore
import com.careful.hyperfvm.compose.data.catalog.CatalogSex
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppScrollableTabRow
import com.careful.hyperfvm.compose.ui.AppScrollableTabRowDefaults
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.FilterCrossfade
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 网格列间距，同时也是卡片之间与页面左右两侧的间距。 */
internal val GridSpacing = 12.dp

/** 预览卡 / 饰品卡圆角：卡片本身只有半屏宽，比页面里的信息卡小一号。 */
internal val PreviewCardCornerRadius = 16.dp

/** 宽屏下饰品卡的宽度：70px 方图按原大小居中不放大，多出的宽度留给下方饰品名，七个字也不截断。 */
private val ItemWideCardWidth = 116.dp

/** 手机竖屏的固定列数：竖屏放不下原始尺寸的卡，三列才能把饰品名完整显示出来。 */
private const val PortraitColumns = 3

/** 卡内图片的留白：三列后每张卡约一百一十 dp 宽，收一圈才不会把图挤小。 */
private val PreviewImageInset = 6.dp

/** 饰品缩略图（0x24 档）的原始边长：70×70 方图，宽屏按原始尺寸展示，竖屏也不会被放大。 */
private val ItemThumbSize = 70.dp

/** 饰品卡图片区的高度：70dp 方图 + 上下留白，每张卡等高，整页是规整的网格。 */
private val ItemImageBoxHeight = ItemThumbSize + PreviewImageInset * 2

/** 「不穿戴」卡的图片：数据包里的占位图 `card_data_x`。 */
internal const val NoItemImageId = "card_data_x"

/** 「不穿戴」卡的标题：试衣间网格与衣橱的卡片共用。 */
internal const val NoItemLabel = "不穿戴"

/** `card_data_x` 的实际尺寸（44×44）：像素数当 dp 用，只占卡片中央一小块。 */
private val NoItemImageSize = 44.dp

/** 窄屏预览面板里头像区的高度：按 AvatarAspectRatio 宽约 116dp，右侧三行按钮与它等高。 */
private val AvatarPreviewHeight = 150.dp

/** 宽屏下左侧预览面板的宽度。 */
private val PreviewPanelWidth = 320.dp

/**
 * 宽屏预览面板里预览区的最小高度：卡片够高时预览区吃掉按钮上方的全部空间（继续放大），
 * 只有窗口太矮（手机横屏）放不下时才按这个高度在卡片内滚动。
 */
private val WidePreviewHeight = 240.dp

/** 预览面板里按钮行之间的间距。 */
private val PanelButtonSpacing = 8.dp

/** 预览面板里预览区与按钮区的间距。 */
private val WidePreviewButtonGap = 12.dp

/** 预览面板里五颗按钮共用的圆角：与面板里的内嵌卡按钮同一档。 */
private val PanelButtonCornerRadius = 12.dp

/** 禁用按钮的文字透明度，对齐其他页的禁用态。 */
private const val DisabledButtonAlpha = 0.4f

/** 宽屏预览面板里单行按钮的高度：三行等高。 */
private val PanelRowHeight = 44.dp

/** 宽屏预览面板里三行按钮的总高度（含行间距），与窄屏的三行等高口径一致。 */
private val PanelButtonsHeight = PanelRowHeight * 3 + PanelButtonSpacing * 2

/** 顶栏下方槽位 Tab 的最小宽度：七个槽位排不下时整条横滑。 */
private val SlotTabMinWidth = 64.dp

/** 首次加载失败且没有具体原因时的兜底提示。 */
internal const val DefaultErrorTips = "获取饰品数据失败，请检查网络后重试。"

/**
 * 试衣间页：7 个槽位（帽子 / 眼镜 / 头发 / 脸饰 / 衣服 / 眼睛 / 翅膀）试穿全部途径获得的饰品。
 *
 * 概览卡（当前头像、男女切换、随机搭配、重置、保存到衣橱）固定在页面上不随网格滚动：
 * 窄屏挂在顶栏的槽位 Tab 下方；宽屏固定在页面左侧，预览区放大到按钮上方的全部空间、按钮贴底。
 * 下面是当前槽位在当前性别下的饰品网格，首项是「不穿戴」；宽屏下网格给左侧概览卡让出位置。
 * 切换槽位或性别时网格淡出旧清单、淡入新清单。
 *
 * 饰品清单来自配置包 `card_desc.xml`（见 [AvatarRepository]），当前搭配与衣橱由
 * [DressUpStore] 落盘；饰品网格用 0x24 档 70×70 方图，按需从道具 CDN 下载，滚到哪张取哪张，
 * 不整批预下载；头像合成仍用 0x14 原图。顶栏右上角的相册图标进入衣橱页。
 */
@Composable
fun DressUpScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val navigator = LocalNavigator.current
    val toaster = LocalToaster.current

    LaunchedEffect(Unit) { DressUpStore.init(env) }
    val outfit by DressUpStore.outfit.collectAsState()

    var state by remember { mutableStateOf(AvatarRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    LaunchedEffect(reloadToken) {
        if (state == null) loading = true
        state = AvatarRepository.load(env)
        loading = false
    }
    val ready = state as? AvatarState.Ready
    val missing = state as? AvatarState.Missing

    // 槽位选下标存进 Bundle：枚举不方便跨平台保存，下标最稳。
    var selectedSlotIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedSlot = AvatarSlot.entries[selectedSlotIndex]
    val wide = isWideGridLayout()

    // 概览卡与网格共用同一份分桶与回调：宽屏挂在 overlay、窄屏进顶栏，两边都能触发换装。
    val items = ready?.items
    val itemsById = remember(items) { items?.associateBy { it.id }.orEmpty() }
    val itemsBySexSlot = remember(items) { items?.groupBy { it.sex to it.slot }.orEmpty() }
    val onUpdateOutfit: (AvatarOutfit) -> Unit = { DressUpStore.updateOutfit(env, it) }
    val onSwitchSex: (CatalogSex) -> Unit = { sex ->
        onUpdateOutfit(switchSex(outfit, sex, itemsById, itemsBySexSlot))
    }
    val onRandom: () -> Unit = { onUpdateOutfit(randomOutfit(outfit, itemsBySexSlot)) }
    val onReset: () -> Unit = { onUpdateOutfit(outfit.copy(slots = emptyMap())) }
    val onSave: () -> Unit = {
        if (DressUpStore.saveOutfitToWardrobe(env, outfit) != null) {
            toaster.show("已保存到衣橱")
        }
    }
    // 槽位切换过渡期间旧网格还在淡出：选中回调按最新状态确认当前槽位，
    // 避免点到正在退场的卡片把饰品穿到别的槽位。
    val latestOutfit by rememberUpdatedState(outfit)
    val latestSlot by rememberUpdatedState(selectedSlot)

    ScreenScaffold(
        title = "试衣间",
        subtitle = if (outfit.wornCount > 0) "已穿戴 ${outfit.wornCount} 件" else "挑选饰品，搭配你的专属形象",
        // 顶栏下方常驻槽位 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 七个槽位各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            // 右上角是衣橱入口：欣赏已保存的搭配组合。
            AppTopBarIconButton(onClick = { navigator.push(Route.Wardrobe) }) {
                AppTopBarIcon(base = AppIcons.Album, glass = AppIcons.GlassAlbum, contentDescription = "衣橱")
            }
        },
        // 槽位 Tab 只在饰品清单就绪后出现：加载中 / 失败页没东西可切。
        bottomContent = if (ready != null) {
            {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppScrollableTabRowDefaults.VerticalPadding),
                ) {
                    AppScrollableTabRow(
                        tabs = AvatarSlot.entries.map { it.label },
                        selected = selectedSlotIndex,
                        onSelect = { selectedSlotIndex = it },
                        minTabWidth = SlotTabMinWidth,
                    )
                    // 窄屏：概览卡固定在顶栏里，不随饰品网格滚动 / 越界回弹。
                    if (!wide) {
                        PreviewPanel(
                            outfit = outfit,
                            onSwitchSex = onSwitchSex,
                            onRandom = onRandom,
                            onReset = onReset,
                            onSave = onSave,
                            wide = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = GridSpacing, vertical = 8.dp),
                        )
                    }
                }
            }
        } else {
            null
        },
        // 宽屏：概览卡固定在页面左侧（overlay 不参与越界回弹位移，也不会跟着网格滚走）。
        overlay = { innerPadding ->
            if (ready != null && wide) {
                PreviewPanel(
                    outfit = outfit,
                    onSwitchSex = onSwitchSex,
                    onRandom = onRandom,
                    onReset = onReset,
                    onSave = onSave,
                    wide = true,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(
                            start = GridSpacing,
                            top = innerPadding.calculateTopPadding() + GridSpacing,
                            bottom = innerPadding.calculateBottomPadding() + GridSpacing,
                        )
                        .width(PreviewPanelWidth)
                        .fillMaxHeight(),
                )
            }
        },
    ) { padding ->
        when {
            loading && ready == null -> DressUpLoading(padding)

            ready != null -> FilterCrossfade(
                targetState = outfit.sex to selectedSlot,
                modifier = if (wide) {
                    // 宽屏网格给左侧固定的概览卡让位；概览卡自己留 12dp 左边距，这里再接一档间距。
                    Modifier
                        .fillMaxSize()
                        .padding(start = PreviewPanelWidth + GridSpacing)
                } else {
                    Modifier.fillMaxSize()
                },
                label = "dressUpSlot",
            ) { (sex, slot) ->
                // 过渡期间旧清单还在淡出：按它自己的性别 + 槽位取分桶，不闪成新槽位的数据。
                ItemGrid(
                    padding = padding,
                    wide = wide,
                    slotKey = "${sex.name}_${slot.name}",
                    items = itemsBySexSlot[sex to slot].orEmpty(),
                    selectedId = outfit.itemId(slot),
                    onSelect = { itemId ->
                        val current = latestOutfit
                        if (current.sex == sex && latestSlot == slot) {
                            onUpdateOutfit(current.withSlot(slot, itemId))
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> RechargeFailedState(
                padding = padding,
                message = missing?.message.orEmpty().ifEmpty { DefaultErrorTips },
                onRetry = {
                    if (!loading) {
                        loading = true
                        reloadToken += 1
                    }
                },
            )
        }
    }
}

/** 第一次取数据：居中转圈，不提前画空面板。 */
@Composable
private fun DressUpLoading(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Text(
                text = "正在获取饰品数据",
                modifier = Modifier.padding(top = 12.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
        }
    }
}

/**
 * 预览面板：当前头像 + 性别切换、随机搭配 / 重置与「保存到衣橱」三行按钮。
 *
 * 窄屏头像在左、按钮在右，右侧三行按钮等高且总高与头像区对齐；
 * 宽屏整张卡竖排：预览区占满按钮上方的全部剩余空间（头像按比例放到最大并居中），
 * 三行按钮贴在卡片底部。五颗按钮共用 [PanelButton]，都带 SINK 按压反馈；
 * 「保存到衣橱」用 miuix 标准主按钮配色，性别选中项用强调Card 底色。
 * 一件饰品都没穿时「重置」与「保存到衣橱」禁用（空搭配不值得存）。
 */
@Composable
private fun PreviewPanel(
    outfit: AvatarOutfit,
    onSwitchSex: (CatalogSex) -> Unit,
    onRandom: () -> Unit,
    onReset: () -> Unit,
    onSave: () -> Unit,
    wide: Boolean,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = PreviewCardCornerRadius,
        insideMargin = PaddingValues(12.dp),
        colors = regularCardColors(),
    ) {
        if (wide) {
            // 宽屏：预览区吃掉按钮上方的全部剩余空间（头像按比例放到最大），三行按钮贴底；
            // 窗口太矮（手机横屏）放不下最小预览高度时退回卡片内滚动，按钮不会被挤没。
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val roomy = maxHeight >= WidePreviewHeight + WidePreviewButtonGap + PanelButtonsHeight
                Column(
                    modifier = if (roomy) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    },
                ) {
                    PanelPreview(
                        outfit = outfit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (roomy) Modifier.weight(1f) else Modifier.height(WidePreviewHeight))
                            .background(MiuixTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                            .padding(8.dp),
                    )
                    Spacer(modifier = Modifier.height(WidePreviewButtonGap))
                    PanelButtons(
                        outfit = outfit,
                        onSwitchSex = onSwitchSex,
                        onRandom = onRandom,
                        onReset = onReset,
                        onSave = onSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(PanelButtonsHeight),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PanelPreview(
                    outfit = outfit,
                    modifier = Modifier
                        .width(AvatarPreviewHeight * AvatarAspectRatio)
                        .height(AvatarPreviewHeight)
                        .background(MiuixTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                PanelButtons(
                    outfit = outfit,
                    onSwitchSex = onSwitchSex,
                    onRandom = onRandom,
                    onReset = onReset,
                    onSave = onSave,
                    modifier = Modifier
                        .weight(1f)
                        .height(AvatarPreviewHeight),
                )
            }
        }
    }
}

/** 预览面板里的头像区：在给定区域内按 AvatarAspectRatio 等比放到最大并居中。 */
@Composable
private fun PanelPreview(
    outfit: AvatarOutfit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val height = minOf(maxHeight, maxWidth / AvatarAspectRatio)
        AvatarPreview(
            outfit = outfit,
            modifier = Modifier
                .height(height)
                .width(height * AvatarAspectRatio),
        )
    }
}

/** 三行按钮：第一行男 / 女，第二行随机搭配 / 重置，第三行保存到衣橱；三行平分可用高度。 */
@Composable
private fun PanelButtons(
    outfit: AvatarOutfit,
    onSwitchSex: (CatalogSex) -> Unit,
    onRandom: () -> Unit,
    onReset: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PanelButtonSpacing),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(PanelButtonSpacing),
        ) {
            PanelButton(
                text = CatalogSex.Male.label,
                onClick = { onSwitchSex(CatalogSex.Male) },
                highlighted = outfit.sex == CatalogSex.Male,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            PanelButton(
                text = CatalogSex.Female.label,
                onClick = { onSwitchSex(CatalogSex.Female) },
                highlighted = outfit.sex == CatalogSex.Female,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(PanelButtonSpacing),
        ) {
            PanelButton(
                text = "随机搭配",
                onClick = onRandom,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            PanelButton(
                text = "重置",
                onClick = onReset,
                enabled = !outfit.isEmpty,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
        PanelButton(
            text = "保存到衣橱",
            onClick = onSave,
            enabled = !outfit.isEmpty,
            primary = true,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

/**
 * 预览面板里的按钮：五颗按钮共用这一个组件——内嵌卡底（与面板卡面拉开边界）+ SINK 按压反馈，
 * 圆角统一。性别选中项换强调Card 底色；主操作「保存到衣橱」沿用 miuix 标准主按钮配色
 * （primary 底 + onPrimary 文字，禁用时整对换 disabledPrimaryButton / disabledOnPrimaryButton）；
 * 其余按钮禁用时文字变淡，禁用态都不响应按压。
 */
@Composable
private fun PanelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    val accent = enabled && highlighted
    AppCard(
        modifier = modifier,
        cornerRadius = PanelButtonCornerRadius,
        insideMargin = PaddingValues(0.dp),
        colors = when {
            primary -> primaryButtonCardColors(enabled)
            accent -> accentCardColors()
            else -> nestedCardColors()
        },
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = if (enabled) onClick else null,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = when {
                    primary -> primaryButtonCardContentColor(enabled)
                    !enabled -> MiuixTheme.colorScheme.onSurfaceContainer.copy(alpha = DisabledButtonAlpha)
                    accent -> accentCardContentColor()
                    else -> MiuixTheme.colorScheme.onSurfaceContainer
                },
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/**
 * 当前槽位的饰品网格：首项是「不穿戴」，后面按 id 顺序排全部饰品。
 *
 * 宽屏按固定卡宽（[ItemWideCardWidth]）现算列数（余量平分到两侧），手机竖屏三列；
 * 每个性别 + 槽位一份自己的滚动状态，切 Tab 回来还在原位。
 * 网格铺满内容区，内容可以滚进顶栏与导航栏后面（沉浸），安全区折进 contentPadding。
 */
@Composable
private fun ItemGrid(
    padding: PaddingValues,
    wide: Boolean,
    slotKey: String,
    items: List<AvatarItem>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val layout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = ItemWideCardWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        val columns = layout?.columns ?: PortraitColumns
        val sideGutter = layout?.sideGutter ?: GridSpacing
        val gridState = rememberSaveable(slotKey, saver = LazyGridState.Saver) { LazyGridState() }
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = sideGutter,
                end = sideGutter,
                top = padding.calculateTopPadding() + GridSpacing,
                bottom = padding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(GridSpacing),
            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            item(key = "none") {
                AvatarItemCard(
                    name = NoItemLabel,
                    selected = selectedId == null,
                    onClick = { onSelect(null) },
                ) {
                    PackImage(
                        id = NoItemImageId,
                        modifier = Modifier.size(NoItemImageSize),
                        contentDescription = NoItemLabel,
                    )
                }
            }
            items(items = items, key = { it.id }) { item ->
                AvatarItemCard(
                    name = item.name,
                    selected = item.id == selectedId,
                    onClick = { onSelect(item.id) },
                    modifier = Modifier.animateItem(),
                ) {
                    val thumbnail = rememberAvatarThumbnail(item.id)
                    if (thumbnail != null) {
                        Image(
                            bitmap = thumbnail,
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
            if (items.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "这个槽位暂时没有可穿戴的饰品",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** 一张饰品卡：上方方形图片区（0x24 方图按实际大小居中，不放大），下方名字；选中时换强调Card 底色。 */
@Composable
private fun AvatarItemCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = PreviewCardCornerRadius,
        // 图片区自己留白，不沿用 Card 内边距。
        insideMargin = PaddingValues(0.dp),
        colors = if (selected) accentCardColors() else regularCardColors(),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ItemImageBoxHeight)
                .padding(PreviewImageInset),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
        Text(
            text = name,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 8.dp),
            color = if (selected) accentCardContentColor() else MiuixTheme.colorScheme.onSurfaceContainer,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 切性别：同性别原样返回；跨性别时逐槽位保留已经是目标性别的饰品，
 * 否则按相同名字在目标性别里找同名款替换，找不到就脱下。
 */
private fun switchSex(
    outfit: AvatarOutfit,
    target: CatalogSex,
    itemsById: Map<String, AvatarItem>,
    itemsBySexSlot: Map<Pair<CatalogSex, AvatarSlot>, List<AvatarItem>>,
): AvatarOutfit {
    if (outfit.sex == target) return outfit
    val slots = buildMap {
        outfit.slots.forEach { (slot, itemId) ->
            val current = itemsById[itemId] ?: return@forEach
            if (current.sex == target) {
                put(slot, itemId)
                return@forEach
            }
            val replacement = itemsBySexSlot[target to slot]?.firstOrNull { it.name == current.name }
            if (replacement != null) put(slot, replacement.id)
        }
    }
    return AvatarOutfit(sex = target, slots = slots)
}

/** 随机搭配：每个有候选饰品的槽位随机挑一件；没有候选的槽位不穿。 */
private fun randomOutfit(
    outfit: AvatarOutfit,
    itemsBySexSlot: Map<Pair<CatalogSex, AvatarSlot>, List<AvatarItem>>,
): AvatarOutfit {
    val slots = buildMap {
        AvatarSlot.entries.forEach { slot ->
            val candidates = itemsBySexSlot[outfit.sex to slot].orEmpty()
            if (candidates.isNotEmpty()) put(slot, candidates.random().id)
        }
    }
    return outfit.copy(slots = slots)
}
