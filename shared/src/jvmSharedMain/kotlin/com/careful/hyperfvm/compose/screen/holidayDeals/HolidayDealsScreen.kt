package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.importantCardColors
import com.careful.hyperfvm.compose.data.holidayDeals.HolidayDealsPreferences
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.image.DataImageCollections
import com.careful.hyperfvm.compose.data.newYear.ExchangeShopRepository
import com.careful.hyperfvm.compose.data.newYear.LunarZodiac
import com.careful.hyperfvm.compose.data.newYear.NewYearRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearState
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeRefreshResult
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeTimeText
import com.careful.hyperfvm.compose.data.totalPay.TotalPayRepository
import com.careful.hyperfvm.compose.data.totalPay.TotalPayState
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImageEntryCard
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImageEntryDialogs
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.rememberDataImageEntryState
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Blocklist
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.icon.glass.Blocklist as GlassBlocklist
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 「游戏小百科」大卡的摘要：收录资料的类别往后还会继续扩充。 */
private const val EncyclopediaSummary = "此版块的数据通过App配套数据包或跟随App本体进行更新，无需您手动刷新"

// —— 排序用的稳定 id：改名会让用户存过的顺序失效 ——

private const val CardDeals = "holidayDeals"
private const val CardHonor = "honorHall"
private const val CardEncyclopedia = "encyclopedia"
private const val CardDataImages = "dataImages"
private const val CardTotalPay = "totalPay"
private const val CardNewYear = "newYear"

/** 大卡的默认顺序；存过顺序的以存过的为准，新增的接在末尾。 */
private val DefaultCardOrder =
    listOf(CardDeals, CardHonor, CardEncyclopedia, CardDataImages, CardTotalPay, CardNewYear)

