package com.careful.hyperfvm.compose.component.dashboard

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.DefenseCardRow
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.card.strongAccentCardColors
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerItem
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerState
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardCatalog.CardForm as CatalogCardForm
import com.careful.hyperfvm.compose.data.cardCatalog.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.dashboard.DashboardCardId
import com.careful.hyperfvm.compose.data.dashboard.DashboardLink
import com.careful.hyperfvm.compose.data.dashboard.DashboardLevelRow
import com.careful.hyperfvm.compose.data.dashboard.DashboardMail
import com.careful.hyperfvm.compose.data.dashboard.DashboardNewCardForm
import com.careful.hyperfvm.compose.data.dashboard.DashboardPreviousRoundHint
import com.careful.hyperfvm.compose.data.dashboard.DashboardSession
import com.careful.hyperfvm.compose.data.dashboard.DashboardSessionLayout
import com.careful.hyperfvm.compose.data.dashboard.DashboardSheet
import com.careful.hyperfvm.compose.data.dashboard.DashboardTimeLine
import com.careful.hyperfvm.compose.data.dashboard.DashboardTimesLayout
import com.careful.hyperfvm.compose.data.dashboard.needsExchanges
import com.careful.hyperfvm.compose.data.image.dataImageByName
import com.careful.hyperfvm.compose.data.image.DataImageEntry
import com.careful.hyperfvm.compose.data.image.DataImageStore
import com.careful.hyperfvm.compose.data.image.DataImageThumbnails
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearState
import com.careful.hyperfvm.compose.data.newYear.PopularityRewards
import com.careful.hyperfvm.compose.data.newYear.tipsText
import com.careful.hyperfvm.compose.data.rechargeActivity.ExchangeEntry
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityState
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.foodContestCardNames
import com.careful.hyperfvm.compose.data.rechargeActivity.foodContestExchanges
import com.careful.hyperfvm.compose.data.settings.CardFormCanvasMode
import com.careful.hyperfvm.compose.data.settings.CardFormImageMode
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.Toaster
import com.careful.hyperfvm.compose.screen.cardCatalog.CardDetailComingSoonHint
import com.careful.hyperfvm.compose.screen.cardCatalog.detailRoute
import com.careful.hyperfvm.compose.screen.cardDetail.FormGallery
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImageCard
import com.careful.hyperfvm.compose.screen.holidayDeals.EntryCardNaturalWidth
import com.careful.hyperfvm.compose.screen.holidayDeals.ExchangeEntryCard
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardNaturalWidth
import com.careful.hyperfvm.compose.screen.newYear.NewYearDetailSheet
import com.careful.hyperfvm.compose.screen.newYear.NewYearSectionBlock
import com.careful.hyperfvm.compose.screen.newYear.NewYearSpacing
import com.careful.hyperfvm.compose.screen.newYear.popularitySections
import com.careful.hyperfvm.compose.ui.isTabletLayout
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import java.io.File

/** 弹层内分节标题的边距，与其它详情弹层保持一致。 */
private val SheetSectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 弹层内容卡之间的标准间距。 */
private val SheetCardBottomPadding = 10.dp

/** 并排卡片之间的横向间距，与概览卡的卡间距一致。 */
private val SheetGridGap = 10.dp

/** 底部按钮之间的横向间距，也是按钮区与上文之间的间距。 */
private val SheetButtonGap = 8.dp

/** 卡片统一圆角，与项目其它弹层内容卡一致。 */
private val SheetCardCornerRadius = 20.dp

/**
 * 弹层内容高度变化的弹簧：兑换清单从「加载中」换成兑换卡时不瞬间长高，
 * 弹层跟着弹簧一起上移；规格与数据图合集的摘要展开一致。
 */
private val SheetResizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)

/** 「米鼠的图」预览卡没读到真实宽高比时的占位比例（宽/高），与数据图合集页一致。 */
private const val FallbackAspectRatio = 0.5f

/** 绿底时间卡摘要的透明度：对“当前版本”那一档，取内容色的 70%。 */
private const val TimeLineSummaryAlpha = 0.7f

/**
 * 数据层在 note 里写「长按场次可添加到系统日历」用的特征词。
 *
 * 桌面端没有系统日历（[com.careful.hyperfvm.compose.platform.PlatformCapabilities.addToCalendar] 为 false），
 * 整句说明一并隐藏，否则会告诉用户一个不存在的操作。
 */
private const val CalendarNoteKey = "添加到系统日历"

/** 福利打卡本期新卡尚未被防御卡全能数据库收录时的提示。 */
private const val NewCardNotCollectedTip = "暂未收录该新卡数据，请等待后续更新。"

/**
 * 仪表盘卡片的通用详情弹层。
 *
 * 各卡按数据里带回来的字段自由组合：时间概览卡、返场卡片名单、版本不足提示、
 * 米鼠的图预览卡、场次列表（长按加日程）与底部链接按钮（外链或站内阅读的
 * B 站图文动态）。返场卡片名单里的防御卡可点进对应的数据详情页（压栈后弹层随主界面
 * 一起被盖住，返回仍在原处）；美食悬赏的弹层不用图：直接把内容直达的声望奖励档位铺进来
 * （[DashboardSheet.popularityRewards]）。需要时也可以只放一个站内入口按钮
 * （[DashboardSheet.entry]），不在弹层里重复内容直达已有的时间与图片。
 *
 * 二转与结晶强化这类没有起止时间的卡，弹层第一块就是提示卡（[DashboardSheet.tips]）：
 * 二转的提示下面是返场卡名单（分节标题为空时不渲染标题，名单直接接在提示后面）；
 * 结晶强化的提示下面铺每档保险金（[DashboardSheet.levels]），正在打折的档位换成
 * Important 强调色，与强卡成功率计算器的选中卡一致。
 * 活动状态不在这里重复展示——卡片右侧已经写了一遍；弹层也不是弹窗，
 * 下滑、点空白或返回手势就能收起，所以没有关闭按钮。
 *
 * [show] 与 [sheet] 分开传：收起动画期间 [sheet] 仍需有值，
 * 内容先被清空的话弹层会在半空变空白再滑走。
 * 点开米鼠的图时弹层保持不动：查看器挂在应用根层（见 DataImageViewerHost），
 * 盖在弹层之上，关掉查看器正好回到这里接着看。声望奖励的道具卡点击再叠一层
 * 道具详情弹层（与内容直达的声望奖励页同一套），关掉后回到奖励表。
 * 施肥与欢乐假期的弹层改用兑换清单里的实时数据：铺本期道具的资料卡，
 * 再从兑换清单里筛出需要这件道具的兑换项；兑换已下线（清单里筛不到）时兑换整块不显示。
 * 欢乐假期只留兑换货币与奖励里的宝箱（不显示 4 级四叶草）：货币优先按兑换分页的目录锚点认
 * （不随有效期过滤），整期兑换被官方删掉后改看奖励道具描述；返场卡片名单由消耗货币的兑换项的
 * 奖励推出。
 * 美食大赛不铺米鼠的图：时间读游戏配置，返场卡片名单与兑换清单一并从本轮兑换里推——
 * 按券名（食神券 / 厨师券 / 各种美味券）从兑换清单的限时兑换里筛，名单取这些兑换的
 * 奖励（卡片本体 / 一转二转套餐 / 技能书箱都算）；无缝接下一轮时只留结束时间更晚的那一轮。
 *
 * [resizeAnimated] 只在弹层确实可见时给 true：被二级页盖住时内容照样会到齐，
 * 但长高动画会在转场窗口里逐帧测量整层内容，白白和转场抢主线程。
 */
