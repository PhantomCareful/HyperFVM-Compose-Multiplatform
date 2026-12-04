package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.dashboard.DashboardTimeGrid
import com.careful.hyperfvm.compose.data.dashboard.DashboardTimeLine
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.DailyPayActivity
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityState
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.newYear.NewYearDetailSheet
import com.careful.hyperfvm.compose.screen.newYear.NewYearLoadingState
import com.careful.hyperfvm.compose.screen.newYear.NewYearRewardList
import com.careful.hyperfvm.compose.screen.newYear.dailyPaySections
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.flow.collect
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import java.time.LocalDate

/** 手势说明：与假期特惠的各二级页一致。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DailyErrorTips = "获取日氪配置失败，请检查网络后重试。"

/**
 * 「钱花不完就看这里 · 日氪」页：每天按当日累计充值领取的 5 档奖励。
 *
 * 数据来自配置包 `rechargeActivity.xml` 的 `<daily_pay>`（见 [RechargeActivityRepository]）：
 * 节日期间挑落在今天的那一期，其余日子用 0/0 的默认期；每档一个「累计充值N点券」
 * 的分节标题，标题下是这一档的全部道具。道具卡沿用声望奖励页的排法，
 * 点击叠开道具详情、长按看名称。
 *
 * 页首是活动期那两张开始 / 结束日期卡（从仪表盘弹层搬过来）；兑换清单入口收在
 * 五档奖励的下方。默认期没有起止日期，日期卡不显示。
 *
 * 刷新不在这页：配置换新由主界面刷新带动，这里进入时内存里通常已有数据就直接渲染；
 * 进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun DailyRechargeScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )

    // 内存里已有这份配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var activity by remember { mutableStateOf(RechargeActivityRepository.cached()?.config?.dailyPay) }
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
        }
    }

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
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    val sections = remember(activity) { activity?.let { dailyPaySections(it.tiers) }.orEmpty() }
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
                    // 兑换清单入口放在五档奖励的下方，与弹层原来的底部按钮同一动作。
                    footer = {
                        AppDialogButton(
                            text = "兑换清单",
                            onClick = { navigator.push(Route.ExchangeList) },
                            modifier = Modifier.fillMaxWidth(),
                            role = AppDialogButtonRole.Primary,
                        )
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
