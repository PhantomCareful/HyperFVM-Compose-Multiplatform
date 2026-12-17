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
import androidx.compose.runtime.CompositionLocalProvider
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
import com.careful.hyperfvm.compose.component.card.bubbleCardColors
import com.careful.hyperfvm.compose.data.holidayDeals.HolidayDealsPreferences
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.image.DataImageCollections
import com.careful.hyperfvm.compose.data.newYear.LunarZodiac
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeTimeText
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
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
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Blocklist
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.icon.glass.Blocklist as GlassBlocklist
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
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
    listOf(CardDataImages, CardDeals, CardHonor, CardNewYear, CardEncyclopedia, CardTotalPay)

/** 大卡里的一个入口气泡。 */
private data class BubbleEntry(
    val title: String,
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
 * -「假期特惠」：周氪 / 单笔特惠 / 兑换清单，数据来自同一份 `rechargeActivity.xml`；
 * -「荣誉殿堂」：六个游戏内榜单，由本页预取（按换榜时间判定，最近一个 08:00 后首次进入才全量刷新）；
 * -「游戏小百科」：VIP / 食神谱 / 套装 / 翅膀 / 成就徽章 / 项链和戒指 / 婚礼 / 概率公示
 *   八类合集（食神谱与概率公示从数据中心的「特色功能」搬来，VIP 读官方配置包的
 *   `activity_award.xml`），条目与预览图在数据包安装时已准备好，进页无需联网；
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
 *   标题里的 X 是按农历算的生肖（如「马年活动」），春节之后自动换成下一年。
 *
 * 六组入口各收在一张大卡里：头部是 [BasicComponent]（荣誉殿堂带摘要与刷新按钮，
 * 游戏小百科带固定摘要），下面的入口排成一排按文字宽度自适应的气泡（[BubbleTag]，
 * FlowRow 自动换行），形态比整行的设置项更轻，视线不会和标题抢。
 * 六张大卡支持长按拖动排序（reorderable 库），顺序按 id 存在本地，
 * 默认顺序是数据图合集 / 假期特惠 / 荣誉殿堂 / X年活动 / 游戏小百科 / 圈钱专区，
 * 新增卡片按默认顺序接在末尾。
 *
 * 只有「数据图合集」与「荣誉殿堂」在自己卡上刷新：前者管下载与更新检查，
 * 后者按换榜时间预取榜单；其余功能的配置刷新统一交给主界面——主界面刷新会下载
 * 配置包并让各功能重新解析，本页与三级页只读内存里的那份数据，不再各自探测服务器。
 * 本页因此没有「更新于 …」摘要，也不因核对锁住气泡。
 *
 * 内容直达目录里的所有子页（三个充值页、积分商城、六个榜单、八个合集、年活动的四个页面）
 * 都不挂「一镜到底」的源：它们会继承设置里的「转场样式」。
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

    // 荣誉殿堂：本期（最近一个 08:00 后，08:00 之前算前一天那一期）还没成功刷过才转刷新圈；
    // 刷过就直接用缓存，首帧不闪。
    var honorRefreshing by remember { mutableStateOf(!HonorRankRepository.isFreshThisPeriod(env)) }
    var honorFailed by remember { mutableStateOf(false) }
    var honorUpdatedAt by remember { mutableStateOf(HonorRankRepository.lastUpdatedAt(env)) }
    // 首装需要六个榜全量抓取，摘要显示「第几个榜」让用户知道没卡死。
    var honorProgress by remember { mutableStateOf<HonorRankRepository.BatchProgress?>(null) }

    // 大卡标题按农历生肖算（「马年活动」），春节之后自动换成下一年。
    val newYearTitle = "${LunarZodiac.current()}年活动"

    suspend fun refreshHonorNow(force: Boolean) {
        // 本期已成功刷过且不是手动刷新：数据是最新的，一个请求都不发，状态也不动。
        if (!force && HonorRankRepository.isFreshThisPeriod(env)) return
        honorRefreshing = true
        try {
            // 六个榜都只刷新本页的摘要：具体哪个榜抓失败了记下来，有旧数据的继续用。
            val result = HonorRankRepository.refreshAll(env, force = force) { honorProgress = it }
            honorFailed = result.failedKinds.isNotEmpty()
            honorUpdatedAt = result.updatedAtEpochSecond
        } finally {
            honorProgress = null
            honorRefreshing = false
        }
    }

    // 进页核对一次榜单（本期还没刷过才联网）；其它功能的配置刷新统一交给主界面。
    LaunchedEffect(Unit) {
        refreshHonorNow(force = false)
    }

    val honorSummary = when {
        honorRefreshing -> honorProgress?.let { "正在获取数据（${it.index + 1}/${it.total}）" } ?: FetchingSummary
        honorFailed && honorUpdatedAt > 0L -> FetchFailedKeepSummary
        honorFailed -> FetchFailedSummary
        honorUpdatedAt > 0L -> "更新于 ${rechargeTimeText(honorUpdatedAt)}"
        else -> FetchingSummary
    }

    val requestHonorRefresh: () -> Unit = {
        if (!honorRefreshing) scope.launch { refreshHonorNow(force = true) }
    }

    // 排序偏好：六张大卡只存 id，代码新增的卡片按默认顺序接在末尾。
    val preferences = remember(env) { HolidayDealsPreferences(env) }
    var cardOrder by remember { mutableStateOf(mergeOrder(preferences.readCardOrder(), DefaultCardOrder)) }

    // 每组气泡的条目与点击行为；数据换新交给主界面，气泡随点随进。
    val rechargeBubbles = listOf(
        BubbleEntry(title = "周氪") {
            navigator.push(Route.WeeklyRecharge)
        },
        BubbleEntry(title = "单笔特惠") {
            navigator.push(Route.SingleRecharge)
        },
        BubbleEntry(title = "兑换清单") {
            navigator.push(Route.ExchangeList)
        },
    )
    val honorBubbles = HonorRankKind.entries.map { kind ->
        BubbleEntry(title = kind.title) {
            navigator.push(Route.HonorRank(kind.id))
        }
    }
    val encyclopediaBubbles = listOf(
        BubbleEntry(title = "VIP") {
            navigator.push(Route.Vip)
        },
        BubbleEntry(title = "食神谱") {
            navigator.push(Route.CookeryIndex)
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
        BubbleEntry(title = "婚礼") {
            navigator.push(Route.Wedding)
        },
        BubbleEntry(title = "概率公示") {
            navigator.push(Route.OddsDisclosure)
        },
    )
    // 数据图合集：入口按分类拆开（米鼠的图再分氪金活动类 / 游戏资料类），
    // 下载与删除都留在大卡上，气泡只负责进各自的浏览页。
    val dataImageBubbles = DataImageCollections.map { collection ->
        BubbleEntry(title = collection.title) {
            navigator.push(Route.DataImageCategory(collection.category.id, collection.group))
        }
    }
    // 累计充值：欢乐扭蛋的奖励清单 / 累计好礼读配置包里的 active_egg.xml；
    // 日氪读同一份 rechargeActivity.xml 的 daily_pay，商城抢购读 limit_shop.xml
    // （只展示当前日期段），积分商城读 scoreshop.xml，都只做导航入口。
    val totalPayBubbles = listOf(
        BubbleEntry(title = "累计充值") {
            navigator.push(Route.TotalPay)
        },
        BubbleEntry(title = "日氪") {
            navigator.push(Route.DailyRecharge)
        },
        BubbleEntry(title = "商城抢购") {
            navigator.push(Route.LimitShop)
        },
        BubbleEntry(title = "积分商城") {
            navigator.push(Route.ScoreShop)
        },
        BubbleEntry(title = "欢乐扭蛋·奖励清单") {
            navigator.push(Route.LuckyEggRewards)
        },
        BubbleEntry(title = "欢乐扭蛋·累计好礼") {
            navigator.push(Route.LuckyEggAwards)
        },
    )
    // 年活动：声望 / 百万消费 / 兑换商店读同一份配置包（new_year.xml / animals_card.xml），
    // 幸运转转读明文 dog_card.xml。
    val newYearBubbles = listOf(
        BubbleEntry(title = "声望奖励") {
            navigator.push(Route.PopularityReward)
        },
        BubbleEntry(title = "幸运转转") {
            navigator.push(Route.LuckyDraw)
        },
        BubbleEntry(title = "幸运转转·兑换商店") {
            navigator.push(Route.ExchangeShop)
        },
        BubbleEntry(title = "百万消费") {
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
                            bubbles = totalPayBubbles,
                        )

                        CardNewYear -> NewYearCard(
                            modifier = cardModifier,
                            title = newYearTitle,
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

/** 「假期特惠」大卡：标题 + 三个入口气泡；配置刷新统一由主界面带动。 */
@Composable
private fun DealsCard(
    modifier: Modifier,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "假期特惠",
            summary = "跟随主界面下拉刷新操作同步更新内容"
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

/**
 * 「圈钱专区」大卡：累计充值、日氪、商城抢购、积分商城与欢乐扭蛋奖励清单、累计好礼六个入口。
 *
 * 大卡标题把「圈钱」换成两个 💸（钱飞走），只有这一处是展示口径；代码与注释里仍称「圈钱专区」。
 */
@Composable
private fun TotalPayCard(
    modifier: Modifier,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = "💸💸专区",
            summary = "跟随主界面下拉刷新操作同步更新内容"
        )
        BubbleFlowRow(bubbles = bubbles)
    }
}

/**
 * 「X年活动」大卡：年度声望奖励、幸运转转兑换商店与百万消费三个入口，标题按农历生肖自动换。
 *
 * 标题由页面层算好传进来：
 * 同一帧里六张大卡只能用同一个年份，不该各自算各自的。
 */
@Composable
private fun NewYearCard(
    modifier: Modifier,
    title: String,
    bubbles: List<BubbleEntry>,
) {
    AboutContentCard(modifier = modifier) {
        BasicComponent(
            title = title,
            summary = "跟随主界面下拉刷新操作同步更新内容"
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
            BubbleTag(title = bubble.title, onClick = bubble.onClick)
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
    onClick: () -> Unit,
) {
    val colors = bubbleCardColors()
    // 桌面端（Skiko）下，气泡与大卡各自起一层超椭圆离屏层，两层嵌套时部分气泡的文字会被
    // 再叠一遍（花屏）。气泡回退到 miuix 在运行时着色器不可用时的普通圆角分支；
    // 大卡与手机 / PAD 上的气泡仍保留超椭圆轮廓。
    if (isDesktopPlatform) {
        CompositionLocalProvider(LocalSquircleEnabled provides false) {
            BubbleCard(title = title, onClick = onClick, colors = colors)
        }
    } else {
        BubbleCard(title = title, onClick = onClick, colors = colors)
    }
}

@Composable
private fun BubbleCard(
    title: String,
    onClick: () -> Unit,
    colors: CardColors,
) {
    AppCard(
        onClick = onClick,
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
