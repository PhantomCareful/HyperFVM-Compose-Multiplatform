package com.careful.hyperfvm.compose.platform

import android.os.Build

actual val platformName: String = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"

actual val isDesktopPlatform: Boolean = false

/** 运行时开关靠 `ApplicationInfo.setEnableOnBackInvokedCallback`，Android 14（API 34）起才有。 */
actual val supportsPredictiveBackToggle: Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

/** miuix 的展开渲染在 Android 12 及更早实测异常，Android 13 起才启用。 */
actual val supportsExpansionTransition: Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
