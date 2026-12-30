package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.runtime.Composable

/**
 * OOBE 权限申请页：复用授权检查页的四张权限卡，外加底部「下一步」。
 *
 * 这一整套只在 Android 上有意义（流程按 [com.careful.hyperfvm.compose.platform.PlatformCapabilities.systemPermissions]
 * 决定是否包含它），所以实现整个放在 androidMain；桌面端实际不会走到。
 */
@Composable
expect fun OobePermissionPage(onBack: () -> Unit, onNext: () -> Unit)
