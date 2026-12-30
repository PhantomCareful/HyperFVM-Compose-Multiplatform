package com.careful.hyperfvm.compose

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.careful.hyperfvm.compose.component.effect.BgEffectBackground
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerHostOverlay
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.data.datapack.DataPackState
import com.careful.hyperfvm.compose.screen.datapack.DataPackSetupScreen
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.Toaster
import com.careful.hyperfvm.compose.platform.registerBilibiliRoutes
import com.careful.hyperfvm.compose.platform.supportsExpansionTransition
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRefresher
import com.careful.hyperfvm.compose.data.image.DataImageStore
import com.careful.hyperfvm.compose.data.image.DataImageUpdateChecker
import com.careful.hyperfvm.compose.data.oobe.OobeStore
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.LocalUpdateSettings
import com.careful.hyperfvm.compose.data.settings.SettingsStore
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.settings.isSlideBackEffective
import com.careful.hyperfvm.compose.data.startup.MainEntryGate
import com.careful.hyperfvm.compose.data.update.OptionalAppUpdateEntry
import com.careful.hyperfvm.compose.navigation.CrossActivityTransition
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.MainTab
import com.careful.hyperfvm.compose.navigation.MainTabSlot
import com.careful.hyperfvm.compose.navigation.MainTabSlots
import com.careful.hyperfvm.compose.navigation.NavBackStackSaver
import com.careful.hyperfvm.compose.navigation.Navigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.platform.LocalRenderWarmup
import com.careful.hyperfvm.compose.platform.RenderWarmup
import com.careful.hyperfvm.compose.platform.isRenderWarmupActive
import com.careful.hyperfvm.compose.platform.rememberAppResumeTick
import com.careful.hyperfvm.compose.screen.about.AboutScreen
import com.careful.hyperfvm.compose.screen.about.CoContributorTeamScreen
import com.careful.hyperfvm.compose.screen.about.OpenSourceLicensesScreen
import com.careful.hyperfvm.compose.screen.about.ThanksAppScreen
import com.careful.hyperfvm.compose.screen.about.ThanksGameScreen
import com.careful.hyperfvm.compose.screen.cardCatalog.LocalCardCatalogFilter
import com.careful.hyperfvm.compose.screen.cardCatalog.rememberCardCatalogFilterState
import com.careful.hyperfvm.compose.screen.cardDetail.AmplifierRosterScreen
import com.careful.hyperfvm.compose.screen.cardDetail.CardDetailScreen
import com.careful.hyperfvm.compose.screen.DashboardScreen
import com.careful.hyperfvm.compose.screen.DefenseCardScreen
import com.careful.hyperfvm.compose.screen.settings.PermissionScreen
import com.careful.hyperfvm.compose.screen.settings.ThemeSettingsScreen
import com.careful.hyperfvm.compose.screen.SettingsScreen
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.screen.ToolsScreen
import com.careful.hyperfvm.compose.screen.tools.CardOddsCalculatorScreen
import com.careful.hyperfvm.compose.screen.tools.ResourceCalculatorScreen
import com.careful.hyperfvm.compose.screen.tools.TodayLuckyScreen
import com.careful.hyperfvm.compose.screen.tools.avatar.DressUpScreen
import com.careful.hyperfvm.compose.screen.tools.avatar.WardrobeScreen
import com.careful.hyperfvm.compose.screen.tools.decomposeCalculator.DecomposeCalculatorIndexScreen
import com.careful.hyperfvm.compose.screen.tools.decomposeCalculator.DecomposeCalculatorScreen
import com.careful.hyperfvm.compose.screen.web.DataStationScreen
import com.careful.hyperfvm.compose.screen.web.InAppBrowserScreen
import com.careful.hyperfvm.compose.screen.dataCenter.dataImages.DataImageCategoryScreen
import com.careful.hyperfvm.compose.screen.dataCenter.accessories.NecklaceRingCollectionScreen
import com.careful.hyperfvm.compose.screen.dataCenter.badges.BadgeCollectionScreen
import com.careful.hyperfvm.compose.screen.dataCenter.clothing.ClothingCollectionScreen
import com.careful.hyperfvm.compose.screen.dataCenter.wedding.WeddingScreen
import com.careful.hyperfvm.compose.screen.dataCenter.wings.WingCollectionScreen
import com.careful.hyperfvm.compose.screen.dataCenter.cookery.CookeryDetailScreen
import com.careful.hyperfvm.compose.screen.dataCenter.cookery.CookeryIndexScreen
import com.careful.hyperfvm.compose.screen.dataCenter.fraud.FraudListScreen
import com.careful.hyperfvm.compose.screen.dataCenter.fraud.IcuFraudScreen
import com.careful.hyperfvm.compose.screen.dataCenter.honorHall.HonorRankScreen
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.LotteryOddsInfoScreen
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.OddsDisclosureIndexScreen
import com.careful.hyperfvm.compose.screen.dataCenter.oddsDisclosure.OddsDisclosureInfoScreen
import com.careful.hyperfvm.compose.screen.dataCenter.weaponGem.WeaponDetailScreen
import com.careful.hyperfvm.compose.screen.dataCenter.weaponGem.WeaponGemIndexScreen
import com.careful.hyperfvm.compose.screen.foodContest.FoodContestScreen
import com.careful.hyperfvm.compose.screen.holidayDeals.DailyRechargeScreen
import com.careful.hyperfvm.compose.screen.holidayDeals.ExchangeListScreen
import com.careful.hyperfvm.compose.screen.holidayDeals.SingleRechargeScreen
import com.careful.hyperfvm.compose.screen.holidayDeals.WeeklyRechargeScreen
import com.careful.hyperfvm.compose.screen.limitShop.LimitShopScreen
import com.careful.hyperfvm.compose.screen.luckyEgg.LuckyEggAwardScreen
import com.careful.hyperfvm.compose.screen.luckyEgg.LuckyEggRewardListScreen
import com.careful.hyperfvm.compose.screen.meishi.MeishiWechatScreen
import com.careful.hyperfvm.compose.screen.newYear.ExchangeShopScreen
import com.careful.hyperfvm.compose.screen.newYear.LimitedGiftScreen
import com.careful.hyperfvm.compose.screen.newYear.LuckyDrawScreen
import com.careful.hyperfvm.compose.screen.newYear.PopularityRewardScreen
import com.careful.hyperfvm.compose.screen.notification.NotificationInboxScreen
import com.careful.hyperfvm.compose.screen.oobe.OobeExpandReveal
import com.careful.hyperfvm.compose.screen.oobe.OobeFlow
import com.careful.hyperfvm.compose.screen.scoreShop.ScoreShopScreen
import com.careful.hyperfvm.compose.screen.totalPay.TotalPayScreen
import com.careful.hyperfvm.compose.screen.vip.VipScreen
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.ic_rodent
import com.careful.hyperfvm.compose.shared.ic_splash_branding
import com.careful.hyperfvm.compose.ui.AppBottomBar
import com.careful.hyperfvm.compose.ui.AppBottomBarItem
import com.careful.hyperfvm.compose.ui.AppNavBadge
import com.careful.hyperfvm.compose.ui.GlassMenuHost
import com.careful.hyperfvm.compose.ui.GlassMenuHostState
import com.careful.hyperfvm.compose.ui.LocalBackStackDepth
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.LocalGlassMenuHost
import com.careful.hyperfvm.compose.ui.LocalMainTabPage
import com.careful.hyperfvm.compose.ui.LocalOverlayBackdrop
import com.careful.hyperfvm.compose.ui.LocalRailContentInset
import com.careful.hyperfvm.compose.ui.LocalRailTitleAlpha
import com.careful.hyperfvm.compose.ui.RootOverlayBackHandler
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
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationRailState
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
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
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionScope
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.pagerGestureOverride
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/**
 * 应用主题与根容器。
 *
 * [pendingRoute] 是外部入口（目前是下载通知）发起的导航请求：不为空时直接把对应页面
 * 压上返回栈，随后置回 null 消费掉。
 *
 * 提示统一走 [LocalToaster]：桌面端是 miuix Snackbar，Android 端直接弹 Toast。
 */