@Composable
internal fun DashboardDetailSheet(
    sheet: DashboardSheet?,
    show: Boolean,
    onDismissRequest: () -> Unit,
    onOpenImage: (DataImageViewerState) -> Unit,
    onLink: (DashboardLink) -> Unit,
    onOpenRoute: (String) -> Unit,
    onOpenCard: (Route.CardDetail) -> Unit,
    resizeAnimated: Boolean = true,
) {
    if (sheet == null) return
    val env = LocalAppEnv.current

    // 美食悬赏的弹层直接铺声望奖励：数据与内容直达的声望奖励页同源。
    // 每次打开弹层都核一次：首次失败后关掉重开能自动重试。
    var popularity by remember(sheet) { mutableStateOf(NewYearRepository.cached()?.config?.popularity) }
    var popularityError by remember(sheet) { mutableStateOf<String?>(null) }
    // 弹层里的道具卡（声望奖励 / 本期道具）共用的道具表：卡片要名称，长按提示与道具详情也用它。
    var sheetItems by remember(sheet) { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    var popularityLoading by remember(sheet) {
        mutableStateOf(sheet.popularityRewards && popularity == null)
    }
    // 弹层里的兑换项：与兑换清单页同源，内存里已有配置就直接取。
    var exchanges by remember(sheet) {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.exchanges.orEmpty())
    }
    var exchangeItemNames by remember(sheet) {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.itemNames.orEmpty())
    }
    // 兑换分页的目录锚点：不随有效期过滤，配置仍保留该分页时靠它认出本期货币；
    // 官方删掉整期兑换后，弹层会退回按奖励道具描述认。
    var exchangeAnchors by remember(sheet) {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.exchangeTabAnchors.orEmpty())
    }
    // 兑换清单要解一遍配置包才能筛，首次可能要等几秒：加载中在弹层里转圈，别让弹层突然长高。
    var exchangeLoading by remember(sheet) {
        mutableStateOf(sheet.needsExchanges && RechargeActivityRepository.cached() == null)
    }
    LaunchedEffect(show, sheet) {
        if (!show) return@LaunchedEffect
        if (sheet.popularityRewards) {
            if (popularity == null) {
                popularityLoading = true
                popularityError = null
                when (val result = NewYearRepository.load(env)) {
                    is NewYearState.Ready -> popularity = result.config.popularity
                    is NewYearState.Failed -> popularityError = result.message
                }
            }
            popularityLoading = false
        }
        // 道具表一次索引好：没有就退回道具 id，不阻断列表。
        // 美食大赛没有本期道具，但兑换卡点开要看道具详情，也得先把道具表索引好；
        // 米苏来信的附件道具卡也要查这张表。
        if (sheet.popularityRewards || sheet.needsExchanges || sheet.mail != null) {
            // 索引在仓库里建一次、各页面共用：这里只取现成的那份，不再自己扫一遍整表。
            sheetItems = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
        }
        // 施肥 / 欢乐假期 / 美食大赛：内存里已有这份配置时 load 直接返回，不会重新解包；拿不到就不展示兑换清单。
        if (sheet.needsExchanges) {
            val result = RechargeActivityRepository.load(env)
            if (result is RechargeActivityState.Ready) {
                exchanges = result.config.exchanges
                exchangeItemNames = result.config.itemNames
                exchangeAnchors = result.config.exchangeTabAnchors
            }
            exchangeLoading = false
        }
    }

    // 点开的道具详情：与年活动各页一样分两步关闭，收起动画期间道具还得在。
    var itemDetail by remember(sheet) { mutableStateOf<RechargeItem?>(null) }
    var showItemDetail by remember(sheet) { mutableStateOf(false) }

    AppBottomSheet(
        show = show,
        title = sheet.title,
        onDismissRequest = onDismissRequest,
    ) {
        // 弹层内容区的实际宽度：声望奖励的宽屏居中块按它算可用宽度。
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            DashboardDetailContent(
                sheet = sheet,
                contentWidth = maxWidth,
                popularity = popularity,
                popularityError = popularityError,
                popularityLoading = popularityLoading,
                sheetItems = sheetItems,
                exchanges = exchanges,
                exchangeItemNames = exchangeItemNames,
                exchangeAnchors = exchangeAnchors,
                exchangeLoading = exchangeLoading,
                resizeAnimated = resizeAnimated,
                onItemClick = { item ->
                    itemDetail = item
                    showItemDetail = true
                },
                onOpenImage = onOpenImage,
                onLink = onLink,
                onOpenRoute = onOpenRoute,
                onOpenCard = onOpenCard,
            )
        }
    }

    // 道具详情叠在本弹层之上：两层都挂主界面 Scaffold 的 popupHost，后声明的在上。
    NewYearDetailSheet(
        show = showItemDetail,
        item = itemDetail,
        itemsById = sheetItems,
        onDismissRequest = { showItemDetail = false },
        onDismissFinished = { itemDetail = null },
    )
}

