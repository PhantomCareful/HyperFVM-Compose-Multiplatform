package com.careful.hyperfvm.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerHostOverlay
import com.careful.hyperfvm.compose.component.liquid.IosLiquidGlassNavigationBar
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.data.datapack.DataPackState
import com.careful.hyperfvm.compose.screen.datapack.DataPackSetupScreen
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.Toaster
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.LocalUpdateSettings
import com.careful.hyperfvm.compose.data.settings.SettingsStore
import com.careful.hyperfvm.compose.data.settings.isBouncyGlassBar
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.settings.isLiquidGlassBar
import com.careful.hyperfvm.compose.navigation.CrossActivityTransition
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.MainTab
import com.careful.hyperfvm.compose.navigation.NavBackStackSaver
import com.careful.hyperfvm.compose.navigation.Navigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.screen.about.AboutScreen
import com.careful.hyperfvm.compose.screen.about.CoContributorTeamScreen
import com.careful.hyperfvm.compose.screen.about.ThanksAppScreen
import com.careful.hyperfvm.compose.screen.about.ThanksGameScreen
import com.careful.hyperfvm.compose.screen.announcement.AnnouncementArchiveScreen
import com.careful.hyperfvm.compose.screen.announcement.AnnouncementScreen
import com.careful.hyperfvm.compose.screen.cardDetail.CardDetailScreen
import com.careful.hyperfvm.compose.screen.DashboardScreen
import com.careful.hyperfvm.compose.screen.DataCenterScreen
import com.careful.hyperfvm.compose.screen.DefenseCardScreen
import com.careful.hyperfvm.compose.screen.settings.PermissionScreen
import com.careful.hyperfvm.compose.screen.settings.ThemeSettingsScreen
import com.careful.hyperfvm.compose.screen.SettingsScreen
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.screen.ToolsScreen
import com.careful.hyperfvm.compose.screen.tools.CardOddsCalculatorScreen
import com.careful.hyperfvm.compose.screen.tools.ResourceCalculatorScreen
import com.careful.hyperfvm.compose.screen.tools.TodayLuckyScreen
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImagesScreen
import com.careful.hyperfvm.compose.screen.dataCenter.clothing.ClothingCollectionScreen
import com.careful.hyperfvm.compose.screen.dataCenter.wings.WingCollectionScreen
import com.careful.hyperfvm.compose.screen.dataCenter.cookery.CookeryDetailScreen
import com.careful.hyperfvm.compose.screen.dataCenter.cookery.CookeryIndexScreen
import com.careful.hyperfvm.compose.screen.dataCenter.fraud.FraudListScreen
import com.careful.hyperfvm.compose.screen.dataCenter.fraud.IcuFraudScreen
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.LotteryOddsInfoScreen
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.OddsDisclosureIndexScreen
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.OddsDisclosureInfoScreen
import com.careful.hyperfvm.compose.screen.meishi.MeishiWechatScreen
import com.careful.hyperfvm.compose.screen.notification.NotificationInboxScreen
import com.careful.hyperfvm.compose.ui.LocalMainTabPage
import com.careful.hyperfvm.compose.ui.LocalOverlayBackdrop
import com.careful.hyperfvm.compose.ui.LocalRailContentInset
import com.careful.hyperfvm.compose.ui.LocalRailTitleAlpha
import com.careful.hyperfvm.compose.ui.isWideLayout
import com.careful.hyperfvm.compose.ui.rememberAppBlurBackdrop
import com.careful.hyperfvm.compose.ui.shouldExpandNavigationRail
import com.careful.hyperfvm.compose.ui.theme.HyperFVMTheme
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import com.careful.hyperfvm.compose.ui.theme.keyColorFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationRailState
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.edgeStroke
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.runtime.NavChange
import top.yukonga.miuix.kmp.nav.transition.NavGesture
import top.yukonga.miuix.kmp.nav.transition.NavRole
import top.yukonga.miuix.kmp.nav.transition.NavSettleSpec
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.pagerGestureOverride
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 悬浮导航栏「玻璃」样式使用的圆角，比默认胶囊更圆润。 */
private val GlassBarCornerRadius = 32.dp

/** 柔光玻璃底栏的左右边距：胶囊不贴屏幕边，与 demo 一致。 */
private val GlassBottomBarSidePadding = 24.dp

/**
 * 应用主题与根容器。
 *
 * [pendingRoute] 是外部入口（目前是下载通知）发起的导航请求：不为空时直接把对应页面
 * 压上返回栈，随后置回 null 消费掉。
 *
 * 提示统一走 [LocalToaster]：桌面端是 miuix Snackbar，Android 端直接弹 Toast。
 */
