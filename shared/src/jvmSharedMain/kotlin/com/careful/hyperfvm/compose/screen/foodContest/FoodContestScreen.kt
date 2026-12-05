package com.careful.hyperfvm.compose.screen.foodContest

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.foodContest.FoodContestRepository
import com.careful.hyperfvm.compose.data.foodContest.FoodContestState
import com.careful.hyperfvm.compose.data.foodContest.FoodContestWeek
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.overScrollHorizontal
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** TabRow 在顶栏 bottomContent 里的上下留白，与兑换清单一致。 */
private val TabRowVerticalPadding = 6.dp

/**
 * 单个 Tab 的最小宽度：要放得下「进阶挑战」这样的四个汉字再加左右留白。
 * 六个 Tab 平分后小于这个宽度时，整条 Tab 条变成可横向滚动的行。
 */
private val TabMinWidth = 100.dp

/**
 * 轻透磨砂 TabRow 的 Tab 间距：miuix 的默认值就是 9dp，这里显式传一遍，
 * 行宽估算（[TabMinWidth] × N + 间距）才能与它对齐。
 */
private val FrostedTabGap = 9.dp

/**
 * 玻璃胶囊的阴影会探出 Tab 本体，横向滚动的容器会把超出部分裁掉。
 * 给滚动内容上下留这么多空白，阴影就落在可绘制范围内。
 */
private val GlassShadowBleed = 12.dp

/**
 * Tab 条左右留白：写在滚动内容内侧，跟着内容一起滑走。
 * 静止时 Tab 与屏幕边保持 12dp；滑到最左 / 最右时留白滑出视口，
 * Tab 直接贴屏幕边缘，而不是在屏幕内先被容器裁出一道硬边。
 */
private val TabSideInset = 12.dp

/** 读不到任务数据时兜底的周 Tab：保持 TabRow 外观稳定，与当前活动的四期一致。 */
private val DefaultWeekTabs = listOf("第1周", "第2周", "第3周", "第4周")

/**
 * Tab 标题：奖励 + 进阶挑战 + 按配置周数生成的周 Tab。
 *
 * 周数跟着 `newtask.xml` 的 `startTime` 分组走；任务文件没读到（或还没加载完）
 * 时退回默认四期，多出来的周 Tab 给空态提示。
 */
private fun foodContestTabs(weeks: List<FoodContestWeek>): List<String> =
    listOf("奖励", "进阶挑战") +
        if (weeks.isEmpty()) DefaultWeekTabs else weeks.map { "第${it.index}周" }

/** 手势说明。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "获取美食大赛配置失败，请检查网络后重试。"

/**
 * 美食大赛的奖励与任务清单页，入口在仪表盘美食大赛弹层的开始 / 结束日期卡下方。
 *
 * 顶栏下方是奖励 / 进阶挑战 / 每周任务三组 Tab，样式与兑换清单一致：
 * 手机竖屏放不下时整条横向滑动，翻页时选中项自动滚到中间。
 *
 * 奖励子页读配置包 `food_contest.xml`，进阶挑战与每周任务读 `newtask.xml`，
 * 都由 [FoodContestRepository] 一次性解析；周数与每周的版块数都跟着配置走。
 *
 * 数据源与假期特惠各页同口径：内存里已有配置就直接渲染，进程被回收过才重新
 * 读配置包（磁盘缓存 → 联网兜底）。失败时给说明卡与「重新加载」。
 *
 * 配置在转场期间就开读（IO 线程，不占主线程），但整页内容要等转场结束后的下一帧
 * 才渲染，转场期间只显示加载指示器——奖励子页一上场就要组合几十张卡，
 * 若在转场收尾时插进来会和转场动画抢同一帧预算。
 */
