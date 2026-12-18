package com.careful.hyperfvm.compose.data.cardanim

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 对离屏图层（non-premultiplied ARGB）执行 SWF 滤镜链。
 *
 * 滤镜语义遵循 SWF 规范：模糊、投影 / 发光、斜角、渐变发光、渐变斜角与颜色矩阵。
 * [applyFilters] 的 `scale` 表示每个 SWF 像素对应的设备像素数，模糊半径与偏移距离
 * 会先按它换算成设备像素再参与计算。
 *
 * 实现要点：
 * - 像素合成用带权重系数的 Porter-Duff 变体统一处理，通道混合通过预生成的查表完成；
 * - 盒式模糊的水平 / 垂直两遍都按行做滑动窗口累加，垂直方向不再转置整幅图像；
 * - 双线性平移先整幅预乘一次，行列坐标与权重预先算好，整像素偏移与零偏移走快速路径；
 * - 渐变发光 / 斜角共用一张线性采样的渐变取样表。
 */
internal object SwfFilterProcessor {

    /** 单次模糊的工作量上限（核宽乘积 × 像素数），超出时逐步收缩核宽。 */
    private const val MAX_BLUR_WORK = 1000L * 100000L

    /** 16.16 定点数里 0.5 个像素的表示。 */
    private const val FIXED_HALF = 1L shl 31

    /** 从 16.16 定点数取高 8 位小数作为双线性权重的右移量。 */
    private const val FIXED_WEIGHT_SHIFT = 24

    /** Glow 与投影共用同一套流程：方向固定 45°、距离为 0，只靠内外与颜色区分。 */
    private const val GLOW_ANGLE_DEG = 45f

    /** 滤镜效果层的覆盖范围。 */
    private const val AREA_INNER = 1
    private const val AREA_OUTER = 2
    private const val AREA_FULL = 3

    /** 两图层之间的像素合成方式。 */
    private enum class LayerOp { SrcOver, DstOver, DstIn, DstOut, DstAtop }

    fun applyFilters(
        pixels: IntArray,
        width: Int,
        height: Int,
        filters: List<SwfFilter>,
        scale: Float,
    ): IntArray {
        if (filters.isEmpty() || width <= 0 || height <= 0) return pixels
        val factor = if (scale.isFinite() && scale > 0f) scale.toDouble() else 1.0
        var layer = pixels
        for (filter in filters) {
            layer = runFilter(layer, width, height, filter, factor)
        }
        return layer
    }

    /**
     * 滤镜在 SWF 坐标系下向四周额外扩张的半径（SWF 像素）。
     * 上层用它给离屏图层留出模糊与偏移所需的画布边距。
     */
    fun deltaX(filter: SwfFilter): Double = paddingOf(filter, vertical = false)

    fun deltaY(filter: SwfFilter): Double = paddingOf(filter, vertical = true)

    private fun paddingOf(filter: SwfFilter, vertical: Boolean): Double {
        val blur = when (filter) {
            is SwfFilter.Blur -> if (vertical) filter.blurY else filter.blurX
            is SwfFilter.Glow -> if (vertical) filter.blurY else filter.blurX
            is SwfFilter.DropShadow -> if (vertical) filter.blurY else filter.blurX
            is SwfFilter.Bevel -> if (vertical) filter.blurY else filter.blurX
            is SwfFilter.GradientGlow -> if (vertical) filter.blurY else filter.blurX
            is SwfFilter.GradientBevel -> if (vertical) filter.blurY else filter.blurX
            is SwfFilter.ColorMatrix -> 0f
        }.toDouble()
        val distance: Float
        val angle: Float
        when (filter) {
            is SwfFilter.DropShadow -> {
                distance = filter.distance
                angle = filter.angle
            }
            is SwfFilter.Bevel -> {
                distance = filter.distance
                angle = filter.angle
            }
            is SwfFilter.GradientGlow -> {
                distance = filter.distance
                angle = filter.angle
            }
            is SwfFilter.GradientBevel -> {
                distance = filter.distance
                angle = filter.angle
            }
            else -> return blur
        }
        val radians = angle.toDouble()
        val shift = abs(distance.toDouble() * if (vertical) sin(radians) else cos(radians))
        return blur + shift
    }

