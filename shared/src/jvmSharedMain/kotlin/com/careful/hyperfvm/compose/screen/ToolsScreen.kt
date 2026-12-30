package com.careful.hyperfvm.compose.screen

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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.bubbleCardColors
import com.careful.hyperfvm.compose.component.itemQuery.ItemQuerySheet
import com.careful.hyperfvm.compose.data.holidayDeals.HolidayDealsPreferences
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRefresher
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.image.DataImageCollections
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.newYear.LunarZodiac
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeTimeText
import com.careful.hyperfvm.compose.data.startup.MainEntryGate
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalRenderWarmup
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImageEntryCard
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImageEntryDialogs
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.rememberDataImageEntryState
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.LocalMainTabPage
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 大卡共用的摘要：与其他大卡保持一致的刷新说明。 */
private const val EncyclopediaSummary = "跟随主界面刷新操作同步进行内容更新"

/** 「内容直达」版块的摘要。 */
private const val ToolsSummary = "方便方便非常方便"

// —— 排序用的稳定 id：改名会让用户存过的顺序失效 ——

private const val CardDeals = "holidayDeals"
private const val CardHonor = "honorHall"
private const val CardEncyclopedia = "encyclopedia"
private const val CardDataImages = "dataImages"
private const val CardTotalPay = "totalPay"
private const val CardNewYear = "newYear"
private const val CardTools = "tools"

/** 大卡的默认顺序；存过顺序的以存过的为准，新增的接在末尾（「内容直达」版块排在最后）。 */
private val DefaultCardOrder = listOf(
    CardDataImages,
    CardDeals,
    CardHonor,
    CardNewYear,
    CardEncyclopedia,
    CardTotalPay,
    CardTools,
)

