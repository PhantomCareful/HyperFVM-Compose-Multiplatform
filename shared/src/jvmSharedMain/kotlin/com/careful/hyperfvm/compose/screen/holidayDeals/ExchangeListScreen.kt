package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.errataCardColors
import com.careful.hyperfvm.compose.component.card.importantCardColors
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.ExchangeCost
import com.careful.hyperfvm.compose.data.rechargeActivity.ExchangeEntry
import com.careful.hyperfvm.compose.data.rechargeActivity.ExchangeTabTitles
import com.careful.hyperfvm.compose.data.rechargeActivity.ExchangeTypeTitles
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityState
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.nameSuffix
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeDateTimeText
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import com.careful.hyperfvm.compose.ui.isTabletLayout
import com.careful.hyperfvm.compose.ui.rememberLazyGridStates
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.glass.ListView as GlassListView
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollHorizontal
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** TabRow 在顶栏 bottomContent 里的上下留白，与食神谱合集页一致。 */
private val TabRowVerticalPadding = 6.dp

/**
 * 单个 Tab 的最小宽度：要放得下「节日兑换」这样的四个汉字再加左右留白。
 * 四个 Tab 平分后小于这个宽度时，[TabRow] 退化成可横向滚动的行
 * （它内部本来就是 LazyRow，宽度不够时自动可滑）。
 */
private val TabMinWidth = 100.dp

/**
 * 玻璃胶囊的阴影会探出 Tab 本体，横向滚动的容器会把超出部分裁掉。
 * 给滚动内容上下留这么多空白，阴影就落在可绘制范围里了（GlassShadows.Float 半径 24px）。
 */
private val GlassShadowBleed = 12.dp

/**
 * Tab 条左右留白：写在滚动内容内侧，跟着内容一起滑走。
 * 静止时胶囊与屏幕边保持 12dp；滑到最左 / 最右时留白滑出视口，
 * 胶囊直接贴屏幕边缘被窗口裁掉，而不是在屏幕内先被容器裁出一道硬边。
 */
private val TabSideInset = 12.dp

/** 网格的列间距，同时也是内容栏与左右边缘的距离。 */
private val GridSpacing = 12.dp

/**
 * 内容栏最大宽度。兑换条目一行里最多要排「三张需求卡 + 等号 + 一张奖励卡」，
 * 比周氪页的四列奖品宽不少，版心相应放宽。
 */
private val ContentMaxWidth = 840.dp

/** 兑换条目卡：比大卡片小一档，密排时不显得笨重。 */
private val EntryCardCornerRadius = 16.dp

/** 兑换条目卡的内边距：标题行与道具行共用这一圈留白。 */
private val EntryCardInsideMargin = PaddingValues(12.dp)

/** 条目里单件道具卡：圆角与内边距再小一档，四张并排才不会挤成一团。 */
private val TileCornerRadius = 12.dp
private val TileInsideMargin = PaddingValues(6.dp)

/** 「+」「=」这一列的固定宽度：既留出呼吸位，又不至于把道具卡压得太窄。 */
private val SignWidth = 14.dp

/**
 * 需求区固定三个槽位：配置里不足三项的兑换用占位图补齐，
 * 所有条目的「需求 = 奖励」结构对齐一致。
 */
private const val RequiredSlots = 3

/** 空槽位的占位图（数据包内置）。 */
private const val EmptySlotImage = "card_data_x"

/** 每页网格最前面固定的跨行项数（「红色卡片表示道具绑定」说明卡）。目录跳转要跳过它。 */
private const val ExchangeHeaderCount = 1

/** 分节标题上下的呼吸位，与周氪页的档位标题一致。 */
private val SectionTitleVerticalPadding = 10.dp

/** 手机竖屏每行一个兑换条目。 */
private const val PortraitColumns = 1

/** 其余场景（手机横屏、平板、桌面）每行两个兑换条目。 */
private const val WideColumns = 2

/** 手势说明。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 当前版块没有在有效期内的条目。 */
private const val EmptyTabTips = "本版块暂无有效期内的兑换项"