    private fun runFilter(src: IntArray, w: Int, h: Int, filter: SwfFilter, scale: Double): IntArray = when (filter) {
        is SwfFilter.Blur -> {
            val out = src.copyOf()
            blur(
                out, w, h,
                scaledLength(filter.blurX, scale),
                scaledLength(filter.blurY, scale),
                filter.passes,
            )
            out
        }
        is SwfFilter.Glow -> renderDropShadow(
            src, w, h,
            radiusX = scaledLength(filter.blurX, scale),
            radiusY = scaledLength(filter.blurY, scale),
            angleDeg = GLOW_ANGLE_DEG,
            distance = 0.0,
            color = filter.argb,
            inner = filter.inner,
            passes = filter.passes,
            strength = filter.strength,
            knockout = filter.knockout,
            includeSource = true,
        )
        is SwfFilter.DropShadow -> renderDropShadow(
            src, w, h,
            radiusX = scaledLength(filter.blurX, scale),
            radiusY = scaledLength(filter.blurY, scale),
            angleDeg = wholeDegrees(filter.angle),
            distance = filter.distance.toDouble() * scale,
            color = filter.argb,
            inner = filter.inner,
            passes = filter.passes,
            strength = filter.strength,
            knockout = filter.knockout,
            includeSource = filter.compositeSource,
        )
        is SwfFilter.Bevel -> renderGradientBevel(
            src, w, h,
            colors = intArrayOf(
                filter.shadowArgb,
                filter.shadowArgb and 0x00FFFFFF,
                filter.highlightArgb and 0x00FFFFFF,
                filter.highlightArgb,
            ),
            ratios = floatArrayOf(0f, 0.49803922f, 0.5019608f, 1f),
            radiusX = scaledLength(filter.blurX, scale),
            radiusY = scaledLength(filter.blurY, scale),
            strength = filter.strength,
            area = areaOf(filter.onTop, filter.inner),
            angleDeg = wholeDegrees(filter.angle),
            distance = (filter.distance.toDouble() * scale).toFloat(),
            knockout = filter.knockout,
            includeSource = filter.compositeSource,
            passes = filter.passes,
        )
        is SwfFilter.GradientGlow -> renderGradientGlow(
            src, w, h,
            radiusX = scaledLength(filter.blurX, scale),
            radiusY = scaledLength(filter.blurY, scale),
            angleDeg = wholeDegrees(filter.angle),
            distance = filter.distance.toDouble() * scale,
            colors = filter.colors.toIntArray(),
            ratios = filter.ratios.toFloatArray(),
            area = areaOf(filter.onTop, filter.inner),
            passes = filter.passes,
            strength = filter.strength,
            knockout = filter.knockout,
            includeSource = filter.compositeSource,
        )
        is SwfFilter.GradientBevel -> renderGradientBevel(
            src, w, h,
            colors = filter.colors.toIntArray(),
            ratios = filter.ratios.toFloatArray(),
            radiusX = scaledLength(filter.blurX, scale),
            radiusY = scaledLength(filter.blurY, scale),
            strength = filter.strength,
            area = areaOf(filter.onTop, filter.inner),
            angleDeg = wholeDegrees(filter.angle),
            distance = (filter.distance.toDouble() * scale).toFloat(),
            knockout = filter.knockout,
            includeSource = filter.compositeSource,
            passes = filter.passes,
        )
        is SwfFilter.ColorMatrix -> applyColorMatrix(src, filter.values)
    }

    private fun scaledLength(value: Float, scale: Double): Int = Math.round(value.toDouble() * scale).toInt()

    /** 角度从弧度换算为整度（截断小数部分），保证不同滤镜计算偏移时角度一致。 */
    private fun wholeDegrees(angleRad: Float): Float =
        (angleRad.toDouble() * 180.0 / PI).toInt().toFloat()

    private fun areaOf(onTop: Boolean, inner: Boolean): Int = when {
        onTop && !inner -> AREA_FULL
        !inner -> AREA_OUTER
        else -> AREA_INNER
    }

    // ---- 像素基础运算 ----

    /** 四舍五入并夹到 0..255。 */
    private fun roundChannel(value: Double): Int {
        val n = Math.round(value).toInt()
        return if (n < 0) 0 else if (n > 255) 255 else n
    }

    /** 先夹上限再夹下限。 */
    private fun clampRange(value: Int, min: Int, max: Int): Int {
        var v = value
        if (v > max) v = max
        if (v < min) v = min
        return v
    }

    /**
     * 通道乘法与逆运算的 64K 查表：
     * - [MixTable]：`(a * c + 127) / 255`；
     * - [UnmixTable]：对 `p < a` 求 `round(p * 255 / a)`。
     * 索引都是 `(a shl 8) or v`，结果以无符号字节解释。
     */
    private val MixTable = ByteArray(65536) { idx ->
        val a = idx ushr 8
        val c = idx and 0xFF
        ((a * c + 127) / 255).toByte()
    }

    private val UnmixTable = ByteArray(65536) { idx ->
        val a = idx ushr 8
        val p = idx and 0xFF
        if (a == 0 || p >= a) {
            0
        } else {
            // 用 24 位小数定点数算 p * 255 / a：先舍入出每单位 alpha 的步长，再乘 p 取整数部分
            val step = ((0xFFL shl 24) + a / 2) / a
            (((1L shl 23) + p * step) ushr 24).toByte()
        }
    }

