package com.careful.hyperfvm.compose.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image as SkiaImage
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Surface
import java.awt.Rectangle
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import javax.imageio.ImageIO
import javax.imageio.ImageReader
import javax.imageio.stream.FileImageInputStream

actual fun createDataImageDecoder(): DataImageDecoder = DesktopDataImageDecoder()

actual fun createDataImageEncoder(): DataImageEncoder = DesktopDataImageEncoder()

/** 桌面侧编码：交给 Skia 的 WebP 编码器（lossy 带 alpha），与解码同一套原生实现。 */
private class DesktopDataImageEncoder : DataImageEncoder {

    override fun encodeWebpArgb(width: Int, height: Int, argb: IntArray, quality: Int): ByteArray? = runCatching {
        require(width > 0 && height > 0 && argb.size >= width * height)
        val bytes = argbToPremultipliedRgba(width, height, argb)
        val info = ImageInfo(width, height, ColorType.RGBA_8888, ColorAlphaType.PREMUL)
        val image = SkiaImage.makeRaster(info, bytes, width * 4)
        image.encodeToData(EncodedImageFormat.WEBP, quality.coerceIn(0, 100))?.bytes
    }.getOrNull()
}

/**
 * non-premultiplied ARGB → 预乘 RGBA 字节（Skia 的 RGBA_8888 字节序：r,g,b,a），
 * [DesktopDataImageDecoder.decodeArgb] 与 [DesktopDataImageEncoder] 共用。
 */
private fun argbToPremultipliedRgba(width: Int, height: Int, argb: IntArray): ByteArray {
    val bytes = ByteArray(width * height * 4)
    var p = 0
    for (i in 0 until width * height) {
        val c = argb[i]
        val a = (c ushr 24) and 0xFF
        if (a == 0) {
            p += 4
            continue
        }
        val r = (c ushr 16) and 0xFF
        val g = (c ushr 8) and 0xFF
        val b = c and 0xFF
        if (a == 255) {
            bytes[p++] = r.toByte()
            bytes[p++] = g.toByte()
            bytes[p++] = b.toByte()
            bytes[p++] = 255.toByte()
        } else {
            bytes[p++] = ((r * a + 127) / 255).toByte()
            bytes[p++] = ((g * a + 127) / 255).toByte()
            bytes[p++] = ((b * a + 127) / 255).toByte()
            bytes[p++] = a.toByte()
        }
    }
    return bytes
}

/**
 * 桌面侧解码器。
 *
 * 数据图是 5000×13000 的大 PNG，瀑布流卡片只要顶部一小条，查看器要按宽度采样的整图：
 * - PNG 走 [PngRegionDecoder] 的流式解码：只读到目标区域最后一行就停，边解码边降采样。
 *   ImageIO 的 PNG 读器哪怕只取顶部 100 行也要把整张图解完，单张就要等半秒，
 *   首屏几张卡同时解码就把界面拖住了。
 * - JPEG 等其它格式仍交给 ImageIO 的 `setSourceRegion` + `setSourceSubsampling`：
 *   它的 JPEG 读器会按需只解目标区域，也支持采样。
 * - JDK 自带的 ImageIO 没有 WebP 读器：WebP（如更新日志的宣传图）交给 Skia 解码，
 *   区域裁剪与整数倍降采样用离屏画布绘制完成，与 ImageIO 分支语义一致。
 * - 读尺寸只读文件头，不初始化 [ImageReader]：分类页要批量算近百张图的宽高比，
 *   绕开 ImageIO 就不用付它的类加载与读器初始化。
 */
private class DesktopDataImageDecoder : DataImageDecoder {

    override fun size(path: String): ImageSize? {
        val file = File(path)
        if (!file.isFile) return null
        return readHeaderSize(file) ?: withReader(file) { reader ->
            val width = reader.getWidth(0)
            val height = reader.getHeight(0)
            if (width <= 0 || height <= 0) null else ImageSize(width, height)
        }
    }

    override fun decodeRegion(
        path: String,
        regionWidth: Int,
        regionHeight: Int,
        sampleSize: Int,
    ): ImageBitmap? {
        val file = File(path)
        if (!file.isFile) return null
        // PNG：流式只解到区域底部；格式不符（调色板、隔行等少见变体）或文件损坏时
        // 返回 null，交给下面的 ImageIO 兜底。
        PngRegionDecoder.decode(file, regionWidth, regionHeight, sampleSize)?.let { return it }
        withReader(file) { reader ->
            val param = reader.defaultReadParam
            val step = sampleSize.coerceAtLeast(1)
            param.setSourceRegion(Rectangle(0, 0, regionWidth.coerceAtLeast(1), regionHeight.coerceAtLeast(1)))
            param.setSourceSubsampling(step, step, 0, 0)
            reader.read(0, param)?.toComposeImageBitmap()
        }?.let { return it }
        return decodeWithSkia(file, regionWidth, regionHeight, sampleSize)
    }

