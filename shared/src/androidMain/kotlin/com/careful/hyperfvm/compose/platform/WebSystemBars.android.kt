package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView

@Composable
actual fun WebSystemBarsEffect(
    lightStatusBarIcons: Boolean,
    lightNavigationBarIcons: Boolean,
    darkTheme: Boolean,
) {
    val view = LocalView.current

    // 离开页面时恢复成主题默认：深色主题配浅色图标（与 MainActivity 的设置一致）。
    DisposableEffect(view, darkTheme) {
        onDispose {
            val controller = view.findWindowController() ?: return@onDispose
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    // 主题切换时 MainActivity 会重跑 enableEdgeToEdge 把图标重置成主题默认，
    // 所以 darkTheme 也在 key 里：切换后重新按网页底色写回明暗。
    LaunchedEffect(view, darkTheme, lightStatusBarIcons, lightNavigationBarIcons) {
        val controller = view.findWindowController() ?: return@LaunchedEffect
        controller.isAppearanceLightStatusBars = lightStatusBarIcons
        controller.isAppearanceLightNavigationBars = lightNavigationBarIcons
    }
}
