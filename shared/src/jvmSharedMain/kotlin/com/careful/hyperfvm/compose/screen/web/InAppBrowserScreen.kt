package com.careful.hyperfvm.compose.screen.web

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.component.web.AppWebView
import com.careful.hyperfvm.compose.component.web.WebLoadFailed
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.WebSystemBarsEffect
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 顶栏下细进度条的隐现节奏：与浏览器一致，出现要快，收尾稍慢。 */
private const val WebProgressRevealMillis = 120
private const val WebProgressHideMillis = 240
private const val WebProgressTweenMillis = 180

/** 顶栏下细进度条的粗细。 */
private val WebProgressHeight = 3.dp

/** 顶栏 / 底栏动态取色的过渡时长：换色要平滑，不要瞬间跳变。 */
private const val WebChromeColorTweenMillis = 320

/** 按底色相对亮度挑黑 / 白前景的阈值：亮过它就配深色图标，暗过它就配浅色图标。 */
private const val ReadableLuminanceThreshold = 0.5f

/**
 * 通用的内置网页浏览页：整页内嵌 [initialUrl]（美食数据站与公会页的网页入口共用）。
 *
 * 所有网页浏览都在本页的同一个 WebView 里完成：页内跳转都不再压新页面。
 * 系统返回键先沿网页历史后退，退到头再弹「二次确认」，确认后才调用 [onBack]；
 * 顶栏左上角返回不参与网页历史，点击直接弹退出确认（[exitConfirmSummary]）。
 *
 * 顶栏固定为轻透磨砂 + 小标题、标题留空，只留左上角返回；网页操作集中在底栏：
 * 后退、前进、刷新 / 停止加载、用外部浏览器打开（见 [WebBrowserBottomBar]）。
 * 顶栏关闭了模糊取样层——WebView 被录进离屏图层会整页闪烁（见 ScreenScaffold
 * 的 disableBlurBackdrop），底栏与顶栏退成实色，并按网页可视区顶部 / 底部的主色
 * 动态取色（见 AppWebView 的 onContentColorsChanged）：底色与前景黑白用同一节奏
 * 渐变过渡，状态栏 / 手势条图标明暗跟着顶 / 底栏明暗走，连成一片沉浸的网页边框。
 *
 * 横滑返回在路由注册处关掉（见 HyperFVMApp），横向手势留给网页本身。
 *
 * @param initialUrl 进入页面时加载的初始地址
 * @param exitConfirmSummary 退出确认弹窗的说明文案
 * @param onBack 离开本页（返回上一级）
 */
