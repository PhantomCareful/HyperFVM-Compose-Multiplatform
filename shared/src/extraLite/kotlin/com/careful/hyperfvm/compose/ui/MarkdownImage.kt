package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.update.UpdateImages
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 图片宽高比还未知时的占位高度（本地已有缓存文件时能立刻拿到真实比例，不会走到这里）。 */
private val MarkdownImagePlaceholderHeight = 120.dp

/** 图片圆角：与页面卡片里的插图保持一致。 */
private val MarkdownImageCornerRadius = 12.dp

/**
 * Markdown 里的远程图片（`![替代文字](地址)` 独占一行）。
 *
 * 先用 [urlResolver] 把相对路径补成完整地址（更新日志的图片相对仓库 `Update/` 目录），
 * 再交给 [UpdateImages] 下载、解码与缓存。加载中 / 失败时的圆角占位块优先按已知的
 * 真实宽高比占位（本地已有缓存文件时读文件头即可得到），与加载完成后的图片等高，
 * 列表滚动与加载完成时卡片高度都不跳；比例还未知时才退回固定高度。
 */
@Composable
fun MarkdownRemoteImage(
    alt: String,
    src: String,
    modifier: Modifier = Modifier,
    urlResolver: ((String) -> String)? = null,
) {
    val env = LocalAppEnv.current
    val url = remember(src, urlResolver) { urlResolver?.invoke(src) ?: src }
    // 缓存里已有就同步出图，避免滚动时闪一下占位。
    var bitmap by remember(url, env) {
        mutableStateOf<ImageBitmap?>(UpdateImages.cached(url))
    }
    // 已知的宽高比（宽/高）：占位块按它的比例撑开，加载完成时与成图等高。
    var aspectRatio by remember(url, env) {
        mutableStateOf(UpdateImages.cachedAspectRatio(url))
    }
    var failed by remember(url) { mutableStateOf(false) }
    LaunchedEffect(url, env) {
        if (bitmap != null) return@LaunchedEffect
        failed = false
        // 本地已有缓存文件时先读文件头（不解像素）拿真实比例，占位块立即按成图大小占好。
        if (aspectRatio == null) aspectRatio = UpdateImages.aspectRatio(env, url)
        val loaded = UpdateImages.load(env, url)
        bitmap = loaded
        failed = loaded == null
        if (loaded != null) {
            aspectRatio = loaded.width.toFloat() / loaded.height
        }
    }
    val current = bitmap
    if (current != null) {
        Image(
            bitmap = current,
            contentDescription = alt.ifEmpty { null },
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(MarkdownImageCornerRadius)),
            contentScale = ContentScale.FillWidth,
        )
    } else {
        val ratio = aspectRatio
        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (ratio != null) {
                        Modifier.aspectRatio(ratio)
                    } else {
                        Modifier.height(MarkdownImagePlaceholderHeight)
                    },
                )
                .clip(RoundedCornerShape(MarkdownImageCornerRadius))
                .background(MiuixTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Image,
                contentDescription = when {
                    failed -> "图片加载失败"
                    alt.isNotEmpty() -> alt
                    else -> "图片加载中"
                },
                modifier = Modifier.size(32.dp),
                tint = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
    }
}
