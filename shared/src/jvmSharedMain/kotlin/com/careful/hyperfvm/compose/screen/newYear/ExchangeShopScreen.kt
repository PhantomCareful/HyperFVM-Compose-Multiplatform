package com.careful.hyperfvm.compose.screen.newYear

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.newYear.ExchangeShopRepository
import com.careful.hyperfvm.compose.data.newYear.ExchangeShopState
import com.careful.hyperfvm.compose.data.newYear.ShopCallSet
import com.careful.hyperfvm.compose.data.newYear.ShopDecomposeEntry
import com.careful.hyperfvm.compose.data.newYear.ShopExchangeEntry
import com.careful.hyperfvm.compose.data.newYear.ShopItemFamily
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.screen.holidayDeals.itemDisplayName
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.rememberLazyGridStates
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.glass.ListView as GlassListView
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 三个分页的文案：与游戏里这扇窗的三个页签一致。 */
private val ShopTabTitles = listOf("兑换", "分解", "召唤")

/** 手势说明：本页的行卡已经把道具名写在卡面上，只需要一句点击说明。 */
private const val PageSubtitle = "点击道具查看详情"

/** 商店的通用货币：游戏里兑换、召唤都要花它，分解反过来产出它。 */
private const val BeadName = "生肖宝珠"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "获取兑换商店配置失败，请检查网络后重试。"

/** 搜索框上下的留白，与兑换清单、防御卡合集一致。 */
private val SearchFieldVerticalPadding = 6.dp

/** 网格的列间距，同时也是内容与页面左右边缘的距离。 */
private val ShopGridSpacing = 12.dp

/** 行卡的两个尺寸：图标略大于一行的正文高度，卡内一圈 12dp 留白。 */
private val ShopIconSize = 44.dp
private val ShopIconGap = 12.dp
private val ShopCardCornerRadius = 16.dp
private val ShopCardInsideMargin = PaddingValues(12.dp)

/**
 * 网格单元的最小宽度：再窄一列放「图标 + 名称 + 消耗」会换行到没地方写。
 * 手机竖屏因此是一列，手机横屏、平板与桌面自动扩到两列、三列。
 */
private val ShopItemMinWidth = 320.dp

/** 行卡右侧货币图的尺寸：比左侧道具图小一号，不抢主图。 */
private val ShopPearlSize = 32.dp

/** 生肖宝珠的数据包图片 id（文件名去扩展名）。 */
private const val PearlImage = "animal_pearl"

/** 召唤是第三页：这一页一组一条链，不挂分节目录。 */
private const val CallPage = 2

/** 滚过一节标题与首条道具后才浮出回顶按钮。 */
private const val BackToTopThreshold = 2

/** 分节标题上下的呼吸位，与年活动其它页面一致。 */
private val SectionTitleVerticalPadding = 10.dp

/** 兑换页的分类顺序：与游戏兑换页的页签一致（转职 / 防御 / 技能书）。 */
private val ExchangeFamilyOrder = listOf(
    ShopItemFamily.Certificate,
    ShopItemFamily.Card,
    ShopItemFamily.Skillbook,
    ShopItemFamily.Other,
)

/** 分解页的分类顺序：与游戏分解页的分堆一致（卡片 / 技能书 / 凭证）。 */
private val DecomposeFamilyOrder = listOf(
    ShopItemFamily.Card,
    ShopItemFamily.Skillbook,
    ShopItemFamily.Certificate,
    ShopItemFamily.Other,
)

/**
 * 网格里的一项：分节标题，或一条可查看详情的道具行。
 *
 * [Entry.key] 要保证整页唯一：配置里同一个道具可能在多条里出现（同名不同价），
 * 所以 key 里带上分类 / 组号与过滤后的序号，而不是只用道具 id。
 */
private sealed interface ShopGridItem {

    val key: String

    /** 分节标题，横跨整行。 */
    data class Section(override val key: String, val title: String) : ShopGridItem

