package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/**
 * 查看器的返回手势/返回键拦截。
 *
 * Android 走 `OnBackPressedDispatcher`，桌面端没有这套系统手势（返回动作由标题栏返回按钮或
 * Esc 完成），actual 是空实现。默认参数只写在 expect 上，actual 不再重复。
 */
@Composable
expect fun ViewerBackHandler(enabled: Boolean = true, onBack: () -> Unit)

/**
 * 查看器打开期间的系统栏配置。
 *
 * [hideStatusBarContent] 为 true 时隐藏状态栏内容，为 false（开始关闭转场）时恢复显示。
 * 状态栏的 insets 占位由 Android 窗口层固定成真实高度（忽略可见性），所以内容隐藏
 * 期间页面布局不会跟着收缩、上移；查看器是黑底，系统栏图标切成浅色，退出卸载时
 * 恢复进入前的明暗配置。桌面端没有系统栏，actual 是空实现。
 */
@Composable
expect fun ViewerSystemBarsEffect(hideStatusBarContent: Boolean)
