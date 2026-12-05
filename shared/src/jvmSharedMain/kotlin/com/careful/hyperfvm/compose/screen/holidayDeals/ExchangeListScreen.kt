package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.card.warningCardColors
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
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalRowWidth
import com.careful.hyperfvm.compose.ui.rememberLazyGridStates
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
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

/** 搜索框上下的留白，与防御卡合集、查黑系统的搜索框一致。 */
private val SearchFieldVerticalPadding = 6.dp

/**
 * 单个 Tab 的最小宽度：要放得下「节日兑换」这样的四个汉字再加左右留白。
 * 四个 Tab 平分后小于这个宽度时，整条 Tab 条变成可横向滚动的行。
 */
private val TabMinWidth = 100.dp

/**
 * 轻透磨砂 TabRow 的 Tab 间距：miuix 的默认值就是 9dp，这里显式传一遍，
 * 行宽估算（[TabMinWidth] × N + 间距）才能与它对齐。
 */
private val FrostedTabGap = 9.dp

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

/** 兑换条目卡：比大卡片小一档，密排时不显得笨重。 */
private val EntryCardCornerRadius = 16.dp

/** 兑换条目卡的内边距：标题行与道具行共用这一圈留白。 */
private val EntryCardInsideMargin = PaddingValues(12.dp)

/*
 * 条目里单件道具卡的圆角、内边距与高宽比，直接沿用周氪、单笔奖品卡的一套
 * （RewardCardCornerRadius / RewardCardInsideMargin / RewardCardAspectRatio）。
 *
 * 窄屏下卡片比奖品卡窄，但四边留白必须同一套比例：
 * 左右若收得比顶部紧，接近正方形的高清图在窄卡里几乎贴边，上边距就会显得比另外三边都大。
 */

/** 「+」「=」这一列的固定宽度：既留出呼吸位，又不至于把道具卡压得太窄。 */
private val SignWidth = 14.dp

/**
 * 需求区固定三个槽位：配置里不足三项的兑换用占位图补齐，
 * 所有条目的「需求 = 奖励」结构对齐一致。
 */
private const val RequiredSlots = 3

/** 空槽位的占位图（数据包内置）。 */
private const val EmptySlotImage = "card_data_x"

/**
 * 宽屏下条目卡按原始尺寸展示时的宽度：四张 [RewardCardNaturalWidth] 道具卡
 * （三个需求槽 + 一个奖励）+ 三个符号列 + 左右各 12dp 内边距（[EntryCardInsideMargin]）。
 *
 * 仪表盘弹层的兑换清单在宽屏下也按这个宽度折行，每行能放几张由弹层实际宽度决定。
 */
internal val EntryCardNaturalWidth =
    RewardCardNaturalWidth * (RequiredSlots + 1) + SignWidth * RequiredSlots + 24.dp

/** 每页网格最前面固定的跨行项数（「红色卡片表示道具绑定」说明卡）。目录跳转要跳过它。 */
private const val ExchangeHeaderCount = 1

/** 分节标题上下的呼吸位，与周氪页的档位标题一致。 */
private val SectionTitleVerticalPadding = 10.dp

/** 手机竖屏每行一个兑换条目（保持原样，宽屏的列数由网格现算）。 */
private const val PortraitColumns = 1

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

/**
 * 宽屏下网格里的一个分块：分节标题，或一组按原始尺寸居中排的兑换条目。
 *
 * 宽屏不再把标题与条目都铺成满行单独排列，而是「标题 + 它那一档的条目」
 * 各折叠成一个居中块，标题横线才能收在条目块的宽度内。
 */
private sealed interface ExchangeWideBlock {

    val key: String

    /** 分节标题；[groupSize] 是它下方那一组的条目数，标题宽度按它算。 */
    data class Section(val tab: Int, val groupSize: Int = 0) : ExchangeWideBlock {
        override val key: String get() = "section/$tab"
    }

    /** 一组兑换条目：块内按原始尺寸居中等距排，超宽才换行。 */
    data class Entries(val entries: List<ExchangeEntry>) : ExchangeWideBlock {
        override val key: String get() = "entries/${entries.firstOrNull()?.id ?: 0}"
    }
}

