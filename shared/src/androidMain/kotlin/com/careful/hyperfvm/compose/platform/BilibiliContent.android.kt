package com.careful.hyperfvm.compose.platform

import com.careful.hyperfvm.compose.data.announcement.AnnouncementSource
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.screen.announcement.AnnouncementScreen
import com.careful.hyperfvm.compose.screen.announcement.BilibiliVideoScreen
import com.careful.hyperfvm.compose.screen.announcement.OfficialSpaceScreen
import com.careful.hyperfvm.compose.screen.bilibili.BiliLoginScreen
import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection

/** Android 端注册 B 站内容页面；桌面端没有这些页面（见 BilibiliContent.desktop.kt）。 */
internal actual fun NavEntryBuilder.registerBilibiliRoutes(
    swipeDismiss: NavSwipeDirection,
    onBack: () -> Unit,
) {
    entry<Route.Announcement>(swipeDismiss = swipeDismiss) {
        AnnouncementScreen(onBack = onBack)
    }
    entry<Route.AnnouncementArchive>(swipeDismiss = swipeDismiss) {
        OfficialSpaceScreen(onBack = onBack)
    }
    entry<Route.AnnouncementArticle>(swipeDismiss = swipeDismiss) { route ->
        AnnouncementScreen(articleCvId = route.cvId, onBack = onBack)
    }
    // 任意一条 B 站图文动态（官方号的图文动态、巅峰对决的赛季规则 / 赛季奖励），
    // 与公告页共用同一套解析与阅读界面。
    entry<Route.BilibiliOpus>(swipeDismiss = swipeDismiss) { route ->
        AnnouncementScreen(opusId = route.opusId, title = route.title, onBack = onBack)
    }
    // 官方号的投稿视频：在 App 内直接播放。
    entry<Route.BilibiliVideo>(swipeDismiss = swipeDismiss) { route ->
        BilibiliVideoScreen(bvid = route.bvid, onBack = onBack)
    }
    // 哔哩哔哩账号：扫码登录 / 退出登录，登录后的 Cookie 由公告请求带上。
    entry<Route.BiliLogin>(swipeDismiss = swipeDismiss) {
        BiliLoginScreen(onBack = onBack)
    }
}

internal actual fun bilibiliOpusId(link: String): String? = AnnouncementSource.opusId(link)

/** 小贴士里的 B 站视频链接：`https://www.bilibili.com/video/BVxxxxxxxxxx`。 */
private val BilibiliVideoUrlPattern = Regex("""https?://(?:www\.)?bilibili\.com/video/(BV[0-9A-Za-z]+)""")

internal actual fun bilibiliVideoBvid(link: String): String? =
    BilibiliVideoUrlPattern.find(link)?.groupValues?.get(1)