@Composable
fun InAppBrowserScreen(
    initialUrl: String,
    exitConfirmSummary: String,
    onBack: () -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    var reloadToken by remember { mutableIntStateOf(0) }
    var backToken by remember { mutableIntStateOf(0) }
    var forwardToken by remember { mutableIntStateOf(0) }
    var stopToken by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    // 当前正在看的地址：页内跳转后「用浏览器打开」与失败层出口都跟着它走。
    var currentUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    // 网页历史能不能后退：系统返回据此决定先回上一网页还是弹退出确认。
    var webCanGoBack by remember { mutableStateOf(false) }
    // 网页历史能不能前进：底栏前进按钮据此置灰禁用。
    var webCanGoForward by remember { mutableStateOf(false) }
    // 退出浏览页的二次确认：顶栏返回直接弹，系统返回在网页退到头后才弹，防误触直接离开。
    var showExitConfirm by remember { mutableStateOf(false) }
    // 主框架加载进度：0..100；-1 表示当前没有加载中，顶栏下的细进度条不显示。
    var loadProgress by remember { mutableIntStateOf(-1) }
    val goBackOrExit: () -> Unit = { if (webCanGoBack) backToken += 1 else showExitConfirm = true }
    // 加载中（0..99）：进度条显示、底栏刷新按钮显示为停止加载。
    val isLoading = loadProgress in 0..99
    val progressFraction by animateFloatAsState(
        targetValue = loadProgress.coerceAtLeast(0) / 100f,
        animationSpec = tween(WebProgressTweenMillis),
        label = "webProgress",
    )
    // 顶 / 底栏的动态取色样本：网页当前可视区顶部 / 底部条带的主色。
    // 取不到（PixelCopy 失败）时保持旧值；新页加载期间也保留旧色，取到新色再过渡。
    var topBarSample by remember { mutableStateOf<Color?>(null) }
    var bottomBarSample by remember { mutableStateOf<Color?>(null) }
    val themeSurface = MiuixTheme.colorScheme.surface
    val themeContent = MiuixTheme.colorScheme.onBackground
    val darkTheme = isInDarkTheme()
    // 前景色（图标 / 分隔线）按采样色亮度在黑、白之间选，不跟着主题走：
    // 网页底色是黑是白都不能让图标看不见。底色与前景色用同一时长一起渐变。
    val topBarColor by animateColorAsState(
        targetValue = topBarSample ?: themeSurface,
        animationSpec = tween(WebChromeColorTweenMillis),
        label = "webTopBarColor",
    )
    val bottomBarColor by animateColorAsState(
        targetValue = bottomBarSample ?: themeSurface,
        animationSpec = tween(WebChromeColorTweenMillis),
        label = "webBottomBarColor",
    )
    val topBarContentColor by animateColorAsState(
        targetValue = topBarSample?.readableContentColor() ?: themeContent,
        animationSpec = tween(WebChromeColorTweenMillis),
        label = "webTopBarContentColor",
    )
    val bottomBarContentColor by animateColorAsState(
        targetValue = bottomBarSample?.readableContentColor() ?: themeContent,
        animationSpec = tween(WebChromeColorTweenMillis),
        label = "webBottomBarContentColor",
    )

    // 系统栏图标明暗跟着过渡中的顶 / 底栏底色走：浅底配深图标，深底配浅图标。
    // 离开页面时恢复成 App 主题默认（见 WebSystemBarsEffect）。
    WebSystemBarsEffect(
        lightStatusBarIcons = topBarColor.luminance() > ReadableLuminanceThreshold,
        lightNavigationBarIcons = bottomBarColor.luminance() > ReadableLuminanceThreshold,
        darkTheme = darkTheme,
    )

    // 系统返回键：全程接管，有网页历史先回上一网页，退到头再弹退出确认。
    // 弹窗打开时由弹窗自己的返回处理器先接住（后注册优先），
    // 这时的返回只关弹窗，不会又被当成一次退出请求。
    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = true,
        onBackCompleted = { goBackOrExit() },
    )

    ScreenScaffold(
        title = "",
        // 二级页没有外层 Pager 的底栏，底部由本页底栏自己避让系统栏。
        outerPadding = PaddingValues(0.dp),
        // 网页整页只有一条内容：顶栏固定收起成小标题，不跟滚动折叠；
        // 固定轻透磨砂，不随主题风格换成玻璃顶栏；不挂模糊取样层，WebView 才不会闪。
        compactTitle = true,
        forceFrostedTopBar = true,
        disableBlurBackdrop = true,
        // 顶栏底色与图标色按网页顶部内容动态取色，新色平滑过渡。
        topBarColor = topBarColor,
        topBarContentColor = topBarContentColor,
        // 顶栏返回按钮不沿网页历史走：点击直接弹退出确认；
        // 系统返回仍先沿网页历史后退，退到头再弹退出确认（见 goBackOrExit）。
        onBack = { showExitConfirm = true },
        // 网页操作集中在底栏：后退 / 前进按网页历史可用性置灰，刷新与停止共用一个按钮。
        bottomBar = {
            WebBrowserBottomBar(
                canGoBack = webCanGoBack,
                canGoForward = webCanGoForward,
                loading = isLoading,
                onBack = { backToken += 1 },
                onForward = { forwardToken += 1 },
                onRefreshOrStop = {
                    if (isLoading) {
                        stopToken += 1
                    } else {
                        // 失败层还挂着时重试：先撤掉失败层，重载开始后不会残留在页面上。
                        error = null
                        reloadToken += 1
                    }
                },
                onOpenBrowser = { openUrl(env, toaster, currentUrl) },
                backgroundColor = bottomBarColor,
                contentColor = bottomBarContentColor,
            )
        },
        overlay = { _ ->
            // 退出确认：顶栏返回直接弹；系统返回在网页没有可后退历史时才弹。
            AppDialog(
                show = showExitConfirm,
                title = "二次确认",
                summary = exitConfirmSummary,
                onDismissRequest = { showExitConfirm = false },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AppDialogButton(
                        text = "取消",
                        onClick = { showExitConfirm = false },
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(20.dp))
                    AppDialogButton(
                        text = "退出",
                        onClick = {
                            showExitConfirm = false
                            onBack()
                        },
                        modifier = Modifier.weight(1f),
                        role = AppDialogButtonRole.Primary,
                    )
                }
            }
        },
    ) { padding ->
        // 内容区让出顶栏与底栏：网页、进度条与失败层都止于底栏上方；
        // 底栏自己把底色铺到屏幕底边并避让系统手势条。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AppWebView(
                url = initialUrl,
                modifier = Modifier.fillMaxSize(),
                reloadToken = reloadToken,
                backToken = backToken,
                forwardToken = forwardToken,
                stopToken = stopToken,
                darkTheme = darkTheme,
                onShouldNavigate = { target ->
                    if (target.startsWith("http://") || target.startsWith("https://")) {
                        // http(s) 全部留在本页的同一个 WebView 里浏览（含首页锚点）。
                        false
                    } else {
                        // tel: / mailto: / intent: 等交给系统；打不开时 openUrl 会给提示。
                        openUrl(env, toaster, target)
                        true
                    }
                },
                onTitleChanged = {},
                onPageStarted = { startedUrl ->
                    if (startedUrl.isNotEmpty()) currentUrl = startedUrl
                    error = null
                    loadProgress = 0
                },
                onProgressChanged = { loadProgress = it },
                onCanGoBackChanged = { webCanGoBack = it },
                onMainFrameError = { message ->
                    error = message
                    loadProgress = -1
                },
                onCanGoForwardChanged = { webCanGoForward = it },
                onContentColorsChanged = { top, bottom ->
                    // 取不到的分量保持旧色，不把顶 / 底栏闪回主题色。
                    if (top != null) topBarSample = Color(top)
                    if (bottom != null) bottomBarSample = Color(bottom)
                },
            )
            // 浏览器式加载进度条：紧贴顶栏底边，加载完（100）或被停止就淡出。
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(tween(WebProgressRevealMillis)),
                exit = fadeOut(tween(WebProgressHideMillis)),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                LinearProgressIndicator(
                    progress = progressFraction,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        backgroundColor = Color.Transparent,
                    ),
                    height = WebProgressHeight,
                )
            }
            val failure = error
            if (failure != null) {
                WebLoadFailed(
                    message = failure,
                    onRetry = {
                        error = null
                        reloadToken += 1
                    },
                    onOpenBrowser = { openUrl(env, toaster, currentUrl) },
                )
            }
        }
    }
}

/**
 * 按底色相对亮度挑前景色：浅底配黑、深底配白，顶 / 底栏的图标与分隔线
 * 在网页动态取色后的底色上始终清晰。
 */
private fun Color.readableContentColor(): Color =
    if (luminance() > ReadableLuminanceThreshold) Color.Black else Color.White
