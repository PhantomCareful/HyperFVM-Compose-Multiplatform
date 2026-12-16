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

/**
 * 登录上报的实际设备名：厂商 + 型号（型号已带厂商前缀时不重复）。
 * Build 信息普通 App 即可读取，不需要任何权限。
 */
actual val loginDeviceName: String = run {
    val manufacturer = Build.MANUFACTURER.trim()
    val model = Build.MODEL.trim()
    when {
        model.isEmpty() -> manufacturer.ifEmpty { "Android" }
        manufacturer.isEmpty() -> model
        model.startsWith(manufacturer, ignoreCase = true) -> model
        else -> "$manufacturer $model"
    }
}

/** 登录上报的设备平台：与 B 站 Android App 的 `Android<系统版本><厂商>` 格式一致。 */
actual val loginDevicePlatform: String =
    "Android${Build.VERSION.RELEASE}${Build.MANUFACTURER.trim()}"
