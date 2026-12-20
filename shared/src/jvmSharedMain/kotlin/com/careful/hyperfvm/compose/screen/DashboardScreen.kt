package com.careful.hyperfvm.compose.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.dashboard.DashboardDataImageUpdateCard
import com.careful.hyperfvm.compose.component.dashboard.DashboardDataPackUpdateCard
import com.careful.hyperfvm.compose.component.dashboard.DashboardDetailSheet
import com.careful.hyperfvm.compose.component.dashboard.DashboardEntryCards
import com.careful.hyperfvm.compose.component.dashboard.DashboardIndexBuildingCard
import com.careful.hyperfvm.compose.component.dashboard.DashboardMonthEndCard
import com.careful.hyperfvm.compose.component.dashboard.DashboardSimulationWarningCard
import com.careful.hyperfvm.compose.component.dashboard.DashboardStatusCard
import com.careful.hyperfvm.compose.component.dashboard.LuckyEggCard
import com.careful.hyperfvm.compose.component.dashboard.LuckyEggSheet
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerHost
import com.careful.hyperfvm.compose.component.itemQuery.ItemQuerySheet
import com.careful.hyperfvm.compose.data.announcement.AnnouncementSource
import com.careful.hyperfvm.compose.data.announcement.OfficialSpaceUrl
import com.careful.hyperfvm.compose.data.dashboard.DashboardCardId
import com.careful.hyperfvm.compose.data.dashboard.DashboardEntry
import com.careful.hyperfvm.compose.data.dashboard.DashboardPreferences
import com.careful.hyperfvm.compose.data.dashboard.DashboardRepository
import com.careful.hyperfvm.compose.data.dashboard.DashboardSheet
import com.careful.hyperfvm.compose.data.dashboard.DashboardSlot
import com.careful.hyperfvm.compose.data.dashboard.DashboardStatus
import com.careful.hyperfvm.compose.data.dashboard.isMonthEnd
import com.careful.hyperfvm.compose.data.dashboard.isVisible
import com.careful.hyperfvm.compose.data.dashboard.token
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.data.image.DataImageUpdateChecker
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState
import com.careful.hyperfvm.compose.data.notification.NotificationRepository
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.web.DataStationHomeUrl
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalRenderWarmup
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.platform.rememberAppResumeTick
import com.careful.hyperfvm.compose.platform.rememberBiometricGate
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.lotteryCategories
import com.careful.hyperfvm.compose.ui.AppIcons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.CardDefaults
import com.careful.hyperfvm.compose.ui.AppPullToRefresh
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.AppTopBarImage
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.food_data_station
import com.careful.hyperfvm.compose.ui.LocalMainTabPage
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.RichTooltipBox
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import org.jetbrains.compose.resources.painterResource
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 卡片之间的竖向间距。 */
private val CardGap = 8.dp

/** 卡片与屏幕左右边缘的距离，与设置页、防御卡列表一致。 */
private val CardSidePadding = 12.dp

/** 卡片管理弹层里一个开关一张卡，卡间距与圆角同项目其它弹层内容卡。 */
private val SheetCardGap = 10.dp
private val SheetCardCornerRadius = 20.dp

/** 更新公告卡右下的提示：点开才去拉正文，卡片本身不请求网络。 */
private const val NoticeCardStatus = "点击查看"

/** 月末提醒的那一行：固定在首位，不参与长按拖动。 */
private val MonthEndSlot = DashboardSlot.Single(DashboardCardId.MonthEnd)

/** 下拉刷新时指示器的最短可见时长：数据往往回来得比动画快，不补足会看到它闪一下就收。 */
private const val MinRefreshVisibleMillis = 700L

/** 进度条的「喷出」：定长一喷到底，用减速曲线收尾，不走弹簧所以不会回弹过冲。 */
private val ProgressRevealSpec = tween<Float>(durationMillis = 450, easing = LinearOutSlowInEasing)

/** 数据图更新提示卡的展开 / 收起时长，与弹层里那些展开动画同量级。 */
private const val DataImageUpdateRevealMillis = 220
private const val DataImageUpdateHideMillis = 160

/** 数据图更新提示卡在 LazyColumn 里的 key。 */
private const val DataImageUpdateCardKey = "dashboardDataImageUpdate"

/** 数据包更新提示卡在 LazyColumn 里的 key。 */
private const val DataPackUpdateCardKey = "dashboardDataPackUpdate"

/** 「本轮数据由本地备份模拟」警示卡在 LazyColumn 里的 key。 */
private const val SimulatedDataCardKey = "dashboardSimulatedData"

/** 数据索引重建进度卡在 LazyColumn 里的 key。 */
private const val IndexBuildCardKey = "dashboardIndexBuilding"

/**
 * 重建进度卡的最短展示时长：解析往往比展开动画还快，不补足会看到它闪一下就收。
 * 只影响卡片的收起时机，不延长卡住点击的时间（点击在解析结束那一刻就恢复）。
 */
private const val MinIndexBuildVisibleMillis = 1_000L

/**
 * 本次进程里首屏那次「自动刷新 + 进度条喷出」是否已经做过。
 * 底栏是 HorizontalPager，切到别的页面再切回来，DashboardScreen 会整页重建，
 * `remember` 里的状态带不过去，只能记在进程里：做过了就不再自动刷新。
 * 进度条也直接以满宽度起步，只有手动下拉才重播。
 */
