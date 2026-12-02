package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.importantCardColors
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeRefreshResult
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeTimeText
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.ui.AppCard
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 衣橱两张卡片的摘要，与原来数据中心里的写法一致。 */
private const val ClothingSummary = "查看全部套装的预览图、体力与续费价格"
private const val WingSummary = "查看全部翅膀的预览图、体力与续费价格"

/** 刷新中的摘要文案；首帧没有缓存时也显示它。 */
private const val FetchingSummary = "正在获取数据，请稍候"

/** 刷新失败且手里一份数据都没有时的摘要。 */
private const val FetchFailedSummary = "获取失败，请稍后重试"

/** 刷新失败但手里还有上次的数据时的摘要。 */
private const val FetchFailedKeepSummary = "获取失败，当前为上次获取的数据"

/**
 * 内容直达的目录页（仪表盘入口原叫「假期特惠」）：三组入口。
 *
 * -「假期特惠」：周氪数据 / 单笔特惠 / 兑换清单，数据来自同一份 `rechargeActivity.xml`；
 * -「荣誉殿堂」：五个游戏内榜单，由本页预取（按换榜时间判定，今天 08:00 后首次进入才全量刷新）；
 * -「衣橱」：套装合集 / 翅膀合集，条目与预览图在数据包安装时已经准备好。
 *
 * 假期特惠与荣誉殿堂各收在一张大卡里：头部是带摘要与刷新按钮的 [BasicComponent]，
 * 视觉重心；下面的入口排成一排按文字宽度自适应的气泡（[BubbleTag]，FlowRow 自动换行），
 * 形态比整行的设置项更轻，视线不会和标题抢。
 * 假期特惠每次进入仍核对一次版本——配置只在每周四维护时更新，仓库先发一次
 * HEAD 探测 `Last-Modified`，没换包就原地结束，不必重新下载 1.6 MB、更不必解密。
 * 摘要因此显示的是配置包在服务器上的更新时间（「更新于 …」），比本地取到时间更能说明新旧。
 * 荣誉殿堂不探测：上次成功刷新落在今天 08:00 之后就一个请求都不发，手动刷新才全量重抓。
 *
 * 核对期间假期特惠的入口不可点击：此时手里的数据可能正要被替换，进去看到的是上一期内容；
 * 荣誉殿堂的气泡刷新期间照常可点，三级页读的是已装回内存的上次数据。
 * 三个充值子页面不再各自刷新，只从 [RechargeActivityRepository.state] 读同一份数据；
 * 五个榜单页只读 [HonorRankRepository] 预取好的结果，进入时直接有数据。
 *
 * 三个充值页与五个榜单页都不再挂「一镜到底」的源：它们会继承设置里的「转场样式」；
 * 衣橱两张卡仍是一镜到底的起点。
 */
