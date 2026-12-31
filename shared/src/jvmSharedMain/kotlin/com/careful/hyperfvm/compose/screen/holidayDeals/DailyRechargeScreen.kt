package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.dashboard.DashboardTimeGrid
import com.careful.hyperfvm.compose.data.dashboard.DashboardTimeLine
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.DailyPayActivity
import com.careful.hyperfvm.compose.data.rechargeActivity.ExchangeEntry
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityState
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.newYear.NewYearDetailSheet
import com.careful.hyperfvm.compose.screen.newYear.NewYearLoadingState
import com.careful.hyperfvm.compose.screen.newYear.NewYearRewardList
import com.careful.hyperfvm.compose.screen.newYear.NewYearSpacing
import com.careful.hyperfvm.compose.screen.newYear.dailyPaySections
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.flow.collect
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import java.time.LocalDate

/** 手势说明：与假期特惠的各二级页一致。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DailyErrorTips = "获取日氪配置失败，请检查网络后重试。"

/**
 * 日氪相关兑换的货币取自这几档的道具：日氪道具在 3000 / 5000 / 10000 档出现，
 * 金钥匙只在 10000 档。拿档位里的道具去对兑换清单里的消耗，不把活动名写死。
 */
private val DailyPayCurrencyTiers = setOf(3000, 5000, 10000)

/**
 * 「圈钱专区 · 日氪」页：每天按当日累计充值领取的 5 档奖励。
 *
 * 数据来自配置包 `rechargeActivity.xml` 的 `<daily_pay>`（见 [RechargeActivityRepository]）：
 * 节日期间挑落在今天的那一期，其余日子用 0/0 的默认期；每档一个「累计充值N点券」
 * 的分节标题，标题下是这一档的全部道具。道具卡沿用声望奖励页的排法，
 * 点击叠开道具详情、长按看名称。
 *
 * 页首是活动期那两张开始 / 结束日期卡（从仪表盘弹层搬过来）；页面底部是只属于日氪的
 * 兑换清单：像施肥弹层那样筛出消耗日氪道具或金钥匙的兑换项，按兑换清单内的顺序
 * （截止时间从早到晚）排，筛不到时整块不显示。默认期没有起止日期，日期卡不显示。
 *
 * 刷新不在这页：配置换新由主界面刷新带动，这里进入时内存里通常已有数据就直接渲染；
 * 进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun DailyRechargeScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )

    // 内存里已有这份配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var activity by remember { mutableStateOf(RechargeActivityRepository.cached()?.config?.dailyPay) }
    // 兑换清单与名称补丁同属这份配置：底部的「兑换清单」小节按当前档位道具筛条目。
    var exchanges by remember {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.exchanges.orEmpty())
    }
    var itemNames by remember {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.itemNames.orEmpty())
    }
    var loading by remember { mutableStateOf(activity == null) }
    var error by remember { mutableStateOf<String?>(null) }
    // 失败页的「重新加载」要跳过磁盘缓存重新探测；首次进入则走 load 的缓存优先路径。
    var reloadToken by remember { mutableIntStateOf(0) }
    var retryRequested by remember { mutableStateOf(false) }

    // 三个充值页来自同一次下载：任一页刷新成功后，这里也跟着换成同一份新数据。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            val picked = ready?.config?.dailyPay
            if (picked != null) {
                activity = picked
                error = null
            }
            ready?.config?.exchanges?.let { exchanges = it }
            ready?.config?.itemNames?.let { itemNames = it }
        }
    }

    // 停留在页面上跨过切换点时，仓库按新时间重挑期次（含零点换日）。
    RechargePeriodSwitchEffect()

    LaunchedEffect(reloadToken) {
        val hasData = activity != null
        if (!hasData) loading = true
        val result = if (retryRequested) {
            RechargeActivityRepository.reload(env)
        } else {
            RechargeActivityRepository.load(env)
        }
        when (result) {
            is RechargeActivityState.Ready -> {
                val picked = result.config.dailyPay
                exchanges = result.config.exchanges
                itemNames = result.config.itemNames
                when {
                    picked != null -> {
                        activity = picked
                        error = null
                    }

                    hasData -> toaster.show(RefreshFailedTips)
                    // 配置里没有 daily_pay：当失败态处理，文案与其他充值页的缺配置提示一致。
                    else -> error = DailyErrorTips
                }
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

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    // 数据包缺失时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    val sections = remember(activity) { activity?.let { dailyPaySections(it.tiers) }.orEmpty() }
    val wide = isWideGridLayout()

    // 日氪相关兑换：货币是当前日氪档位里的道具（日氪道具在 3000/5000/10000 档，
    // 金钥匙只在 10000 档）。按兑换清单内的顺序（截止时间从早到晚）排，与清单页一致。
    val currencyIds = remember(activity) {
        activity?.tiers.orEmpty()
            .filter { it.rechargePoint in DailyPayCurrencyTiers }
            .flatMap { tier -> tier.items.map { it.itemId } }
            .toSet()
    }
    val dailyPayExchanges = remember(exchanges, currencyIds) {
        if (currencyIds.isEmpty()) {
            emptyList()
        } else {
            exchanges
                .filter { entry -> entry.costs.any { it.itemId in currencyIds } }
                .sortedBy { it.endEpochSecond }
        }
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
        title = "日氪数据",
        subtitle = PageSubtitle,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            val current = activity
            val start = current?.startDate
            val end = current?.endDate
            when {
                current != null -> NewYearRewardList(
                    sections = sections,
                    itemsById = itemsById,
                    listState = listState,
                    padding = padding,
                    wide = wide,
                    // 日氪档位全是绑定道具，卡片统一用常规底色。
                    emphasized = false,
                    onItemClick = { item ->
                        detailItem = item
                        showDetail = true
                    },
                    header = if (start != null && end != null) {
                        { DailyPayTimeHeader(start = start, end = end) }
                    } else {
                        null
                    },
                    // 兑换清单小节放在五档奖励的下方：只列消耗日氪道具 / 金钥匙的条目，
                    // 和施肥弹层一样，筛不到相关兑换时整块不显示。
                    footer = if (dailyPayExchanges.isEmpty()) {
                        null
                    } else {
                        {
                            DailyPayExchangeSection(
                                exchanges = dailyPayExchanges,
                                itemsById = itemsById,
                                itemNames = itemNames,
                                wide = wide,
                                onItemClick = { item ->
                                    detailItem = item
                                    showDetail = true
                                },
                            )
                        }
                    },
                )

                loading -> NewYearLoadingState(padding, "正在获取日氪配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = error.orEmpty().ifEmpty { DailyErrorTips },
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

/**
 * 日氪页底部的「兑换清单」小节：与施肥弹层同款——[SmallTitle] 做分节标题，
 * 下面铺消耗日氪道具 / 金钥匙的兑换项，顺序就是兑换清单页的顺序。
 * 标题用 [SmallTitle]：水平补 16dp（加上列表外层的 12dp 页边距共 28dp），
 * 与设置页等页面的分节小标题一致。
 *
 * 宽屏下兑换卡按原始宽度 [EntryCardNaturalWidth] 折行、整行居中，标题行竖排两行；
 * 手机竖屏一行一条。标题自带的下边距（8dp）就是它与第一张卡的间距，
 * 不再叠加列间距；卡片之间仍按 [NewYearSpacing] 排。
 */