/** 弹层内容：一屏放不下时整段滚动，标题行留给 miuix 的固定槽位。 */
@Composable
private fun DashboardDetailContent(
    sheet: DashboardSheet,
    contentWidth: Dp,
    popularity: PopularityRewards?,
    popularityError: String?,
    popularityLoading: Boolean,
    sheetItems: Map<String, ItemEntry>,
    exchanges: List<ExchangeEntry>,
    exchangeItemNames: Map<String, String>,
    exchangeAnchors: List<ExchangeEntry>,
    exchangeLoading: Boolean,
    resizeAnimated: Boolean,
    onItemClick: (RechargeItem) -> Unit,
    onOpenImage: (DataImageViewerState) -> Unit,
    onLink: (DashboardLink) -> Unit,
    onOpenRoute: (String) -> Unit,
    onOpenCard: (Route.CardDetail) -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    // 桌面端没有系统日历，长按场次的入口与「长按可添加到日历」的说明一并消失。
    val canAddToCalendar = env.capabilities.addToCalendar
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val rewardSections = remember(popularity) { popularity?.let(::popularitySections).orEmpty() }
    // 本期道具与「需要它」的兑换项。兑换清单已按有效期过滤过，筛不到就是已下线，兑换整块不显示。
    // 施肥只有一件肥料；欢乐假期（fromExchanges）的道具来自活动奖励，先按该分页的目录锚点
    // 认本期货币（锚点消耗的就是本期货币，如粉红钱罐罐）；活动结束后官方会连同锚点把那期
    // 兑换整批下掉，改看道具描述——货币的描述都写着可在节日兑换中使用，宝箱、四叶草之类
    // 奖励不会这么写；都认不出时取奖励清单第一件（配置把货币排在首位）。不能反过来只看
    // 有效兑换：常驻兑换消耗的通用道具（如 4 级四叶草）会被误认成货币。
    val sheetItemIds = sheet.itemIds
    val exchangeCurrencyId = remember(
        exchanges,
        exchangeAnchors,
        sheetItemIds,
        sheet.fromExchanges,
        sheet.exchangeTab,
        sheetItems,
    ) {
        if (sheet.fromExchanges) {
            val anchorCurrency = sheet.exchangeTab?.let { tab ->
                exchangeAnchors
                    .asSequence()
                    .filter { it.tab == tab }
                    .sortedByDescending { it.startEpochSecond }
                    .flatMap { it.costs.asSequence() }
                    .map { it.itemId }
                    .firstOrNull { it in sheetItemIds }
            }
            anchorCurrency
                ?: sheetItemIds.firstOrNull { "节日兑换" in sheetItems[it]?.description.orEmpty() }
                ?: sheetItemIds.firstOrNull { "兑换" in sheetItems[it]?.description.orEmpty() }
                ?: sheetItemIds.firstOrNull()
        } else {
            sheetItemIds.firstOrNull()
        }
    }
    val sheetExchanges = remember(exchanges, exchangeCurrencyId, sheet.foodContestExchanges, exchangeItemNames, sheetItems) {
        when {
            exchangeCurrencyId != null -> exchanges
                .filter { entry -> entry.costs.any { it.itemId == exchangeCurrencyId } }
                .sortedBy { it.endEpochSecond }
            // 美食大赛：限时兑换里需要食神券 / 厨师券 / 各种美味券的条目，
            // 无缝接下一轮时新旧两轮同时在清单里，默认只展示结束时间更晚的那一轮。
            sheet.foodContestExchanges -> foodContestExchanges(exchanges) { id ->
                // 券名先查配置包的名称补丁，再查道具表：道具表索引比配置解析晚一步到。
                exchangeItemNames[id] ?: sheetItems[id]?.name
            }
            else -> emptyList()
        }
    }
    // 本期道具：施肥铺整件肥料；欢乐假期只留兑换货币与奖励里的宝箱，且等兑换清单加载完再一起出现。
    val sheetItemCards = remember(sheetItemIds, sheet.fromExchanges, exchangeCurrencyId, sheetItems, exchangeLoading) {
        when {
            !sheet.fromExchanges -> sheetItemIds.mapNotNull { sheetItems[it] }
            exchangeLoading -> emptyList()
            else -> sheetItemIds
                .mapNotNull { sheetItems[it] }
                .filter { it.id == exchangeCurrencyId || it.name.contains("宝箱") }
        }
    }
    // 欢乐假期的返场卡片名单：消耗货币的兑换项奖励里，能在防御卡目录里对上的那些名字
    // （套餐、宝箱、四叶草等非防御卡自然被筛掉），按清单顺序去重。
    val exchangeCardNames = remember(sheet.fromExchanges, sheetExchanges, exchangeItemNames, sheetItems) {
        if (!sheet.fromExchanges) {
            emptyList()
        } else {
            sheetExchanges
                .mapNotNull { exchangeItemNames[it.award.itemId] ?: sheetItems[it.award.itemId]?.name }
                .filter { CardCatalog.cardNamed(it) != null }
                .distinct()
        }
    }
    // 美食大赛的返场卡片名单：奖励可能是卡片本体，也可能是一转 / 二转套餐或技能书箱，
    // 都算返场；推法与名称来源见 foodContestCardNames。
    val foodContestCards = remember(sheet.foodContestExchanges, sheetExchanges, exchangeItemNames, sheetItems) {
        if (!sheet.foodContestExchanges) {
            emptyList()
        } else {
            foodContestCardNames(sheetExchanges) { id -> exchangeItemNames[id] ?: sheetItems[id]?.name }
        }
    }
    val wide = isWideGridLayout()
    val sheetUsableWidth =
        (contentWidth - NewYearSpacing * 2).coerceAtLeast(RewardCardNaturalWidth)

    // 弹层被二级页盖住时不播长高动画：首次进 App 兑换清单还在加载就点进二级页时，
    // 动画会在转场窗口里逐帧测量整层内容，与转场抢主线程。内容照样会到齐，
    // 只是高度直接跳到终值（此时弹层不可见，本来也看不到动画）。
    val resizeModifier = if (resizeAnimated) {
        Modifier.animateContentSize(animationSpec = SheetResizeSpec)
    } else {
        Modifier
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            // 内容高度变化（兑换清单加载完成、声望奖励展开）走弹簧，弹层不会瞬间长高。
            // clipToBounds 必须写在 animateContentSize 之前（更外层）：动画期间新内容被
            // 裁在动画后的高度里，像从弹层底部「长」出来。
            .clipToBounds()
            .then(resizeModifier),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
    ) {
        // 错误色提示卡固定在最顶部。
        val errata = sheet.errata
        if (errata != null) {
            item(key = "errata") {
                WarningCard(
                    text = errata,
                    // 弹层内容区已有左右内边距，这里只补卡间距。
                    outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
                )
            }
        }

        // 卡片右侧就是活动状态，弹层里不重复状态行。
        // 只有「这一轮没有活动」时才补一句说明，免得把上一轮的时间当成这一轮。
        if (sheet.previousRound) {
            item(key = "previous-round") {
                TipsCard(
                    tips = DashboardPreviousRoundHint,
                    outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
                )
            }
        }

        if (sheet.times.isNotEmpty()) {
            item(key = "times") {
                when (sheet.timesLayout) {
                    // 概览卡：一行两张，标签在上、日期在下（开始时间 / 结束时间…）。
                    DashboardTimesLayout.Grid -> DashboardTimeGrid(sheet.times)
                    // 标准卡：一行一张，标题在上、摘要在下（双爆的全天/限时列表）。
                    DashboardTimesLayout.Full -> DashboardTimeList(sheet.times)
                    // 概览卡整行：内部仍是概览卡的标签 + 数值布局，只是每张占满一行。
                    DashboardTimesLayout.Stacked -> DashboardTimeColumn(sheet.times)
                }
            }
        }

        // 紧跟时间卡下方的站内入口（美食大赛的「查看奖励与任务清单」）：
        // 与底部 entry 分开——数据层用 timesEntry 表达「要贴着日期放」这层关系。
        val timesEntry = sheet.timesEntry
        if (timesEntry != null) {
            item(key = "times-entry") {
                AppDialogButton(
                    text = timesEntry.label,
                    onClick = { onOpenRoute(timesEntry.routeId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = SheetCardBottomPadding),
                    role = AppDialogButtonRole.Primary,
                )
            }
        }

        // 提示卡置顶：二转与结晶强化这类没有起止时间的卡，第一张就是活动说明。
        val tips = sheet.tips
        if (tips != null) {
            item(key = "tips") {
                TipsCard(
                    tips = tips,
                    outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
                )
            }
        }

        // 福利打卡的本期新卡：形态大图墙（跟随设置里的静态 / 动态偏好）与入口卡。
        // 目录还没收录时入口卡只展示配置里的形态，点击为空，下方提示等待数据库更新。
        val newCardForms = sheet.newCardForms
        if (newCardForms.isNotEmpty()) {
            item(key = "new-card-title") { SheetSectionTitle("本期新卡") }
            item(key = "new-card-images") { DashboardNewCardImages(newCardForms) }
            item(key = "new-card-entry") {
                DashboardNewCardEntry(forms = newCardForms, onOpenCard = onOpenCard)
            }
        }

        // 福利打卡的米苏来信：正文卡（抬头 + 拼接后的正文）与附件道具的资料卡。
        // 整行一张卡，分节标题用 SmallTitle。
        val mail = sheet.mail
        if (mail != null) {
            item(key = "mail-title") { SheetSectionTitle("米苏来信") }
            item(key = "mail-content") { DashboardMailCard(mail) }
            val award = mail.awardId?.let { sheetItems[it] }
            if (award != null) {
                item(key = "mail-award/${award.id}") {
                    Box(modifier = Modifier.padding(bottom = SheetCardBottomPadding)) {
                        ItemDetailCard(entry = award, itemsById = sheetItems)
                    }
                }
            }
        }

        // 欢乐假期与美食大赛的名单在兑换清单解完之后才推出来；其余卡仍用数据层写好的名单。
        // 分节标题只在数据层给了 sectionTitle 时才渲染：二转打折的名单直接跟在提示卡后面。
        val sheetCards = when {
            sheet.fromExchanges -> exchangeCardNames
            sheet.foodContestExchanges -> foodContestCards
            else -> sheet.cards
        }
        if (sheetCards.isNotEmpty()) {
            val sectionTitle = sheet.sectionTitle
            if (sectionTitle != null) {
                item(key = "cards-title") { SheetSectionTitle(sectionTitle) }
            }
            items(items = sheetCards, key = { "card/$it" }) { name ->
                DashboardCardRow(name, onOpenCard = onOpenCard)
            }
        }

        if (sheet.levels.isNotEmpty()) {
            items(items = sheet.levels, key = { "level/${it.label}" }) { row ->
                DashboardLevelCard(row)
            }
        }

        if (sheet.images.isNotEmpty()) {
            item(key = "images-title") { SheetSectionTitle("米鼠的图") }
            item(key = "images") {
                DashboardImageCards(names = sheet.images, onOpenImage = onOpenImage)
            }
        }

        // 本期道具的资料卡，以及只属于它的兑换项（与兑换清单页同款卡片）。
        // 美食大赛没有本期道具，只有按券筛出的兑换项，也走这一块。
        if (sheet.needsExchanges) {
            if (sheetItemCards.isNotEmpty()) {
                item(key = "sheet-items-title") { SheetSectionTitle("本期道具") }
                items(items = sheetItemCards, key = { "sheet-item/${it.id}" }) { entry ->
                    Box(modifier = Modifier.padding(bottom = SheetCardBottomPadding)) {
                        ItemDetailCard(entry = entry, itemsById = sheetItems)
                    }
                }
            }
            if (sheetExchanges.isNotEmpty()) {
                item(key = "sheet-exchanges-title") { SheetSectionTitle("兑换清单") }
                // 宽屏下兑换卡按原始宽度折行，每行能放几张由弹层实际宽度决定、整行居中；
                // 定宽卡片里的标题行竖排两行（时间在上、次数在下），手机竖屏仍是一行一条。
                if (wide) {
                    item(key = "sheet-exchanges") {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = SheetCardBottomPadding),
                            horizontalArrangement = Arrangement.spacedBy(
                                space = SheetGridGap,
                                alignment = Alignment.CenterHorizontally,
                            ),
                            verticalArrangement = Arrangement.spacedBy(SheetGridGap),
                        ) {
                            sheetExchanges.forEach { entry ->
                                ExchangeEntryCard(
                                    entry = entry,
                                    itemsById = sheetItems,
                                    itemNames = exchangeItemNames,
                                    onItemClick = onItemClick,
                                    modifier = Modifier.width(EntryCardNaturalWidth),
                                    // 弹层里其它内容卡都用弹层内容卡底色，兑换卡跟着用同一底色。
                                    colors = CardDefaults.defaultColors(color = sheetCardColor()),
                                    // 定宽后一行放不下「时间 + 次数」，竖排两行。
                                    stackedHeader = true,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = sheetExchanges,
                        key = { "sheet-exchange/${it.id}" },
                    ) { entry ->
                        ExchangeEntryCard(
                            entry = entry,
                            itemsById = sheetItems,
                            itemNames = exchangeItemNames,
                            onItemClick = onItemClick,
                            modifier = Modifier.padding(bottom = SheetCardBottomPadding),
                            // 弹层里其它内容卡都用弹层内容卡底色，兑换卡跟着用同一底色。
                            colors = CardDefaults.defaultColors(color = sheetCardColor()),
                        )
                    }
                }
            } else if (exchangeLoading) {
                // 清单还在解包：先转圈，回来后换成兑换卡（高度由弹簧动画过渡）。
                item(key = "sheet-exchanges-loading") { SheetExchangeLoading() }
            }
        }

        // 声望奖励：美食悬赏的米鼠的图就是这张奖励表，直接在弹层里铺档位。
        if (sheet.popularityRewards) {
            item(key = "popularity-title") { SheetSectionTitle("声望奖励") }
            // 声望奖励页顶部的说明卡（声望获得 / 奖励领取截止时间）也跟着铺进来。
            val popularityTips = popularity?.tipsText
            if (popularityTips != null) {
                item(key = "popularity-tips") {
                    TipsCard(
                        tips = popularityTips,
                        outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
                    )
                }
            }
            when {
                popularityLoading -> item(key = "popularity-loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = SheetCardBottomPadding),
                        contentAlignment = Alignment.Center,
                    ) {
                        InfiniteProgressIndicator()
                    }
                }

                rewardSections.isEmpty() -> item(key = "popularity-empty") {
                    TipsCard(
                        tips = popularityError ?: "暂时没有声望奖励配置",
                        outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
                    )
                }

                else -> items(
                    items = rewardSections,
                    key = { "popularity/${it.key}" },
                ) { section ->
                    NewYearSectionBlock(
                        section = section,
                        itemsById = sheetItems,
                        wide = wide,
                        usableWidth = sheetUsableWidth,
                        // 声望奖励全是绑定道具，但弹层里不用红卡：统一用弹层卡底色，跟面板拉开层次。
                        emphasized = false,
                        sheetBackground = true,
                        // 点击叠开道具详情弹层；长按仍能看名称。
                        onItemClick = onItemClick,
                        modifier = Modifier.padding(bottom = SheetCardBottomPadding),
                    )
                }
            }
        }

        if (sheet.sessions.isNotEmpty()) {
            item(key = "sessions-title") { SheetSectionTitle("全部场次") }
            when (sheet.sessionLayout) {
                // 岛类活动：日期当标题、时段当摘要，一行两张卡。
                DashboardSessionLayout.Grid -> items(
                    items = sheet.sessions.chunked(2),
                    key = { row -> "session/${row.first().beginEpochSecond}" },
                ) { row ->
                    DashboardSessionRow(
                        sessions = row,
                        onLongClick = if (canAddToCalendar) {
                            { session -> addSessionToCalendar(env, toaster, sheet.title, session) }
                        } else {
                            null
                        },
                    )
                }
                // 抢红包：整行大卡，时间下面补一行红包信息。
                DashboardSessionLayout.Full -> items(
                    items = sheet.sessions,
                    key = { "session/${it.beginEpochSecond}" },
                ) { session ->
                    DashboardSessionFullCard(
                        session = session,
                        onLongClick = if (canAddToCalendar) {
                            { addSessionToCalendar(env, toaster, sheet.title, session) }
                        } else {
                            null
                        },
                    )
                }
            }
        }

        val note = sheet.note
        // 数据层给「长按场次可添加到系统日历」写的固定说明：桌面端没这个动作，整句不显示。
        val noteApplies = note != null && (canAddToCalendar || !note.contains(CalendarNoteKey))
        if (note != null && noteApplies) {
            item(key = "note") { DashboardNote(note) }
        }

        if (sheet.links.isNotEmpty()) {
            item(key = "links") {
                // 多个入口（巅峰对决的赛季规则 / 赛季奖励）并排一行平分宽度；
                // 只有一个时（营地任务顺序表）自然铺满整行。
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = SheetButtonGap),
                    horizontalArrangement = Arrangement.spacedBy(SheetButtonGap),
                ) {
                    sheet.links.forEach { link ->
                        AppDialogButton(
                            text = link.label,
                            onClick = { onLink(link) },
                            modifier = Modifier.weight(1f),
                            role = AppDialogButtonRole.Primary,
                        )
                    }
                }
            }
        }

        // 只放入口：内容直达已有的活动不再在弹层里重复时间 / 图片，
        // 底部留一个主按钮直接进对应三级页。
        val entry = sheet.entry
        if (entry != null) {
            item(key = "entry") {
                AppDialogButton(
                    text = entry.label,
                    onClick = { onOpenRoute(entry.routeId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = SheetButtonGap),
                    role = AppDialogButtonRole.Primary,
                )
            }
        }
    }
}