@Composable
fun HyperFVMApp(
    env: AppEnv,
    store: SettingsStore,
    pendingRoute: MutableStateFlow<Route?>,
    onBootComplete: () -> Unit = {},
) {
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
                // 就是 Ready，主界面首帧直接出，不会先闪一下「正在检查」；没装才是 Missing。
                // 桌面端图片索引交给 check 在后台建，窗口与启动页不用等列目录。
                remember(env) { DataPackRepository.prime(env) }
                val packState by DataPackRepository.state.collectAsState()
                // 首次启动（或引导版本升级）先走 OOBE：流程里内嵌主题设置与数据包下载，
                // 走完最后一页点「开启新世界」才落盘完成标记；中途退出重进仍从欢迎页开始。
                val oobePending = remember(env) { OobeStore.isPending(env) }
                var oobeActive by remember(env) { mutableStateOf(oobePending) }
                // OOBE 期间一直关上主界面闸门：从流程开始到「开启新世界」的转场动画完全结束
                // （oobeActive 置 false、本效果撤出组合）才放行。这样数据包下载完后的后台索引
                // 准备、仪表盘刷新都不会抢转场，进度卡也不会在转场途中弹出来。
                if (oobeActive) {
                    DisposableEffect(Unit) {
                        MainEntryGate.hold()
                        onDispose { MainEntryGate.release() }
                    }
                }
                LaunchedEffect(Unit) { DataPackRepository.check(env) }
                // 根布局销毁时兜底放行主界面闸门：转场被中途打断也不会让刷新一直挂起。
                DisposableEffect(Unit) {
                    onDispose { MainEntryGate.forceRelease() }
                }
                // 主界面挂载标记：平时与 OOBE 互斥（OOBE 期间不组合，不跑目录预热与后台任务）；
                // OOBE 结束点「开启新世界」时提前挂到 OOBE 上层，由 [OobeExpandReveal] 从按钮矩形展开
                // 盖上来，或按全局转场样式把主界面推上来。
                var mainMounted by remember(env) { mutableStateOf(!oobePending) }
                // 主界面一镜到底展开的源矩形（「开启新世界」按钮的根坐标）；null 表示不播动画、直接透传。
                var mainReveal by remember { mutableStateOf<Rect?>(null) }
                // OOBE 结束走向主界面的非一镜到底转场：与启动 / 数据包门禁同一套 GateTransitionScope，
                // 主界面从右侧压上来、OOBE 被覆盖后退（默认 → miuix 默认滑动，安卓原生 → 跨活动）。
                var oobeExiting by remember { mutableStateOf(false) }
                // 本地缺包时的两种流程（仅 OOBE 之外）：
                // - 运行启动预热（Windows 开高级材质）：启动转场直接以数据包引导页为目标层，
                //   预热完成后从启动页滑到引导页，不会先露出主界面再推引导页；点「开启新世界」后
                //   引导页右滑退出露出主界面。启动不必等网络与解压；
                // - 其它情况（Android / Windows 关闭高级材质）：引导页先接管整页，点「开启新世界」
                //   后主界面再推入。数据包更新仍走主界面里的二级页（Route.DataPackUpdate）。
                var packInstalled by remember(env) { mutableStateOf(DataPackRepository.isInstalled(env)) }
                val warmupActive = remember { isRenderWarmupActive(settings) }
                var gateActive by remember { mutableStateOf(!oobeActive && !packInstalled) }
                val downloadPack: () -> Unit = { scope.launch { DataPackRepository.download(env) } }
                val enterMain: () -> Unit = { gateActive = false }
                // OOBE 结束转场的选择：一镜到底走 [OobeExpandReveal]（需设备支持且拿到按钮矩形），
                // 其余情况按全局转场样式里可用的两档 push（安卓原生 → 跨活动，默认与
                // Android 12 及更早的一镜到底 → miuix 默认滑动）。
                val oobeNavTransition = if (settings.navTransitionStyle == 1) CrossActivityTransition else NavTransitions.MiuixDefault
                val oobeExitMotion = remember(oobeNavTransition) { oobeNavTransition.motion.programmatic.toAnimationSpec() }
                val oobeDensity = LocalDensity.current
                val oobeLayoutDirection = LocalLayoutDirection.current
                val oobeLayoutSize = LocalWindowInfo.current.containerSize
                // 0 = OOBE 在栈顶，1 = 主界面在栈顶，与 StartupGate / PackGate 同一口径。
                val oobeExitTop = remember { Animatable(0f) }
                // 被覆盖的一层（push 时留在下面、轻微后退）：OOBE。
                val oobeCoveredScope = remember(oobeNavTransition, oobeLayoutDirection, oobeDensity, oobeLayoutSize) {
                    GateTransitionScope(
                        depth = { oobeExitTop.value },
                        roleOf = { d -> if (d > 0f) NavRole.Covered else NavRole.Top },
                        layoutSize = oobeLayoutSize,
                        layoutDirection = oobeLayoutDirection,
                        density = oobeDensity,
                    )
                }
                // 压上来的一层（从右侧进入）：主界面。
                val oobeIncomingScope = remember(oobeNavTransition, oobeLayoutDirection, oobeDensity, oobeLayoutSize) {
                    GateTransitionScope(
                        depth = { oobeExitTop.value - 1f },
                        roleOf = { d -> if (d < 0f) NavRole.Incoming else NavRole.Top },
                        layoutSize = oobeLayoutSize,
                        layoutDirection = oobeLayoutDirection,
                        density = oobeDensity,
                    )
                }
                LaunchedEffect(oobeExiting) {
                    if (!oobeExiting) return@LaunchedEffect
                    oobeExitTop.snapTo(0f)
                    try {
                        oobeExitTop.animateTo(1f, oobeExitMotion)
                    } finally {
                        // 转场结束（或被中断）后 oobeActive 置 false，上面的闸门效果随之释放主界面。
                        oobeActive = false
                        oobeExiting = false
                    }
                }
                // OOBE 完成：写完成标记并放行主界面。走到这里时数据包必然已就绪
                // （最后一页就是数据包页的「一切就绪」），直接按已装包处理，不会再落回缺包门禁。
                // 「开启新世界」按钮带上的矩形在「一镜到底」档且设备支持时走 [OobeExpandReveal] 展开，
                // 展开结束才卸掉 OOBE；其余两档按全局转场样式把主界面 push 上来，转场结束再卸 OOBE。
                val finishOobe: (Rect) -> Unit = { rect ->
                    // 转场已经开始（或已完成）时忽略重复点击，避免闸门计数多挂一次。
                    if (!oobeExiting && mainReveal == null) {
                        OobeStore.markCompleted(env)
                        packInstalled = true
                        gateActive = false
                        // 主界面即将挂载：OOBE 期间闸门一直关着，刷新与索引构建等转场动画结束后再开始。
                        mainMounted = true
                        if (settings.navTransitionStyle == 2 && supportsExpansionTransition && !rect.isEmpty) {
                            mainReveal = rect
                        } else {
                            oobeExiting = true
                        }
                    }
                }
                PackGate(
                    state = packState,
                    setupActive = gateActive,
                    setupFirst = !oobeActive && !packInstalled && !warmupActive,
                    onDownload = downloadPack,
                    onEnter = enterMain,
                ) { modifier ->
                    StartupGate(
                        packState = packState,
                        setupOnStartup = !oobeActive && !packInstalled && warmupActive,
                        setupActive = gateActive,
                        snackbarState = snackbarState,
                        modifier = modifier,
                        onDownload = downloadPack,
                        onEnter = enterMain,
                        onBootComplete = onBootComplete,
                    ) {
                        // OOBE 期间主界面不组合（不跑目录预热与后台任务）；结束时主界面先挂到
                        // OOBE 上层：一镜到底由 [OobeExpandReveal] 从按钮矩形展开，展开完毕再卸底层
                        // OOBE；其余两档按全局转场样式 push，转场完毕再卸。
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (oobeActive) {
                                // 走非一镜到底转场时，OOBE 作为被覆盖层跟着全局转场 motion 后退。
                                Box(
                                    modifier = if (oobeExiting) {
                                        with(oobeNavTransition) {
                                            Modifier.fillMaxSize().transformEntry(oobeCoveredScope)
                                        }
                                    } else {
                                        Modifier.fillMaxSize()
                                    },
                                ) {
                                    OobeFlow(onDownload = downloadPack, onFinished = finishOobe)
                                }
                            }
                            if (mainMounted) {
                                // 主界面平时直接透传（源矩形为 null）；push 转场时作为压上来的一层。
                                val mainModifier = if (oobeExiting) {
                                    with(oobeNavTransition) {
                                        Modifier.fillMaxSize().transformEntry(oobeIncomingScope)
                                    }
                                } else {
                                    Modifier.fillMaxSize()
                                }
                                OobeExpandReveal(
                                    source = mainReveal,
                                    containerColor = MiuixTheme.colorScheme.surface,
                                    onFinished = {
                                        oobeActive = false
                                        mainReveal = null
                                    },
                                    modifier = mainModifier,
                                ) {
                                    MainFrame(pendingRoute)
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
 * 启动遮挡与启动完成转场。
 *
 * 首帧先单独画启动层：运行预热（Windows OpenGL + 高级材质）时是带进度条的 [StartupCover]，
 * 其余情况（Android、关闭高级材质的桌面端）是精简的 [SplashCover]（miuix 背景色 + 图标）。
 * 启动层完成使命后借设置里的全局转场（miuix 滑动 / 跨活动两档；「一镜到底」在门禁里
 * 没有导航锚点，同样退回 miuix 滑动）把目标层压上来，手感与数据包引导页进入主界面一致。
 * 缺包且运行预热时（[setupOnStartup]）目标层直接是数据包引导页，不经过主界面：
 * 启动页一步滑到引导页，用户点「开启新世界」后引导页再右滑退出，露出垫在下面的主界面。
 * 纯 splash 路径（非预热）在挂上主界面后等它画出首帧、并至少展示一段时间，然后启动页淡出、
 * 露出垫在下面的主界面（对齐系统启动画面原本的淡出退场手感）。
 *
 * [main] 是启动转场要盖向的目标层：日常是主界面，OOBE 期间是引导流程。
 */
@Composable
private fun StartupGate(
    packState: DataPackState,
    setupOnStartup: Boolean,
    setupActive: Boolean,
    snackbarState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onDownload: () -> Unit = {},
    onEnter: () -> Unit = {},
    onBootComplete: () -> Unit = {},
    main: @Composable () -> Unit,
) {
    val settings = LocalAppSettings.current
    val env = LocalAppEnv.current
    val warmupActive = remember { isRenderWarmupActive(settings) }
    // 启动层是否完成使命：预热路径等 RenderWarmup 跑完；纯 splash 路径等主界面首帧落稳并补足最短展示时长。
    var coverDone by remember { mutableStateOf(false) }
    // 转场结束后启动层彻底撤出组合，动态背景与玻璃节点不再后台运行。
    var coverGone by remember { mutableStateOf(false) }
    // 首帧只画启动层：预热 / 主界面分帧挂载，窗口和启动画面不用等两棵重树一起组合完才出现。
    var warmupMounted by remember { mutableStateOf(false) }
    var mainMounted by remember { mutableStateOf(false) }
    // 缺包且运行预热时，引导页作为启动转场的进入层：预热完成后才挂载，先等两帧完成组合
    // 与布局再开始转场。落定后主界面切到「被引导页覆盖」的静止姿态垫在下面，用户点
    // 「开启新世界」时引导页右滑退出，主界面直接复位成栈顶。
    var setupMounted by remember { mutableStateOf(false) }
    var setupSettled by remember { mutableStateOf(false) }
    // 启动时缺包且走运行预热：启动转场的目标层是数据包引导页，主界面垫在下面要等引导页
    // 退场转场结束后才开始刷新，与 PackGate 同一套闸门保护。
    val setupStartup = remember { setupOnStartup && !DataPackRepository.isInstalled(env) }
    LaunchedEffect(warmupActive) {
        // 等启动层先落一帧，再把预热 / 主界面挂到它下面。
        // withFrameNanos 只表示这一帧开始，写入后还要等 Recomposer 下一帧才生效，
        // 所以挂预热前多等一帧，确保启动层单独成帧。
        val firstFrameNanos = withFrameNanos { it }
        withFrameNanos { }
        if (warmupActive) {
            warmupMounted = true
            withFrameNanos { }
            if (setupStartup) MainEntryGate.hold()
            mainMounted = true
            return@LaunchedEffect
        }
        // 纯 splash 路径（Android / 关闭高级材质的桌面端）：启动层已成形，把主界面挂到它下面
        // 组合、布局；等主界面画出首帧后，再补足最短展示时长，随后启动页淡出露出主界面。
        mainMounted = true
        withFrameNanos { }
        withFrameNanos { }
        while (withFrameNanos { it } - firstFrameNanos < SplashMinShowNanos) { }
        coverDone = true
    }
    // 预热进度只被启动遮挡层的进度条读取，写入不会让主界面整棵树重组。
    val warmupProgress = remember { mutableFloatStateOf(0f) }
    val startupProgress: () -> Float = remember { { warmupProgress.floatValue } }

    // 启动门禁是手写的 GateTransitionScope（没有 NavDisplay 锚点与导航栈），套不了「一镜到底」：
    // 只有「安卓原生」换成跨活动，其余两档（默认 / 一镜到底）都退回 miuix 默认滑动。
    val navTransition = if (settings.navTransitionStyle == 1) CrossActivityTransition else NavTransitions.MiuixDefault
    // 时长与曲线跟着这套转场自己的 motion 走（与 PackGate 同一口径）。
    val motion = remember(navTransition) { navTransition.motion.programmatic.toAnimationSpec() }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val layoutSize = LocalWindowInfo.current.containerSize

    // 0 = 启动页在栈顶，1 = 目标层（主界面或引导页）在栈顶，与 PackGate / NavDisplay 同一口径。
    val top = remember { Animatable(0f) }
    // 引导页叠在主界面上方时的栈顶深度：1 = 引导页在栈顶，0 = 主界面复位。
    val setupTop = remember { Animatable(1f) }
    LaunchedEffect(coverDone) {
        if (!coverDone) return@LaunchedEffect
        val showSetup = setupOnStartup && !DataPackRepository.isInstalled(env)
        if (showSetup) {
            setupTop.snapTo(1f)
            setupMounted = true
            // 此时引导页停在窗口右侧的进入层位置、启动页还盖在最上面：等它完成组合、
            // 测量与首次绘制再开始转场，免得启动转场的第一帧目标层还是空白。
            withFrameNanos { }
            withFrameNanos { }
        }
        // 预热路径沿用全局转场的推入 motion；纯 splash 路径系统启动画面已直接移交给 Compose，
        // 这里用一段淡出补上退场，避免启动页到主界面瞬间硬切。
        top.animateTo(1f, if (warmupActive) motion else SplashFadeMotion)
        coverGone = true
        // 引导页已经完全不透明地盖住主界面，此时把主界面切成「被覆盖」姿态（看不见，
        // 不会有跳变）；点「开启新世界」后它从这里复位到栈顶。
        if (showSetup) setupSettled = true
        withFrameNanos { }
        // 没有引导页这一层时（检查期间包已就绪等），启动转场结束就直接放行主界面。
        if (setupStartup && !showSetup) MainEntryGate.release()
        onBootComplete()
    }
    LaunchedEffect(setupActive, setupSettled) {
        if (!setupSettled || setupActive || !setupMounted) return@LaunchedEffect
        try {
            setupTop.animateTo(0f, motion)
        } finally {
            setupMounted = false
            // 引导页退场转场结束（或被中断）才放行主界面。
            if (setupStartup) MainEntryGate.release()
        }
    }

    // 启动页：被覆盖的一层，转场结束才撤掉，免得动态背景在后台继续跑。
    val coverScope = remember(navTransition, layoutDirection, density, layoutSize) {
        GateTransitionScope(
            depth = { top.value },
            roleOf = { d -> if (d > 0f) NavRole.Covered else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }
    // 主界面：压上来的一层。
    val mainScope = remember(navTransition, layoutDirection, density, layoutSize) {
        GateTransitionScope(
            depth = { top.value - 1f },
            roleOf = { d -> if (d < 0f) NavRole.Incoming else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }
    // 缺包 + 预热时的两层：主界面改为读 [setupTop]（启动落定后被引导页覆盖，点「开启新世界」时复位到栈顶）。
    val setupCoveredScope = remember(navTransition, layoutDirection, density, layoutSize) {
        GateTransitionScope(
            depth = { setupTop.value },
            roleOf = { d -> if (d > 0f) NavRole.Covered else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }
    // 引导页：启动转场期间深度跟 [top] 从右侧进入；落定后跟 [setupTop] 走，
    // 点「开启新世界」时从 0 退到 -1、向右滑出。
    val setupIncomingScope = remember(navTransition, layoutDirection, density, layoutSize) {
        GateTransitionScope(
            depth = { minOf(top.value, setupTop.value) - 1f },
            roleOf = { d -> if (d < 0f) NavRole.Incoming else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }

    Box(modifier = modifier.background(MiuixTheme.colorScheme.surface)) {
        // 预热在启动页下方进行，完成后立刻撤下，转场期间不再占用渲染。
        if (warmupMounted && !coverDone) {
            RenderWarmup(
                onProgress = { warmupProgress.floatValue = it },
                onDone = { coverDone = true },
            )
        }
        if (mainMounted) {
            val mainModifier = when {
                !warmupActive -> Modifier.fillMaxSize()
                // 启动转场期间主界面和引导页同深度进入，但画在引导页下面（被它完全盖住）；
                // 启动落定后改读 setupTop，引导页退场时再被露出来。
                setupSettled -> with(navTransition) { Modifier.fillMaxSize().transformEntry(setupCoveredScope) }
                else -> with(navTransition) { Modifier.fillMaxSize().transformEntry(mainScope) }
            }
            // 预热期间启动页压在最上层遮住主界面；预热完成后的推入转场里主界面是进入层，
            // 必须画在启动页（被覆盖层）之上，进入页才会从右侧滑上来盖住启动页。
            // 纯 splash 路径则始终垫在启动页下面，等启动页淡出后自然露出来。
            val mainZIndex = when {
                !warmupActive -> 0f
                coverDone -> 2f
                else -> 0f
            }
            Box(modifier = mainModifier.zIndex(mainZIndex)) {
                main()
            }
            // Snackbar 宿主放在导航宿主之上：二级页面与图查看器展开时提示依旧可见。
            // 底部留出一级页面的悬浮底栏高度，避免提示被遮住。
            SnackbarHost(
                state = snackbarState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = if (env.capabilities.snackbarHints) 92.dp else 0.dp)
                    .zIndex(if (coverDone) 4f else 1f),
            )
        }
        // 数据包引导页作为启动转场的进入层：压在启动页与主界面之上、Snackbar 之下。
        // 启动落定后一直留在主界面上方，直到用户点「开启新世界」右滑退场。
        if (setupMounted) {
            Box(
                modifier = with(navTransition) {
                    Modifier.fillMaxSize().transformEntry(setupIncomingScope)
                }.zIndex(3f),
            ) {
                DataPackSetupScreen(
                    state = packState,
                    onDownload = onDownload,
                    onEnter = { onEnter() },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (!coverGone) {
            // 预热路径：启动页作为被覆盖层跟着全局转场 motion 退场。
            // 纯 splash 路径：启动页保持最上层，按 alpha 淡出（在绘制阶段读取动画值，不触发重组）；
            // 淡出结束后 coverGone 才把它撤出组合。
            val coverModifier = if (warmupActive) {
                with(navTransition) {
                    Modifier.fillMaxSize().transformEntry(coverScope)
                }
            } else {
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 1f - top.value }
            }
            val coverZIndex = when {
                !warmupActive -> 3f
                coverDone -> 1f
                else -> 3f
            }
            Box(
                modifier = coverModifier.zIndex(coverZIndex),
            ) {
                if (warmupActive) {
                    StartupCover(progress = startupProgress)
                } else {
                    SplashCover()
                }
            }
        }
    }
}

/** 启动页左右留白，与数据包引导页一致。 */
private val StartupSidePadding = 24.dp

/** 启动页图标边长与圆角，沿用关于页 logo 的玻璃语言。 */
private val StartupIconSize = 100.dp
private val StartupIconCornerRadius = 24.dp

/** 大标题在 title1（32sp）基础上放大一档；英文品牌名比数据包页四字标题长，略收一档。 */
private const val StartupTitleScale = 1.5f

/** 玻璃节点的取样半径，与数据包引导页标题 / 关于页 logo 同一口径。 */
private const val StartupBlurRadius = 150f

/** 启动页图标与标题的混合参数，与数据包引导页 / 关于页同一套配方（Lab 通道参与混色）。 */
private val StartupBlendLight = listOf(
    BlendColorEntry(Color(0xcc4a4a4a), BlurBlendMode.ColorBurn),
    BlendColorEntry(Color(0xff4f4f4f), BlurBlendMode.LinearLight),
    BlendColorEntry(Color(0xff1af200), BlurBlendMode.Lab),
)
private val StartupBlendDark = listOf(
    BlendColorEntry(Color(0xe6a1a1a1), BlurBlendMode.ColorDodge),
    BlendColorEntry(Color(0x4de6e6e6), BlurBlendMode.LinearLight),
    BlendColorEntry(Color(0xff1af500), BlurBlendMode.Lab),
)

/**
 * 启动预热期间的遮挡层：参考数据包升级页，铺一层 OS3 动态色块背景；
 * 图标与大标题走前景模糊呈现玻璃质感，下方是“正在启动”副标题与进度条。
 *
 * 预热在它下方进行，即使单帧长达几十毫秒，用户看到的也只是平滑流动的背景与进度；
 * 进度只在 [StartupStatus] 内读取，写入不会让整个启动页（尤其是玻璃节点）跟着重组。
 */
@Composable
private fun StartupCover(progress: () -> Float) {
    val settings = LocalAppSettings.current
    val backdrop = rememberAppBlurBackdrop()
    val isInDark = isInDarkTheme()
    val blend = remember(isInDark) {
        if (isInDark) StartupBlendDark else StartupBlendLight
    }
    val glassColors = BlurDefaults.blurColors(blendColors = blend)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        BgEffectBackground(
            dynamicBackground = settings.enableBlur,
            effectBackground = settings.enableBlur,
            isOs3Effect = true,
            isFullSize = true,
            modifier = Modifier.fillMaxSize(),
            // 取样层只录背景效果那一层渐变；图标与标题是它的兄弟，不能落进它的子树。
            bgModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = StartupSidePadding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.weight(1f))
                StartupIcon(backdrop = backdrop, colors = glassColors)
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "HyperFVM",
                    modifier = if (backdrop != null) {
                        // 与数据包标题一致：先模糊背景效果，再用文字 alpha 当遮罩（DstIn），
                        // 字身是玻璃、字外透明；shape 用矩形，圆角会切掉首尾字形的四角。
                        Modifier.textureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = StartupBlurRadius,
                            colors = glassColors,
                            contentBlendMode = ComposeBlendMode.DstIn,
                        )
                    } else {
                        Modifier
                    },
                    color = MiuixTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = MiuixTheme.textStyles.title1.fontSize * StartupTitleScale,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "正在启动",
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(28.dp))
                StartupStatus(progress = progress)
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** splash 图标边长：对齐 Android 系统启动画面（288dp 画布按 7.5 倍缩放）的可见字形大小。 */
private val SplashIconSize = 180.dp

/** splash 底部品牌字标的布局区：对齐系统启动画面 branding image（200×80dp，水平居中距底 60dp）。 */
private val SplashBrandingWidth = 200.dp
private val SplashBrandingHeight = 80.dp
private val SplashBrandingBottom = 60.dp

/** 品牌字标显示所需的最小高度：对齐系统隐藏逻辑（图标 288dp 居中后底部余量不足 80dp 时隐藏）。 */
private val SplashBrandingMinHeight = 448.dp

/** splash 最短展示时长（纳秒）：系统启动画面已无缝交接给 Compose splash，这里保证启动页至少停留片刻，不会一闪而过。 */
private const val SplashMinShowNanos = 300_000_000L

/** splash 退场淡出时长（毫秒）：对齐系统启动画面原本的淡出手感，主界面在下方自然浮现。 */
private const val SplashFadeMillis = 320

/** splash 退场淡出的动画规格，只在纯 splash 路径使用。 */
private val SplashFadeMotion: AnimationSpec<Float> = tween(
    durationMillis = SplashFadeMillis,
    easing = FastOutSlowInEasing,
)

/**
 * 精简启动页：miuix 背景色铺满整屏，中央是 onBackground 着色的应用图标，
 * 底部是同一配色的品牌字标（布局对齐系统启动画面的 branding image）。
 * 用在 Android 与未开启渲染预热的桌面端；开启预热的 Windows 由 [StartupCover] 承担启动遮挡。
 */
@Composable
private fun SplashCover() {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.background),
    ) {
        val tint = ColorFilter.tint(MiuixTheme.colorScheme.onBackground)
        Image(
            modifier = Modifier
                .align(Alignment.Center)
                .size(SplashIconSize),
            painter = painterResource(Res.drawable.ic_rodent),
            contentDescription = null,
            colorFilter = tint,
        )
        // 窗口太矮时品牌字标会与图标重叠，系统此时会隐藏 branding image，这里保持一致。
        if (maxHeight >= SplashBrandingMinHeight) {
            Image(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = SplashBrandingBottom)
                    .size(SplashBrandingWidth, SplashBrandingHeight),
                painter = painterResource(Res.drawable.ic_splash_branding),
                contentDescription = null,
                colorFilter = tint,
            )
        }
    }
}

/** 启动页图标：有取样层时与标题同一套前景模糊玻璃质感，否则退回主题色纯色图标。 */
@Composable
private fun StartupIcon(backdrop: LayerBackdrop?, colors: BlurColors) {
    val painter = painterResource(Res.drawable.ic_rodent)
    val tint = ColorFilter.tint(MiuixTheme.colorScheme.primary)
    if (backdrop != null) {
        Image(
            modifier = Modifier
                .size(StartupIconSize)
                .textureBlur(
                    backdrop = backdrop,
                    shape = RoundedCornerShape(StartupIconCornerRadius),
                    blurRadius = StartupBlurRadius,
                    colors = colors,
                    contentBlendMode = ComposeBlendMode.DstIn,
                ),
            painter = painter,
            contentDescription = null,
            colorFilter = tint,
        )
    } else {
        Image(
            modifier = Modifier.size(StartupIconSize),
            painter = painter,
            contentDescription = null,
            colorFilter = tint,
        )
    }
}

/** 启动进度：进度条与百分比配色对齐数据包下载页；进度条本体在绘制阶段读进度，不逐帧重组。 */
@Composable
private fun StartupStatus(progress: () -> Float) {
    val animatedProgress = animateFloatAsState(
        targetValue = progress().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320, easing = LinearEasing),
        label = "startupWarmupProgress",
    )
    val indicatorColor = MiuixTheme.colorScheme.onBackground
    val progressColors = ProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = indicatorColor,
        backgroundColor = indicatorColor.copy(alpha = 0.15f),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LinearProgressIndicator(
            progress = { animatedProgress.value },
            modifier = Modifier.fillMaxWidth(),
            colors = progressColors,
        )
        Spacer(Modifier.height(10.dp))
        StartupPercent(animatedProgress = animatedProgress)
    }
}

/** 百分比文案单拆一个子组件：只在整数百分比变化时重组，不带着进度条一起刷。 */
@Composable
private fun StartupPercent(animatedProgress: State<Float>) {
    val percent by remember {
        derivedStateOf { (animatedProgress.value * 100).toInt() }
    }
    Text(
        text = "$percent%",
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        fontSize = MiuixTheme.textStyles.body2.fontSize,
        textAlign = TextAlign.Center,
    )
}

/**
 * 数据包引导页 ⇄ 主界面（非预热路径）。
 *
 * 只在缺包且没有启动预热（Android、Windows 关闭高级材质）时使用：引导页先接管整页，
 * 用户点「开启新世界」时主界面从右侧压上来（引导页被覆盖、转场结束后撤掉）。缺包且运行启动
 * 预热时由 [StartupGate] 把引导页直接作为启动转场的进入层，不经过这里。
 *
 * 日常启动（本次会话没出现过引导页）不播转场，直接换内容。
 */
@Composable
private fun PackGate(
    state: DataPackState,
    setupActive: Boolean,
    setupFirst: Boolean,
    onDownload: () -> Unit,
    onEnter: () -> Unit,
    main: @Composable (Modifier) -> Unit,
) {
    // 数据包已就绪（启动时已装包）或走预热启动：不经过引导页门闸，也不额外套一层 Box。
    if (!setupFirst) {
        main(Modifier.fillMaxSize())
        return
    }
    val settings = LocalAppSettings.current
    // 与 StartupGate 同一口径：门禁里没有导航锚点，套不了「一镜到底」，
    // 只有「安卓原生」换成跨活动，其余两档退回 miuix 默认滑动。
    val navTransition = if (settings.navTransitionStyle == 1) CrossActivityTransition else NavTransitions.MiuixDefault
    // 时长与曲线跟着这套转场自己的 motion 走（miuix 是短补间，跨活动是 450ms 的曲线）。
    val motion = remember(navTransition) { navTransition.motion.programmatic.toAnimationSpec() }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val layoutSize = LocalWindowInfo.current.containerSize

    // 0 = 引导页在栈顶，1 = 主界面在栈顶，与 NavDisplay 内部的 relativeDepth 同一口径。
    val top = remember { Animatable(0f) }
    // 引导页起始挂载，点「开启新世界」时才挂主界面并推上来。
    var setupMounted by remember { mutableStateOf(true) }
    var mainMounted by remember { mutableStateOf(false) }
    // 引导页（含「一切就绪」停留与退出转场）期间一直关上闸门：主界面在转场结束前
    // 只挂载不刷新，数据包就绪后的后台索引准备也等引导页撤出组合后再开始，
    // 仪表盘的进度卡不会在转场途中弹出来。
    if (setupMounted) {
        DisposableEffect(Unit) {
            MainEntryGate.hold()
            onDispose { MainEntryGate.release() }
        }
    }
    LaunchedEffect(setupActive) {
        if (setupActive) return@LaunchedEffect
        mainMounted = true
        try {
            top.animateTo(1f, motion)
        } finally {
            setupMounted = false
        }
    }

    // 被覆盖的一层（push 时留在下面、轻微后退）：引导页。
    val coveredScope = remember(navTransition, layoutDirection, density, layoutSize) {
        GateTransitionScope(
            depth = { top.value },
            roleOf = { d -> if (d > 0f) NavRole.Covered else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }
    // 压上来的一层（从右侧进入）：主界面。
    val incomingScope = remember(navTransition, layoutDirection, density, layoutSize) {
        GateTransitionScope(
            depth = { top.value - 1f },
            roleOf = { d -> if (d < 0f) NavRole.Incoming else NavRole.Top },
            layoutSize = layoutSize,
            layoutDirection = layoutDirection,
            density = density,
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 先画引导页，主界面后画：转场时压上来的一层盖在它上面。
        // 引导页只在真的需要或「开启新世界」的转场还没播完时继续组合，免得动态背景在后台空跑。
        if (setupMounted) {
            Box(modifier = with(navTransition) { Modifier.fillMaxSize().transformEntry(coveredScope) }) {
                DataPackSetupScreen(
                    state = state,
                    onDownload = onDownload,
                    onEnter = { onEnter() },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (mainMounted) {
            main(with(navTransition) { Modifier.fillMaxSize().transformEntry(incomingScope) })
        }
    }
}

/**
 * 把 [NavTransition] 从 NavDisplay 里借到普通布局中用：它只读 scope 上的深度和手势上下文，
 * 这里给一条由动画驱动的深度，其余按「一次到顶的 push」填默认值。
 */
private class GateTransitionScope(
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

    // 防御卡目录的两种排序分节都是静态数据：启动时先把拼音与分类两套分节都算好
    // （含分类顺序索引与详情库反查），首次切到「防御卡」Tab、切换筛选或排序模式时
    // 都不用再等首次构建。
    LaunchedEffect(Unit) {
        MainEntryGate.awaitOpen()
        withContext(Dispatchers.Default) {
            CardCatalog.sectionsOf()
            CardCatalog.categorySectionsOf()
        }
    }
    // 用 rememberSaveable 而不是 remember：Activity 因配置变更重建（旋转、字号、语言）
    // 或进程被系统回收后，返回栈能从 Bundle 恢复，不会莫名掉回主界面。
    val backStack = rememberSaveable(saver = NavBackStackSaver) { navBackStackOf(Route.Main) }
    val navigator = remember(backStack) { Navigator(backStack) }
    // 目录筛选状态提到主框架：从目录进入详情页后目录页组合销毁，详情页翻页还要沿用同一筛选。
    val cardCatalogFilter = rememberCardCatalogFilterState()
    // 外部入口指定的页面：入栈后立刻消费掉，重组或旋转都不会让它再跳一次。
    // 数据图合集更新通知指向一级页签「内容直达」：退回主界面并切到该页签，不入二级页。
    val requestedRoute by pendingRoute.collectAsState()
    val pendingMainTab = remember { MutableStateFlow<MainTab?>(null) }
    LaunchedEffect(requestedRoute) {
        val route = requestedRoute ?: return@LaunchedEffect
        if (route == Route.HolidayDeals) {
            navigator.popUntil { it == Route.Main }
            pendingMainTab.value = MainTab.Tools
        } else if (navigator.current() != route) {
            // 已经在目标页（比如在更新页里点进度通知）就不重复入栈。
            navigator.push(route)
        }
        pendingRoute.value = null
    }
    // 从受支持的链接进来：由独立的透明中转页（MeishiLinkReceiverActivity）接手，
    // 弹层直接浮在来源应用上，不经过本界面。
    val navCornerRadius = rememberNavSystemCornerRadius()
    val backdropColor = MiuixTheme.colorScheme.surface
    val isDark = isInDarkTheme()
    val isCrossActivity = settings.navTransitionStyle == 1

    // 角标裁剪与背景变暗固定开启，不提供开关；三档转场只是参数取值不同：
    // 「安卓原生」走 cross 参数，默认与一镜到底走默认参数（一镜到底由展开转场
    // 自己负责运动帧的圆角裁剪，跳过这里的静态裁剪）。
    // 转场期间始终允许点击（miuix-nav 的链式替换会话会保住被打断的转场动画，不需要拦截输入）。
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
            backdropColor = backdropColor,
        )
    }
    // 设置里的「转场样式」三档全局生效：0 默认 = MiuixDefault，1 安卓原生 = CrossActivityTransition，
    // 2 一镜到底 = Expansion（Android 12 及更早退回默认，见 supportsExpansionTransition）。
    // 入口的源由 Modifier.navExpansionSource 绑定，只在全局是 Expansion 时生效；
    // 没有源的入栈（弹层里的跳转、外部入口直达、返回栈恢复）或容器色不是不透明色时，
    // miuix 的 Expansion 预设会自动退回 MiuixDefault，不会留下空动画。
    val transition = when {
        settings.navTransitionStyle == 2 && supportsExpansionTransition -> NavTransitions.Expansion
        isCrossActivity -> CrossActivityTransition
        else -> NavTransitions.MiuixDefault
    }
    // 滑动返回是「交互」分组里的开关（默认开启），
    // 方向是物理方向（不做 RTL 镜像），LTR 下左到右、RTL 下右到左；栈底页不可回退，
    // 手势自然不会触发。数据包更新页在栈顶、下载 / 准备进行中时临时关掉（不提供开关）。
    // 这一项只在 Android 端提供：桌面端设置页隐藏了它，但存着的默认值仍是 true，
    // 走 isSlideBackEffective 判定，桌面端始终关闭横滑返回。
    // 方向必须在这里算成一个值，NavDisplay 的 entry 参数只在 content 变化时重建，
    // 在 entry 里直接读状态永远不会生效。
    val swipeBackDirection = when {
        !settings.isSlideBackEffective -> NavSwipeDirection.None
        navigator.current() == Route.DataPackUpdate && updateLocked -> NavSwipeDirection.None
        LocalLayoutDirection.current == LayoutDirection.Rtl -> NavSwipeDirection.RightToLeft
        else -> NavSwipeDirection.LeftToRight
    }
    // 弹层向根级兜底登记返回时的栈深探针（见 OverlayBackFallback）：只在读取时才取栈长，
    // 自身不订阅，弹层在组合里读它才会订阅。
    val backStackDepth: () -> Int = remember(navigator) { { navigator.backStack.size } }

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalBackStackDepth provides backStackDepth,
        LocalCardCatalogFilter provides cardCatalogFilter,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 弹层返回兜底：必须排在 NavDisplay 之前组合——两者同属 Activity 级返回分发器，
            // 后注册的优先，稳态下让 NavDisplay 与弹层自己的处理器先接返回。
            RootOverlayBackHandler()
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
                    entry<Route.Main>(swipeDismiss = swipeBackDirection) { MainShell(pendingMainTab) }
                    entry<Route.MeishiWechat>(swipeDismiss = swipeBackDirection) {
                        MeishiWechatScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.NotificationInbox>(swipeDismiss = swipeBackDirection) {
                        NotificationInboxScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.About>(swipeDismiss = swipeBackDirection) {
                        AboutScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ThemeSettings>(swipeDismiss = swipeBackDirection) {
                        ThemeSettingsScreen(onBack = { navigator.pop() })
                    }
                    // 哔哩哔哩内容页面（更新公告、官方号动态、图文动态阅读、站内视频、账号登录）是
                    // Android 专属功能：页面与解析代码全部在 androidMain，桌面端不编译也不注册，
                    // 相关入口一律交给系统默认浏览器（见 platform/BilibiliContent）。
                    registerBilibiliRoutes(
                        swipeDismiss = swipeBackDirection,
                        onBack = { navigator.pop() },
                    )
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
                    entry<Route.OpenSourceLicenses>(swipeDismiss = swipeBackDirection) {
                        OpenSourceLicensesScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.TodayLucky>(swipeDismiss = swipeBackDirection) {
                        TodayLuckyScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ResourceCalculator>(swipeDismiss = swipeBackDirection) {
                        ResourceCalculatorScreen(onBack = { navigator.pop() })
                    }
                    // 试衣间：入口在内容直达的「实用工具」气泡，气泡挂了源，继承全局转场样式。
                    entry<Route.DressUp>(swipeDismiss = swipeBackDirection) {
                        DressUpScreen(onBack = { navigator.pop() })
                    }
                    // 衣橱：入口在试衣间顶栏右上角，无源，继承全局转场样式。
                    entry<Route.Wardrobe>(swipeDismiss = swipeBackDirection) {
                        WardrobeScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.CardOddsCalculator>(swipeDismiss = swipeBackDirection) {
                        CardOddsCalculatorScreen(onBack = { navigator.pop() })
                    }
                    // 分解兑换计算器目录页：从内容直达的「实用工具」气泡进入，气泡挂了源，继承全局转场样式。
                    entry<Route.DecomposeCalculatorIndex>(swipeDismiss = swipeBackDirection) {
                        DecomposeCalculatorIndexScreen(onBack = { navigator.pop() })
                    }
                    // 分解兑换计算界面：目录页卡片与卡片详情页的入口各自挂了源，继承全局转场样式。
                    entry<Route.DecomposeCalculator>(swipeDismiss = swipeBackDirection) { route ->
                        DecomposeCalculatorScreen(
                            image = route.image,
                            fromDetail = route.fromDetail,
                            onBack = { navigator.pop() },
                        )
                    }
                    // 目录页从内容直达的「游戏小百科」气泡进入，气泡挂了源，继承全局转场样式。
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
                    // 数据图分类页从「数据图合集」大卡下的气泡进入（气泡各自挂了源），继承全局转场样式。
                    entry<Route.DataImageCategory>(swipeDismiss = swipeBackDirection) { route ->
                        DataImageCategoryScreen(
                            categoryId = route.categoryId,
                            group = route.group,
                            onBack = { navigator.pop() },
                        )
                    }
                    entry<Route.LuckyEggRewards>(swipeDismiss = swipeBackDirection) {
                        LuckyEggRewardListScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.LuckyEggAwards>(swipeDismiss = swipeBackDirection) {
                        LuckyEggAwardScreen(onBack = { navigator.pop() })
                    }
                    // 下载 / 准备期间的侧滑由 swipeBackDirection 统一关掉（见上面的取值）。
                    entry<Route.DataPackUpdate>(swipeDismiss = swipeBackDirection) {
                        // 更新页在栈上（含点「开启新世界」返回主界面的整个转场）期间关上闸门：
                        // 数据包就绪后的后台索引准备等本页转场结束、撤出组合后再开始，
                        // 仪表盘不会在返回动画途中弹出进度卡。
                        DisposableEffect(Unit) {
                            MainEntryGate.hold()
                            onDispose { MainEntryGate.release() }
                        }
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
                    // App 自更新：下载在进程级协程里继续，中途可返回，不锁侧滑。
                    // 自更新只随通用版提供，Consortia 特供版不注册该页面。
                    val appUpdateEntry = OptionalAppUpdateEntry
                    if (appUpdateEntry != null) {
                        entry<Route.AppUpdate>(swipeDismiss = swipeBackDirection) {
                            appUpdateEntry.Screen(onBack = { navigator.pop() })
                        }
                    }
                    entry<Route.ClothingCollection>(swipeDismiss = swipeBackDirection) {
                        ClothingCollectionScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.WingCollection>(swipeDismiss = swipeBackDirection) {
                        WingCollectionScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.BadgeCollection>(swipeDismiss = swipeBackDirection) {
                        BadgeCollectionScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.NecklaceRingCollection>(swipeDismiss = swipeBackDirection) {
                        NecklaceRingCollectionScreen(onBack = { navigator.pop() })
                    }
                    // 婚礼页：从内容直达的「游戏小百科」气泡进入（气泡挂了源），继承全局转场样式。
                    entry<Route.Wedding>(swipeDismiss = swipeBackDirection) {
                        WeddingScreen(onBack = { navigator.pop() })
                    }
                    // VIP 等级页：从内容直达的「游戏小百科」气泡进入（气泡挂了源），继承全局转场样式。
                    entry<Route.Vip>(swipeDismiss = swipeBackDirection) {
                        VipScreen(onBack = { navigator.pop() })
                    }
                    // 目录页从内容直达的「游戏小百科」气泡进入，气泡挂了源，继承全局转场样式。
                    entry<Route.CookeryIndex>(swipeDismiss = swipeBackDirection) {
                        CookeryIndexScreen(onBack = { navigator.pop() })
                    }
                    // 武器宝石目录页同样从「游戏小百科」气泡进入，气泡挂了源，继承全局转场样式。
                    entry<Route.WeaponGemIndex>(swipeDismiss = swipeBackDirection) {
                        WeaponGemIndexScreen(onBack = { navigator.pop() })
                    }
                    // 单把武器的详情页：目录页卡片挂了一镜到底的源。
                    entry<Route.WeaponGemDetail>(swipeDismiss = swipeBackDirection) { route ->
                        WeaponDetailScreen(image = route.image, onBack = { navigator.pop() })
                    }
                    // 单个食神谱的详情页：与卡详情页一样允许叠多层。
                    entry<Route.CookeryDetail>(swipeDismiss = swipeBackDirection) { route ->
                        CookeryDetailScreen(image = route.image, onBack = { navigator.pop() })
                    }
                    entry<Route.FraudList>(swipeDismiss = swipeBackDirection) {
                        FraudListScreen(onBack = { navigator.pop() })
                    }
                    // 单个榜单页：路由只存榜单 id，恢复时按 id 找回同一个榜单。
                    entry<Route.HonorRank>(swipeDismiss = swipeBackDirection) { route ->
                        HonorRankScreen(
                            kind = HonorRankKind.fromId(route.kindId) ?: HonorRankKind.Experience,
                            onBack = { navigator.pop() },
                        )
                    }
                    // 美食数据站：整页内嵌网页，页内浏览都在同一个 WebView 里完成。
                    // 横滑返回关掉，横向手势留给 WebView；顶栏固定小标题 + 轻透磨砂、
                    // 标题留空（见 DataStationScreen）。
                    entry<Route.DataStation>(swipeDismiss = NavSwipeDirection.None) {
                        DataStationScreen(onBack = { navigator.pop() })
                    }
                    // 通用内置浏览器：公会页的网页入口直接进这里，不弹确认；
                    // 与美食数据站一样整页内嵌网页，横滑返回关掉，横向手势留给 WebView。
                    entry<Route.InAppBrowser>(swipeDismiss = NavSwipeDirection.None) { route ->
                        InAppBrowserScreen(
                            initialUrl = route.url,
                            exitConfirmSummary = "是否退出浏览器？",
                            onBack = { navigator.pop() },
                        )
                    }
                    entry<Route.WeeklyRecharge>(swipeDismiss = swipeBackDirection) {
                        WeeklyRechargeScreen(onBack = { navigator.pop() })
                    }
                    // 日氪数据：每天按当日累计充值领 5 档奖励，数据与周氪同源。
                    // 仪表盘的日氪卡与内容直达的「日氪」气泡都挂了源，继承全局转场样式。
                    entry<Route.DailyRecharge>(swipeDismiss = swipeBackDirection) {
                        DailyRechargeScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.SingleRecharge>(swipeDismiss = swipeBackDirection) {
                        SingleRechargeScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ExchangeList>(swipeDismiss = swipeBackDirection) {
                        ExchangeListScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.TotalPay>(swipeDismiss = swipeBackDirection) {
                        TotalPayScreen(onBack = { navigator.pop() })
                    }
                    // 积分商城：神秘商人 / 黑市商人是同一扇窗的两个页签；
                    // 内容直达的「积分商城」气泡挂了源，继承全局转场样式。
                    entry<Route.ScoreShop>(swipeDismiss = swipeBackDirection) {
                        ScoreShopScreen(onBack = { navigator.pop() })
                    }
                    // 商城抢购：限量 / 限时两页签，只展示当前日期段；气泡入口挂了源，继承全局转场样式。
                    entry<Route.LimitShop>(swipeDismiss = swipeBackDirection) {
                        LimitShopScreen(onBack = { navigator.pop() })
                    }
                    // 年活动的其余子页：与内容直达的其余气泡一样各自挂了源，继承全局转场样式。
                    entry<Route.PopularityReward>(swipeDismiss = swipeBackDirection) {
                        PopularityRewardScreen(onBack = { navigator.pop() })
                    }
                    // 百万消费：仪表盘的百万消费卡与内容直达的「百万消费」气泡都挂了源，继承全局转场样式。
                    entry<Route.LimitedGift>(swipeDismiss = swipeBackDirection) {
                        LimitedGiftScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.LuckyDraw>(swipeDismiss = swipeBackDirection) {
                        LuckyDrawScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.ExchangeShop>(swipeDismiss = swipeBackDirection) {
                        ExchangeShopScreen(onBack = { navigator.pop() })
                    }
                    // 美食大赛的奖励与任务清单：入口在仪表盘弹层（开始 / 结束日期卡下方）里，
                    // 弹层内不能挂源，继承全局转场样式；一镜到底档下这次入栈没有源，自动退回默认滑动。
                    entry<Route.FoodContest>(swipeDismiss = swipeBackDirection) {
                        FoodContestScreen(onBack = { navigator.pop() })
                    }
                    entry<Route.IcuFraud>(swipeDismiss = swipeBackDirection) { route ->
                        IcuFraudScreen(qq = route.qq, onBack = { navigator.pop() })
                    }
                    entry<Route.CardDetail>(swipeDismiss = swipeBackDirection) { route ->
                        CardDetailScreen(
                            image = route.image,
                            fromCatalog = route.fromCatalog,
                            onBack = { navigator.pop() },
                        )
                    }
                    // 增幅名单页：入口在卡详情页「相关卡片」区（整类名单与拐卡自身名单），
                    // 入口挂着「一镜到底」源，继承全局转场样式。
                    entry<Route.AmplifierRoster>(swipeDismiss = swipeBackDirection) { route ->
                        AmplifierRosterScreen(key = route.key, onBack = { navigator.pop() })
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
 * 应用最外层 Scaffold：本身不画背景，只承载全局弹层宿主与柔光玻璃菜单宿主。
 *
 * miuix 的 OverlayDialog / OverlayBottomSheet 会渲染在「最外层 Scaffold」的 popupHost 里。
 * 页面内部的整窗取样层（[com.careful.hyperfvm.compose.ui.LocalOverlayBackdrop]）要录到
 * 顶栏与底栏，就必须让弹层宿主落在那一层外面，否则玻璃面板会采到自己（取样环栈溢出）。
 *
 * 柔光玻璃菜单也挂在这里，排在导航内容之后、根 popupHost 之下：
 * - 菜单的全屏透明遮罩要盖住整窗，包括一级页的底栏与宽屏侧栏，否则菜单开着还能点底栏；
 * - 菜单不能与一级页的 HorizontalPager 同子树，否则在面板里横向滑动会冒泡给 Pager：
 *   页面跟着翻，按窗口坐标定位的面板留在屏幕上，并随着锚点窗口位置变化不断变形。
 * 宿主放在 Scaffold 内容里而不是包在 Scaffold 外面，是为了让根 popupHost 里的
 * 对话框 / 底部弹层仍画在菜单之上，弹层里的下拉也不会误登记到这个宿主上。
 * 内容铺在一层整窗 [Box] 里，调用方的导航宿主与覆盖层直接当兄弟叠放。
 */
@Composable
private fun RootPopupHostLayer(content: @Composable BoxScope.() -> Unit) {
    val glassMenuHost = remember { GlassMenuHostState() }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        CompositionLocalProvider(LocalGlassMenuHost provides glassMenuHost) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
                GlassMenuHost(glassMenuHost)
            }
        }
    }
}

/**
 * 一级界面骨架：宽屏留左侧导航栏，窄屏留底部导航栏。
 *
 * 宽屏的玻璃侧栏按 miuix 的约定做成浮层：它铺满整个窗口、画在页面之上，折叠时收成
 * 顶部居中的胶囊。所以宽屏下页面与侧栏不分列——取样层挂在整窗上，页面也铺满整窗，
 * 只有页面内容按折叠进度向右让开，翻页时整页才从面板底下滑过（分列的写法下取样层被
 * 挤到侧栏右侧，面板左半采不到底图，会退化成一整块不透明的板，翻页内容也停在侧栏边缘）。
 */
@Composable
private fun MainShell(pendingMainTab: MutableStateFlow<MainTab?>) {
    val pagerState = rememberPagerState(pageCount = { MainTabSlots.size })
    val scope = rememberCoroutineScope()
    // 外部入口（数据图合集更新通知）指定的页签：Pager 挂好后翻过去，翻完立刻消费掉。
    val requestedTab by pendingMainTab.collectAsState()
    LaunchedEffect(requestedTab) {
        val tab = requestedTab ?: return@LaunchedEffect
        pendingMainTab.value = null
        val index = MainTabSlots.indexOfFirst { it is MainTabSlot.Fixed && it.tab == tab }
        if (index >= 0) scope.launch { pagerState.springAnimateToPage(index) }
    }
    MainShellContent(pagerState)
}

/**
 * 预热用的一级界面骨架：复用真实 [MainShellContent]，由 [RenderWarmup] 传入自己的
 * [PagerState] 连续翻过全部一级页面，把翻页转场与各页首次组合、布局一起走一遍。
 */
@Composable
internal fun MainShellWarmup(pagerState: PagerState) {
    MainShellContent(pagerState)
}

@Composable
private fun MainShellContent(pagerState: PagerState) {
    val settings = LocalAppSettings.current
    // 数据图合集版本检查：打开 App 进入仪表盘（主界面在前台）时开始，
    // 切回前台、数据图变更后再查一次，有新版本就在「内容直达」导航项上亮红点；预热舞台不触发网络。
    val env = LocalAppEnv.current
    val navigator = LocalNavigator.current
    val renderWarmup = LocalRenderWarmup.current
    val resumeTick = rememberAppResumeTick()
    val atMain = navigator.current() == Route.Main
    val dataImageRevision by DataImageStore.revision.collectAsState()
    LaunchedEffect(atMain, resumeTick, dataImageRevision) {
        if (renderWarmup || !atMain) return@LaunchedEffect
        MainEntryGate.awaitOpen()
        DataImageUpdateChecker.refresh(env)
    }
    // 荣誉殿堂在打开 App 进入仪表盘时核对本期榜单是否该刷新：本期已刷过不联网，
    // 未刷过由后台独立抓取（见 HonorRankRefresher），切回前台 / 回到主界面再核对。
    LaunchedEffect(atMain, resumeTick) {
        if (renderWarmup || !atMain) return@LaunchedEffect
        MainEntryGate.awaitOpen()
        HonorRankRefresher.ensureFresh(env)
    }
    val isWide = isWideLayout()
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
    // 收起后胶囊盖住的正是顶栏标题的位置，标题随展开进度淡出。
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
    // 设置里只有「默认 / 跨轴拦截」两档；存下的 iOS 风格值（2）按「默认」处理。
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
    // 页面级弹层的取样层：这类弹层声明在页面 ScreenScaffold 之外（如仪表盘的详情 / 欢乐扭蛋），
    // 注册到本层 Scaffold 的 popupHost 里——画在底栏之上、又在导航栈内，压栈的二级页能盖住它。
    // 弹层宿主落在内容区录制范围之外，采样这一层不会把自己录进去。窄屏直接复用底栏那层内容区
    // 取样；宽屏玻璃态没有这一层（整窗层包住了弹层宿主），补录一份内容区层。
    val pageSheetBackdrop = pagerBackdrop ?: if (settings.isGlassStyle) rememberAppBlurBackdrop() else null

    CompositionLocalProvider(
        LocalOverlayBackdrop provides (windowBackdrop ?: outerOverlayBackdrop),
        // 与上面的整窗层各管一段：对话框挂最外层、采整窗层；页面级弹层挂本层、采内容区层。
        LocalBlurBackdrop provides pageSheetBackdrop,
    ) {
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
                            if (pageSheetBackdrop != null) Modifier.layerBackdrop(pageSheetBackdrop) else Modifier,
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
                                when (val slot = MainTabSlots[page]) {
                                    is MainTabSlot.Fixed -> when (slot.tab) {
                                        MainTab.Dashboard -> DashboardScreen(contentPadding)
                                        MainTab.DefenseCard -> DefenseCardScreen(contentPadding)
                                        MainTab.Tools -> ToolsScreen(contentPadding)
                                        MainTab.Settings -> SettingsScreen(contentPadding)
                                    }
                                    is MainTabSlot.Extra -> slot.tab.Content(contentPadding)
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
        MainTabSlots.forEachIndexed { index, tab ->
            NavigationRailItem(
                selected = current == index,
                onClick = { scope.launch { pagerState.springAnimateToPage(index) } },
                icon = tab.icon,
                label = tab.label,
                badge = mainTabBadge(tab),
            )
        }
    }
}

/** 柔光玻璃路线：浮层侧栏，内置折叠按钮，收起后变成顶部居中的胶囊。 */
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

/**
 * 一级导航「防御卡」的角标：展示已有详情页的卡片数量（按卡计，不是转职形态数），
 * 底栏与宽屏侧栏共用。数量只跟 [CardLibrary] 的登记表走，不需要额外的状态。
 */
private val DefenseCardBadge: @Composable () -> Unit = { AppNavBadge(CardLibrary.count) }

/**
 * 一级导航「内容直达」的角标：数据图合集有新版本时亮一个红点（不显示数字），
 * 更新完成后版本号追平、检查刷新为空，红点自动消失。
 */
private val ToolsUpdateBadge: @Composable () -> Unit = {
    val hasUpdate by DataImageUpdateChecker.hasNewVersion.collectAsState()
    if (hasUpdate) Badge()
}

/** 给一级导航项取角标：防御卡显示卡片数量，内容直达按数据图更新状态亮红点，其余不显示。 */
private fun mainTabBadge(slot: MainTabSlot): (@Composable () -> Unit)? = when {
    slot is MainTabSlot.Fixed && slot.tab == MainTab.DefenseCard -> DefenseCardBadge
    slot is MainTabSlot.Fixed && slot.tab == MainTab.Tools -> ToolsUpdateBadge
    else -> null
}

/** 柔光玻璃导航栏的导航项，顺序与 [MainTabSlots] 一致；图标用 28dp 的 Glass 集。 */
private val GlassNavigationItems: List<GlassNavigationItem> =
    MainTabSlots.map {
        GlassNavigationItem(icon = it.glassIcon, label = it.label, badge = mainTabBadge(it))
    }

/** 一级导航的底栏项，顺序与 [MainTabSlots] 一致；版块列表由构建确定，所以只求值一次。 */
private val MainBottomBarItems: List<AppBottomBarItem> =
    MainTabSlots.map {
        AppBottomBarItem(
            label = it.label,
            icon = it.icon,
            glassIcon = it.glassIcon,
            badge = mainTabBadge(it),
        )
    }

/**
 * 主界面底栏：四种样式（玻璃胶囊 / 液态玻璃 / 悬浮 / 贴底）与二级页面共用
 * [AppBottomBar]，这里只把 Pager 的翻页动作接上去。
 */
@Composable
private fun MainBottomBar(pagerState: PagerState, backdrop: LayerBackdrop?) {
    val scope = rememberCoroutineScope()
    AppBottomBar(
        items = MainBottomBarItems,
        selectedIndex = pagerState.targetPage,
        onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
        backdrop = backdrop,
    )
}
