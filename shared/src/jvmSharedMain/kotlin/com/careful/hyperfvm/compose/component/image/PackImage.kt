package com.careful.hyperfvm.compose.component.image

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import com.careful.hyperfvm.compose.data.datapack.PackImages

/**
 * 数据包图片：按图片 id（文件名去扩展名）从本地数据包异步加载。
 *
 * 数据包未下载 / 图片缺失 / 解码失败时交给 [placeholder] 画占位（默认留空位），
 * 不抛异常也不显示破图——首次下载数据包之前所有图片界面的行为保持一致。
 *
 * [onIntrinsicSize] 把位图的像素尺寸报给调用方：叠加角标这类装饰要按图片实际
 * 绘制的矩形定位，[contentScale] 为 Fit 时外框里的留白不算图片的地盘。
 */
@Composable
fun PackImage(
    id: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    placeholder: @Composable (Modifier) -> Unit = {},
    onIntrinsicSize: ((IntSize) -> Unit)? = null,
) {
    // 缓存里已有就同步出图，避免滚动时闪一下空位。
    // 位图状态按 id 与数据包版本记住：id 或数据包一变就换成新图（或重新解码），不会沿用上一张。
    // 首次启动先进入主界面再下载数据包时，包装好后索引版本递增，已组合的图片会自己重试加载。
    val packVersion by PackImages.version.collectAsState()
    var bitmap by remember(id, packVersion) { mutableStateOf<ImageBitmap?>(id?.let(PackImages::peek)) }
    LaunchedEffect(id, packVersion) {
        if (id != null && bitmap == null) bitmap = PackImages.load(id)
    }
    val current = bitmap
    LaunchedEffect(current) {
        if (current != null) onIntrinsicSize?.invoke(IntSize(current.width, current.height))
    }
    if (current != null) {
        Image(
            bitmap = current,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
        )
    } else {
        Box(modifier) { placeholder(Modifier.fillMaxSize()) }
    }
}
