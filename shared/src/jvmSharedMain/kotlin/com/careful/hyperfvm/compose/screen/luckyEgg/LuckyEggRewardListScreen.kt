package com.careful.hyperfvm.compose.screen.luckyEgg

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggSection
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggShowItem
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.glass.ListView as GlassListView
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 网格的列间距，同时也是内容与页面左右边缘的距离。 */
private val GridSpacing = 12.dp

/** 奖品卡统一圆角：比大卡片小一档，密排时不显得笨重。 */
private val RewardCardCornerRadius = 16.dp

/** 奖品图与卡片边缘的距离：方格里留一圈呼吸位，图片不会顶到圆角。 */
private val RewardCardInsideMargin = 10.dp

/**
 * 分节标题的内边距：网格本身已有 12dp 内容边距，再加 16dp 正好与
 * `SmallTitle` 默认的 28dp 起笔对齐，和项目其它页面一致。
 */
private val SectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 手机竖屏每行 4 个。 */
private const val PortraitColumns = 4

/**
 * 卡片的原始宽度：道具图 44px（数据包与网络图一致）加两侧各 10dp 留白。
 * 宽屏网格按这个宽度排卡，图片始终 1:1 展示，不会被拉宽失真。
 */
private val RewardCardNaturalWidth = 64.dp

/**
 * 活动配置里 `<type id="1">` 是武器宝石：这一区的道具图取 0x24 高清版。
 * 同 id 的 0x14 图分辨率偏低，放进大网格里发虚；0x24 版实测体积约为两倍。
 */
private const val WeaponGemTypeId = 1

/**
 * 欢乐扭蛋的奖励清单页：按活动配置 `<ShowList>` 的分组展示全部奖品。
 *
 * 配置只读官方包 config.data；包不可用（首次启动还没下好配置包）时整页落到空态，
 * 提示稍后刷新重试。
 *
 * 每张卡是一张道具图，长按以 PlainTooltip 显示道具名称，单击弹出道具详情；
 * 卡片高度与宽度相等（`aspectRatio(1f)`），所以任何一屏里所有卡都严格同尺寸。
 *
 * 列数：手机竖屏固定 4；手机横屏与平板（含桌面窗口）按图片原始尺寸实时算
 * 「刚好放得下」的列数，余宽平分到两侧留白，图片不会被强行放大。
 * 右上角的目录按钮按版块标题跳转，手法与数据图合集页一致
 * （程序化滚动前先同步顶栏，落点再减掉顶栏高度）。
 * 武器宝石（配置 type 1）的道具图取 0x24 高清版，其余版块按默认取图顺序。
 */
