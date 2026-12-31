package com.careful.hyperfvm.compose.data.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.KeyValueStore
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_LIGHT
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

/**
 * 全量用户设置。
 *
 * 字段按设置页的分组排列；新增字段时必须同步补上 [SettingsStore] 里的读写映射，
 * 否则重启后会静默回到默认值。
 */
data class AppSettings(
    // 窗口（仅桌面端生效）
    /** 点窗口关闭按钮时的行为，取值见 [CloseAction]；Android 端不使用。 */
    val closeAction: Int = CloseAction.MinimizeToTray,
    // 外观
    val colorMode: Int = 0,
    val keyColorIndex: Int = 0,
    val paletteStyle: Int = 0,
    val colorSpec: Int = 0,
    /** 高级材质：顶栏 / 底栏 / 弹层模糊与关于页动态背景的总开关，也是柔光玻璃的生效前提。 */
    val enableBlur: Boolean = true,
    /** 主题风格，取值见 [ThemeStyle]：决定顶栏模糊形式、底栏样式与各组件材质；仅高级材质开启时生效。 */
    val themeStyle: Int = ThemeStyle.Frosted,
    /** 全局界面缩放：只缩放 dp 的密度，不影响系统的字体缩放。 */
    val uiScale: Float = 1f,
    // 交互
    /**
     * 从屏幕边缘滑动返回上一页；关掉后只能走系统返回键 / 返回手势。
     * 仅 Android 端生效，桌面端不提供这一项且始终关闭（见 [isSlideBackEffective]）。
     */
    val slideBackEnabled: Boolean = true,
    /**
     * 预见式返回动画：转场跟返回手势同时进行。
     *
     * 仅 Android 14+ 可设置，默认开启；桌面端与低版本 Android 上设置页不显示这一项，
     * 存着的值原样保留。开关写进 `ApplicationInfo.enableOnBackInvokedCallback`，
     * 由 MainActivity 在启动时应用，切换后重建 Activity 生效。
     */
    val predictiveBack: Boolean = true,
    val scrollEndHaptic: Boolean = true,
    val pageUserScroll: Boolean = true,
    /** 左右滑动的接管方式：0 = 默认，1 = 跨轴拦截。 */
    val pagerInterceptionMode: Int = 1,
    /** 页面转场样式：0 = Miuix 默认滑动，1 = AOSP 跨应用卡片，2 = 一镜到底展开。角标裁剪与变暗固定开启。 */
    val navTransitionStyle: Int = 0,
    // 底部导航
    val navigationBarMode: Int = 0,
    val useFloatingNavigationBar: Boolean = false,
    /** 选项见 [FloatingBarStyle]：数值固定，名字与外观随「高级材质 + 主题风格」变化。 */
    val floatingNavigationBarStyle: Int = 0,
    // 防御卡全能数据库
    /** 目录排序偏好，取值见 [CardCatalogOrderMode]：0 = 按拼音顺序，1 = 按数据表类别顺序。 */
    val cardCatalogOrderMode: Int = CardCatalogOrderMode.Pinyin,
    /** 是否启用详情页翻页功能：开启时从目录进入详情页会在底栏区域显示上/下一张按钮，默认开启。 */
    val cardPagingEnabled: Boolean = true,
    /** 防御卡形态大图的展示偏好，取值见 [CardFormImageMode]：0 = 静态图，1 = 动态图。 */
    val cardFormImageMode: Int = CardFormImageMode.Static,
    /**
     * 动态图画布尺寸偏好，取值见 [CardFormCanvasMode]：0 = 固定尺寸，1 = 自适应；
     * 仅 [cardFormImageMode] 选动态图时生效。
     */
    val cardFormCanvasMode: Int = CardFormCanvasMode.Fixed,
    /** 售后服务弹层的显示高度，取值见 [CardServiceSheetHeightMode]：0 = 半屏显示，1 = 全屏显示。 */
    val cardServiceSheetHeightMode: Int = CardServiceSheetHeightMode.Half,
    // 安全
    /** 保护锁：进入温馨礼包链接管理前是否先验证身份；默认关闭，设备没有可用验证手段时这一项不生效。 */
    val contentBiometricAuth: Boolean = false,
)

/**
 * 桌面端点窗口关闭按钮时的行为。
 *
 * 默认收回托盘：桌面端没有系统管家托住进程，误点关闭不该把后台任务一起丢掉；
 * 想要「点叉即退出」的用户可以在设置里切成 [Exit]。
 */
object CloseAction {
    const val MinimizeToTray = 0
    const val Exit = 1
}