/** 弹层内的分节标题：与其它详情弹层的边距一致。 */
@Composable
internal fun SheetSectionTitle(text: String) {
    SmallTitle(text = text, insideMargin = SheetSectionTitleMargin)
}

/**
 * 兑换清单的加载占位：转圈 + 「兑换清单加载中」，与公告页全文加载态同一造型，
 * 但只占内容区一小段，跟在弹层已有内容后面，等兑换卡回来再替换。
 */
@Composable
private fun SheetExchangeLoading() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        InfiniteProgressIndicator()
        Text(
            text = "兑换清单加载中",
            modifier = Modifier.padding(top = 12.dp),
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/**
 * 时间点概览区，样式参照防御卡目录的概览小卡（标题 + 数值两行）：
 * 标题是「开始时间 / 结束时间」这类标签，数值是具体日期，一行两张卡。
 *
 * 行内用 [IntrinsicSize.Min] 对齐高度，同一行的两张卡总是一样高；
 * 值为空或缺失时由数据层直接不传，不会出现空卡。
 *
 * [bottomPadding] 是区域自身的底边距；放进自带卡间距的容器（如百万消费页首）时传 0。
 */
@Composable
internal fun DashboardTimeGrid(
    times: List<DashboardTimeLine>,
    bottomPadding: Dp = SheetCardBottomPadding,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(SheetGridGap),
    ) {
        times.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(SheetGridGap),
            ) {
                row.forEach { line ->
                    DashboardTimeCard(
                        line = line,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                // 奇数个时间点时补一个空位，最后一张卡保持半宽，不会拉满一行。
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/** 一张时间概览卡：body2 标签 + title3 加粗数值，与防御卡目录的概览小卡同规格。 */
@Composable
internal fun DashboardTimeCard(line: DashboardTimeLine, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 概览卡只有按压反馈，没有点击动作。
        onClick = {},
    ) {
        Column {
            Text(
                text = line.label,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = line.value,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
                // 日期较长时允许换行：同一行的两张卡会跟着一起变高。
            )
        }
    }
}

/**
 * 每行一张的概览时间卡（福利打卡用）：内部沿用 [DashboardTimeCard] 的
 * 「body2 标签 + title3 加粗数值」，只让每张卡占满整行，给到秒的日期留足宽度。
 */
@Composable
private fun DashboardTimeColumn(times: List<DashboardTimeLine>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        verticalArrangement = Arrangement.spacedBy(SheetGridGap),
    ) {
        times.forEach { line -> DashboardTimeCard(line = line, modifier = Modifier.fillMaxWidth()) }
    }
}

/**
 * 每行一张的「标题 + 摘要」时间卡（双爆的时段列表用）：
 * 标题是「全天双爆 / 限时双爆」，摘要是整段的「开始日期 至 结束日期，共 XX 天」。
 *
 * 普通行与其它内容卡同底色；[DashboardTimeLine.highlight] 的行换成「活动进行中」的绿底（特别强调Card），
 * 文字全部从卡片配套内容色派生：标题取内容色（同版本号），摘要取它的 70% 透明度（同「当前版本」）。
 * 不能只换底色：Monet + 深色下 tertiaryContainer 本身是亮色，常规浅白字压上去看不清。
 */
@Composable
private fun DashboardTimeList(times: List<DashboardTimeLine>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        verticalArrangement = Arrangement.spacedBy(SheetGridGap),
    ) {
        times.forEach { line -> DashboardTimeFullCard(line) }
    }
}

/** 一张整行时间卡：title3 加粗标题 + body2 摘要，标题在上、摘要在下。 */
@Composable
private fun DashboardTimeFullCard(line: DashboardTimeLine) {
    val colors = if (line.highlight) {
        // 特别强调Card：底色与内容色成对，Monet + 深色下不会白字压亮底。
        strongAccentCardColors()
    } else {
        CardDefaults.defaultColors(color = sheetCardColor())
    }
    val titleColor = if (line.highlight) colors.contentColor else MiuixTheme.colorScheme.onSurfaceContainer
    val summaryColor = if (line.highlight) {
        colors.contentColor.copy(alpha = TimeLineSummaryAlpha)
    } else {
        MiuixTheme.colorScheme.onSurfaceContainerVariant
    }
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = SheetCardCornerRadius,
        // 内容边距与 BasicComponent 对齐：四边 16dp。
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 时间卡只有按压反馈，没有点击动作。
        onClick = {},
    ) {
        Column {
            Text(
                text = line.label,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = line.value,
                style = MiuixTheme.textStyles.body2,
                color = summaryColor,
            )
        }
    }
}

