package com.careful.hyperfvm.compose.screen.newYear

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.newYear.DogCardConfig
import com.careful.hyperfvm.compose.data.newYear.DogCardRepository
import com.careful.hyperfvm.compose.data.newYear.DogCardState
import com.careful.hyperfvm.compose.data.newYear.LuckyDrawPool
import com.careful.hyperfvm.compose.data.newYear.LuxuryDrawEntry
import com.careful.hyperfvm.compose.data.newYear.isActive
import com.careful.hyperfvm.compose.data.newYear.luckyRulesText
import com.careful.hyperfvm.compose.data.newYear.luxuryRulesText
import com.careful.hyperfvm.compose.data.newYear.tipsText
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.starBadgeLevel
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeRewardCard
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardNaturalWidth
import com.careful.hyperfvm.compose.screen.holidayDeals.itemDisplayName
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalRowWidth
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 两个分页的文案：游戏里幸运转转与豪华转转是两扇窗，这里收进一页的两个 Tab。 */
private val DrawTabTitles = listOf("幸运转转", "豪华转转")

/** 手势说明：幸运转转的卡片只画图与数量，需要长按看名称。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "获取幸运转转配置失败，请检查网络后重试。"

/** 豪华转转的通用货币：抽取与兑换都要花它。 */
private const val LuckyStarName = "幸运星"

/** 分节标题上下的呼吸位，与年活动其它页面一致。 */
private val SectionTitleVerticalPadding = 10.dp

/** 手机竖屏的固定列数：与假期特惠一致，每行四张卡。 */
private const val PoolPortraitColumns = 4

/** 豪华转转行卡的尺寸：与兑换商店一致，右侧不挂货币图。 */
private val DrawIconSize = 44.dp
private val DrawIconGap = 12.dp
private val DrawCardCornerRadius = 16.dp
private val DrawCardInsideMargin = PaddingValues(12.dp)
private val DrawGridSpacing = 12.dp

/** 行卡的最小宽度：再窄一列放「图标 + 名称 + 兑换价」会换行到没地方写。 */
private val DrawItemMinWidth = 320.dp

/**
 * 「X年活动 · 幸运转转」页：幸运转转与豪华转转两个分页。
 *
 * 数据来自游戏配置 `dog_card.xml`（见 [DogCardRepository]）：
 * -「幸运转转」：`<choujiang>` 里 id 2~4 的三个奖池——常规奖池、小保底、大保底，
 *   每节按配置顺序铺道具卡；页首是 `<rules><normal>` 的规则，打折期间再加一张折扣提示；
 * -「豪华转转」：`<super_choujiang>` 的单个奖池，每条带直接兑换的幸运星数，
 *   行卡写法与兑换商店一致（图标 + 名称 + 「直接兑换需要 N 个幸运星」），右侧不挂货币图。
 *
 * 刷新不在这页：配置换新由主界面刷新带动，这里进入时内存里通常
 * 已有数据就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun LuckyDrawScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(pageCount = { DrawTabTitles.size })
    // 两个分页各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val luckyGridState = rememberLazyGridState()
    val luxuryGridState = rememberLazyGridState()

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(DogCardRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var error by remember { mutableStateOf<String?>(null) }
    // 失败页的「重新加载」要跳过磁盘缓存重新下载；首次进入则走 load 的缓存优先路径。
    var reloadToken by remember { mutableIntStateOf(0) }
    var retryRequested by remember { mutableStateOf(false) }

    // 主界面刷新成功后，正在显示的这页也跟着换数据。
    LaunchedEffect(Unit) {
        DogCardRepository.state.collect { ready ->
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
            DogCardRepository.refresh(env)
        } else {
            DogCardRepository.load(env)
        }
        when (result) {
            is DogCardState.Ready -> {
                state = result
                error = null
            }

            is DogCardState.Failed -> if (!hasData) error = result.message
        }
        loading = false
        retryRequested = false
    }

    // 道具表一次索引好：卡片要名称，详情弹层要整条记录。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    // 折扣判定只在进入页面时做一次：活动是分钟级的，页面停留期间不会刚好跨过边界。
    val nowEpochSecond = remember { System.currentTimeMillis() / 1000L }

    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            retryRequested = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "幸运转转",
        subtitle = PageSubtitle,
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 两页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = {
            NewYearTabRow(
                tabs = DrawTabTitles,
                selectedIndex = pagerState.targetPage.coerceIn(DrawTabTitles.indices),
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            val config = state?.config
            when {
                config != null -> HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    // 与主界面一致：只有设置里打开「左右滑动切换页面」才允许手势翻页，
                    // Tab 点击走的程序化动画不受影响。
                    userScrollEnabled = settings.pageUserScroll,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        snapAnimationSpec = PagerNavigationSpringSpec,
                    ),
                    key = { it },
                ) { page ->
                    when (page) {
                        0 -> LuckyDrawPage(
                            config = config,
                            itemsById = itemsById,
                            gridState = luckyGridState,
                            padding = padding,
                            nowEpochSecond = nowEpochSecond,
                            onItemClick = { item ->
                                detailItem = item
                                showDetail = true
                            },
                            onRetry = retry,
                        )

                        else -> LuxuryDrawPage(
                            config = config,
                            itemsById = itemsById,
                            gridState = luxuryGridState,
                            padding = padding,
                            onItemClick = { item ->
                                detailItem = item
                                showDetail = true
                            },
                            onRetry = retry,
                        )
                    }
                }

                loading -> NewYearLoadingState(padding, "正在获取幸运转转配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = error.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = retry,
                )
            }

            NewYearDetailSheet(
                show = showDetail,
                item = detailItem,
                itemsById = itemsById,
                onDismissRequest = { showDetail = false },
                onDismissFinished = { detailItem = null },
            )
        }
    }
}

/** 奖池标题：常规奖池不带门槛，两级保底把需要的点券写在括号里。 */
private fun poolTitle(pool: LuckyDrawPool): String = when (pool.id) {
    2 -> "常规奖池"
    3 -> "小保底（${pool.needConsume}点券）"
    4 -> "大保底（${pool.needConsume}点券）"
    else -> "第${pool.id}奖池"
}

