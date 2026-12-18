package com.careful.hyperfvm.compose.data.cardanim

/**
 * 对离屏图层（non-premultiplied ARGB）执行 SWF 滤镜链。
 *
 * 逐行复刻 JPEXS Free Flash Decompiler 的 `com.jpexs.decompiler.flash.types.filters.Filtering`
 * 实现（包括 Java2D 的 box blur、双线性平移、AlphaComposite 与 LinearGradientPaint 量化细节），
 * 以保证与 JPEXS 导出帧在像素级别一致。所有模糊半径/距离均已按外部传入的 [applyFilters]
 * 的 scale（每个 SWF 像素对应的设备像素数）换算。
 */
internal object SwfFilterProcessor {

    /** 对应 JPEXS `Configuration.boxBlurPixelsLimit` 默认值 1000 × 100000。 */
    private const val BOX_BLUR_LIMIT = 1000L * 100000L

    private const val OP_SRC_OVER = 1
    private const val OP_DST_OVER = 2
    private const val OP_DST_IN = 3
    private const val OP_DST_OUT = 4
    private const val OP_DST_ATOP = 5

    private const val ONE_HALF_LONG = 1L shl 31

    fun applyFilters(
        pixels: IntArray,
        width: Int,
        height: Int,
        filters: List<SwfFilter>,
        scale: Float,
    ): IntArray {
        if (filters.isEmpty() || width <= 0 || height <= 0) return pixels
        val s = if (scale.isFinite() && scale > 0f) scale.toDouble() else 1.0
        var current = pixels
        for (filter in filters) {
            current = applyFilter(current, width, height, filter, s)
        }
        return current
    }

    /** 滤镜在 SWF 坐标系下的外扩量（SWF 像素），语义与 JPEXS `FILTER.getDeltaX` 一致。 */
    fun deltaX(filter: SwfFilter): Double = when (filter) {
        is SwfFilter.Blur -> filter.blurX.toDouble()
        is SwfFilter.Glow -> filter.blurX.toDouble()
        is SwfFilter.DropShadow -> filter.blurX + kotlin.math.abs(filter.distance * kotlin.math.cos(filter.angle.toDouble()))
        is SwfFilter.Bevel -> filter.blurX + kotlin.math.abs(filter.distance * kotlin.math.cos(filter.angle.toDouble()))
        is SwfFilter.GradientGlow -> filter.blurX + kotlin.math.abs(filter.distance * kotlin.math.cos(filter.angle.toDouble()))
        is SwfFilter.GradientBevel -> filter.blurX + kotlin.math.abs(filter.distance * kotlin.math.cos(filter.angle.toDouble()))
        is SwfFilter.ColorMatrix -> 0.0
    }

    fun deltaY(filter: SwfFilter): Double = when (filter) {
        is SwfFilter.Blur -> filter.blurY.toDouble()
        is SwfFilter.Glow -> filter.blurY.toDouble()
        is SwfFilter.DropShadow -> filter.blurY + kotlin.math.abs(filter.distance * kotlin.math.sin(filter.angle.toDouble()))
        is SwfFilter.Bevel -> filter.blurY + kotlin.math.abs(filter.distance * kotlin.math.sin(filter.angle.toDouble()))
        is SwfFilter.GradientGlow -> filter.blurY + kotlin.math.abs(filter.distance * kotlin.math.sin(filter.angle.toDouble()))
        is SwfFilter.GradientBevel -> filter.blurY + kotlin.math.abs(filter.distance * kotlin.math.sin(filter.angle.toDouble()))
        is SwfFilter.ColorMatrix -> 0.0
    }