/** 大卡里的一个入口气泡：点击后进入 [route] 对应的二级页。 */
private data class BubbleEntry(
    val title: String,
    val route: Route,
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
 * 「内容直达」一级页：所有内容入口的总览，共七张大卡。
 *
 * -「假期特惠」：周氪 / 单笔特惠 / 兑换清单，数据来自同一份 `rechargeActivity.xml`；
 * -「荣誉殿堂」：六个游戏内榜单，打开 App 进入仪表盘时主界面在后台核对并预取
 *   （按换榜时间判定，本期还没刷过才联网）；
 * -「游戏小百科」：VIP / 食神谱 / 武器宝石 / 套装 / 翅膀 / 成就徽章 / 项链和戒指 / 婚礼 / 概率公示
 *   九类合集（VIP 读官方配置包的 `activity_award.xml`），条目与预览图在数据包安装时已准备好，进页无需联网；
 * -「数据图合集」：下载 / 删除 / 更新检查都收在这张卡上，下面的气泡按分类拆开
 *   （米鼠的图再拆氪金活动类与游戏资料类两组），每个气泡进一张只负责浏览的三级页；
 * -「圈钱专区」：累计充值、日氪、商城抢购、积分商城、欢乐扭蛋的奖励清单与累计好礼六个入口；
 *   累计充值读配置包里的 `pay_award.xml`，日氪读同一份包里的 `rechargeActivity.xml`
 *   （`<daily_pay>`），商城抢购读同一份包里的 `limit_shop.xml`（只展示当前日期段），
 *   积分商城读同一份包里的 `scoreshop.xml`，
 *   奖励清单与累计好礼读同一份包里的 `active_egg.xml`；
 * -「X年活动」：年度声望奖励、幸运转转（幸运转转 / 豪华转转）、幸运转转·兑换商店与百万消费；
 *   声望奖励与百万消费来自 `new_year.xml`、兑换商店来自 `animals_card.xml`，都在这份配置包里；
 *   幸运转转来自明文 `dog_card.xml`；
 *   标题里的 X 是按农历算的生肖（如「马年活动」），春节之后自动换成下一年；
 * -「内容直达」：今日运势、试衣间、资源储备计算器、强卡成功率计算器与分解兑换计算器。
 *
 * 七组入口各收在一张大卡里：头部是 [BasicComponent]（荣誉殿堂带摘要与刷新按钮，
 * 游戏小百科等带固定摘要），下面的入口排成一排按文字宽度自适应的气泡（[BubbleTag]，
 * FlowRow 自动换行），形态比整行的设置项更轻，视线不会和标题抢。
 * 七张大卡支持长按拖动排序（reorderable 库），顺序按 id 存在本地，
 * 默认顺序是数据图合集 / 假期特惠 / 荣誉殿堂 / X年活动 / 游戏小百科 / 圈钱专区 / 内容直达，
 * 新增卡片按默认顺序接在末尾。
 *
 * 顶栏左上角是查黑系统入口，
 * 右上角是道具查询入口（弹出 [ItemQuerySheet]）。
 *
 * 「数据图合集」与「荣誉殿堂」保留独立数据源更新：前者管下载，版本检查与更新红点
 * 随主界面启动就开始核对；后者按换榜时间在后台预取榜单；其余功能的配置刷新统一交给主界面——主界面刷新会下载
 * 配置包并让各功能重新解析，本页与三级页只读内存里的那份数据，不各自探测服务器。
 * 本页因此没有「更新于 …」摘要，也不因核对锁住气泡。
 *
 * 收到新游戏数据后的数据索引重建期间（见 [DataIndexBuilding]）：除「内容直达」（实用工具）、
 * 查黑系统（顶栏左上角）、「荣誉殿堂」与「数据图合集」外，其余版块的入口暂停使用
 * （按压反馈照旧，点击无响应），构建完成后自动恢复；右上角道具查询按钮一并禁用。
 *
 * 所有子页都从入口本身出发（顶栏查黑按钮、各大气泡各自挂着「一镜到底」的源）：
 * 设置里选「一镜到底」时从被点入口的轮廓展开，其余两档源静默跳过、继承全局转场。
 */
@Composable
fun ToolsScreen(outerPadding: PaddingValues) {
    val navigator = LocalNavigator.current
    val env = LocalAppEnv.current
    // 预热舞台在启动遮挡层下方重复组合本页：跳过网络请求，只预热界面本身。
    val renderWarmup = LocalRenderWarmup.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    // 模糊带与按钮浮起按列表真实位置现算：宽屏没有大标题、带由「内容压住顶栏」
    // 开关驱动，必须绕开 miuix 在回滚手势结束时清零的 contentOffset。
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )

    // 道具查询弹层：入口在顶栏右上角的搜索按钮。
    var showItemQuery by remember { mutableStateOf(false) }

    // 数据索引重建期间：除实用工具、查黑系统、荣誉殿堂、数据图合集外的版块暂停使用。
    // 只订阅「有没有在重建」的布尔值，避免每次进度发布都让整页重组。
    val indexBuildState = DataIndexBuilding.state.collectAsState()
    val indexBuilding by remember { derivedStateOf { indexBuildState.value != null } }

    // 数据图合集大卡的状态（云端清单 / 下载进度 / 确认弹窗）提到页面层：
    // 列表项滚出屏幕被回收时，弹窗与检查结果不能跟着丢。
    val dataImageState = rememberDataImageEntryState(env, autoCheck = !renderWarmup)

    // 荣誉殿堂：打开 App 进入仪表盘时主界面就开始后台核对并预取（见 MainShellContent 与
    // HonorRankRefresher），这里订阅共享刷新状态展示摘要与刷新圈；
    // 本进程还没刷新过时 updatedAt 回退读本地缓存，首帧不闪。
    val honorState by HonorRankRefresher.state.collectAsState()
    val cachedHonorUpdatedAt = remember(env) { HonorRankRepository.lastUpdatedAt(env) }
    val honorRefreshing = honorState.refreshing
    val honorFailed = honorState.failed
    val honorProgress = honorState.progress
    val honorUpdatedAt = honorState.updatedAtEpochSecond.takeIf { it > 0L } ?: cachedHonorUpdatedAt

    // 大卡标题按农历生肖算（「马年活动」），春节之后自动换成下一年。
    val newYearTitle = "${LunarZodiac.current()}年活动"

    // 兜底：进程里还没被主界面的启动核对触发时，进页也补一次自动核对；
    // 协调器在已有刷新任务或本期已刷过时直接返回，不会重复请求。
    LaunchedEffect(Unit) {
        if (renderWarmup) return@LaunchedEffect
        MainEntryGate.awaitOpen()
        HonorRankRefresher.ensureFresh(env)
    }

    val honorSummary = when {
        honorRefreshing -> honorProgress?.let { "正在获取数据（${it.index + 1}/${it.total}）" } ?: FetchingSummary
        honorFailed && honorUpdatedAt > 0L -> FetchFailedKeepSummary
        honorFailed -> FetchFailedSummary
        honorUpdatedAt > 0L -> "更新于 ${rechargeTimeText(honorUpdatedAt)}"
        else -> FetchingSummary
    }

    val requestHonorRefresh: () -> Unit = {
        if (!honorRefreshing) HonorRankRefresher.refresh(env)
    }

    // 排序偏好：七张大卡只存 id，代码新增的卡片按默认顺序接在末尾。
    val preferences = remember(env) { HolidayDealsPreferences(env) }
    var cardOrder by remember { mutableStateOf(mergeOrder(preferences.readCardOrder(), DefaultCardOrder)) }

    // 每组气泡的条目与目标页面；数据换新交给主界面，气泡随点随进。
    val rechargeBubbles = listOf(
        BubbleEntry(title = "周氪", route = Route.WeeklyRecharge),
        BubbleEntry(title = "单笔特惠", route = Route.SingleRecharge),
        BubbleEntry(title = "兑换清单", route = Route.ExchangeList),
    )
    val honorBubbles = HonorRankKind.entries.map { kind ->
        BubbleEntry(title = kind.title, route = Route.HonorRank(kind.id))
    }
    val encyclopediaBubbles = listOf(
        BubbleEntry(title = "VIP", route = Route.Vip),
        BubbleEntry(title = "食神谱", route = Route.CookeryIndex),
        BubbleEntry(title = "武器宝石", route = Route.WeaponGemIndex),
        BubbleEntry(title = "套装", route = Route.ClothingCollection),
        BubbleEntry(title = "翅膀", route = Route.WingCollection),
        BubbleEntry(title = "成就徽章", route = Route.BadgeCollection),
        BubbleEntry(title = "项链和戒指", route = Route.NecklaceRingCollection),
        BubbleEntry(title = "婚礼", route = Route.Wedding),
        BubbleEntry(title = "概率公示", route = Route.OddsDisclosure),
    )
    // 数据图合集：入口按分类拆开（米鼠的图再分氪金活动类 / 游戏资料类），
    // 下载与删除都留在大卡上，气泡只负责进各自的浏览页。
    val dataImageBubbles = DataImageCollections.map { collection ->
        BubbleEntry(
            title = collection.title,
            route = Route.DataImageCategory(collection.category.id, collection.group),
        )
    }
    // 累计充值：欢乐扭蛋的奖励清单 / 累计好礼读配置包里的 active_egg.xml；
    // 日氪读同一份 rechargeActivity.xml 的 daily_pay，商城抢购读 limit_shop.xml
    // （只展示当前日期段），积分商城读 scoreshop.xml，都只做导航入口。
    val totalPayBubbles = listOf(
        BubbleEntry(title = "累计充值", route = Route.TotalPay),
        BubbleEntry(title = "日氪", route = Route.DailyRecharge),
        BubbleEntry(title = "商城抢购", route = Route.LimitShop),
        BubbleEntry(title = "积分商城", route = Route.ScoreShop),
        BubbleEntry(title = "欢乐扭蛋·奖励清单", route = Route.LuckyEggRewards),
        BubbleEntry(title = "欢乐扭蛋·累计好礼", route = Route.LuckyEggAwards),
    )
    // 年活动：声望 / 百万消费 / 兑换商店读同一份配置包（new_year.xml / animals_card.xml），
    // 幸运转转读明文 dog_card.xml。
    val newYearBubbles = listOf(
        BubbleEntry(title = "声望奖励", route = Route.PopularityReward),
        BubbleEntry(title = "幸运转转", route = Route.LuckyDraw),
        BubbleEntry(title = "幸运转转·兑换商店", route = Route.ExchangeShop),
        BubbleEntry(title = "百万消费", route = Route.LimitedGift),
    )
    // 「实用工具」版块下的五个气泡：今日运势、试衣间、资源储备计算器、强卡成功率计算器与分解兑换计算器。
    val toolsBubbles = listOf(
        BubbleEntry(title = "今日运势", route = Route.TodayLucky),
        BubbleEntry(title = "试衣间", route = Route.DressUp),
        BubbleEntry(title = "资源储备计算器", route = Route.ResourceCalculator),
        BubbleEntry(title = "强卡成功率计算器", route = Route.CardOddsCalculator),
        BubbleEntry(title = "分解兑换计算器", route = Route.DecomposeCalculatorIndex),
    )

    // 大卡拖拽：用 reorderable，把命中的 key 换到新位置。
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
        outerPadding = outerPadding,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
        // 左上角是查黑系统入口。
        navigationIcon = {
            AppTopBarIconButton(
                onClick = { navigator.push(Route.FraudList) },
                // 顶栏圆钮：起点取半个 44dp 钮的半径。
                modifier = Modifier.navExpansionSource(Route.FraudList, cornerRadius = 22.dp),
            ) {
                AppTopBarIcon(
                    base = AppIcons.Blocklist,
                    glass = AppIcons.GlassBlocklist,
                    contentDescription = "查黑系统",
                )
            }
        },
        actions = {
            // 右上角是道具查询入口：点击弹出道具查询弹层。
            // 重建数据索引期间道具表本身在重新解析，按钮一并禁用。
            AppTopBarIconButton(
                onClick = { showItemQuery = true },
                enabled = !indexBuilding,
            ) {
                AppTopBarIcon(
                    base = AppIcons.Search,
                    glass = AppIcons.GlassSearch,
                    contentDescription = "道具查询",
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
                bottom = padding.calculateBottomPadding() + 12.dp,
            ),
        ) {
            // 七张大卡按用户的排序展示：整卡长按可拖动换位，松手后顺序落盘。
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
                            bubbles = rechargeBubbles,
                            clickEnabled = !indexBuilding,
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
                            clickEnabled = !indexBuilding,
                        )

                        CardDataImages -> DataImageEntryCard(
                            modifier = cardModifier,
                            state = dataImageState,
                            bubbles = { BubbleFlowRow(bubbles = dataImageBubbles) },
                        )

                        CardTotalPay -> TotalPayCard(
                            modifier = cardModifier,
                            bubbles = totalPayBubbles,
                            clickEnabled = !indexBuilding,
                        )

                        CardNewYear -> NewYearCard(
                            modifier = cardModifier,
                            title = newYearTitle,
                            bubbles = newYearBubbles,
                            clickEnabled = !indexBuilding,
                        )

                        CardTools -> ToolsCard(
                            modifier = cardModifier,
                            bubbles = toolsBubbles,
                        )
                    }
                }
            }
        }

        // 弹窗必须挂在 Scaffold 的内容里：miuix 的弹层宿主由 Scaffold 提供。
        DataImageEntryDialogs(state = dataImageState)
    }

    // 道具查询弹层与仪表盘的弹层同层：声明在页面 Scaffold 之外、主界面 Scaffold 之内，
    // 并临时清掉 LocalMainTabPage，让它既盖住底栏，又随主界面一起被压栈的二级页盖住。
    CompositionLocalProvider(LocalMainTabPage provides false) {
        ItemQuerySheet(
            show = showItemQuery,
            onDismissRequest = { showItemQuery = false },
        )
    }
}

