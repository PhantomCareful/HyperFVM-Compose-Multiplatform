package com.careful.hyperfvm.compose.screen.scoreShop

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.catalog.CatalogDetailSheet
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.catalog.CatalogItem
import com.careful.hyperfvm.compose.data.catalog.CatalogKind
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.catalog.outfitKindOf
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.scoreShop.ScoreShopItem
import com.careful.hyperfvm.compose.data.scoreShop.ScoreShopRepository
import com.careful.hyperfvm.compose.data.scoreShop.ScoreShopRotation
import com.careful.hyperfvm.compose.data.scoreShop.ScoreShopState
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.screen.newYear.NewYearDetailSheet
import com.careful.hyperfvm.compose.screen.newYear.NewYearLoadingState
import com.careful.hyperfvm.compose.screen.newYear.NewYearTabRow
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.rememberLazyGridStates
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Weeks
import top.yukonga.miuix.kmp.icon.glass.Weeks as GlassWeeks
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import java.time.Instant

/** 两个分页的文案：与游戏里这扇窗的两个页签一致。 */
private val ShopTabTitles = listOf("神秘商人", "黑市商人")

/** 周次菜单里列出的周数：当前这一周 + 之后 7 周。 */
private const val MenuPeriodCount = 8

/** 一次都没加载成功时的兜底文案。 */
private const val DefaultErrorTips = "获取积分商城配置失败，请检查网络后重试。"

/** 网格的列间距，同时也是内容与页面左右边缘的距离，与幸运转转兑换商店一致。 */
private val ShopGridSpacing = 12.dp

/** 行卡的两个尺寸：图标略大于一行的正文高度，卡内一圈 12dp 留白。 */
private val ShopIconSize = 44.dp
private val ShopIconGap = 12.dp
private val ShopCardCornerRadius = 16.dp
private val ShopCardInsideMargin = PaddingValues(12.dp)

/** 打折气泡距卡片右上角的内缩：与卡内留白同一档，和左侧道具图对齐。 */
private val ShopDiscountBadgeInset = 12.dp

/** 打折气泡占用的横向宽度：气泡本体约 34dp，再给名称留 6dp 间隙。 */
private val ShopDiscountBadgeGap = 40.dp

/** 网格单元的最小宽度：手机竖屏因此是一列，横屏、平板与桌面自动扩到两列、三列。 */
private val ShopItemMinWidth = 320.dp

/**
 * 「积分商城」页：游戏里神秘商人 / 黑市商人两页的积分兑换窗。
 *
 * 数据来自游戏配置 `scoreshop.xml`（见 [ScoreShopRepository]）：
 * -「神秘商人」：`<mysteryshop>`，商品全部绑定；
 * -「黑市商人」：`<blackshop>`，商品全部不绑定。
 *
 * 两个商人都按 `group` 分成若干组、每周四 11:00 轮换；当前组由配置文件本身推不出来
 * （游戏里由服务器下发），这里按 [ScoreShopRotation] 的锚点推算。进页面默认看当前这一周，
 * 顶栏 summary 写着这一周的开始时刻（如「2026-12-03 11:00」），
 * 右上角的周次菜单可实时推算并切换未来 8 周（含当前周）的货架；
 * 列表头部的说明卡是配置里的兑换规则。卡片左侧是道具图，
 * 名称下方写实付积分（`num * discount / 10`，与游戏的折扣价一致），
 * 打折商品在卡片右上角挂「X折」气泡；与幸运转转兑换商店不同的是卡片右侧不放货币图。
 * 点卡片看详情：服装 / 翅膀直接复用套装 / 翅膀合集的详情弹层，其余道具走通用道具详情。
 *
 * 刷新不在这页：配置换新由主界面刷新带动，这里进入时内存里通常已有数据
 * 就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun ScoreShopScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(pageCount = { ShopTabTitles.size })
    // 每个分页各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val gridStates = rememberLazyGridStates(ShopTabTitles.size)

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(ScoreShopRepository.cached() as? ScoreShopState.Ready) }
    var loading by remember { mutableStateOf(state == null) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(reloadToken) {
        if (state == null) loading = true
        when (val result = ScoreShopRepository.load(env)) {
            is ScoreShopState.Ready -> state = result
            // 读包失败：手里有旧数据就继续用，没有数据时由失败页兜底。
            is ScoreShopState.Missing -> Unit
        }
        loading = false
    }

    // 道具表：详情弹层要整条记录；行卡名称直接用配置里的名字。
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

    // 周次：进页面时算一次「当前周 + 之后 7 周」，页面挂着跨过轮换点的极端情况不追。
    // 默认看当前这一周；从右上角菜单选了别的周就只换数据，不回退。
    val now = remember { Instant.now() }
    val groupCount = state?.config?.groupCount ?: 0
    val periods = remember(groupCount, now) {
        ScoreShopRotation.periods(now, groupCount, MenuPeriodCount)
    }
    var periodIndex by rememberSaveable { mutableIntStateOf(0) }
    val period = periods.getOrNull(periodIndex)

    // 换一周完全换了一批货：两页都回到顶部，别停在上一周的滚动位置。
    LaunchedEffect(periodIndex) {
        if (periods.isNotEmpty()) gridStates.forEach { it.scrollToItem(0) }
    }

    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "积分商城",
        // summary 只放得下一个开始时刻，区间看右上角的周次菜单。
        subtitle = period?.let { ScoreShopRotation.format(it.start) }.orEmpty(),
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 两页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            // 周次菜单：当前周 + 之后 7 周，点选后整页换成那一周的货架。
            if (periods.isNotEmpty()) {
                AppIconDropdownMenu(
                    entries = listOf(
                        DropdownEntry(
                            items = periods.mapIndexed { index, item ->
                                DropdownItem(
                                    text = ScoreShopRotation.format(item.start),
                                    selected = index == periodIndex,
                                    onClick = { periodIndex = index },
                                )
                            },
                        ),
                    ),
                ) {
                    AppTopBarIcon(
                        base = MiuixIcons.Weeks,
                        glass = MiuixIcons.Glass.GlassWeeks,
                        contentDescription = "选择周次",
                    )
                }
            }
        },
        bottomContent = {
            NewYearTabRow(
                tabs = ShopTabTitles,
                selectedIndex = pagerState.targetPage.coerceIn(ShopTabTitles.indices),
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            val ready = state
            when {
                ready != null -> {
                    val config = ready.config
                    // 所选周的组号：配置已就绪时 periods 一定非空，period 为 null 只是防越界兜底。
                    val group = period?.group ?: 0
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
                        ScoreShopGrid(
                            items = if (page == 0) {
                                config.mysteryGroup(group)
                            } else {
                                config.blackGroup(group)
                            },
                            description = config.description,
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
                }

                loading -> NewYearLoadingState(padding, "正在获取积分商城配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = DefaultErrorTips,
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
 * 一个分页的网格：头部是轮换说明卡，之后是本组的全部商品行。
 *
 * 列数按 [ShopItemMinWidth] 自适应：手机竖屏一列，横屏与桌面自动扩列；
 * 说明卡横跨整行。条目量在几十级，行卡只做点击查看详情。
 */
