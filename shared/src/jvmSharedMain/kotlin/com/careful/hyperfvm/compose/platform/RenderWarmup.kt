package com.careful.hyperfvm.compose.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.MainShellWarmup
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.effect.BgEffectBackground
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.component.image.RemoteItemImage
import com.careful.hyperfvm.compose.data.settings.AppSettings
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.settings.isSlideBackEffective
import com.careful.hyperfvm.compose.data.update.OptionalAppUpdateEntry
import com.careful.hyperfvm.compose.navigation.CrossActivityTransition
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.MainTabSlots
import com.careful.hyperfvm.compose.navigation.Navigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.screen.about.AboutScreen
import com.careful.hyperfvm.compose.screen.tools.CardOddsCalculatorScreen
import com.careful.hyperfvm.compose.screen.tools.ResourceCalculatorScreen
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDropdownPreference
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.GlassMenuHost
import com.careful.hyperfvm.compose.ui.GlassMenuHostState
import com.careful.hyperfvm.compose.ui.LocalGlassMenuHost
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.nav.transition.NavTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.squircle.absoluteSquircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode

/**
 * 预热舞台标记：预热页面在 `LocalRenderWarmup provides true` 下组合，页面据此跳过
 * 网络请求、落盘等副作用，只把首次组合、布局、绘制与转场路径走一遍。
 */
val LocalRenderWarmup = staticCompositionLocalOf { false }

/** 各预热阶段上报给启动遮挡层的进度：着色器 → 三个二级页 → 四张一级页面逐页翻转 → 完成。 */
private const val StageProgressShader = 0.06f
private const val StageProgressAbout = 0.22f
private const val StageProgressResourceCalculator = 0.38f
private const val StageProgressCardOdds = 0.54f
private const val StageProgressMainFirst = 0.62f
private const val StageProgressMainLast = 0.96f

/**
 * 首帧渲染预热：在页面下方隐藏绘制真实组件，提前完成着色器编译与 UI 冷路径初始化。
 *
 * Windows 桌面端默认走 OpenGL（见 desktop 模块的 configureRenderApi）：miuix 的
 * RuntimeShader 首次绘制不再像 Direct3D 那样在 RenderThread 同步编译几百毫秒，
 * 但首次合成仍有可观的冷成本——二次进入（页面首次组合）时表现为转场掉帧。
 * 这里在首帧后用真实组件把管线走一遍，并通过 [onProgress] 上报启动遮挡层的进度：
 * - 先预热着色器管线：About / 工具页的 textureBlur（25f / 60f / 150f、混合色与 DstIn 内容遮罩）、
 *   progressiveTextureBlur、转场圆角裁剪，以及玻璃底栏、玻璃顶栏、玻璃页签、背景效果、
 *   常用控件（提示卡、道具图标、自动字号文本、输入框、下拉偏好等）的首次组合与字体度量；
 * - 再为 About / 资源储备计算器 / 强卡成功率计算器搭隐藏的真实 NavDisplay 舞台，
 *   等源卡片完成布局后真正 push 一次，把转场路径（Expansion 捕获、展开渲染器、
 *   轮廓形变、页面组合/测量/绘制）的首次类加载与初始化走完；
 * - 最后把真实一级界面骨架放进同一套导航配置里，按用户点底栏 / 侧栏的顺序连续翻过
 *   全部一级页面，预热翻页转场与各页首次组合、布局。
 *
 * 预热内容画在 MainFrame 下方、被启动遮挡层完全盖住，结束后自动撤下；只在 Windows +
 * OpenGL + 开启模糊时启用（Direct3D 下着色器编译有全局缓存，预热反而拖慢启动）。
 */