    private fun applyFilter(src: IntArray, w: Int, h: Int, filter: SwfFilter, s: Double): IntArray = when (filter) {
        is SwfFilter.Blur -> {
            val buf = src.copyOf()
            blur(
                buf, w, h,
                dblRoundToInt(filter.blurX.toDouble() * s),
                dblRoundToInt(filter.blurY.toDouble() * s),
                filter.passes,
            )
            buf
        }
        is SwfFilter.Glow -> dropShadow(
            src, w, h,
            blurX = dblRoundToInt(filter.blurX.toDouble() * s),
            blurY = dblRoundToInt(filter.blurY.toDouble() * s),
            angleDeg = 45f,
            distance = 0.0,
            colorArgb = filter.argb,
            inner = filter.inner,
            passes = filter.passes,
            strength = filter.strength,
            knockout = filter.knockout,
            compositeSource = true,
        )
        is SwfFilter.DropShadow -> dropShadow(
            src, w, h,
            blurX = dblRoundToInt(filter.blurX.toDouble() * s),
            blurY = dblRoundToInt(filter.blurY.toDouble() * s),
            angleDeg = degreesFloat(filter.angle),
            distance = filter.distance.toDouble() * s,
            colorArgb = filter.argb,
            inner = filter.inner,
            passes = filter.passes,
            strength = filter.strength,
            knockout = filter.knockout,
            compositeSource = filter.compositeSource,
        )
        is SwfFilter.Bevel -> {
            val colors = intArrayOf(
                filter.shadowArgb,
                filter.shadowArgb and 0x00FFFFFF,
                filter.highlightArgb and 0x00FFFFFF,
                filter.highlightArgb,
            )
            val ratios = floatArrayOf(0f, 0.49803922f, 0.5019608f, 1f)
            gradientBevel(
                src, w, h,
                colors = colors,
                ratios = ratios,
                blurX = dblRoundToInt(filter.blurX.toDouble() * s),
                blurY = dblRoundToInt(filter.blurY.toDouble() * s),
                strength = filter.strength,
                type = filterType(filter.onTop, filter.inner),
                angleDeg = degreesFloat(filter.angle),
                distance = (filter.distance.toDouble() * s).toFloat(),
                knockout = filter.knockout,
                compositeSource = filter.compositeSource,
                passes = filter.passes,
            )
        }
        is SwfFilter.GradientGlow -> gradientGlow(
            src, w, h,
            blurX = dblRoundToInt(filter.blurX.toDouble() * s),
            blurY = dblRoundToInt(filter.blurY.toDouble() * s),
            angleDeg = degreesFloat(filter.angle),
            distance = filter.distance.toDouble() * s,
            colors = filter.colors.toIntArray(),
            ratios = filter.ratios.toFloatArray(),
            type = filterType(filter.onTop, filter.inner),
            passes = filter.passes,
            strength = filter.strength,
            knockout = filter.knockout,
            compositeSource = filter.compositeSource,
        )
        is SwfFilter.GradientBevel -> gradientBevel(
            src, w, h,
            colors = filter.colors.toIntArray(),
            ratios = filter.ratios.toFloatArray(),
            blurX = dblRoundToInt(filter.blurX.toDouble() * s),
            blurY = dblRoundToInt(filter.blurY.toDouble() * s),
            strength = filter.strength,
            type = filterType(filter.onTop, filter.inner),
            angleDeg = degreesFloat(filter.angle),
            distance = (filter.distance.toDouble() * s).toFloat(),
            knockout = filter.knockout,
            compositeSource = filter.compositeSource,
            passes = filter.passes,
        )
        is SwfFilter.ColorMatrix -> applyColorMatrix(src, filter.values)
    }

    private fun filterType(onTop: Boolean, inner: Boolean): Int = when {
        onTop && !inner -> 3
        !inner -> 2
        else -> 1
    }

    /** JPEXS: `(float)(int)(angleRad * 180.0 / PI)`。 */
    private fun degreesFloat(angleRad: Float): Float =
        (angleRad.toDouble() * 180.0 / Math.PI).toInt().toFloat()

    /** JPEXS: `(int)Math.round(v)`（long → int）。 */
    private fun dblRoundToInt(v: Double): Int = Math.round(v).toInt()

    // ---- 基础像素运算（AlphaMath.c / IntArgb.h / AlphaComposite 精确语义） ----

    /** `cut(double)`：Java `Math.round` 后夹到 0..255。 */
    private fun cut(v: Double): Int {
        var r = Math.round(v).toInt()
        if (r < 0) r = 0
        if (r > 255) r = 255
        return r
    }

    /** `cut(int, int, int)`：先夹上限再夹下限。 */
    private fun cutRange(v: Int, min: Int, max: Int): Int {
        var x = v
        if (x > max) x = max
        if (x < min) x = min
        return x
    }

    // mul8 / div8 是合成阶段的每像素热点：实际只有 (a, c) 两字节输入，预生成与原公式逐位一致的 64K 查表。
    private val Mul8Table = ByteArray(65536) { idx ->
        val a = idx ushr 8
        val c = idx and 0xFF
        ((a * c + 127) / 255).toByte()
    }
    private val Div8Table = ByteArray(65536) { idx ->
        val a = idx ushr 8
        val p = idx and 0xFF
        when {
            a == 0 -> 0
            p >= a -> 255
            else -> {
                val inc = ((0xFFL shl 24) + a / 2) / a
                val v = (1L shl 23) + p * inc
                (v ushr 24).toInt()
            }
        }.toByte()
    }

    /** `MUL8(a, c) = (a * c + 127) / 255`（与 AlphaMath.c mul8table 完全一致）。 */
    private fun mul8(a: Int, c: Int): Int = Mul8Table[(a shl 8) or c].toInt() and 0xFF