@Composable
private fun ScoreShopGrid(
    items: List<ScoreShopItem>,
    description: String,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (ScoreShopItem) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = ShopItemMinWidth),
        state = gridState,
        // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = ShopGridSpacing,
            end = ShopGridSpacing,
            top = padding.calculateTopPadding() + ShopGridSpacing,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(ShopGridSpacing),
        verticalArrangement = Arrangement.spacedBy(ShopGridSpacing),
    ) {
        item(key = "rotation", span = { GridItemSpan(maxLineSpan) }) {
            ShopDescriptionCard(description = description)
        }
        if (items.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                EmptyGroupState()
            }
        }
        items.forEachIndexed { index, shopItem ->
            item(key = "item/$index/${shopItem.itemId}") {
                ScoreShopCard(
                    item = shopItem,
                    // 同组里同名不同价的道具可能出现多次：key 带上序号防撞键。
                    modifier = Modifier.animateItem(),
                    onClick = { onItemClick(shopItem) },
                )
            }
        }
    }
}

/**
 * 列表头部的说明卡：配置 `<describe>` 里的兑换规则（1~6 条）。
 *
 * 组号与日期不在这里写——周次看顶栏 summary 与右上角的周次菜单。
 */
@Composable
private fun ShopDescriptionCard(description: String) {
    if (description.isEmpty()) return
    TipsCard(tips = description, outerPadding = PaddingValues(0.dp))
}

/** 当前组没有可展示商品时的占位（配置的组数与轮换组数对不上时才会出现）。 */
@Composable
private fun EmptyGroupState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "本组暂无商品",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

/**
 * 一条商品行：左边道具图标，中间名称与所需积分（右侧不放任何图片）。
 *
 * 名称直接用配置里的名字（已带「(30天)」这类有效期后缀）；积分按
 * `num * discount / 10` 算，价格行只写实付积分，原价不再展示。
 * 打折商品在卡片右上角挂 [TagLabel] 气泡「X折」，位置与游戏列表的折扣角标一致。
 * 图标取图策略由仓储层统一：0x14 道具先取 0x24 高清版，缺图再退低清。
 */
@Composable
private fun ScoreShopCard(
    item: ScoreShopItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = ShopCardCornerRadius,
            insideMargin = ShopCardInsideMargin,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ItemIcon(
                    id = item.itemId,
                    modifier = Modifier.size(ShopIconSize),
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = ShopIconGap),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = item.name,
                        // 气泡只压第一行：名称右侧让出气泡宽度，价格行仍用满宽。
                        modifier = Modifier.padding(
                            end = if (item.discounted) ShopDiscountBadgeGap else 0.dp,
                        ),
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
        if (item.discounted) {
            TagLabel(
                text = "${item.discount}折",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = ShopDiscountBadgeInset, end = ShopDiscountBadgeInset),
            )
        }
    }
}

/** 「需要 XX 积分」：折扣只体现在右上角的角标里，不再重复原价。 */
private fun priceText(item: ScoreShopItem): String = "需要 ${item.actualPrice} 积分"
