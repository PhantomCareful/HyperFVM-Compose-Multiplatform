package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

/**
 * 桌面端没有这些系统授权页，OOBE 流程也不会包含权限页。
 * 万一被走到这里，直接前进到下一步，而不是显示一屏无法操作的空列表。
 */
@Composable
actual fun OobePermissionPage(onBack: () -> Unit, onNext: () -> Unit) {
    LaunchedEffect(Unit) { onNext() }
}