@Composable
fun LuckyEggRewardListScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    // 先用仪表盘刷新时留下的解析结果渲染；进程被回收过才从 config.data 再读一份。
    var state by remember { mutableStateOf(LuckyEggRepository.cached()) }
    var loadFinished by remember { mutableStateOf(state != null) }
    LaunchedEffect(Unit) {
        if (state == null) state = LuckyEggRepository.load(env)
        loadFinished = true
    }
    // 只有 Ready 才有可展示的奖品；Missing（配置包不可用或解析失败）走空态提示稍后重试。
    val activity = (state as? LuckyEggState.Ready)?.activity

    val wide = isWideGridLayout()

    // 道具表一次索引好：点击卡片弹详情要用整条记录。
    // 道具表读不到时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<LuckyEggShowItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    // ==================== 目录菜单 ====================

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val gridState = rememberLazyGridState()
    val scrollBehavior = MiuixScrollBehavior()
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { gridState.topItemPosition() },
    )
    val sections = activity?.sections.orEmpty()
    // 每个版块标题在网格里的条目下标：每节占「1 个标题 + 全部奖品」条，与下面的声明顺序一致。
    val sectionStarts = remember(sections) {
        var index = 0
        sections.map { section -> index.also { index += 1 + section.items.size } }
    }
    var jumpTarget by remember { mutableIntStateOf(-1) }
    val indexMenu = remember(sections, sectionStarts) {
        if (sections.isEmpty()) {
            emptyList()
        } else {
            listOf(
                DropdownEntry(
                    items = sections.mapIndexed { index, section ->
                        DropdownItem(
                            text = section.title,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                // 程序化滚动不派发 nested scroll，先把顶栏同步到折叠态。
                                topBarSync.syncCollapsed()
                                jumpTarget = sectionStarts[index]
                            },
                        )
                    },
                ),
            )
        }
    }

    ScreenScaffold(
        title = "奖励清单",
        subtitle = "长按查看道具名称，点击查看详情",
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
        actions = {
            AppIconDropdownMenu(entries = indexMenu, enabled = sections.isNotEmpty()) {
                AppTopBarIcon(
                    base = MiuixIcons.ListView,
                    glass = MiuixIcons.Glass.GlassListView,
                    contentDescription = "目录",
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // 目录跳转的落点要减去顶栏高度：直接滚到 y=0 会被顶栏盖住。
            LaunchedEffect(jumpTarget) {
                val target = jumpTarget
                if (target < 0) return@LaunchedEffect
                val topInset = with(density) { padding.calculateTopPadding().roundToPx() }
                gridState.animateScrollToItem(target, -topInset)
                jumpTarget = -1
            }

            val current = activity
            when {
                current == null && !loadFinished -> LoadingState(padding)
                current == null -> EmptyState(padding, MissingConfigHint)
                current.sections.isEmpty() -> EmptyState(padding, EmptySectionsHint)
                else -> RewardGrid(
                    sections = current.sections,
                    wide = wide,
                    gridState = gridState,
                    padding = padding,
                    onItemClick = { item ->
                        detailItem = item
                        showDetail = true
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
                // 礼包类道具的详情卡很高，超出面板时要在弹层里能滚，否则上面的内容就被切掉了。
                val navigationBarBottom =
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp + navigationBarBottom),
                ) {
                    val entry = item?.let { itemsById[it.imageId.lowercase()] }
                    if (entry != null) {
                        ItemDetailCard(entry = entry)
                    } else {
                        // 配置里有、道具表里没有：多半是游戏配置比活动配置旧。
                        TipsCard(
                            tips = "道具表里没有找到这件道具（${item?.imageId.orEmpty()}），" +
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
 * 奖品网格：每个版块前放一个占满整行的分节标题。
 *
 * [wide] 为 true（手机横屏、平板与桌面窗口）时按 [RewardCardNaturalWidth]
 * 实时算列数，余宽居中留白；手机竖屏保持固定 [PortraitColumns] 列。
 * 单击卡片通过 [onItemClick] 弹道具详情。
 */
@Composable
private fun RewardGrid(
    sections: List<LuckyEggSection>,
    wide: Boolean,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (LuckyEggShowItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val layout = if (wide) {
            naturalGridLayout(
                availableWidth = maxWidth,
                cardWidth = RewardCardNaturalWidth,
                spacing = GridSpacing,
                minGutter = GridSpacing,
            )
        } else {
            null
        }
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(layout?.columns ?: PortraitColumns),
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = layout?.sideGutter ?: GridSpacing,
                end = layout?.sideGutter ?: GridSpacing,
                top = padding.calculateTopPadding() + GridSpacing,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
            // 竖向间距由卡片自己的下边距提供，不用 Arrangement：否则标题与下方卡片之间会
            // 叠成「SmallTitle 的 8dp + 行间距 12dp」，不符合 miuix 的分节标题规范。
            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            sections.forEach { section ->
                item(
                    key = "section/${section.typeId}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    SmallTitle(text = section.title, insideMargin = SectionTitleMargin)
                }
                section.items.forEachIndexed { index, reward ->
                    item(key = "reward/${section.typeId}/$index") {
                        RewardCard(
                            reward = reward,
                            // 武器宝石区取 0x24 高清版，大网格里图标不发虚。
                            preferHighRes = section.typeId == WeaponGemTypeId,
                            onClick = { onItemClick(reward) },
                            modifier = Modifier.padding(bottom = GridSpacing),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 一张奖品卡：Card 里包一张道具图，长按显示名称。
 *
 * 卡片宽度由网格给出（宽屏等于 [RewardCardNaturalWidth]），`aspectRatio(1f)`
 * 让高度跟着宽度走——同一行、跨行、换列数之后所有卡片仍然一样大。
 * 长按看名称、单击看详情，手势与周氪、兑换清单两页一致。
 *
 * 长按与周氪同款：提示卡只负责显示（[AppTooltipBox]），手势交给卡片自己派发，
 * 振动反馈由 [AppCard] 统一给出。
 */
@Composable
private fun RewardCard(
    reward: LuckyEggShowItem,
    preferHighRes: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    AppTooltipBox(
        text = reward.name,
        state = tooltipState,
    ) {
        AppCard(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            cornerRadius = RewardCardCornerRadius,
            insideMargin = PaddingValues(RewardCardInsideMargin),
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
            onLongPress = { scope.launch { tooltipState.show() } },
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ItemIcon(
                    id = reward.imageId,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = reward.name,
                    contentScale = ContentScale.Fit,
                    preferHighRes = preferHighRes,
                )
            }
        }
    }
}

// ==================== 加载 / 空状态 ====================

/** 还在读本地备份：居中转圈，不提前画空网格。 */
@Composable
private fun LoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        InfiniteProgressIndicator(size = 28.dp)
    }
}

/** 没有读到活动配置（或解析失败）：提示稍后刷新重试。 */
private const val MissingConfigHint = "暂未获取到欢乐扭蛋活动配置，请稍后刷新重试"

/** 配置在但奖品清单为空：多半是活动配置还不完整。 */
private const val EmptySectionsHint = "这份欢乐扭蛋配置还没有奖品清单，请稍后刷新重试"

/** 配置里没有可用奖品，或数据包没装／没更新：给一句可执行的说明。 */
@Composable
private fun EmptyState(padding: PaddingValues, message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
    }
}