/** 大卡里的一个入口气泡。 */
private data class BubbleEntry(
    val title: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** 存过的顺序在前、代码里新增的 id 接末尾，已删掉的 id 过滤掉。 */
private fun mergeOrder(saved: List<String>, defaults: List<String>): List<String> {
    val kept = saved.filter { it in defaults }.distinct()
    return kept + defaults.filterNot { it in kept }
}

/** 把 [from] 处的 id 挪到 [to] 处，供拖拽交换后重排。 */
private fun List<String>.move(from: Int, to: Int): List<String> =
    toMutableList().apply { add(to, removeAt(from)) }

/** 刷新中的摘要文案；首帧没有缓存时也显示它。 */
private const val FetchingSummary = "正在获取数据，请稍候"

/** 刷新失败且手里一份数据都没有时的摘要。 */
private const val FetchFailedSummary = "获取失败，请稍后重试"

/** 刷新失败但手里还有上次的数据时的摘要。 */
private const val FetchFailedKeepSummary = "获取失败，当前为上次获取的数据"

/**
 * 内容直达的目录页（仪表盘入口原叫「假期特惠」）：六组入口。
 *
 * -「假期特惠」：周氪数据 / 单笔特惠 / 兑换清单，数据来自同一份 `rechargeActivity.xml`；
 * -「荣誉殿堂」：五个游戏内榜单，由本页预取（按换榜时间判定，最近一个 08:00 后首次进入才全量刷新）；
 * -「游戏小百科」：食神谱 / 概率公示 / 套装 / 翅膀 / 成就徽章 / 项链和戒指六类合集
 *   （食神谱与概率公示从数据中心的「特色功能」搬来），条目与预览图在数据包安装时已准备好，
 *   进页无需联网；
 * -「数据图合集」：下载 / 删除 / 更新检查都收在这张卡上，下面的气泡按分类拆开
 *   （米鼠的图再拆氪金活动类与游戏资料类两组），每个气泡进一张只负责浏览的三级页；
 * -「钱花不完就看这里」：累计充值，数据来自游戏配置 `pay_award.xml`，
 *   档位封面取自官方 SWF 动画，有新鲜缓存（3 小时内）就原地不联网；
 * -「X年活动」：年度声望奖励、限时送礼（百万消费）与幸运转转兑换商店，前者数据来自游戏配置 `new_year.xml`，
 *   兑换商店来自 `animals_card.xml`；标题里的 X 是按农历算的生肖（如「马年活动」），春节之后自动换成下一年。
 *
 * 六组入口各收在一张大卡里：头部是带摘要的 [BasicComponent]（除游戏小百科外都带
 * 右侧按钮），视觉重心；下面的入口排成一排按文字宽度自适应的气泡
 * （[BubbleTag]，FlowRow 自动换行），形态比整行的设置项更轻，视线不会和标题抢。
 * 六张大卡支持长按拖动排序（reorderable 库），顺序按 id 存在本地，
 * 新增卡片按默认顺序接在末尾。
 * 假期特惠每次进入仍核对一次版本——配置只在每周四维护时更新，仓库先发一次
 * HEAD 探测 `Last-Modified`，没换包就原地结束，不必重新下载 1.6 MB、更不必解密。
 * 摘要因此显示的是配置包在服务器上的更新时间（「更新于 …」），比本地取到时间更能说明新旧。
 * 荣誉殿堂不探测：上次成功刷新落在本期（最近一个 08:00）之后就一个请求都不发，手动刷新才全量重抓。
 *
 * 核对期间假期特惠的入口不可点击：此时手里的数据可能正要被替换，进去看到的是上一期内容；
 * 荣誉殿堂的气泡刷新期间照常可点，三级页读的是已装回内存的上次数据。
 * 三个充值子页面不再各自刷新，只从 [RechargeActivityRepository.state] 读同一份数据；
 * 五个榜单页只读 [HonorRankRepository] 预取好的结果，进入时直接有数据。
 *
 * 内容直达目录里的所有子页（三个充值页、五个榜单、六个合集、年活动的三个页面）都不挂
 * 「一镜到底」的源：它们会继承设置里的「转场样式」。
 *
 * 查黑系统入口从数据中心的「特色功能」搬到本页顶栏右侧：数据中心整页改成内嵌网页后，
 * 这扇本地页面只在本页留一个入口。
 */
@Composable
fun HolidayDealsScreen(onBack: () -> Unit) {
    val navigator = LocalNavigator.current
    val env = LocalAppEnv.current
    val scrollBehavior = MiuixScrollBehavior()
    val scope = rememberCoroutineScope()

    // 数据图合集大卡的状态（云端清单 / 下载进度 / 确认弹窗）提到页面层：
    // 列表项滚出屏幕被回收时，弹窗与检查结果不能跟着丢。
    val dataImageState = rememberDataImageEntryState(env)

    // 内存里已有这份配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var config by remember { mutableStateOf(RechargeActivityRepository.cached()?.config) }
    // 进页就刷新：首帧直接写「正在获取数据」，不要先闪一下旧时间再变成刷新中。
    var refreshing by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }

    // 荣誉殿堂：本期（最近一个 08:00 后，08:00 之前算前一天那一期）还没成功刷过才转刷新圈；
    // 刷过就直接用缓存，首帧不闪。
    var honorRefreshing by remember { mutableStateOf(!HonorRankRepository.isFreshThisPeriod(env)) }
    var honorFailed by remember { mutableStateOf(false) }
    var honorUpdatedAt by remember { mutableStateOf(HonorRankRepository.lastUpdatedAt(env)) }
    // 首装需要五个榜全量抓取，摘要显示「第几个榜」让用户知道没卡死。
    var honorProgress by remember { mutableStateOf<HonorRankRepository.BatchProgress?>(null) }

    // 累计充值：配置只有 25 KB，有新鲜缓存（3 小时内）就原地不联网；
    // 首帧没有缓存时才转圈等第一次下载。
    var totalPayState by remember { mutableStateOf(TotalPayRepository.cached()) }
    var totalPayRefreshing by remember { mutableStateOf(totalPayState == null) }
    var totalPayFailed by remember { mutableStateOf(false) }

    // 年活动（声望奖励 / 限时送礼 / 兑换商店）：与累充同一套缓存策略，有新鲜缓存（3 小时内）就不联网。
    // 兑换商店是另一份配置（animals_card.xml），但入口同在这一张大卡上、刷新按钮也共用一个。
    var newYearState by remember { mutableStateOf(NewYearRepository.cached()) }
    var newYearRefreshing by remember { mutableStateOf(newYearState == null) }
    var newYearFailed by remember { mutableStateOf(false) }
    // 大卡标题按农历生肖算（「马年活动」），春节之后自动换成下一年。
    val newYearTitle = "${LunarZodiac.current()}年活动"

    // 三个子页面读同一份 state：任意一处刷新成功后，这里也跟着换成同一份新数据。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            ready?.config?.let { config = it }
        }
    }

    // 累计充值同理：二级页手动刷新出新配置后，返回本页时摘要也跟着换新。
    LaunchedEffect(Unit) {
        TotalPayRepository.state.collect { ready ->
            if (ready != null) {
                totalPayState = ready
                totalPayFailed = false
            }
        }
    }

    // 年活动同理：三个子页与目录页共读这一份配置。
    LaunchedEffect(Unit) {
        NewYearRepository.state.collect { ready ->
            if (ready != null) {
                newYearState = ready
                newYearFailed = false
            }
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
        if (!force && HonorRankRepository.isFreshThisPeriod(env)) return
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

    suspend fun loadTotalPayNow() {
        when (val result = TotalPayRepository.load(env)) {
            is TotalPayState.Ready -> {
                totalPayState = result
                totalPayFailed = false
            }

            is TotalPayState.Failed -> totalPayFailed = true
        }
        totalPayRefreshing = false
    }

    suspend fun refreshTotalPayNow() {
        totalPayRefreshing = true
        when (val result = TotalPayRepository.refresh(env)) {
            is TotalPayState.Ready -> {
                totalPayState = result
                totalPayFailed = false
            }

            is TotalPayState.Failed -> totalPayFailed = true
        }
        totalPayRefreshing = false
    }

    suspend fun loadNewYearNow() {
        when (val result = NewYearRepository.load(env)) {
            is NewYearState.Ready -> {
                newYearState = result
                newYearFailed = false
            }

            is NewYearState.Failed -> newYearFailed = true
        }
        // 兑换商店是另一份配置：失败不影响年活动大卡的摘要，商店页会自己显示失败态。
        ExchangeShopRepository.load(env)
        newYearRefreshing = false
    }

    suspend fun refreshNewYearNow() {
        newYearRefreshing = true
        when (val result = NewYearRepository.refresh(env)) {
            is NewYearState.Ready -> {
                newYearState = result
                newYearFailed = false
            }

            is NewYearState.Failed -> newYearFailed = true
        }
        ExchangeShopRepository.refresh(env)
        newYearRefreshing = false
    }

    // 进页各核对一次：配置看服务器换没换包；榜单看本期（最近一个 08:00）后有没有成功刷过。
    LaunchedEffect(Unit) {
        refreshNow()
    }
    LaunchedEffect(Unit) {
        refreshHonorNow(force = false)
    }
    LaunchedEffect(Unit) {
        loadTotalPayNow()
    }
    LaunchedEffect(Unit) {
        loadNewYearNow()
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
    val totalPayUpdatedAt = totalPayState?.config?.updatedAtEpochSecond?.takeIf { it > 0L }
    val totalPaySummary = when {
        totalPayRefreshing -> FetchingSummary
        totalPayFailed && totalPayUpdatedAt != null -> FetchFailedKeepSummary
        totalPayFailed -> FetchFailedSummary
        totalPayUpdatedAt != null -> "更新于 ${rechargeTimeText(totalPayUpdatedAt)}"
        else -> FetchingSummary
    }
    val newYearUpdatedAt = newYearState?.config?.updatedAtEpochSecond?.takeIf { it > 0L }
    val newYearSummary = when {
        newYearRefreshing -> FetchingSummary
        newYearFailed && newYearUpdatedAt != null -> FetchFailedKeepSummary
        newYearFailed -> FetchFailedSummary
        newYearUpdatedAt != null -> "更新于 ${rechargeTimeText(newYearUpdatedAt)}"
        else -> FetchingSummary
    }

    val requestRefresh: () -> Unit = {
        if (!refreshing) scope.launch { refreshNow() }
    }
    val requestHonorRefresh: () -> Unit = {
        if (!honorRefreshing) scope.launch { refreshHonorNow(force = true) }
    }
    val requestTotalPayRefresh: () -> Unit = {
        if (!totalPayRefreshing) scope.launch { refreshTotalPayNow() }
    }
    val requestNewYearRefresh: () -> Unit = {
        if (!newYearRefreshing) scope.launch { refreshNewYearNow() }
    }

    // 排序偏好：六张大卡只存 id，代码新增的卡片按默认顺序接在末尾。
    val preferences = remember(env) { HolidayDealsPreferences(env) }
    var cardOrder by remember { mutableStateOf(mergeOrder(preferences.readCardOrder(), DefaultCardOrder)) }

    // 每组气泡的条目与点击行为；假期特惠的 enabled 跟着配置核对状态走。
    val rechargeBubbles = listOf(
        BubbleEntry(title = "周氪数据", enabled = !refreshing) {
            navigator.push(Route.WeeklyRecharge)
        },
        BubbleEntry(title = "单笔特惠", enabled = !refreshing) {
            navigator.push(Route.SingleRecharge)
        },
        BubbleEntry(title = "兑换清单", enabled = !refreshing) {
            navigator.push(Route.ExchangeList)
        },
    )
    val honorBubbles = HonorRankKind.entries.map { kind ->
        BubbleEntry(title = kind.title) {
            navigator.push(Route.HonorRank(kind.id))
        }
    }
    val encyclopediaBubbles = listOf(
        BubbleEntry(title = "食神谱") {
            navigator.push(Route.CookeryIndex)
        },
        BubbleEntry(title = "概率公示") {
            navigator.push(Route.OddsDisclosure)
        },
        BubbleEntry(title = "套装") {
            navigator.push(Route.ClothingCollection)
        },
        BubbleEntry(title = "翅膀") {
            navigator.push(Route.WingCollection)
        },
        BubbleEntry(title = "成就徽章") {
            navigator.push(Route.BadgeCollection)
        },
        BubbleEntry(title = "项链和戒指") {
            navigator.push(Route.NecklaceRingCollection)
        },
    )
    // 数据图合集：入口按分类拆开（米鼠的图再分氪金活动类 / 游戏资料类），
    // 下载与删除都留在大卡上，气泡只负责进各自的浏览页。
    val dataImageBubbles = DataImageCollections.map { collection ->
        BubbleEntry(title = collection.title) {
            navigator.push(Route.DataImageCategory(collection.category.id, collection.group))
        }
    }
    // 累计充值：配置核对期间不可点，避免进去看到的是上一份数据。
    val totalPayBubbles = listOf(
        BubbleEntry(title = "累计充值", enabled = !totalPayRefreshing) {
            navigator.push(Route.TotalPay)
        },
    )
    // 年活动：三个子页共读两份配置（声望 / 限时送礼看 new_year.xml，兑换商店看 animals_card.xml），
    // 核对期间同样不可点。
    val newYearBubbles = listOf(
        BubbleEntry(title = "声望奖励", enabled = !newYearRefreshing) {
            navigator.push(Route.PopularityReward)
        },
        BubbleEntry(title = "幸运转转兑换商店", enabled = !newYearRefreshing) {
            navigator.push(Route.ExchangeShop)
        },
        BubbleEntry(title = "限时送礼", enabled = !newYearRefreshing) {
            navigator.push(Route.LimitedGift)
        },
    )

    // 大卡拖拽：与数据中心同一套 reorderable，把命中的 key 换到新位置。
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val reorderableState = rememberReorderableLazyListState(listState) { from, to ->
        val fromIndex = (from.key as? String)?.let(cardOrder::indexOf) ?: -1
        val toIndex = (to.key as? String)?.let(cardOrder::indexOf) ?: -1
        if (fromIndex >= 0 && toIndex >= 0 && fromIndex != toIndex) {
            cardOrder = cardOrder.move(fromIndex, toIndex)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    ScreenScaffold(
        title = "内容直达",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        actions = {
            AppTopBarIconButton(
                onClick = { navigator.push(Route.FraudList) },
                // 顶栏圆钮：起点取半个 44dp 钮的半径，与公告页的账号按钮同款。
                modifier = Modifier.navExpansionSource(Route.FraudList, cornerRadius = 22.dp),
            ) {
                AppTopBarIcon(
                    base = MiuixIcons.Blocklist,
                    glass = MiuixIcons.Glass.GlassBlocklist,
                    contentDescription = "查黑系统",
                )
            }
        },
    ) { padding ->
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            // 六张大卡按用户的排序展示：整卡长按可拖动换位，松手后顺序落盘。
            items(items = cardOrder, key = { it }) { cardId ->
                ReorderableItem(state = reorderableState, key = cardId) { _ ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val cardModifier = Modifier.longPressDraggableHandle(
                        onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                        onDragStopped = { preferences.saveCardOrder(cardOrder) },
                        interactionSource = interactionSource,
                    )
                    when (cardId) {
                        CardDeals -> DealsCard(
                            modifier = cardModifier,
                            summary = summary,
                            refreshing = refreshing,
                            onRefresh = requestRefresh,
                            bubbles = rechargeBubbles,
                        )

                        CardHonor -> HonorCard(
                            modifier = cardModifier,
                            summary = honorSummary,
                            refreshing = honorRefreshing,
                            onRefresh = requestHonorRefresh,
                            bubbles = honorBubbles,
                        )

                        CardEncyclopedia -> EncyclopediaCard(
                            modifier = cardModifier,
                            bubbles = encyclopediaBubbles,
                        )

                        CardDataImages -> DataImageEntryCard(
                            modifier = cardModifier,
                            state = dataImageState,
                            bubbles = { BubbleFlowRow(bubbles = dataImageBubbles) },
                        )

                        CardTotalPay -> TotalPayCard(
                            modifier = cardModifier,
                            summary = totalPaySummary,
                            refreshing = totalPayRefreshing,
                            onRefresh = requestTotalPayRefresh,
                            bubbles = totalPayBubbles,
                        )

                        CardNewYear -> NewYearCard(
                            modifier = cardModifier,
                            title = newYearTitle,
                            summary = newYearSummary,
                            refreshing = newYearRefreshing,
                            onRefresh = requestNewYearRefresh,
                            bubbles = newYearBubbles,
                        )
                    }
                }
            }
        }

        // 弹窗必须挂在 Scaffold 的内容里：miuix 的弹层宿主由 Scaffold 提供。
        DataImageEntryDialogs(state = dataImageState)
    }
}

/** 「假期特惠」大卡：标题 + 摘要 + 刷新按钮，下面是三个入口气泡。 */
@Composable
private fun DealsCard(
    modifier: Modifier,
    summary: String,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "假期特惠",
            summary = summary,
            endActions = { RefreshAction(refreshing = refreshing, onClick = onRefresh) },
        )
        BubbleFlowRow(bubbles = bubbles)
    }
}

/** 「荣誉殿堂」大卡：气泡刷新期间照常可点，三级页读的是已装回内存的上次数据。 */
@Composable
private fun HonorCard(
    modifier: Modifier,
    summary: String,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "荣誉殿堂",
            summary = summary,
            endActions = { RefreshAction(refreshing = refreshing, onClick = onRefresh) },
        )
        BubbleFlowRow(bubbles = bubbles)
    }
}