    /** `DIV8(p, a)`：AlphaMath.c div8table。 */
    private fun div8(p: Int, a: Int): Int {
        if (a == 0) return 0
        if (p >= a) return 255
        return Div8Table[(a shl 8) or p].toInt() and 0xFF
    }

    /** non-premultiplied → premultiplied（`CopyIntArgbToIntArgbPre`）。 */
    private fun toPremul(argb: Int): Int {
        val a = (argb ushr 24) and 0xFF
        if (a == 0) return 0
        if (a == 0xFF) return argb
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return (a shl 24) or (mul8(a, r) shl 16) or (mul8(a, g) shl 8) or mul8(a, b)
    }

    /** premultiplied → non-premultiplied（`LoadIntArgbPreToIntArgb`）。 */
    private fun fromPremul(p: Int): Int {
        val a = (p ushr 24) and 0xFF
        if (a == 0) return 0
        if (a == 0xFF) return p
        val r = (p ushr 16) and 0xFF
        val g = (p ushr 8) and 0xFF
        val b = p and 0xFF
        return (a shl 24) or (div8(r, a) shl 16) or (div8(g, a) shl 8) or div8(b, a)
    }

    /** 与 JPEXS AlphaComposite 兼容的逐像素合成（`_fit_comp8.py` 模型）。 */
    private fun composePixel(dst: Int, src: Int, op: Int): Int {
        val sa = (src ushr 24) and 0xFF
        // 滤镜效果层里透明像素占绝大多数，这两个快速路径与原公式输出完全一致：
        // src 全透明时仅 SRC_OVER / DST_OVER / DST_OUT 保留 dst，其余操作清零；
        // src 全不透明时 SRC_OVER 直接取 src、DST_IN 保留 dst、DST_OUT 清零。
        if (sa == 0) {
            return when (op) {
                OP_SRC_OVER, OP_DST_OVER, OP_DST_OUT -> dst
                else -> 0
            }
        }
        if (sa == 255) {
            return when (op) {
                OP_SRC_OVER -> src
                OP_DST_IN -> dst
                OP_DST_OUT -> 0
                else -> composePixelSlow(dst, src, op)
            }
        }
        return composePixelSlow(dst, src, op)
    }

    private fun composePixelSlow(dst: Int, src: Int, op: Int): Int {
        val da = (dst ushr 24) and 0xFF
        val sa = (src ushr 24) and 0xFF
        val srcF: Int
        var dstF: Int
        when (op) {
            OP_SRC_OVER -> { srcF = 255; dstF = 255 - sa }
            OP_DST_OVER -> { srcF = 255 - da; dstF = 255 }
            OP_DST_IN -> { srcF = 0; dstF = sa }
            OP_DST_OUT -> { srcF = 0; dstF = 255 - sa }
            OP_DST_ATOP -> { srcF = 255 - da; dstF = sa }
            else -> { srcF = 255; dstF = 0 }
        }
        val dR = (dst ushr 16) and 0xFF
        val dG = (dst ushr 8) and 0xFF
        val dB = dst and 0xFF
        val sR = (src ushr 16) and 0xFF
        val sG = (src ushr 8) and 0xFF
        val sB = src and 0xFF
        var resA = 0
        var rR = 0
        var rG = 0
        var rB = 0
        var sf = srcF
        if (sf != 0) {
            resA = mul8(sf, sa)
            sf = resA
            if (sf != 0) {
                if (sf != 255) {
                    rR = mul8(sf, sR)
                    rG = mul8(sf, sG)
                    rB = mul8(sf, sB)
                } else {
                    rR = sR
                    rG = sG
                    rB = sB
                }
            } else {
                if (dstF == 255) return dst
                rR = 0
                rG = 0
                rB = 0
            }
        } else {
            if (dstF == 255) return dst
            resA = 0
            rR = 0
            rG = 0
            rB = 0
        }
        if (dstF != 0) {
            val dstA = mul8(dstF, da)
            dstF = dstA
            resA += dstA
            if (dstF != 0) {
                if (dstF != 255) {
                    rR += mul8(dstF, dR)
                    rG += mul8(dstF, dG)
                    rB += mul8(dstF, dB)
                } else {
                    rR += dR
                    rG += dG
                    rB += dB
                }
            }
        }
        if (resA != 0 && resA < 255) {
            rR = div8(rR, resA)
            rG = div8(rG, resA)
            rB = div8(rB, resA)
        }
        return ((resA and 0xFF) shl 24) or
            (minOf(255, rR) shl 16) or
            (minOf(255, rG) shl 8) or
            minOf(255, rB)
    }

    /** Java2D 在透明 IntArgb 图上 `fillRect(color)`（默认 SrcOver）的结果。 */
    private fun javaFill(color: Int): Int = composePixel(0, color, OP_SRC_OVER)

