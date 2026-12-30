package com.careful.hyperfvm.compose.platform

import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection

/**
 * 桌面端不提供应用内解析哔哩哔哩内容（那是 Android 专属功能）：
 * 不注册任何 B 站页面，相关链接一律交给系统默认浏览器。
 */
internal actual fun NavEntryBuilder.registerBilibiliRoutes(
    swipeDismiss: NavSwipeDirection,
    onBack: () -> Unit,
) = Unit

internal actual fun bilibiliOpusId(link: String): String? = null

internal actual fun bilibiliVideoBvid(link: String): String? = null
