package com.careful.hyperfvm.compose.component.web

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 桌面端的占位实现：没有可用的 WebView，不渲染任何内容。
 *
 * 数据站整页只留在 Android（仪表盘右上角的入口在桌面端不显示），
 * 桌面端正常情况下走不到这里。
 */
@Composable
actual fun AppWebView(
    url: String,
    modifier: Modifier,
    reloadToken: Int,
    backToken: Int,
    darkTheme: Boolean,
    desktopMode: Boolean,
    onShouldNavigate: (url: String, isMainFrame: Boolean) -> WebNavigationDecision,
    onTitleChanged: (String) -> Unit,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onMainFrameError: (String) -> Unit,
    forwardToken: Int,
    stopToken: Int,
    onCanGoForwardChanged: (Boolean) -> Unit,
    onContentColorsChanged: (topColor: Int?, bottomColor: Int?) -> Unit,
) {
    Box(modifier = modifier)
}