/**
 * 名单里的一张防御卡：与防御卡目录页共用 [DefenseCardRow]，点整行进对应的数据详情页；
 * 目录里查不到时退回一行同名文字卡，至少让名单完整可读。
 *
 * 详情数据还没迁移的卡（`detailRoute` 返回 null）与目录页一样只弹「开发中」提示。
 * 弹层在 NavDisplay 之外，一镜到底源不能挂在弹层里，这次跳转不挂源、miuix 自动退回
 * 默认转场；从返场名单进详情页也不带目录翻页标记（与食神谱、相关卡片一致）。
 */
@Composable
private fun DashboardCardRow(
    name: String,
    onOpenCard: (Route.CardDetail) -> Unit,
) {
    val toaster = LocalToaster.current
    val card = remember(name) { CardCatalog.cardNamed(name) }
    if (card != null) {
        val route = remember(card) { card.detailRoute(fromCatalog = false) }
        DefenseCardRow(
            card = card,
            modifier = Modifier.padding(bottom = SheetCardBottomPadding),
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
            onClick = {
                if (route != null) {
                    onOpenCard(route)
                } else {
                    toaster.show(CardDetailComingSoonHint)
                }
            },
        )
    } else {
        SheetCard {
            Text(
                text = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/**
 * 本期新卡的第一行：形态大图墙，静态 / 动态与画布尺寸跟随设置里的偏好。
 *
 * 配置包里的三个形态对应不转 / 一转 / 二转，直接复用防御卡详情页顶部的大图墙；
 * 下方入口卡已经展示了名称，这里不再在大图底部重复写形态名。
 * 弹层面板已自带左右留白，这里不再叠一层页面边距。
 * 新卡必须第一时间看到内容，不等 App 数据包更新：大图直读游戏内素材（官方 CDN），
 * 动态图本就走同一 CDN 的 SWF，加载失败时的静态回退也取游戏大图。
 */
@Composable
private fun DashboardNewCardImages(forms: List<DashboardNewCardForm>) {
    val settings = LocalAppSettings.current
    val galleryForms = remember(forms) {
        forms.mapIndexed { index, form ->
            CardForm(
                name = form.name,
                image = form.image,
                stage = when (index) {
                    0 -> CardStage.Base
                    1 -> CardStage.First
                    else -> CardStage.Second
                },
            )
        }
    }
    FormGallery(
        forms = galleryForms,
        animated = settings.cardFormImageMode == CardFormImageMode.Animated,
        adaptiveCanvas = settings.cardFormCanvasMode == CardFormCanvasMode.Adaptive,
        horizontalPadding = 0.dp,
        showNames = false,
        gameAssets = true,
    )
}

/**
 * 本期新卡的第二行：入口卡。
 *
 * 卡片以防御卡全能数据库（目录）为准：已收录就显示目录里的形态与名称，点击直接进
 * 卡片数据详情页（详情还没迁移时与返场名单一样弹「开发中」提示）；还没收录就按
 * 配置包里的形态拼一张临时卡展示，点击事件为空，下面补一张提示卡让用户等待更新。
 * 右侧小图同样直读游戏内素材，不等数据包更新。
 */
@Composable
private fun DashboardNewCardEntry(
    forms: List<DashboardNewCardForm>,
    onOpenCard: (Route.CardDetail) -> Unit,
) {
    val toaster = LocalToaster.current
    val catalogCard = remember(forms) {
        forms.firstNotNullOfOrNull { form -> CardCatalog.cardOf(form.image) }
            ?: CardCatalog.cardNamed(forms.first().name)
    }
    val card = remember(catalogCard, forms) {
        catalogCard ?: DefenseCard(
            *forms.map { form -> CatalogCardForm(name = form.name, image = form.image) }.toTypedArray(),
        )
    }
    val route = remember(catalogCard) { catalogCard?.detailRoute(fromCatalog = false) }
    Column {
        DefenseCardRow(
            card = card,
            modifier = Modifier.padding(bottom = SheetCardBottomPadding),
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
            onClick = {
                if (route != null) {
                    onOpenCard(route)
                } else if (catalogCard != null) {
                    toaster.show(CardDetailComingSoonHint)
                }
            },
            gameAssets = true,
        )
        if (catalogCard == null) {
            TipsCard(
                tips = NewCardNotCollectedTip,
                outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
            )
        }
    }
}

/**
 * 米苏来信的正文卡：与欢乐扭蛋的活动说明卡同一套样式——弹层内容卡底色、按压高亮、
 * body2 正文与卡片内容色；区别是抬头那一行用正常 title 样式（headline1 Medium），
 * 与正文之间留 6dp，和道具卡里标题接描述的距离一致。卡片只做按压反馈，没有点击动作。
 */
@Composable
private fun DashboardMailCard(mail: DashboardMail) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Column {
            Text(
                text = mail.title,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
            if (mail.body.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mail.body,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                )
            }
        }
    }
}

/**
 * 结晶强化的一行档位（[DashboardSheet.levels]）：左侧「0到1」，右侧保险金数值。
 *
 * 正在打折的档位换成 Important 强调底色（与强卡成功率计算器的选中卡同一套配色），
 * 没打折的档位与弹层其它内容卡同底色。
 */
@Composable
private fun DashboardLevelCard(row: DashboardLevelRow) {
    val colors = if (row.highlight) {
        accentCardColors()
    } else {
        CardDefaults.defaultColors(color = sheetCardColor())
    }
    val titleColor = if (row.highlight) colors.contentColor else MiuixTheme.colorScheme.onSurfaceContainer
    val valueColor = if (row.highlight) colors.contentColor else MiuixTheme.colorScheme.onSurfaceContainerVariant
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 档位卡只有按压反馈，没有点击动作。
        onClick = {},
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = row.label,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = titleColor,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = row.value,
                style = MiuixTheme.textStyles.body1,
                fontWeight = FontWeight.Medium,
                color = valueColor,
                maxLines = 1,
            )
        }
    }
}

