package com.careful.hyperfvm.compose.platform

import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection

/**
 * 注册哔哩哔哩内容相关的导航页面。
 *
 * 应用内解析 B 站内容（更新公告、官方号动态、图文阅读、站内视频、账号登录）是 Android 专属功能：
 * 这些页面与解析代码全部放在 androidMain，桌面端不编译也不包含。桌面端实现为空，
 * 相关入口会在调用前被 [bilibiliOpusId] / [bilibiliVideoBvid] 拦下交给系统默认浏览器，
 * 不会真的导航到这些路由。
 */
internal expect fun NavEntryBuilder.registerBilibiliRoutes(
    swipeDismiss: NavSwipeDirection,
    onBack: () -> Unit,
)

/**
 * 从链接里认出哔哩哔哩图文动态（巅峰对决的赛季规则 / 赛季奖励之类）的 opus id；
 * 不认识时返回 null。
 *
 * Android 端命中后走应用内阅读页；桌面端没有应用内解析，恒返回 null，由调用方交给浏览器。
 */
internal expect fun bilibiliOpusId(link: String): String?

/**
 * 从链接里认出哔哩哔哩投稿视频的 bvid（小贴士里的视频链接）；不认识时返回 null。
 *
 * Android 端命中后走应用内播放页；桌面端没有应用内解析，恒返回 null，由调用方交给浏览器。
 */
internal expect fun bilibiliVideoBvid(link: String): String?
