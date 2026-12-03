package com.careful.hyperfvm.compose.screen.web

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.component.web.AppWebView
import com.careful.hyperfvm.compose.component.web.WebLoadFailed
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.icon.extended.Refresh

/** 美食数据站的主页地址；失败重试都围绕这一个入口。 */
private const val DataStationHomeUrl = "https://msdzls.cn/"

/** 顶栏下细进度条的隐现节奏：与浏览器一致，出现要快，收尾稍慢。 */
private const val WebProgressRevealMillis = 120
private const val WebProgressHideMillis = 240
private const val WebProgressTweenMillis = 180

/** 顶栏下细进度条的粗细。 */
private val WebProgressHeight = 3.dp

/**
 * 美食数据站：从仪表盘右上角的站点图标进入，整页内嵌 [DataStationHomeUrl]。
 *
 * 所有网页浏览都在本页的同一个 WebView 里完成：点卡片、页内跳转都不再压新页面，
 * 返回按钮与系统返回键先沿网页历史后退，退到头再弹「二次确认」，确认后才退回仪表盘。
 *
 * 顶栏固定为轻透磨砂 + 小标题、标题留空：网页内容自己就是导航，只保留左上角
 * 返回与右上角刷新、「用浏览器打开」两条出口。顶栏关闭了模糊取样层——WebView
 * 被录进离屏图层会整页闪烁（见 ScreenScaffold 的 disableBlurBackdrop）。
 *
 * 横滑返回在路由注册处关掉（见 HyperFVMApp），横向手势留给网页本身。
 */
@Composable
fun DataStationScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    var reloadToken by remember { mutableIntStateOf(0) }
    var backToken by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    // 当前正在看的地址：页内跳转后「用浏览器打开」与失败层出口都跟着它走。
    var currentUrl by remember { mutableStateOf(DataStationHomeUrl) }
    // 网页历史能不能后退：能后退时返回按钮走网页历史，退到头才弹退出确认。
    var webCanGoBack by remember { mutableStateOf(false) }
    // 退出数据站的二次确认：网页退到头后再按返回才弹，防一次误触直接离开。
    var showExitConfirm by remember { mutableStateOf(false) }
    // 主框架加载进度：0..100；-1 表示当前没有加载中，顶栏下的细进度条不显示。
    var loadProgress by remember { mutableIntStateOf(-1) }
    val goBackOrExit: () -> Unit = { if (webCanGoBack) backToken += 1 else showExitConfirm = true }
    val progressFraction by animateFloatAsState(
        targetValue = loadProgress.coerceAtLeast(0) / 100f,
        animationSpec = tween(WebProgressTweenMillis),
        label = "webProgress",
    )

    // 系统返回键与顶栏返回同一条逻辑：全程接管，有网页历史先回上一网页，
    // 没有历史弹退出确认。弹窗打开时由弹窗自己的返回处理器先接住（后注册优先），
    // 这时的返回只关弹窗，不会又被当成一次退出请求。
    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = true,
        onBackCompleted = { goBackOrExit() },
    )

    ScreenScaffold(
        title = "",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        // 网页整页只有一条内容：顶栏固定收起成小标题，不跟滚动折叠；
        // 固定轻透磨砂，不随主题风格换成玻璃顶栏；不挂模糊取样层，WebView 才不会闪。
        compactTitle = true,
        forceFrostedTopBar = true,
        disableBlurBackdrop = true,
        onBack = goBackOrExit,
        actions = {
            IconButton(onClick = { reloadToken += 1 }) {
                Icon(
                    imageVector = MiuixIcons.Refresh,
                    contentDescription = "刷新",
                )
            }
            IconButton(onClick = { openUrl(env, toaster, currentUrl) }) {
                Icon(
                    imageVector = MiuixIcons.Link,
                    contentDescription = "用浏览器打开",
                )
            }
        },
        overlay = { _ ->
            // 退出确认：只在真正离开数据站（网页没可后退的历史）时弹，页内后退不打扰。
            AppDialog(
                show = showExitConfirm,
                title = "二次确认",
                summary = "是否退出美食数据站？",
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
        // 内容区只让出顶栏：底部不再扣系统导航栏的高度，网页一直铺到手势条下面，
        // 导航条（窗口已 edge-to-edge 透明）直接浮在网页上，不再露出一条纯色占位。
        val topInset = padding.calculateTopPadding()
        Box(modifier = Modifier.fillMaxSize()) {
            AppWebView(
                url = DataStationHomeUrl,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topInset),
                reloadToken = reloadToken,
                backToken = backToken,
                darkTheme = isInDarkTheme(),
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
            )
            // 浏览器式加载进度条：紧贴顶栏底边，加载完（100）就淡出。
            AnimatedVisibility(
                visible = loadProgress in 0..99,
                enter = fadeIn(tween(WebProgressRevealMillis)),
                exit = fadeOut(tween(WebProgressHideMillis)),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                LinearProgressIndicator(
                    progress = progressFraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = topInset),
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
                    modifier = Modifier.padding(top = topInset),
                )
            }
        }
    }
}
