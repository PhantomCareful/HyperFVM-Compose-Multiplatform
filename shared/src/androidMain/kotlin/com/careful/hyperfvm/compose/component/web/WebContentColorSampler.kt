package com.careful.hyperfvm.compose.component.web

import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.view.PixelCopy
import android.view.Window
import android.webkit.WebView

/** 采样的条带高度：贴顶 / 贴底各截一条，约网页半行到一行的厚度。 */
private const val SampleStripHeightDp = 8f

/**
 * 内置浏览器的网页内容取色器：用 PixelCopy 截取 WebView 可视区域顶部 / 底部各一条
 * 窄带，按像素主色（量化直方图众数）回报网页当前的顶 / 底颜色。
 *
 * 取的是屏幕上真正渲染出来的像素（图片、渐变、半透明叠层都能如实反映），
 * 比读 DOM 计算样式更贴近「所见即所得」。PixelCopy 只读窗口已合成的画面，
 * 不会把 WebView 录进离屏图层，页面禁用模糊取样层（防闪烁）的前提不受影响。
 *
 * 同一时间只允许一轮采样在途：在途期间又收到请求就记下，完成后补采一次。
 * 回调与采样都在主线程 [handler] 上进行。
 */
internal class WebContentColorSampler(
    private val handler: Handler,
    private val onColors: (topColor: Int?, bottomColor: Int?) -> Unit,
) {
    private var disposed = false
    private var inFlight = false
    private var queued = false

    /** 对 [view] 当前可视内容发起一轮取色；结果经 [onColors] 回报（取不到的分量为 null）。 */
    fun sample(view: WebView, window: Window) {
        if (disposed) return
        if (inFlight) {
            queued = true
            return
        }
        val width = view.width
        val height = view.height
        if (width <= 0 || height <= 0) return
        val location = IntArray(2)
        view.getLocationInWindow(location)
        val density = view.resources.displayMetrics.density
        val stripHeight = (SampleStripHeightDp * density).toInt().coerceIn(1, height)
        val left = location[0]
        val top = location[1]
        val decor = window.decorView
        // 坐标必须落在窗口内：分屏拖拽 / 转场中途尺寸还没稳定时跳过这一轮。
        if (left < 0 || top < 0 || left + width > decor.width || top + height > decor.height) return
        val topRect = Rect(left, top, left + width, top + stripHeight)
        val bottomRect = Rect(left, top + height - stripHeight, left + width, top + height)
        val topBitmap = Bitmap.createBitmap(width, stripHeight, Bitmap.Config.ARGB_8888)
        val bottomBitmap = Bitmap.createBitmap(width, stripHeight, Bitmap.Config.ARGB_8888)
        inFlight = true
        var remaining = 2
        val results = arrayOfNulls<Int>(2)

        fun finish(index: Int, result: Int, bitmap: Bitmap) {
            if (disposed) {
                bitmap.recycle()
                return
            }
            results[index] = if (result == PixelCopy.SUCCESS) dominantColor(bitmap) else null
            bitmap.recycle()
            remaining -= 1
            if (remaining > 0) return
            inFlight = false
            onColors(results[0], results[1])
            if (queued) {
                queued = false
                // 在途期间的内容变化补采一次；视图还在才采。
                handler.post { sample(view, window) }
            }
        }

        PixelCopy.request(window, topRect, topBitmap, { result -> finish(0, result, topBitmap) }, handler)
        PixelCopy.request(window, bottomRect, bottomBitmap, { result -> finish(1, result, bottomBitmap) }, handler)
    }

    /** 页面销毁时调用：丢弃在途结果与排队的补采。 */
    fun release() {
        disposed = true
        handler.removeCallbacksAndMessages(null)
    }
}

/**
 * 量化直方图取主色：像素最多的 4bit/通道颜色桶，桶内像素取平均。
 *
 * 条带里网页背景占绝对多数组，众数能取到背景色而不是被文字 / 细线平均成脏灰。
 * 返回 ARGB；整条全透明（没有可用的不透明像素）时返回 null。
 */
internal fun dominantColor(bitmap: Bitmap): Int? {
    val width = bitmap.width
    val height = bitmap.height
    val count = width * height
    if (count <= 0) return null
    val pixels = IntArray(count)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    val buckets = IntArray(BucketCount)
    var opaqueCount = 0
    for (pixel in pixels) {
        if (pixel ushr 24 < MinOpaqueAlpha) continue
        buckets[bucketIndex(pixel)] += 1
        opaqueCount += 1
    }
    if (opaqueCount == 0) return null
    var best = 0
    for (i in 1 until buckets.size) {
        if (buckets[i] > buckets[best]) best = i
    }
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var bestCount = 0
    for (pixel in pixels) {
        if (pixel ushr 24 < MinOpaqueAlpha) continue
        if (bucketIndex(pixel) != best) continue
        rSum += (pixel shr 16) and 0xFF
        gSum += (pixel shr 8) and 0xFF
        bSum += pixel and 0xFF
        bestCount += 1
    }
    val r = (rSum / bestCount).toInt()
    val g = (gSum / bestCount).toInt()
    val b = (bSum / bestCount).toInt()
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

/** 4bit/通道量化：16 × 16 × 16 个颜色桶。 */
private const val BucketCount = 16 * 16 * 16

/** 低于该 alpha 的像素视为透明，不参与统计。 */
private const val MinOpaqueAlpha = 16

private fun bucketIndex(pixel: Int): Int {
    val r = (pixel shr 16) and 0xFF
    val g = (pixel shr 8) and 0xFF
    val b = pixel and 0xFF
    return ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
}