    /**
     * Skia 兜底解码：ImageIO 只带 PNG / JPEG / GIF / BMP 读器，WebP 等格式
     * 交给 CMP 同款原生解码器；区域裁剪与整数倍降采样用离屏画布绘制完成。
     */
    private fun decodeWithSkia(
        file: File,
        regionWidth: Int,
        regionHeight: Int,
        sampleSize: Int,
    ): ImageBitmap? = runCatching {
        val image = SkiaImage.makeFromEncoded(file.readBytes())
        val sourceWidth = minOf(regionWidth, image.width).coerceAtLeast(1)
        val sourceHeight = minOf(regionHeight, image.height).coerceAtLeast(1)
        val step = sampleSize.coerceAtLeast(1)
        if (sourceWidth == image.width && sourceHeight == image.height && step == 1) {
            image.toComposeImageBitmap()
        } else {
            val outWidth = (sourceWidth + step - 1) / step
            val outHeight = (sourceHeight + step - 1) / step
            val surface = Surface.makeRasterN32Premul(outWidth, outHeight)
            try {
                surface.canvas.drawImageRect(
                    image,
                    Rect.makeWH(sourceWidth.toFloat(), sourceHeight.toFloat()),
                    Rect.makeWH(outWidth.toFloat(), outHeight.toFloat()),
                    SamplingMode.DEFAULT,
                    null,
                    true,
                )
                surface.makeImageSnapshot().toComposeImageBitmap()
            } finally {
                surface.close()
            }
        }
    }.getOrNull()