@Composable
fun HolidayDealsScreen(onBack: () -> Unit) {
    val navigator = LocalNavigator.current
    val env = LocalAppEnv.current
    val scrollBehavior = MiuixScrollBehavior()
    val scope = rememberCoroutineScope()

    // 内存里已有这份配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var config by remember { mutableStateOf(RechargeActivityRepository.cached()?.config) }
    // 进页就刷新：首帧直接写「正在获取数据」，不要先闪一下旧时间再变成刷新中。
    var refreshing by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }

    // 荣誉殿堂：本期（今天 08:00 后）还没成功刷过才转刷新圈；刷过就直接用缓存，首帧不闪。
    var honorRefreshing by remember { mutableStateOf(!HonorRankRepository.isFreshToday(env)) }
    var honorFailed by remember { mutableStateOf(false) }
    var honorUpdatedAt by remember { mutableStateOf(HonorRankRepository.lastUpdatedAt(env)) }
    // 首装需要五个榜全量抓取，摘要显示「第几个榜」让用户知道没卡死。
    var honorProgress by remember { mutableStateOf<HonorRankRepository.BatchProgress?>(null) }

    // 三个子页面读同一份 state：任意一处刷新成功后，这里也跟着换成同一份新数据。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            ready?.config?.let { config = it }
        }
    }

    suspend fun refreshNow() {
        refreshing = true
        when (val result = RechargeActivityRepository.refresh(env)) {
            is RechargeRefreshResult.Updated -> {
                config = result.state.config
                failed = false
            }

            is RechargeRefreshResult.Unchanged -> {
                config = result.state.config
                failed = false
            }

            is RechargeRefreshResult.Failed -> {
                failed = true
                result.fallback?.let { config = it.config }
            }
        }
        refreshing = false
    }

    suspend fun refreshHonorNow(force: Boolean) {
        // 本期已成功刷过且不是手动刷新：数据是最新的，一个请求都不发，状态也不动。
        if (!force && HonorRankRepository.isFreshToday(env)) return
        honorRefreshing = true
        try {
            // 五个榜都只刷新本页的摘要：具体哪个榜抓失败了记下来，有旧数据的继续用。
            val result = HonorRankRepository.refreshAll(env, force = force) { honorProgress = it }
            honorFailed = result.failedKinds.isNotEmpty()
            honorUpdatedAt = result.updatedAtEpochSecond
        } finally {
            honorProgress = null
            honorRefreshing = false
        }
    }

    // 进页各核对一次：配置看服务器换没换包；榜单看今天 08:00 后有没有成功刷过。
    LaunchedEffect(Unit) {
        refreshNow()
    }
    LaunchedEffect(Unit) {
        refreshHonorNow(force = false)
    }

    val updatedAt = config?.updatedAtEpochSecond?.takeIf { it > 0L }
    val summary = when {
        refreshing -> FetchingSummary
        failed && updatedAt != null -> FetchFailedKeepSummary
        failed -> FetchFailedSummary
        updatedAt != null -> "更新于 ${rechargeTimeText(updatedAt)}"
        else -> FetchingSummary
    }
    val honorSummary = when {
        honorRefreshing -> honorProgress?.let { "正在获取数据（${it.index + 1}/${it.total}）" } ?: FetchingSummary
        honorFailed && honorUpdatedAt > 0L -> FetchFailedKeepSummary
        honorFailed -> FetchFailedSummary
        honorUpdatedAt > 0L -> "更新于 ${rechargeTimeText(honorUpdatedAt)}"
        else -> FetchingSummary
    }

    val requestRefresh: () -> Unit = {
        if (!refreshing) scope.launch { refreshNow() }
    }
    val requestHonorRefresh: () -> Unit = {
        if (!honorRefreshing) scope.launch { refreshHonorNow(force = true) }
    }

    ScreenScaffold(
        title = "内容直达",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
    ) { padding ->
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item(key = "holidayDeals") {
                AboutContentCard {
                    BasicComponent(
                        title = "假期特惠",
                        summary = summary,
                        endActions = {
                            IconButton(
                                onClick = requestRefresh,
                                enabled = !refreshing,
                            ) {
                                if (refreshing) {
                                    InfiniteProgressIndicator(
                                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                                    )
                                } else {
                                    Icon(
                                        imageVector = MiuixIcons.Refresh,
                                        contentDescription = "刷新",
                                        tint = MiuixTheme.colorScheme.onBackgroundVariant,
                                    )
                                }
                            }
                        },
                    )
                    FlowRow(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // 配置核对期间不放行：此时手里的数据可能正要被替换成上一期。
                        BubbleTag(title = "周氪数据", enabled = !refreshing) {
                            navigator.push(Route.WeeklyRecharge)
                        }
                        BubbleTag(title = "单笔特惠", enabled = !refreshing) {
                            navigator.push(Route.SingleRecharge)
                        }
                        BubbleTag(title = "兑换清单", enabled = !refreshing) {
                            navigator.push(Route.ExchangeList)
                        }
                    }
                }
            }

            item(key = "honorHall") {
                AboutContentCard {
                    BasicComponent(
                        title = "荣誉殿堂",
                        summary = honorSummary,
                        endActions = {
                            IconButton(
                                onClick = requestHonorRefresh,
                                enabled = !honorRefreshing,
                            ) {
                                if (honorRefreshing) {
                                    InfiniteProgressIndicator(
                                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                                    )
                                } else {
                                    Icon(
                                        imageVector = MiuixIcons.Refresh,
                                        contentDescription = "刷新",
                                        tint = MiuixTheme.colorScheme.onBackgroundVariant,
                                    )
                                }
                            }
                        },
                    )
                    FlowRow(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // 刷新期间照常可点：三级页读的是已装回内存的上次数据。
                        HonorRankKind.entries.forEach { kind ->
                            BubbleTag(title = kind.title) {
                                navigator.push(Route.HonorRank(kind.id))
                            }
                        }
                    }
                }
            }

            item(key = "wardrobeTitle") {
                SmallTitle("衣橱")
            }
            item(key = "clothing") {
                DirectEntryCard(
                    route = Route.ClothingCollection,
                    title = "套装合集",
                    summary = ClothingSummary,
                    onClick = { navigator.push(Route.ClothingCollection) },
                )
            }
            item(key = "wing") {
                DirectEntryCard(
                    route = Route.WingCollection,
                    title = "翅膀合集",
                    summary = WingSummary,
                    onClick = { navigator.push(Route.WingCollection) },
                )
            }
        }
    }
}

/**
 * 目录里的一张入口卡：标题 + 一行摘要，右侧箭头。
 *
 * 整张卡同时是「一镜到底」转场的起点；[summary] 为空时不占行，卡面只剩标题。
 */
@Composable
private fun DirectEntryCard(
    route: Route,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    AboutContentCard(modifier = Modifier.navExpansionSource(route)) {
        ArrowPreference(
            title = title,
            summary = summary.ifEmpty { null },
            onClick = onClick,
        )
    }
}

/**
 * 目录卡里的入口气泡：按文字宽度包住标题，[FlowRow] 里一行放多个、放不下自动换行。
 *
 * 用 [importantCardColors]（与 [TipsCard] 同款 Important 配色）加 12dp 圆角，
 * 比整行的 [ArrowPreference] 轻一档，把大卡的视觉重心留给顶部的标题与摘要。
 * 没有右侧箭头，可点性靠 Sink 按压反馈传达；[enabled] 为 false 时连反馈也不给。
 */
@Composable
private fun BubbleTag(
    title: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = importantCardColors()
    AppCard(
        onClick = if (enabled) onClick else null,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        cornerRadius = 12.dp,
        colors = colors,
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            color = colors.contentColor,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}