/** 「游戏小百科」大卡：数据随数据包就绪，没有刷新按钮。 */
@Composable
private fun EncyclopediaCard(
    modifier: Modifier,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(title = "游戏小百科", summary = EncyclopediaSummary)
        BubbleFlowRow(bubbles = bubbles)
    }
}

/** 「钱花不完就看这里」大卡：24 档累计充值奖励的入口，摘要跟着配置核对状态走。 */
@Composable
private fun TotalPayCard(
    modifier: Modifier,
    summary: String,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "钱花不完就看这里",
            summary = summary,
            endActions = { RefreshAction(refreshing = refreshing, onClick = onRefresh) },
        )
        BubbleFlowRow(bubbles = bubbles)
    }
}

/**
 * 「X年活动」大卡：年度声望奖励、幸运转转兑换商店与限时送礼三个入口，标题按农历生肖自动换。
 *
 * 标题由页面层算好传进来：
 * 同一帧里六张大卡只能用同一个年份，不该各自算各自的。
 */
@Composable
private fun NewYearCard(
    modifier: Modifier,
    title: String,
    summary: String,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = title,
            summary = summary,
            endActions = { RefreshAction(refreshing = refreshing, onClick = onRefresh) },
        )
        BubbleFlowRow(bubbles = bubbles)
    }
}

/** 大卡右上角的刷新按钮：刷新中转圈，平时是刷新图标。 */
@Composable
private fun RefreshAction(refreshing: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = !refreshing) {
        if (refreshing) {
            InfiniteProgressIndicator(color = MiuixTheme.colorScheme.onBackgroundVariant)
        } else {
            Icon(
                imageVector = MiuixIcons.Refresh,
                contentDescription = "刷新",
                tint = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
    }
}

/** 大卡里的入口气泡行：按文字宽度排列，一行放不下自动换行。 */
@Composable
private fun BubbleFlowRow(bubbles: List<BubbleEntry>) {
    FlowRow(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        bubbles.forEach { bubble ->
            BubbleTag(title = bubble.title, enabled = bubble.enabled, onClick = bubble.onClick)
        }
    }
}

/**
 * 目录卡里的入口气泡：按文字宽度包住标题，[FlowRow] 里一行放多个、放不下自动换行。
 *
 * 用 [importantCardColors]（与 [TipsCard] 同款 Important 配色）加 12dp 圆角，
 * 比整行的入口轻一档，把大卡的视觉重心留给顶部的标题与摘要。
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