    /** 一条道具行：[note] 是主说明（消耗 / 可得 / 需要），[hint] 是需要换行写的补充（前置）。 */
    data class Entry(
        override val key: String,
        val item: RechargeItem,
        val note: String,
        val hint: String? = null,
    ) : ShopGridItem
}

/** 分节目录的落点：第几页的第几个网格项。 */
private data class ShopJump(val page: Int, val index: Int)

/**
 * 「X年活动 · 幸运转转兑换商店」页：游戏里那扇三页的兑换窗。
 *
 * 数据来自游戏配置 `animals_card.xml`（见 [ExchangeShopRepository]）：
 * -「兑换」：`<exchange>`，用生肖宝珠换道具，按转职凭证 / 防御卡 / 技能书分节；
 * -「分解」：`<decompose>`，反查每张卡、每本技能书、每张凭证能分解出多少生肖宝珠；
 * -「召唤」：`<call>`，三组召唤链，组内按前置顺序列出每一步的宝珠消耗。
 *
 * 游戏里兑换页是「图标 + 名称 + 消耗N个」的小卡，分解页只列背包里的卡；这里把配置里
 * 的全部条目按行卡铺出来（图标 + 名称 + 数值 + 生肖宝珠图），手机竖屏一列、横屏与桌面
 * 按 [ShopItemMinWidth] 自动扩列。条目量在千级，TabRow 下方配了搜索框，按名称或道具 id
 * 过滤当前分页；兑换与分解两页的顶栏右上角是分节目录，滚动后右下角浮出回顶按钮。
 *
 * 刷新不在这页：内容直达目录每次进入都会核对一次配置，这里进入时内存里通常已有数据
 * 就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。页首不放说明卡，绑定与有效期
 * 都由道具名后缀与数值行体现，行卡不逐条上色。
 */