/**
 * 防御卡目录的排序偏好。
 *
 * 同时决定目录页的布局：两种模式右上角都有筛选按钮；按拼音顺序额外保留右侧字母
 * 索引条，按数据表类别顺序每个分类前放分节标题，并在筛选按钮右侧追加目录按钮。
 */
object CardCatalogOrderMode {
    /** 按主名拼音排序，按首字母分节（默认）。 */
    const val Pinyin = 0
    /** 按数据表所属分类与详情库登记顺序排序，按分类分节。 */
    const val Category = 1
}

/** 防御卡形态大图的展示偏好。 */
object CardFormImageMode {
    const val Static = 0
    const val Animated = 1
}

/** 动态图画布尺寸偏好。 */
object CardFormCanvasMode {
    /** 固定 200×175 画布，与静态大图同尺寸。 */
    const val Fixed = 0
    /** 宽度固定为单张宽度，高度按动图公共画布比例自适应。 */
    const val Adaptive = 1
}

/** 售后服务弹层的显示高度偏好。 */
object CardServiceSheetHeightMode {
    /** 最多占半屏，底下仍露出卡片页（默认）。 */
    const val Half = 0
    /** 最多占满整屏。 */
    const val Full = 1
}

/**
 * 主题风格。
 *
 * - [Frosted]：轻透磨砂（OS3），沿用磨砂材质与高斯模糊顶栏；
 * - [Glass]：柔光玻璃（OS4 Glass Material），顶栏固定渐进模糊，底栏固定 OS4 悬浮胶囊。
 *   依赖 RuntimeShader（仅 Android 13+），更早的系统上不会出现这个选项，见 [SettingsStore.read]。
 *
 * 两档的顶栏模糊形式不提供混搭；[Glass] 只在「高级材质」开启时生效，
 * 关闭高级材质时先回落轻透磨砂路线，重新打开后恢复（取值本身保留）。
 */
object ThemeStyle {
    const val Frosted = 0
    const val Glass = 1
}

/** 是否走柔光玻璃路线：既要选了玻璃，也要高级材质开着（玻璃离不开模糊）。 */
val AppSettings.isGlassStyle: Boolean
    get() = enableBlur && themeStyle == ThemeStyle.Glass

/**
 * 实际生效的横滑返回开关。
 *
 * 这一项只在 Android 端提供；桌面端设置页隐藏了它，但存着的默认值仍然是 true，
 * 不能让它把 Windows 上的边缘横滑返回偷偷打开，所以桌面端一律按关闭处理。
 */
val AppSettings.isSlideBackEffective: Boolean
    get() = !isDesktopPlatform && slideBackEnabled

/**
 * 悬浮底栏样式的持久化编号。
 *
 * 下拉框的名字与外观随「高级材质 + 主题风格」变化，编号本身不变：
 * - 高级材质关 → [Default] 实色「默认」栏，[LiquidGlass] 退成「滑块」，[BouncyGlass] 同样退成滑块
 * - 高级材质开 + 轻透磨砂 → [Default] 「高光描边」栏，[LiquidGlass] / [BouncyGlass] 两档液态玻璃
 * - 高级材质开 + 柔光玻璃 → [Default] 就是 OS4 玻璃胶囊本身，液态玻璃两档照旧可选
 *
 * [Highlight] 与 [Slider] 两个编号保留用于兼容旧设置；
 * 新写入只会落 [Default]、[LiquidGlass] 或 [BouncyGlass]。
 */
object FloatingBarStyle {
    const val Default = 0
    const val Highlight = 1
    const val LiquidGlass = 2
    const val Slider = 3
    const val BouncyGlass = 4
}

/** 底栏是否走液态玻璃路线（含历史滑块编号与 Q弹）。 */
val AppSettings.isLiquidGlassBar: Boolean
    get() = floatingNavigationBarStyle >= FloatingBarStyle.LiquidGlass

/** 是否选的是「液态玻璃（Q弹）」；高级材质关时会退成滑块，这个判断只在高级材质开时有效。 */
val AppSettings.isBouncyGlassBar: Boolean
    get() = floatingNavigationBarStyle == FloatingBarStyle.BouncyGlass

val LocalAppSettings = staticCompositionLocalOf<AppSettings> {
    error("No AppSettings provided!")
}

val LocalUpdateSettings = staticCompositionLocalOf<((AppSettings) -> AppSettings) -> Unit> {
    error("No AppSettings updater provided!")
}

/**
 * 设置仓库。落盘走 [KeyValueStore]：Android 是 SharedPreferences，桌面是 Properties 文件。
 *
 * [settings] 是可观察的 Compose 状态，读它会自动订阅；写入只走 [update]，
 * 这样内存状态和磁盘状态不会分叉。
 */
