package com.careful.hyperfvm.compose.screen.tools.decomposeCalculator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeCalculatorGroup
import com.careful.hyperfvm.compose.data.cardDetail.DecomposePlaceholderImage
import com.careful.hyperfvm.compose.data.cardDetail.decomposeCalculatorGroups
import com.careful.hyperfvm.compose.data.cardDetail.decomposeCurrencyName
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.navigation.rememberNavExpansionTarget
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.screen.cardDetail.FormThumbHeight
import com.careful.hyperfvm.compose.screen.cardDetail.FormThumbWidth
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.rememberLazyListStates
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 计算界面两个子页的标签：分解在前、兑换在后（与 Java 版的页签顺序一致）。 */
private val CalculatorTabs = listOf("分解", "兑换")

/** 「兑换」子页在 Pager 里的下标。 */
private const val ExchangeTab = 1

/** 计算界面里非卡图物品（技能书 / 凭证）的图标方框尺寸，与卡片详情页分解兑换表一致。 */
private val CalculatorItemImageSize = 40.dp

/** 不可分解 / 不可兑换项的图片透明度。 */
private const val DisabledImageAlpha = 0.4f

/** 分组 SmallTitle 的内边距：列表没有水平留白，28dp 与卡片内文字（12 + 16）对齐。 */
private val GroupTitleMargin = PaddingValues(horizontal = 28.dp, vertical = 8.dp)

/**
 * 分解兑换计算界面：从卡片数据详情页的入口卡，或目录页的卡片进入。
 *
 * 顶栏标题固定「分解兑换计算器」，副标题是当前子页的合计结果
 * （「分解所选物品可获得 N 个…」/「兑换所选物品需消耗 N 个…」）；
 * 顶栏下方 TabRow 在分解 / 兑换两页之间切换（[HorizontalPager] 左右滑动同步）。
 * 每页按分组铺 SmallTitle + 分组卡，每行一个 Checkbox + 名称 + 物品图，
 * 整行可点切换勾选（触感与 Java 版一致，LONG_PRESS）。
 *
 * 不可分解 / 不可兑换的行（数量为 0）照常显示并禁用：图片用数据里的实际物品图，
 * 数据本身用 card_data_x 占位的行（不存在的物品）才显示占位图；不让用户去找「没显示出来的是什么」。
 * 卡片本体形态图按数据包原始尺寸 40×50 展示，其余物品图沿用 40dp 方框。
 *
 * 右上角按钮看入口：[fromDetail] 为 true（从卡片数据详情页进来）放 Tune 图标跳目录页；
 * 为 false（从目录页进来）放 Notes 图标跳这张卡的数据详情页（不带目录翻页）。
 */
@Composable
fun DecomposeCalculatorScreen(image: String, fromDetail: Boolean, onBack: () -> Unit) {
    val card = remember(image) { CardLibrary.cardOf(image) }
    val decompose = card?.decompose
    if (card == null || decompose == null) {
        MissingDecomposeData(onBack)
        return
    }

    val groups = remember(card) { decomposeCalculatorGroups(card) }
    val entries = decompose.entries
    val currencyName = remember(card) { decomposeCurrencyName(card.kind) }

    // 分解 / 兑换两页各自记勾选：用 Long 位掩码，每一位对应 entries 的一行（最多 18 行）。
    // 走 rememberSaveable：深浅色切换等系统重建、页面被压走后重建，勾选都不丢。
    var decomposeChecked by rememberSaveable(image) { mutableStateOf(0L) }
    var exchangeChecked by rememberSaveable(image) { mutableStateOf(0L) }

    val settings = LocalAppSettings.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val pagerState = rememberPagerState(pageCount = { CalculatorTabs.size })
    // 两页各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val listStates = rememberLazyListStates(CalculatorTabs.size)

    // 顶栏副标题与 Tab 选中态都跟 targetPage：弹簧动画跨页时 currentPage 会途经中间页，
    // targetPage 在动画启动时就是终点。
    val selectedTab = pagerState.targetPage.coerceIn(CalculatorTabs.indices)
    val isExchange = selectedTab == ExchangeTab
    val selectedBits = if (isExchange) exchangeChecked else decomposeChecked
    val total = entries.foldIndexed(0) { index, sum, entry ->
        val value = if (isExchange) entry.exchange else entry.decompose
        if (value > 0 && ((selectedBits ushr index) and 1L) == 1L) sum + value else sum
    }
    val subtitle = if (isExchange) {
        "兑换所选物品需消耗 $total 个$currencyName"
    } else {
        "分解所选物品可获得 $total 个$currencyName"
    }

    // 点整行切换勾选：触感与 Java 版一致（LONG_PRESS）。
    val onToggle: (Boolean, Int) -> Unit = { exchange, index ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val mask = 1L shl index
        if (exchange) {
            exchangeChecked = exchangeChecked xor mask
        } else {
            decomposeChecked = decomposeChecked xor mask
        }
    }

    // 从目录页进入时右上角跳该卡数据详情（不支持翻页）：CardDetail 是 Repeatable 路由，
    // 预测本次实际入栈的 key，绑定与点击共用同一份（见 rememberNavExpansionTarget）。
    val detailRoute = remember(image) { Route.CardDetail(image = image, fromCatalog = false) }
    val detailTarget = rememberNavExpansionTarget(detailRoute)

    ScreenScaffold(
        title = "分解兑换计算器",
        subtitle = subtitle,
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 两页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            if (fromDetail) {
                // 从数据详情页进来：右上角跳目录页。
                // 目录页可能已经在这条返回栈里（目录 → 计算 → 详情 → 入口 → 计算），而 push
                // 对非 Repeatable 路由会去重、点了没反应，所以先在栈里找：有就直接退回去，
                // 没有才压一页新的（同样走一镜到底，源挂在按钮上）。
                AppTopBarIconButton(
                    onClick = {
                        if (navigator.backStack.any { it == Route.DecomposeCalculatorIndex }) {
                            navigator.popUntil { it == Route.DecomposeCalculatorIndex }
                        } else {
                            navigator.push(Route.DecomposeCalculatorIndex)
                        }
                    },
                    // 顶栏圆钮：起点取半个 44dp 钮的半径。
                    modifier = Modifier.navExpansionSource(Route.DecomposeCalculatorIndex, cornerRadius = 22.dp),
                ) {
                    AppTopBarIcon(
                        base = AppIcons.Tune,
                        glass = AppIcons.GlassTune,
                        contentDescription = "分解兑换目录",
                    )
                }
            } else {
                // 从目录页进来：右上角跳这张卡的数据详情页（不支持翻页）。
                AppTopBarIconButton(
                    onClick = { navigator.push(detailTarget) },
                    modifier = Modifier.navExpansionSource(detailTarget, cornerRadius = 22.dp),
                ) {
                    AppTopBarIcon(
                        base = AppIcons.Notes,
                        glass = AppIcons.GlassNotes,
                        contentDescription = "卡片数据详情",
                    )
                }
            }
        },
        bottomContent = {
            CalculatorTabRow(
                tabs = CalculatorTabs,
                selectedIndex = selectedTab,
                onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
            )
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
            val pageExchange = page == ExchangeTab
            DecomposeCalculatorPage(
                groups = groups,
                isExchange = pageExchange,
                currencyName = currencyName,
                checkedBits = if (pageExchange) exchangeChecked else decomposeChecked,
                listState = listStates[page],
                padding = padding,
                onToggle = { index -> onToggle(pageExchange, index) },
            )
        }
    }
}

