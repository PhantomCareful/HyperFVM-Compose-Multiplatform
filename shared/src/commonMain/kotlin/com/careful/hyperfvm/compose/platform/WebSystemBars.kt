package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/**
 * 内置浏览器页面的系统栏图标明暗：状态栏图标跟顶栏底色、手势条图标跟底栏底色。
 *
 * Android 用系统栏控制器页面级改写窗口图标明暗；离开页面时把图标恢复成 App 主题
 * 默认的明暗（深色主题配浅色图标）。桌面端没有系统栏图标，actual 是空实现。
 *
 * @param lightStatusBarIcons 状态栏图标是否用深色（浅底色上才看得清）。
 * @param lightNavigationBarIcons 手势条图标是否用深色（浅底色上才看得清）。
 * @param darkTheme App 当前是否深色主题：决定离开页面时恢复的图标明暗。
 */
@Composable
expect fun WebSystemBarsEffect(
    lightStatusBarIcons: Boolean,
    lightNavigationBarIcons: Boolean,
    darkTheme: Boolean,
)
