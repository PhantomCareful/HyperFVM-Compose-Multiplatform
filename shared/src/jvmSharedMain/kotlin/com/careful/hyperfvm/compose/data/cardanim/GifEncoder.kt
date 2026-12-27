package com.careful.hyperfvm.compose.data.cardanim

import java.io.OutputStream
import kotlin.math.roundToLong

/**
 * 纯 Kotlin 的 GIF89a 编码器（Android / 桌面通用，不依赖 javax.imageio）。
 *
 * 只输出整幅画布尺寸的帧：每帧自带 256 色局部调色板（前 255 个是不透明色，索引 255 固定透明），
 * 帧间 `disposal = 2` 恢复为背景，透明区域不会残留上一帧的像素；文件头写 NETSCAPE2.0
 * 循环扩展，播完无限循环。
 *
 * 调色板先用 15-bit（RGB 各 5 位）直方图统计整帧颜色：颜色种类不超过 255 时每个箱直接取
 * 平均色（平涂区域无损）；更多时用 median cut 切成至多 255 个盒子，各取加权平均色，再把每个
 * 在用的箱映射到最近的调色板项。
 *
 * LZW 沿用经典实现（Jef Poskanzer 的 GIFEncoder）：12 位变长码、5003 槽开放寻址哈希表，
 * 字典写满时发 ClearCode 重建；位流按 ≤255 字节的子块打包。
 */