private object LaunchRefresh {
    var done = false
}

/**
 * 仪表盘：一列可拖动排序的状态卡，下拉刷新（桌面端是顶栏右侧的刷新按钮），
 * 右上角是美食数据站入口与卡片管理。
 *
 * 卡片右侧是状态文案（暂无 / 即将开启 / 12/21 等）；点开卡片弹通用详情
 * （时间行、返场卡片名单、场次与底部按钮），内容直达已有完整页面的卡
 * （如百万消费）直接点进那一页，抢红包在今日开启时改为弹提示。
 *
 * 列表顶部另有三张不参与排序的卡：数据包有新版本时的更新提示（点进去是首次更新那套界面），
 * 数据图有新版本时的更新提示（进页面、回前台、从二级页返回与下拉刷新时都会检查），
 * 以及每月最后一天的月末提醒。此外，某次刷新有数据源没连上、改用本地备份模拟时，
 * 最顶部会多出一张勘误配色的警示卡，提醒数据可能不准确；配置包 / 数据包更新后
 * 首次解析大表期间，最顶部还会挂一张带进度条的重建卡，那段时间整页卡片不响应点击。
 */
@Composable
fun DashboardScreen(outerPadding: PaddingValues) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val haptic = LocalHapticFeedback.current
    val navigator = LocalNavigator.current
    val scrollBehavior = MiuixScrollBehavior()
    val preferences = remember(env) { DashboardPreferences(env) }
    val orderState = remember(preferences) { CardOrderState { preferences.order } }
    val settings = LocalAppSettings.current
    val biometricGate = rememberBiometricGate()
    // 预热舞台在启动遮挡层下方重复组合本页：跳过网络刷新与进程级标记，只预热界面本身。
    val renderWarmup = LocalRenderWarmup.current

    // 首屏先用上次的结果渲染；一次都没成功过时卡片显示「请等待…」。
    var entries by remember { mutableStateOf(DashboardRepository.cached()?.entries.orEmpty()) }
    var loaded by remember { mutableStateOf(DashboardRepository.cached() != null) }
    // 这一轮有没有数据源没连上、改用本地备份重新推算：为 true 时列表顶部给一张警示卡。
    var simulated by remember { mutableStateOf(DashboardRepository.cached()?.simulated == true) }
    // 欢乐扭蛋的活动配置：和卡片同一次刷新带回来，活动卡与弹层都读这一份。
    // 它和 card_desc 一样只读 config.data 包；包里没有就是 LuckyEggState.Missing，
    // 卡片照常占位并把右侧文案换成「暂无配置」。
    var luckyEgg by remember { mutableStateOf(DashboardRepository.cached()?.luckyEgg) }
    // 欢乐扭蛋活动弹层的显隐；还没读到配置（luckyEgg 为 null）时卡片显示「请等待…」，弹层也打不开。
    var showLuckyEggSheet by remember { mutableStateOf(false) }
    var reloadToken by remember { mutableIntStateOf(0) }
    // 进页面就刷一次数据（每个进程只刷首屏这一回），不展开下拉指示器。
    var refreshing by remember { mutableStateOf(false) }
    // 同一份回调喂两处：Android 端管触摸下拉，桌面端管顶栏上的刷新按钮。
    // 置 true 既让指示器/按钮进入刷新态，也让刷新协程知道这是手动刷新、要重播喷出动画。
    val requestRefresh: () -> Unit = {
        refreshing = true
        reloadToken += 1
    }
    // 进度条的展开系数。放在屏幕层：卡片被 LazyColumn 回收后重组合不会被重置。
    // 喷过了就直接从满值起步，页面重建时不会又从 0 长一遍。
    val progressReveal = remember { Animatable(if (LaunchRefresh.done) 1f else 0f) }

    var showCardSheet by remember { mutableStateOf(false) }
    // 道具查询弹层：入口是顶部四张卡里的「道具查询」，从数据中心搬过来后照样开在页面里。
    var showItemQuery by remember { mutableStateOf(false) }

    // 详情弹层的数据与显隐分开存：收起动画期间内容不能清空。
    var detailSheet by remember { mutableStateOf<DashboardSheet?>(null) }
    var showDetailSheet by remember { mutableStateOf(false) }

    LaunchedEffect(reloadToken) {
        if (renderWarmup) return@LaunchedEffect
        // 进页面时的自动刷新也走这条协程，靠这个标记区分是不是手动下拉。
        val manual = refreshing
        // 收件箱的存档先读出来：顶栏角标靠它算条数，切回本页时也照样是现成的。
        NotificationRepository.ensureLoaded(env)
        // 只有两种刷新：本次进程的头一回，和用户手动下拉。切页重建不该再请求一次。
        if (!manual && LaunchRefresh.done) return@LaunchedEffect
        // 收件与仪表盘数据并行：收件自己兜底，慢或失败都不影响卡片。
        launch { NotificationRepository.refresh(env) }
        val startedAt = System.currentTimeMillis()
        val result = try {
            DashboardRepository.refresh(env)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 各数据源已各自兜底，走到这里说明出了意料之外的问题：保留旧数据，
            // 首次加载则让卡片落到「获取失败」。
            null
        }
        // 手动下拉时数据往往比指示器动画还快，补足最短时长，避免它闪一下就收；
        // 首屏那次没有指示器，不用等，数据到了直接上。
        if (manual) {
            val elapsed = System.currentTimeMillis() - startedAt
            if (elapsed < MinRefreshVisibleMillis) delay(MinRefreshVisibleMillis - elapsed)
        }
        // 只有本次进程头一回或者手动下拉才喷；其余路径根本不刷新，自然不会到喷这一步。
        val spray = manual || !LaunchRefresh.done
        // 先把展开系数收回 0，再提交新数据：否则首屏那种「刷新前没有进度条」的情况。
        // 新卡会在第一帧就画出满进度，下一帧才被归零重播，看起来就是先闪一下再喷。
        if (spray) progressReveal.snapTo(0f)
        // 新数据、进度条起点、指示器收合放在同一帧：卡片不会先跳到新宽度再重播。
        if (result != null) {
            entries = result.entries
            simulated = result.simulated
            // 扭蛋配置随这一轮刷新一起更新；没拿到时保留上一次的结果。
            result.luckyEgg?.let { luckyEgg = it }
        }
        loaded = true
        refreshing = false
        LaunchRefresh.done = true
        if (spray) {
            // 数据已经落位，接着从 0 喷到目标宽度。
            progressReveal.animateTo(targetValue = 1f, animationSpec = ProgressRevealSpec)
        }
    }

    // 数据图有没有新版本：进页面、App 回到前台（resumeTick）、从二级页返回（栈顶回到 Main，
    // 数据图下载完回来正好靠它把卡收掉），以及用户主动刷新（reloadToken，含桌面端刷新按钮）。
    var dataImageUpdate by remember { mutableStateOf(false) }
    val resumeTick = rememberAppResumeTick()
    val atDashboard = navigator.current() == Route.Main
    LaunchedEffect(atDashboard, resumeTick, reloadToken) {
        // 压栈去二级页时不动：那会儿人已经不在仪表盘，等返回再查。
        if (renderWarmup || !atDashboard) return@LaunchedEffect
        // 失败保留上一次的结果：不为一次网络抖动把已经亮着的卡收掉。
        val hasNew = try {
            DataImageUpdateChecker.hasNewVersion(env)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        if (hasNew != null) dataImageUpdate = hasNew
    }

    // 数据包有没有新版本：与数据图同一种时机（含下拉刷新），两条检查各自独立，互不拖慢。
    // 更新完成后从更新页返回仪表盘，本效果重跑，卡会自行收起。
    var dataPackUpdate by remember { mutableStateOf(false) }
    // 本地已装的数据包版本：更新页装完返回时靠它发现「包换了」。初始为 null，
    // 首次只记录不刷新——首屏那一轮 refresh 本身就会读到最新包。
    var installedPackVersion by remember { mutableStateOf<Int?>(null) }
    // 数据包图片索引的版本：首次启动先进入主界面、随后引导页下载安装完数据包时，
    // 版本号递增会让本效果重跑，补上本地版本从 0 变成真实版本后的自动刷新与更新检查。
    val packImagesVersion by PackImages.version.collectAsState()
    LaunchedEffect(atDashboard, resumeTick, reloadToken, packImagesVersion) {
        if (renderWarmup || !atDashboard) return@LaunchedEffect
        // 数据包换过（更新页下载安装完返回）：欢乐扭蛋这类读包内文件的数据不能等
        // 用户手动下拉，这里直接自动刷一轮；刷新会让本效果重跑，那时版本已一致，不会重复触发。
        val installed = withContext(Dispatchers.IO) { DataPackRepository.installedVersion(env) }
        // 本地还没装包（首次启动先进入主界面，引导页随后才下载）：没有可比较的本地版本，
        // 云端版本号必然更大，不能据此弹「有新版本」卡；装好后索引换代会让本效果重跑。
        if (installed == 0) {
            installedPackVersion = 0
            dataPackUpdate = false
            return@LaunchedEffect
        }
        val previous = installedPackVersion
        installedPackVersion = installed
        if (previous != null && installed != previous) requestRefresh()
        val hasNew = try {
            DataPackRepository.hasNewVersion(env)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        if (hasNew != null) dataPackUpdate = hasNew
    }

    val monthEnd = isMonthEnd()

    // 数据索引重建（配置包更新后首次解析道具表与合集条目）：顶部挂进度卡，
    // 构建中整页卡片暂不响应点击，完成立即恢复。读磁盘缓存命中不算重建，不会弹卡。
    val indexBuild by DataIndexBuilding.state.collectAsState()
    val indexBuilding = indexBuild != null
    var showIndexBuildCard by remember { mutableStateOf(false) }
    var indexBuildProgress by remember { mutableFloatStateOf(0f) }
    var indexBuildShownAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(indexBuilding) {
        if (indexBuilding) {
            showIndexBuildCard = true
            indexBuildShownAt = System.currentTimeMillis()
            indexBuildProgress = indexBuild?.progress ?: 0f
        } else if (showIndexBuildCard) {
            val elapsed = System.currentTimeMillis() - indexBuildShownAt
            if (elapsed < MinIndexBuildVisibleMillis) delay(MinIndexBuildVisibleMillis - elapsed)
            showIndexBuildCard = false
        }
    }
    // 进度只进不退：多个任务先后加入时加权平均会短暂回落，展示上不该跟着往回走。
    LaunchedEffect(indexBuild) {
        indexBuild?.let { indexBuildProgress = maxOf(indexBuildProgress, it.progress) }
    }
    // 顺序以「行」为单位：成对的那一行永远显示，其余看有没有被关掉；
    // 月末提醒只在当月最后一天出现。没有活动时卡片也不消失，
    // 只是右侧写「暂无」（见 DashboardStatus.None），所以这里不再按数据滤卡。
    val visibleSlots = orderState.order.filter { slot ->
        slot.isVisible(preferences.hidden) && (slot != MonthEndSlot || monthEnd)
    }
    val lazyListState = rememberLazyListState()
    // 模糊带与按钮浮起按列表真实位置现算：窄屏大标题折叠时带由折叠进度驱动，
    // 宽屏没有大标题、带改由「内容压住顶栏」开关驱动，必须绕开 miuix 在回滚手势
    // 结束时清零的 contentOffset，否则带回顶的半路模糊带会提前熄掉。
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { lazyListState.topItemPosition() },
    )

    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        if (orderState.move(from.key, to.key)) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // 温馨礼包的账号页里能直接删账号，开门前先验一次（即设置里的「保护锁」）：
    // 开关关掉、或设备没有任何验证手段时直接进。
    val openMeishi: () -> Unit = {
        if (settings.contentBiometricAuth && biometricGate.available) {
            biometricGate.request(
                title = "确保那是你",
                subtitle = "验证您的身份以继续操作",
            ) { ok ->
                if (ok) navigator.push(Route.MeishiWechat)
            }
        } else {
            navigator.push(Route.MeishiWechat)
        }
    }

    ScreenScaffold(
        title = "HyperFVM",
        outerPadding = outerPadding,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
        // 左上角是收件箱入口：有新通知时套一层角标，数字是「上次看过之后又到了几条」。
        navigationIcon = {
            val newNotifications = NotificationRepository.newCount
            BadgedBox(
                badge = {
                    if (newNotifications > 0) {
                        Badge {
                            // Badge 已经把文字样式换成 footnote2 并供给内容色，这里不再覆盖。
                            Text(text = if (newNotifications > 99) "99+" else "$newNotifications")
                        }
                    }
                },
            ) {
                AppTopBarIconButton(
                    onClick = { navigator.push(Route.NotificationInbox) },
                    // 顶栏圆钮：起点取半个 44dp 钮的半径，展开时先长成胶囊再铺满整页。
                    modifier = Modifier.navExpansionSource(Route.NotificationInbox, cornerRadius = 22.dp),
                ) {
                    AppTopBarIcon(
                        base = AppIcons.Email,
                        glass = AppIcons.GlassEmail,
                        contentDescription = "收件箱",
                    )
                }
            }
        },
        // 触摸平台顶栏的滚动连接交给 PullToRefresh 统一编排，两边都挂会让折叠速度翻倍；
        // 桌面端不套下拉刷新（见 AppPullToRefresh），连接还给脚手架，滚轮滚动时顶栏照常折叠。
        attachScrollBehavior = isDesktopPlatform,
        // 桌面端没有下拉手势，刷新入口挂在顶栏右侧的按钮上。
        onRefresh = requestRefresh,
        refreshing = refreshing,
        actions = {
            // 美食数据站入口：图标取站点自己的 favicon（打包在 composeResources 里，
            // 不随主题变色）。Android 端进页内 WebView；桌面端没有可用的 WebView，
            // 点击直接交给系统浏览器打开。
            AppTopBarIconButton(
                onClick = {
                    if (isDesktopPlatform) {
                        openUrl(env, toaster, DataStationHomeUrl)
                    } else {
                        navigator.push(Route.DataStation)
                    }
                },
                modifier = if (isDesktopPlatform) {
                    // 拉起浏览器不是页内导航，没有「一镜到底」，也不挂转场起点。
                    Modifier
                } else {
                    Modifier.navExpansionSource(Route.DataStation, cornerRadius = 22.dp)
                },
            ) {
                AppTopBarImage(
                    painter = painterResource(Res.drawable.food_data_station),
                    contentDescription = "美食数据站",
                )
            }
            AppTopBarIconButton(onClick = { showCardSheet = true }) {
                AppTopBarIcon(
                    base = AppIcons.Tune,
                    glass = AppIcons.GlassTune,
                    contentDescription = "卡片管理",
                )
            }
        },
    ) { padding ->
        // 顶栏到首张卡留 12dp，与设置页、工具页的首项间距一致（miuix 的 12dp 组间距）。
        // 这份留白同时交给下拉刷新（与 miuix demo 一样两处共用同一个 padding）：miuix
        // 把指示器画在 contentPadding 的上缘，指示器正好落进列表顶部的留白里；只按
        // 顶栏高度传会让圆环紧贴顶栏底边，被顶栏的模糊带盖掉一截。
        val listPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            bottom = padding.calculateBottomPadding() + 12.dp,
        )
        AppPullToRefresh(
            isRefreshing = refreshing,
            onRefresh = requestRefresh,
            modifier = Modifier.fillMaxSize(),
            topAppBarScrollBehavior = scrollBehavior,
            contentPadding = listPadding,
            refreshTexts = listOf(
                "下拉刷新仪表盘",
                "松开立即刷新",
                "正在刷新",
                "刷新完成",
            ),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = listPadding,
            ) {
                // 数据索引重建中：最顶部挂一张进度卡（不参与拖动排序，也不进「卡片管理」），
                // 解析完成自动收起；期间整页卡片的点击由 clickEnabled 锁掉。
                item(key = IndexBuildCardKey) {
                    AnimatedVisibility(
                        visible = showIndexBuildCard,
                        enter = expandVertically(animationSpec = tween(DataImageUpdateRevealMillis)) +
                            fadeIn(animationSpec = tween(DataImageUpdateRevealMillis)),
                        exit = shrinkVertically(animationSpec = tween(DataImageUpdateHideMillis)) +
                            fadeOut(animationSpec = tween(DataImageUpdateHideMillis)),
                    ) {
                        DashboardIndexBuildingCard(
                            progress = indexBuildProgress,
                            modifier = Modifier
                                .padding(horizontal = CardSidePadding)
                                .padding(bottom = CardGap),
                        )
                    }
                }
                // 本轮有数据源没连上、卡片内容由本地备份模拟：最顶部先给一张警示卡，
                // 提醒数据可能不准、尽快重新刷新。与其它条件卡一样不参与排序与卡片管理。
                item(key = SimulatedDataCardKey) {
                    AnimatedVisibility(
                        visible = simulated,
                        enter = expandVertically(animationSpec = tween(DataImageUpdateRevealMillis)) +
                            fadeIn(animationSpec = tween(DataImageUpdateRevealMillis)),
                        exit = shrinkVertically(animationSpec = tween(DataImageUpdateHideMillis)) +
                            fadeOut(animationSpec = tween(DataImageUpdateHideMillis)),
                    ) {
                        DashboardSimulationWarningCard(
                            modifier = Modifier
                                .padding(horizontal = CardSidePadding)
                                .padding(bottom = CardGap),
                        )
                    }
                }
                // 数据包有新版本：点整卡直接进更新页（首次更新那套界面）。
                // 与数据图卡一样，条件出现的提醒不参与拖动排序，也不进「卡片管理」。
                item(key = DataPackUpdateCardKey) {
                    AnimatedVisibility(
                        visible = dataPackUpdate,
                        enter = expandVertically(animationSpec = tween(DataImageUpdateRevealMillis)) +
                            fadeIn(animationSpec = tween(DataImageUpdateRevealMillis)),
                        exit = shrinkVertically(animationSpec = tween(DataImageUpdateHideMillis)) +
                            fadeOut(animationSpec = tween(DataImageUpdateHideMillis)),
                    ) {
                        DashboardDataPackUpdateCard(
                            // 重建索引期间与其它卡片同一把锁：按压反馈保留，动作暂不执行。
                            onClick = { if (!indexBuilding) navigator.push(Route.DataPackUpdate) },
                            modifier = Modifier
                                .padding(horizontal = CardSidePadding)
                                .padding(bottom = CardGap)
                                .navExpansionSource(Route.DataPackUpdate),
                        )
                    }
                }
                // 数据图有新版本时的提示卡：固定在月末提醒之上，不参与拖动排序，
                // 也不进「卡片管理」——它是条件出现的提醒，不是常驻卡片。
                item(key = DataImageUpdateCardKey) {
                    AnimatedVisibility(
                        visible = dataImageUpdate,
                        enter = expandVertically(animationSpec = tween(DataImageUpdateRevealMillis)) +
                            fadeIn(animationSpec = tween(DataImageUpdateRevealMillis)),
                        exit = shrinkVertically(animationSpec = tween(DataImageUpdateHideMillis)) +
                            fadeOut(animationSpec = tween(DataImageUpdateHideMillis)),
                    ) {
                        DashboardDataImageUpdateCard(
                            // 数据图合集已搬进内容直达：这里直接去内容直达，到那张大卡上更新。
                            // 重建索引期间同样只保留按压反馈，不执行跳转。
                            onClick = { if (!indexBuilding) navigator.push(Route.HolidayDeals) },
                            // 与常驻「内容直达」卡同页同目标：同一个目标上按下的源优先，两张卡各自
                            // 挂源并用不同的 sourceKey，页面被裁出后重建时才能找回被按下的那张。
                            modifier = Modifier
                                .padding(horizontal = CardSidePadding)
                                .padding(bottom = CardGap)
                                .navExpansionSource(
                                    route = Route.HolidayDeals,
                                    sourceKey = "dashboardHolidayDealsUpdate",
                                ),
                        )
                    }
                }
                // 成对的行永远显示，所以列表不会空，不用再准备「全部隐藏」的占位。
                items(items = visibleSlots, key = { it.token }) { slot ->
                    // 月末提醒固定在首位，不参与交换：若它仍是可落点，拖到它上面时
                    // 顺序只会挪到第二格，库却按「换到了第一格」补偿位移，卡片会瞬移一段。
                    ReorderableItem(
                        state = reorderableState,
                        key = slot.token,
                        enabled = slot != MonthEndSlot,
                    ) { _ ->
                        val interactionSource = remember { MutableInteractionSource() }
                        // 整行就是拖动手柄：长按任意位置都能开始排序，成对的两张卡一起走。
                        // 月末提醒是重要通知，固定在顶端，所以不给它手柄。
                        val dragHandle = if (slot == MonthEndSlot) {
                            Modifier
                        } else {
                            Modifier.longPressDraggableHandle(
                                onDragStarted = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDragStopped = {
                                    preferences.saveOrder(orderState.commit())
                                },
                                interactionSource = interactionSource,
                            )
                        }
                        DashboardSlotRow(
                            slot = slot,
                            entries = entries,
                            loaded = loaded,
                            progressReveal = progressReveal,
                            // 重建数据索引期间卡片点击先不生效，触摸反馈与按压动画照旧。
                            clickEnabled = !indexBuilding,
                            // 公告卡：Android 进官方动态页（倒序第一项就是最新动态，历史上翻也在同一页里）；
                            // 桌面端没有内嵌播放与 WebView，直接交给浏览器打开官方号主页。
                            onNoticeClick = {
                                if (isDesktopPlatform) {
                                    openUrl(env, toaster, OfficialSpaceUrl)
                                } else {
                                    navigator.push(Route.AnnouncementArchive)
                                }
                            },
                            onContentDirectClick = { navigator.push(Route.HolidayDeals) },
                            onGiftClick = openMeishi,
                            onItemQueryClick = { showItemQuery = true },
                            onOpenSheet = { sheet ->
                                detailSheet = sheet
                                showDetailSheet = true
                            },
                            // 数据层给的直达路由（百万消费 → 内容直达的百万消费页）在这里映射成路由。
                            onOpenRoute = { routeId -> Route.fromId(routeId)?.let { navigator.push(it) } },
                            luckyEgg = luckyEgg,
                            // 有配置就打开活动弹层；缺配置时与卡片右侧文案指向同一个动作。
                            onLuckyEggClick = {
                                when (val egg = luckyEgg) {
                                    // 还没读到：与其它卡 Pending 时一致，点了不做事。
                                    null -> Unit
                                    is LuckyEggState.Ready -> showLuckyEggSheet = true
                                    LuckyEggState.Missing ->
                                        toaster.show("暂未获取到欢乐扭蛋活动配置，请稍后刷新重试")
                                }
                            },
                            modifier = Modifier
                                .padding(horizontal = CardSidePadding)
                                .padding(bottom = CardGap)
                                .then(dragHandle),
                            // 保护锁关着（或设备没有验证手段）时温馨礼包直接进页面，起点才能挂到卡片上；
                            // 开着保护锁走验证流程，入栈时没有源，交给 miuix 自动回退默认转场。
                            giftModifier = if (settings.contentBiometricAuth && biometricGate.available) {
                                Modifier
                            } else {
                                Modifier.navExpansionSource(Route.MeishiWechat)
                            },
                        )
                    }
                }
            }
        }

    }

    // 卡片管理、详情、欢乐扭蛋三个弹层放在页面 Scaffold 之外、主界面 Scaffold 之内：
    // 一级主页的底栏在页面 Scaffold 之外，弹层挂页面 Scaffold 会被底栏压住（AppBottomSheet
    // 读到 LocalMainTabPage 时把弹层抬到最外层，就是为了盖住它）；可一旦抬到最外层，
    // 宿主画在所有页面之上，压栈的二级页就盖不住弹层了。这里把弹层移出页面 Scaffold，
    // 并临时清掉这个标记，让它注册到主界面 Scaffold 的 popupHost：既盖住底栏，
    // 又随主界面一起被二级页盖住——与 miuix 0.9.5 之前弹层默认挂「最近 Scaffold」时一致。
    // 玻璃取样走 MainPager 提供的内容区层（见 MainPager），弹层不会采到自己。
    CompositionLocalProvider(LocalMainTabPage provides false) {
        AppBottomSheet(
            show = showCardSheet,
            title = "卡片管理",
            onDismissRequest = {
                // 弹层关掉才算敲定：这时才把关掉的卡片正式排到末尾（见 DashboardPreferences）。
                preferences.settleOrder()
                // 可见状态得自己复位：miuix 只把点击弹层外、返回手势算作 dismiss，
                // 不会替调用方改 show，漏掉这行弹层就永远关不上。
                showCardSheet = false
            },
        ) {
            CardManagementSheet(
                order = orderState.order,
                hidden = preferences.hidden,
                onVisibleChange = preferences::setVisible,
            )
        }

        // 道具查询弹层：与卡片管理同层，随页面一起被二级页盖住。
        ItemQuerySheet(
            show = showItemQuery,
            onDismissRequest = { showItemQuery = false },
        )

        // 详情与欢乐扭蛋弹层：show 状态始终保留，离开仪表盘时随本页一起被二级页盖住，
        // 返回后原样还在，不需要重新打开。
        DashboardDetailSheet(
            sheet = detailSheet,
            show = showDetailSheet,
            // 离开仪表盘（二级页盖住了本页）时不播弹层长高动画：首次进 App 兑换清单
            // 还在转圈就点进二级页时，动画会在转场窗口里逐帧测量整层内容抢主线程。
            resizeAnimated = atDashboard,
            // 收起只把 show 置 false：detailSheet 留着给退出动画渲染，
            // 提前清空会让弹层在半空变成空白再滑走。
            onDismissRequest = { showDetailSheet = false },
            // 查看器挂在应用根层、盖在弹层之上，所以点图直接打开即可。
            // 弹层保持不动，关掉查看器后正好接着看这页的其它内容。
            onOpenImage = DataImageViewerHost::show,
            onLink = { link ->
                // 哔哩哔哩图文动态（巅峰对决的赛季规则 / 赛季奖励）在 App 内直接解析查看；
                // 其余外链（营地任务顺序表之类）照旧交给浏览器。
                val opusId = AnnouncementSource.opusId(link.url)
                if (opusId != null) {
                    // 弹层不收起：文章页压栈后本层随主界面一起被盖住，返回后还在原处。
                    navigator.push(Route.BilibiliOpus(opusId = opusId, title = link.label))
                } else {
                    openUrl(env, toaster, link.url)
                }
            },
            // 弹层里的站内入口：数据层只给路由 id，这里统一映射成路由；
            // 压栈后弹层随主界面一起被盖住，返回后仍在原处。
            onOpenRoute = { routeId ->
                Route.fromId(routeId)?.let { navigator.push(it) }
            },
        )

        // 欢乐扭蛋的活动弹层：入口是队列里的欢乐扭蛋卡。
        LuckyEggSheet(
            state = luckyEgg,
            show = showLuckyEggSheet,
            onDismissRequest = { showLuckyEggSheet = false },
            onOpenRewards = { navigator.push(Route.LuckyEggRewards) },
            onOpenAwards = { navigator.push(Route.LuckyEggAwards) },
            onOpenOdds = {
                // 概率公示在数据包里按类别 + 抽奖下标定位，这里按标题现找，
                // 不写死下标：数据包新增 / 调整类别时跳转不会错位。
                val categories = lotteryCategories()
                val index = categories.indexOfFirst { category ->
                    category.title.contains("欢乐扭蛋") || category.draws.any { it.name.contains("欢乐扭蛋") }
                }
                if (index >= 0) {
                    navigator.push(Route.LotteryOddsInfo(index, 0))
                } else {
                    toaster.show("数据包中没有欢乐扭蛋的概率公示，请先更新数据包")
                }
            },
        )
    }
}

