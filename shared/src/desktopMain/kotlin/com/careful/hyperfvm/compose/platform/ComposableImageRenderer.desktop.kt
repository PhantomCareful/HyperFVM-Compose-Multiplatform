package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.EncodedImageFormat

/**
 * 桌面侧的离屏渲染：用 Compose 自带的 [ImageComposeScene] 把组合画到 Skia 光栅表面。
 *
 * `ImageComposeScene` 不支持与常规 Compose 场景并发使用，所以整个创建、测量、绘制都留在
 * 主线程（Compose Desktop 的 Main 就是 Swing EDT）；只有 PNG 编码结果写盘挪到 IO。
 */
@Composable
actual fun rememberComposableImageRenderer(): ComposableImageRenderer =
    remember { DesktopComposableImageRenderer() }

private class DesktopComposableImageRenderer : ComposableImageRenderer {

    @OptIn(ExperimentalComposeUiApi::class)
    override suspend fun render(
        widthPx: Int,
        density: Float,
        outputPath: String,
        content: @Composable () -> Unit,
    ): Boolean {
        val png = withContext(Dispatchers.Main) {
            runCatching {
                // 两遍渲染：先用 1px 高度建场景，在无限约束下量出内容的实际高度；
                // 再按「宽 × 实际高」重建场景正式出图，不同篇幅的卡片得到不同长度的长图。
                val heightPx = ImageComposeScene(
                    width = widthPx,
                    height = 1,
                    density = Density(density),
                    content = content,
                ).use { scene ->
                    scene.render(0L)
                    scene.calculateContentSize().height.coerceAtLeast(1)
                }
                ImageComposeScene(
                    width = widthPx,
                    height = heightPx,
                    density = Density(density),
                    content = content,
                ).use { scene ->
                    val image = scene.render(0L)
                    image.encodeToData(EncodedImageFormat.PNG)?.bytes
                }
            }.getOrNull()
        } ?: return false
        return withContext(Dispatchers.IO) {
            runCatching {
                File(outputPath).apply { parentFile?.mkdirs() }.writeBytes(png)
                true
            }.getOrDefault(false)
        }
    }
}
