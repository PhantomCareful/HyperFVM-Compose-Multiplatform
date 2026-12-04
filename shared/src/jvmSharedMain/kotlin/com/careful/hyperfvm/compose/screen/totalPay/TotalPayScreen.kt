package com.careful.hyperfvm.compose.screen.totalPay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.totalPay.TotalPayRepository
import com.careful.hyperfvm.compose.data.totalPay.TotalPayState
import com.careful.hyperfvm.compose.data.totalPay.TotalPayTier
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeRewardCard
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardNaturalWidth
import com.careful.hyperfvm.compose.screen.holidayDeals.itemDisplayName
import com.careful.hyperfvm.compose.shared.*
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalRowWidth
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 手机竖屏每行四张道具卡，与假期特惠一致。 */
private const val PortraitColumns = 4

/** 网格间距，同时也是卡片与页面左右边缘的距离。 */
private val GridSpacing = 12.dp

/** 档位标题上下的呼吸位：与网格间距合起来形成版块分隔。 */
private val TierTitleVerticalPadding = 10.dp

/** 封面的展示宽度：24 张横排，手机上一屏露出两张多，左右滑几次能扫完。 */
private val CoverWidth = 128.dp

/** 封面原图 287×316，按原比例展示，裁切不会丢内容。 */
private const val CoverAspect = 287f / 316f

/** 两套充值页共用的手势说明。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案。 */
private const val DefaultErrorTips = "获取累计充值配置失败，请检查网络后重试。"

/**
 * 24 张档位封面，顺序与 `TDTotalPayUI.swf` 里 Sprite 62 的 24 帧一致。
 *
 * SWF 的图片角色 id 是 14、16、…、60（间隔 2），这里按档位序号 1~24 直接排好；
 * 配置里档位多于 24 时，多出来的档位不显示封面，不影响奖品列表。
 */
private val CoverDrawables: List<DrawableResource> = listOf(
    Res.drawable.total_pay_cover_01,
    Res.drawable.total_pay_cover_02,
    Res.drawable.total_pay_cover_03,
    Res.drawable.total_pay_cover_04,
    Res.drawable.total_pay_cover_05,
    Res.drawable.total_pay_cover_06,
    Res.drawable.total_pay_cover_07,
    Res.drawable.total_pay_cover_08,
    Res.drawable.total_pay_cover_09,
    Res.drawable.total_pay_cover_10,
    Res.drawable.total_pay_cover_11,
    Res.drawable.total_pay_cover_12,
    Res.drawable.total_pay_cover_13,
    Res.drawable.total_pay_cover_14,
    Res.drawable.total_pay_cover_15,
    Res.drawable.total_pay_cover_16,
    Res.drawable.total_pay_cover_17,
    Res.drawable.total_pay_cover_18,
    Res.drawable.total_pay_cover_19,
    Res.drawable.total_pay_cover_20,
    Res.drawable.total_pay_cover_21,
    Res.drawable.total_pay_cover_22,
    Res.drawable.total_pay_cover_23,
    Res.drawable.total_pay_cover_24,
)

/**
 * 13 张星级角标，顺序与 `TDTotalPayUI.swf` 里 DefCard 的 defStar 剪辑一致：第 n 张就是 n 级。
 *
 * 游戏里就是在道具图的左上角叠这张图，这里照搬；配置里出现超过 13 级的道具时不叠角标。
 */
private val StarBadges: List<DrawableResource> = listOf(
    Res.drawable.star_level_01,
    Res.drawable.star_level_02,
    Res.drawable.star_level_03,
    Res.drawable.star_level_04,
    Res.drawable.star_level_05,
    Res.drawable.star_level_06,
    Res.drawable.star_level_07,
    Res.drawable.star_level_08,
    Res.drawable.star_level_09,
    Res.drawable.star_level_10,
    Res.drawable.star_level_11,
    Res.drawable.star_level_12,
    Res.drawable.star_level_13,
)

/** 取某件道具的星级角标：等级从 1 起，0 表示没有等级概念（[List.getOrNull] 会直接返回 null）。 */
private fun starBadge(level: Int): DrawableResource? = StarBadges.getOrNull(level - 1)