// ==================== 米鼠的图 ====================

/** 一张「米鼠的图」预览：静态元数据 + 本地文件与宽高比。 */
private data class DashboardImage(
    val entry: DataImageEntry,
    val file: File?,
    val ratio: Float,
) {
    /** 已下载的图才能进查看器；未下载的只剩卡片上的「未下载」占位。 */
    fun viewerItemOrNull(): DataImageViewerItem? = file?.let {
        DataImageViewerItem(file = it, title = entry.title, name = entry.name)
    }
}

/**
 * 「米鼠的图」预览卡：直接复用数据图合集页的 [DataImageCard]，
 * 未下载占位与查看器预热都与那一页完全一致；区别是不再重复卡片里的标题，
 * 整张卡就是一整块图片（弹层里已经有章节标题与按钮文案说明这是哪张图）。
 *
 * 排布：单图整行铺满；多图按两列瀑布流铺开（按序号交替分列，
 * 卡片高度由各自的宽高比决定，自然形成高低错落），点开直接进数据图查看器；
 * Windows 端不打开应用内查看器，交给系统默认看图程序。
 */
@Composable
private fun DashboardImageCards(
    names: List<String>,
    onOpenImage: (DataImageViewerState) -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val dark = isInDarkTheme()
    val revision by DataImageStore.revision.collectAsState()

    // 文件名来自静态目录：这里只补本地文件与宽高比，下载/删除后靠 revision 重算。
    val images by produceState(
        initialValue = emptyList<DashboardImage>(),
        names,
        dark,
        revision,
    ) {
        value = withContext(Dispatchers.IO) {
            names.mapNotNull { name ->
                val entry = dataImageByName(name) ?: return@mapNotNull null
                val file = DataImageStore.resolveFile(env, name, dark)
                DashboardImage(
                    entry = entry,
                    file = file,
                    ratio = file?.let { DataImageThumbnails.ratioOf(it) } ?: FallbackAspectRatio,
                )
            }
        }
    }

    // 卡片预览区的窗口矩形与正在显示的缩略图，按文件名收集。用普通 Map 而不是状态：
    // 只有打开查看器的那一刻读一次并快照，滚动 / 布局过程中的写入不该触发重组。
    val boundsByName = remember { mutableMapOf<String, Rect>() }
    val bitmapByName = remember { mutableMapOf<String, ImageBitmap>() }

    fun open(name: String) {
        val viewable = images.mapNotNull { image ->
            image.viewerItemOrNull()?.let { image to it }
        }
        val index = viewable.indexOfFirst { it.first.entry.name == name }
        val target = viewable.getOrNull(index)?.first
        val file = target?.file
        if (index < 0 || target == null || file == null) {
            toaster.show("请先下载图片资源")
            return
        }
        // Windows 端不打开应用内查看器：把这张图交给系统默认看图程序（文件名用卡片标题），
        // 调不起系统查看器时回退到应用内。
        if (env.openImageExternally(file, target.entry.title)) return
        onOpenImage(
            DataImageViewerState(
                items = viewable.map { it.second },
                startIndex = index,
                boundsByIndex = buildMap {
                    viewable.forEachIndexed { viewerIndex, (image, _) ->
                        boundsByName[image.entry.name]?.let { put(viewerIndex, it) }
                    }
                },
                ratios = viewable.associate { (image, _) -> image.entry.name to image.ratio },
                preview = bitmapByName[name],
                // 卡片稳定显示时预热好的整图低清图：命中则转场全程都是完整画面。
                fullPreview = DataImageThumbnails.peekViewerPreview(file),
            ),
        )
    }

    @Composable
    fun ImageCard(image: DashboardImage) {
        DataImageCard(
            entry = image.entry,
            file = image.file,
            ratio = image.ratio,
            fileRevision = revision,
            // 整卡只显示图片：名字已在弹层的章节标题里，不在卡片里再写一遍。
            showCaption = false,
            cornerRadius = SheetCardCornerRadius,
            // 弹层里其它内容卡都用弹层内容卡底色：预览卡跟着用同一底色，
            // 否则默认的 surfaceContainer 在磨砂弹层背景上会是一块颜色发灰的卡。
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
            onPreviewBounds = { cardName, bounds ->
                if (bounds == null) boundsByName.remove(cardName) else boundsByName[cardName] = bounds
            },
            onPreviewBitmap = { cardName, bitmap ->
                if (bitmap == null) bitmapByName.remove(cardName) else bitmapByName[cardName] = bitmap
            },
            onClick = { open(image.entry.name) },
        )
    }

    if (images.size <= 1) {
        // 单图：一张卡铺满整行。
        val image = images.firstOrNull()
        if (image != null) {
            Column(modifier = Modifier.padding(bottom = SheetCardBottomPadding)) {
                ImageCard(image)
            }
        }
    } else {
        // 多图：两列瀑布流，按序号交替分列。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SheetCardBottomPadding),
            horizontalArrangement = Arrangement.spacedBy(SheetGridGap),
        ) {
            listOf(0, 1).forEach { column ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(SheetGridGap),
                ) {
                    images.filterIndexed { index, _ -> index % 2 == column }
                        .forEach { image -> ImageCard(image) }
                }
            }
        }
    }
}