    private fun mix(a: Int, c: Int): Int = MixTable[(a shl 8) or c].toInt() and 0xFF

    private fun unmix(p: Int, a: Int): Int = when {
        a == 0 -> 0
        p >= a -> 255
        else -> UnmixTable[(a shl 8) or p].toInt() and 0xFF
    }

    /** non-premultiplied → premultiplied。 */
    private fun premultiply(argb: Int): Int {
        val a = (argb ushr 24) and 0xFF
        if (a == 0) return 0
        if (a == 255) return argb
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return (a shl 24) or (mix(a, r) shl 16) or (mix(a, g) shl 8) or mix(a, b)
    }

    /** premultiplied → non-premultiplied。 */
    private fun unpremultiply(p: Int): Int {
        val a = (p ushr 24) and 0xFF
        if (a == 0) return 0
        if (a == 255) return p
        val r = (p ushr 16) and 0xFF
        val g = (p ushr 8) and 0xFF
        val b = p and 0xFF
        return (a shl 24) or (unmix(r, a) shl 16) or (unmix(g, a) shl 8) or unmix(b, a)
    }

    /**
     * 将前景像素 [front] 按 [op] 合成到背景像素 [back] 上，输入输出均为 non-premultiplied ARGB。
     *
     * 两层各自按权重乘出 alpha 与预乘 RGB 后相加，再按结果 alpha 还原成非预乘颜色。
     * 全透明 / 全不透明的前景走快速分支。
     */
    private fun blendPixel(back: Int, front: Int, op: LayerOp): Int {
        val frontA = (front ushr 24) and 0xFF
        if (frontA == 0) {
            return when (op) {
                LayerOp.SrcOver, LayerOp.DstOver, LayerOp.DstOut -> back
                else -> 0
            }
        }
        if (frontA == 255) {
            when (op) {
                LayerOp.SrcOver -> return front
                LayerOp.DstIn -> return back
                LayerOp.DstOut -> return 0
                else -> {}
            }
        }
        val backA = (back ushr 24) and 0xFF
        val frontWeight: Int
        val backWeight: Int
        when (op) {
            LayerOp.SrcOver -> {
                frontWeight = 255
                backWeight = 255 - frontA
            }
            LayerOp.DstOver -> {
                frontWeight = 255 - backA
                backWeight = 255
            }
            LayerOp.DstIn -> {
                frontWeight = 0
                backWeight = frontA
            }
            LayerOp.DstOut -> {
                frontWeight = 0
                backWeight = 255 - frontA
            }
            LayerOp.DstAtop -> {
                frontWeight = 255 - backA
                backWeight = frontA
            }
        }
        val frontPreA = if (frontWeight != 0) mix(frontWeight, frontA) else 0
        if (frontPreA == 0 && backWeight == 255) return back
        val backPreA = if (backWeight != 0) mix(backWeight, backA) else 0
        val outA = frontPreA + backPreA
        if (outA == 0) return 0
        var r = 0
        var g = 0
        var b = 0
        if (frontPreA != 0) {
            r = mix(frontPreA, (front ushr 16) and 0xFF)
            g = mix(frontPreA, (front ushr 8) and 0xFF)
            b = mix(frontPreA, front and 0xFF)
        }
        if (backPreA != 0) {
            r += mix(backPreA, (back ushr 16) and 0xFF)
            g += mix(backPreA, (back ushr 8) and 0xFF)
            b += mix(backPreA, back and 0xFF)
        }
        if (outA != 255) {
            r = unmix(r, outA)
            g = unmix(g, outA)
            b = unmix(b, outA)
        }
        return (outA shl 24) or (minOf(r, 255) shl 16) or (minOf(g, 255) shl 8) or minOf(b, 255)
    }

    /** 在透明背景上铺满一层颜色（等价于 SrcOver 到全透明像素）。 */
    private fun fillPixel(color: Int): Int = blendPixel(0, color, LayerOp.SrcOver)

    // ---- 盒式模糊 ----

    private fun blur(pixels: IntArray, w: Int, h: Int, kernelX: Int, kernelY: Int, passes: Int) {
        if (passes <= 0) return
        // 水平模糊的中间结果与垂直方向的逐列累加器，多轮 pass 复用同一组缓冲
        val middle = IntArray(w * h)
        val accA = IntArray(w)
        val accR = IntArray(w)
        val accG = IntArray(w)
        val accB = IntArray(w)
        for (pass in 0 until passes) {
            if (!blurOnce(pixels, middle, accA, accR, accG, accB, w, h, kernelX, kernelY)) break
        }
    }