/** 一行卡片：顶部那一行是四张入口卡，其余就是一张普通状态卡。 */
@Composable
private fun DashboardSlotRow(
    slot: DashboardSlot,
    entries: Map<DashboardCardId, DashboardEntry>,
    loaded: Boolean,
    progressReveal: Animatable<Float, AnimationVector1D>,
    clickEnabled: Boolean,
    onNoticeClick: () -> Unit,
    onContentDirectClick: () -> Unit,
    onGiftClick: () -> Unit,
    onItemQueryClick: () -> Unit,
    onOpenSheet: (DashboardSheet) -> Unit,
    onOpenRoute: (String) -> Unit,
    luckyEgg: LuckyEggState?,
    onLuckyEggClick: () -> Unit,
    modifier: Modifier = Modifier,
    giftModifier: Modifier = Modifier,
) {
    // 重建数据索引期间点击先不生效：回调照常触发，卡片自己的触摸反馈与按压动画不受影响，
    // 只是动作被吞掉——免得用户进到还在重建的页面看到半成品。
    fun click(action: () -> Unit): () -> Unit = { if (clickEnabled) action() }

    when (slot) {
        DashboardSlot.GiftPair -> {
            val gift = entryOf(DashboardCardId.SweetGift, entries, loaded)
            DashboardEntryCards(
                giftStatus = gift.status,
                giftFailed = gift.error,
                onGiftClick = click(onGiftClick),
                onItemQueryClick = click(onItemQueryClick),
                noticeStatus = NoticeCardStatus,
                onNoticeClick = click(onNoticeClick),
                onContentDirectClick = click(onContentDirectClick),
                modifier = modifier,
                // 公告卡是常驻跳转，起点直接挂它（桌面端拉起浏览器没有页内转场，不挂源）；
                // 温馨礼包的源由调用方按保护锁状态决定。
                noticeModifier = if (isDesktopPlatform) {
                    Modifier
                } else {
                    Modifier.navExpansionSource(Route.AnnouncementArchive)
                },
                contentDirectModifier = Modifier.navExpansionSource(Route.HolidayDeals),
                giftModifier = giftModifier,
            )
        }

        is DashboardSlot.Single -> {
            val id = slot.id
            // 月末提醒是整卡一段固定文案（同 Java 版），没有详情弹层，
            // 也不该因为数据源没返回它而落到「获取失败」。
            if (id == DashboardCardId.MonthEnd) {
                DashboardMonthEndCard(modifier = modifier)
                return
            }
            // 欢乐扭蛋按普通卡渲染：数据来自活动配置而不是卡片表，
            // 外观与其它状态卡完全一致，拖动与卡片管理由外层队列统一处理。
            if (id == DashboardCardId.LuckyEgg) {
                LuckyEggCard(
                    state = luckyEgg,
                    progressReveal = progressReveal,
                    onClick = click(onLuckyEggClick),
                    modifier = modifier,
                )
                return
            }
            val entry = entryOf(id, entries, loaded)
            val sheet = entry.sheet
            val todayTip = sheet?.todayTip
            if (todayTip != null) {
                // 抢红包今日开启：点卡片只弹这句提醒，不打开详情弹层。
                // 长按留给拖动排序，所以关掉 tooltip 自带的“长按显示”手势。
                val tooltipState = rememberTooltipState(isPersistent = true)
                val scope = rememberCoroutineScope()
                RichTooltipBox(
                    text = todayTip,
                    state = tooltipState,
                    title = "抢红包提示",
                    actionText = "好的",
                    onActionClick = {},
                    enabled = false,
                    modifier = modifier,
                ) {
                    DashboardStatusCard(
                        title = entry.title ?: id.title,
                        entry = entry,
                        progressReveal = progressReveal,
                        onClick = click { scope.launch { tooltipState.show() } },
                    )
                }
            } else {
                // 数据层给了 routeId 的卡（日氪 / 百万消费）直接进对应页面，不开弹层；
                // 卡片同时作为「一镜到底」的起点（内容直达里的同名气泡也各自挂了源，
                // 同一个目标上按下的源优先）。
                val targetRoute = entry.routeId?.let(Route::fromId)
                DashboardStatusCard(
                    // 双爆用数据里的动态标题覆盖枚举里的固定名（全天双爆 / 限时双爆）。
                    title = entry.title ?: id.title,
                    entry = entry,
                    progressReveal = progressReveal,
                    modifier = if (targetRoute != null) {
                        modifier.navExpansionSource(targetRoute)
                    } else {
                        modifier
                    },
                    onClick = click {
                        // 百万消费这类卡在数据层给了 routeId：直接进对应页面，不再开弹层。
                        val routeId = entry.routeId
                        if (routeId != null) {
                            onOpenRoute(routeId)
                        } else if (sheet != null) {
                            onOpenSheet(sheet)
                        }
                    },
                )
            }
        }
    }
}