// ==================== 场次 ====================

/** 两列场次卡的一行：按内容高度对齐，两张卡一样高。 */
@Composable
private fun DashboardSessionRow(
    sessions: List<DashboardSession>,
    onLongClick: ((DashboardSession) -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(SheetGridGap),
    ) {
        sessions.forEach { session ->
            DashboardSessionCard(
                session = session,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                // 卡片的 onLongClick 非空：没有动作时给一个空实现（长按不出日历也不报错）。
                onLongClick = { onLongClick?.invoke(session) },
            )
        }
        // 本场活动的最后一场落单时补一个空位，卡片保持半宽。
        if (sessions.size == 1) Spacer(modifier = Modifier.weight(1f))
    }
}

/** 一场活动：日期当标题、时段当摘要，长按把它加进系统日历。 */
@Composable
private fun DashboardSessionCard(
    session: DashboardSession,
    modifier: Modifier = Modifier,
    onLongClick: () -> Unit,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = SheetCardCornerRadius,
        // 日期卡的标题/摘要间距与 BasicComponent 对齐：四边 16dp。
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 只有长按有动作：点击不做事，但仍保留按压反馈。
        onClick = {},
        onLongPress = onLongClick,
    ) {
        Column {
            Text(
                text = session.date,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = session.time,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
    }
}

/**
 * 整行场次卡（抢红包）：时间一行、红包信息一行。
 * 红包信息在手机上是两行，PAD 的场次卡够宽，合成一行读起来更顺。
 */
@Composable
private fun DashboardSessionFullCard(
    session: DashboardSession,
    onLongClick: (() -> Unit)?,
) {
    val isTablet = isTabletLayout()
    val description = session.description?.let { if (isTablet) it.replace('\n', '，') else it }
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = SheetCardCornerRadius,
        // 日期卡的标题/摘要间距与 BasicComponent 对齐：四边 16dp。
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
        onLongPress = onLongClick,
    ) {
        Column {
            Text(
                text = "${session.date} ${session.time}",
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
            if (description != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
            }
        }
    }
}

/** 场次列表下方的补充说明（例如长按可以加日程）。 */
@Composable
private fun DashboardNote(note: String) {
    Text(
        text = note,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = SheetCardBottomPadding),
        fontSize = MiuixTheme.textStyles.body2.fontSize,
        color = MiuixTheme.colorScheme.onBackgroundVariant,
    )
}

