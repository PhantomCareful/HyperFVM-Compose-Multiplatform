package com.careful.hyperfvm.compose.screen.tools.decomposeCalculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.DefenseCardRow
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.flingTapFallback
import com.careful.hyperfvm.compose.ui.rememberLazyListStates
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 目录页的一个分页：标签文案与对应的卡种。 */
private data class CalculatorCatalogTab(val title: String, val kind: CardKind)

/** 目录页的三个分页：星座卡、生肖卡、至尊金卡。 */
private val CalculatorTabs = listOf(
    CalculatorCatalogTab("星座卡", CardKind.Constellation),
    CalculatorCatalogTab("生肖卡", CardKind.Zodiac),
    CalculatorCatalogTab("至尊金卡", CardKind.Golden),
)

/** 搜索框上下留白；与 InputField 最小高度一起构成顶栏 bottomContent 的高度。 */
private val SearchFieldVerticalPadding = 6.dp

/** 搜索框展开时取消按钮右侧的留白。 */
private val SearchCancelEndPadding = 16.dp

/** 目录卡片之间的竖向间距，与防御卡数据库目录页一致。 */
private val CatalogCardSpacing = 10.dp

/**
 * 分解兑换计算器目录页：从内容直达「实用工具」的「分解兑换计算器」气泡进入。
 *
 * 顶栏下方是 TabRow（星座卡 / 生肖卡 / 至尊金卡）与搜索框，三页各自铺卡片列表
 * （[HorizontalPager] 左右滑动同步切换）；卡片直接复用防御卡数据库目录页的
 * [DefenseCardRow]，点击跳转到对应卡片的分解兑换计算界面。
 *
 * 列表只收有分解兑换数据的卡：目录排序与搜索都走 [CardCatalog]，按当前分页的卡种过滤；
 * 搜索词跨 Tab 保留，切 Tab 再切回来还停在原来的位置（列表状态走 rememberSaveable）。
 */
@Composable
fun DecomposeCalculatorIndexScreen(onBack: () -> Unit) {
    val settings = LocalAppSettings.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val pagerState = rememberPagerState(pageCount = { CalculatorTabs.size })
    // 三个分页各存各的滚动位置：切 Tab 再切回来仍停在原处，压进计算界面再返回也不回顶。
    val listStates = rememberLazyListStates(CalculatorTabs.size)

    // 搜索词跨 Tab 保留：在星座卡页找过的名字，切到生肖卡页能接着找。
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    val keyword = query.trim()

    // 每个分页的卡片列表：按卡种取目录排序（拼音顺序）或搜索结果，只留有分解兑换数据的卡。
    val pages = remember(keyword) {
        CalculatorTabs.map { tab ->
            val source = if (keyword.isEmpty()) {
                CardCatalog.orderedCards(setOf(tab.kind))
            } else {
                CardCatalog.search(keyword, setOf(tab.kind))
            }
            source.filter { CardLibrary.cardOf(it.forms.first().image)?.decompose != null }
        }
    }

    // 过滤会缩短列表：搜索词一变就把当前页滚回顶部，别停在过滤后的空白处。
    // 首次组合跳过：从计算界面返回本页时列表会重建，rememberSaveable 刚恢复的位置不能被冲回顶部。
    val lastKeyword = rememberSaveable { mutableStateOf(keyword) }
    LaunchedEffect(keyword) {
        if (lastKeyword.value == keyword) return@LaunchedEffect
        lastKeyword.value = keyword
        val page = pagerState.currentPage.coerceIn(listStates.indices)
        if (pages.getOrNull(page)?.isNotEmpty() == true) listStates[page].scrollToItem(0)
    }

    ScreenScaffold(
        title = "分解兑换计算器",
        // 顶栏下方常驻 TabRow 与搜索框，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 三页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                CalculatorTabRow(
                    tabs = CalculatorTabs.map { it.title },
                    selectedIndex = pagerState.targetPage.coerceIn(CalculatorTabs.indices),
                    // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                    onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
                )
                CalculatorSearchField(
                    query = query,
                    expanded = searchExpanded,
                    onQueryChange = { query = it },
                    onSearch = { focusManager.clearFocus() },
                    onExpandedChange = { searchExpanded = it },
                    onCancel = {
                        query = ""
                        searchExpanded = false
                        focusManager.clearFocus()
                    },
                )
            }
        },
    ) { padding ->
        HorizontalPager(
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
            val cards = pages.getOrNull(page).orEmpty()
            val listState = listStates[page]
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = padding.calculateBottomPadding() + 36.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(CatalogCardSpacing),
            ) {
                if (cards.isEmpty()) {
                    item(key = "empty") { EmptyCatalogHint(keyword) }
                } else {
                    items(
                        items = cards,
                        key = { "decomposeCalculatorCard-${it.primaryName}" },
                    ) { card ->
                        val route = remember(card) {
                            Route.DecomposeCalculator(image = card.forms.first().image)
                        }
                        val open = { navigator.push(route) }
                        DefenseCardRow(
                            card = card,
                            // 一镜到底的源挂在卡片上，圆角与卡片一致；绑定与点击共用同一份 route。
                            modifier = Modifier
                                .animateItem()
                                // 滑完立刻点会被列表滚动吃掉 down（见 flingTapFallback）。
                                .flingTapFallback(
                                    isScrolling = { listState.isScrollInProgress },
                                    onClick = open,
                                )
                                .navExpansionSource(route),
                            onClick = open,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 顶栏里的搜索框：输入框 + 展开时从右侧滑出的取消动作，与防御卡数据库目录页同一套写法。
 */
@Composable
private fun CalculatorSearchField(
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
                // 不把搜索态喂给输入框：miuix 的 InputField 在 expanded 为 true 时会主动 requestFocus，
                // 本页被计算界面压走后重建时会把键盘弹出来；展开与否只控制结果与取消按钮，聚焦交给用户点击。
                expanded = false,
                onExpandedChange = onExpandedChange,
                label = "搜索卡片名称",
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
            exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
        ) {
            AppSearchCancelAction(
                onCancel = onCancel,
                modifier = Modifier.padding(end = SearchCancelEndPadding),
            )
        }
    }
}

/** 列表为空时的居中提示：没输入搜索词与搜不到分开文案。 */
@Composable
private fun EmptyCatalogHint(keyword: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (keyword.isEmpty()) "本页没有可展示的卡片" else "没有包含「$keyword」的卡片",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}
