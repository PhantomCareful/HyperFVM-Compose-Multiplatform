package com.careful.hyperfvm.compose.component.bilibili

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * 交给 ZXing 的编码尺寸：0 表示不放大，直接拿「每模块 1 像素」的原始矩阵。
 *
 * 放大到最终尺寸由 [QrCodeImage] 的 Canvas 按模块整数倍完成。不能先在这里放大
 * （曾传 640）：矩阵宽度会变成 640 左右，而绘制时把矩阵宽度当模块数用，
 * 232dp 码块去掉 12dp 内边距后，PAD（约 416px）与桌面（约 208px）都小于它，
 * 整张码会因「一个模块不足一个像素」被跳掉，只在 3.5x 手机上恰好能画出来。
 */
private const val EncodeSidePixels = 0

/**
 * 把一段文本画成二维码。
 *
 * 用 ZXing 只算模块矩阵（每模块 1 像素）、绘制自己用 [Canvas] 做：Android 侧的
 * `zxing-android` 要拉 CaptureActivity，桌面侧根本没有现成实现，
 * 两端共用的最省事做法就是「一份矩阵 + 一处绘制」。
 *
 * 模块尺寸取整到整数像素再铺：半像素的相邻色块在抗锯齿下会留出淡淡的接缝，
 * 放大后能看见一条条浅线；取整后每个模块都是同样的整数边长，边界严丝合缝。
 * 矩阵不预先放大，整数倍由这里的 `cell` 现算，手机、PAD 与桌面任何密度下都能画出来。
 * 四周留一圈白边（[EncodeHintType.MARGIN] = 1），扫码识别不受背景色影响。
 */
@Composable
fun QrCodeImage(
    content: String,
    modifier: Modifier = Modifier,
    foreground: Color = Color.Black,
    background: Color = Color.White,
) {
    val matrix = remember(content) { encode(content) } ?: return
    Canvas(modifier = modifier) {
        drawRect(color = background)
        val cell = floor(size.minDimension / matrix.width)
        if (cell < 1f) return@Canvas
        val drawn = cell * matrix.width
        val left = ((size.width - drawn) / 2f).roundToInt().toFloat()
        val top = ((size.height - drawn) / 2f).roundToInt().toFloat()
        for (y in 0 until matrix.height) {
            var x = 0
            while (x < matrix.width) {
                if (!matrix[x, y]) {
                    x++
                    continue
                }
                // 同一行里连续的深色模块合成一个矩形，几千个模块只剩几十次绘制。
                var end = x + 1
                while (end < matrix.width && matrix[end, y]) end++
                drawRect(
                    color = foreground,
                    topLeft = Offset(left + x * cell, top + y * cell),
                    size = Size((end - x) * cell, cell),
                )
                x = end
            }
        }
    }
}

/** 文本太长、编码器缺失之类的情况不让界面崩：返回 null 时调用方直接不画。 */
private fun encode(content: String) = runCatching {
    QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        EncodeSidePixels,
        EncodeSidePixels,
        mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        ),
    )
}.getOrNull()