/** 「假期特惠」大卡：标题 + 三个入口气泡；配置刷新统一由主界面带动。 */
@Composable
private fun DealsCard(
    modifier: Modifier,
    bubbles: List<BubbleEntry>,
    clickEnabled: Boolean,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "假期特惠",
            summary = EncyclopediaSummary,
        )
        BubbleFlowRow(bubbles = bubbles, clickEnabled = clickEnabled)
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
    clickEnabled: Boolean,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(title = "游戏小百科", summary = EncyclopediaSummary)
        BubbleFlowRow(bubbles = bubbles, clickEnabled = clickEnabled)
    }
}

/**
 * 「圈钱专区」大卡：累计充值、日氪、商城抢购、积分商城与欢乐扭蛋奖励清单、累计好礼六个入口。
 *
 * 大卡标题把「圈钱」换成两个 💸（钱飞走），只有这一处是展示口径；代码与注释里仍称「圈钱专区」。
 */
@Composable
private fun TotalPayCard(
    modifier: Modifier,
    bubbles: List<BubbleEntry>,
    clickEnabled: Boolean,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "💸💸专区",
            summary = EncyclopediaSummary,
        )
        BubbleFlowRow(bubbles = bubbles, clickEnabled = clickEnabled)
    }
}

/**
 * 「X年活动」大卡：年度声望奖励、幸运转转、幸运转转·兑换商店与百万消费四个入口，标题按农历生肖自动换。
 *
 * 标题由页面层算好传进来：
 * 同一帧里各张大卡只能用同一个年份，不该各自算各自的。
 */