@Composable
internal fun FoodContestScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    // 内存里已有这份配置就先渲染；进程被回收过才重新读包。
    var state by remember { mutableStateOf(FoodContestRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    // 转场门禁只拦「这次真要读配置」的进入：缓存命中时内容第一帧就在，直接渲染，
    // 不必先在转场里转一圈。没缓存时配置在转场期间就开读（IO 线程），但整页内容要等
    // 转场结束后的下一帧才渲染，避免奖励子页一次性组合几十张卡与转场动画同帧抢帧。
    // contentReady 一旦置 true 就不再回退：返回转场时内容不会突然消失。
    val transitionRunning = LocalNavTransitionScope.current.isRunning
    var contentReady by remember { mutableStateOf(state != null) }
    LaunchedEffect(transitionRunning) {
        if (transitionRunning || contentReady) return@LaunchedEffect
        // 多等一帧：转场收尾那一帧仍在播旧内容，同帧重组会抢帧。
        withFrameNanos { }
        contentReady = true
    }

    // Tab 数量随周数据走：任务文件没读到（或还在加载）时用默认四期兜底。
    val ready = state as? FoodContestState.Ready
    val weeks = ready?.config?.weeks.orEmpty()
    // 转场结束前按兜底周数渲染：Tab 条常驻顶栏，转场中途换列表也会多一次重组。
    val tabs = remember(contentReady, weeks.size) {
        foodContestTabs(if (contentReady) weeks else emptyList())
    }
    val pagerState = rememberPagerState(pageCount = { tabs.size })

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    // 数据包缺失时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        // 索引在仓库里建一次、各页面共用：这里只取现成的那份，不再自己扫一遍整表。
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
    }

    // 失败页的「重新加载」：重新读一次配置包（读不到文件时不缓存，这里就能重试）。
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            reloadToken += 1
        }
    }

    LaunchedEffect(reloadToken) {
        if (state == null) loading = true
        state = FoodContestRepository.load(env)
        loading = false
    }

    // 道具详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = "美食大赛",
        subtitle = PageSubtitle,
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 六页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth().padding(top = TabRowVerticalPadding)) {
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                val onTabSelected: (Int) -> Unit = { index ->
                    scope.launch { pagerState.springAnimateToPage(index) }
                }
                // 选中态跟 targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会
                // 途经中间页，targetPage 在动画启动时就是终点。
                FoodContestTabRow(
                    tabs = tabs,
                    selected = pagerState.targetPage,
                    onSelect = onTabSelected,
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            val failed = state as? FoodContestState.Failed
            when {
                // 转场未结束前一律按加载中渲染：配置可能已经回来，整页内容要等页面静止再上场。
                !contentReady -> FoodContestLoading(padding)

                ready != null -> HorizontalPager(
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
                        0 -> FoodContestRewardTab(
                            config = ready.config,
                            itemsById = itemsById,
                            padding = padding,
                            onItemClick = { item ->
                                detailItem = item
                                showDetail = true
                            },
                        )

                        1 -> FoodContestAdvancedTab(
                            tasks = ready.config.advancedTasks,
                            padding = padding,
                        )

                        else -> FoodContestWeekTab(
                            week = ready.config.weeks.getOrNull(page - 2),
                            padding = padding,
                        )
                    }
                }

                loading -> FoodContestLoading(padding)

                else -> RechargeFailedState(
                    padding = padding,
                    message = failed?.message.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = retry,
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
 * 顶栏下方的 Tab 条，样式与兑换清单逐项对齐。
 *
 * 两种材质共用同一套横向滚动容器：左右留白写在滚动内容内侧，跟着内容一起滑走，
 * 滑到两端时 Tab 直接贴到屏幕边缘，而不是被容器在屏幕内先裁出一条硬边。
 *
 * 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏；GlassTabRow 内部是 Row + weight、
 * 自己不会滚，装不下时整条交给外层容器滚。
 * 轻透磨砂：miuix 的 TabRow 没有 contentPadding，装不下时只能把它定宽成内容宽、
 * 让它自己的 LazyRow 无路可滚，同样交给外层容器——留白才能跟着内容滑走。
 * 主题风格切换时两者一起淡入淡出，不要瞬间换形。
 */
@Composable
private fun FoodContestTabRow(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val settings = LocalAppSettings.current
    Crossfade(
        targetState = settings.isGlassStyle,
        animationSpec = tween(ThemeStyleFadeMillis),
        label = "foodContestTabRowStyle",
    ) { glassStyle ->
        // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在
        // 它自己的子组合里，调用点那时读到的是默认值 null。
        val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
        // 上下留白：玻璃胶囊的阴影会探出 Tab 本体，滚动容器会裁掉超出部分，上下各留
        // GlassShadowBleed 给它可绘制的范围；轻透磨砂的 Tab 没有阴影，底部按常规 TabRow
        // 页面（食神谱合集等的 vertical 6dp）补 TabRowVerticalPadding——顶栏的模糊区
        // 要一直盖到这段留白，TabRow 下沿才不会直接贴住模糊的硬边界。
        val topBleed = if (glassStyle) GlassShadowBleed else 0.dp
        val bottomBleed = if (glassStyle) GlassShadowBleed else TabRowVerticalPadding
        // Tab 间距：玻璃胶囊之间 12dp，miuix TabRow 默认 9dp，行宽估算跟着它走。
        val tabGap = if (glassStyle) GlassTabRowDefaults.TabGap else FrostedTabGap
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val rowWidth = maxOf(
                maxWidth - TabSideInset * 2,
                TabMinWidth * tabs.size + tabGap * (tabs.size - 1),
            )
            val scrollState = rememberScrollState()
            val density = LocalDensity.current
            val insetPx = with(density) { TabSideInset.toPx() }
            val stepPx = with(density) { (TabMinWidth + tabGap).toPx() }
            val tabPx = with(density) { TabMinWidth.toPx() }
            val viewportPx = with(density) { maxWidth.toPx() }
            val maxScrollPx = with(density) {
                (rowWidth + TabSideInset * 2 - maxWidth).toPx()
            }.coerceAtLeast(0f)
            // 翻页时把选中 Tab 滚到中间，用户才知道自己滑到了哪一页。
            LaunchedEffect(selected, rowWidth) {
                val target = (insetPx + stepPx * selected -
                    (viewportPx - tabPx) / 2).coerceIn(0f, maxScrollPx)
                scrollState.animateScrollTo(target.toInt())
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .overScrollHorizontal(
                        isEnabled = {
                            scrollState.canScrollBackward || scrollState.canScrollForward
                        },
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .desktopHorizontalScroll(scrollState)
                        .horizontalScroll(scrollState, overscrollEffect = null)
                        .padding(
                            start = TabSideInset,
                            top = topBleed,
                            end = TabSideInset,
                            bottom = bottomBleed,
                        ),
                ) {
                    if (glassStyle) {
                        GlassTabRow(
                            tabs = tabs,
                            selectedIndex = selected,
                            onSelect = onSelect,
                            backdrop = LocalBlurBackdrop.current,
                            modifier = Modifier.width(rowWidth),
                        )
                    } else {
                        // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface。
                        val colors = TabRowDefaults.tabRowColors(
                            backgroundColor = if (blurAvailable) {
                                Color.Transparent
                            } else {
                                MiuixTheme.colorScheme.surface
                            },
                        )
                        // 定宽成内容宽：宽度刚好等于整行 Tab，miuix 内部的 LazyRow 无路可滚，
                        // 横向滑动全部交给外层容器，左右留白才会跟着一起滑走。
                        TabRow(
                            tabs = tabs,
                            selectedTabIndex = selected,
                            onTabSelected = onSelect,
                            modifier = Modifier.width(rowWidth),
                            colors = colors,
                            minWidth = TabMinWidth,
                            itemSpacing = tabGap,
                        )
                    }
                }
            }
        }
    }
}

/** 第一次取配置：居中转圈，不提前画空表。 */
@Composable
private fun FoodContestLoading(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Text(
                text = "正在获取美食大赛配置",
                modifier = Modifier.padding(top = 12.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
        }
    }
}