    override fun decodeBytes(bytes: ByteArray, sampleSize: Int): ImageBitmap? = runCatching {
        // 内存字节不走 ImageIO：JDK 只带 PNG/JPEG/GIF/BMP 的读器，没有 WebP，
        // getImageReaders 会直接返回空——今日运势的动图帧就是 WebP，必须交给 Skia，
        // 和 CMP 解码 drawable 用的是同一套原生解码器。
        // sampleSize 目前只有动图帧调用（300×350，固定传 1），暂不做降采样。
        SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()

    override fun decodeArgb(width: Int, height: Int, argb: IntArray): ImageBitmap? = runCatching {
        require(width > 0 && height > 0 && argb.size >= width * height)
        // Compose 的 ImageBitmap 要求预乘像素；按 Skia 的 RGBA_8888 字节顺序一次转换完成。
        val bytes = argbToPremultipliedRgba(width, height, argb)
        val info = ImageInfo(width, height, ColorType.RGBA_8888, ColorAlphaType.PREMUL)
        SkiaImage.makeRaster(info, bytes, width * 4).toComposeImageBitmap()
    }.getOrNull()

    /**
     * 打开读器并保证释放：`ImageReader` 与 `ImageInputStream` 都持有文件句柄，
     * Windows 上没关干净会让同一个文件删不掉、覆盖写失败。
     *
     * 直接用 [FileImageInputStream] 而不是 `ImageIO.createImageInputStream(File)`：
     * 后者默认开启磁盘缓存，会把读过的内容再写到系统临时目录（Windows Defender
     * 还会扫一遍），这里不需要回读，省掉临时文件。
     */
    private fun <T> withReader(file: File, block: (ImageReader) -> T?): T? {
        var input: FileImageInputStream? = null
        var reader: ImageReader? = null
        return try {
            input = FileImageInputStream(file)
            val readers = ImageIO.getImageReaders(input)
            if (!readers.hasNext()) return null
            reader = readers.next()
            reader.setInput(input, true, true)
            block(reader)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { reader?.dispose() }
            runCatching { input?.close() }
        }
    }
}

/** 只读文件头拿宽高；认不出来（或文件损坏）返回 null，由调用方退回 ImageIO。 */
private fun readHeaderSize(file: File): ImageSize? = try {
    BufferedInputStream(FileInputStream(file), 64).use { input ->
        val head = ByteArray(32)
        val read = input.readNBytes(head, 0, head.size)
        when {
            read >= 24 && isPng(head) && readIntBE(head, 12) == TYPE_IHDR -> {
                val width = readIntBE(head, 16)
                val height = readIntBE(head, 20)
                if (width > 0 && height > 0) ImageSize(width, height) else null
            }
            read >= 10 && isGif(head) -> {
                val width = readLe16(head, 6)
                val height = readLe16(head, 8)
                if (width > 0 && height > 0) ImageSize(width, height) else null
            }
            read >= 26 && isBmp(head) -> readBmpSize(head)
            read >= 16 && isWebp(head) -> readWebpSize(head, read)
            read >= 2 && isJpeg(head) -> readJpegSize(file)
            else -> null
        }
    }
} catch (_: Exception) {
    null
}

private const val TYPE_IHDR = 0x49484452 // "IHDR"

private fun isPng(h: ByteArray): Boolean =
    h[0] == 0x89.toByte() && h[1] == 0x50.toByte() && h[2] == 0x4E.toByte() && h[3] == 0x47.toByte() &&
        h[4] == 0x0D.toByte() && h[5] == 0x0A.toByte() && h[6] == 0x1A.toByte() && h[7] == 0x0A.toByte()

private fun isGif(h: ByteArray): Boolean =
    h[0] == 'G'.code.toByte() && h[1] == 'I'.code.toByte() && h[2] == 'F'.code.toByte()

private fun isBmp(h: ByteArray): Boolean =
    h[0] == 'B'.code.toByte() && h[1] == 'M'.code.toByte()

private fun isWebp(h: ByteArray): Boolean =
    h[0] == 'R'.code.toByte() && h[1] == 'I'.code.toByte() && h[2] == 'F'.code.toByte() && h[3] == 'F'.code.toByte() &&
        h[8] == 'W'.code.toByte() && h[9] == 'E'.code.toByte() && h[10] == 'B'.code.toByte() && h[11] == 'P'.code.toByte()

private fun isJpeg(h: ByteArray): Boolean =
    h[0] == 0xFF.toByte() && h[1] == 0xD8.toByte()

private fun readBmpSize(h: ByteArray): ImageSize? {
    val dibSize = readIntLE(h, 14)
    return if (dibSize == 12) {
        val width = readLe16(h, 18)
        val height = readLe16(h, 20)
        if (width > 0 && height > 0) ImageSize(width, height) else null
    } else {
        val width = readIntLE(h, 18)
        val rawHeight = readIntLE(h, 22)
        val height = if (rawHeight < 0) -rawHeight else rawHeight
        if (width > 0 && height > 0) ImageSize(width, height) else null
    }
}

private fun readWebpSize(h: ByteArray, available: Int): ImageSize? {
    val fourcc = String(h, 12, 4, Charsets.US_ASCII)
    return when (fourcc) {
        "VP8X" -> {
            if (available < 30) return null
            val width = 1 + readLe24(h, 24)
            val height = 1 + readLe24(h, 27)
            if (width > 0 && height > 0) ImageSize(width, height) else null
        }
        "VP8L" -> {
            if (available < 25 || h[20] != 0x2F.toByte()) return null
            val bits = readIntLE(h, 21)
            val width = (bits and 0x3FFF) + 1
            val height = ((bits ushr 14) and 0x3FFF) + 1
            ImageSize(width, height)
        }
        "VP8 " -> {
            if (available < 30 || h[23] != 0x9D.toByte() || h[24] != 0x01.toByte() || h[25] != 0x2A.toByte()) {
                return null
            }
            val width = readLe16(h, 26) and 0x3FFF
            val height = readLe16(h, 28) and 0x3FFF
            if (width > 0 && height > 0) ImageSize(width, height) else null
        }
        else -> null
    }
}

/** JPEG 的宽高在 SOF 段里，且前面可能有几 KB 的 EXIF / ICC，沿段头跳过即可。 */
private fun readJpegSize(file: File): ImageSize? {
    BufferedInputStream(FileInputStream(file), 256).use { input ->
        if (input.read() != 0xFF || input.read() != 0xD8) return null
        var markers = 0
        while (markers++ < 4096) {
            var b = input.read()
            while (b == 0xFF) b = input.read()
            if (b < 0 || b == 0xD9) return null
            val marker = b
            // 无长度字段的标记：TEM、RSTn、SOI。
            if (marker == 0x01 || marker == 0xD8 || marker in 0xD0..0xD7) continue
            val length = readU16BE(input)
            if (length < 2) return null
            val isSof = marker in 0xC0..0xC3 || marker in 0xC5..0xC7 ||
                marker in 0xC9..0xCB || marker in 0xCD..0xCF
            if (isSof) {
                if (length < 7 || input.read() < 0) return null
                val height = readU16BE(input)
                val width = readU16BE(input)
                if (width <= 0 || height <= 0) return null
                return ImageSize(width, height)
            }
            if (!skipFully(input, (length - 2).toLong())) return null
        }
        return null
    }
}

private fun readU16BE(input: InputStream): Int {
    val hi = input.read()
    if (hi < 0) return -1
    val lo = input.read()
    if (lo < 0) return -1
    return (hi shl 8) or lo
}

private fun skipFully(input: InputStream, count: Long): Boolean {
    var remaining = count
    while (remaining > 0) {
        val skipped = input.skip(remaining)
        if (skipped > 0) {
            remaining -= skipped
        } else {
            if (input.read() < 0) return false
            remaining--
        }
    }
    return true
}

private fun readIntBE(bytes: ByteArray, offset: Int): Int =
    ((bytes[offset].toInt() and 0xFF) shl 24) or
        ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
        ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
        (bytes[offset + 3].toInt() and 0xFF)

private fun readIntLE(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or
        ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
        ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
        ((bytes[offset + 3].toInt() and 0xFF) shl 24)

private fun readLe16(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or ((bytes[offset + 1].toInt() and 0xFF) shl 8)

private fun readLe24(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or
        ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
        ((bytes[offset + 2].toInt() and 0xFF) shl 16)