/** 弹层里通用内容卡的壳：20dp 圆角、弹层内容卡底色、底部 10dp 间距。 */
@Composable
private fun SheetCard(content: @Composable () -> Unit) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
        cornerRadius = SheetCardCornerRadius,
        // 与其它弹层一致：内容卡用弹层内容卡底色，与弹层背景区分开。
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        content()
    }
}

/**
 * 把一场活动预填进系统日历，由用户在日历里确认保存（不需要日历权限）。
 *
 * 任务标题与描述：抢红包单独一套，其余按卡片标题拼。
 * 桌面端走不到这里：[PlatformCapabilities.addToCalendar] 为 false，入口不会出现。
 */
private fun addSessionToCalendar(
    env: AppEnv,
    toaster: Toaster,
    sheetTitle: String,
    session: DashboardSession,
) {
    val isLuckyMoney = sheetTitle.contains(DashboardCardId.LuckyMoney.title)
    val title = if (isLuckyMoney) {
        "美食大战老鼠抢红包"
    } else {
        "美食大战老鼠${sheetTitle.substringBefore("（")}"
    }
    val description = if (isLuckyMoney) "这次你一定能抢到！！！" else "这次你一定比上次更能肝！！！"

    val handled = env.addToCalendar(
        title = title,
        description = description,
        beginMillis = session.beginEpochSecond * 1000L,
        endMillis = session.endEpochSecond * 1000L,
    )
    if (!handled) toaster.show("未找到日历应用")
}