    /**
     * 执行一轮「水平 + 垂直」盒式模糊。核宽为 0 时按 1 处理；
     * 若工作量超过上限就同时收缩两个方向的核宽，直到回到上限以内。
     */
    private fun blurOnce(
        pixels: IntArray,
        middle: IntArray,
        accA: IntArray,
        accR: IntArray,
        accG: IntArray,
        accB: IntArray,
        w: Int,
        h: Int,
        kernelXIn: Int,
        kernelYIn: Int,
    ): Boolean {
        var kernelX = if (kernelXIn == 0) 1 else kernelXIn
        var kernelY = if (kernelYIn == 0) 1 else kernelYIn
        val area = w.toLong() * h.toLong()
        if (area > MAX_BLUR_WORK) return false
        while (kernelX.toLong() * kernelY.toLong() * area > MAX_BLUR_WORK) {
            if (kernelY > 1) kernelY--
            if (kernelX > 1) kernelX--
        }
        blurHorizontal(pixels, middle, w, h, kernelX)
        blurVertical(middle, pixels, w, h, kernelY, accA, accR, accG, accB)
        return true
    }

    /**
     * 水平盒式模糊：每个输出像素取窗口 `[x - kernel/2, x - kernel/2 + kernel)` 内
     * 落在画布中的像素，累加 alpha 与「通道 × alpha」，再除以窗口像素数与平均 alpha。
     * 滑动窗口每次右移只移出一个像素、移入一个像素，整体 O(w × h)。
     */
    private fun blurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, kernelIn: Int) {
        val kernel = if (kernelIn == 0) 1 else kernelIn
        val radius = kernel / 2
        // 窗口完整时窗口像素数恒为 kernel，预先算好 1 / (kernel × divA)
        val fullScale = DoubleArray(256) { alpha ->
            val divA = if (alpha == 0) 255 else alpha
            1.0 / (kernel * divA)
        }
        for (y in 0 until h) {
            val row = y * w
            var accA = 0
            var accR = 0
            var accG = 0
            var accB = 0
            var left = -radius
            var right = left + kernel
            val first = if (left < 0) 0 else left
            val end = if (right > w) w else right
            var count = end - first
            for (i in first until end) {
                val p = src[row + i]
                val a = (p ushr 24) and 0xFF
                if (a != 0) {
                    accA += a
                    accR += ((p ushr 16) and 0xFF) * a
                    accG += ((p ushr 8) and 0xFF) * a
                    accB += (p and 0xFF) * a
                }
            }
            for (x in 0 until w) {
                val outA = if (count == 0) 0 else accA / count
                val scale = when {
                    count == 0 -> 0.0
                    count == kernel -> fullScale[outA]
                    outA == 0 -> 1.0 / (count * 255)
                    else -> 1.0 / (count * outA)
                }
                var r = (accR * scale).toInt()
                var g = (accG * scale).toInt()
                var b = (accB * scale).toInt()
                if (r > 255) r = 255
                if (g > 255) g = 255
                if (b > 255) b = 255
                dst[row + x] = (outA shl 24) or (r shl 16) or (g shl 8) or b
                if (left >= 0 && left < w) {
                    val p = src[row + left]
                    val a = (p ushr 24) and 0xFF
                    if (a != 0) {
                        accA -= a
                        accR -= ((p ushr 16) and 0xFF) * a
                        accG -= ((p ushr 8) and 0xFF) * a
                        accB -= (p and 0xFF) * a
                    }
                    count--
                }
                if (right >= 0 && right < w) {
                    val p = src[row + right]
                    val a = (p ushr 24) and 0xFF
                    if (a != 0) {
                        accA += a
                        accR += ((p ushr 16) and 0xFF) * a
                        accG += ((p ushr 8) and 0xFF) * a
                        accB += (p and 0xFF) * a
                    }
                    count++
                }
                left++
                right++
            }
        }
    }

    /**
     * 垂直盒式模糊：与水平版窗口公式相同，但沿行方向维护 [w] 列的累加器，
     * 每次窗口下移一整行时把离开的行减掉、进入的行加上，全程顺序访问内存。
     */
    private fun blurVertical(
        src: IntArray,
        dst: IntArray,
        w: Int,
        h: Int,
        kernelIn: Int,
        accA: IntArray,
        accR: IntArray,
        accG: IntArray,
        accB: IntArray,
    ) {
        val kernel = if (kernelIn == 0) 1 else kernelIn
        val radius = kernel / 2
        val fullScale = DoubleArray(256) { alpha ->
            val divA = if (alpha == 0) 255 else alpha
            1.0 / (kernel * divA)
        }
        accA.fill(0)
        accR.fill(0)
        accG.fill(0)
        accB.fill(0)
        var top = -radius
        var bottom = top + kernel
        val first = if (top < 0) 0 else top
        val end = if (bottom > h) h else bottom
        var count = end - first
        for (row in first until end) {
            accumulateRow(src, row * w, w, accA, accR, accG, accB, 1)
        }
        for (y in 0 until h) {
            val outRow = y * w
            for (x in 0 until w) {
                val outA = if (count == 0) 0 else accA[x] / count
                val scale = when {
                    count == 0 -> 0.0
                    count == kernel -> fullScale[outA]
                    outA == 0 -> 1.0 / (count * 255)
                    else -> 1.0 / (count * outA)
                }
                var r = (accR[x] * scale).toInt()
                var g = (accG[x] * scale).toInt()
                var b = (accB[x] * scale).toInt()
                if (r > 255) r = 255
                if (g > 255) g = 255
                if (b > 255) b = 255
                dst[outRow + x] = (outA shl 24) or (r shl 16) or (g shl 8) or b
            }
            if (top >= 0 && top < h) {
                accumulateRow(src, top * w, w, accA, accR, accG, accB, -1)
                count--
            }
            if (bottom >= 0 && bottom < h) {
                accumulateRow(src, bottom * w, w, accA, accR, accG, accB, 1)
                count++
            }
            top++
            bottom++
        }
    }

    /** 把 [src] 的一整行乘 [sign]（+1 或 -1）累加到四个列累加器中。 */
    private fun accumulateRow(
        src: IntArray,
        rowOffset: Int,
        w: Int,
        accA: IntArray,
        accR: IntArray,
        accG: IntArray,
        accB: IntArray,
        sign: Int,
    ) {
        for (x in 0 until w) {
            val p = src[rowOffset + x]
            val a = (p ushr 24) and 0xFF
            if (a == 0) continue
            accA[x] += sign * a
            accR[x] += sign * (((p ushr 16) and 0xFF) * a)
            accG[x] += sign * (((p ushr 8) and 0xFF) * a)
            accB[x] += sign * ((p and 0xFF) * a)
        }
    }

    // ---- 双线性平移 ----

    /** 双点数转 16.16 定点数。 */
    private fun toFixed(value: Double): Long = (value * 4294967296.0).toLong()

    /**
     * 双线性插值单个通道。
     * 先在水平方向对两行各做一次 8 位定点线性插值，再在垂直方向按 [wy] 混合，
     * 最后右移 16 位并加半格做四舍五入。
     */
    private fun bilinearChannel(c00: Int, c10: Int, c01: Int, c11: Int, wx: Int, wy: Int): Int {
        val top = (c00 shl 8) + (c10 - c00) * wx
        val bottom = (c01 shl 8) + (c11 - c01) * wx
        return (((top shl 8) + (bottom - top) * wy) + (1 shl 15)) shr 16
    }

    /**
     * 把整幅图层按 (dx, dy) 平移采样，源图之外的位置填 [fillColor]。
     * 输出像素的采样中心在 `(x + 0.5 - dx, y + 0.5 - dy)`；插值在预乘空间进行，
     * 所以先一次性把源图全部预乘，采样完成后再还原成非预乘颜色。
     */
    private fun translateLayer(w: Int, h: Int, src: IntArray, dx: Double, dy: Double, fillColor: Int): IntArray {
        val n = w * h
        val out = IntArray(n)
        // 零偏移：采样点恰好落在像素中心，结果只是预乘 / 还原一次往返
        if (dx == 0.0 && dy == 0.0) {
            for (i in 0 until n) out[i] = unpremultiply(premultiply(src[i]))
            return out
        }
        // 整像素偏移：不经过插值，直接按整格拷贝
        val ix = dx.toInt()
        val iy = dy.toInt()
        if (dx == ix.toDouble() && dy == iy.toDouble()) {
            out.fill(fillPixel(fillColor))
            for (y in 0 until h) {
                val sy = y - iy
                if (sy < 0 || sy >= h) continue
                val srcRow = sy * w
                val outRow = y * w
                for (x in 0 until w) {
                    val sx = x - ix
                    if (sx < 0 || sx >= w) continue
                    out[outRow + x] = unpremultiply(premultiply(src[srcRow + sx]))
                }
            }
            return out
        }
        val premul = IntArray(n)
        for (i in 0 until n) premul[i] = premultiply(src[i])
        val col0 = IntArray(w)
        val col1 = IntArray(w)
        val colWeight = IntArray(w)
        for (x in 0 until w) {
            val u = x + 0.5 - dx
            if (u < 0.0 || u >= w) {
                col0[x] = -1
                continue
            }
            val fixed = toFixed(u)
            if ((fixed shr 32).toInt() >= w) {
                col0[x] = -1
                continue
            }
            val shifted = fixed - FIXED_HALF
            val cell = (shifted shr 32).toInt()
            colWeight[x] = ((shifted ushr FIXED_WEIGHT_SHIFT) and 0xFF).toInt()
            col0[x] = if (cell < 0) 0 else if (cell >= w) w - 1 else cell
            col1[x] = if (cell + 1 < 0) 0 else if (cell + 1 >= w) w - 1 else cell + 1
        }
        out.fill(fillPixel(fillColor))
        for (y in 0 until h) {
            val v = y + 0.5 - dy
            if (v < 0.0 || v >= h) continue
            val fixed = toFixed(v)
            if ((fixed shr 32).toInt() >= h) continue
            val shifted = fixed - FIXED_HALF
            val cell = (shifted shr 32).toInt()
            val wy = ((shifted ushr FIXED_WEIGHT_SHIFT) and 0xFF).toInt()
            val row0 = (if (cell < 0) 0 else if (cell >= h) h - 1 else cell) * w
            val row1 = (if (cell + 1 < 0) 0 else if (cell + 1 >= h) h - 1 else cell + 1) * w
            val outRow = y * w
            for (x in 0 until w) {
                val x0 = col0[x]
                if (x0 < 0) continue
                val x1 = col1[x]
                val wx = colWeight[x]
                val p00 = premul[row0 + x0]
                val p10 = premul[row0 + x1]
                val p01 = premul[row1 + x0]
                val p11 = premul[row1 + x1]
                val a = bilinearChannel(p00 ushr 24, p10 ushr 24, p01 ushr 24, p11 ushr 24, wx, wy)
                val r = bilinearChannel((p00 ushr 16) and 0xFF, (p10 ushr 16) and 0xFF, (p01 ushr 16) and 0xFF, (p11 ushr 16) and 0xFF, wx, wy)
                val g = bilinearChannel((p00 ushr 8) and 0xFF, (p10 ushr 8) and 0xFF, (p01 ushr 8) and 0xFF, (p11 ushr 8) and 0xFF, wx, wy)
                val b = bilinearChannel(p00 and 0xFF, p10 and 0xFF, p01 and 0xFF, p11 and 0xFF, wx, wy)
                out[outRow + x] = unpremultiply((a shl 24) or (r shl 16) or (g shl 8) or b)
            }
        }
        return out
    }

    // ---- 效果层合成 ----

    /**
     * 把滤镜效果层 [effect] 按 [area]（[AREA_INNER] / [AREA_OUTER] / [AREA_FULL]）合成回原图层：
     * 内部效果默认只保留原内容内部（DstAtop），外部效果默认盖在原内容之上（SrcOver）；
     * [knockout] 会把原内容从结果中挖掉，[includeSource] 决定是否把原内容一并画出。
     */
    private fun composeLayer(
        src: IntArray,
        effect: IntArray,
        area: Int,
        knockout: Boolean,
        includeSource: Boolean,
    ): IntArray {
        val op = when (area) {
            AREA_FULL -> {
                if (knockout || !includeSource) return effect
                LayerOp.DstOver
            }
            AREA_INNER -> if (knockout || !includeSource) LayerOp.DstIn else LayerOp.DstAtop
            AREA_OUTER -> when {
                knockout -> LayerOp.DstOut
                includeSource -> LayerOp.SrcOver
                else -> return effect
            }
            else -> return effect
        }
        val out = effect.copyOf()
        for (i in out.indices) out[i] = blendPixel(out[i], src[i], op)
        return out
    }

    private fun overLayer(base: IntArray, top: IntArray): IntArray {
        val out = IntArray(base.size)
        for (i in out.indices) out[i] = blendPixel(base[i], top[i], LayerOp.SrcOver)
        return out
    }

    private fun cutOutLayer(base: IntArray, cutter: IntArray): IntArray {
        val out = IntArray(base.size)
        for (i in out.indices) out[i] = blendPixel(base[i], cutter[i], LayerOp.DstOut)
        return out
    }

    // ---- 投影 / 发光 ----

    private fun renderDropShadow(
        src: IntArray,
        w: Int,
        h: Int,
        radiusX: Int,
        radiusY: Int,
        angleDeg: Float,
        distance: Double,
        color: Int,
        inner: Boolean,
        passes: Int,
        strength: Float,
        knockout: Boolean,
        includeSource: Boolean,
    ): IntArray {
        val cr = (color ushr 16) and 0xFF
        val cg = (color ushr 8) and 0xFF
        val cb = color and 0xFF
        val ca = (color ushr 24) and 0xFF
        val n = w * h
        // 先用源图层 alpha 生成单色蒙版：外发光取源 alpha，内发光取 1 - 源 alpha
        var effect = IntArray(n)
        for (i in 0 until n) {
            val srcA = (src[i] ushr 24) and 0xFF
            val mask = if (inner) 255 - srcA else srcA
            val alpha = (ca * mask + 127) / 255
            effect[i] = (alpha shl 24) or (cr shl 16) or (cg shl 8) or cb
        }
        val radians = (angleDeg / 180f).toDouble() * PI
        effect = translateLayer(
            w, h, effect,
            dx = distance * cos(radians),
            dy = distance * sin(radians),
            fillColor = if (inner) color else 0,
        )
        if (radiusX > 0 || radiusY > 0) {
            blur(effect, w, h, radiusX, radiusY, passes)
        }
        if (strength != 1f) {
            for (i in 0 until n) {
                val alpha = roundChannel((((effect[i] ushr 24) and 0xFF).toFloat() * strength).toDouble())
                effect[i] = (effect[i] and 0x00FFFFFF) or (alpha shl 24)
            }
        }
        return composeLayer(src, effect, if (inner) AREA_INNER else AREA_OUTER, knockout, includeSource)
    }

    // ---- 渐变取样表 ----

    /**
     * 生成 [size] 个采样点的渐变取样表，第 i 个点对应位置 `i / (size - 1)`。
     * 比例先整理成严格递增（相邻至少 1e-6），再按所在色段在 straight alpha 空间逐通道混合；
     * 超出首尾色标的位置分别保持首色与尾色。返回值为 non-premultiplied ARGB。
     */
    private fun buildRamp(colors: IntArray, ratios: FloatArray, size: Int): IntArray {
        val count = colors.size
        if (count == 0) return IntArray(size)
        if (count == 1 || ratios.size < 2) {
            val constant = if (count == 1) fillPixel(colors[0]) else 0
            return IntArray(size) { constant }
        }
        if (size <= 1) return intArrayOf(fillPixel(colors[0]))
        val stops = FloatArray(count)
        val given = minOf(count, ratios.size)
        for (i in 0 until given) stops[i] = ratios[i].coerceIn(0f, 1f)
        for (i in given until count) stops[i] = 1f
        val minStep = 1.0E-6f
        for (i in 1 until count) {
            if (stops[i] <= stops[i - 1]) {
                val bumped = stops[i - 1] + minStep
                if (bumped <= 1f) {
                    stops[i] = bumped
                } else {
                    var j = i - 1
                    while (j >= 0 && stops[j] >= 1f - (i - j).toFloat() * minStep) j--
                    if (j < 0) {
                        for (k in 0..i) stops[k] = 1f - (i - k).toFloat() * minStep
                    } else {
                        for (k in j + 1..i) stops[k] = stops[k - 1] + minStep
                    }
                }
            }
        }
        val ramp = IntArray(size)
        val lastSegment = count - 2
        var segment = 0
        val lastIndex = (size - 1).toFloat()
        for (i in 0 until size) {
            val t = i / lastIndex
            while (segment < lastSegment && t >= stops[segment + 1]) segment++
            val from = stops[segment]
            val to = stops[segment + 1]
            val local = if (to > from) ((t - from) / (to - from)).coerceIn(0f, 1f) else 1f
            // 取样表里的颜色相当于直接画到透明滤镜层上，按 SrcOver 合成一次（全透明色归零）
            ramp[i] = fillPixel(lerpArgb(colors[segment], colors[segment + 1], local))
        }
        return ramp
    }

    private fun lerpArgb(from: Int, to: Int, t: Float): Int {
        val a = lerpChannel((from ushr 24) and 0xFF, (to ushr 24) and 0xFF, t)
        val r = lerpChannel((from ushr 16) and 0xFF, (to ushr 16) and 0xFF, t)
        val g = lerpChannel((from ushr 8) and 0xFF, (to ushr 8) and 0xFF, t)
        val b = lerpChannel(from and 0xFF, to and 0xFF, t)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun lerpChannel(c1: Int, c2: Int, t: Float): Int =
        (c1 + (c2 - c1) * t).roundToInt().coerceIn(0, 255)

    // ---- 渐变发光 / 渐变斜角 ----

    private fun renderGradientGlow(
        src: IntArray,
        w: Int,
        h: Int,
        radiusX: Int,
        radiusY: Int,
        angleDeg: Float,
        distance: Double,
        colors: IntArray,
        ratios: FloatArray,
        area: Int,
        passes: Int,
        strength: Float,
        knockout: Boolean,
        includeSource: Boolean,
    ): IntArray {
        val ramp = buildRamp(colors, ratios, 256)
        val n = w * h
        val radians = (angleDeg / 180f).toDouble() * PI
        // 只用源 alpha × 强度做一张灰度蒙版，平移并模糊后再按 alpha 查渐变表
        var effect = IntArray(n)
        for (i in 0 until n) {
            val srcA = (src[i] ushr 24) and 0xFF
            val alpha = roundChannel((srcA.toFloat() * strength).toDouble())
            effect[i] = alpha shl 24
        }
        effect = translateLayer(
            w, h, effect,
            dx = distance * cos(radians),
            dy = distance * sin(radians),
            fillColor = 0,
        )
        blur(effect, w, h, radiusX, radiusY, passes)
        for (i in 0 until n) {
            effect[i] = ramp[(effect[i] ushr 24) and 0xFF]
        }
        return composeLayer(src, effect, area, knockout, includeSource)
    }

    private fun renderGradientBevel(
        src: IntArray,
        w: Int,
        h: Int,
        colors: IntArray,
        ratios: FloatArray,
        radiusX: Int,
        radiusY: Int,
        strength: Float,
        area: Int,
        angleDeg: Float,
        distance: Float,
        knockout: Boolean,
        includeSource: Boolean,
        passes: Int,
    ): IntArray {
        val n = w * h
        val ramp = buildRamp(colors, ratios, 512)
        val red = 0xFFFF0000.toInt()
        val blue = 0xFF0000FF.toInt()
        val offset = distance.toDouble()
        // 红 / 蓝、内 / 外四张斜角蒙版，两两相减得到纯红与纯蓝的区域，再叠成光照强度图：
        // 红通道代表受光面（高光），蓝通道代表背光面（阴影）。
        val innerRed = renderDropShadow(
            src, w, h, 0, 0, angleDeg, offset, red,
            inner = true, passes = passes, strength = strength, knockout = true, includeSource = true,
        )
        val innerBlue = renderDropShadow(
            src, w, h, 0, 0, angleDeg + 180f, offset, blue,
            inner = true, passes = passes, strength = strength, knockout = true, includeSource = true,
        )
        val innerRedOnly = cutOutLayer(innerRed, innerBlue)
        val innerBlueOnly = cutOutLayer(innerBlue, innerRed)
        val outerRed = renderDropShadow(
            src, w, h, 0, 0, angleDeg + 180f, offset, red,
            inner = false, passes = passes, strength = strength, knockout = true, includeSource = true,
        )
        val outerBlue = renderDropShadow(
            src, w, h, 0, 0, angleDeg, offset, blue,
            inner = false, passes = passes, strength = strength, knockout = true, includeSource = true,
        )
        val outerRedOnly = cutOutLayer(outerRed, outerBlue)
        val outerBlueOnly = cutOutLayer(outerBlue, outerRed)
        val redTotal = overLayer(innerRedOnly, outerRedOnly)
        val blueTotal = overLayer(innerBlueOnly, outerBlueOnly)
        val black = IntArray(n) { 0xFF000000.toInt() }
        val base = overLayer(black, blueTotal)
        val buf = overLayer(base, redTotal)
        blur(buf, w, h, radiusX, radiusY, passes)
        for (i in 0 until n) {
            val light = (((buf[i] ushr 16) and 0xFF).toFloat() * strength).toInt()
            val dark = ((buf[i] and 0xFF).toFloat() * strength).toInt()
            val level = clampRange(light - dark, -255, 255)
            buf[i] = ramp[255 + level]
        }
        return composeLayer(src, buf, area, knockout, includeSource)
    }

    // ---- 颜色矩阵 ----

    private fun applyColorMatrix(src: IntArray, matrix: List<Float>): IntArray {
        if (matrix.size < 20) return src
        val m0 = matrix[0]
        val m1 = matrix[1]
        val m2 = matrix[2]
        val m3 = matrix[3]
        val m4 = matrix[4]
        val m5 = matrix[5]
        val m6 = matrix[6]
        val m7 = matrix[7]
        val m8 = matrix[8]
        val m9 = matrix[9]
        val m10 = matrix[10]
        val m11 = matrix[11]
        val m12 = matrix[12]
        val m13 = matrix[13]
        val m14 = matrix[14]
        val m15 = matrix[15]
        val m16 = matrix[16]
        val m17 = matrix[17]
        val m18 = matrix[18]
        val m19 = matrix[19]
        val out = IntArray(src.size)
        for (i in src.indices) {
            val p = src[i]
            val a = ((p ushr 24) and 0xFF).toFloat()
            val r = ((p ushr 16) and 0xFF).toFloat()
            val g = ((p ushr 8) and 0xFF).toFloat()
            val b = (p and 0xFF).toFloat()
            val nr = roundChannel((m0 * r + m1 * g + m2 * b + m3 * a + m4).toDouble())
            val ng = roundChannel((m5 * r + m6 * g + m7 * b + m8 * a + m9).toDouble())
            val nb = roundChannel((m10 * r + m11 * g + m12 * b + m13 * a + m14).toDouble())
            val na = roundChannel((m15 * r + m16 * g + m17 * b + m18 * a + m19).toDouble())
            out[i] = (na shl 24) or (nr shl 16) or (ng shl 8) or nb
        }
        return out
    }
}
