package com.careful.hyperfvm.compose.component.video

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 桌面端不做内嵌播放：视频入口与兜底链接都已交给浏览器，这里只留占位文字。 */
@Suppress("UNUSED_PARAMETER")
@Composable
actual fun PlatformVideoPlayer(
    url: String,
    modifier: Modifier,
    audioUrl: String?,
    autoPlay: Boolean,
    title: String,
    artist: String,
    artworkUrl: String?,
) {
    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "请在浏览器中观看该视频",
            color = Color.White,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}
