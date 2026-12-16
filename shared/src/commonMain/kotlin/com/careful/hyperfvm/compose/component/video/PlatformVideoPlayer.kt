package com.careful.hyperfvm.compose.component.video

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 平台视频播放器：Android 用 Media3 播放视频（DASH 音视频分离轨合并播放，或单文件渐进 MP4）；
 * 桌面端不做内嵌播放，只显示占位文字（桌面端入口已把播放交给浏览器）。
 *
 * Android 端播放器由 MediaSessionService 托管，并把视频标题 / UP 主 / 封面交给媒体通知。
 *
 * @param url 视频轨播放地址（B 站 CDN 校验 Referer 与 UA，Android 侧播放器自己补上请求头）。
 * @param audioUrl DASH 音轨地址；为 null 时 [url] 自带音频（渐进 MP4）。
 * @param autoPlay 播放器准备好后是否自动开播。
 * @param title 视频标题，用于系统媒体通知。
 * @param artist UP 主名称，用于系统媒体通知。
 * @param artworkUrl 封面地址，用于系统媒体通知。
 */
@Composable
expect fun PlatformVideoPlayer(
    url: String,
    modifier: Modifier = Modifier,
    audioUrl: String? = null,
    autoPlay: Boolean = true,
    title: String = "",
    artist: String = "",
    artworkUrl: String? = null,
)