/** 货币的兜底名称：道具表里查不到时按 `<point type>` 显示币种。 */
private val PointTypeNames = mapOf(
    1 to "点券",
    2 to "金币",
    3 to "礼券",
    4 to "威望币",
    5 to "魅力币",
)

/**
 * 兑换清单里网格的一项：子版块锚点或一条兑换项。
 *
 * 锚点不参与兑换流程，只在它那条兑换项前插一个分节标题，顺便充当目录跳转的落点。
 */
private sealed interface ExchangeGridItem {

    val key: String

    /** `<exchange exchangeTab>` 抽出的子版块锚点。 */
    data class Section(val tab: Int) : ExchangeGridItem {
        override val key: String get() = "section/$tab"
    }

    /** 一条兑换项。 */
    data class Entry(val entry: ExchangeEntry) : ExchangeGridItem {
        override val key: String get() = "exchange/${entry.id}"
    }
}

/** 目录跳转的落点：第几页的第几个网格项。 */
private data class ExchangeJump(val page: Int, val index: Int)

/**
 * 「假期特惠 · 兑换清单」页。
 *
 * 四个 Tab（节日 / 限时 / 长期 / 其他）与配置里的 type 1~4 一一对应，
 * 只展示当前在有效期内的条目，并按截止时间从早到晚排（与游戏内的展示顺序一致）；
 * 每条上方写截止时间，右上角写可兑换次数。
 *
 * 条目内部按「需求 + 需求 + 需求 = 奖励」排：`<need>` 里的道具与货币各画一张小卡，
 * 之间补「+」，`<award>` 那唯一一件奖励前补「=」，兑现过程一眼能读出来。
 * 需求区固定三个槽位，配置里不足三项的用 `card_data_x` 占位图补齐（不可点、不可长按）。
 *
 * `exchangeTab` 是 type 之下的子版块，整份配置里只有 11 条目录锚点带这个属性，
 * 所以右上角菜单只列当前 Tab 里实际出现的版块，点一下滚到对应条目；
 * 当前 Tab 一个锚点都没有时菜单直接隐藏。
 *
 * 列数：手机竖屏每行 1 条，其余场景每行 2 条。
 *
 * 数据与周氪、单笔共用 [RechargeActivityRepository]：任一页刷新成功，
 * 这里也通过 [RechargeActivityRepository.state] 换成同一份新数据。
 */