/** 数据源没返回的卡片按加载状态兜底：没加载完就说「请等待」，加载完了就是「获取失败」。 */
private fun entryOf(
    id: DashboardCardId,
    entries: Map<DashboardCardId, DashboardEntry>,
    loaded: Boolean,
): DashboardEntry = entries[id] ?: DashboardEntry(
    if (loaded) DashboardStatus.Failed else DashboardStatus.Pending,
)

/**
 * 弹层里的显隐开关：一行一项，顺序与仪表盘保持一致。
 *
 * 拨开关只改显隐，顺序要等弹层关闭（[DashboardPreferences.settleOrder]）才重排。
 * 所以这个列表在弹层期间纹丝不动：关掉的卡片当场还能拨回来，回到原来的位置。
 * 顶部那四张入口卡（温馨礼包 / 道具查询 / 更新公告 / 内容直达）固定成一组、不能单独隐藏，
 * 这里不列它们。
 */
@Composable
private fun CardManagementSheet(
    order: List<DashboardSlot>,
    hidden: Set<DashboardCardId>,
    onVisibleChange: (DashboardCardId, Boolean) -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val slots = order.filterIsInstance<DashboardSlot.Single>()

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        // 左右边距由弹层自己的 insideMargin（4dp）负责，这里再加就会叠成双层。
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
    ) {
        items(items = slots, key = { it.token }) { slot ->
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    // 拖到底部的重排在弹层关闭时才发生，这里仍留位移动画以防顺序变化。
                    .animateItem()
                    .padding(bottom = SheetCardGap),
                cornerRadius = SheetCardCornerRadius,
                // 同其它弹层：换成弹层内容卡底色才能在弹层里分辨出卡片边界。
                colors = CardDefaults.defaultColors(color = sheetCardColor()),
            ) {
                SwitchPreference(
                    title = slot.id.title,
                    summary = if (slot.id == DashboardCardId.MonthEnd) "仅每月最后一天显示" else null,
                    checked = slot.id !in hidden,
                    onCheckedChange = { visible -> onVisibleChange(slot.id, visible) },
                )
            }
        }
    }
}

