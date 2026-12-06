package com.careful.hyperfvm.compose.screen.vip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.dashboard.DashboardTimeGrid
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.component.vip.VipGrowthSheet
import com.careful.hyperfvm.compose.data.dashboard.DashboardTimeLine
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.vip.VipBenefit
import com.careful.hyperfvm.compose.data.vip.VipLevel
import com.careful.hyperfvm.compose.data.vip.VipRepository
import com.careful.hyperfvm.compose.data.vip.VipState
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.screen.newYear.NewYearLoadingState
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppScrollableTabRow
import com.careful.hyperfvm.compose.ui.AppScrollableTabRowDefaults
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.isTabletLandscape
import com.careful.hyperfvm.compose.ui.sheetCardColor
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Timer
import top.yukonga.miuix.kmp.icon.glass.Timer as GlassTimer
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/**
 * 单个 Tab 的最小宽度：要放得下「VIP16」这样的短标题再加左右留白。
 * 16 级平分后远小于这个宽度，整条 Tab 条因此变成可横向滚动的行。
 */
private val VipTabMinWidth = 76.dp

/**
 * 读不到 VIP 配置时兜底的等级 Tab：与当前活动的 16 级一致。
 *
 * 顶栏下方的 TabRow 必须从第一帧起就常驻（美食大赛、兑换商店都是这么做的）：
 * 轻透磨砂的顶栏模糊层按顶栏实际高度取样，bottomContent 先空后有时，
 * 模糊层要在加载完成那一帧突然变高，TabRow 下沿会与模糊区错位。
 */
private val DefaultVipTabs = List(16) { "VIP${it + 1}" }

/** 卡片与屏幕左右边缘的距离，与假期特惠各页一致。 */
private val VipPageSpacing = 12.dp

/** 大卡与详情卡统一的圆角，与项目其它内容卡一致。 */
private val VipCardCornerRadius = 20.dp

/** 分节标题的左右留白：列表外层已垫 12dp，这里补到 28dp，与设置页等页面一致。 */
private val VipSectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 一次都没加载成功时的兜底文案。 */
private const val DefaultErrorTips = "获取 VIP 配置失败，请检查网络后重试。"