    /** Java2D 在透明 IntArgb 图上以 SrcOver 绘制单像素颜色（LinearGradientPaint 输出）。 */
    private fun overTransparent(src: Int): Int {
        val sa = (src ushr 24) and 0xFF
        if (sa == 0) return 0
        var r = mul8(sa, (src ushr 16) and 0xFF)
        var g = mul8(sa, (src ushr 8) and 0xFF)
        var b = mul8(sa, src and 0xFF)
        if (sa != 255) {
            r = div8(r, sa)
            g = div8(g, sa)
            b = div8(b, sa)
        }
        return (sa shl 24) or (minOf(255, r) shl 16) or (minOf(255, g) shl 8) or minOf(255, b)
    }

    // ---- 模糊 ----

    private fun blur(pixels: IntArray, w: Int, h: Int, blurX: Int, blurY: Int, passes: Int) {
        if (passes <= 0) return
        // 两个复用缓冲：中间结果在 tmp / temp 之间倒换，避免每轮重新分配整幅数组
        val tmp = IntArray(w * h)
        val temp = IntArray(w * h)
        for (i in 0 until passes) {
            boxBlurSingleIteration(pixels, tmp, temp, w, h, blurX, blurY)
        }
    }

    private fun boxBlurSingleIteration(
        pixels: IntArray,
        tmp: IntArray,
        temp: IntArray,
        w: Int,
        h: Int,
        blurXIn: Int,
        blurYIn: Int,
    ) {
        var blurX = blurXIn
        var blurY = blurYIn
        if (blurX == 0) blurX = 1
        if (blurY == 0) blurY = 1
        val limit = BOX_BLUR_LIMIT
        if (w.toLong() * h.toLong() > limit) return
        while (blurY.toLong() * blurX.toLong() * w.toLong() * h.toLong() > limit) {
            if (blurY > 1) blurY--
            if (blurX > 1) blurX--
        }
        boxBlurHorizontal(pixels, temp, w, h, blurX)
        // 垂直方向用两次转置复用水平模糊的行连续访问，避免逐列跨步扫描导致的 cache miss
        transpose(temp, tmp, w, h)
        boxBlurHorizontal(tmp, temp, h, w, blurY)
        transpose(temp, pixels, h, w)
    }

    /** 32×32 分块转置：dst[x * h + y] = src[y * w + x]，源图 w×h、目标 h×w。 */
    private fun transpose(src: IntArray, dst: IntArray, w: Int, h: Int) {
        val block = 32
        var by = 0
        while (by < h) {
            val yEnd = if (by + block < h) by + block else h
            var bx = 0
            while (bx < w) {
                val xEnd = if (bx + block < w) bx + block else w
                for (y in by until yEnd) {
                    val sRow = y * w
                    for (x in bx until xEnd) {
                        dst[x * h + y] = src[sRow + x]
                    }
                }
                bx = xEnd
            }
            by = yEnd
        }
    }