/**
 * 把「锚点 + 条目」的扁平列表折叠成分块：每个锚点一个标题块，紧随的条目收成
 * 一组（第一个锚点之前的条目单独成组）。[ExchangeWideBlock.Section.groupSize]
 * 记下它那一组的条目数，标题与条目块同宽对齐。
 */
private fun foldExchangeBlocks(items: List<ExchangeGridItem>): List<ExchangeWideBlock> {
    val blocks = mutableListOf<ExchangeWideBlock>()
    items.forEach { item ->
        when (item) {
            is ExchangeGridItem.Entry -> {
                val last = blocks.lastOrNull()
                if (last is ExchangeWideBlock.Entries) {
                    blocks[blocks.lastIndex] = last.copy(entries = last.entries + item.entry)
                } else {
                    blocks += ExchangeWideBlock.Entries(listOf(item.entry))
                }
            }

            is ExchangeGridItem.Section -> blocks += ExchangeWideBlock.Section(item.tab)
        }
    }
    // 回填每组条目数：标题两侧的横线只延伸到它那一组条目卡，不横跨整行。
    return blocks.mapIndexed { index, block ->
        if (block is ExchangeWideBlock.Section) {
            val next = blocks.getOrNull(index + 1)
            block.copy(groupSize = (next as? ExchangeWideBlock.Entries)?.entries?.size ?: 0)
        } else {
            block
        }
    }
}

/** 目录跳转的落点：第几页的第几个网格项（宽屏为折叠后的分块下标）。 */
private data class ExchangeJump(val page: Int, val index: Int)

/**
 * 「假期特惠 · 兑换清单」页。
 *
 * 四个 Tab（节日 / 限时 / 长期 / 其他）与配置里的 type 1~4 一一对应，
 * 只展示当前在有效期内的条目，并按截止时间从早到晚排（与游戏内的展示顺序一致）；
 * 每条上方写截止时间与可兑换次数（窄屏左右分列，宽屏定宽卡片里竖排两行）。
 *
 * 条目内部按「需求 + 需求 + 需求 = 奖励」排：`<need>` 里的道具与货币各画一张小卡，
 * 之间补「+」，`<award>` 那唯一一件奖励前补「=」，兑现过程一眼能读出来。
 * 需求区固定三个槽位，配置里不足三项的用 `card_data_x` 占位图补齐（不可点、不可长按）。
 *
 * `exchangeTab` 是 type 之下的子版块，整份配置里只有 11 条目录锚点带这个属性，
 * 所以右上角菜单只列当前 Tab 里实际出现的版块，点一下滚到对应条目；
 * 当前 Tab 一个锚点都没有时菜单直接隐藏。
 *
 * TabRow 下方的搜索框按当前版块过滤：需求与奖励里任一道具的名称或 id 命中关键词就算，
 * 搜索词跨 Tab 保留。
 *
 * 列数：手机竖屏每行 1 条；手机横屏、平板与桌面窗口按条目卡的原始宽度
 * 居中排——每档条目合成一块、不占满整行，标题横线也只延伸到条目块为止。
 *
 * 数据与周氪、单笔共用 [RechargeActivityRepository]。刷新不在这三页：配置换新由
 * 主界面刷新带动，三页共用那份配置，从这里进入时内存里已有数据就直接渲染；
 * 进程被回收过才读到磁盘 / 联网兜底。
 */
