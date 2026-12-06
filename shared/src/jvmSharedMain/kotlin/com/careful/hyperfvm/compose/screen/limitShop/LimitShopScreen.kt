package com.careful.hyperfvm.compose.screen.limitShop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import com.careful.hyperfvm.compose.component.card.warningCardBackgroundColor
import com.careful.hyperfvm.compose.component.card.warningCardContentColor
import com.careful.hyperfvm.compose.component.catalog.CatalogDetailSheet
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.catalog.CatalogItem
import com.careful.hyperfvm.compose.data.catalog.CatalogKind
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.catalog.outfitKindOf
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.limitShop.LimitShopItem
import com.careful.hyperfvm.compose.data.limitShop.LimitShopRepository
import com.careful.hyperfvm.compose.data.limitShop.LimitShopState
import com.careful.hyperfvm.compose.data.limitShop.LimitShopZone
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.screen.newYear.NewYearDetailSheet
import com.careful.hyperfvm.compose.screen.newYear.NewYearLoadingState
import com.careful.hyperfvm.compose.screen.newYear.NewYearTabRow
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.rememberLazyGridStates
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import java.time.LocalDate

/** 两个分页的文案：与配置里 `<countlimit>` / `<timelimit>` 两段对应。 */
private val LimitShopTabTitles = listOf("限量抢购", "限时抢购")

/** 一次都没加载成功时的兜底文案。 */
private const val DefaultErrorTips = "获取商城抢购配置失败，请检查网络后重试。"

/** 网格的列间距，同时也是内容与页面左右边缘的距离，与积分商城一致。 */
private val LimitShopGridSpacing = 12.dp

/** 行卡的两个尺寸：图标略大于一行的正文高度，卡内一圈 12dp 留白。 */
private val LimitShopIconSize = 44.dp
private val LimitShopIconGap = 12.dp
private val LimitShopCardCornerRadius = 16.dp
private val LimitShopCardInsideMargin = PaddingValues(12.dp)

/** 绑定气泡距卡片右上角的内缩：与卡内留白同一档，和左侧道具图对齐。 */
private val LimitShopBadgeInset = 12.dp

/** 绑定气泡占用的横向宽度：三字气泡约 48dp，再给名称留 8dp 间隙。 */
private val LimitShopBadgeGap = 56.dp

/** 网格单元的最小宽度：手机竖屏因此是一列，横屏、平板与桌面自动扩到两列、三列。 */
private val LimitShopItemMinWidth = 320.dp

/**
 * 「商城抢购」页：限量抢购 / 限时抢购两个分页。
 *
 * 数据来自游戏配置 `limit_shop.xml`（见 [LimitShopRepository]）：
 * -「限量抢购」：`<countlimit>`，`count` 是限量数量；
 * -「限时抢购」：`<timelimit>`，游戏里顶上有倒计时，这里不跟它走，只看配置的起止日期。
 *
 * 配置按日期段组织、里面有很多期，页面只展示「今天」所在的那一段
 * （起于 startday 00:00、止于 endday 23:59，按北京时间算）；顶栏 summary
 * 写着这一段的起止日期，没有进行中的段时整页提示暂无活动。
 * 卡片左侧是道具图，名称下方写所需点券（「需要 XX 点券」，限量抢购再带一句限量数量）；
 * 绑定状态挂在卡片右上角：未绑定用常规气泡样式，已绑定用 WarningCard 配色。
 * 点卡片看详情：服装 / 翅膀直接复用套装 / 翅膀合集的详情弹层，其余道具走通用道具详情
 * （道具表来自数据包，行卡本身不展示描述）。
 *
 * 刷新不在这页：配置换新由主界面刷新带动，这里进入时内存里通常已有数据
 * 就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun LimitShopScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(pageCount = { LimitShopTabTitles.size })
    // 每个分页各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val gridStates = rememberLazyGridStates(LimitShopTabTitles.size)

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(LimitShopRepository.cached() as? LimitShopState.Ready) }
    var loading by remember { mutableStateOf(state == null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadToken) {
        if (state == null) loading = true
        when (val result = LimitShopRepository.load(env)) {
            is LimitShopState.Ready -> state = result
            // 读包失败：手里有旧数据就继续用，没有数据时由失败页兜底。
            is LimitShopState.Missing -> Unit
        }
        loading = false
    }

    // 正在进行的日期段：进页面时按北京时间算一次「今天」，页面挂着跨过零点不追。
    val today = remember { LocalDate.now(LimitShopZone) }
    val segment = state?.config?.activeSegment(today)

    // 道具表：详情弹层要整条记录。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    // 服装 / 翅膀的详情复用合集详情弹层；合集条目还没准备时退回通用道具详情。
    var outfitKind by remember { mutableStateOf<CatalogKind?>(null) }
    var outfitItem by remember { mutableStateOf<CatalogItem?>(null) }
    var showOutfitDetail by remember { mutableStateOf(false) }

    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "商城抢购",
        // summary 只放当前日期段的起止日期，换期的细节看配置。
        subtitle = segment?.rangeText.orEmpty(),
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 两页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = {
            NewYearTabRow(
                tabs = LimitShopTabTitles,
                selectedIndex = pagerState.targetPage.coerceIn(LimitShopTabTitles.indices),
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                segment != null -> HorizontalPager(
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
                    LimitShopGrid(
                        items = if (page == 0) segment.countItems else segment.timeItems,
                        gridState = gridStates[page],
                        padding = padding,
                        onItemClick = { item ->
                            val kind = outfitKindOf(item.itemId)
                            if (kind == null) {
                                detailItem = RechargeItem(itemId = item.itemId, bound = item.bound)
                                showDetail = true
                            } else {
                                scope.launch {
                                    val outfit = CatalogRepository.cachedOutfitItem(env, item.itemId)
                                    if (outfit != null) {
                                        outfitKind = kind
                                        outfitItem = outfit
                                        showOutfitDetail = true
                                    } else {
                                        detailItem =
                                            RechargeItem(itemId = item.itemId, bound = item.bound)
                                        showDetail = true
                                    }
                                }
                            }
                        },
                    )
                }

                // 配置读到了、但今天不在任何日期段里：游戏里这会儿也没开抢购。
                state != null -> NoActiveShopState(padding)

                loading -> NewYearLoadingState(padding, "正在获取商城抢购配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = DefaultErrorTips,
                    onRetry = retry,
                )
            }

            // 详情弹层必须挂在 Scaffold 的内容里：miuix 的弹层宿主由 Scaffold 提供。
            NewYearDetailSheet(
                show = showDetail,
                item = detailItem,
                itemsById = itemsById,
                onDismissRequest = { showDetail = false },
                onDismissFinished = { detailItem = null },
            )

            // 服装 / 翅膀：合集详情弹层，内容与套装 / 翅膀合集页完全一致。
            CatalogDetailSheet(
                item = outfitItem,
                show = showOutfitDetail,
                onDismissRequest = { showOutfitDetail = false },
                noun = outfitKind?.noun.orEmpty(),
                detailTitle = outfitKind?.detailTitle ?: "${outfitKind?.noun.orEmpty()}详情",
            )
        }
    }
}

/**
 * 一个分页的网格：本段内该分页的全部商品。
 *
 * 列数按 [LimitShopItemMinWidth] 自适应：手机竖屏一列，横屏与桌面自动扩列；
 * 条目量在几十级，点行卡在弹层里看道具详情。
 */