class SettingsStore(env: AppEnv) {

    private val prefs: KeyValueStore = env.prefs(PREFS_NAME)

    var settings: AppSettings by mutableStateOf(read())
        private set

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(settings)
        if (next == settings) return
        settings = next
        write(next)
    }

    private fun read(): AppSettings {
        val d = AppSettings()
        // 柔光玻璃依赖 RuntimeShader（Android 13 起）：更早的系统上即使存着「玻璃」也统一落回轻透磨砂，
        // 不让「设置里没有主题风格、界面却还是玻璃」这种错位出现。
        val themeStyle = if (isRuntimeShaderSupported()) {
            prefs.getInt(KEY_THEME_STYLE, d.themeStyle)
        } else {
            ThemeStyle.Frosted
        }
        return AppSettings(
            closeAction = prefs.getInt(KEY_CLOSE_ACTION, d.closeAction),
            colorMode = prefs.getInt(KEY_COLOR_MODE, d.colorMode),
            keyColorIndex = prefs.getInt(KEY_KEY_COLOR, d.keyColorIndex),
            paletteStyle = prefs.getInt(KEY_PALETTE_STYLE, d.paletteStyle),
            colorSpec = prefs.getInt(KEY_COLOR_SPEC, d.colorSpec),
            // 柔光玻璃不强制打开高级材质：关掉高级材质后 isGlassStyle 自身回落到轻透磨砂，
            // 重新打开时恢复存着的「玻璃」，读写都不需要纠偏。
            enableBlur = prefs.getBoolean(KEY_BLUR, d.enableBlur),
            themeStyle = themeStyle,
            uiScale = prefs.getFloat(KEY_UI_SCALE, d.uiScale),
            slideBackEnabled = prefs.getBoolean(KEY_SLIDE_BACK, d.slideBackEnabled),
            predictiveBack = prefs.getBoolean(KEY_PREDICTIVE_BACK, d.predictiveBack),
            scrollEndHaptic = prefs.getBoolean(KEY_SCROLL_HAPTIC, d.scrollEndHaptic),
            pageUserScroll = prefs.getBoolean(KEY_PAGE_SCROLL, d.pageUserScroll),
            // 拦截档只有 0 / 1，存量取值 2 统一落到「默认」（0）。
            pagerInterceptionMode = prefs.getInt(KEY_PAGER_MODE, d.pagerInterceptionMode).let { if (it == 2) 0 else it },
            navTransitionStyle = prefs.getInt(KEY_NAV_TRANSITION, d.navTransitionStyle),
            navigationBarMode = prefs.getInt(KEY_NAV_MODE, d.navigationBarMode),
            useFloatingNavigationBar = prefs.getBoolean(KEY_NAV_FLOATING, d.useFloatingNavigationBar),
            floatingNavigationBarStyle = prefs.getInt(KEY_NAV_FLOATING_STYLE, d.floatingNavigationBarStyle),
            cardCatalogOrderMode = prefs.getInt(KEY_CARD_CATALOG_ORDER_MODE, d.cardCatalogOrderMode)
                .coerceIn(CardCatalogOrderMode.Pinyin, CardCatalogOrderMode.Category),
            cardPagingEnabled = prefs.getBoolean(KEY_CARD_PAGING_ENABLED, d.cardPagingEnabled),
            cardFormImageMode = prefs.getInt(KEY_CARD_FORM_IMAGE_MODE, d.cardFormImageMode)
                .coerceIn(CardFormImageMode.Static, CardFormImageMode.Animated),
            cardFormCanvasMode = prefs.getInt(KEY_CARD_FORM_CANVAS_MODE, d.cardFormCanvasMode)
                .coerceIn(CardFormCanvasMode.Fixed, CardFormCanvasMode.Adaptive),
            cardServiceSheetHeightMode = prefs.getInt(KEY_CARD_SERVICE_SHEET_HEIGHT_MODE, d.cardServiceSheetHeightMode)
                .coerceIn(CardServiceSheetHeightMode.Half, CardServiceSheetHeightMode.Full),
            contentBiometricAuth = prefs.getBoolean(KEY_BIOMETRIC, d.contentBiometricAuth),
        )
    }

    private fun write(s: AppSettings) {
        prefs.putInt(KEY_CLOSE_ACTION, s.closeAction)
        prefs.putInt(KEY_COLOR_MODE, s.colorMode)
        prefs.putInt(KEY_KEY_COLOR, s.keyColorIndex)
        prefs.putInt(KEY_PALETTE_STYLE, s.paletteStyle)
        prefs.putInt(KEY_COLOR_SPEC, s.colorSpec)
        prefs.putBoolean(KEY_BLUR, s.enableBlur)
        prefs.putInt(KEY_THEME_STYLE, s.themeStyle)
        prefs.putFloat(KEY_UI_SCALE, s.uiScale)
        prefs.putBoolean(KEY_SLIDE_BACK, s.slideBackEnabled)
        prefs.putBoolean(KEY_PREDICTIVE_BACK, s.predictiveBack)
        prefs.putBoolean(KEY_SCROLL_HAPTIC, s.scrollEndHaptic)
        prefs.putBoolean(KEY_PAGE_SCROLL, s.pageUserScroll)
        prefs.putInt(KEY_PAGER_MODE, s.pagerInterceptionMode)
        prefs.putInt(KEY_NAV_TRANSITION, s.navTransitionStyle)
        prefs.putInt(KEY_NAV_MODE, s.navigationBarMode)
        prefs.putBoolean(KEY_NAV_FLOATING, s.useFloatingNavigationBar)
        prefs.putInt(KEY_NAV_FLOATING_STYLE, s.floatingNavigationBarStyle)
        prefs.putInt(KEY_CARD_CATALOG_ORDER_MODE, s.cardCatalogOrderMode)
        prefs.putBoolean(KEY_CARD_PAGING_ENABLED, s.cardPagingEnabled)
        prefs.putInt(KEY_CARD_FORM_IMAGE_MODE, s.cardFormImageMode)
        prefs.putInt(KEY_CARD_FORM_CANVAS_MODE, s.cardFormCanvasMode)
        prefs.putInt(KEY_CARD_SERVICE_SHEET_HEIGHT_MODE, s.cardServiceSheetHeightMode)
        prefs.putBoolean(KEY_BIOMETRIC, s.contentBiometricAuth)
        prefs.commit()
    }

    companion object {
        private const val PREFS_NAME = "hyperfvm_settings"

        private const val KEY_CLOSE_ACTION = "closeAction"
        private const val KEY_COLOR_MODE = "colorMode"
        private const val KEY_KEY_COLOR = "keyColorIndex"
        private const val KEY_PALETTE_STYLE = "paletteStyle"
        private const val KEY_COLOR_SPEC = "colorSpec"
        private const val KEY_BLUR = "enableBlur"
        private const val KEY_THEME_STYLE = "themeStyle"
        private const val KEY_UI_SCALE = "uiScale"
        private const val KEY_SLIDE_BACK = "slideBackEnabled"
        private const val KEY_PREDICTIVE_BACK = "predictiveBack"
        private const val KEY_SCROLL_HAPTIC = "scrollEndHaptic"
        private const val KEY_PAGE_SCROLL = "pageUserScroll"
        private const val KEY_PAGER_MODE = "pagerInterceptionMode"
        private const val KEY_NAV_TRANSITION = "navTransitionStyle"
        private const val KEY_NAV_MODE = "navigationBarMode"
        private const val KEY_NAV_FLOATING = "useFloatingNavigationBar"
        private const val KEY_NAV_FLOATING_STYLE = "floatingNavigationBarStyle"
        private const val KEY_CARD_CATALOG_ORDER_MODE = "cardCatalogOrderMode"
        private const val KEY_CARD_PAGING_ENABLED = "cardPagingEnabled"
        private const val KEY_CARD_FORM_IMAGE_MODE = "cardFormImageMode"
        private const val KEY_CARD_FORM_CANVAS_MODE = "cardFormCanvasMode"
        private const val KEY_CARD_SERVICE_SHEET_HEIGHT_MODE = "cardServiceSheetHeightMode"

        /** 保护锁的存储键，默认关闭。 */
        private const val KEY_BIOMETRIC = "protectLock"

        /**
         * 只读一次配色模式并换算成「是否深色」，供非 Compose 环境（如查看器的系统栏）使用。
         *
         * 与 `MainActivity` 里推导系统栏样式的逻辑一致：固定浅/深色直接返回，
         * 「跟随系统」时才去读系统的夜间模式。
         */
        fun isDarkMode(env: AppEnv): Boolean {
            val prefs = env.prefs(PREFS_NAME)
            return when (prefs.getInt(KEY_COLOR_MODE, AppSettings().colorMode)) {
                COLOR_MODE_LIGHT, COLOR_MODE_MONET_LIGHT -> false
                COLOR_MODE_DARK, COLOR_MODE_MONET_DARK -> true
                else -> env.isSystemDark()
            }
        }
    }
}
