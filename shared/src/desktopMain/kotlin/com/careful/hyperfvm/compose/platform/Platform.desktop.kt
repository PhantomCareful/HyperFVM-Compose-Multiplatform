package com.careful.hyperfvm.compose.platform

actual val platformName: String =
    "Desktop ${System.getProperty("os.name")} ${System.getProperty("os.version")} / JVM ${System.getProperty("java.version")}"

actual val isDesktopPlatform: Boolean = true

/** 桌面端没有系统级的预见式返回，设置页不显示这一项。 */
actual val supportsPredictiveBackToggle: Boolean = false

/** 桌面端没发现 miuix 展开转场的渲染异常，保持启用。 */
actual val supportsExpansionTransition: Boolean = true