/**
 * 「累计充值」页：顶部是 24 档奖励封面的横向画廊，下面是逐档的「累计充值XX点券」
 * 分节标题与奖品卡。
 *
 * 数据来自游戏的 `pay_award.xml`（见 [TotalPayRepository]），奖品名称查同一份配置包的
 * card_desc.xml、图片走数据包。点封面会快速滚动到对应档位的标题；列表滚过画廊后右下角浮出回顶按钮。
 *
 * 列数沿用假期特惠：手机竖屏固定四列；手机横屏、平板与桌面按道具图的原始尺寸排成
 * 居中的换行块，档位标题的横线也收在块内。
 */
@Composable
fun TotalPayScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(TotalPayRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var error by remember { mutableStateOf<String?>(null) }
    // 失败页的「重新加载」要跳过磁盘缓存重新下载；首次进入则走 load 的缓存优先路径。
    var reloadToken by remember { mutableIntStateOf(0) }
    var retryRequested by remember { mutableStateOf(false) }

    // 主界面刷新成功后，正在显示的这页也跟着换数据。
    LaunchedEffect(Unit) {
        TotalPayRepository.state.collect { ready ->
            if (ready != null) {
                state = ready
                error = null
            }
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = state != null
        if (!hasData) loading = true
        val result = if (retryRequested) {
            TotalPayRepository.refresh(env)
        } else {
            TotalPayRepository.load(env)
        }
        when (result) {
            is TotalPayState.Ready -> {
                state = result
                error = null
            }

            is TotalPayState.Failed -> if (!hasData) error = result.message
        }
        loading = false
        retryRequested = false
    }

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    // 道具表读取失败时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    val tiers = state?.config?.tiers.orEmpty()
    val wide = isWideGridLayout()
    // 点封面跳转的落点：第 0 项是画廊，之后每档固定占「标题 + 道具」两项。
    val tierStarts = remember(tiers) {
        var index = 1
        tiers.map {
            index.also { index += 2 }
        }
    }

    // 画廊滚出屏幕（第一档标题顶到顶栏）后浮出回顶按钮。
    val showFab by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex >= 1 }
    }

    ScreenScaffold(
        title = "累计充值",
        subtitle = PageSubtitle,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
        floatingActionButton = {
            // 显隐只做缩放、不叠淡入淡出：透明度会给按钮建离屏层，把阴影裁成矩形。
            AnimatedVisibility(
                visible = showFab && tiers.isNotEmpty(),
                enter = scaleIn(animationSpec = folmeSpring(damping = 1f, response = 0.35f)),
                exit = scaleOut(animationSpec = folmeSpring(damping = 0.95f, response = 0.2f)),
            ) {
                val onFabClick: () -> Unit = {
                    // 程序化滚动不派发 nested scroll：回顶期间逐帧按列表真实位置同步顶栏。
                    scope.launch {
                        val follower = launch {
                            snapshotFlow { listState.topItemPosition() }
                                .takeWhile { it.index > 0 || it.offsetPx > 0 }
                                .collect { topBarSync.syncToTopItem() }
                        }
                        listState.animateScrollToItem(0)
                        follower.cancel()
                        val top = listState.topItemPosition()
                        if (top.index == 0 && top.offsetPx == 0) topBarSync.syncExpanded()
                    }
                }
                if (LocalAppSettings.current.isGlassStyle) {
                    GlassFloatingActionButton(
                        onClick = onFabClick,
                        backdrop = LocalBlurBackdrop.current,
                    ) {
                        BackToTopIcon()
                    }
                } else {
                    FloatingActionButton(onClick = onFabClick) {
                        BackToTopIcon()
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state is TotalPayState.Ready -> TotalPayList(
                    tiers = tiers,
                    itemsById = itemsById,
                    listState = listState,
                    padding = padding,
                    wide = wide,
                    onCoverClick = { index ->
                        val target = tierStarts.getOrNull(index) ?: return@TotalPayList
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        // 跳转前先把顶栏折起来，落点不会被展开的大标题挡住。
                        topBarSync.syncCollapsed()
                        scope.launch { listState.animateScrollToItem(target) }
                    },
                    onItemClick = { item ->
                        detailItem = item
                        showDetail = true
                    },
                )

                loading -> TotalPayLoadingState(padding)

                else -> RechargeFailedState(
                    padding = padding,
                    message = error.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = {
                        if (!loading) {
                            loading = true
                            error = null
                            retryRequested = true
                            reloadToken += 1
                        }
                    },
                )
            }

            // 弹层必须放在 Scaffold 的 content 里：miuix 的弹窗宿主由 Scaffold 提供。
            AppBottomSheet(
                show = showDetail,
                title = "道具详情",
                onDismissRequest = { showDetail = false },
                onDismissFinished = { detailItem = null },
            ) {
                val item = detailItem
                // 弹层面板底部不另给内容留白，这里自己补：卡片贴着屏幕底边会被裁掉一截。
                val navigationBarBottom =
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp + navigationBarBottom),
                ) {
                    val entry = item?.let { itemsById[it.itemId.lowercase()] }
                    if (entry != null) {
                        ItemDetailCard(entry = entry)
                    } else {
                        // 配置里有、道具表里没有：多半是游戏配置比活动配置旧。
                        TipsCard(
                            tips = "道具表里没有找到这件道具（${item?.itemId.orEmpty()}），" +
                                "可能是游戏配置还没有更新。",
                            outerPadding = PaddingValues(0.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 档位列表：画廊占首项，之后每档一个分节标题加一组奖品卡。
 *
 * 用 [LazyColumn] 而不是网格：画廊要像增幅卡 chip 行那样整条铺到屏幕两侧，它得是
 * 列表里一个自然的整宽条目，不能再被网格的内边距缩窄；档位内部再由 [PortraitItemRows]
 * 自己排四列，卡片宽度与原来的四列网格一致。
 *
 * 道具卡的排法与假期特惠一致：手机竖屏固定四列；手机横屏与宽屏改为每档一个
 * 居中的换行块，卡片按原始尺寸 [RewardCardNaturalWidth] 定宽，档位标题的横线
 * 也收成同宽。
 */
@Composable
private fun TotalPayList(
    tiers: List<TotalPayTier>,
    itemsById: Map<String, ItemEntry>,
    listState: LazyListState,
    padding: PaddingValues,
    wide: Boolean,
    onCoverClick: (Int) -> Unit,
    onItemClick: (RechargeItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 画廊的横滑状态提到列表层：画廊滚出屏幕后条目会被回收，状态跟着条目走的话
        // 回来时会跳回第一张；放在这一层，竖向滚动往返后仍停在原来那一段。
        val galleryState = rememberLazyListState()
        // 居中块的可用宽度：标题与道具共用一个上限，超出一行时卡片自动换行。
        val usableWidth = (maxWidth - GridSpacing * 2).coerceAtLeast(RewardCardNaturalWidth)
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            state = listState,
            // 左右不再统一缩进：画廊自己铺到屏幕两侧，档位标题与道具卡在各自的条目里让出留白。
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + GridSpacing,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            item(key = "covers") {
                CoverGallery(tiers = tiers, state = galleryState, onCoverClick = onCoverClick)
            }
            tiers.forEach { tier ->
                val title = "累计充值${tier.amount}点券"
                if (wide) {
                    // 标题与道具共用同一块宽：横线延伸到道具卡就停，整块在页内居中。
                    val blockWidth = naturalRowWidth(
                        count = tier.items.size,
                        cardWidth = RewardCardNaturalWidth,
                        spacing = GridSpacing,
                        availableWidth = usableWidth,
                    )
                    item(key = "tier/${tier.level}") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            LineSectionTitle(
                                text = title,
                                modifier = Modifier.width(blockWidth),
                                verticalPadding = TierTitleVerticalPadding,
                            )
                        }
                    }
                    item(key = "items/${tier.level}") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // FlowRow 不固定宽度、由父列居中：卡片宽度取整后多出的零点几像素
                            // 不会把最后一张挤到下一行。
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(
                                    space = GridSpacing,
                                    alignment = Alignment.CenterHorizontally,
                                ),
                                verticalArrangement = Arrangement.spacedBy(GridSpacing),
                            ) {
                                tier.items.forEach { item ->
                                    RechargeRewardCard(
                                        item = item,
                                        displayName = itemDisplayName(item, itemsById, emptyMap()),
                                        starBadge = starBadge(item.level),
                                        starLevel = item.level,
                                        // 道具卡用常规 Card 底色：这页没有「绑定与否」的警示语境。
                                        emphasized = false,
                                        onClick = { onItemClick(item) },
                                        modifier = Modifier.width(RewardCardNaturalWidth),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "tier/${tier.level}") {
                        LineSectionTitle(
                            text = title,
                            modifier = Modifier.padding(horizontal = GridSpacing),
                            verticalPadding = TierTitleVerticalPadding,
                        )
                    }
                    item(key = "items/${tier.level}") {
                        PortraitItemRows(
                            items = tier.items,
                            itemsById = itemsById,
                            onItemClick = onItemClick,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 竖屏下一档的道具卡：每行四张等宽卡，行内与行间都是 [GridSpacing]。
 *
 * 最后一行不满四张时用 [Spacer] 补足一列的权重，卡片不会被拉宽。
 */
@Composable
private fun PortraitItemRows(
    items: List<RechargeItem>,
    itemsById: Map<String, ItemEntry>,
    onItemClick: (RechargeItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GridSpacing),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
    ) {
        items.chunked(PortraitColumns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing),
            ) {
                rowItems.forEach { item ->
                    // weight 得挂在 Row 的直接子节点上：卡片自己包了一层工具提示，
                    // weight 打在卡片上不会被 Row 识别，卡片会按整行宽铺开。
                    Box(modifier = Modifier.weight(1f)) {
                        RechargeRewardCard(
                            item = item,
                            displayName = itemDisplayName(item, itemsById, emptyMap()),
                            starBadge = starBadge(item.level),
                            starLevel = item.level,
                            // 道具卡用常规 Card 底色：这页没有「绑定与否」的警示语境。
                            emphasized = false,
                            onClick = { onItemClick(item) },
                        )
                    }
                }
                // 最后一行不满：用等宽空位补齐，卡片宽度与上一行一致。
                repeat(PortraitColumns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * 顶部画廊：24 档封面横排，点一张跳到对应档位。
 *
 * 与防御卡详情页的增幅卡 chip 行同一套排法：横滑区本身就是整条屏幕宽，
 * 首尾留白放进滚动内容（`contentPadding`）。静止时第一张离屏幕左边一档 [GridSpacing]，
 * 与档位标题、道具卡左对齐；横滑到中段时封面能在屏幕左右边缘自然截断；
 * 滑到底时最后一张同样留出一档留白，与下面内容的右缘对齐。
 *
 * 桌面端摸不到触摸拖拽，[desktopHorizontalScroll] 补上鼠标拖动与竖向滚轮，
 * 与 chip 行同一套手势。
 */
@Composable
private fun CoverGallery(
    tiers: List<TotalPayTier>,
    state: LazyListState,
    onCoverClick: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .desktopHorizontalScroll(state),
            contentPadding = PaddingValues(horizontal = GridSpacing),
            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            items(
                count = tiers.size,
                key = { index -> "cover/${tiers[index].level}" },
            ) { index ->
                val tier = tiers[index]
                CoverCard(tier = tier, onClick = { onCoverClick(index) })
            }
        }
        Text(
            text = "点击封面可快速跳转到对应档位",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            textAlign = TextAlign.Center,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

/**
 * 一张封面：SWF 里提取的档位大图，整卡可点。
 *
 * 封面本身就是一整幅插画，所以不给圆角、也不在图下写金额：圆角会切掉画面四角，
 * 看上去像贴歪了；档位金额交给下面的分节标题。
 */
@Composable
private fun CoverCard(tier: TotalPayTier, onClick: () -> Unit) {
    val drawable = CoverDrawables.getOrNull(tier.level - 1)
    AppCard(
        modifier = Modifier.width(CoverWidth),
        cornerRadius = 0.dp,
        insideMargin = PaddingValues(0.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        if (drawable != null) {
            Image(
                painter = painterResource(drawable),
                contentDescription = "第${tier.level}档：累计充值${tier.amount}点券",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(CoverAspect),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(CoverAspect),
            )
        }
    }
}

/** 第一次取配置：居中转圈，不提前画空网格。 */
@Composable
private fun TotalPayLoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Text(
                text = "正在获取累计充值配置",
                modifier = Modifier.padding(top = 12.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
        }
    }
}

/** 回到顶部的箭头：Back 是左箭头，rotate 正角度为顺时针，转 90° 后箭头朝上。 */
@Composable
private fun BackToTopIcon() {
    Icon(
        imageVector = MiuixIcons.Back,
        contentDescription = "回到顶部",
        modifier = Modifier.rotate(90f),
        tint = Color.White,
    )
}