@Composable
fun ExchangeShopScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val pagerState = rememberPagerState(pageCount = { ShopTabTitles.size })
    // 每个分页各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val gridStates = rememberLazyGridStates(ShopTabTitles.size)

    // 搜索词跨 Tab 保留：在兑换页找过的名字，切到分解页能接着找。
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    val keyword = query.trim()

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(ExchangeShopRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var error by remember { mutableStateOf<String?>(null) }
    // 失败页的「重新加载」要跳过磁盘缓存重新下载；首次进入则走 load 的缓存优先路径。
    var reloadToken by remember { mutableIntStateOf(0) }
    var retryRequested by remember { mutableStateOf(false) }
    // 分节目录的落点：点了目录先记下，网格滚到位后再清空。
    var jumpTarget by remember { mutableStateOf<ShopJump?>(null) }

    // 目录页刷新成功后，正在显示的这页也跟着换数据。
    LaunchedEffect(Unit) {
        ExchangeShopRepository.state.collect { ready ->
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
            ExchangeShopRepository.refresh(env)
        } else {
            ExchangeShopRepository.load(env)
        }
        when (result) {
            is ExchangeShopState.Ready -> {
                state = result
                error = null
            }

            is ExchangeShopState.Failed -> if (!hasData) error = result.message
        }
        loading = false
        retryRequested = false
    }

    // 道具表一次索引好：行卡要名称，详情弹层要整条记录。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    // 三个分页的网格项：分类、搜索词与道具表名称都参与，一次算好三页共用。
    val pageItems = remember(state?.config, keyword, itemsById) {
        val config = state?.config
        if (config == null) {
            List(ShopTabTitles.size) { emptyList() }
        } else {
            listOf(
                buildExchangeItems(config.exchanges, keyword, itemsById),
                buildDecomposeItems(config.decomposes, keyword, itemsById),
                buildCallItems(config.callSets, keyword, itemsById),
            )
        }
    }

    // 过滤会缩短列表：搜索词一变就把当前页滚回顶部，别停在过滤后的空白处。
    LaunchedEffect(keyword) {
        val page = pagerState.currentPage.coerceIn(gridStates.indices)
        if (pageItems.getOrNull(page)?.isNotEmpty() == true) gridStates[page].scrollToItem(0)
    }

    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            retryRequested = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "幸运转转兑换商店",
        subtitle = PageSubtitle,
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 三页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            // 分节目录只挂在兑换与分解两页：召唤页一组一条链，用不上跳转。
            val page = pagerState.targetPage.coerceIn(ShopTabTitles.indices)
            val sections = pageItems.getOrNull(page).orEmpty()
                .mapIndexedNotNull { index, item ->
                    (item as? ShopGridItem.Section)?.let { index to it }
                }
            if (page != CallPage && sections.isNotEmpty()) {
                AppIconDropdownMenu(
                    entries = listOf(
                        DropdownEntry(
                            items = sections.map { (index, section) ->
                                DropdownItem(
                                    text = section.title,
                                    onClick = { jumpTarget = ShopJump(page, index) },
                                )
                            },
                        ),
                    ),
                ) {
                    AppTopBarIcon(
                        base = MiuixIcons.ListView,
                        glass = MiuixIcons.Glass.GlassListView,
                        contentDescription = "分节目录",
                    )
                }
            }
        },
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                NewYearTabRow(
                    tabs = ShopTabTitles,
                    selectedIndex = pagerState.targetPage.coerceIn(ShopTabTitles.indices),
                    // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                    onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
                )
                ShopSearchField(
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
        floatingActionButton = {
            // 回顶按钮跟当前页的网格走：这一页滚过第一节标题与首条道具才浮出。
            val page = pagerState.currentPage.coerceIn(gridStates.indices)
            val showBackToTop by remember(page) {
                derivedStateOf { gridStates[page].firstVisibleItemIndex >= BackToTopThreshold }
            }
            AnimatedVisibility(
                visible = showBackToTop,
                // 显隐只做缩放、不叠淡入淡出：透明度会建离屏合成层，把阴影裁成矩形。
                enter = scaleIn(animationSpec = folmeSpring(damping = 1f, response = 0.35f)),
                exit = scaleOut(animationSpec = folmeSpring(damping = 0.95f, response = 0.2f)),
            ) {
                val onBackToTop: () -> Unit = {
                    scope.launch { gridStates[page].animateScrollToItem(0) }
                }
                if (settings.isGlassStyle) {
                    // 柔光玻璃：OS4 的玻璃圆钮；backdrop 为 null（模糊关或设备不支持）时自己用主色填充。
                    GlassFloatingActionButton(
                        onClick = onBackToTop,
                        backdrop = LocalBlurBackdrop.current,
                    ) {
                        BackToTopIcon()
                    }
                } else {
                    FloatingActionButton(onClick = onBackToTop) {
                        BackToTopIcon()
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state != null -> HorizontalPager(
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
                    ShopGrid(
                        items = pageItems.getOrNull(page).orEmpty(),
                        itemsById = itemsById,
                        keyword = keyword,
                        gridState = gridStates[page],
                        padding = padding,
                        onItemClick = { item ->
                            detailItem = item
                            showDetail = true
                        },
                    )
                }

                loading -> NewYearLoadingState(padding, "正在获取兑换商店配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = error.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = retry,
                )
            }

            // 分节目录跳转：落点先记下，滚到对应小节后清空，重组不会重复触发。
            ShopJumpEffect(
                jumpTarget = jumpTarget,
                onJumpConsumed = { jumpTarget = null },
                gridStates = gridStates,
                padding = padding,
            )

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

/**
 * 一个分页的网格：分节标题与道具行。
 *
 * 列数按 [ShopItemMinWidth] 自适应：手机竖屏一列，横屏与桌面自动扩列；
 * 标题横跨整行。条目量在千级，行卡只做点击查看详情，不再挂长按提示。
 */
@Composable
private fun ShopGrid(
    items: List<ShopGridItem>,
    itemsById: Map<String, ItemEntry>,
    keyword: String,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (RechargeItem) -> Unit,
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
        if (items.isEmpty()) {
            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                EmptyShopState(keyword = keyword)
            }
        }
        items.forEach { gridItem ->
            when (gridItem) {
                is ShopGridItem.Section -> item(
                    key = gridItem.key,
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    LineSectionTitle(
                        text = gridItem.title,
                        verticalPadding = SectionTitleVerticalPadding,
                    )
                }

                is ShopGridItem.Entry -> item(key = gridItem.key) {
                    ShopItemCard(
                        entry = gridItem,
                        itemsById = itemsById,
                        // 搜索过滤时条目的增删与换位带过渡。
                        modifier = Modifier.animateItem(),
                        onClick = { onItemClick(gridItem.item) },
                    )
                }
            }
        }
    }
}

/** 当前分页没有可展示条目时的占位：有关键词时说明是搜索没有命中。 */
@Composable
private fun EmptyShopState(keyword: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (keyword.isEmpty()) "本页没有可展示的条目" else "没有包含「$keyword」的条目",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

/**
 * 一条道具行：左边道具图标，中间名称与数值说明，右边生肖宝珠图。
 *
 * 名称走 [itemDisplayName]（含「（30天）」这类有效期后缀），与其它页面长按提示同一口径；
 * [ShopGridItem.Entry.note] 写「消耗 N 个 / 分解可得 N 个 / 需要 N 个」，
 * [ShopGridItem.Entry.hint] 写换行的前置说明。
 */
@Composable
private fun ShopItemCard(
    entry: ShopGridItem.Entry,
    itemsById: Map<String, ItemEntry>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val name = itemDisplayName(entry.item, itemsById, emptyMap())
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = ShopCardCornerRadius,
        insideMargin = ShopCardInsideMargin,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ItemIcon(
                id = entry.item.itemId,
                modifier = Modifier.size(ShopIconSize),
                contentDescription = name,
                contentScale = ContentScale.Fit,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = ShopIconGap),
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
                    text = entry.note,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.hint != null) {
                    Text(
                        text = entry.hint,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            // 三个分页的数值都以生肖宝珠计，卡右侧挂一枚货币图当单位。
            PackImage(
                id = PearlImage,
                modifier = Modifier
                    .padding(start = ShopIconGap)
                    .size(ShopPearlSize),
                contentDescription = BeadName,
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/**
 * TabRow 下方的搜索框：输入框 + 展开时从右侧滑出的取消动作，与兑换清单、防御卡合集同款。
 *
 * `expanded` 只决定取消按钮出不出现，不喂给 [InputField]：它拿到 true 会主动 requestFocus，
 * 页面从上层返回时会自己把键盘弹出来。
 */
@Composable
private fun ShopSearchField(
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
                expanded = false,
                // 点击输入框获得焦点时由 InputField 回调 true，取消按钮随之滑出。
                onExpandedChange = onExpandedChange,
                label = "搜索当前分页的道具名称",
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
 * 兑换页的网格项：按 [ExchangeFamilyOrder] 分节，节内顺序与配置一致。
 *
 * 组内序号放在 key 里：配置里同一个道具可能出现多次（同名不同价、不同有效期），
 * 只用道具 id 做 key 会撞键。
 */
private fun buildExchangeItems(
    exchanges: List<ShopExchangeEntry>,
    keyword: String,
    itemsById: Map<String, ItemEntry>,
): List<ShopGridItem> = buildList {
    ExchangeFamilyOrder.forEach { family ->
        val rows = exchanges
            .filter { it.family == family }
            .filter { matchesKeyword(it.item, keyword, itemsById) }
            .mapIndexed { index, entry ->
                ShopGridItem.Entry(
                    key = "exchange/${family.name}/$index/${entry.item.itemId}",
                    item = entry.item,
                    note = "消耗 ${entry.needNum} 个$BeadName",
                )
            }
        if (rows.isNotEmpty()) {
            add(ShopGridItem.Section("exchangeSection/${family.name}", family.title))
            addAll(rows)
        }
    }
}

/** 分解页的网格项：按 [DecomposeFamilyOrder] 分节，节内顺序与配置一致。 */
private fun buildDecomposeItems(
    decomposes: List<ShopDecomposeEntry>,
    keyword: String,
    itemsById: Map<String, ItemEntry>,
): List<ShopGridItem> = buildList {
    DecomposeFamilyOrder.forEach { family ->
        val rows = decomposes
            .filter { it.family == family }
            .filter { matchesKeyword(it.item, keyword, itemsById) }
            .mapIndexed { index, entry ->
                ShopGridItem.Entry(
                    key = "decompose/${family.name}/$index/${entry.item.itemId}",
                    item = entry.item,
                    note = "分解可得 ${entry.beads} 个$BeadName",
                )
            }
        if (rows.isNotEmpty()) {
            add(ShopGridItem.Section("decomposeSection/${family.name}", family.title))
            addAll(rows)
        }
    }
}

/**
 * 召唤页的网格项：一组一节，标题直接写本体卡名（不带「第X组」与有效期后缀）。
 *
 * 每步的消耗单独一行写在名称下方，有前置时再换一行写前置步骤的名称
 * （[ShopCallSet] 里 `preneed` 只存编号）；关键词命中组名时整组保留，
 * 方便按卡名看完整条召唤链。
 */
private fun buildCallItems(
    callSets: List<ShopCallSet>,
    keyword: String,
    itemsById: Map<String, ItemEntry>,
): List<ShopGridItem> = buildList {
    callSets.forEach { set ->
        val names = set.steps.associate { step ->
            step.id to itemBaseName(step.item, itemsById)
        }
        val bodyName = set.steps.firstOrNull()?.let { names[it.id] } ?: "召唤组${set.id}"
        val setMatches = keyword.isNotEmpty() && bodyName.contains(keyword, ignoreCase = true)
        val rows = set.steps
            .filter { setMatches || matchesKeyword(it.item, keyword, itemsById) }
            .map { step ->
                val preNeeds = step.preNeedIds.mapNotNull(names::get)
                ShopGridItem.Entry(
                    key = "call/${set.id}/${step.id}",
                    item = step.item,
                    note = "需要 ${step.needNum} 个$BeadName",
                    hint = preNeeds.takeIf { it.isNotEmpty() }
                        ?.let { "前置：${it.joinToString("、")}" },
                )
            }
        if (rows.isNotEmpty()) {
            add(ShopGridItem.Section("callSection/${set.id}", bodyName))
            addAll(rows)
        }
    }
}

/** 关键词匹配：道具 id 或数据包里的名称命中就算；空关键词不过滤。 */
private fun matchesKeyword(
    item: RechargeItem,
    keyword: String,
    itemsById: Map<String, ItemEntry>,
): Boolean {
    if (keyword.isEmpty()) return true
    if (item.itemId.contains(keyword, ignoreCase = true)) return true
    val name = itemsById[item.itemId.lowercase()]?.name ?: return false
    return name.contains(keyword, ignoreCase = true)
}

/** 不带有效期后缀的道具名：召唤页的小标题直接写卡名，不需要「（30天）」。 */
private fun itemBaseName(item: RechargeItem, itemsById: Map<String, ItemEntry>): String =
    itemsById[item.itemId.lowercase()]?.name ?: item.itemId

/**
 * 分节目录跳转：把记下的落点滚到可见区顶端。
 *
 * 落点要减去顶栏高度，否则小节标题会被顶栏盖住。
 */
@Composable
private fun ShopJumpEffect(
    jumpTarget: ShopJump?,
    onJumpConsumed: () -> Unit,
    gridStates: List<LazyGridState>,
    padding: PaddingValues,
) {
    val density = LocalDensity.current
    LaunchedEffect(jumpTarget) {
        val target = jumpTarget ?: return@LaunchedEffect
        val topInset = with(density) { padding.calculateTopPadding().roundToPx() }
        gridStates[target.page].animateScrollToItem(target.index, -topInset)
        onJumpConsumed()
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