    /**
     * 水平盒式模糊：窗口 [x - param/2, x - param/2 + param)，只统计落在 [0, w) 内的像素。
     * 用滑动窗口整数累积（alpha 与 预乘 rgb = c * a），每像素 O(1)；
     * 与逐窗口重扫的浮点公式 floor(Σ(c*a/255) / cnt * 255 / divA) 数学等价。
     */
    private fun boxBlurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, paramIn: Int) {
        var param = paramIn
        if (param == 0) param = 1
        val radius = param / 2
        // 中间区域窗口完整、cnt 恒为 param：预生成 1/(cnt*divA) 表，免去每像素一次浮点除法
        val invFull = DoubleArray(256) { outA ->
            val divA = if (outA == 0) 255 else outA
            1.0 / (param.toDouble() * divA)
        }
        for (y in 0 until h) {
            val row = y * w
            var sumA = 0
            var sumRa = 0
            var sumGa = 0
            var sumBa = 0
            var left = -radius
            var right = left + param
            val initL = if (left < 0) 0 else left
            val initR = if (right > w) w else right
            var cnt = initR - initL
            for (i in initL until initR) {
                val p = src[row + i]
                val a = (p ushr 24) and 255
                if (a != 0) {
                    sumA += a
                    sumRa += ((p ushr 16) and 255) * a
                    sumGa += ((p ushr 8) and 255) * a
                    sumBa += (p and 255) * a
                }
            }
            for (x in 0 until w) {
                val outA = if (cnt == 0) 0 else sumA / cnt
                val inv = if (cnt == param) {
                    invFull[outA and 0xFF]
                } else {
                    val divA = if (outA == 0) 255 else outA
                    1.0 / (cnt * divA)
                }
                var outR = (sumRa * inv).toInt()
                var outG = (sumGa * inv).toInt()
                var outB = (sumBa * inv).toInt()
                if (outR > 255) outR = 255
                if (outG > 255) outG = 255
                if (outB > 255) outB = 255
                dst[row + x] = (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
                if (left >= 0 && left < w) {
                    val p = src[row + left]
                    val a = (p ushr 24) and 255
                    if (a != 0) {
                        sumA -= a
                        sumRa -= ((p ushr 16) and 255) * a
                        sumGa -= ((p ushr 8) and 255) * a
                        sumBa -= (p and 255) * a
                    }
                    cnt--
                }
                if (right >= 0 && right < w) {
                    val p = src[row + right]
                    val a = (p ushr 24) and 255
                    if (a != 0) {
                        sumA += a
                        sumRa += ((p ushr 16) and 255) * a
                        sumGa += ((p ushr 8) and 255) * a
                        sumBa += (p and 255) * a
                    }
                    cnt++
                }
                left++
                right++
            }
        }
    }

    // ---- 双线性平移（Java2D TransformHelper 精确模型） ----

    private fun dblToLong(v: Double): Long = (v * 4294967296.0).toLong()

    private fun moveRgb(w: Int, h: Int, src: IntArray, dx: Double, dy: Double, fill: Int): IntArray {
        val fp = javaFill(fill)
        val out = IntArray(w * h) { fp }
        val sw = w.toDouble()
        val sh = h.toDouble()
        // 零偏移是 Glow / 内部发光的常态：双线性采样正好落在像素中心，结果就是预乘/反预乘往返一次
        if (dx == 0.0 && dy == 0.0) {
            for (i in out.indices) out[i] = fromPremul(toPremul(src[i]))
            return out
        }
        // 源像素预乘一次整幅完成：原实现每个输出像素都重新转换 4 个邻点，有 4 倍冗余
        val n = w * h
        val pre = IntArray(n)
        for (i in 0 until n) pre[i] = toPremul(src[i])
        // x 方向的双线性采样坐标与权重与行无关，预计算一次；-1 表示落在源图外
        val x0s = IntArray(w)
        val x1s = IntArray(w)
        val xfs = IntArray(w)
        for (x in 0 until w) {
            val u = x + 0.5 - dx
            if (u < 0.0 || u >= sw) {
                x0s[x] = -1
                continue
            }
            val xlong = dblToLong(u)
            if ((xlong shr 32).toInt() >= w) {
                x0s[x] = -1
                continue
            }
            val xl = xlong - ONE_HALF_LONG
            val x0 = (xl shr 32).toInt()
            xfs[x] = ((xl ushr 24) and 0xFFL).toInt()
            x0s[x] = if (x0 < 0) 0 else if (x0 >= w) w - 1 else x0
            x1s[x] = if (x0 + 1 < 0) 0 else if (x0 + 1 >= w) w - 1 else x0 + 1
        }
        for (y in 0 until h) {
            val v = y + 0.5 - dy
            if (v < 0.0 || v >= sh) continue
            val ylong = dblToLong(v)
            if ((ylong shr 32).toInt() >= h) continue
            val yl = ylong - ONE_HALF_LONG
            val y0 = (yl shr 32).toInt()
            val yfactor = ((yl ushr 24) and 0xFFL).toInt()
            val y0c = if (y0 < 0) 0 else if (y0 >= h) h - 1 else y0
            val y1c = if (y0 + 1 < 0) 0 else if (y0 + 1 >= h) h - 1 else y0 + 1
            val row0 = y0c * w
            val row1 = y1c * w
            val outRow = y * w
            for (x in 0 until w) {
                val x0c = x0s[x]
                if (x0c < 0) continue
                val x1c = x1s[x]
                val xfactor = xfs[x]
                val p0 = pre[row0 + x0c]
                val p1 = pre[row0 + x1c]
                val p2 = pre[row1 + x0c]
                val p3 = pre[row1 + x1c]
                var res = 0
                for (comp in 0 until 4) {
                    val shift = 8 * comp
                    val c1 = (p0 ushr shift) and 0xFF
                    val c2 = (p1 ushr shift) and 0xFF
                    var cR = (c1 shl 8) + (c2 - c1) * xfactor
                    val c3 = (p2 ushr shift) and 0xFF
                    val c4 = (p3 ushr shift) and 0xFF
                    val c2i = (c3 shl 8) + (c4 - c3) * xfactor
                    cR = (cR shl 8) + (c2i - cR) * yfactor
                    res = res or (((cR + (1 shl 15)) shr 16) shl shift)
                }
                out[outRow + x] = fromPremul(res)
            }
        }
        return out
    }

    // ---- compose ----

    private fun compose(
        w: Int,
        h: Int,
        src: IntArray,
        effect: IntArray,
        type: Int,
        knockout: Boolean,
        compositeSource: Boolean,
    ): IntArray {
        val result = effect.copyOf()
        val op: Int
        when (type) {
            3 -> {
                if (!knockout && compositeSource) op = OP_DST_OVER else return result
            }
            1 -> {
                op = if (knockout || !compositeSource) OP_DST_IN else OP_DST_ATOP
            }
            2 -> {
                op = when {
                    knockout -> OP_DST_OUT
                    compositeSource -> OP_SRC_OVER
                    else -> return result
                }
            }
            else -> return result
        }
        for (i in result.indices) {
            result[i] = composePixel(result[i], src[i], op)
        }
        return result
    }

    private fun compositeOver(base: IntArray, src: IntArray): IntArray {
        val out = IntArray(base.size)
        for (i in out.indices) out[i] = composePixel(base[i], src[i], OP_SRC_OVER)
        return out
    }

    private fun compositeDstOut(base: IntArray, src: IntArray): IntArray {
        val out = IntArray(base.size)
        for (i in out.indices) out[i] = composePixel(base[i], src[i], OP_DST_OUT)
        return out
    }

    // ---- 投影 / 发光 ----

    private fun dropShadow(
        src: IntArray,
        w: Int,
        h: Int,
        blurX: Int,
        blurY: Int,
        angleDeg: Float,
        distance: Double,
        colorArgb: Int,
        inner: Boolean,
        passes: Int,
        strength: Float,
        knockout: Boolean,
        compositeSource: Boolean,
    ): IntArray {
        val cr = (colorArgb ushr 16) and 0xFF
        val cg = (colorArgb ushr 8) and 0xFF
        val cb = colorArgb and 0xFF
        val ca = (colorArgb ushr 24) and 0xFF
        val n = w * h
        var effect = IntArray(n)
        for (i in 0 until n) {
            val srcA = (src[i] ushr 24) and 0xFF
            val a = if (inner) 255 - srcA else srcA
            val alpha = cut(((ca * a).toFloat() / 255f).toDouble())
            effect[i] = (alpha shl 24) or (cr shl 16) or (cg shl 8) or cb
        }
        val angleRad = (angleDeg / 180f).toDouble() * Math.PI
        val dx = distance * Math.cos(angleRad)
        val dy = distance * Math.sin(angleRad)
        effect = moveRgb(w, h, effect, dx, dy, if (inner) colorArgb else 0)
        if (blurX > 0 || blurY > 0) {
            blur(effect, w, h, blurX, blurY, passes)
        }
        if (strength != 1f) {
            for (i in 0 until n) {
                var a = (effect[i] ushr 24) and 0xFF
                a = cut((a.toFloat() * strength).toDouble())
                effect[i] = (effect[i] and 0x00FFFFFF) or (a shl 24)
            }
        }
        return compose(w, h, src, effect, if (inner) 1 else 2, knockout, compositeSource)
    }

    // ---- 梯度 LUT（LinearGradientPaint 精确量化模型） ----

    /** JPEXS `convertRatiosToJavaGradient` 的单调修正部分（除以 255 已在解析阶段完成）。 */
    private fun normalizeRatios(input: FloatArray): FloatArray {
        val n = input.size
        val f = input.copyOf()
        val eps = 1.0E-6f
        for (i in 1 until n) {
            if (f[i] <= f[i - 1]) {
                val nv = f[i - 1] + eps
                if (nv <= 1f) {
                    f[i] = nv
                } else {
                    var j = i - 1
                    while (j >= 0 && f[j] >= 1f - (i - j).toFloat() * eps) j--
                    if (j < 0) {
                        for (k in 0..i) f[k] = 1f - (i - k).toFloat() * eps
                    } else {
                        for (k in j + 1..i) f[k] = f[k - 1] + eps
                    }
                }
            }
        }
        return f
    }

    private fun interpolateGradient(rgb1: Int, rgb2: Int, n: Int): IntArray {
        if (n <= 0) return IntArray(0)
        val out = IntArray(n)
        val step = 1.0f / n.toFloat()
        val a1 = (rgb1 ushr 24) and 0xFF
        val r1 = (rgb1 ushr 16) and 0xFF
        val g1 = (rgb1 ushr 8) and 0xFF
        val b1 = rgb1 and 0xFF
        val da = ((rgb2 ushr 24) and 0xFF) - a1
        val dr = ((rgb2 ushr 16) and 0xFF) - r1
        val dg = ((rgb2 ushr 8) and 0xFF) - g1
        val db = (rgb2 and 0xFF) - b1
        for (i in 0 until n) {
            val af = a1.toFloat() + (i * da).toFloat() * step
            val rf = r1.toFloat() + (i * dr).toFloat() * step
            val gf = g1.toFloat() + (i * dg).toFloat() * step
            val bf = b1.toFloat() + (i * db).toFloat() * step
            val a = (af.toDouble() + 0.5).toInt()
            val r = (rf.toDouble() + 0.5).toInt()
            val g = (gf.toDouble() + 0.5).toInt()
            val b = (bf.toDouble() + 0.5).toInt()
            out[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
        }
        return out
    }

    private fun buildGradientLut(w: Int, colors: IntArray, rawRatios: FloatArray): IntArray {
        val count = colors.size
        if (count == 0) return IntArray(w)
        if (count == 1 || rawRatios.size < 2) {
            val c = overTransparent(if (count == 1) colors[0] else 0)
            return IntArray(w) { c }
        }
        if (count == 2) {
            // JDK 17+ 的 LinearGradientPaint 在 2 色标 SRGB 下改用 GradientPaintContext：
            // interp[i] = trunc(c1 + (c2 - c1) * (i / 256f))（i=0..256），坐标按双精度逐像素累加 1/(w-1)
            val c1 = colors[0]
            val c2 = colors[1]
            val a1 = (c1 ushr 24) and 0xFF
            val r1 = (c1 ushr 16) and 0xFF
            val g1 = (c1 ushr 8) and 0xFF
            val b1 = c1 and 0xFF
            val da = ((c2 ushr 24) and 0xFF) - a1
            val dr = ((c2 ushr 16) and 0xFF) - r1
            val dg = ((c2 ushr 8) and 0xFF) - g1
            val db = (c2 and 0xFF) - b1
            val interp = IntArray(257)
            for (i in 0..256) {
                val frac = i.toFloat() / 256f
                val a = (a1.toFloat() + da.toFloat() * frac).toInt()
                val r = (r1.toFloat() + dr.toFloat() * frac).toInt()
                val g = (g1.toFloat() + dg.toFloat() * frac).toInt()
                val b = (b1.toFloat() + db.toFloat() * frac).toInt()
                interp[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
            val out = IntArray(w)
            val step = 1.0 / (w - 1).toDouble()
            var g = 0.0
            for (x in 0 until w) {
                val col = when {
                    g <= 0.0 -> interp[0]
                    g < 1.0 -> interp[(g * 256.0).toInt()]
                    else -> interp[256]
                }
                out[x] = overTransparent(col)
                g += step
            }
            return out
        }
        val fr = normalizeRatios(rawRatios)
        val intervals = FloatArray(count - 1) { fr[it + 1] - fr[it] }
        var imin = 1f
        for (iv in intervals) if (iv < imin) imin = iv
        if (imin <= 0f) {
            val c = overTransparent(colors[0])
            return IntArray(w) { c }
        }
        var est = 0
        for (iv in intervals) {
            est += (iv / imin * 256f).toInt()
        }
        // 采样模型：水平 N 像素，LinearGradientPaint 的 dgdX = 1/(N-1)
        val out = IntArray(w)
        val dx = (w - 1).toFloat()
        val dSq = dx * dx
        val dgdX = dx / dSq
        if (est > 5000) {
            val gradients = Array(intervals.size) { i -> interpolateGradient(colors[i], colors[i + 1], 256) }
            var g = 0f
            for (x in 0 until w) {
                var p = g
                if (p > 1f) p = 1f else if (p < 0f) p = 0f
                var idx = -1
                for (i in intervals.indices) {
                    if (p < fr[i + 1]) { idx = i; break }
                }
                val col: Int = if (idx < 0) {
                    gradients[gradients.size - 1][255]
                } else {
                    val delta = p - fr[idx]
                    var gi = (delta / intervals[idx] * 255f).toInt()
                    if (gi < 0) gi = 0
                    if (gi > 255) gi = 255
                    gradients[idx][gi]
                }
                out[x] = overTransparent(col)
                g += dgdX
            }
            return out
        }
        var total = 0
        val parts = arrayOfNulls<IntArray>(intervals.size)
        for (i in intervals.indices) {
            val ng = (intervals[i] / imin * 255f).toInt()
            if (ng > 0) {
                parts[i] = interpolateGradient(colors[i], colors[i + 1], ng)
                total += ng
            }
        }
        val gradient = IntArray(total + 1)
        var pos = 0
        for (part in parts) {
            if (part != null) {
                System.arraycopy(part, 0, gradient, pos, part.size)
                pos += part.size
            }
        }
        gradient[pos] = colors[count - 1]
        val fastSize = gradient.size - 1
        var g = 0f
        for (x in 0 until w) {
            var p = g
            if (p > 1f) p = 1f else if (p < 0f) p = 0f
            var idx = (p * fastSize.toFloat()).toInt()
            if (idx >= gradient.size) idx = gradient.size - 1
            if (idx < 0) idx = 0
            out[x] = overTransparent(gradient[idx])
            g += dgdX
        }
        return out
    }

    // ---- 梯度发光 / 斜角 ----

    private fun gradientGlow(
        src: IntArray,
        w: Int,
        h: Int,
        blurX: Int,
        blurY: Int,
        angleDeg: Float,
        distance: Double,
        colors: IntArray,
        ratios: FloatArray,
        type: Int,
        passes: Int,
        strength: Float,
        knockout: Boolean,
        compositeSource: Boolean,
    ): IntArray {
        val lut = buildGradientLut(256, colors, ratios)
        val n = w * h
        val angleRad = (angleDeg / 180f).toDouble() * Math.PI
        val dx = distance * Math.cos(angleRad)
        val dy = distance * Math.sin(angleRad)
        var effect = IntArray(n)
        for (i in 0 until n) {
            val sa = (src[i] ushr 24) and 0xFF
            val a = cut((sa.toFloat() * strength).toDouble())
            effect[i] = a shl 24
        }
        effect = moveRgb(w, h, effect, dx, dy, 0)
        blur(effect, w, h, blurX, blurY, passes)
        for (i in 0 until n) {
            val a = (effect[i] ushr 24) and 0xFF
            effect[i] = lut[a]
        }
        return compose(w, h, src, effect, type, knockout, compositeSource)
    }

    private fun gradientBevel(
        src: IntArray,
        w: Int,
        h: Int,
        colors: IntArray,
        ratios: FloatArray,
        blurX: Int,
        blurY: Int,
        strength: Float,
        type: Int,
        angleDeg: Float,
        distance: Float,
        knockout: Boolean,
        compositeSource: Boolean,
        passes: Int,
    ): IntArray {
        val n = w * h
        val lut = buildGradientLut(512, colors, ratios)
        val inRed = dropShadow(
            src, w, h, 0, 0, angleDeg, distance.toDouble(), 0xFFFF0000.toInt(),
            inner = true, passes = passes, strength = strength, knockout = true, compositeSource = true,
        )
        val inBlue = dropShadow(
            src, w, h, 0, 0, angleDeg + 180f, distance.toDouble(), 0xFF0000FF.toInt(),
            inner = true, passes = passes, strength = strength, knockout = true, compositeSource = true,
        )
        val img25 = compositeDstOut(inRed, inBlue)
        val img26 = compositeDstOut(inBlue, inRed)
        val outRed = dropShadow(
            src, w, h, 0, 0, angleDeg + 180f, distance.toDouble(), 0xFFFF0000.toInt(),
            inner = false, passes = passes, strength = strength, knockout = true, compositeSource = true,
        )
        val outBlue = dropShadow(
            src, w, h, 0, 0, angleDeg, distance.toDouble(), 0xFF0000FF.toInt(),
            inner = false, passes = passes, strength = strength, knockout = true, compositeSource = true,
        )
        val img33 = compositeDstOut(outRed, outBlue)
        val img34 = compositeDstOut(outBlue, outRed)
        val redCombined = compositeOver(img25, img33)
        val blueCombined = compositeOver(img26, img34)
        val black = IntArray(n) { 0xFF000000.toInt() }
        val base = compositeOver(black, blueCombined)
        val buf = compositeOver(base, redCombined)
        blur(buf, w, h, blurX, blurY, passes)
        for (i in 0 until n) {
            val light = (((buf[i] ushr 16) and 255).toFloat() * strength).toInt()
            val dark = ((buf[i] and 255).toFloat() * strength).toInt()
            val v = cutRange(light - dark, -255, 255)
            buf[i] = lut[255 + v]
        }
        return compose(w, h, src, buf, type, knockout, compositeSource)
    }

    // ---- 色彩矩阵 ----

    private fun applyColorMatrix(src: IntArray, m: List<Float>): IntArray {
        if (m.size < 20) return src
        val out = IntArray(src.size)
        for (i in src.indices) {
            val p = src[i]
            val a = ((p ushr 24) and 255).toFloat()
            val r = ((p ushr 16) and 255).toFloat()
            val g = ((p ushr 8) and 255).toFloat()
            val b = (p and 255).toFloat()
            val nr = cut((m[0] * r + m[1] * g + m[2] * b + m[3] * a + m[4]).toDouble())
            val ng = cut((m[5] * r + m[6] * g + m[7] * b + m[8] * a + m[9]).toDouble())
            val nb = cut((m[10] * r + m[11] * g + m[12] * b + m[13] * a + m[14]).toDouble())
            val na = cut((m[15] * r + m[16] * g + m[17] * b + m[18] * a + m[19]).toDouble())
            out[i] = (na shl 24) or (nr shl 16) or (ng shl 8) or nb
        }
        return out
    }
}