@Composable
fun RenderWarmup(
    onProgress: (Float) -> Unit = {},
    onDone: () -> Unit = {},
) {
    val settings = LocalAppSettings.current
    if (!isWindowsOpenGl() || !settings.enableBlur) {
        LaunchedEffect(Unit) {
            onProgress(1f)
            onDone()
        }
        return
    }
    // 阶段：先跑一遍着色器与常用控件，再为每个二级页搭一个隐藏的真实 NavDisplay
    // 舞台，等源卡片完成布局后真正 push 一次，把转场路径（Expansion 捕获、展开渲染器、
    // 轮廓形变、页面组合/测量/绘制）的首次类加载与初始化一次性走完；最后切到主界面
    // 舞台，驱动真实主界面骨架把全部一级页面逐页翻一遍。
    var stage by remember { mutableStateOf(0) }
    val pagerState = rememberPagerState(pageCount = { MainTabSlots.size })
    LaunchedEffect(Unit) {
        onProgress(StageProgressShader)
        repeat(3) { withFrameNanos { } }
        stage = 1
        onProgress(StageProgressAbout)
        repeat(9) { withFrameNanos { } }
        stage = 2
        onProgress(StageProgressResourceCalculator)
        repeat(9) { withFrameNanos { } }
        stage = 3
        onProgress(StageProgressCardOdds)
        repeat(9) { withFrameNanos { } }
        stage = 4
        onProgress(StageProgressMainFirst)
        // 等首页完成首次组合与布局，再开始翻页。
        repeat(4) { withFrameNanos { } }
        val lastPage = MainTabSlots.lastIndex
        for (page in 1..lastPage) {
            pagerState.springAnimateToPage(page)
            // 落页后再让出两帧，确保新一页的排版与首次绘制也已完成。
            repeat(2) { withFrameNanos { } }
            onProgress(
                StageProgressMainFirst +
                    (StageProgressMainLast - StageProgressMainFirst) * page / lastPage,
            )
        }
        onProgress(1f)
        onDone()
    }
    when (stage) {
        0 -> ShaderWarmup(settings)
        1 -> WarmupPage {
            NavWarmupHost(Route.About, ::warmupAboutEntries)
        }
        2 -> WarmupPage {
            NavWarmupHost(Route.ResourceCalculator, ::warmupResourceCalculatorEntries)
        }
        3 -> WarmupPage {
            NavWarmupHost(Route.CardOddsCalculator, ::warmupCardOddsEntries)
        }
        4 -> WarmupPage {
            CompositionLocalProvider(LocalRenderWarmup provides true) {
                MainShellWarmupHost(pagerState)
            }
        }
    }
}

/** 预热是否会实际运行（渲染 API + 高级材质开关），供启动遮挡层决定是否等待。 */
fun isRenderWarmupActive(settings: AppSettings): Boolean = isWindowsOpenGl() && settings.enableBlur

/** 预热页面铺满主界面尺寸，画在 MainFrame 之下被完全遮住。 */
@Composable
private fun WarmupPage(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        content()
    }
}

/**
 * 隐藏的真实导航舞台：与 MainFrame 使用同一套转场/效果配置，先渲染带一镜到底
 * 源节点的 [Route.Main]，等源节点完成布局后再把目标页压栈，完整走一遍首次展开转场。
 */
@Composable
private fun NavWarmupHost(
    route: Route,
    entries: (NavSwipeDirection) -> NavEntryBuilder.() -> Unit,
) {
    val settings = LocalAppSettings.current
    val backStack = remember { navBackStackOf(Route.Main) }
    val navigator = remember(backStack) { Navigator(backStack) }
    val swipeBackDirection = warmupSwipeBackDirection(settings)
    val effects = rememberWarmupEffects(settings)
    val transition = warmupTransition(settings)
    val content = remember(entries, swipeBackDirection) { entries(swipeBackDirection) }
    LaunchedEffect(route) {
        repeat(2) { withFrameNanos { } }
        if (backStack.lastOrNull() != route) backStack.add(route)
    }
    CompositionLocalProvider(LocalNavigator provides navigator) {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = {},
            transition = transition,
            effects = effects,
            content = content,
        )
    }
}