@Composable
internal fun ExchangeListScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val settings = LocalAppSettings.current
    val scrollBehavior = MiuixScrollBehavior()
    val pullToRefreshState = rememberPullToRefreshState()
    val pagerState = rememberPagerState(pageCount = { ExchangeTypeTitles.size })
    val gridStates = rememberLazyGridStates(ExchangeTypeTitles.size)
    val scope = rememberCoroutineScope()

    // 手机竖屏一行一条，其余场景一行两条。平板判定看最短边，横屏看窗口宽高比。
    val windowSize = LocalWindowInfo.current.containerSize
    val landscape = windowSize.width > windowSize.height
    val columns = if (isTabletLayout() || landscape) WideColumns else PortraitColumns

    // 内存里已有这份配置就先渲染；进程被回收过才重新联网 / 读缓存。
    var exchanges by remember { mutableStateOf(RechargeActivityRepository.cached()?.config?.exchanges) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(exchanges == null) }
    var refreshing by remember { mutableStateOf(false) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var forceRefresh by remember { mutableStateOf(false) }
    var jumpTarget by remember { mutableStateOf<ExchangeJump?>(null) }

    // 四个版块来自同一次下载：另一页刷新成功后，这里也跟着换成同一份新数据。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            ready?.config?.exchanges?.let { exchanges = it }
        }
    }

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    val requestRefresh: () -> Unit = {
        if (!refreshing) {
            refreshing = true
            forceRefresh = true
            reloadToken += 1
        }
    }

    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            forceRefresh = true
            reloadToken += 1
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = exchanges != null
        if (!hasData) loading = true
        val result = if (forceRefresh) {
            RechargeActivityRepository.refresh(env)
        } else {
            RechargeActivityRepository.load(env)
        }
        when (result) {
            is RechargeActivityState.Ready -> {
                exchanges = result.config.exchanges
                error = null
            }

            is RechargeActivityState.Failed -> if (hasData) {
                toaster.show(RefreshFailedTips)
            } else {
                error = result.message
            }
        }
        loading = false
        refreshing = false
        forceRefresh = false
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    // 每页的网格项：锚点插在它那条兑换项前面，目录跳转的下标按这份列表算。
    val pageItems = remember(exchanges) { buildExchangePages(exchanges.orEmpty()) }

    ScreenScaffold(
        title = "兑换清单",
        subtitle = PageSubtitle,
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 四页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        // 顶栏的滚动连接交给 PullToRefresh 统一编排。
        attachScrollBehavior = false,
        onRefresh = requestRefresh,
        refreshing = refreshing,
        actions = {
            // 目录只列当前 Tab 里实际出现的子版块；一个都没有时按钮不出现。
            val page = pagerState.targetPage.coerceIn(ExchangeTypeTitles.indices)
            val sections = pageItems.getOrNull(page).orEmpty().filterIsInstance<ExchangeGridItem.Section>()
            if (sections.isNotEmpty()) {
                AppIconDropdownMenu(
                    entries = listOf(
                        DropdownEntry(
                            items = sections.map { section ->
                                DropdownItem(
                                    text = ExchangeTabTitles[section.tab].orEmpty(),
                                    onClick = {
                                        val index = pageItems[page].indexOfFirst {
                                            it is ExchangeGridItem.Section && it.tab == section.tab
                                        }
                                        if (index >= 0) jumpTarget = ExchangeJump(page, index)
                                    },
                                )
                            },
                        ),
                    ),
                ) {
                    AppTopBarIcon(
                        base = MiuixIcons.ListView,
                        glass = MiuixIcons.Glass.GlassListView,
                        contentDescription = "子版块目录",
                    )
                }
            }
        },
        bottomContent = {
            Box(modifier = Modifier.padding(vertical = TabRowVerticalPadding)) {
                val tabs = ExchangeTypeTitles
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                val onTabSelected: (Int) -> Unit = { index ->
                    scope.launch { pagerState.springAnimateToPage(index) }
                }
                // 主题风格切换时 TabRow 跟顶栏一起淡入淡出，不要瞬间换形。
                Crossfade(
                    targetState = settings.isGlassStyle,
                    animationSpec = tween(ThemeStyleFadeMillis),
                    label = "exchangeTabRowStyle",
                ) { glassStyle ->
                    if (glassStyle) {
                        // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏。
                        // GlassTabRow 内部是 Row + weight，自己不会滚；窄屏（手机竖屏）下
                        // 光靠平分会把「节日兑换」截成省略号，所以外面套一层横向滚动。
                        // 写法参照防御卡数据页的横滑数据表：回弹挂在外层 Box（nested scroll 的祖先），
                        // 内层 horizontalScroll 负责滚，左右留白与阴影空间写在滚动内容内侧，
                        // 跟着内容一起滑走——滑到边缘时胶囊落在屏幕边，看不出被容器裁出的硬边。
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val rowWidth = maxOf(
                                maxWidth - TabSideInset * 2,
                                TabMinWidth * tabs.size + GlassTabRowDefaults.TabGap * (tabs.size - 1),
                            )
                            val scrollState = rememberScrollState()
                            val density = LocalDensity.current
                            val insetPx = with(density) { TabSideInset.toPx() }
                            val stepPx = with(density) {
                                (TabMinWidth + GlassTabRowDefaults.TabGap).toPx()
                            }
                            val tabPx = with(density) { TabMinWidth.toPx() }
                            val viewportPx = with(density) { maxWidth.toPx() }
                            val maxScrollPx = with(density) {
                                (rowWidth + TabSideInset * 2 - maxWidth).toPx()
                            }.coerceAtLeast(0f)
                            // 翻页时把选中 Tab 滚到中间，用户才知道自己滑到了哪一页。
                            LaunchedEffect(pagerState.targetPage, rowWidth) {
                                val target = (insetPx + stepPx * pagerState.targetPage -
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
                                            horizontal = TabSideInset,
                                            vertical = GlassShadowBleed,
                                        ),
                                ) {
                                    GlassTabRow(
                                        tabs = tabs,
                                        selectedIndex = pagerState.targetPage,
                                        onSelect = onTabSelected,
                                        backdrop = LocalBlurBackdrop.current,
                                        modifier = Modifier.width(rowWidth),
                                    )
                                }
                            }
                        }
                    } else {
                        // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在
                        // 它自己的子组合里，调用点那时读到的是默认值 null。
                        val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                        // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface。
                        val colors = TabRowDefaults.tabRowColors(
                            backgroundColor = if (blurAvailable) {
                                Color.Transparent
                            } else {
                                MiuixTheme.colorScheme.surface
                            },
                        )
                        // 选中态跟 targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会
                        // 途经中间页，targetPage 在动画启动时就是终点。
                        // minWidth 按「四个汉字放得下」定：窄屏放不下时它会自己变成可横滑的 TabRow。
                        // 左右留白包在外面：miuix 的 TabRow 没有 contentPadding，包不进滚动内容里。
                        Box(modifier = Modifier.padding(horizontal = TabSideInset)) {
                            TabRow(
                                tabs = tabs,
                                selectedTabIndex = pagerState.targetPage,
                                onTabSelected = onTabSelected,
                                colors = colors,
                                minWidth = TabMinWidth,
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            ExchangeJumpEffect(
                jumpTarget = jumpTarget,
                onJumpConsumed = { jumpTarget = null },
                gridStates = gridStates,
                padding = padding,
            )
            PullToRefresh(
                isRefreshing = refreshing,
                onRefresh = requestRefresh,
                modifier = Modifier.fillMaxSize(),
                pullToRefreshState = pullToRefreshState,
                topAppBarScrollBehavior = scrollBehavior,
                // 指示器避开折叠顶栏：内容顶部内边距正好就是顶栏高度。
                contentPadding = PaddingValues(top = padding.calculateTopPadding()),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                refreshTexts = listOf(
                    "下拉刷新数据",
                    "松开立即刷新",
                    "正在刷新",
                    "刷新完成",
                ),
            ) {
                val current = exchanges
                when {
                    current != null -> HorizontalPager(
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
                        ExchangeGrid(
                            items = pageItems[page],
                            itemsById = itemsById,
                            columns = columns,
                            gridState = gridStates[page],
                            padding = padding,
                            onItemClick = { item ->
                                detailItem = item
                                showDetail = true
                            },
                        )
                    }

                    loading -> RechargeLoadingState(padding)
                    else -> RechargeFailedState(
                        padding = padding,
                        message = error.orEmpty().ifEmpty { DefaultErrorTips },
                        onRetry = retry,
                    )
                }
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
                        // 配置里有、道具表里没有：多半是数据包比活动配置旧。
                        TipsCard(
                            tips = "道具表里没有找到这件道具（${item?.itemId.orEmpty()}），" +
                                "可能是数据包还没有更新。",
                            outerPadding = PaddingValues(0.dp),
                        )
                    }
                }
            }
        }
    }
}