/**
 * 「VIP」页：按等级分成 VIP1 ~ VIPMAX（当前 VIP16）若干个横向滑动的子页。
 *
 * 数据来自官方配置包 `activity_award.xml` 的 `<vip_award>`（见 [VipRepository]）：
 * 每个 `<vip_level>` 解析出所需成长值、每日成长值、每日工资 / 等级礼包的道具 id
 * 与福利详细信息。等级数跟着配置走，配置追加新等级后页面自动多一个 Tab，不用改代码。
 *
 * 每个子页自上而下（平板横屏改成两列：福利详细信息单独放右半列，两列各自滚动）：
 * - 两张概览卡（所需成长值 / 每日成长值），排版与仪表盘的开始 / 结束日期卡一致；
 * - 「每日工资领取」与「VIP等级礼包」两节资料卡，道具详情查数据包里的道具表；
 * - 「VIP福利详细信息」一张大卡：普通说明用标题样式整行展示；
 *   「属性名+数值」的加成与成就徽章详情页同款——属性名装进气泡，数值用标题样式跟在右边；
 *   两种行都走 [BasicComponent]，按压反馈一致。
 *   其中「每日签到可获取 XX 成长值」与「可获得 VIPX 级大礼包」两条已在解析时剔除：
 *   前者就是上面第二张概览卡，后者就是等级礼包那一节。
 *
 * 顶栏右上角是「VIP成长值计算」入口：输入游戏内的当前成长值，按每日成长值算出
 * 纯靠签到升到后续每一级所需的时间（见 [VipGrowthSheet]）。顶栏原来那行
 * 「VIP 等级与福利一览」的摘要已去掉，给按钮让位。
 *
 * 刷新不在这页：配置换新由主界面刷新带动，这里进入时内存里通常已有数据
 * 就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun VipScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(VipRepository.cached() as? VipState.Ready) }
    var loading by remember { mutableStateOf(state == null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var showGrowthSheet by remember { mutableStateOf(false) }

    LaunchedEffect(reloadToken) {
        if (state == null) loading = true
        when (val result = VipRepository.load(env)) {
            is VipState.Ready -> state = result
            // 读包失败：手里有旧数据就继续用，没有数据时由失败页兜底。
            is VipState.Missing -> Unit
        }
        loading = false
    }

    val levels = state?.config?.levels.orEmpty()
    // Tab 标题跟着等级走：配置追加新等级后不用改代码；配置还没读到时退回兜底 16 级，
    // 让 TabRow 始终有内容，磨砂顶栏的模糊层不必等加载完成再变高。
    val tabs = remember(levels) {
        if (levels.isEmpty()) DefaultVipTabs else levels.map { "VIP${it.level}" }
    }
    val pagerState = rememberPagerState(pageCount = { tabs.size })

    // 道具表一次索引好：两节资料卡要整条记录。数据包缺失时降级为空表，
    // 卡片退回「未找到道具」提示，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    var itemsReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
        itemsReady = true
    }

    // 失败页的「重新加载」：重新读一次配置包（读不到文件时不缓存，这里就能重试）。
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "VIP",
        // 顶栏下方常驻 TabRow，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 每个等级各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            // 配置到位才有可算的等级：加载中 / 失败页不显示入口。
            if (levels.isNotEmpty()) {
                AppTopBarIconButton(onClick = { showGrowthSheet = true }) {
                    AppTopBarIcon(
                        base = MiuixIcons.Timer,
                        glass = MiuixIcons.Glass.GlassTimer,
                        contentDescription = "VIP成长值计算",
                    )
                }
            }
        },
        // 与美食大赛详情页、兑换商店同一套写法：顶栏下方常驻 TabRow，
        // 加载中 / 失败页也有兜底 Tab，bottomContent 从不为 null。
        bottomContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppScrollableTabRowDefaults.VerticalPadding),
            ) {
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                val onTabSelected: (Int) -> Unit = { index ->
                    scope.launch { pagerState.springAnimateToPage(index) }
                }
                AppScrollableTabRow(
                    tabs = tabs,
                    // 选中态跟 targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会
                    // 途经中间页，targetPage 在动画启动时就是终点。
                    selected = pagerState.targetPage.coerceIn(tabs.indices),
                    onSelect = onTabSelected,
                    minTabWidth = VipTabMinWidth,
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                levels.isNotEmpty() -> HorizontalPager(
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
                    // 列表重建时页数可能还没跟上当前页，取不到就留空，不抛下标越界。
                    levels.getOrNull(page)?.let { level ->
                        VipLevelPage(
                            level = level,
                            itemsById = itemsById,
                            itemsReady = itemsReady,
                            padding = padding,
                        )
                    }
                }

                loading -> NewYearLoadingState(padding, "正在获取 VIP 配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = DefaultErrorTips,
                    onRetry = retry,
                )
            }

            // 成长值计算弹层：挂在本页 Scaffold，随本页一起被压栈页盖住。
            VipGrowthSheet(
                show = showGrowthSheet,
                levels = levels,
                onDismissRequest = { showGrowthSheet = false },
            )
        }
    }
}

/**
 * 一个等级的子页：两张成长值概览卡、两节道具资料卡与一张福利大卡。
 *
 * 列表留白与假期特惠各页一致：左右 12dp，标题再补 16dp 到 28dp；
 * 每块之间由列表项间距隔开，分节标题自带的下边距就是它与首卡的间距。
 *
 * 平板横屏分两列：左列是成长值概览与两件道具，右列单独放福利详细信息这张
 * 长卡，两列各自滚动、互不影响对方的滚动位置（与强卡计算器同款）。
 */
@Composable
private fun VipLevelPage(
    level: VipLevel,
    itemsById: Map<String, ItemEntry>,
    itemsReady: Boolean,
    padding: PaddingValues,
) {
    val contentPadding = PaddingValues(
        start = VipPageSpacing,
        end = VipPageSpacing,
        top = padding.calculateTopPadding() + VipPageSpacing,
        bottom = padding.calculateBottomPadding() + 24.dp,
    )
    if (isTabletLandscape()) {
        Row(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(VipPageSpacing),
            ) {
                overviewItems(level, itemsById, itemsReady)
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(VipPageSpacing),
            ) {
                benefitItems(level.benefits)
            }
        }
    } else {
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(VipPageSpacing),
        ) {
            overviewItems(level, itemsById, itemsReady)
            benefitItems(level.benefits)
        }
    }
}