/** 与 MainFrame 同一套转场效果配置：角标裁剪与背景变暗保持一致。 */
@Composable
private fun rememberWarmupEffects(settings: AppSettings): NavDisplayEffects {
    val navCornerRadius = rememberNavSystemCornerRadius()
    val backdropColor = MiuixTheme.colorScheme.surface
    val isDark = isInDarkTheme()
    val isCrossActivity = settings.navTransitionStyle == 1
    return remember(navCornerRadius, isDark, isCrossActivity, backdropColor) {
        NavDisplayEffects(
            enableCornerClip = true,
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
}

/** 与 MainFrame 同一套全局转场：设置里的三档「转场样式」。 */
private fun warmupTransition(settings: AppSettings): NavTransition = when {
    settings.navTransitionStyle == 2 && supportsExpansionTransition -> NavTransitions.Expansion
    settings.navTransitionStyle == 1 -> CrossActivityTransition
    else -> NavTransitions.MiuixDefault
}

/** 与 MainFrame 同一套横滑返回方向判定（桌面端始终关闭）。 */
@Composable
private fun warmupSwipeBackDirection(settings: AppSettings): NavSwipeDirection = when {
    !settings.isSlideBackEffective -> NavSwipeDirection.None
    LocalLayoutDirection.current == LayoutDirection.Rtl -> NavSwipeDirection.RightToLeft
    else -> NavSwipeDirection.LeftToRight
}

/**
 * 主界面预热舞台：真实 [NavDisplay] 包住 [MainShellWarmup]，复用主界面同一套转场与
 * 效果配置；同时注册各一级页面里所有挂了一镜到底源节点的目标路由，让页面上的
 * `navExpansionSource` 在真实导航环境里完成绑定与初始化（一镜到底档下目标路由未注册
 * 时源节点会被 miuix 直接跳过，源就无法绑定）。这些路由在预热中不会被 push，给空内容即可。
 */
@Composable
private fun MainShellWarmupHost(pagerState: PagerState) {
    val settings = LocalAppSettings.current
    val backStack = remember { navBackStackOf(Route.Main) }
    val navigator = remember(backStack) { Navigator(backStack) }
    val swipeBackDirection = warmupSwipeBackDirection(settings)
    val effects = rememberWarmupEffects(settings)
    val transition = warmupTransition(settings)
    CompositionLocalProvider(LocalNavigator provides navigator) {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = {},
            transition = transition,
            effects = effects,
        ) {
            entry<Route.Main>(swipeDismiss = swipeBackDirection) { MainShellWarmup(pagerState) }
            // 仪表盘上的入口
            entry<Route.NotificationInbox> {}
            entry<Route.DataStation> {}
            entry<Route.DataPackUpdate> {}
            // App 自更新只随通用版提供：Consortia 特供版不注册该路由。
            if (OptionalAppUpdateEntry != null) {
                entry<Route.AppUpdate> {}
            }
            entry<Route.MeishiWechat> {}
            entry<Route.AnnouncementArchive> {}
            entry<Route.DailyRecharge> {}
            entry<Route.LimitedGift> {}
            // 设置页上的入口
            entry<Route.Permission> {}
            entry<Route.ThemeSettings> {}
            entry<Route.About> {}
            // 内容直达页上的入口：顶栏查黑系统、七张大卡下全部气泡与工具气泡
            entry<Route.FraudList> {}
            entry<Route.WeeklyRecharge> {}
            entry<Route.SingleRecharge> {}
            entry<Route.ExchangeList> {}
            entry<Route.HonorRank> {}
            entry<Route.Vip> {}
            entry<Route.CookeryIndex> {}
            entry<Route.WeaponGemIndex> {}
            entry<Route.WeaponGemDetail> {}
            entry<Route.ClothingCollection> {}
            entry<Route.WingCollection> {}
            entry<Route.BadgeCollection> {}
            entry<Route.NecklaceRingCollection> {}
            entry<Route.Wedding> {}
            entry<Route.OddsDisclosure> {}
            entry<Route.DataImageCategory> {}
            entry<Route.TotalPay> {}
            entry<Route.LimitShop> {}
            entry<Route.ScoreShop> {}
            entry<Route.LuckyEggRewards> {}
            entry<Route.LuckyEggAwards> {}
            entry<Route.PopularityReward> {}
            entry<Route.LuckyDraw> {}
            entry<Route.ExchangeShop> {}
            entry<Route.TodayLucky> {}
            entry<Route.ResourceCalculator> {}
            entry<Route.DressUp> {}
            entry<Route.Wardrobe> {}
            entry<Route.CardOddsCalculator> {}
            // 防御卡目录页上的卡片
            entry<Route.CardDetail> {}
        }
    }
}

@Composable
private fun WarmupMainEntry(route: Route) {
    Box(modifier = Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface)) {
        Box(
            modifier = Modifier
                .size(width = 160.dp, height = 80.dp)
                .navExpansionSource(route)
                .background(Color(0xFF3366FF)),
        )
    }
}