/** 目录跳转：程序化滚动前先把落点记下，滚完再清空，避免重组后重复触发。 */
@Composable
private fun ExchangeJumpEffect(
    jumpTarget: ExchangeJump?,
    onJumpConsumed: () -> Unit,
    gridStates: List<LazyGridState>,
    padding: PaddingValues,
) {
    val density = LocalDensity.current
    LaunchedEffect(jumpTarget) {
        val target = jumpTarget ?: return@LaunchedEffect
        // 落点要减去顶栏高度：直接滚到 y=0 会被顶栏盖住。
        val topInset = with(density) { padding.calculateTopPadding().roundToPx() }
        // 网格最前面还有一张跨行的说明卡，跳过它才是分支标题真正的位置。
        gridStates[target.page].animateScrollToItem(target.index + ExchangeHeaderCount, -topInset)
        onJumpConsumed()
    }
}

/**
 * 按 type 1~4 把兑换项分到四页，锚点插在它那条兑换项前面。
 *
 * 页内顺序与游戏内一致：截止时间越早的排在越前（配置里是打乱的）。
 * [sortedBy] 是稳定排序，截止时间相同的条目保持配置原有顺序，锚点仍落在自己那一批之前。
 */
private fun buildExchangePages(entries: List<ExchangeEntry>): List<List<ExchangeGridItem>> =
    ExchangeTypeTitles.indices.map { index ->
        val type = index + 1
        buildList {
            entries
                .filter { it.type == type }
                .sortedBy { it.endEpochSecond }
                .forEach { entry ->
                    entry.tab
                        ?.takeIf { ExchangeTabTitles.containsKey(it) }
                        ?.let { add(ExchangeGridItem.Section(it)) }
                    add(ExchangeGridItem.Entry(entry))
                }
        }
    }