@Composable
private fun LimitShopGrid(
    items: List<LimitShopItem>,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (LimitShopItem) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = LimitShopItemMinWidth),
        state = gridState,
        // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = LimitShopGridSpacing,
            end = LimitShopGridSpacing,
            top = padding.calculateTopPadding() + LimitShopGridSpacing,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(LimitShopGridSpacing),
        verticalArrangement = Arrangement.spacedBy(LimitShopGridSpacing),
    ) {
        if (items.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                EmptyCategoryState()
            }
        }
        items.forEachIndexed { index, item ->
            item(key = "item/$index/${item.itemId}") {
                LimitShopCard(
                    item = item,
                    // 同一页里同名不同价的道具可能出现多次：key 带上序号防撞键。
                    modifier = Modifier.animateItem(),
                    onClick = { onItemClick(item) },
                )
            }
        }
    }
}

/** 当前日期段里这一页没有商品时的占位（配置只配了另一个分页）。 */
@Composable
private fun EmptyCategoryState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "本页暂无商品",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

/** 今天不在任何日期段里：整页一句提示，不再画两个空网格。 */
@Composable
private fun NoActiveShopState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "当前没有正在进行的抢购活动",
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/**
 * 一条商品行：左边道具图标，中间名称与所需点券（右侧不放货币图）。
 *
 * 名称直接用配置里的名字（自带「（男）/（女）」这类后缀）；价格行写
 * 「需要 XX 点券」（与积分商城同一口径），限量抢购再追加「· 限量 N」。
 * 绑定状态在卡片右上角挂气泡：未绑定用常规气泡样式，
 * 已绑定用 WarningCard 配色的红字气泡。点卡片在弹层里看道具详情。
 * 图标取图策略由仓储层统一：0x14 道具先取 0x24 高清版，缺图再退低清。
 */
@Composable
private fun LimitShopCard(
    item: LimitShopItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = LimitShopCardCornerRadius,
            insideMargin = LimitShopCardInsideMargin,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ItemIcon(
                    id = item.itemId,
                    modifier = Modifier.size(LimitShopIconSize),
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = LimitShopIconGap),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = item.name,
                        // 气泡只压第一行：名称右侧让出气泡宽度，价格行仍用满宽。
                        modifier = Modifier.padding(end = LimitShopBadgeGap),
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = priceText(item),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (item.bound) {
            TagLabel(
                text = "已绑定",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = LimitShopBadgeInset, end = LimitShopBadgeInset),
                containerColor = warningCardBackgroundColor(),
                contentColor = warningCardContentColor(),
            )
        } else {
            TagLabel(
                text = "未绑定",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = LimitShopBadgeInset, end = LimitShopBadgeInset),
            )
        }
    }
}

/** 「需要 XX 点券」，限量抢购再追加一句限量数量。 */
private fun priceText(item: LimitShopItem): String {
    val price = "需要 ${item.price} 点券"
    val count = item.count ?: return price
    return "$price · 限量 $count"
}