private fun warmupAboutEntries(swipeDismiss: NavSwipeDirection): NavEntryBuilder.() -> Unit = {
    entry<Route.Main>(swipeDismiss = swipeDismiss) { WarmupMainEntry(Route.About) }
    entry<Route.About>(
        swipeDismiss = swipeDismiss,
        transition = if (supportsExpansionTransition) NavTransitions.Expansion else null,
    ) {
        AboutScreen(onBack = {})
    }
}

private fun warmupResourceCalculatorEntries(swipeDismiss: NavSwipeDirection): NavEntryBuilder.() -> Unit = {
    entry<Route.Main>(swipeDismiss = swipeDismiss) { WarmupMainEntry(Route.ResourceCalculator) }
    entry<Route.ResourceCalculator>(
        swipeDismiss = swipeDismiss,
        transition = if (supportsExpansionTransition) NavTransitions.Expansion else null,
    ) {
        ResourceCalculatorScreen(onBack = {})
    }
}

private fun warmupCardOddsEntries(swipeDismiss: NavSwipeDirection): NavEntryBuilder.() -> Unit = {
    entry<Route.Main>(swipeDismiss = swipeDismiss) { WarmupMainEntry(Route.CardOddsCalculator) }
    entry<Route.CardOddsCalculator>(
        swipeDismiss = swipeDismiss,
        transition = if (supportsExpansionTransition) NavTransitions.Expansion else null,
    ) {
        WarmupCardOdds()
    }
}

/**
 * 强卡成功率计算器预热：用内存键值存储隔离真实偏好，并预置一组已选中的值，
 * 让结果卡、消耗卡也参与首次组合与布局；四叶草保持未选，避免触发网络图片下载。
 */
@Composable
private fun WarmupCardOdds() {
    val env = LocalAppEnv.current
    val sandboxEnv = remember(env) {
        val store = WarmupKeyValueStore(
            mapOf(
                "state_selected_main_card" to 15,
                "state_selected_sub_1" to 16,
                "state_selected_sub_2" to 16,
                "state_selected_sub_3" to 16,
                "state_selected_four_leaf_clover" to -1,
                "state_selected_vip" to 15,
                "state_selected_consortia" to 0,
            ),
        )
        object : AppEnv by env {
            override fun prefs(name: String): KeyValueStore = store
        }
    }
    CompositionLocalProvider(LocalAppEnv provides sandboxEnv) {
        CardOddsCalculatorScreen(onBack = {})
    }
}

/** 预热专用：只存在内存里的键值存储，不读写磁盘。 */
private class WarmupKeyValueStore(initial: Map<String, Int>) : KeyValueStore {
    private val values = HashMap<String, Any>(initial)