/** 一页的网格：首项是绑定说明卡，分节标题占整行，兑换条目按列数均分。 */
@Composable
private fun ExchangeGrid(
    items: List<ExchangeGridItem>,
    itemsById: Map<String, ItemEntry>,
    columns: Int,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (RechargeItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 宽屏只收窄内容栏，不增加列数：卡片尺寸不会跟着拉得离谱。
        val sideGutter = if (maxWidth > ContentMaxWidth) (maxWidth - ContentMaxWidth) / 2 else 0.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，下拉才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = sideGutter + GridSpacing,
                end = sideGutter + GridSpacing,
                top = padding.calculateTopPadding() + GridSpacing,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
            verticalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            // 奖品卡的配色说明：绑定过的道具卡是红底，与周氪、单笔两页同一句话、同一配色。
            item(key = "tipsBind", span = { GridItemSpan(maxLineSpan) }) {
                TipsCard(
                    tips = BoundTips,
                    outerPadding = PaddingValues(0.dp),
                    colors = errataCardColors(),
                )
            }
            if (items.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyExchangeState()
                }
            }
            items.forEach { gridItem ->
                when (gridItem) {
                    is ExchangeGridItem.Section -> item(
                        key = gridItem.key,
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        LineSectionTitle(
                            text = ExchangeTabTitles[gridItem.tab].orEmpty(),
                            verticalPadding = SectionTitleVerticalPadding,
                        )
                    }

                    is ExchangeGridItem.Entry -> item(key = gridItem.key) {
                        ExchangeEntryCard(
                            entry = gridItem.entry,
                            itemsById = itemsById,
                            onItemClick = onItemClick,
                        )
                    }
                }
            }
        }
    }
}

/** 当前版块没有可展示条目时的占位。 */
@Composable
private fun EmptyExchangeState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = EmptyTabTips,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 一条兑换项：上边一行写截止时间与兑换次数，下边一行是「需求 + 需求 = 奖励」。
 *
 * 截止时间与次数都用 [SmallTitle]：它本来就是分节小标题的字号，信息层级比卡片正文高，
 * 又与页面其它小标题同一套字号，读起来不突兀。
 */
@Composable
private fun ExchangeEntryCard(
    entry: ExchangeEntry,
    itemsById: Map<String, ItemEntry>,
    onItemClick: (RechargeItem) -> Unit,
) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = EntryCardCornerRadius,
        insideMargin = EntryCardInsideMargin,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 截止时间靠左、兑换次数靠右：一眼能扫到这条还能不能换。
            SmallTitle(
                text = "截止时间：${rechargeDateTimeText(entry.endEpochSecond)}",
                modifier = Modifier.weight(1f, fill = false),
                insideMargin = PaddingValues(0.dp),
            )
            SmallTitle(
                text = "可兑换 ${entry.count} 次",
                insideMargin = PaddingValues(0.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 需求区固定三个槽位：不足的用占位图补齐，与奖励卡的相对位置不会跟着数量跳。
            repeat(RequiredSlots) { index ->
                if (index > 0) ExchangeSign("+")
                val cost = entry.costs.getOrNull(index)
                if (cost == null) {
                    EmptyItemTile(modifier = Modifier.weight(1f))
                } else {
                    val item = cost.toRechargeItem()
                    ExchangeItemTile(
                        item = item,
                        displayName = exchangeItemName(item, cost, itemsById),
                        modifier = Modifier.weight(1f),
                        onClick = { onItemClick(item) },
                    )
                }
            }
            ExchangeSign("=")
            ExchangeItemTile(
                item = entry.award,
                displayName = exchangeItemName(entry.award, null, itemsById),
                modifier = Modifier.weight(1f),
                onClick = { onItemClick(entry.award) },
            )
        }
    }
}