/**
 * 拖动排序期间的双层顺序。
 *
 * 手势回调是长驻的，只捕获这个稳定对象：`pending` 负责拖动中的即时顺序。
 * 松手时由 [commit] 交出去落盘，避免回调里读到手势开始前的旧列表。
 * 平时直接读 [persisted]：拨开关会重排那份顺序（关掉的沉到末尾），这里要跟着一起变。
 */
private class CardOrderState(private val persisted: () -> List<DashboardSlot>) {

    private var pending by mutableStateOf<List<DashboardSlot>?>(null)

    val order: List<DashboardSlot> get() = pending ?: persisted()

    /** 把 [fromKey] 挪到 [toKey] 的位置；两个 key 都在列表里且不相同才算移动成功。 */
    fun move(fromKey: Any, toKey: Any): Boolean {
        val current = order
        val from = current.indexOfFirst { it.token == fromKey }
        val to = current.indexOfFirst { it.token == toKey }
        if (from < 0 || to < 0) return false
        // 月末提醒固定在首位：它不能被拖走，也不能被别的卡挤到后面。
        if (current[from] == MonthEndSlot) return false
        // 拖到第一格时只能停在月末提醒后面；它被关掉时第一格是空出来的，照常占用。
        val floor = if (current.firstOrNull() == MonthEndSlot) 1 else 0
        val target = to.coerceAtLeast(floor)
        if (target == from) return false
        pending = current.toMutableList().apply { add(target, removeAt(from)) }
        return true
    }

    /** 结束一次拖动：把当前顺序交出去落盘，并回到直接读已保存顺序的状态。 */
    fun commit(): List<DashboardSlot> {
        val result = order
        pending = null
        return result
    }
}
