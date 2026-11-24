package com.careful.hyperfvm.compose.platform

/**
 * 平台名，用于启动日志与设置页「关于」信息。
 *
 * 这是 KMP 骨架的探针：确认 commonMain 里的 expect 能分别落到 androidMain / desktopMain。
 */
expect val platformName: String

/**
 * 是否为桌面端。
 *
 * 用来分流鼠标专属的交互（如拖拽滚动）：Compose Desktop 的可滚动容器只认滚轮，
 * 按住鼠标拖动不会动，需要自己包一层。
 */
expect val isDesktopPlatform: Boolean

/**
 * 系统是否支持运行时开关「预见式返回动画」。
 *
 * 该特性要求 Android 14（API 34）及以上：更早的系统没有
 * `ApplicationInfo.setEnableOnBackInvokedCallback` 这个隐藏字段的写入入口，
 * 桌面端更没有这个概念。设置页据此决定是否显示开关，不支持的设备整项隐藏。
 */
expect val supportsPredictiveBackToggle: Boolean