/**
 * 幸运转转的一页：规则说明（打折期间再加一张折扣提示）+ 三个奖池小节。
 *
 * 道具卡的排法与假期特惠一致：手机竖屏固定四列，卡片由网格均分宽度；
 * 手机横屏与宽屏改成每档一个居中的换行块（[FlowRow]），卡片按原始尺寸
 * [RewardCardNaturalWidth] 定宽。宽屏下角标标题也收进同一块宽
 * （[naturalRowWidth]）：两侧横线延伸到道具卡就停，不横跨整行。
 * 带等级的道具（[RechargeItem.level] 大于 0）在图标左上角叠星级角标。
 */
@Composable
private fun LuckyDrawPage(
    config: DogCardConfig,
    itemsById: Map<String, ItemEntry>,
    gridState: LazyGridState,
    padding: PaddingValues,
    nowEpochSecond: Long,
    onItemClick: (RechargeItem) -> Unit,
    onRetry: () -> Unit,
) {
    if (config.luckyPools.isEmpty()) {
        RechargeFailedState(
            padding = padding,
            message = "配置里没有幸运转转的奖池",
            onRetry = onRetry,
        )
        return
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = isWideGridLayout()
        // 居中块的可用宽度：标题与道具共用一个上限，超出一行时卡片自动换行。
        val usableWidth = (maxWidth - NewYearSpacing * 2)
            .coerceAtLeast(RewardCardNaturalWidth)
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 1 else PoolPortraitColumns),
            state = gridState,
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = NewYearSpacing,
                end = NewYearSpacing,
                top = padding.calculateTopPadding() + NewYearSpacing,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(NewYearSpacing),
            verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
        ) {
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(NewYearSpacing)) {
                    TipsCard(tips = config.luckyRulesText, outerPadding = PaddingValues(0.dp))
                    val discount = config.discount
                    if (discount != null && discount.isActive(nowEpochSecond)) {
                        TipsCard(tips = discount.tipsText, outerPadding = PaddingValues(0.dp))
                    }
                }
            }
            config.luckyPools.forEach { pool ->
                if (wide) {
                    // 标题与道具共用同一块宽：横线延伸到道具卡就停，整块在页内居中。
                    val blockWidth = naturalRowWidth(
                        count = pool.items.size,
                        cardWidth = RewardCardNaturalWidth,
                        spacing = NewYearSpacing,
                        availableWidth = usableWidth,
                    )
                    item(key = "title/${pool.id}", span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            LineSectionTitle(
                                text = poolTitle(pool),
                                modifier = Modifier.width(blockWidth),
                                verticalPadding = SectionTitleVerticalPadding,
                            )
                        }
                    }
                    item(key = "items/${pool.id}", span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // FlowRow 不固定宽度、由父列居中：不设宽时换行判断基于整行
                            // 可用宽度，dp→px 取整误差不会把最后一张挤到下一行。
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(
                                    space = NewYearSpacing,
                                    alignment = Alignment.CenterHorizontally,
                                ),
                                verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
                            ) {
                                pool.items.forEach { item ->
                                    RechargeRewardCard(
                                        item = item,
                                        displayName = itemDisplayName(item, itemsById, config.itemNames),
                                        starLevel = item.starBadgeLevel,
                                        emphasized = true,
                                        onClick = { onItemClick(item) },
                                        modifier = Modifier.width(RewardCardNaturalWidth),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "title/${pool.id}", span = { GridItemSpan(maxLineSpan) }) {
                        LineSectionTitle(
                            text = poolTitle(pool),
                            verticalPadding = SectionTitleVerticalPadding,
                        )
                    }
                    itemsIndexed(
                        items = pool.items,
                        key = { index, item -> "item/${pool.id}/$index/${item.itemId}" },
                    ) { _, item ->
                        RechargeRewardCard(
                            item = item,
                            displayName = itemDisplayName(item, itemsById, config.itemNames),
                            starLevel = item.starBadgeLevel,
                            emphasized = true,
                            onClick = { onItemClick(item) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 豪华转转的一页：规则说明 + 单个奖池的兑换清单。
 *
 * 写法与兑换商店的「兑换」页一致：自适应列宽的行卡网格（手机竖屏一列，
 * 横屏与桌面自动扩列），名称下方写「直接兑换需要 N 个幸运星」，右侧不挂货币图。
 */
@Composable
private fun LuxuryDrawPage(
    config: DogCardConfig,
    itemsById: Map<String, ItemEntry>,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (RechargeItem) -> Unit,
    onRetry: () -> Unit,
) {
    if (config.luxuryEntries.isEmpty()) {
        RechargeFailedState(
            padding = padding,
            message = "配置里没有豪华转转的奖池",
            onRetry = onRetry,
        )
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = DrawItemMinWidth),
        state = gridState,
        // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = DrawGridSpacing,
            end = DrawGridSpacing,
            top = padding.calculateTopPadding() + DrawGridSpacing,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(DrawGridSpacing),
        verticalArrangement = Arrangement.spacedBy(DrawGridSpacing),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            TipsCard(tips = config.luxuryRulesText, outerPadding = PaddingValues(0.dp))
        }
        itemsIndexed(
            items = config.luxuryEntries,
            key = { index, entry -> "luxury/$index/${entry.item.itemId}" },
        ) { _, entry ->
            LuxuryEntryCard(
                entry = entry,
                itemsById = itemsById,
                itemNames = config.itemNames,
                onClick = { onItemClick(entry.item) },
            )
        }
    }
}

/**
 * 一条豪华转转的兑换项：左边道具图标，中间名称与兑换价，右侧不带任何图片。
 *
 * 名称走 [itemDisplayName]（含「（30天）」这类有效期后缀），与其它页面同一口径。
 */
@Composable
private fun LuxuryEntryCard(
    entry: LuxuryDrawEntry,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
    onClick: () -> Unit,
) {
    val name = itemDisplayName(entry.item, itemsById, itemNames)
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = DrawCardCornerRadius,
        insideMargin = DrawCardInsideMargin,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ItemIcon(
                id = entry.item.itemId,
                modifier = Modifier.size(DrawIconSize),
                contentDescription = name,
                contentScale = ContentScale.Fit,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = DrawIconGap),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = name,
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "直接兑换需要 ${entry.cost} 个$LuckyStarName",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
