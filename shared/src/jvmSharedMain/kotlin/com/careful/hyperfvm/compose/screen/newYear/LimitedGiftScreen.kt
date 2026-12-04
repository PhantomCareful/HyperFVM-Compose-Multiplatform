package com.careful.hyperfvm.compose.screen.newYear

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.errataCardColors
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.newYear.LimitedGiftTier
import com.careful.hyperfvm.compose.data.newYear.NewYearRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearState
import com.careful.hyperfvm.compose.data.newYear.tipsText
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.screen.holidayDeals.BoundTips
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.rememberLazyListStates
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/**
 * 三个大档位的 Tab 文案：按累计消费区间叫 100W / 200W / 300W。
 *
 * 配置里只有 `award id` 1~3 与 `totalwave=3`，没有现成名称；
 * 档位多于三个时（配置换了写法）多出来的按「第 N 波」兜底。
 */
private val WaveTitles = listOf("100W", "200W", "300W")

/** 手势说明：与假期特惠的各二级页一致。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "获取限时送礼配置失败，请检查网络后重试。"

/** 顶栏下方 TabRow 的左右留白与上下留白，与食神谱合集、兑换清单一致。 */
private val TabSideInset = 12.dp
private val TabRowVerticalPadding = 6.dp

/**
 * 「X年活动 · 限时送礼」页（游戏内叫百万消费）：累计消费点券的 3 个大档位。
 *
 * 数据来自配置 `new_year.xml` 的 `<limit_reward>`（见 [NewYearRepository]）。
 * 三个大档位各占一个 Tab（100W / 200W / 300W），Tab 下每小档一个
 * 「累计消费XXXX点券」的分节标题与这一档的道具卡。
 *
 * 道具有绑定也有不绑定，卡片按绑定与否上色（红底 = 绑定），页首单独放一张配色说明。
 * 某些小档有 5 件甚至 6 件道具（同名道具的男款 / 女款各算一件），手机竖屏也是
 * 一行排完不换行；手机横屏、平板与桌面按道具图的原始尺寸排成居中的换行块。
 *
 * 有有效期的道具（`time` 不是 -1）在长按提示的名称后面补「（XX天）」，
 * 与假期特惠共用同一套 [com.careful.hyperfvm.compose.data.rechargeActivity.nameSuffix]。
 *
 * 刷新不在这页：内容直达目录每次进入都会核对一次配置，这里进入时内存里通常
 * 已有数据就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun LimitedGiftScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(NewYearRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var error by remember { mutableStateOf<String?>(null) }
    // 失败页的「重新加载」要跳过磁盘缓存重新下载；首次进入则走 load 的缓存优先路径。
    var reloadToken by remember { mutableIntStateOf(0) }
    var retryRequested by remember { mutableStateOf(false) }

    // 目录页刷新成功后，正在显示的这页也跟着换数据。
    LaunchedEffect(Unit) {
        NewYearRepository.state.collect { ready ->
            if (ready != null) {
                state = ready
                error = null
            }
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = state?.config?.limitedGift != null
        if (!hasData) loading = true
        val result = if (retryRequested) {
            NewYearRepository.refresh(env)
        } else {
            NewYearRepository.load(env)
        }
        when (result) {
            is NewYearState.Ready -> {
                state = result
                error = null
            }

            is NewYearState.Failed -> if (!hasData) error = result.message
        }
        loading = false
        retryRequested = false
    }

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    val gift = state?.config?.limitedGift
    val waves = gift?.waves.orEmpty()
    // Pager 至少要有一页：数据还没到（或整块缺失）时用占位 1 页，拿到数据后页数跟着变。
    val pageCount = waves.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })
    // 每个大档位各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val listStates = rememberLazyListStates(pageCount)
    val wide = isWideGridLayout()
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            retryRequested = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "限时送礼",
        subtitle = PageSubtitle,
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 三页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = {
            if (waves.isNotEmpty()) {
                WaveTabRow(
                    tabs = waves.mapIndexed { index, _ ->
                        WaveTitles.getOrNull(index) ?: "第${index + 1}波"
                    },
                    selectedIndex = pagerState.targetPage.coerceIn(0, waves.lastIndex),
                    // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                    onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                gift != null && waves.isNotEmpty() -> HorizontalPager(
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
                    val wave = waves.getOrNull(page)
                    if (wave != null) {
                        val sections = remember(wave) { waveSections(wave.id, wave.tiers) }
                        NewYearRewardList(
                            sections = sections,
                            itemsById = itemsById,
                            listState = listStates[page],
                            padding = padding,
                            wide = wide,
                            // 有绑定也有不绑定：卡片按绑定与否上色。
                            emphasized = true,
                            onItemClick = { item ->
                                detailItem = item
                                showDetail = true
                            },
                            header = {
                                Column(verticalArrangement = Arrangement.spacedBy(NewYearSpacing)) {
                                    TipsCard(
                                        tips = gift.tipsText,
                                        outerPadding = PaddingValues(0.dp),
                                    )
                                    // 配色说明单独一张，与活动时间分开：绑定与否是看图的规矩。
                                    // 配色用勘误提醒那套：这张卡本身就在说「什么样子是绑定」，
                                    // 与绑定卡同色最好认。
                                    TipsCard(
                                        tips = BoundTips,
                                        outerPadding = PaddingValues(0.dp),
                                        colors = errataCardColors(),
                                    )
                                }
                            },
                        )
                    }
                }

                loading -> NewYearLoadingState(padding, "正在获取限时送礼配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = error.orEmpty()
                        .ifEmpty { if (gift != null) "配置里没有限时送礼的档位" else DefaultErrorTips },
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

/** 一个小档位一个分节：标题写「累计消费[needConsume]点券」，与配置原值一致。 */
private fun waveSections(
    waveId: Int,
    tiers: List<LimitedGiftTier>,
): List<NewYearSection> = tiers.map { tier ->
    NewYearSection(
        key = "wave/$waveId/tier/${tier.id}",
        title = "累计消费${tier.needConsume}点券",
        items = tier.items,
    )
}

/**
 * 三个大档位的分段选择器：挂在 `ScreenScaffold` 的 `bottomContent` 槽位，
 * 与食神谱合集、兑换清单同一套写法——属于顶栏的一部分，跟着顶栏一起折叠、
 * 处于顶栏的模糊区域内。
 */
@Composable
private fun WaveTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val settings = LocalAppSettings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TabSideInset, vertical = TabRowVerticalPadding),
    ) {
        // 主题风格切换时 TabRow 跟顶栏一起淡入淡出，不要瞬间换形。
        Crossfade(
            targetState = settings.isGlassStyle,
            animationSpec = tween(ThemeStyleFadeMillis),
            label = "limitedGiftTabRowStyle",
        ) { glassStyle ->
            if (glassStyle) {
                // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏（GlassTabRow 读顶栏上下文）。
                GlassTabRow(
                    tabs = tabs,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdrop = LocalBlurBackdrop.current,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在它自己的子组合里。
                val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface。
                val colors = TabRowDefaults.tabRowColors(
                    backgroundColor = if (blurAvailable) {
                        Color.Transparent
                    } else {
                        MiuixTheme.colorScheme.surface
                    },
                )
                TabRow(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = onSelect,
                    colors = colors,
                )
            }
        }
    }
}