@Composable
private fun DailyPayExchangeSection(
    exchanges: List<ExchangeEntry>,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
    wide: Boolean,
    onItemClick: (RechargeItem) -> Unit,
) {
    Column {
        // 列表外层已垫 12dp 页边距，这里补 16dp：标题距屏幕 28dp、卡片 12dp，
        // 与设置页等页面的 SmallTitle 一致（标题相对卡片再缩 16dp）。
        SmallTitle(
            text = "兑换清单",
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        )
        if (wide) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    space = NewYearSpacing,
                    alignment = Alignment.CenterHorizontally,
                ),
                verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
            ) {
                exchanges.forEach { entry ->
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
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(NewYearSpacing)) {
                exchanges.forEach { entry ->
                    ExchangeEntryCard(
                        entry = entry,
                        itemsById = itemsById,
                        itemNames = itemNames,
                        onItemClick = onItemClick,
                    )
                }
            }
        }
    }
}

/**
 * 页首：开始 / 结束时间的两张日期卡，与仪表盘弹层同一套样式。
 * 默认期没有起止日期，这时整块由调用方省略。
 */
@Composable
private fun DailyPayTimeHeader(start: LocalDate, end: LocalDate) {
    DashboardTimeGrid(
        times = listOf(
            DashboardTimeLine("开始时间", start.toString()),
            DashboardTimeLine("结束时间", end.toString()),
        ),
        // 列表自带项间距，这里不再补底边距。
        bottomPadding = 0.dp,
    )
}