@Composable
private fun NewYearCard(
    modifier: Modifier,
    title: String,
    bubbles: List<BubbleEntry>,
    clickEnabled: Boolean,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = title,
            summary = EncyclopediaSummary,
        )
        BubbleFlowRow(bubbles = bubbles, clickEnabled = clickEnabled)
    }
}

/** 「实用工具」大卡：今日运势 / 试衣间 / 资源储备计算器 / 强卡成功率计算器 / 分解兑换计算器五个气泡。 */
@Composable
private fun ToolsCard(
    modifier: Modifier,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "实用工具",
            summary = ToolsSummary,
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
                imageVector = AppIcons.Refresh,
                contentDescription = "刷新",
                tint = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
    }
}

/**
 * 大卡里的入口气泡行：按文字宽度排列，一行放不下自动换行。
 *
 * [clickEnabled] 为 false 时只保留按压反馈、吞掉跳转动作（数据索引重建期间锁定用）。
 */
@Composable
private fun BubbleFlowRow(
    bubbles: List<BubbleEntry>,
    clickEnabled: Boolean = true,
) {
    val navigator = LocalNavigator.current
    FlowRow(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        bubbles.forEach { bubble ->
            BubbleTag(
                title = bubble.title,
                route = bubble.route,
                onClick = { if (clickEnabled) navigator.push(bubble.route) },
            )
        }
    }
}

