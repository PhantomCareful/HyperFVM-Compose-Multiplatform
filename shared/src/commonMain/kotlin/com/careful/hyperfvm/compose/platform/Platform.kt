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

/**
 * 系统是否支持「一镜到底」展开转场（`NavTransitions.Expansion`）。
 *
 * miuix 的展开渲染在 Android 12 及更早的系统上实测异常，暂时只在 Android 13
 * （API 33）及以上启用；桌面端不受影响，保持启用。不支持的设备上入口不挂源，
 * 目标页的 entry 也退回 NavDisplay 的默认转场。等 miuix 上游修复后可以放宽这里。
 */
expect val supportsExpansionTransition: Boolean

/**
 * 短信登录上报给哔哩哔哩的实际设备名（`device_name`），登录操作通知里的「登录设备」用它。
 *
 * Android 取 Build 的厂商 + 型号（普通 App 可直接读取，不需要任何权限）；桌面取操作系统名。
 */
expect val loginDeviceName: String

/**
 * 短信登录上报给哔哩哔哩的设备平台（`device_platform`），与 B 站 Android App 的
 * `Android<系统版本><厂商>` 格式一致（如 `Android14vivo`）。
 */
expect val loginDevicePlatform: String