/** 成长值概览与两件道具：手机整页与宽屏左列共用。 */
private fun LazyListScope.overviewItems(
    level: VipLevel,
    itemsById: Map<String, ItemEntry>,
    itemsReady: Boolean,
) {
    item(key = "growth") {
        // 布局照搬仪表盘的开始 / 结束日期卡：两张概览卡并排、同一行等高。
        DashboardTimeGrid(
            times = listOf(
                DashboardTimeLine("所需成长值", level.requiredGrowth.toString()),
                DashboardTimeLine("每日成长值", level.dailyGrowth?.toString() ?: "—"),
            ),
            bottomPadding = 0.dp,
        )
    }
    item(key = "salary") {
        VipItemSection(
            title = "每日工资领取",
            itemId = level.salaryItemId,
            itemsById = itemsById,
            itemsReady = itemsReady,
        )
    }
    item(key = "gift") {
        VipItemSection(
            title = "VIP等级礼包",
            itemId = level.giftItemId,
            itemsById = itemsById,
            itemsReady = itemsReady,
        )
    }
}

/** 福利详细信息大卡：手机整页与宽屏右列共用。 */
private fun LazyListScope.benefitItems(benefits: List<VipBenefit>) {
    item(key = "benefits") {
        VipBenefitsSection(benefits = benefits)
    }
}

/**
 * 「分节标题 + 一件道具的资料卡」：每日工资与等级礼包两节共用。
 *
 * 道具表里查不到时退回提示卡：索引还没建好（进程刚被回收过）与配置里真有
 * 缺失的道具分别给不同文案，不会把「还没读到」说成「没有这件道具」。
 */
@Composable
private fun VipItemSection(
    title: String,
    itemId: String,
    itemsById: Map<String, ItemEntry>,
    itemsReady: Boolean,
) {
    Column {
        SmallTitle(text = title, insideMargin = VipSectionTitleMargin)
        val entry = itemsById[itemId]
        if (entry != null) {
            ItemDetailCard(entry = entry)
        } else {
            TipsCard(
                tips = if (itemsReady) {
                    "道具表里没有找到这件道具（$itemId），可能是游戏配置还没有更新。"
                } else {
                    "正在读取道具资料，请稍候。"
                },
                outerPadding = PaddingValues(0.dp),
            )
        }
    }
}

/**
 * 「VIP福利详细信息」：一张大卡，每条福利一行。
 *
 * 两种行都交给 [BasicComponent] 承载，按压反馈与 56dp 行高完全一致：
 * 普通说明直接作为标题（headline1 字号 + Medium 字重 + 主文字色）；
 * 加成行左侧是属性名气泡（[TagLabel]），数值（如「+5%」）用同一套标题样式跟在右边。
 * 配置里一行挤着几条的加成已在解析时拆开（见 [VipBenefit.Stat]），这里一条一行。
 */
@Composable
private fun VipBenefitsSection(benefits: List<VipBenefit>) {
    Column {
        SmallTitle(text = "VIP福利详细信息", insideMargin = VipSectionTitleMargin)
        if (benefits.isEmpty()) {
            TipsCard(tips = "这一级没有更多福利说明。", outerPadding = PaddingValues(0.dp))
        } else {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = VipCardCornerRadius,
                colors = CardDefaults.defaultColors(color = sheetCardColor()),
            ) {
                benefits.forEach { benefit ->
                    when (benefit) {
                        is VipBenefit.Text -> BasicComponent(
                            title = benefit.text,
                            // 空 onClick 只为拿按压反馈：福利行没有点击动作。
                            onClick = {},
                        )
                        is VipBenefit.Stat -> VipBenefitStatRow(benefit = benefit)
                    }
                }
            }
        }
    }
}

/** 一条加成：「属性名气泡 + 加号数值」，整行交给 [BasicComponent] 承载，按压反馈与说明行一致。 */
@Composable
private fun VipBenefitStatRow(benefit: VipBenefit.Stat) {
    BasicComponent(
        startAction = { TagLabel(text = benefit.label) },
        // 空 onClick 只为拿按压反馈：福利行没有点击动作。
        onClick = {},
    ) {
        // 与 BasicComponent 的 title 同款：headline1 字号 + Medium 字重 + 主文字色。
        Text(
            text = benefit.value,
            fontSize = MiuixTheme.textStyles.headline1.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onBackground,
        )
    }
}
