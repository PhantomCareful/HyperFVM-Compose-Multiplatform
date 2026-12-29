package com.careful.hyperfvm.compose.screen.tools.avatar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.careful.hyperfvm.compose.component.card.regularCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.avatar.AvatarItem
import com.careful.hyperfvm.compose.data.avatar.AvatarRepository
import com.careful.hyperfvm.compose.data.avatar.AvatarSlot
import com.careful.hyperfvm.compose.data.avatar.AvatarState
import com.careful.hyperfvm.compose.data.avatar.DressUpStore
import com.careful.hyperfvm.compose.data.avatar.WardrobeEntry
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.rememberComposableImageRenderer
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 手机竖屏的固定列数：与试衣间饰品网格同是三列。 */
private const val WardrobePortraitColumns = 3

/** 宽屏下搭配卡按预览图实际尺寸展示时的宽度：142px 头像画布 + 两侧各 6dp 留白，预览图不会被放大。 */
private val WardrobeNaturalCardWidth = 154.dp

/** 卡内预览图的留白：与合集页套装卡一致（6dp），宽屏 154dp 卡宽正好放下 142×184 原尺寸预览图。 */
private val WardrobePreviewImageInset = 6.dp

/** 详情弹层里大预览图的高度：按 AvatarAspectRatio 宽约 170dp。 */
private val DetailPreviewHeight = 220.dp

/** 详情弹层下方悬浮「穿上这套」按钮给滚动内容留出的底部占位：按钮本体高约 47dp，再加与底部的间距。 */
private val DetailWearButtonClearance = 84.dp

/** 详情弹层下方悬浮按钮距底边的留白（不含系统导航栏）。 */
private val DetailWearButtonBottomPadding = 16.dp

/** 详情弹层里单件饰品缩略图的边长：0x24 档 70×70 方图等比缩到与右侧两行文字齐平。 */
private val WornThumbnailSize = 48.dp

/** 详情弹层里手机竖屏的饰品列数：一行一件，长饰品名才显示得全不截断。 */
private const val WornPortraitColumns = 1

/** 详情弹层里宽屏的饰品列数：一行两件。 */
private const val WornWideColumns = 2

/**
 * 衣橱页：展示已保存的搭配组合，入口在试衣间顶栏右上角。
 *
 * 每套搭配一张卡片，卡面是整幅头像预览图；点击卡片弹出底部弹层，
 * 上方放大预览，下方按槽位列出全部饰品卡（没穿戴的显示「不穿戴」）；标题行左上角可删除、右上角把整套搭配导出为图片（保存 / 分享），
 * 弹层底部悬浮主色按钮「穿上这套」。
 *
 * 卡片与预览图只依赖本地状态（[DressUpStore] 与已下载的饰品图片），离线也能看；
 * 饰品名字要查配置包 `card_desc.xml`（见 [AvatarRepository]），读不到时退回「未知饰品」。
 */