/** 「+」「=」这一列：与道具卡同高居中，颜色压到次要文字。 */
@Composable
private fun ExchangeSign(sign: String) {
    Text(
        text = sign,
        modifier = Modifier.width(SignWidth),
        style = MiuixTheme.textStyles.body2,
        color = MiuixTheme.colorScheme.onBackgroundVariant,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

/**
 * 兑换流程里的一张道具卡：图在上、数量在下，正方形随可用宽度缩放。
 *
 * 配色跟语义走：绑定道具用勘误卡那套淡粉底 + 亮红字，不绑定的用 [importantCardColors]
 * （与 TipsCard 同源），一眼能分出两类。
 *
 * 长按看名称、单击看详情，手势与周氪页完全一致。
 */
@Composable
private fun ExchangeItemTile(
    item: RechargeItem,
    displayName: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    val colors = if (item.bound) errataCardColors() else importantCardColors()
    TooltipBox(
        text = displayName,
        state = tooltipState,
        // enabled = false：Tooltip 只负责显示，长按手势交给下面的卡片自己派发。
        enabled = false,
        // weight 交给外层 Box：里面的卡片要按分配到的宽度定尺寸。
        modifier = modifier,
    ) {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            cornerRadius = TileCornerRadius,
            insideMargin = TileInsideMargin,
            colors = colors,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
            onLongPress = { scope.launch { tooltipState.show() } },
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ItemIcon(
                    id = item.itemId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentDescription = displayName,
                    contentScale = ContentScale.Fit,
                )
                // 数量单独占一行：压在图上会盖住道具图；×1 也照写，每张卡格式统一。
                Text(
                    text = "×${item.num}",
                    modifier = Modifier.fillMaxWidth(),
                    style = MiuixTheme.textStyles.body2,
                    color = colors.contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * 空需求槽位：只画数据包里的 `card_data_x` 占位图，不写数量。
 *
 * 不传 onClick / onLongPress，也不开按压反馈：这里没有任何可交互内容，
 * 点上去不应该有任何回响。
 */
@Composable
private fun EmptyItemTile(modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier.aspectRatio(1f),
        cornerRadius = TileCornerRadius,
        insideMargin = TileInsideMargin,
        colors = CardDefaults.defaultColors(),
    ) {
        ItemIcon(
            id = EmptySlotImage,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

/** 货币消耗还原成一件道具：数量取 `<point value>`，不带绑定角标。 */
private fun ExchangeCost.toRechargeItem(): RechargeItem = when (this) {
    is ExchangeCost.Point -> RechargeItem(itemId = itemId, num = value)
    is ExchangeCost.Item -> RechargeItem(itemId = itemId, num = num, bound = bound)
}

/**
 * 长按提示里的文案：道具名 + 等级 / 有效期的括号；查不到名称时货币退回币种名，
 * 道具退回道具 id。
 */
private fun exchangeItemName(
    item: RechargeItem,
    cost: ExchangeCost?,
    itemsById: Map<String, ItemEntry>,
): String {
    val fallback = (cost as? ExchangeCost.Point)?.let { PointTypeNames[it.type] } ?: item.itemId
    val name = itemsById[item.itemId.lowercase()]?.name ?: fallback
    return name + item.nameSuffix.orEmpty()
}
