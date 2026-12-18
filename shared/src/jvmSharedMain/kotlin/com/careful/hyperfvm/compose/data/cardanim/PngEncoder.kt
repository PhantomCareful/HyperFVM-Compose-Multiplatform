package com.careful.hyperfvm.compose.data.cardanim

import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.Deflater

/** 极简 PNG 编码器：8-bit RGBA、无滤波，用于把渲染出的像素交给平台图片解码器。 */
internal object PngEncoder {

    private val Signature = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
    )

    /** [argb] 为 non-premultiplied ARGB 像素，行优先。 */
    fun encodeArgb(width: Int, height: Int, argb: IntArray): ByteArray {
        require(width > 0 && height > 0 && argb.size >= width * height)
        val stride = width * 4
        val raw = ByteArray((stride + 1) * height)
        var out = 0
        var src = 0
        repeat(height) {
            raw[out++] = 0 // filter type: None
            repeat(width) {
                val c = argb[src++]
                raw[out++] = (c ushr 16).toByte() // R
                raw[out++] = (c ushr 8).toByte() // G
                raw[out++] = c.toByte() // B
                raw[out++] = (c ushr 24).toByte() // A
            }
        }
        return encode(width, height, raw)
    }

    private fun encode(width: Int, height: Int, raw: ByteArray): ByteArray {
        val out = ByteArrayOutputStream(raw.size / 2 + 128)
        out.write(Signature)

        val ihdr = ByteArray(13)
        writeIntBe(ihdr, 0, width)
        writeIntBe(ihdr, 4, height)
        ihdr[8] = 8 // bit depth
        ihdr[9] = 6 // color type: RGBA
        ihdr[10] = 0
        ihdr[11] = 0
        ihdr[12] = 0
        writeChunk(out, "IHDR", ihdr)

        val deflater = Deflater(Deflater.BEST_SPEED)
        val compressed = ByteArrayOutputStream(raw.size / 4 + 64)
        try {
            deflater.setInput(raw)
            deflater.finish()
            val buf = ByteArray(16 * 1024)
            while (!deflater.finished()) {
                val n = deflater.deflate(buf)
                if (n > 0) compressed.write(buf, 0, n)
            }
        } finally {
            deflater.end()
        }
        writeChunk(out, "IDAT", compressed.toByteArray())
        writeChunk(out, "IEND", ByteArray(0))
        return out.toByteArray()
    }

    private fun writeChunk(out: ByteArrayOutputStream, type: String, data: ByteArray) {
        val typeBytes = type.toByteArray(Charsets.US_ASCII)
        val length = ByteArray(4)
        writeIntBe(length, 0, data.size)
        out.write(length)
        out.write(typeBytes)
        out.write(data)
        val crc = CRC32()
        crc.update(typeBytes)
        crc.update(data)
        val crcBytes = ByteArray(4)
        writeIntBe(crcBytes, 0, crc.value.toInt())
        out.write(crcBytes)
    }

    private fun writeIntBe(target: ByteArray, offset: Int, value: Int) {
        target[offset] = (value ushr 24).toByte()
        target[offset + 1] = (value ushr 16).toByte()
        target[offset + 2] = (value ushr 8).toByte()
        target[offset + 3] = value.toByte()
    }
}