@Composable
fun WardrobeScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current

    LaunchedEffect(Unit) { DressUpStore.init(env) }
    val entries by DressUpStore.wardrobe.collectAsState()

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
    val itemsById = remember(ready) { ready?.items?.associateBy { it.id }.orEmpty() }

    // 搭配详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailEntry by remember { mutableStateOf<WardrobeEntry?>(null) }
    var showDetail by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    // 导出为图片：离屏渲染器与当前外观设置；点右上角图标拉起「图片操作」面板。
    val renderer = rememberComposableImageRenderer()
    val appSettings = LocalAppSettings.current
    var showExportActions by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = "衣橱",
        subtitle = if (entries.isNotEmpty()) "共 ${entries.size} 套" else "",
        // 副标题只显示数量，窄顶栏一行放得下。
        compactTitle = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                // 有存档就先展示卡片：卡面只用本地图片，名字等配置回来再补上。
                entries.isNotEmpty() -> WardrobeGrid(
                    entries = entries,
                    padding = padding,
                    onEntryClick = { entry ->
                        detailEntry = entry
                        showDetail = true
                    },
                )

                loading && ready == null -> WardrobeLoading(padding)

                ready == null -> RechargeFailedState(
                    padding = padding,
                    message = missing?.message.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = {
                        if (!loading) {
                            loading = true
                            reloadToken += 1
                        }
                    },
                )

                else -> WardrobeEmpty(padding)
            }

            // 弹层必须放在 Scaffold 的 content 里：miuix 的弹窗宿主由 Scaffold 提供。
            val entry = detailEntry
            AppBottomSheet(
                show = showDetail,
                title = "搭配详情",
                // 删除在标题行左上角（垃圾桶），导出为图片在右上角；穿上这套改到弹层下方悬浮按钮。
                startAction = {
                    if (entry != null) {
                        AppTopBarIconButton(onClick = { showDeleteConfirm = true }) {
                            AppTopBarIcon(
                                base = AppIcons.Delete,
                                glass = AppIcons.GlassDelete,
                                contentDescription = "删除这套搭配",
                            )
                        }
                    }
                },
                endAction = {
                    if (entry != null) {
                        AppTopBarIconButton(onClick = { showExportActions = true }) {
                            AppTopBarIcon(
                                base = AppIcons.Image,
                                glass = AppIcons.GlassImage,
                                contentDescription = "导出为图片",
                            )
                        }
                    }
                },
                onDismissRequest = { showDetail = false },
                onDismissFinished = {
                    detailEntry = null
                    showDeleteConfirm = false
                    showExportActions = false
                },
            ) {
                if (entry != null) {
                    WardrobeDetail(
                        entry = entry,
                        itemsById = itemsById,
                        onWear = {
                            DressUpStore.updateOutfit(env, entry.outfit)
                            showDetail = false
                            toaster.show("已穿上这套搭配")
                            onBack()
                        },
                    )
                }
            }

            // 图片操作面板：保存 / 分享当前搭配详情大图（绘制期间面板保持打开，被点的卡片转圈）。
            if (entry != null) {
                WardrobeExportSheet(
                    show = showExportActions,
                    onDismiss = { showExportActions = false },
                    onRenderImage = {
                        exportWardrobeImage(
                            renderer = renderer,
                            env = env,
                            settings = appSettings,
                            entry = entry,
                            itemsById = itemsById,
                        )
                    },
                )
            }

            // 删除前二次确认；确认后删掉这套搭配并收起详情（退场期间内容仍由 detailEntry 撑着）。
            WardrobeDeleteDialog(
                show = showDeleteConfirm,
                onDismiss = { showDeleteConfirm = false },
                onConfirm = {
                    showDeleteConfirm = false
                    showDetail = false
                    if (entry != null) {
                        DressUpStore.removeWardrobeEntry(env, entry.id)
                    }
                },
            )
        }
    }
}

/**
 * 删除搭配前的二次确认：确认按钮走破坏性操作样式（[AppDialogButtonRole.Destructive]），
 * 与原底部删除按钮同款 error 配色。
 */
@Composable
private fun WardrobeDeleteDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AppDialog(
        show = show,
        title = "删除搭配",
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "删除后这套搭配将无法恢复。",
                modifier = Modifier.fillMaxWidth(),
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AppDialogButton(
                    text = "咱手滑了",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(20.dp))
                AppDialogButton(
                    text = "确认删除",
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    role = AppDialogButtonRole.Destructive,
                )
            }
        }
    }
}