/**
 * 目录卡里的入口气泡：按文字宽度包住标题，[FlowRow] 里一行放多个、放不下自动换行。
 *
 * 用气泡Card（[bubbleCardColors]）加 12dp 圆角，
 * 比整行的入口轻一档，把大卡的视觉重心留给顶部的标题与摘要。
 * 没有右侧箭头，可点性靠 Sink 按压反馈传达。
 */
@Composable
private fun BubbleTag(
    title: String,
    route: Route,
    onClick: () -> Unit,
) {
    val colors = bubbleCardColors()
    // 桌面端（Skiko）下，气泡与大卡各自起一层超椭圆离屏层，两层嵌套时部分气泡的文字会被
    // 再叠一遍（花屏）。气泡回退到 miuix 在运行时着色器不可用时的普通圆角分支；
    // 大卡与手机 / PAD 上的气泡仍保留超椭圆轮廓。
    if (isDesktopPlatform) {
        CompositionLocalProvider(LocalSquircleEnabled provides false) {
            BubbleCard(title = title, route = route, onClick = onClick, colors = colors)
        }
    } else {
        BubbleCard(title = title, route = route, onClick = onClick, colors = colors)
    }
}

@Composable
private fun BubbleCard(
    title: String,
    route: Route,
    onClick: () -> Unit,
    colors: CardColors,
) {
    AppCard(
        onClick = onClick,
        // 一镜到底的源挂在气泡自身：圆角取气泡的 12dp，底色取气泡卡底色，
        // 展开的起点轮廓与颜色都贴合被点的气泡。
        modifier = Modifier.navExpansionSource(
            route = route,
            cornerRadius = 12.dp,
            containerColor = colors.color,
        ),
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
