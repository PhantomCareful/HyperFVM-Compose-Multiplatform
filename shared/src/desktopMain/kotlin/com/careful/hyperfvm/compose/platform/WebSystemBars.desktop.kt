package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/**
 * 桌面端没有系统栏图标，内置浏览器页面的动态取色也不在桌面端生效；
 * 这里不改变任何窗口状态。
 */
@Composable
actual fun WebSystemBarsEffect(
    lightStatusBarIcons: Boolean,
    lightNavigationBarIcons: Boolean,
    darkTheme: Boolean,
) {
}