/**
 * 计算界面的一页（分解或兑换）：按组铺 SmallTitle + 分组卡，每行整行可点切换勾选。
 *
 * 勾选状态由调用方持有（[checkedBits] 以行下标为位的掩码）：两页共用同一份分组结构，
 * 但分解与兑换的勾选互不影响，各自算各自的合计。
 * 当前子页数量为 0 的行照常显示：多选框与整行禁用（[BasicComponent.enabled] 为 false），
 * 图片仍用数据里的物品图（数据本身是 card_data_x 占位的行显示占位图），降低透明度表示不可选。
 * 卡片本体形态图按数据包原始尺寸 40×50 展示，其余物品图沿用 40dp 方框。
 *
 * 每行的 summary 说明这行的状态：可选的写「分解可获得X个…」/「兑换需消耗X个…」，
 * 数值为 0 的写「该物品不可被分解 / 兑换」，数据本身占位（不存在的物品）写「该物品不存在」。
 */
@Composable
private fun DecomposeCalculatorPage(
    groups: List<DecomposeCalculatorGroup>,
    isExchange: Boolean,
    currencyName: String,
    checkedBits: Long,
    listState: LazyListState,
    padding: PaddingValues,
    onToggle: (Int) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + 12.dp,
        ),
    ) {
        items(
            items = groups,
            key = { it.title },
        ) { group ->
            Column(modifier = Modifier.fillMaxWidth()) {
                SmallTitle(text = group.title, insideMargin = GroupTitleMargin)
                AboutContentCard {
                    group.items.forEach { item ->
                        val value = if (isExchange) item.exchange else item.decompose
                        // 数据里用占位图 id 的行是不存在的物品：照常列出，但禁用并注明「该物品不存在」。
                        val missing = item.image == DecomposePlaceholderImage
                        val enabled = !missing && value > 0
                        val checked = enabled && ((checkedBits ushr item.index) and 1L) == 1L
                        val toggle: (() -> Unit)? = if (enabled) ({ onToggle(item.index) }) else null
                        val summary = when {
                            missing -> "该物品不存在"
                            value > 0 && isExchange -> "兑换需消耗${item.exchange}个$currencyName"
                            value > 0 -> "分解可获得${item.decompose}个$currencyName"
                            isExchange -> "该物品不可被兑换"
                            else -> "该物品不可被分解"
                        }
                        BasicComponent(
                            title = item.label,
                            summary = summary,
                            startAction = {
                                // 多选框只做展示：onClick 传 null 不消费指针事件，点击交给整行；
                                // 触感也由整行点击统一发，避免一次点击震两下。
                                Checkbox(
                                    state = if (checked) ToggleableState.On else ToggleableState.Off,
                                    onClick = null,
                                    enabled = enabled,
                                )
                            },
                            endActions = {
                                // 卡片本体图保持数据包原始 40×50，不缩进 40dp 方框；其余物品图 40dp。
                                val imageModifier = if (item.isCardForm) {
                                    Modifier.size(width = FormThumbWidth, height = FormThumbHeight)
                                } else {
                                    Modifier.size(CalculatorItemImageSize)
                                }
                                PackImage(
                                    // 数据里不存在的物品本来就写 card_data_x，有实际图的照常显示实际图。
                                    id = item.image,
                                    modifier = imageModifier.alpha(if (enabled) 1f else DisabledImageAlpha),
                                    contentDescription = item.label,
                                    contentScale = ContentScale.Fit,
                                )
                            },
                            onClick = toggle,
                            enabled = enabled,
                        )
                    }
                }
            }
        }
    }
}

/** 卡不存在或没有分解兑换数据时的兜底页。 */
@Composable
private fun MissingDecomposeData(onBack: () -> Unit) {
    ScreenScaffold(
        title = "分解兑换计算器",
        compactTitle = true,
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "这张卡没有分解兑换数据",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
    }
}
