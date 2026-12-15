package com.careful.hyperfvm.compose.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.util.zip.Inflater

/**
 * PNG 的流式区域解码：支持 8 位、非隔行的灰度 / RGB / 灰度+透明 / RGBA。
 *
 * PNG 每一行的滤波都依赖上一行还原后的字节，所以至少要顺序解到区域最后一行；
 * 但不必把整张图解完——瀑布流只要顶部一条，读够行数就直接停手，后面的 IDAT
 * 数据连读都不读。边解码边按 [sampleSize] 抽点写进输出像素，内存里只留当前行、
 * 上一行和最终的小位图。
 *
 * 调色板、16 位、隔行等少见变体返回 null，由调用方退回 ImageIO 处理。
 */
internal object PngRegionDecoder {

    private val Signature = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
    )

    private const val TYPE_IHDR = 0x49484452 // "IHDR"
    private const val TYPE_IDAT = 0x49444154 // "IDAT"
    private const val TYPE_IEND = 0x49454E44 // "IEND"

    private const val ChunkBufferSize = 64 * 1024

    fun decode(file: File, regionWidth: Int, regionHeight: Int, sampleSize: Int): ImageBitmap? {
        if (regionWidth <= 0 || regionHeight <= 0) return null
        val step = sampleSize.coerceAtLeast(1)
        return try {
            BufferedInputStream(FileInputStream(file), ChunkBufferSize).use { input ->
                decodeStream(input, regionWidth, regionHeight, step)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeStream(
        input: InputStream,
        regionWidth: Int,
        regionHeight: Int,
        step: Int,
    ): ImageBitmap? {
        if (!input.readNBytes(Signature.size).contentEquals(Signature)) return null

        val ihdrHeader = readChunkHeader(input) ?: return null
        if (ihdrHeader.type != TYPE_IHDR || ihdrHeader.length != 13) return null
        val ihdr = input.readNBytes(13)
        if (ihdr.size != 13) return null
        if (!skipFully(input, 4)) return null // IHDR CRC

        val width = readIntBE(ihdr, 0)
        val height = readIntBE(ihdr, 4)
        val bitDepth = ihdr[8].toInt() and 0xFF
        val colorType = ihdr[9].toInt() and 0xFF
        val interlace = ihdr[12].toInt() and 0xFF
        if (width <= 0 || height <= 0 || bitDepth != 8 || interlace != 0) return null
        val bytesPerPixel = when (colorType) {
            0 -> 1 // 灰度
            2 -> 3 // RGB
            4 -> 2 // 灰度 + 透明
            6 -> 4 // RGBA
            else -> return null
        }

        val sourceWidth = minOf(regionWidth, width)
        val sourceHeight = minOf(regionHeight, height)
        val outWidth = (sourceWidth + step - 1) / step
        val outHeight = (sourceHeight + step - 1) / step
        if (outWidth <= 0 || outHeight <= 0) return null

        val rowBytes = width * bytesPerPixel
        val rawRow = ByteArray(1 + rowBytes)
        var prev = ByteArray(rowBytes)
        var cur = ByteArray(rowBytes)
        val pixels = ByteArray(outWidth * outHeight * 4)
        val chunkBuffer = ByteArray(ChunkBufferSize)
        val inflater = Inflater()
        var filled = 0
        var rowsDone = 0
        try {
            while (rowsDone < sourceHeight) {
                val header = readChunkHeader(input) ?: return null
                when (header.type) {
                    TYPE_IDAT -> {
                        var remaining = header.length
                        while (remaining > 0 && rowsDone < sourceHeight) {
                            val toRead = minOf(chunkBuffer.size, remaining)
                            val got = input.readNBytes(chunkBuffer, 0, toRead)
                            if (got <= 0) return null
                            remaining -= got
                            inflater.setInput(chunkBuffer, 0, got)
                            while (rowsDone < sourceHeight && !inflater.needsInput() && !inflater.finished()) {
                                val produced = inflater.inflate(rawRow, filled, rawRow.size - filled)
                                if (produced > 0) filled += produced
                                if (filled == rawRow.size) {
                                    if (!unfilterRow(rawRow, cur, prev, rowBytes, bytesPerPixel)) return null
                                    if (rowsDone % step == 0) {
                                        writeRow(
                                            row = cur,
                                            out = pixels,
                                            dstOffset = (rowsDone / step) * outWidth * 4,
                                            outWidth = outWidth,
                                            step = step,
                                            bytesPerPixel = bytesPerPixel,
                                            colorType = colorType,
                                        )
                                    }
                                    rowsDone++
                                    filled = 0
                                    val swap = prev
                                    prev = cur
                                    cur = swap
                                } else if (produced == 0) {
                                    if (inflater.needsDictionary() || inflater.finished()) return null
                                }
                            }
                        }
                        if (rowsDone >= sourceHeight) break
                        if (!skipFully(input, 4)) return null // IDAT CRC
                    }
                    TYPE_IEND -> return null
                    else -> {
                        if (!skipFully(input, header.length.toLong() + 4L)) return null
                    }
                }
            }
        } finally {
            inflater.end()
        }
        if (rowsDone < sourceHeight) return null

        val alphaType = if (colorType == 0 || colorType == 2) ColorAlphaType.OPAQUE else ColorAlphaType.PREMUL
        val info = ImageInfo(outWidth, outHeight, ColorType.RGBA_8888, alphaType)
        val bitmap = Bitmap()
        if (!bitmap.installPixels(info, pixels, outWidth * 4)) return null
        bitmap.setImmutable()
        return bitmap.asComposeImageBitmap()
    }

    /** 按 PNG 规范的 5 种滤波方式就地还原一行；未知滤波视为文件损坏。 */
    private fun unfilterRow(
        raw: ByteArray,
        cur: ByteArray,
        prev: ByteArray,
        rowBytes: Int,
        bytesPerPixel: Int,
    ): Boolean {
        when (raw[0].toInt() and 0xFF) {
            0 -> System.arraycopy(raw, 1, cur, 0, rowBytes)
            1 -> {
                var i = 0
                while (i < rowBytes) {
                    val left = if (i >= bytesPerPixel) cur[i - bytesPerPixel].toInt() and 0xFF else 0
                    cur[i] = ((raw[i + 1].toInt() and 0xFF) + left).toByte()
                    i++
                }
            }
            2 -> {
                var i = 0
                while (i < rowBytes) {
                    cur[i] = ((raw[i + 1].toInt() and 0xFF) + (prev[i].toInt() and 0xFF)).toByte()
                    i++
                }
            }
            3 -> {
                var i = 0
                while (i < rowBytes) {
                    val left = if (i >= bytesPerPixel) cur[i - bytesPerPixel].toInt() and 0xFF else 0
                    val up = prev[i].toInt() and 0xFF
                    cur[i] = ((raw[i + 1].toInt() and 0xFF) + ((left + up) ushr 1)).toByte()
                    i++
                }
            }
            4 -> {
                var i = 0
                while (i < rowBytes) {
                    val a = if (i >= bytesPerPixel) cur[i - bytesPerPixel].toInt() and 0xFF else 0
                    val b = prev[i].toInt() and 0xFF
                    val c = if (i >= bytesPerPixel) prev[i - bytesPerPixel].toInt() and 0xFF else 0
                    val p = a + b - c
                    val pa = if (p > a) p - a else a - p
                    val pb = if (p > b) p - b else b - p
                    val pc = if (p > c) p - c else c - p
                    val predictor = if (pa <= pb && pa <= pc) a else if (pb <= pc) b else c
                    cur[i] = ((raw[i + 1].toInt() and 0xFF) + predictor).toByte()
                    i++
                }
            }
            else -> return false
        }
        return true
    }

    /** 把一行已还原的源像素按 [step] 抽点，转成 RGBA 写进输出缓冲。 */
    private fun writeRow(
        row: ByteArray,
        out: ByteArray,
        dstOffset: Int,
        outWidth: Int,
        step: Int,
        bytesPerPixel: Int,
        colorType: Int,
    ) {
        var p = dstOffset
        var x = 0
        while (x < outWidth) {
            val i = x * step * bytesPerPixel
            when (colorType) {
                2 -> {
                    out[p++] = row[i]
                    out[p++] = row[i + 1]
                    out[p++] = row[i + 2]
                    out[p++] = 0xFF.toByte()
                }
                6 -> {
                    val a = row[i + 3].toInt() and 0xFF
                    if (a == 255) {
                        out[p++] = row[i]
                        out[p++] = row[i + 1]
                        out[p++] = row[i + 2]
                    } else {
                        // PNG 存的是非预乘 alpha，Skia 位图用预乘，颜色分量顺手乘上 alpha。
                        out[p++] = premultiply(row[i], a)
                        out[p++] = premultiply(row[i + 1], a)
                        out[p++] = premultiply(row[i + 2], a)
                    }
                    out[p++] = a.toByte()
                }
                0 -> {
                    val gray = row[i]
                    out[p++] = gray
                    out[p++] = gray
                    out[p++] = gray
                    out[p++] = 0xFF.toByte()
                }
                4 -> {
                    val gray = row[i]
                    val a = row[i + 1].toInt() and 0xFF
                    val premul = premultiply(gray, a)
                    out[p++] = premul
                    out[p++] = premul
                    out[p++] = premul
                    out[p++] = a.toByte()
                }
            }
            x++
        }
    }

    private fun premultiply(value: Byte, alpha: Int): Byte =
        if (alpha == 255) value else (((value.toInt() and 0xFF) * alpha + 127) / 255).toByte()

    private class ChunkHeader(val length: Int, val type: Int)

    private fun readChunkHeader(input: InputStream): ChunkHeader? {
        val header = input.readNBytes(8)
        if (header.size != 8) return null
        val length = readIntBE(header, 0)
        if (length < 0) return null
        return ChunkHeader(length, readIntBE(header, 4))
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
}