@Composable
fun HyperFVMApp(env: AppEnv, store: SettingsStore, pendingRoute: MutableStateFlow<Route?>) {
    val settings = store.settings
    // 界面缩放：只乘在 density.density 上，fontScale 保持系统的值。
    // 这样 dp 和 sp 一起缩放，而系统「字体大小」设置依旧叠加在上面。
    val systemDensity = LocalDensity.current
    val scaledDensity = remember(systemDensity, settings.uiScale) {
        Density(systemDensity.density * settings.uiScale, systemDensity.fontScale)
    }
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toaster = remember(env, snackbarState, scope) {
        if (env.capabilities.snackbarHints) {
            // 桌面端没有 Toast，用悬浮在底部的 Snackbar 代替。
            Toaster { message -> scope.launch { snackbarState.showSnackbar(message) } }
        } else {
            Toaster { message -> env.showToast(message) }
        }
    }
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        HyperFVMTheme(
            colorMode = settings.colorMode,
            keyColor = keyColorFor(settings.keyColorIndex),
            paletteStyle = settings.paletteStyle,
            colorSpec = settings.colorSpec,
        ) {
            CompositionLocalProvider(
                LocalAppSettings provides settings,
                LocalUpdateSettings provides store::update,
                LocalAppEnv provides env,
                LocalToaster provides toaster,
                // 超椭圆轮廓固定启用，不提供开关。运行时着色器不支持时 miuix 会自己回退到普通圆角。
                LocalSquircleEnabled provides true,
            ) {
                // 所有图片与概率公示数据都在数据包里。正式启动前先同步摸底：本地已装包
                // 就是 Ready，主界面首帧直接出，不会先闪一下「正在检查」；没装才是 Missing，
                // 由引导页接管整个界面。下载与索引建立继续交给 check 在后台跑。
                remember(env) { DataPackRepository.prime(env) }
                val packState by DataPackRepository.state.collectAsState()
                LaunchedEffect(Unit) { DataPackRepository.check(env) }
                // 只有本地缺包时才停在引导页；数据包更新走主界面里的二级页（Route.DataPackUpdate），
                // 下载期间的 Downloading / Preparing 状态不会把整页门禁重新拉起来。
                // 首次安装后停在「一切就绪」，用户点按钮才进主界面并播整页转场。
                val gateInitially = remember(env) { !DataPackRepository.isInstalled(env) }
                var gateActive by remember { mutableStateOf(gateInitially) }
                PackGate(
                    state = packState,
                    showMain = !gateActive,
                    animateEntry = gateInitially,
                    onDownload = { scope.launch { DataPackRepository.download(env) } },
                    onEnter = { gateActive = false },
                ) { modifier ->
                    Box(modifier) {
                        MainFrame(pendingRoute)
                        // Snackbar 宿主放在导航宿主之上：二级页面与图查看器展开时提示依旧可见。
                        // 底部留出一级页面的悬浮底栏高度，避免提示被遮住。
                        SnackbarHost(
                            state = snackbarState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(bottom = if (env.capabilities.snackbarHints) 92.dp else 0.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 数据包引导页 ⇄ 主界面。
 *
 * 用户点「进入」时的整页转场直接借 [NavDisplay] 的那套 [NavTransition]（设置里选的
 * miuix 滑动 / 跨活动两档），只是自己驱动一条 0→1 的栈顶深度：引导页是被覆盖的一层
 * （深度 top），主界面是从右侧压上来的一层（深度 top - 1），几何公式与二级页面 push
 * 完全一致，手感不会有出入。
 *
 * 日常启动（本次会话没出现过引导页）不播转场，直接换内容。
 */
@Composable
private fun PackGate(
    state: DataPackState,
    showMain: Boolean,
    animateEntry: Boolean,
    onDownload: () -> Unit,
    onEnter: () -> Unit,
    main: @Composable (Modifier) -> Unit,
) {
    val settings = LocalAppSettings.current
    val navTransition = if (settings.navTransitionStyle == 1) CrossActivityTransition else NavTransitions.MiuixDefault
    // 时长与曲线跟着这套转场自己的 motion 走（miuix 是短补间，跨活动是 450ms 的曲线）。
    val motion = remember(navTransition) { navTransition.motion.programmatic.toAnimationSpec() }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val layoutSize = LocalWindowInfo.current.containerSize

    // 0 = 引导页在栈顶，1 = 主界面在栈顶，与 NavDisplay 内部的 relativeDepth 同一口径。
    val top = remember { Animatable(0f) }
    var entryDone by remember { mutableStateOf(false) }
    LaunchedEffect(showMain) {
        if (!showMain || !animateEntry) return@LaunchedEffect
        top.animateTo(1f, motion)
        entryDone = true
    }

    // 引导页：被覆盖的一层，转场结束才撤掉，免得它的动态背景在后台继续跑。
    val setupScope = remember(navTransition, layoutDirection, density, layoutSize) {
        PackGateScope(
            depth = { top.value },
            roleOf = { d -> if (d > 0f) NavRole.Covered else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }
    // 主界面：压上来的一层。
    val mainScope = remember(navTransition, layoutDirection, density, layoutSize) {
        PackGateScope(
            depth = { top.value - 1f },
            roleOf = { d -> if (d < 0f) NavRole.Incoming else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 先画引导页，主界面后画：转场时压上来的一层盖在它上面。
        // 只有真的需要引导页（门禁未解除）或「点进入」的转场还没播完时才继续组合它，
        // 日常启动不经过引导页，不会在背后白跑一层动态背景。
        val setupVisible = !showMain || (animateEntry && !entryDone)
        if (setupVisible) {
            Box(modifier = with(navTransition) { Modifier.fillMaxSize().transformEntry(setupScope) }) {
                DataPackSetupScreen(
                    state = state,
                    onDownload = onDownload,
                    onEnter = onEnter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (showMain) {
            val modifier = if (animateEntry) {
                with(navTransition) { Modifier.fillMaxSize().transformEntry(mainScope) }
            } else {
                Modifier.fillMaxSize()
            }
            main(modifier)
        }
    }
}

/**
 * 把 [NavTransition] 从 NavDisplay 里借到普通布局中用：它只读 scope 上的深度和手势上下文，
 * 这里给一条由动画驱动的深度，其余按「一次到顶的 push」填默认值。
 */
private class PackGateScope(
    private val depth: () -> Float,
    private val roleOf: (Float) -> NavRole,
    override val layoutSize: IntSize,
    override val layoutDirection: LayoutDirection,
    override val density: Density,
) : NavTransitionScope {
    override val relativeDepth: Float get() = depth()
    override val role: NavRole get() = roleOf(relativeDepth)
    override val change: NavChange get() = NavChange.Push
    override val gesture: NavGesture? get() = null
}

/** NavMotion 给 settle 用的参数和 Compose 的 AnimationSpec 是同一套语义，直接换算。 */
private fun NavSettleSpec.toAnimationSpec(): AnimationSpec<Float> = when (this) {
    is NavSettleSpec.Spring -> spring(dampingRatio = dampingRatio, stiffness = stiffness)
    is NavSettleSpec.Tween -> tween(durationMillis = durationMillis, easing = easing)
}

/**
 * 应用根：只负责导航宿主。五个一级界面在 [Route.Main] 里由 Pager 承载，
 * 二级页面（如 [Route.About]）压在它上面，转场样式由设置决定。
 */
@Composable
private fun MainFrame(pendingRoute: MutableStateFlow<Route?>) {
    val settings = LocalAppSettings.current
    val env = LocalAppEnv.current
    val scope = rememberCoroutineScope()
    // 下载 / 准备期间锁住更新页的返回。用去重后的布尔流，不跟着进度字节重组整棵树；
    // 页面内部的进度状态由更新页自己收集。
    val updateLocked by DataPackRepository.running.collectAsState(initial = false)

    // 防御卡目录的拼音分节是静态数据：启动时先把全部分节算好，首次切到
    // 「防御卡」Tab、切换筛选时都不用再等 ICU 转写（几百张卡约两千个名字）。
    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) { CardCatalog.sectionsOf() }
    }
    // 用 rememberSaveable 而不是 remember：Activity 因配置变更重建（旋转、字号、语言）
    // 或进程被系统回收后，返回栈能从 Bundle 恢复，不会莫名掉回主界面。
    val backStack = rememberSaveable(saver = NavBackStackSaver) { navBackStackOf(Route.Main) }
    val navigator = remember(backStack) { Navigator(backStack) }
    // 外部入口指定的页面：入栈后立刻消费掉，重组或旋转都不会让它再跳一次。
    val requestedRoute by pendingRoute.collectAsState()
    LaunchedEffect(requestedRoute) {
        val route = requestedRoute ?: return@LaunchedEffect
        navigator.push(route)
        pendingRoute.value = null
    }
    // 从受支持的链接进来：由独立的透明中转页（MeishiLinkReceiverActivity）接手，
    // 弹层直接浮在来源应用上，不经过本界面。
    val navCornerRadius = rememberNavSystemCornerRadius()
    val backdropColor = MiuixTheme.colorScheme.surface
    val isDark = isInDarkTheme()
    val isCrossActivity = settings.navTransitionStyle == 1

    // 角标裁剪与背景变暗固定开启，不提供开关；两种转场只是参数取值不同。
    // 转场期间的输入拦截保持 demo 默认（关闭）。
    val effects = remember(navCornerRadius, isDark, isCrossActivity, backdropColor) {
        NavDisplayEffects(
            enableCornerClip = true,
            // AOSP 卡片会把整页缩小，四角都露出背景，所以半径兼底 32dp。
            cornerClipRadius = if (isCrossActivity && navCornerRadius <= 0.dp) 32.dp else navCornerRadius,
            cornerClipMode = if (isCrossActivity) NavCornerClipMode.All else NavCornerClipMode.Leading,
            dimAmount = if (isCrossActivity) {
                if (isDark) 0.8f else 0.2f
            } else {
                0.5f
            },
            blockInputDuringTransition = false,
            backdropColor = backdropColor,
        )
    }
    val transition = if (isCrossActivity) CrossActivityTransition else NavTransitions.MiuixDefault
    // 滑动返回是「交互」分组里的开关（默认开启，对应 miuix demo 的 Enable Swipe Back），
    // 方向是物理方向（不做 RTL 镜像），LTR 下左到右、RTL 下右到左；栈底页不可回退，
    // 手势自然不会触发。数据包更新页在栈顶、下载 / 准备进行中时临时关掉（不提供开关）。
    // 方向必须在这里算成一个值，NavDisplay 的 entry 参数只在 content 变化时重建，
    // 在 entry 里直接读状态永远不会生效。
    val swipeBackDirection = when {
        !settings.slideBackEnabled -> NavSwipeDirection.None
        navigator.current() == Route.DataPackUpdate && updateLocked -> NavSwipeDirection.None
        LocalLayoutDirection.current == LayoutDirection.Rtl -> NavSwipeDirection.RightToLeft
        else -> NavSwipeDirection.LeftToRight
    }

    CompositionLocalProvider(LocalNavigator provides navigator) {
        Box(modifier = Modifier.fillMaxSize()) {
            RootPopupHostLayer {
                NavDisplay(
                    backStack = navigator.backStack,
                    // 数据包更新下载中不允许退回仪表盘。失败（Error）后回到重试界面，
                    // 这时放行返回：网络一直不通也不至于把人困死在更新页。
                    onBack = {
                        val lockedHere = navigator.backStack.lastOrNull() == Route.DataPackUpdate && updateLocked
                        if (!lockedHere) navigator.pop()
                    },
                    transition = transition,
                    effects = effects,
                ) {
                    entry<Route.Main>(swipeDismiss = swipeBackDirection) { MainShell() }
                    entry<Route.MeishiWechat>(swipeDismiss = swipeBackDirection) {
                        MeishiWechatScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.NotificationInbox>(swipeDismiss = swipeBackDirection) {
                        NotificationInboxScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.About>(swipeDismiss = swipeBackDirection) { AboutScreen(onBack = { navigator.pop() }) }
                    entry<Route.ThemeSettings>(swipeDismiss = swipeBackDirection) {
                        ThemeSettingsScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.Announcement>(swipeDismiss = swipeBackDirection) {
                        AnnouncementScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.AnnouncementArchive>(swipeDismiss = swipeBackDirection) {
                        AnnouncementArchiveScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.AnnouncementArticle>(swipeDismiss = swipeBackDirection) { route ->
                        AnnouncementScreen(
                            articleCvId = route.cvId,
                            onBack = { navigator.pop() },
                        )
                    }
                    // 任意一条 B 站图文动态（巅峰对决的赛季规则 / 赛季奖励），
                    // 与公告页共用同一套解析与阅读界面。
                    entry<Route.BilibiliOpus>(swipeDismiss = swipeBackDirection) { route ->
                        AnnouncementScreen(
                            opusId = route.opusId,
                            title = route.title,
                            onBack = { navigator.pop() },
                        )
                    }
                    entry<Route.Permission>(swipeDismiss = swipeBackDirection) {
                        PermissionScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.CoContributorTeam>(swipeDismiss = swipeBackDirection) {
                        CoContributorTeamScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ThanksGame>(swipeDismiss = swipeBackDirection) {
                        ThanksGameScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ThanksApp>(swipeDismiss = swipeBackDirection) {
                        ThanksAppScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.TodayLucky>(swipeDismiss = swipeBackDirection) {
                        TodayLuckyScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ResourceCalculator>(swipeDismiss = swipeBackDirection) {
                        ResourceCalculatorScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.CardOddsCalculator>(swipeDismiss = swipeBackDirection) {
                        CardOddsCalculatorScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.OddsDisclosure>(swipeDismiss = swipeBackDirection) {
                        OddsDisclosureIndexScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.OddsDisclosureInfo>(swipeDismiss = swipeBackDirection) { route ->
                        OddsDisclosureInfoScreen(
                            categoryIndex = route.categoryIndex,
                            boxIndex = route.boxIndex,
                            onBack = { navigator.pop() },
                        )
                    }
                    entry<Route.LotteryOddsInfo>(swipeDismiss = swipeBackDirection) { route ->
                        LotteryOddsInfoScreen(
                            categoryIndex = route.categoryIndex,
                            drawIndex = route.drawIndex,
                            onBack = { navigator.pop() },
                        )
                    }
                    entry<Route.DataImages>(swipeDismiss = swipeBackDirection) {
                        DataImagesScreen(onBack = { navigator.pop() })
                    }
                    // 下载 / 准备期间的侧滑由 swipeBackDirection 统一关掉（见上面的取值）。
                    entry<Route.DataPackUpdate>(swipeDismiss = swipeBackDirection) {
                        // 进度状态在本页内部收集：只有这层跟着进度重组，仪表盘与其它页面不受影响。
                        val packState by DataPackRepository.state.collectAsState()
                        DataPackSetupScreen(
                            state = packState,
                            update = true,
                            onDownload = { scope.launch { DataPackRepository.download(env) } },
                            onEnter = { navigator.pop() },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    entry<Route.ClothingCollection>(swipeDismiss = swipeBackDirection) {
                        ClothingCollectionScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.WingCollection>(swipeDismiss = swipeBackDirection) {
                        WingCollectionScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.CookeryIndex>(swipeDismiss = swipeBackDirection) {
                        CookeryIndexScreen(onBack = { navigator.pop() })
                    }
                    // 单个食神谱的详情页（原底部弹层）：与卡详情页一样允许叠多层。
                    entry<Route.CookeryDetail>(swipeDismiss = swipeBackDirection) { route ->
                        CookeryDetailScreen(image = route.image, onBack = { navigator.pop() })
                    }
                    entry<Route.FraudList>(swipeDismiss = swipeBackDirection) {
                        FraudListScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.IcuFraud>(swipeDismiss = swipeBackDirection) { route ->
                        IcuFraudScreen(qq = route.qq, onBack = { navigator.pop() })
                    }
                    entry<Route.CardDetail>(swipeDismiss = swipeBackDirection) { route ->
                        CardDetailScreen(image = route.image, onBack = { navigator.pop() })
                    }
                }
            }

            // 仪表盘详情里点开的「米鼠的图」由它统一展示。它必须排在弹层宿主**外面**：
            // popupHost 画在整块 content 之上，留在里面会被挂在根 Scaffold 的弹层
            // （一级主页的底部弹层）盖住。放在这里能盖住弹层、悬浮底栏与所有二级页。
            DataImageViewerHostOverlay()
        }
    }
}

/**
 * 应用最外层 Scaffold：本身不画背景，只承载全局弹层宿主。
 *
 * miuix 的 OverlayDialog / OverlayBottomSheet 会渲染在「最外层 Scaffold」的 popupHost 里。
 * 页面内部的整窗取样层（[com.careful.hyperfvm.compose.ui.LocalOverlayBackdrop]）要录到
 * 顶栏与底栏，就必须让弹层宿主落在那一层外面，否则玻璃面板会采到自己（取样环栈溢出）。
 *
 * 内容铺在一层整窗 [Box] 里，调用方的导航宿主与覆盖层直接当兄弟叠放。
 */
@Composable
private fun RootPopupHostLayer(content: @Composable BoxScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        Box(modifier = Modifier.fillMaxSize(), content = content)
    }
}

/**
 * 一级界面骨架：宽屏留左侧导航栏，窄屏留底部导航栏。
 *
 * 宽屏的玻璃侧栏按 miuix 的约定做成浮层：它铺满整个窗口、画在页面之上，折叠时收成
 * 顶部居中的胶囊。所以宽屏下页面与侧栏不再分列——取样层挂在整窗上，页面也铺满整窗，
 * 只有页面内容按折叠进度向右让开，翻页时整页才从面板底下滑过（分列的写法下取样层被
 * 挤到侧栏右侧，面板左半采不到底图，会退化成一整块不透明的板，翻页内容也停在侧栏边缘）。
 */
@Composable
private fun MainShell() {
    val settings = LocalAppSettings.current
    val isWide = isWideLayout()
    val pagerState = rememberPagerState(pageCount = { MainTab.entries.size })
    // 顶栏/底栏/侧栏共用的取样层：它挂在内容区上，导航控件必须与内容区是兄弟节点。
    val contentBackdrop = rememberAppBlurBackdrop()

    if (!isWide) {
        MainPager(
            pagerState = pagerState,
            showBottomBar = true,
            backdrop = contentBackdrop,
        )
        return
    }

    val glassStyle = settings.isGlassStyle
    // 折叠状态提在这里：页面让位与标题淡出都要读它的 progress。两者都只在布局 / 绘制
    // 阶段读，折叠的每一帧只重排、重绘，不重组页面。
    val railState = rememberGlassNavigationRailState(initialExpanded = true)
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    // 玻璃侧栏自己会按系统栏 / 刘海收边，页面内容让位要把这段起始内缩一起算进去。
    val railStartInset = with(density) {
        WindowInsets.systemBars
            .union(WindowInsets.captionBar)
            .union(WindowInsets.displayCutout)
            .getLeft(density, layoutDirection)
            .toDp()
    }
    val glassRailWidth = GlassNavigationRailDefaults.ExpandedWidth + GlassNavigationRailDefaults.Margin
    // 轻透磨砂路线的侧栏宽度由 miuix 的 NavigationRail 自己决定，这里用同一组默认值让位。
    val legacyRailWidth = if (shouldExpandNavigationRail()) {
        NavigationRailDefaults.ExpandedWidth
    } else {
        NavigationRailDefaults.MinWidth
    }
    // 页面内容给侧栏让出的起始宽度：玻璃态跟折叠进度走，轻透磨砂是固定列宽。
    val railContentInset: () -> Dp = remember(
        glassStyle,
        railStartInset,
        glassRailWidth,
        legacyRailWidth,
        railState,
    ) {
        {
            if (glassStyle) {
                (railStartInset + glassRailWidth) * railState.progress
            } else {
                railStartInset + legacyRailWidth
            }
        }
    }
    // 收起后胶囊盖住的正是顶栏标题的位置，标题随展开进度淡出（demo 的做法）。
    val railTitleAlpha: () -> Float = remember(glassStyle, railState) {
        { if (glassStyle) railState.progress else 1f }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // 取样层铺满整窗：侧栏浮在页面之上，它采到的必须是面板底下的画面。
                // 页面本身也铺满整窗，只有内容在页面内部让位——翻页时整页才滑得进玻璃底下，
                // 不会被截在侧栏右边缘（侧栏右边缘那条硬线就是这么来的）。
                .then(if (contentBackdrop != null) Modifier.layerBackdrop(contentBackdrop) else Modifier),
        ) {
            CompositionLocalProvider(
                LocalRailContentInset provides railContentInset,
                LocalRailTitleAlpha provides railTitleAlpha,
                // 宽屏的整窗取样层包住整块页面（含顶栏），直接给弹层用；
                // 侧栏是它的兄弟节点，不在录制范围内，弹层盖到侧栏时采样不到——可接受。
                LocalOverlayBackdrop provides contentBackdrop,
            ) {
                MainPager(
                    pagerState = pagerState,
                    showBottomBar = false,
                    // 取样层由上面这层整窗接管，页面自己不必再录一层。
                    backdrop = null,
                )
            }
        }
        // 侧栏与取样层是兄弟节点：它画在页面之上，取样不会录到自己。
        // 主题风格切换时侧栏跟顶栏、底栏一起淡入淡出。
        Crossfade(
            targetState = glassStyle,
            animationSpec = tween(ThemeStyleFadeMillis),
            label = "mainNavigationRailStyle",
        ) { glass ->
            if (glass) {
                MainGlassNavigationRail(
                    pagerState = pagerState,
                    backdrop = contentBackdrop,
                    state = railState,
                )
            } else {
                MainNavigationRail(pagerState)
            }
        }
    }
}

@Composable
private fun MainPager(
    pagerState: PagerState,
    showBottomBar: Boolean,
    backdrop: LayerBackdrop?,
) {
    val settings = LocalAppSettings.current
    // 跨轴拦截模式下，页面竖向滚动时横向滑动照样能翻页；它接管了全部触摸拖动，
    // 所以原生翻页手势（userScrollEnabled）必须一起关掉，否则两边会抢同一串拖动。
    // 设置里只保留「默认 / 跨轴拦截」两档；旧版本存下的 iOS 风格值（2）一并落到「默认」。
    val interceptionMode = PagerInterceptionMode.entries[
        settings.pagerInterceptionMode.coerceIn(0, PagerInterceptionMode.entries.lastIndex),
    ]
    val crossAxis = interceptionMode == PagerInterceptionMode.CrossAxis
    val pagerFlingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = PagerNavigationSpringSpec,
    )
    val nativeConnection = PagerDefaults.pageNestedScrollConnection(pagerState, Orientation.Horizontal)
    // 取样层由 [MainShell] 统一创建，底栏/侧栏与内容区是兄弟节点：一旦把底栏套在 Scaffold 外面，
    // 底栏就成了被采样内容的一部分，记录中的图层会引用自己，RenderThread 会无限递归到栈溢出。
    val pagerBackdrop = backdrop
    // 弹层整窗层：包住整个 Scaffold（顶栏 + 底栏 + 全部页面）。玻璃对话框渲染在最外层
    // Scaffold 的 popupHost 里，位于这一层之外，所以不会采到自己；底部弹层默认挂在本页
    // Scaffold 里，改用内容区层取样（见 AppBottomSheet），不碰这一层；
    // 宽屏时 [MainShell] 已经提供了整窗取样层，这里不再重复录制。
    val outerOverlayBackdrop = LocalOverlayBackdrop.current
    val windowBackdrop = if (outerOverlayBackdrop == null && settings.isGlassStyle) {
        rememberAppBlurBackdrop()
    } else {
        null
    }

    CompositionLocalProvider(LocalOverlayBackdrop provides (windowBackdrop ?: outerOverlayBackdrop)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (windowBackdrop != null) Modifier.layerBackdrop(windowBackdrop) else Modifier),
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    if (showBottomBar) {
                        MainBottomBar(pagerState = pagerState, backdrop = pagerBackdrop)
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (pagerBackdrop != null) Modifier.layerBackdrop(pagerBackdrop) else Modifier,
                        ),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .pagerGestureOverride(
                                pagerState = pagerState,
                                flingBehavior = pagerFlingBehavior,
                                mode = interceptionMode,
                                enabled = settings.pageUserScroll,
                            ),
                        userScrollEnabled = settings.pageUserScroll && !crossAxis,
                        pageNestedScrollConnection = if (crossAxis) PagerGestureNestedScrollConnection else nativeConnection,
                        verticalAlignment = Alignment.Top,
                        flingBehavior = pagerFlingBehavior,
                    ) { page ->
                        val railInset = LocalRailContentInset.current
                        // 玻璃侧栏浮在页面之上：页面必须铺满整窗，否则取样层、背景与顶栏模糊带
                        // 都会被裁在侧栏右边缘，模糊带左侧就多出一条竖线。让位交给页面内部
                        // （[ScreenScaffold] 读同一个值缩内容与顶栏内容）。
                        // 轻透磨砂的侧栏是一列实体栏，整页从它右侧开始铺。
                        val pageModifier = if (settings.isGlassStyle) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier.fillMaxSize().railContentInset(railInset)
                        }
                        Box(modifier = pageModifier) {
                            val contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
                            // 一级主页的底栏在这一层：弹层必须改挂最外层 Scaffold，
                            // 否则会被底栏压住（见 AppBottomSheet / LocalMainTabPage）。
                            CompositionLocalProvider(LocalMainTabPage provides true) {
                                when (MainTab.entries[page]) {
                                    MainTab.Dashboard -> DashboardScreen(contentPadding)
                                    MainTab.DefenseCard -> DefenseCardScreen(contentPadding)
                                    MainTab.DataCenter -> DataCenterScreen(contentPadding)
                                    MainTab.Tools -> ToolsScreen(contentPadding)
                                    MainTab.Settings -> SettingsScreen(contentPadding)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 整页给固定侧栏让出的起始宽度（轻透磨砂专用）。
 *
 * 侧栏是一列实体栏，页面从它右侧开始铺。玻璃侧栏浮在页面之上，不用这个修饰符——
 * 页面铺满整窗，只有内容与顶栏内容让位（见 ScreenScaffold 的 railContentInset）。
 * 宽度在布局阶段读，侧栏折叠的每一帧只重排、不重组。
 */
private fun Modifier.railContentInset(inset: () -> Dp): Modifier = layout { measurable, constraints ->
    val width = inset().roundToPx().coerceIn(0, constraints.maxWidth)
    val placeable = measurable.measure(
        constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth - width),
    )
    // 宽度保持整窗，高度跟子节点走：包的是 fillMaxSize 的页面时二者本来就相等，
    // 与 ScreenScaffold 里的同名修饰符保持一致，避免约束不紧时把节点撑高。
    layout(constraints.maxWidth, placeable.height.coerceAtLeast(constraints.minHeight)) {
        placeable.place(width, 0)
    }
}

@Composable
private fun MainNavigationRail(pagerState: PagerState) {
    val scope = rememberCoroutineScope()
    val expanded = shouldExpandNavigationRail()
    val current = pagerState.targetPage

    NavigationRail(expanded = expanded) {
        MainTab.entries.forEachIndexed { index, tab ->
            NavigationRailItem(
                selected = current == index,
                onClick = { scope.launch { pagerState.springAnimateToPage(index) } },
                icon = tab.icon,
                label = tab.label,
            )
        }
    }
}

/** 柔光玻璃路线：浮层侧栏，内置折叠按钮，收起后变成顶部居中的胶囊（与 demo 一致）。 */
@Composable
private fun MainGlassNavigationRail(
    pagerState: PagerState,
    backdrop: LayerBackdrop?,
    state: GlassNavigationRailState,
) {
    val scope = rememberCoroutineScope()
    GlassNavigationRail(
        items = GlassNavigationItems,
        selectedIndex = pagerState.targetPage,
        onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
        backdrop = backdrop,
        state = state,
        expandContentDescription = "展开侧栏",
        collapseContentDescription = "收起侧栏",
    )
}

/** 一级导航的导航项，顺序与 [MainTab] 一致；枚举不变，所以只求值一次。 */
private val NavigationItems: List<NavigationItem> =
    MainTab.entries.map { NavigationItem(label = it.label, icon = it.icon) }

/** 柔光玻璃导航栏的导航项，顺序与 [MainTab] 一致；图标用 28dp 的 Glass 集。 */
private val GlassNavigationItems: List<GlassNavigationItem> =
    MainTab.entries.map { GlassNavigationItem(icon = it.glassIcon, label = it.label) }

/**
 * 底栏的四种实现，切换时整体淡入淡出。
 *
 * 柔光玻璃的「默认」是 OS4 玻璃胶囊；「液态玻璃」两档与轻透磨砂共用同一套实现，
 * 磨砂路线下则按悬浮开关落「高光描边」胶囊或贴底导航栏。
 */
private enum class MainBottomBarKind { GlassCapsule, LiquidGlass, Floating, Flat }

@Composable
private fun MainBottomBar(pagerState: PagerState, backdrop: LayerBackdrop?) {
    val settings = LocalAppSettings.current
    // 柔光玻璃固定使用悬浮底栏（设置页那行开关只展示状态），所以玻璃下不再看
    // useFloatingNavigationBar；选择结果只决定胶囊用哪套外观。
    val floating = settings.isGlassStyle || settings.useFloatingNavigationBar
    val kind = when {
        settings.isGlassStyle && !settings.isLiquidGlassBar -> MainBottomBarKind.GlassCapsule
        floating && settings.isLiquidGlassBar -> MainBottomBarKind.LiquidGlass
        floating -> MainBottomBarKind.Floating
        else -> MainBottomBarKind.Flat
    }
    // 切换样式时底栏整体淡入淡出。这里不能用 Crossfade：各档的胶囊高度不同（玻璃 54dp，
    // 磨砂浮动 52dp、液态玻璃 64dp，再叠上各自的底部安全区），而 Crossfade 的过渡容器取两档中较大的
    // 尺寸、子项默认顶部对齐——矮的那档先被顶在上方，淡出结束瞬间容器收缩，看起来就是「先偏高、
    // 再猛然掉下去一截」。
    //
    // AnimatedContent 把子项统一贴底对齐：底栏在整个过渡里始终贴着屏幕底部不动，只有容器的
    // 顶部边界随尺寸动画平滑升降（表现为内容区底部留白渐变），配合 clip = false 不让高的那档被裁切。
    AnimatedContent(
        targetState = kind,
        transitionSpec = {
            (fadeIn(tween(ThemeStyleFadeMillis)) togetherWith fadeOut(tween(ThemeStyleFadeMillis)))
                .using(SizeTransform(clip = false) { _, _ -> tween(ThemeStyleFadeMillis) })
        },
        contentAlignment = Alignment.BottomCenter,
        label = "mainBottomBarStyle",
    ) { barKind ->
        when (barKind) {
            MainBottomBarKind.GlassCapsule -> MainGlassBottomBar(pagerState = pagerState, backdrop = backdrop)
            MainBottomBarKind.LiquidGlass -> MainLiquidGlassBottomBar(pagerState = pagerState, backdrop = backdrop)
            MainBottomBarKind.Floating -> MainFloatingBottomBar(pagerState = pagerState, backdrop = backdrop)
            MainBottomBarKind.Flat -> MainFlatBottomBar(pagerState = pagerState, backdrop = backdrop)
        }
    }
}

/** 柔光玻璃路线的「默认」悬浮样式：固定为 OS4 的悬浮胶囊；「液态玻璃」两档走 [MainLiquidGlassBottomBar]。 */
@Composable
private fun MainGlassBottomBar(pagerState: PagerState, backdrop: LayerBackdrop?) {
    val scope = rememberCoroutineScope()
    GlassNavigationBar(
        items = GlassNavigationItems,
        selectedIndex = pagerState.targetPage,
        onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
        backdrop = backdrop,
        // 玻璃胶囊不贴边：与 demo 一致，左右各留 24dp。
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GlassBottomBarSidePadding),
    )
}

/**
 * 液态玻璃底栏：高级材质开时是玻璃材质，关掉（或设备不支持着色器）时退成滑块。
 * 柔光玻璃与轻透磨砂共用这一套，只是玻璃下高级材质必然开着、backdrop 必然可用。
 */
@Composable
private fun MainLiquidGlassBottomBar(pagerState: PagerState, backdrop: LayerBackdrop?) {
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()
    val blurActive = settings.enableBlur && backdrop != null
    IosLiquidGlassNavigationBar(
        items = NavigationItems,
        selectedIndex = pagerState.targetPage,
        onItemClick = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
        backdrop = backdrop,
        isBlurActive = blurActive,
        // 只有高级材质真的生效时才有「Q弹」这一档；关掉时一律退回滑块的常规手感。
        bouncy = blurActive && settings.isBouncyGlassBar,
    )
}

/** 轻透磨砂的悬浮底栏：高级材质开是高光描边，关是实色默认栏。 */
@Composable
private fun MainFloatingBottomBar(pagerState: PagerState, backdrop: LayerBackdrop?) {
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()
    FloatingBottomBar(
        // 高级材质关掉时没有模糊层，底栏退回实色。
        backdrop = backdrop?.takeIf { settings.enableBlur },
        current = pagerState.targetPage,
        onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
    )
}

/** 轻透磨砂的贴底导航栏：高级材质开时走模糊，关时是 surface 实色栏。 */
@Composable
private fun MainFlatBottomBar(pagerState: PagerState, backdrop: LayerBackdrop?) {
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()
    val current = pagerState.targetPage
    // 高级材质开且拿得到取样层才铺模糊，否则退回 surface 实色栏。
    val blurBackdrop = backdrop?.takeIf { settings.enableBlur }
    val barColor = if (blurBackdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface

    NavigationBar(
        modifier = if (blurBackdrop != null) {
            Modifier.textureBlur(
                backdrop = blurBackdrop,
                shape = RectangleShape,
                blurRadius = 25f,
                colors = BlurDefaults.blurColors(
                    blendColors = listOf(
                        BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(0.8f)),
                    ),
                ),
            )
        } else {
            Modifier
        },
        color = barColor,
        mode = NavigationBarDisplayMode.entries[settings.navigationBarMode],
    ) {
        MainTab.entries.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = current == index,
                onClick = { scope.launch { pagerState.springAnimateToPage(index) } },
                icon = tab.icon,
                label = tab.label,
            )
        }
    }
}

@Composable
private fun FloatingBottomBar(
    backdrop: LayerBackdrop?,
    current: Int,
    onSelect: (Int) -> Unit,
) {
    val blurActive = backdrop != null
    // 模糊开启时固定用高光描边：更圆的角、描边高光、底色更透；关闭时退回 miuix 的实色默认栏。
    val cornerRadius = if (blurActive) GlassBarCornerRadius else FloatingToolbarDefaults.CornerRadius
    val shape = RoundedCornerShape(cornerRadius)
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surfaceContainer
    // 模糊开启时固定用玻璃材质的高光描边，等价于旧版 Highlight.GlassStrokeMiddle*。
    val stroke = if (isInDarkTheme()) GlassEdgeStrokes.MiddleDark else GlassEdgeStrokes.MiddleLight

    Box(modifier = Modifier.fillMaxWidth()) {
        FloatingNavigationBar(
            modifier = if (blurActive) {
                Modifier
                    .textureBlur(
                        backdrop = backdrop,
                        shape = shape,
                        blurRadius = 25f,
                        colors = BlurDefaults.blurColors(
                            blendColors = listOf(
                                BlendColorEntry(
                                    color = MiuixTheme.colorScheme.surfaceContainer.copy(0.45f),
                                ),
                            ),
                        ),
                    )
                    .edgeStroke(shape = shape, stroke = stroke)
            } else {
                Modifier
            },
            color = barColor,
            cornerRadius = cornerRadius,
            // 悬浮位置固定居中，不再提供菜单。
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MainTab.entries.forEachIndexed { index, tab ->
                FloatingNavigationBarItem(
                    selected = current == index,
                    onClick = { onSelect(index) },
                    icon = tab.icon,
                    label = tab.label,
                )
            }
        }
    }
}

