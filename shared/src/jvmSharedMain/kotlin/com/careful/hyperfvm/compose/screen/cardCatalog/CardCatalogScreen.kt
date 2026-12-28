package com.careful.hyperfvm.compose.screen.cardCatalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.careful.hyperfvm.compose.component.card.DefenseCardRow
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardCatalog.CardCategoryOrder
import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardCatalog.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.settings.CardCatalogOrderMode
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.navigation.rememberNavExpansionTarget
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.FilterCrossfade
import com.careful.hyperfvm.compose.ui.flingTapFallback
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 搜索框上下留白；与 InputField 最小高度一起构成顶栏 bottomContent 的高度。 */
private val SearchFieldVerticalPadding = 6.dp

/**
 * 结果区内容与顶栏（含搜索框）的间距。
 *
 * 顶栏模糊层在底部还有一小段过渡，贴太近的文字会被压进模糊里；
 * 留出 14dp，让「输入卡名或拼音开始搜索」完整露在模糊带下面。
 */
private val SearchResultTopGap = 14.dp

/** 结果列表的左右内边距，状态小标题、计数行与卡片共用。 */
private val ResultSidePadding = 12.dp

/** 列表内文字的左侧缩进：叠在列表 12dp 上后与卡片内文字（12 + 16dp）对齐。 */
private val SectionHeaderIndent = 16.dp

/**
 * 类别模式分节标题的内边距：列表本身已有 12dp 内容边距，再加 16dp 正好与
 * `SmallTitle` 默认的 28dp 起笔对齐，和项目其它页面一致。
 */
private val SectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 目录卡片之间的竖向间距。 */
private val CardSpacing = 10.dp

/** 点击未登记详情页的卡时弹出的提示（目录页与仪表盘返场名单共用）。 */
internal const val CardDetailComingSoonHint = "开发中，敬请期待"

/**
 * 这张卡详情页的目标路由；未登记在 [CardLibrary] 的卡返回 null（点击只弹「开发中」）。
 *
 * 目录列表与搜索结果都靠它决定挂不挂「一镜到底」的起点：
 * 没有详情页的卡不跳转，挂了源反而会在提示弹出时多折一层空转场。
 * [fromCatalog] 为 true 时详情页提供按目录顺序的上一张 / 下一张翻页；
 * 仪表盘返场名单这类其它入口传 false，与食神谱、相关卡片保持一致。
 */
internal fun DefenseCard.detailRoute(fromCatalog: Boolean = true): Route.CardDetail? {
    val image = forms.first().image
    return if (CardLibrary.cardOf(image) != null) Route.CardDetail(image, fromCatalog = fromCatalog) else null
}

/**
 * 「防御卡」Tab 的目录页。
 *
 * 顶部的版本 / 收录数量概览区由 [CatalogOverview] 提供。目录支持两种排序模式，由设置里的
 * 「目录排序偏好」决定（[CardCatalogOrderMode]）：
 * - 按拼音顺序（默认）：列表按主名拼音分节（0 / A-Z / #），右侧悬浮字母索引条按分节跳转。
 * - 按数据表类别顺序：列表按所属分类分节（见 [CardCategoryOrder]），每个分类前放
 *   [SmallTitle]；不显示字母索引条，列表也不再为索引条留出右侧间距，顶栏筛选按钮右侧
 *   追加目录按钮，菜单里选任意分类即可快速跳转。
 *
 * 两种模式右上角都有筛选按钮（全部 / 普通 / 融合 / 金 / 生肖 / 星座，可多选）；列表与搜索
 * 都跟着排序模式走，筛选结果再按当前排序模式排序分节。
 * 点击已登记的卡进详情页，未登记的卡片只弹「开发中」提示。
 *
 * 布局要点：
 * - 搜索框作为顶栏的 `bottomContent` 挂在标题下方，属于顶栏的一部分：内容从它
 *   底下穿过，柔光玻璃下渐进模糊带盖住它的上半截。
 * - 搜索交互与动画沿用 miuix 官方 `SearchBar` 的写法：取消按钮用
 *   `expandHorizontally + slideInHorizontally` 从右侧滑出、结果区用
 *   `AnimatedVisibility` 从搜索框下方展开。
 * - 右侧索引条是悬浮层：顶部钉在「大标题展开时」的顶栏底部（取观察到的
 *   最大顶栏高度），滚动收起大标题后不再跟着下降；越界回弹时由 overlay 保证不动。
 *   类别模式下不渲染它。
 */
