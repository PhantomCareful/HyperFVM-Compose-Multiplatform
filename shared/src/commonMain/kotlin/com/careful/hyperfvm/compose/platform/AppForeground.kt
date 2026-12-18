package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/**
 * App 当前是否处于前台（Android 上对应承载窗口的 Activity 处于 RESUMED）。
 *
 * 界面里的持续动画 / 周期解码拿它当暂停开关：退到后台后停止推进与解码，
 * 回到前台自动恢复，避免后台继续占用 CPU 与帧回调。桌面端恒为 true。
 */
@Composable
expect fun rememberAppInForeground(): Boolean
