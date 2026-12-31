package com.careful.hyperfvm.compose.component.image

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import com.careful.hyperfvm.compose.data.cardimage.GameCardImages
import com.careful.hyperfvm.compose.platform.LocalAppEnv

/**
 * 游戏卡图：按图片 id 从官方 CDN 实时取游戏内素材（见 [GameCardImages]），不等 App 数据包更新。
 *
 * id 与 [PackImage] 同口径：小图 `x11123040`、大图 `x11123040_big`。
 * 远程图加载期间或失败时回退到本地数据包的 [PackImage]（数据包也没有就交给 [placeholder] 留空位），
 * 因此已收录进数据包的卡不会出现空窗，数据包还没带的新卡也能直接看到游戏素材。
 */
@Composable
fun GameCardImage(
    id: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    placeholder: @Composable (Modifier) -> Unit = {},
    onIntrinsicSize: ((IntSize) -> Unit)? = null,
) {
    val env = LocalAppEnv.current
    var bitmap by remember(env, id) { mutableStateOf(id?.let { GameCardImages.peek(env, it) }) }
    LaunchedEffect(env, id) {
        if (id != null && bitmap == null) bitmap = GameCardImages.load(env, id)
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
        PackImage(
            id = id,
            modifier = modifier,
            contentDescription = contentDescription,
            contentScale = contentScale,
            placeholder = placeholder,
            onIntrinsicSize = onIntrinsicSize,
        )
    }
}