internal class GifEncoder(
    private val out: OutputStream,
    private val width: Int,
    private val height: Int,
    frameRate: Float,
) {
    private val fps: Float = frameRate.coerceIn(1f, 60f)

    /** 画布索引缓冲：每个像素一个调色板索引，[TransparentIndex] 表示透明。 */
    private val indices = ByteArray(width * height)

    /** 每帧的局部调色板（RGB 各 [PaletteEntries] 项），写出时拼成 768 字节色表。 */
    private val paletteR = IntArray(PaletteEntries)
    private val paletteG = IntArray(PaletteEntries)
    private val paletteB = IntArray(PaletteEntries)
    private val colorTable = ByteArray(PaletteEntries * 3)

    /** 15-bit RGB（5:5:5）直方图：32³ = 32768 个箱，箱号 = R << 10 | G << 5 | B。 */
    private val counts = IntArray(HistogramSize)
    private val sumR = IntArray(HistogramSize)
    private val sumG = IntArray(HistogramSize)
    private val sumB = IntArray(HistogramSize)
    private val binToPalette = IntArray(HistogramSize) { -1 }
    private val usedBins = IntArray(HistogramSize)

    /** median cut 与计数排序的复用缓冲。 */
    private val orderedBins = IntArray(HistogramSize)
    private val sortScratch = IntArray(HistogramSize)
    private val channelCounts = IntArray(32)
    private val channelStarts = IntArray(32)

    /** LZW 压缩状态。 */
    private val block = ByteArray(255)
    private var blockLen = 0
    private val htab = IntArray(HashSize)
    private val codetab = IntArray(HashSize)

    private var frameIndex = 0

    init {
        require(width in 1..0xFFFF) { "GIF 画布宽度超出范围：$width" }
        require(height in 1..0xFFFF) { "GIF 画布高度超出范围：$height" }
        writeAscii("GIF89a")
        writeShort(width)
        writeShort(height)
        // 逻辑屏幕描述符：packed = 0x70（无全局色表、8 位色彩分辨率），背景色索引与像素宽高比都是 0。
        out.write(0x70)
        out.write(0)
        out.write(0)
        // NETSCAPE2.0 循环扩展：loop = 0 表示无限循环。
        out.write(0x21)
        out.write(0xFF)
        out.write(0x0B)
        writeAscii("NETSCAPE2.0")
        out.write(0x03)
        out.write(0x01)
        writeShort(0)
        out.write(0)
    }

    /**
     * 写入一帧。[pixels] 是画布尺寸的 non-premultiplied ARGB 像素（`a >= 128` 视为不透明，
     * 其余透明）；传 null 表示整帧透明，用来占位缺失的画面。
     */
    fun writeFrame(pixels: IntArray?) {
        // 延时以 1/100 秒为单位：按累计时间取整，小数 fps 不会逐帧漂移，且至少 10ms。
        val prev = (frameIndex * 100.0 / fps).roundToLong()
        val next = ((frameIndex + 1) * 100.0 / fps).roundToLong()
        val delay = (next - prev).coerceAtLeast(1L).toInt()
        frameIndex++

        quantize(pixels)

        // Graphic Control Extension：disposal = 2（恢复为背景）、带透明色、帧延时。
        out.write(0x21)
        out.write(0xF9)
        out.write(0x04)
        out.write(0x09)
        writeShort(delay)
        out.write(TransparentIndex)
        out.write(0)

        // Image Descriptor：铺满整幅画布，自带 256 色局部调色板。
        out.write(0x2C)
        writeShort(0)
        writeShort(0)
        writeShort(width)
        writeShort(height)
        out.write(0x87)
        out.write(colorTable)

        // Image Data：8 位最小码长 + LZW 子块（compress 自己补块终止符）。
        out.write(MinCodeSize)
        compress()
    }

    /** 写入文件结束符并刷新输出流；调用后不能再写帧。 */
    fun finish() {
        out.write(0x3B)
        out.flush()
    }

    /** 把 [pixels] 量化进 [indices] 与局部调色板；直方图与箱映射用完后复位，留给下一帧复用。 */
    private fun quantize(pixels: IntArray?) {
        colorTable.fill(0)
        if (pixels == null) {
            indices.fill(TransparentIndex.toByte())
            return
        }
        var usedCount = 0
        for (i in indices.indices) {
            val argb = pixels[i]
            if ((argb ushr 24) < 128) {
                indices[i] = TransparentIndex.toByte()
                continue
            }
            val r = (argb shr 16) and 0xFF
            val g = (argb shr 8) and 0xFF
            val b = argb and 0xFF
            val bin = ((r shr 3) shl 10) or ((g shr 3) shl 5) or (b shr 3)
            if (counts[bin] == 0) usedBins[usedCount++] = bin
            counts[bin]++
            sumR[bin] += r
            sumG[bin] += g
            sumB[bin] += b
        }
        if (usedCount == 0) {
            // 整帧透明：第一遍已经全部写成透明索引，色表用不到。
            return
        }
        val colorCount = if (usedCount <= PaletteMax) {
            // 颜色种类不多：每个箱直接取平均色（平涂区域无损）。
            for (k in 0 until usedCount) {
                val bin = usedBins[k]
                val n = counts[bin]
                paletteR[k] = (sumR[bin] + n / 2) / n
                paletteG[k] = (sumG[bin] + n / 2) / n
                paletteB[k] = (sumB[bin] + n / 2) / n
                binToPalette[bin] = k
            }
            usedCount
        } else {
            medianCut(usedCount)
        }
        fillColorTable(colorCount)

        // 第二遍：按箱查出调色板索引；透明像素保持 255。
        for (i in indices.indices) {
            val argb = pixels[i]
            if ((argb ushr 24) < 128) {
                indices[i] = TransparentIndex.toByte()
            } else {
                val r = (argb shr 16) and 0xFF
                val g = (argb shr 8) and 0xFF
                val b = argb and 0xFF
                val bin = ((r shr 3) shl 10) or ((g shr 3) shl 5) or (b shr 3)
                indices[i] = binToPalette[bin].toByte()
            }
        }

        // 复位直方图与箱映射。
        for (k in 0 until usedCount) {
            val bin = usedBins[k]
            counts[bin] = 0
            sumR[bin] = 0
            sumG[bin] = 0
            sumB[bin] = 0
            binToPalette[bin] = -1
        }
    }

    private fun fillColorTable(count: Int) {
        for (k in 0 until count) {
            colorTable[k * 3] = paletteR[k].toByte()
            colorTable[k * 3 + 1] = paletteG[k].toByte()
            colorTable[k * 3 + 2] = paletteB[k].toByte()
        }
    }

    /** 箱数超过 255 时做 median cut：把 15-bit 颜色空间切成至多 255 个盒子，各取加权平均色。 */
    private fun medianCut(usedCount: Int): Int {
        System.arraycopy(usedBins, 0, orderedBins, 0, usedCount)
        val boxes = arrayOfNulls<Box>(PaletteMax)
        var boxCount = 1
        boxes[0] = Box(0, usedCount).also { it.computeRange(orderedBins, counts) }
        while (boxCount < PaletteMax) {
            // 挑色彩跨度最大（同跨度取像素更多）的可拆分盒子。
            var targetIndex = -1
            var bestRange = -1
            var bestWeight = -1
            for (k in 0 until boxCount) {
                val box = boxes[k]!!
                if (box.end - box.start <= 1) continue
                val range = box.maxRange()
                if (range > bestRange || (range == bestRange && box.weight > bestWeight)) {
                    targetIndex = k
                    bestRange = range
                    bestWeight = box.weight
                }
            }
            if (targetIndex < 0) break
            val box = boxes[targetIndex]!!
            val mid = splitBox(box)
            boxes[targetIndex] = Box(box.start, mid).also { it.computeRange(orderedBins, counts) }
            boxes[boxCount++] = Box(mid, box.end).also { it.computeRange(orderedBins, counts) }
        }
        for (k in 0 until boxCount) {
            val box = boxes[k]!!
            var sr = 0L
            var sg = 0L
            var sb = 0L
            var weight = 0L
            for (i in box.start until box.end) {
                val bin = orderedBins[i]
                sr += sumR[bin]
                sg += sumG[bin]
                sb += sumB[bin]
                weight += counts[bin]
            }
            val w = weight.coerceAtLeast(1L)
            paletteR[k] = ((sr + w / 2) / w).toInt()
            paletteG[k] = ((sg + w / 2) / w).toInt()
            paletteB[k] = ((sb + w / 2) / w).toInt()
        }
        // 每个在用的箱按自己的平均色找最近调色板项；第二遍逐像素复用这层映射。
        for (k in 0 until usedCount) {
            val bin = usedBins[k]
            val n = counts[bin]
            val r = (sumR[bin] + n / 2) / n
            val g = (sumG[bin] + n / 2) / n
            val b = (sumB[bin] + n / 2) / n
            var best = 0
            var bestDist = Int.MAX_VALUE
            for (p in 0 until boxCount) {
                val dr = r - paletteR[p]
                val dg = g - paletteG[p]
                val db = b - paletteB[p]
                val dist = dr * dr + dg * dg + db * db
                if (dist < bestDist) {
                    bestDist = dist
                    best = p
                }
            }
            binToPalette[bin] = best
        }
        return boxCount
    }

    /** 按盒子跨度最大的通道做 32 桶计数排序，并在权重中位处切开；返回右半起点（严格落在盒子内部）。 */
    private fun splitBox(box: Box): Int {
        val rangeR = box.maxR - box.minR
        val rangeG = box.maxG - box.minG
        val rangeB = box.maxB - box.minB
        val shift = when {
            rangeR >= rangeG && rangeR >= rangeB -> 10
            rangeG >= rangeB -> 5
            else -> 0
        }
        channelCounts.fill(0)
        for (i in box.start until box.end) {
            channelCounts[(orderedBins[i] shr shift) and 31]++
        }
        var offset = box.start
        for (c in 0 until 32) {
            val n = channelCounts[c]
            channelStarts[c] = offset
            offset += n
        }
        for (i in box.start until box.end) {
            val bin = orderedBins[i]
            sortScratch[channelStarts[(bin shr shift) and 31]++] = bin
        }
        System.arraycopy(sortScratch, box.start, orderedBins, box.start, box.end - box.start)

        val half = box.weight / 2
        var acc = 0
        var mid = box.end - 1
        for (i in box.start until box.end - 1) {
            acc += counts[orderedBins[i]]
            if (acc >= half) {
                mid = i + 1
                break
            }
        }
        return mid.coerceIn(box.start + 1, box.end - 1)
    }

    /** 对 [indices] 做 LZW 压缩并写出子块（末尾补 0x00 块终止符）。 */
    private fun compress() {
        htab.fill(-1)
        val initBits = MinCodeSize + 1
        val clearCode = 1 shl MinCodeSize
        val eofCode = clearCode + 1
        var nBits = initBits
        var maxCode = (1 shl nBits) - 1
        var freeEnt = clearCode + 2
        var clearFlag = false
        var accum = 0
        var accumBits = 0
        blockLen = 0

        fun flushBlock() {
            if (blockLen > 0) {
                out.write(blockLen)
                out.write(block, 0, blockLen)
                blockLen = 0
            }
        }

        fun charOut(value: Int) {
            block[blockLen++] = value.toByte()
            if (blockLen == block.size) flushBlock()
        }

        fun output(code: Int) {
            accum = accum and BitMasks[accumBits]
            accum = accum or (code shl accumBits)
            accumBits += nBits
            while (accumBits >= 8) {
                charOut(accum and 0xFF)
                accum = accum ushr 8
                accumBits -= 8
            }
            // 下一个要发的码已经放不进当前位宽，或者刚发过 ClearCode：调整码长。
            if (freeEnt > maxCode || clearFlag) {
                if (clearFlag) {
                    nBits = initBits
                    maxCode = (1 shl nBits) - 1
                    clearFlag = false
                } else {
                    nBits++
                    maxCode = if (nBits == Bits) MaxCodeLimit else (1 shl nBits) - 1
                }
            }
            if (code == eofCode) {
                // 收尾：把残余位补成整字节，冲掉最后一个子块，再写块终止符。
                while (accumBits > 0) {
                    charOut(accum and 0xFF)
                    accum = accum ushr 8
                    accumBits -= 8
                }
                flushBlock()
                out.write(0)
            }
        }

        output(clearCode)
        var ent = indices[0].toInt() and 0xFF
        for (i in 1 until indices.size) {
            val c = indices[i].toInt() and 0xFF
            val fcode = (c shl Bits) or ent
            var idx = (c shl HashShift) xor ent
            var hit = false
            if (htab[idx] == fcode) {
                ent = codetab[idx]
                continue
            }
            if (htab[idx] >= 0) {
                // 槽位被别的串占了：按 Knott 的二次哈希线性探测。
                val disp = if (idx == 0) 1 else HashSize - idx
                while (true) {
                    idx -= disp
                    if (idx < 0) idx += HashSize
                    if (htab[idx] == fcode) {
                        ent = codetab[idx]
                        hit = true
                        break
                    }
                    if (htab[idx] < 0) break
                }
            }
            if (hit) continue
            output(ent)
            ent = c
            if (freeEnt < MaxCodeLimit) {
                codetab[idx] = freeEnt++
                htab[idx] = fcode
            } else {
                // 字典写满：清表、发 ClearCode，码长在下一次 output 里复位。
                htab.fill(-1)
                freeEnt = clearCode + 2
                clearFlag = true
                output(clearCode)
            }
        }
        output(ent)
        output(eofCode)
    }

    private fun writeShort(value: Int) {
        out.write(value and 0xFF)
        out.write((value shr 8) and 0xFF)
    }

    private fun writeAscii(text: String) {
        for (char in text) out.write(char.code)
    }

    private class Box(val start: Int, val end: Int) {
        var minR = 0
        var maxR = 0
        var minG = 0
        var maxG = 0
        var minB = 0
        var maxB = 0
        var weight = 0

        fun computeRange(ordered: IntArray, counts: IntArray) {
            var rMin = 31
            var rMax = 0
            var gMin = 31
            var gMax = 0
            var bMin = 31
            var bMax = 0
            var total = 0
            for (i in start until end) {
                val bin = ordered[i]
                val r = (bin shr 10) and 31
                val g = (bin shr 5) and 31
                val b = bin and 31
                if (r < rMin) rMin = r
                if (r > rMax) rMax = r
                if (g < gMin) gMin = g
                if (g > gMax) gMax = g
                if (b < bMin) bMin = b
                if (b > bMax) bMax = b
                total += counts[bin]
            }
            minR = rMin
            maxR = rMax
            minG = gMin
            maxG = gMax
            minB = bMin
            maxB = bMax
            weight = total
        }

        fun maxRange(): Int = maxOf(maxR - minR, maxG - minG, maxB - minB)
    }

    private companion object {
        const val MinCodeSize = 8
        const val Bits = 12

        /** `1 shl Bits`：字典写满（freeEnt 达到它）时触发 ClearCode。 */
        const val MaxCodeLimit = 1 shl Bits
        const val HashSize = 5003
        const val HistogramSize = 32 * 32 * 32
        const val PaletteEntries = 256

        /** 不透明调色板最多用到的颜色数，索引 255 留给透明。 */
        const val PaletteMax = 255
        const val TransparentIndex = 255

        /** 哈希高位位移：`8 - ceil(log2(HashSize))` = 8 - 4 = 4，与经典实现一致。 */
        const val HashShift = 4

        val BitMasks = intArrayOf(
            0x0000, 0x0001, 0x0003, 0x0007, 0x000f, 0x001f, 0x003f, 0x007f, 0x00ff,
            0x01ff, 0x03ff, 0x07ff, 0x0fff, 0x1fff, 0x3fff, 0x7fff, 0xffff,
        )
    }
}