@Composable
internal fun ExchangeListScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val settings = LocalAppSettings.current
    val scrollBehavior = MiuixScrollBehavior()
    val pagerState = rememberPagerState(pageCount = { ExchangeTypeTitles.size })
    val gridStates = rememberLazyGridStates(ExchangeTypeTitles.size)
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // 搜索词按当前版块过滤：need 与 award 里任一道具命中就算。跨 Tab 保留，
    // 切到别的版块能接着找同一个道具。
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    val keyword = query.trim()

    fun closeSearch() {
        query = ""
        searchExpanded = false
        focusManager.clearFocus()
    }

    // 手机竖屏保持一行一条；横屏与宽屏的列数由网格按条目卡的原始宽度现算。
    val wide = isWideGridLayout()

    // 内存里已有这份配置就先渲染；进程被回收过才重新联网 / 读缓存。
    var exchanges by remember { mutableStateOf(RechargeActivityRepository.cached()?.config?.exchanges) }

    // 名称补丁：活动配置与道具表都来自同一份配置包，活动里刚出的新道具也能拿到名字；
    // 道具详情仍以道具表索引为准。
    var itemNames by remember {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.itemNames.orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(exchanges == null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    // 失败页的「重新加载」要绕过磁盘缓存重新探测；首次进入则走 load 的缓存优先路径。
    var retryRequested by remember { mutableStateOf(false) }
    var jumpTarget by remember { mutableStateOf<ExchangeJump?>(null) }

    // 四个版块来自同一次下载：任一页刷新成功后，这里也跟着换成同一份新数据。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            ready?.config?.exchanges?.let { exchanges = it }
            ready?.config?.itemNames?.let { itemNames = it }
        }
    }

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
    }

    // 失败页的「重新加载」：跳过磁盘缓存的保鲜期，重新核对一次服务器版本。
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            retryRequested = true
            reloadToken += 1
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = exchanges != null
        if (!hasData) loading = true
        // 刷新只在内容直达二级页做：这里首次进入时内存里通常已有数据，load 会直接返回；
        // 只有进程被回收、内存为空时才走磁盘缓存 / 联网兜底。
        val result = if (retryRequested) {
            RechargeActivityRepository.reload(env)
        } else {
            RechargeActivityRepository.load(env)
        }
        when (result) {
            is RechargeActivityState.Ready -> {
                exchanges = result.config.exchanges
                itemNames = result.config.itemNames
                error = null
            }

            is RechargeActivityState.Failed -> if (hasData) {
                toaster.show(RefreshFailedTips)
            } else {
                error = result.message
            }
        }
        loading = false
        retryRequested = false
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    // 每页的网格项：锚点插在它那条兑换项前面，目录跳转的下标按这份列表算。
    // 搜索词、道具表与名称补丁都参与过滤：道具表是异步加载的，加载完成后名称匹配才生效。
    val pageItems = remember(exchanges, keyword, itemsById, itemNames) {
        buildExchangePages(exchanges.orEmpty(), keyword, itemsById, itemNames)
    }

    // 过滤会缩短列表：搜索词一变就把当前页滚回顶部，别停在过滤后的空白处。
    LaunchedEffect(keyword) {
        val page = pagerState.currentPage.coerceIn(gridStates.indices)
        if (pageItems.getOrNull(page)?.isNotEmpty() == true) gridStates[page].scrollToItem(0)
    }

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
                                        // 宽屏下标题与条目折叠进分块，落点按分块下标算；
                                        // 竖屏一条一个网格项，与扁平下标一致。
                                        val pageItemsOfPage = pageItems[page]
                                        val gridIndex = if (wide) {
                                            foldExchangeBlocks(pageItemsOfPage).indexOfFirst {
                                                it is ExchangeWideBlock.Section && it.tab == section.tab
                                            }
                                        } else {
                                            pageItemsOfPage.indexOfFirst {
                                                it is ExchangeGridItem.Section && it.tab == section.tab
                                            }
                                        }
                                        if (gridIndex >= 0) jumpTarget = ExchangeJump(page, gridIndex)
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
            // 顶栏底部常驻两条：上面是四个版块，下面是搜索当前版块的输入框。
            Column(modifier = Modifier.fillMaxWidth().padding(top = TabRowVerticalPadding)) {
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
                    // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在
                    // 它自己的子组合里，调用点那时读到的是默认值 null。
                    val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                    // 上下留白：玻璃胶囊的阴影会探出 Tab 本体，滚动容器会裁掉超出部分，
                    // 上下各留 GlassShadowBleed 给它可绘制的范围；轻透磨砂的 Tab 没有阴影，
                    // 底部按兑换商店等常规 TabRow 页面（NewYearTabRow 的 vertical 6dp）补
                    // TabRowVerticalPadding——TabRow 到搜索框的距离与它们一致，顶栏的模糊区
                    // 也一直盖到这段留白，不会在 TabRow 下沿提前收成硬边界。
                    val topBleed = if (glassStyle) GlassShadowBleed else 0.dp
                    val bottomBleed = if (glassStyle) GlassShadowBleed else TabRowVerticalPadding
                    // Tab 间距：玻璃胶囊之间 12dp，miuix TabRow 默认 9dp，行宽估算跟着它走。
                    val tabGap = if (glassStyle) GlassTabRowDefaults.TabGap else FrostedTabGap
                    // 两种材质走同一套横滑容器。写法参照防御卡数据页的横滑数据表：回弹挂在
                    // 外层 Box（nested scroll 的祖先），内层 horizontalScroll 负责滚，左右
                    // 留白与阴影空间写在滚动内容内侧，跟着内容一起滑走——滑到边缘时 Tab
                    // 落在屏幕边，看不出被容器裁出的硬边。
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
                        // 翻页时把选中 Tab 滚到中间，用户才知道自己滑到了哪一页。选中态跟
                        // targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会途经
                        // 中间页，targetPage 在动画启动时就是终点。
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
                                        start = TabSideInset,
                                        top = topBleed,
                                        end = TabSideInset,
                                        bottom = bottomBleed,
                                    ),
                            ) {
                                if (glassStyle) {
                                    // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏。
                                    GlassTabRow(
                                        tabs = tabs,
                                        selectedIndex = pagerState.targetPage,
                                        onSelect = onTabSelected,
                                        backdrop = LocalBlurBackdrop.current,
                                        modifier = Modifier.width(rowWidth),
                                    )
                                } else {
                                    // 模糊开启时轨道用透明底：透出顶栏的磨砂层；
                                    // 关掉模糊时退回实色 surface。
                                    val colors = TabRowDefaults.tabRowColors(
                                        backgroundColor = if (blurAvailable) {
                                            Color.Transparent
                                        } else {
                                            MiuixTheme.colorScheme.surface
                                        },
                                    )
                                    // 定宽成内容宽：宽度刚好等于整行 Tab，miuix 内部的 LazyRow
                                    // 无路可滚，横向滑动全部交给外层容器，左右留白才会跟着滑走。
                                    TabRow(
                                        tabs = tabs,
                                        selectedTabIndex = pagerState.targetPage,
                                        onTabSelected = onTabSelected,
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
                ExchangeSearchField(
                    query = query,
                    expanded = searchExpanded,
                    onQueryChange = { query = it },
                    onSearch = { focusManager.clearFocus() },
                    onExpandedChange = { searchExpanded = it },
                    onCancel = { closeSearch() },
                )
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
                        itemNames = itemNames,
                        keyword = keyword,
                        wide = wide,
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
 *
 * 搜索时按关键词过滤：锚点条目自己被滤掉时，它那一批剩下的条目仍归在同一个标题下，
 * 标题只在某批的第一条保留项前插一次。
 */
private fun buildExchangePages(
    entries: List<ExchangeEntry>,
    keyword: String,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
): List<List<ExchangeGridItem>> =
    ExchangeTypeTitles.indices.map { index ->
        val type = index + 1
        buildList {
            var activeTab: Int? = null
            var addedTab: Int? = null
            entries
                .filter { it.type == type }
                .sortedBy { it.endEpochSecond }
                .forEach { entry ->
                    entry.tab
                        ?.takeIf { ExchangeTabTitles.containsKey(it) }
                        ?.let { activeTab = it }
                    if (!matchesKeyword(entry, keyword, itemsById, itemNames)) return@forEach
                    // 只在某批第一条匹配项前插一次标题：搜索把锚点条目滤掉时标题也不会丢。
                    val tab = activeTab
                    if (tab != null && tab != addedTab) {
                        add(ExchangeGridItem.Section(tab))
                        addedTab = tab
                    }
                    add(ExchangeGridItem.Entry(entry))
                }
        }
    }

/**
 * 关键词匹配：need 与 award 里任一道具的名称或 id 命中就算；空关键词不过滤。
 *
 * 名称先查道具表，查不到再用配置包的名称补丁；货币两者都没有时退回币种名。
 */
private fun matchesKeyword(
    entry: ExchangeEntry,
    keyword: String,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
): Boolean {
    if (keyword.isEmpty()) return true
    fun matches(item: RechargeItem, cost: ExchangeCost?): Boolean {
        if (item.itemId.contains(keyword, ignoreCase = true)) return true
        val name = itemsById[item.itemId.lowercase()]?.name
            ?: itemNames[item.itemId.lowercase()]
        if (name != null && name.contains(keyword, ignoreCase = true)) return true
        val fallback = (cost as? ExchangeCost.Point)?.let { PointTypeNames[it.type] }
        return fallback != null && fallback.contains(keyword, ignoreCase = true)
    }
    return entry.costs.any { matches(it.toRechargeItem(), it) } || matches(entry.award, null)
}

/**
 * TabRow 下方的搜索框：输入框 + 展开时从右侧滑出的取消动作，与防御卡合集、查黑系统同款。
 *
 * `expanded` 只决定取消按钮出不出现，不喂给 [InputField]：它拿到 true 会主动 requestFocus，
 * 页面从上层返回时会自己把键盘弹出来。
 */
@Composable
private fun ExchangeSearchField(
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
                // InputField 的 onSearch 带当前文本参数，本页不需要，收起键盘即可。
                onSearch = { onSearch() },
                expanded = false,
                // 点击输入框获得焦点时由 InputField 回调 true，取消按钮随之滑出。
                onExpandedChange = onExpandedChange,
                label = "搜索当前版块的道具名称",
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
 * 一页的网格：首项是绑定说明卡，之后是分节标题与兑换条目。
 *
 * 手机竖屏每条一个网格单元、标题占整行（保持原体验）；手机横屏与宽屏把
 * 「标题 + 它那一档的条目」折叠成分块（[foldExchangeBlocks]）——条目按原始
 * 宽度 [EntryCardNaturalWidth] 居中排，标题横线收成与条目块同宽，不横跨整行。
 */
@Composable
private fun ExchangeGrid(
    items: List<ExchangeGridItem>,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
    keyword: String,
    wide: Boolean,
    gridState: LazyGridState,
    padding: PaddingValues,
    onItemClick: (RechargeItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 居中块的可用宽度：标题与条目共用一个上限，超出一行时条目自动换行。
        val usableWidth = (maxWidth - GridSpacing * 2).coerceAtLeast(EntryCardNaturalWidth)
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 1 else PortraitColumns),
            state = gridState,
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，下拉才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = GridSpacing,
                end = GridSpacing,
                // 顶栏到首张卡只留一小段：下拉刷新指示器展开时自带高度，再垫一层 12dp 会显得空。
                top = padding.calculateTopPadding() + 4.dp,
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
                    colors = warningCardColors(),
                )
            }
            if (items.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyExchangeState(keyword = keyword)
                }
            }
            if (wide) {
                foldExchangeBlocks(items).forEach { block ->
                    when (block) {
                        is ExchangeWideBlock.Section -> item(
                            key = block.key,
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // 搜索命中的版块出现 / 消失时与条目块同步过渡。
                                    .animateItem(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                LineSectionTitle(
                                    text = ExchangeTabTitles[block.tab].orEmpty(),
                                    modifier = Modifier.width(
                                        naturalRowWidth(
                                            count = block.groupSize,
                                            cardWidth = EntryCardNaturalWidth,
                                            spacing = GridSpacing,
                                            availableWidth = usableWidth,
                                        ),
                                    ),
                                    verticalPadding = SectionTitleVerticalPadding,
                                )
                            }
                        }

                        is ExchangeWideBlock.Entries -> item(
                            key = block.key,
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // 卡片在 FlowRow 里不能逐个 animateItem，整块一起做增删与换位过渡。
                                    .animateItem(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                // FlowRow 不固定宽度、由父列居中：条目宽度 dp→px 取整后
                                // 会比「自然宽度」多出零点几像素，按自然宽度卡死会把最后
                                // 一条挤到下一行。不设宽时换行判断基于整行可用宽度。
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(
                                        space = GridSpacing,
                                        alignment = Alignment.CenterHorizontally,
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(GridSpacing),
                                ) {
                                    block.entries.forEach { entry ->
                                        ExchangeEntryCard(
                                            entry = entry,
                                            itemsById = itemsById,
                                            itemNames = itemNames,
                                            onItemClick = onItemClick,
                                            modifier = Modifier.width(EntryCardNaturalWidth),
                                            // 定宽后一行放不下「时间 + 次数」，竖排两行。
                                            stackedHeader = true,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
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
                                itemNames = itemNames,
                                onItemClick = onItemClick,
                                // 搜索过滤时条目的增删与换位带过渡。
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 当前版块没有可展示条目时的占位：搜索时说明是关键词没有命中。 */
@Composable
private fun EmptyExchangeState(keyword: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (keyword.isEmpty()) EmptyTabTips else "没有包含「$keyword」的兑换项",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 一条兑换项：上边写截止时间与兑换次数，下边一行是「需求 + 需求 = 奖励」。
 *
 * 截止时间与次数都用 [SmallTitle]：它本来就是分节小标题的字号，信息层级比卡片正文高，
 * 又与页面其它小标题同一套字号，读起来不突兀。
 *
 * 窄屏卡片铺满整行，两段文案左右分列（时间在左、次数在右）；宽屏按原始宽度
 * [EntryCardNaturalWidth] 定宽后一行放不下两段，[stackedHeader] 传 true 改成
 * 竖排两行：截止时间在上，可兑换次数在下。
 *
 * 仪表盘的本期道具弹层也直接复用这张卡（施肥按肥料筛、欢乐假期按兑换货币筛），
 * 弹层在宽屏下同样按原始宽度折行、竖排标题行。
 *
 * [modifier] 竖屏网格单元里传 animateItem（筛选条目的增删与换位过渡），
 * 宽屏折叠块里按原始宽度定宽（`width(EntryCardNaturalWidth)`）；
 * [colors] 留给弹层传弹层内容卡底色，兑换清单页本身用默认卡底色。
 */
@Composable
internal fun ExchangeEntryCard(
    entry: ExchangeEntry,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
    onItemClick: (RechargeItem) -> Unit,
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.defaultColors(),
    stackedHeader: Boolean = false,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = EntryCardCornerRadius,
        insideMargin = EntryCardInsideMargin,
        colors = colors,
    ) {
        if (stackedHeader) {
            // 宽屏定宽卡片：两段文案并排放不下，竖排两行，截止时间在上。
            Column(modifier = Modifier.fillMaxWidth()) {
                SmallTitle(
                    text = "截止时间：${rechargeDateTimeText(entry.endEpochSecond)}",
                    insideMargin = PaddingValues(0.dp),
                )
                SmallTitle(
                    text = "可兑换 ${entry.count} 次",
                    insideMargin = PaddingValues(0.dp),
                )
            }
        } else {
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
                        displayName = exchangeItemName(item, cost, itemsById, itemNames),
                        modifier = Modifier.weight(1f),
                        onClick = { onItemClick(item) },
                    )
                }
            }
            ExchangeSign("=")
            ExchangeItemTile(
                item = entry.award,
                displayName = exchangeItemName(entry.award, null, itemsById, itemNames),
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
 * 兑换流程里的一张道具卡：图在上、数量在下，卡片按 [RewardCardAspectRatio] 随可用宽度缩放。
 *
 * 配色跟语义走：绑定道具用WarningCard那套淡粉底 + 亮红字，不绑定的用 [accentCardColors]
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
    val colors = if (item.bound) warningCardColors() else accentCardColors()
    AppTooltipBox(
        text = displayName,
        state = tooltipState,
        // weight 交给外层 Box：里面的卡片要按分配到的宽度定尺寸。
        modifier = modifier,
    ) {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(RewardCardAspectRatio),
            cornerRadius = RewardCardCornerRadius,
            insideMargin = RewardCardInsideMargin,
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
        modifier = modifier.aspectRatio(RewardCardAspectRatio),
        cornerRadius = RewardCardCornerRadius,
        insideMargin = RewardCardInsideMargin,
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
 * 长按提示里的文案：道具名 + 等级 / 有效期的括号；
 * 名称先查道具表，查不到再用活动配置里的名称补丁，都没有时货币退回币种名、道具退回道具 id。
 */
private fun exchangeItemName(
    item: RechargeItem,
    cost: ExchangeCost?,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
): String {
    val fallback = (cost as? ExchangeCost.Point)?.let { PointTypeNames[it.type] } ?: item.itemId
    val name = itemsById[item.itemId.lowercase()]?.name
        ?: itemNames[item.itemId.lowercase()]
        ?: fallback
    return name + item.nameSuffix.orEmpty()
}