    override fun getInt(key: String, defaultValue: Int): Int = values[key] as? Int ?: defaultValue
    override fun putInt(key: String, value: Int) { values[key] = value }
    override fun getLong(key: String, defaultValue: Long): Long = values[key] as? Long ?: defaultValue
    override fun putLong(key: String, value: Long) { values[key] = value }
    override fun getFloat(key: String, defaultValue: Float): Float = values[key] as? Float ?: defaultValue
    override fun putFloat(key: String, value: Float) { values[key] = value }
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = values[key] as? Boolean ?: defaultValue
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
    override fun getString(key: String, defaultValue: String?): String? = values[key] as? String ?: defaultValue
    override fun putString(key: String, value: String?) {
        if (value == null) values.remove(key) else values[key] = value
    }
    override fun remove(key: String) { values.remove(key) }
    override fun contains(key: String): Boolean = values.containsKey(key)
    override fun commit() {}
}

@Composable
private fun ShaderWarmup(settings: AppSettings) {
    val backdrop = rememberLayerBackdrop(backgroundColor = Color(0xFF808080))
    val cardBlend = remember {
        listOf(
            BlendColorEntry(Color(0x340034F9), BlurBlendMode.Overlay),
            BlendColorEntry(Color(0xB3FFFFFF), BlurBlendMode.HardLight),
        )
    }
    val logoBlend = remember {
        listOf(
            BlendColorEntry(Color(0xcc4a4a4a), BlurBlendMode.ColorBurn),
            BlendColorEntry(Color(0xff4f4f4f), BlurBlendMode.LinearLight),
            BlendColorEntry(Color(0xff1af200), BlurBlendMode.Lab),
        )
    }
    val cardColors = BlurDefaults.blurColors(blendColors = cardBlend)
    val logoColors = BlurDefaults.blurColors(blendColors = logoBlend)
    val progColors = remember {
        BlurColors(blendColors = listOf(BlendColorEntry(Color(0xFF808080).copy(alpha = 0.2f))))
    }
    Box {
        // 预热 NavDisplay 默认转场的 absoluteSquircleClip（Offscreen 图层 + DstIn 圆角遮罩）。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .absoluteSquircleClip(
                    topLeft = 32.dp,
                    topRight = 0.dp,
                    bottomRight = 0.dp,
                    bottomLeft = 32.dp,
                )
                .background(Color(0xFF404040)),
        )
        Box(modifier = Modifier.size(260.dp)) {
            // 取样层 + 各种模糊消费者（全部在 MainFrame 下面被遮住，不显示）。
            Box(modifier = Modifier.size(200.dp)) {
                Box(modifier = Modifier.size(120.dp).layerBackdrop(backdrop)) {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF404040)))
                }
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .textureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = 25f,
                            colors = progColors,
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .textureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = 60f,
                            colors = cardColors,
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .textureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            blurRadius = 150f,
                            colors = logoColors,
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .progressiveTextureBlur(
                            backdrop = backdrop,
                            shape = RectangleShape,
                            gradient = ProgressiveBlur.Top.copy(curve = 0.25f),
                            blurRadius = 80f,
                            colors = progColors,
                            enabled = true,
                        ),
                )
                GlassTabRow(
                    tabs = listOf("A", "B"),
                    selectedIndex = 0,
                    onSelect = {},
                    backdrop = backdrop,
                    modifier = Modifier.size(220.dp),
                )
            }
            BgEffectBackground(
                dynamicBackground = false,
                effectBackground = true,
                isOs3Effect = true,
                isFullSize = true,
                modifier = Modifier.size(width = 240.dp, height = 160.dp),
                alpha = { 1f },
            ) {}
            // 模拟 About 卡片：SrcOver + 60f blur + 混合色。
            Box(
                modifier = Modifier
                    .size(width = 300.dp, height = 120.dp)
                    .textureBlur(
                        backdrop = backdrop,
                        shape = RectangleShape,
                        blurRadius = 60f,
                        colors = cardColors,
                    ),
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF4060A0)))
            }
            // 模拟 About 标题：DstIn 内容遮罩 + 150f blur + logoBlend。
            Text(
                text = "HyperFVM Compose",
                modifier = Modifier.textureBlur(
                    backdrop = backdrop,
                    shape = RectangleShape,
                    blurRadius = 150f,
                    colors = logoColors,
                    contentBlendMode = ComposeBlendMode.DstIn,
                ),
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = MiuixTheme.textStyles.title1.fontSize,
            )
            // 模拟 About logo 图形：DstIn 内容遮罩（无文字）。
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .textureBlur(
                        backdrop = backdrop,
                        shape = RectangleShape,
                        blurRadius = 150f,
                        colors = logoColors,
                        contentBlendMode = ComposeBlendMode.DstIn,
                    ),
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF3366FF)))
            }

            val warmText = remember { TextFieldState("") }
            TextField(
                state = warmText,
                modifier = Modifier.size(width = 120.dp, height = 56.dp),
                label = "warm",
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            AppCard {
                ArrowPreference(
                    title = "warm",
                    summary = "warm",
                    startAction = {
                        PackImage(
                            id = "warm_missing",
                            modifier = Modifier.size(40.dp),
                        )
                    },
                    onClick = {},
                )
            }
            SmallTitle("warm")
            TipsCard(tips = "warm")
            RemoteItemImage(
                id = "warm_missing",
                modifier = Modifier.size(40.dp),
            )
            // 概率公示等页面的数值文本用 TextAutoSize：首次字号测量会触发段落字体度量初始化。
            Text(
                text = "100%",
                modifier = Modifier.size(width = 80.dp, height = 28.dp),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 10.sp,
                    maxFontSize = 20.sp,
                    stepSize = 0.5.sp,
                ),
            )
            if (settings.isGlassStyle) {
                // 下拉偏好的玻璃分支：登记到页面根宿主，走完整的 GlassDropdownPopup 组合路径。
                val menuHost = remember { GlassMenuHostState() }
                CompositionLocalProvider(LocalGlassMenuHost provides menuHost) {
                    Box {
                        GlassMenuHost(menuHost)
                        AppDropdownPreference(
                            title = "warm",
                            items = listOf("A", "B"),
                            selectedIndex = 0,
                            onSelectedIndexChange = {},
                        )
                    }
                }
            }

            Box(modifier = Modifier.size(width = 620.dp, height = 180.dp)) {
                GlassTopAppBar(
                    title = "warm",
                    isContentScrolled = true,
                    modifier = Modifier.fillMaxWidth(),
                    expandable = false,
                    progressiveBlur = true,
                    backdrop = backdrop,
                    defaultWindowInsetsPadding = false,
                    navigationIcon = {
                        GlassIconButton(onClick = {}) {
                            Box(modifier = Modifier.size(20.dp))
                        }
                    },
                    actions = {
                        AppTopBarIconButton(onClick = {}) {
                            AppTopBarIcon(
                                base = AppIcons.Refresh,
                                glass = AppIcons.GlassRefresh,
                                contentDescription = "warm",
                            )
                        }
                    },
                    bottomContent = {
                        GlassTabRow(
                            tabs = listOf("A", "B"),
                            selectedIndex = 0,
                            onSelect = {},
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        )
                    },
                )
            }
        }
    }
}

/** Windows 桌面端且 Skiko 实际走 OpenGL 时才值得预热（规则与 Skiko 的取值优先级一致）。 */
private fun isWindowsOpenGl(): Boolean {
    if (!System.getProperty("os.name").orEmpty().startsWith("Windows", ignoreCase = true)) return false
    val api = System.getenv("SKIKO_RENDER_API") ?: System.getProperty("skiko.renderApi")
    return api == "OPENGL"
}
