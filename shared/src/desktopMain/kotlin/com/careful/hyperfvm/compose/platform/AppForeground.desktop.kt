package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/** 桌面端没有前后台切换：恒为 true，动画在组合期间持续播放。 */
@Composable
actual fun rememberAppInForeground(): Boolean = true