/** 第一次取数据：居中转圈，不提前画空状态。 */
@Composable
private fun WardrobeLoading(padding: PaddingValues) {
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

/** 衣橱里一套搭配都没有时的提示。 */
@Composable
private fun WardrobeEmpty(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding(),
            )
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "衣橱里还没有搭配。\n去试衣间穿好一套，再点「保存到衣橱」吧。",
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 已保存搭配的网格：宽屏按预览图实际尺寸现算列数，手机竖屏三列。
 *
 * 每套搭配一张卡片，点卡片弹出搭配详情。网格铺满内容区，内容可以滚进顶栏与导航栏后面
 * （沉浸），安全区折进 contentPadding。
 */
@Composable
private fun WardrobeGrid(
    entries: List<WardrobeEntry>,
    padding: PaddingValues,
    onEntryClick: (WardrobeEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val wide = isWideGridLayout()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val layout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = WardrobeNaturalCardWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        val columns = layout?.columns ?: WardrobePortraitColumns
        val sideGutter = layout?.sideGutter ?: GridSpacing
        val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }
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
            items(items = entries, key = { it.id }) { entry ->
                WardrobeCard(
                    entry = entry,
                    onClick = { onEntryClick(entry) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

/** 一套搭配的卡片：卡面只放整幅头像预览图，点击弹出搭配详情。 */
@Composable
private fun WardrobeCard(
    entry: WardrobeEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = PreviewCardCornerRadius,
        // 预览图要贴到卡片边缘，内边距由内容自己加。
        insideMargin = PaddingValues(0.dp),
        colors = regularCardColors(),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(AvatarAspectRatio)
                .padding(WardrobePreviewImageInset),
            contentAlignment = Alignment.Center,
        ) {
            AvatarPreview(
                outfit = entry.outfit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * 搭配详情弹层内容：上方放大预览，下方按槽位顺序（帽子 → 翅膀）列出全部七个槽位的卡
 * （左方图、右槽位名 + 饰品名，没穿戴的槽位图用占位图 `card_data_x`、标题显「不穿戴」），
 * 手机竖屏一行一件、宽屏一行两件；删除在弹层标题行左上角、导出图片在右上角（由 [WardrobeScreen] 提供），
 * 弹层底部悬浮主色按钮「穿上这套」（[onWear]）。
 *
 * 预览图不垫底色，直接摆在弹层面板上；每件饰品整行包一张弹层内容卡（[sheetCardColor] 底），
 * 与面板区分边界。底部悬浮按钮固定在内容区下方，滚动内容自己补上按钮占位与系统导航栏高度，
 * 最后一行饰品才不会被按钮或底边裁掉。
 */
@Composable
private fun WardrobeDetail(
    entry: WardrobeEntry,
    itemsById: Map<String, AvatarItem>,
    onWear: () -> Unit,
) {
    val navigationBarBottom =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = DetailWearButtonClearance + navigationBarBottom),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                AvatarPreview(
                    outfit = entry.outfit,
                    modifier = Modifier
                        .height(DetailPreviewHeight)
                        .aspectRatio(AvatarAspectRatio),
                )
            }
            val wornColumns = if (isWideGridLayout()) WornWideColumns else WornPortraitColumns
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AvatarSlot.entries.chunked(wornColumns).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowSlots.forEach { slot ->
                            val itemId = entry.outfit.itemId(slot)
                            WornItemCard(
                                slot = slot,
                                itemId = itemId,
                                name = when {
                                    itemId == null -> NoItemLabel
                                    else -> itemsById[itemId]?.name ?: "未知饰品"
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        // 宽屏最后一行只有一件（翅膀）时补个占位，保持左对齐不拉伸。
                        repeat(wornColumns - rowSlots.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        // 底部悬浮主色按钮：固定在内容区下方，滚动内容自己留出占位。
        Button(
            onClick = onWear,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = DetailWearButtonBottomPadding + navigationBarBottom),
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(
                text = "穿上这套",
                style = MiuixTheme.textStyles.button,
                maxLines = 1,
            )
        }
    }
}

/**
 * 详情里的一件饰品：整行包一张弹层内容卡，左侧缩略图，右侧槽位名 + 饰品名。
 *
 * [itemId] 为 null 表示该槽位没穿戴：标题显「不穿戴」，图用数据包占位图 `card_data_x`；
 * 卡片没有点击动作，仍挂 SINK 按压与触摸高光（空 onClick 才能带上 indication），
 * 与其它可点卡片手感一致。
 */
@Composable
private fun WornItemCard(
    slot: AvatarSlot,
    itemId: String?,
    name: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = PreviewCardCornerRadius,
        insideMargin = PaddingValues(12.dp),
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (itemId == null) {
                PackImage(
                    id = NoItemImageId,
                    modifier = Modifier.size(WornThumbnailSize),
                    contentDescription = name,
                )
            } else {
                val thumbnail = rememberAvatarThumbnail(itemId)
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail,
                        contentDescription = name,
                        modifier = Modifier.size(WornThumbnailSize),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Spacer(modifier = Modifier.size(WornThumbnailSize))
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
            ) {
                Text(
                    text = slot.label,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    maxLines = 1,
                )
                Text(
                    text = name,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
