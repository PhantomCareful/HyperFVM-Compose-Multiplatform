package com.careful.hyperfvm.compose.component.imageviewer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import me.saket.telephoto.zoomable.ZoomableState

/**
 * 本地大图的渲染宿主。
 *
 * - Android：telephoto 的 `SubSamplingImage`，按瓦片只解视野内的那一块，长图不占整张内存；
 * - 桌面：没有这个产物，用 ImageIO 在**解码阶段**降采样后整张画出来，内存同样可控。
 *
 * 参数用字符串路径而不是 `File`，这样声明才能放在 commonMain。
 */
@Composable
expect fun ViewerSubSamplingImage(
    path: String,
    contentDescription: String?,
    zoomableState: ZoomableState,
    modifier: Modifier,
    /**
     * 整图低清预览（与 [path] 同一张图、维持原图比例）。
     *
     * Android 侧会把它交给 Telephoto 当 base 瓦片的兜底内容：瓦片就绪前、
     * 以及放大后前景瓦片重解期间，它都按**当前缩放/平移**绘制——预览图跟着
     * 画面走，不会静止在原地与放大后的图叠成两层。
     */
    preview: ImageBitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    /** 图真的画出来了（不是「开始解码」），调用方据此撤掉缩略图占位。 */
    onDisplayed: (Boolean) -> Unit,
)

/**
 * 列表里的纯展示图：手势全关，只按容器大小 fit 显示。
 *
 * Android 侧仍需要 [zoomableState]（SubSamplingImage 的绘制区域由它的 viewportSize 推导），
 * 桌面侧只拿它占位。
 */
@Composable
expect fun StaticSubSamplingImage(
    path: String,
    zoomableState: ZoomableState,
    modifier: Modifier,
)