@Composable
internal fun CardCatalogScreen(outerPadding: PaddingValues) {
    val settings = LocalAppSettings.current
    val categoryMode = settings.cardCatalogOrderMode == CardCatalogOrderMode.Category
    val density = LocalDensity.current

    // 目录列表随筛选 / 排序模式换实例（FilterCrossfade 里旧列淡出、新列淡入）：
    // 索引条、顶栏同步与点击判定都要跟着「当前这一列」的滚动状态走。
    var activeCatalogListState by remember { mutableStateOf(LazyListState()) }
    val resultListState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val toaster = LocalToaster.current
    val navigator = LocalNavigator.current

    // 已登记的卡进详情页；未登记的继续弹「开发中」。
    val openCard: (DefenseCard) -> Unit = { card ->
        val route = card.detailRoute()
        if (route != null) {
            navigator.push(route)
        } else {
            toaster.show(CardDetailComingSoonHint)
        }
    }

    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    // 卡片类型筛选：空集表示「全部卡片」，勾了哪些类型就只看哪些类型（可多选）。
    // 状态提到主框架上，详情页翻页时按同一条件生成队列。
    val catalogFilter = LocalCardCatalogFilter.current
    val selectedKinds = catalogFilter.selectedKinds
    val keyword = query.trim()
    val results = remember(keyword, selectedKinds, categoryMode) {
        if (keyword.isEmpty()) {
            emptyList()
        } else {
            CardCatalog.search(keyword, selectedKinds, byCategory = categoryMode)
        }
    }

    val sections = remember(categoryMode, selectedKinds) {
        if (categoryMode) CardCatalog.categorySectionsOf(selectedKinds) else CardCatalog.sectionsOf(selectedKinds)
    }
    val labels = remember(sections) { sections.map { it.label } }
    // 每个分节在 LazyColumn 里的起始项下标（下标 0 是概览行）：拼音模式没有分节标题，
    // 指向该节首张卡；类别模式每节前有 SmallTitle，指向标题项。字母索引条与目录菜单都按它跳转。
    val sectionItemIndices = remember(sections, categoryMode) {
        var index = 1
        sections.map { section ->
            index.also { index += (if (categoryMode) 1 else 0) + section.cards.size }
        }
    }
    var jumpJob by remember { mutableStateOf<Job?>(null) }
    var jumpTarget by remember { mutableIntStateOf(-1) }

    fun closeSearch() {
        searchExpanded = false
        query = ""
        focusManager.clearFocus()
    }

    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = searchExpanded,
        onBackCompleted = { closeSearch() },
    )

    // 进入搜索态时把大标题平滑收起，给结果区腾出高度。
    LaunchedEffect(searchExpanded) {
        if (!searchExpanded) return@LaunchedEffect
        val limit = scrollBehavior.state.heightOffsetLimit
        if (!limit.isFinite() || limit >= 0f) return@LaunchedEffect
        animate(scrollBehavior.state.heightOffset, limit) { value, _ ->
            scrollBehavior.state.heightOffset = value
        }
    }

    val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    // 索引条钉在大标题展开时的顶栏底部。顶栏高度只在滚动时变矮，
    // 所以观察到的最大值就是展开态高度；0 表示还没测到，先用当前值。
    val indexTop = remember { mutableStateOf(0.dp) }

    // 索引条 / 目录菜单跳转是程序化滚动，不派发 nested scroll，顶栏不会自己动；
    // 这里提供「按下即折叠」的同步入口，并按列表真实位置兜底校正。
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { activeCatalogListState.topItemPosition() },
        expandedBarHeight = { indexTop.value },
    )

    // 换筛选或换排序模式后新结果从顶部开始（FilterCrossfade 里换了列表实例）：取消可能还在跑的
    // 索引跳转，并把顶栏同步展开。搜索态下顶栏本来就要收起，这时不能再展开，
    // 否则结果区会被顶栏抬走半截。
    //
    // 首次组合必须跳过：切到别的一级页再回来时，列表位置由 rememberSaveable 恢复，
    // 而 LaunchedEffect 也会重新跑一遍，不跳过就会把刚恢复的位置配着的顶栏冲成展开态。
    val catalogKey = selectedKinds to categoryMode
    val lastCatalogKey = remember { mutableStateOf(catalogKey) }
    LaunchedEffect(catalogKey) {
        if (lastCatalogKey.value == catalogKey) return@LaunchedEffect
        lastCatalogKey.value = catalogKey
        jumpJob?.cancel()
        jumpTarget = -1
        if (!searchExpanded) topBarSync.syncExpanded()
    }

    // 筛选菜单每次按当前选中态重建：子类型可多选，「全部卡片」就是清空筛选；
    // 点完不收起菜单（collapseOnSelection 在下面关掉），多点几个类型可以一次选完。
    val filterMenu = remember(selectedKinds) {
        listOf(
            DropdownEntry(
                items = CardKind.entries.map { kind ->
                    val selected = if (kind == CardKind.All) {
                        selectedKinds.isEmpty()
                    } else {
                        kind in selectedKinds
                    }
                    DropdownItem(
                        text = kind.label,
                        summary = "共 ${CardCatalog.cardsOf(kind).size} 张",
                        selected = selected,
                        onClick = {
                            catalogFilter.selectedKinds = when {
                                kind == CardKind.All -> emptySet()
                                kind in selectedKinds -> selectedKinds - kind
                                else -> selectedKinds + kind
                            }
                        },
                    )
                },
            ),
        )
    }

    // 类别模式的目录菜单：按当前筛选后的分类分节生成，每个所属分类一项，
    // 点击跳转到对应分节的 SmallTitle。所属分类形如「大类/小类/小小类（说明）」：
    // 第一段（大类）作菜单标题，其余内容整段放摘要，长分类名不再挤在同一行里。
    val catalogMenu = remember(sections, sectionItemIndices) {
        if (sections.isEmpty()) {
            emptyList()
        } else {
            listOf(
                DropdownEntry(
                    items = sections.mapIndexed { index, section ->
                        val parts = section.label.split('/', limit = 2)
                        DropdownItem(
                            text = parts[0],
                            summary = parts.getOrNull(1),
                            onClick = {
                                // 程序化滚动不派发 nested scroll，先把顶栏同步到折叠态。
                                topBarSync.syncCollapsed()
                                jumpTarget = sectionItemIndices[index]
                            },
                        )
                    },
                ),
            )
        }
    }

    ScreenScaffold(
        title = "防御卡全能数据库",
        outerPadding = outerPadding,
        scrollBehavior = scrollBehavior,
        // 模糊带与按钮浮起按列表真实位置现算，不依赖 miuix 被手势改写的 contentOffset。
        contentScroll = topBarSync,
        actions = {
            // 类型可多选，点某项不收起菜单；点空白处或再点图标才收起。
            AppIconDropdownMenu(
                entries = filterMenu,
                collapseOnSelection = false,
            ) {
                AppTopBarIcon(
                    base = AppIcons.Filter,
                    glass = AppIcons.GlassFilter,
                    contentDescription = "筛选卡片类型",
                )
            }
            // 类别模式在筛选按钮右侧追加目录按钮；目录只列当前筛选后仍有卡片的分类。
            if (categoryMode) {
                AppIconDropdownMenu(
                    entries = catalogMenu,
                    enabled = sections.isNotEmpty(),
                    wrapItemText = true,
                ) {
                    AppTopBarIcon(
                        base = AppIcons.ListView,
                        glass = AppIcons.GlassListView,
                        contentDescription = "目录",
                    )
                }
            }
        },
        bottomContent = {
            CatalogSearchBar(
                query = query,
                expanded = searchExpanded,
                onQueryChange = { query = it },
                onSearch = { focusManager.clearFocus() },
                onExpandedChange = { searchExpanded = it },
                onCancel = { closeSearch() },
            )
        },
        overlay = { padding ->
            // 大标题展开时顶栏最高，把观察到的最大高度钉住，后续滚动收起不再变化。
            val barBottom = padding.calculateTopPadding()
            SideEffect {
                if (barBottom > indexTop.value) indexTop.value = barBottom
            }
            // 字母索引条只在拼音顺序模式出现；类别顺序模式用顶栏目录按钮跳转。
            if (!categoryMode) {
                // 索引条放在 overlay：不进 overScrollVertical 的位移层，
                // 越界回弹时不会跟着内容被拖动。
                AnimatedVisibility(
                    visible = !searchExpanded,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CardCatalogLetterIndex(
                            labels = labels,
                            onLabelPicked = { index ->
                                // animateScrollToItem 是程序化滚动，不派发 nested scroll：
                                // 顶栏的折叠与柔光玻璃的模糊带 / 按钮浮起都不会自己更新，
                                // 先同步到位再滚，按下索引条就能看到顶栏收起。
                                topBarSync.syncCollapsed()
                                jumpJob?.cancel()
                                jumpJob = scope.launch {
                                    activeCatalogListState.animateScrollToItem(sectionItemIndices[index])
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(
                                    // 钉在展开态顶栏底部：顶栏有多高都不遮它，收起后也不下降。
                                    top = if (indexTop.value > 0.dp) indexTop.value else barBottom,
                                    bottom = padding.calculateBottomPadding(),
                                )
                                .padding(end = 2.dp),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // 类别模式目录菜单跳转的落点要减去顶栏高度：直接滚到 y=0 会被顶栏盖住。
            LaunchedEffect(jumpTarget) {
                val target = jumpTarget
                if (target < 0) return@LaunchedEffect
                val topInset = with(density) { padding.calculateTopPadding().roundToPx() }
                activeCatalogListState.animateScrollToItem(target, -topInset)
                jumpTarget = -1
            }

            AnimatedVisibility(
                visible = !searchExpanded,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                // 换筛选 / 换排序模式后整份结果刷新：旧列淡出、新列淡入（与公告合集同一套过渡）。
                FilterCrossfade(
                    targetState = catalogKey,
                    modifier = Modifier.fillMaxSize(),
                    label = "catalogFilter",
                ) { (kinds, byCategory) ->
                    // 过渡期间旧列还在淡出：分节按它自己那份筛选与排序模式算。
                    val shownSections = remember(kinds, byCategory) {
                        if (byCategory) CardCatalog.categorySectionsOf(kinds) else CardCatalog.sectionsOf(kinds)
                    }
                    // 每份筛选 / 排序一份自己的滚动状态：过渡期间两份共存，不能共享；
                    // 新结果从顶部开始。
                    val columnState = rememberSaveable(kinds, byCategory, saver = LazyListState.Saver) {
                        LazyListState()
                    }
                    // 索引条、顶栏同步与 fling 判定只认当前这一列。
                    SideEffect {
                        if (kinds == selectedKinds && byCategory == categoryMode) {
                            activeCatalogListState = columnState
                        }
                    }
                    LazyColumn(
                        state = columnState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            // 拼音模式右侧给索引条让位（条宽 16dp，卡片不能钻到它底下）；
                            // 类别模式没有索引条，恢复常规的 12dp 边距。
                            end = if (byCategory) 12.dp else 28.dp,
                            // 顶栏（含搜索框）的高度由脚手架给出；列表自身铺满整屏，
                            // 滚动时内容会从搜索框和顶栏底下穿过（顶栏模糊依赖这一点）。
                            // 额外 8dp 让第一张卡与搜索框拉开一点距离。
                            top = padding.calculateTopPadding() + 8.dp,
                            bottom = padding.calculateBottomPadding() + 12.dp,
                        ),
                        // 类别模式的竖向间距由卡片自己的下边距提供，不用 Arrangement：否则
                        // SmallTitle 与下方首张卡之间会叠成「SmallTitle 的 8dp + 行间距 10dp」，
                        // 不符合 miuix 的分节标题规范。拼音模式保持原来的行间距写法。
                        verticalArrangement = if (byCategory) Arrangement.Top else Arrangement.spacedBy(CardSpacing),
                    ) {
                        item(key = "catalog-overview") {
                            CatalogOverview(
                                modifier = if (byCategory) Modifier.padding(bottom = CardSpacing) else Modifier,
                            )
                        }
                        shownSections.forEach { section ->
                            if (byCategory) {
                                item(key = "category-${section.label}") {
                                    SmallTitle(text = section.label, insideMargin = SectionTitleMargin)
                                }
                            }
                            items(
                                items = section.cards,
                                key = { "card-${it.primaryName}" },
                            ) { card ->
                                // 一镜到底的起点必须绑定这次入栈实际使用的 key：同一张卡
                                // 已经在返回栈里时会换实例号，不能直接用 instance = 0 的 route。
                                val detail = card.detailRoute()
                                val target = if (detail != null) rememberNavExpansionTarget(detail) else null
                                val open = { if (target != null) navigator.push(target) else openCard(card) }
                                DefenseCardRow(
                                    card = card,
                                    modifier = Modifier
                                        .then(
                                            if (byCategory) {
                                                Modifier.padding(bottom = CardSpacing)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        // 整份替换的过渡由外层 FilterCrossfade 负责；
                                        // 项级动画覆盖位置恢复等零散变化。
                                        .animateItem()
                                        // 滑完立刻点会被列表滚动吃掉 down（见 flingTapFallback）。
                                        .flingTapFallback(
                                            isScrolling = { activeCatalogListState.isScrollInProgress },
                                            onClick = open,
                                        )
                                        .then(
                                            if (target != null) {
                                                Modifier.navExpansionSource(target)
                                            } else {
                                                Modifier
                                            },
                                        ),
                                    onClick = open,
                                )
                            }
                        }
                    }
                }
            }

            // 结果区只用淡入淡出：AnimatedVisibility 默认的 expandIn 以左上角为原点缩放，
            // 顶部那行状态小字会像从左上角“飞”进来，观感很怪。
            AnimatedVisibility(
                visible = searchExpanded,
                enter = fadeIn(tween(durationMillis = 200)),
                exit = fadeOut(tween(durationMillis = 120)),
            ) {
                SearchResultList(
                    keyword = keyword,
                    results = results,
                    listState = resultListState,
                    // 结果列表同样铺满内容区，靠 top padding 让出顶栏，
                    // 否则展开时首屏卡片会钻到搜索框和顶栏背后。
                    topPadding = padding.calculateTopPadding() + SearchResultTopGap,
                    bottomPadding = maxOf(padding.calculateBottomPadding(), imeBottomPadding),
                    onCardClick = openCard,
                )
            }
        }
    }
}

/**
 * 顶栏里的搜索框：输入框 + 展开时从右侧滑出的取消动作。
 *
 * 结构与 miuix 官方 `SearchBar` 的首行一致：输入框两侧 12dp 内边距，
 * 取消按钮紧跟其后（间距即这 12dp），滑出 / 滑回使用相同的过渡参数。
 * 轻透磨砂下取消是文字，柔光玻璃下是玻璃圆钮上的 ×。
 */
@Composable
private fun CatalogSearchBar(
    query: String,
    expanded: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = SearchBarDefaults.InsideMargin.width,
                    vertical = SearchFieldVerticalPadding,
                ),
        ) {
            InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = { onSearch() },
                // 不把搜索态喂给输入框：miuix 的 InputField 在 expanded 为 true 时会主动
                // requestFocus。目录页被两层详情页压在下面时会被导航框架移出组合
                // （NavDisplay 只保留栈顶与它下面一层），返回时展开态从保存状态恢复成
                // true，输入框一重建就把键盘弹出来——人还在详情页上。
                // 展开与否只用来控制结果区与取消按钮，聚焦交给用户点击。
                expanded = false,
                // 点击输入框获得焦点时由 InputField 回调 true，搜索态随之展开。
                onExpandedChange = onExpandedChange,
                label = "搜索防御卡名称",
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
            exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
        ) {
            AppSearchCancelAction(
                onCancel = onCancel,
                modifier = Modifier.padding(end = 16.dp),
            )
        }
    }
}

/**
 * 结果区的内容：顶部一行状态小字，或者「计数 + 卡片列表」。
 *
 * 文案与列表都固化在状态实例里：淡化期间旧内容仍用旧数据渲染，
 * 不会被已经变化的 keyword / results 改写（否则会出现「匹配到 0 张卡」
 * 「没有找到与（）匹配的卡」这类一闪而过的中间态）。
 */
private sealed interface SearchResultState {
    /** 顶部一行小字。 */
    data class Hint(val text: String) : SearchResultState

    /** 有结果的卡片列表。 */
    data class Result(val cards: List<DefenseCard>) : SearchResultState
}

/**
 * 搜索结果列表：空态与结果之间淡入淡出，结果项自身带出现动画。
 */
@Composable
private fun SearchResultList(
    keyword: String,
    results: List<DefenseCard>,
    listState: LazyListState,
    topPadding: Dp,
    bottomPadding: Dp,
    onCardClick: (DefenseCard) -> Unit,
) {
    val navigator = LocalNavigator.current
    val state: SearchResultState = when {
        keyword.isEmpty() -> SearchResultState.Hint("输入卡名或拼音开始搜索")
        results.isEmpty() -> SearchResultState.Hint("没有找到与「$keyword」匹配的卡")
        else -> SearchResultState.Result(results)
    }
    AnimatedContent(
        targetState = state,
        // 只有「一行小字 ⇄ 卡片列表」之间才做交叉淡化；同类之间直接更新，
        // 列表增删继续交给 animateItem，不会整块闪一下。
        contentKey = { it is SearchResultState.Result },
        transitionSpec = {
            fadeIn(tween(durationMillis = 180)) togetherWith fadeOut(tween(durationMillis = 180))
        },
        label = "searchResultState",
    ) { target ->
        when (target) {
            is SearchResultState.Hint -> SearchResultHint(
                text = target.text,
                topPadding = topPadding,
            )

            is SearchResultState.Result -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = ResultSidePadding,
                    end = ResultSidePadding,
                    top = topPadding,
                    bottom = bottomPadding + ResultSidePadding,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "result-count") {
                    Text(
                        text = "匹配到 ${target.cards.size} 张卡",
                        modifier = Modifier.padding(start = SectionHeaderIndent, top = 2.dp),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                    )
                }
                items(
                    items = target.cards,
                    key = { "result-${it.primaryName}" },
                ) { card ->
                    // 与目录列表同一条规则：绑定与点击共用预测出的入栈 key。
                    val detail = card.detailRoute()
                    val expansionTarget = if (detail != null) rememberNavExpansionTarget(detail) else null
                    val open = {
                        if (expansionTarget != null) navigator.push(expansionTarget) else onCardClick(card)
                    }
                    DefenseCardRow(
                        card = card,
                        // 滑完立刻点会被列表滚动吃掉 down（见 flingTapFallback）。
                        modifier = Modifier
                            .animateItem()
                            .flingTapFallback(
                                isScrolling = { listState.isScrollInProgress },
                                onClick = open,
                            )
                            .then(
                                if (expansionTarget != null) {
                                    Modifier.navExpansionSource(expansionTarget)
                                } else {
                                    Modifier
                                },
                            ),
                        onClick = open,
                    )
                }
            }
        }
    }
}

/**
 * 结果区顶部的一行小字：位置与「匹配到 N 张卡」对齐（左缩进 28dp、顶部 2dp），
 * 样式同样用 footnote1 + onBackgroundVariant。
 */
@Composable
private fun SearchResultHint(text: String, topPadding: Dp) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = ResultSidePadding + SectionHeaderIndent,
                end = ResultSidePadding,
                top = topPadding + 2.dp,
            ),
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}
