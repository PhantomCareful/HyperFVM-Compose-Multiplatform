package com.careful.hyperfvm.compose.data.cardanim

/** SWF 结构不合法或超出当前支持范围时抛出。 */
internal class SwfFormatException(message: String) : Exception(message)

/** SWF RECT，单位 twips（1 像素 = 20 twips）。 */
internal data class SwfRect(
    val xMin: Float,
    val xMax: Float,
    val yMin: Float,
    val yMax: Float,
) {
    val width: Float get() = xMax - xMin
    val height: Float get() = yMax - yMin
}

/**
 * SWF 仿射矩阵：`x' = a * x + b * y + tx`，`y' = c * x + d * y + ty`。
 *
 * scale / skew 已从 16.16 定点归一，平移保持 twips。
 */
internal data class SwfMatrix(
    val a: Float = 1f,
    val b: Float = 0f,
    val c: Float = 0f,
    val d: Float = 1f,
    val tx: Float = 0f,
    val ty: Float = 0f,
) {
    /** 先应用 [local]，再应用当前矩阵。 */
    fun concat(local: SwfMatrix): SwfMatrix = SwfMatrix(
        a = a * local.a + b * local.c,
        b = a * local.b + b * local.d,
        c = c * local.a + d * local.c,
        d = c * local.b + d * local.d,
        tx = a * local.tx + b * local.ty + tx,
        ty = c * local.tx + d * local.ty + ty,
    )

    val isIdentity: Boolean
        get() = a == 1f && b == 0f && c == 0f && d == 1f && tx == 0f && ty == 0f

    companion object {
        val Identity = SwfMatrix()
    }
}

/** SWF CXFORMWITHALPHA：输出 = mul * 输入 + add，mul 归一为 1.0，add 归一为 0..1。 */
internal data class SwfColorTransform(
    val mulR: Float = 1f,
    val mulG: Float = 1f,
    val mulB: Float = 1f,
    val mulA: Float = 1f,
    val addR: Float = 0f,
    val addG: Float = 0f,
    val addB: Float = 0f,
    val addA: Float = 0f,
) {
    /** 子节点变换在外、父节点变换在内：父(子(c)) = 父mul * 子mul * c + 父mul * 子add + 父add。 */
    fun concat(local: SwfColorTransform): SwfColorTransform = SwfColorTransform(
        mulR = mulR * local.mulR,
        mulG = mulG * local.mulG,
        mulB = mulB * local.mulB,
        mulA = mulA * local.mulA,
        addR = mulR * local.addR + addR,
        addG = mulG * local.addG + addG,
        addB = mulB * local.addB + addB,
        addA = mulA * local.addA + addA,
    )

    val isIdentity: Boolean
        get() = mulR == 1f && mulG == 1f && mulB == 1f && mulA == 1f &&
            addR == 0f && addG == 0f && addB == 0f && addA == 0f

    companion object {
        val Identity = SwfColorTransform()
    }
}

internal data class SwfGradientStop(val ratio: Float, val argb: Int)

internal sealed interface SwfFill {
    /** 非预乘 ARGB。 */
    data class Solid(val argb: Int) : SwfFill

    data class Gradient(
        val linear: Boolean,
        val focal: Boolean,
        /** 0 = pad, 1 = reflect, 2 = repeat。 */
        val spread: Int,
        /** 渐变空间（±16384）→ 形状 twips 坐标的矩阵。 */
        val matrix: SwfMatrix,
        val stops: List<SwfGradientStop>,
        /** 仅 focal 渐变有效，取值 -1..1。 */
        val focalPoint: Float = 0f,
    ) : SwfFill

    data class Bitmap(
        val bitmapId: Int,
        /** 图片像素空间 → 形状 twips 坐标的矩阵。 */
        val matrix: SwfMatrix,
        val repeat: Boolean,
        val smoothed: Boolean,
    ) : SwfFill
}

internal data class SwfLineStyle(
    /** 线宽，twips。 */
    val width: Float,
    val fill: SwfFill,
    /** 0 = round, 1 = butt, 2 = square。 */
    val startCap: Int = 0,
    val endCap: Int = 0,
    /** 0 = round, 1 = bevel, 2 = miter。 */
    val join: Int = 0,
    val miterLimit: Float = 1f,
)

/** 一条轮廓边：从 (startX, startY) 出发的直线或二次贝塞尔曲线。 */
internal sealed interface SwfSegment {
    data class Line(val x: Float, val y: Float) : SwfSegment
    data class Quad(val cx: Float, val cy: Float, val ax: Float, val ay: Float) : SwfSegment
}

internal val SwfSegment.endX: Float
    get() = when (this) {
        is SwfSegment.Line -> x
        is SwfSegment.Quad -> ax
    }

internal val SwfSegment.endY: Float
    get() = when (this) {
        is SwfSegment.Line -> y
        is SwfSegment.Quad -> ay
    }

/**
 * 形状的一条边。
 *
 * fill0 / fill1 / line 为 1-based 累计下标（0 表示不引用），分别对应该形状的
 * fills、lines 列表下标减一；StateNewStyles 追加的风格也在同一累计列表中。
 */
internal data class SwfShapeEdge(
    val startX: Float,
    val startY: Float,
    val segment: SwfSegment,
    val fill0: Int,
    val fill1: Int,
    val line: Int,
)

internal class SwfShapeCharacter(
    val id: Int,
    val bounds: SwfRect,
    val evenOdd: Boolean,
    val fills: List<SwfFill>,
    val lines: List<SwfLineStyle>,
    val edges: List<SwfShapeEdge>,
)

internal data class SwfMorphFill(val start: SwfFill, val end: SwfFill)

internal data class SwfMorphLine(
    val startWidth: Float,
    val endWidth: Float,
    val startFill: SwfFill,
    val endFill: SwfFill,
    val startCap: Int = 0,
    val endCap: Int = 0,
    val join: Int = 0,
    val miterLimit: Float = 1f,
)

/**
 * 变形形状的一条边：起点与曲线在起始/结束形态下各存一份，按 ratio 线性插值。
 */
internal data class SwfMorphEdge(
    val startX: Float,
    val startY: Float,
    val startSegment: SwfSegment,
    val endX: Float,
    val endY: Float,
    val endSegment: SwfSegment,
    val fill0: Int,
    val fill1: Int,
    val line: Int,
)

internal class SwfMorphCharacter(
    val id: Int,
    val startBounds: SwfRect,
    val endBounds: SwfRect,
    val evenOdd: Boolean,
    val fills: List<SwfMorphFill>,
    val lines: List<SwfMorphLine>,
    /** 起止边结构不匹配时为 null，此时绘制 [fallbackShape]。 */
    val edges: List<SwfMorphEdge>?,
    val fallbackShape: SwfShapeCharacter,
)

/** SWF 精灵滤镜（PlaceObject3 的 FilterList）；模糊等长度单位均为 SWF 像素。 */
internal sealed interface SwfFilter {
    data class DropShadow(
        val argb: Int,
        val blurX: Float,
        val blurY: Float,
        val angle: Float,
        val distance: Float,
        val strength: Float,
        val inner: Boolean,
        val knockout: Boolean,
        val compositeSource: Boolean,
        val passes: Int,
    ) : SwfFilter

    data class Blur(
        val blurX: Float,
        val blurY: Float,
        val passes: Int,
    ) : SwfFilter

    data class Glow(
        val argb: Int,
        val blurX: Float,
        val blurY: Float,
        val strength: Float,
        val inner: Boolean,
        val knockout: Boolean,
        val compositeSource: Boolean,
        val passes: Int,
    ) : SwfFilter

    data class Bevel(
        val shadowArgb: Int,
        val highlightArgb: Int,
        val blurX: Float,
        val blurY: Float,
        val angle: Float,
        val distance: Float,
        val strength: Float,
        val inner: Boolean,
        val knockout: Boolean,
        val compositeSource: Boolean,
        val onTop: Boolean,
        val passes: Int,
    ) : SwfFilter

    data class GradientGlow(
        val colors: List<Int>,
        val ratios: List<Float>,
        val blurX: Float,
        val blurY: Float,
        val angle: Float,
        val distance: Float,
        val strength: Float,
        val inner: Boolean,
        val knockout: Boolean,
        val compositeSource: Boolean,
        val onTop: Boolean,
        val passes: Int,
    ) : SwfFilter

    data class GradientBevel(
        val colors: List<Int>,
        val ratios: List<Float>,
        val blurX: Float,
        val blurY: Float,
        val angle: Float,
        val distance: Float,
        val strength: Float,
        val inner: Boolean,
        val knockout: Boolean,
        val compositeSource: Boolean,
        val onTop: Boolean,
        val passes: Int,
    ) : SwfFilter

    /** 20 个 float，按 4 行 × 5 列排列（R/G/B/A 各一行，行内依次为 RGBA 系数与 0..255 级别的偏移）。 */
    data class ColorMatrix(val values: List<Float>) : SwfFilter
}

/** 精灵时间轴里的一条操作。 */
internal sealed interface SwfTimelineOp

internal data class SwfPlaceOp(
    val depth: Int,
    val move: Boolean,
    val charId: Int?,
    val matrix: SwfMatrix?,
    val colorTransform: SwfColorTransform?,
    /** 0..1，仅对变形形状有意义。 */
    val ratio: Float?,
    val clipDepth: Int?,
    /** 仅 PlaceObject3：本次指定的滤镜列表；null 表示未指定（move 时沿用旧值）。 */
    val filters: List<SwfFilter>? = null,
    /** 仅 PlaceObject3：混合模式（0/1 Normal，8 Add 等）；null 表示未指定。 */
    val blendMode: Int? = null,
) : SwfTimelineOp

internal data class SwfRemoveOp(val depth: Int) : SwfTimelineOp

internal class SwfSprite(
    val id: Int,
    /** 每帧对应的操作序列，下标即帧号。 */
    val frames: List<List<SwfTimelineOp>>,
    /** 帧标签（tag 43）：(起始帧下标, 标签名)，按标签在时间轴出现的顺序排列。 */
    val labels: List<Pair<Int, String>> = emptyList(),
)

/** 某帧某个深度上生效的放置节点（时间轴解析后的显示列表项）。 */
internal data class SwfDisplayNode(
    val charId: Int,
    val depth: Int,
    val matrix: SwfMatrix,
    val colorTransform: SwfColorTransform,
    val ratio: Float,
    val clipDepth: Int,
    /** 该实例当前时间轴的起始帧（所在精灵的本地帧号）。 */
    val startFrame: Int,
    val filters: List<SwfFilter> = emptyList(),
    val blendMode: Int = 0,
)

internal class SwfBitmapDef(
    val id: Int,
    /** 6 = DefineBits，21 = DefineBitsJPEG2，35 = DefineBitsJPEG3，36 = DefineBitsLossless2。 */
    val code: Int,
    val payload: ByteArray,
)

internal class SwfMovie(
    val frameRate: Float,
    val rootCharId: Int,
    val sprites: Map<Int, SwfSprite>,
    val shapes: Map<Int, SwfShapeCharacter>,
    val morphs: Map<Int, SwfMorphCharacter>,
    val bitmaps: Map<Int, SwfBitmapDef>,
    /** DefineJPEGTables（tag 8）的 JPEG 表数据；供 DefineBits / DefineBitsJPEG2 拼接。 */
    val jpegTables: ByteArray? = null,
    /** 解析时是否把独立的 `ReplaceEffectMovie` 效果精灵合成进了根（供渲染修复位判定）。 */
    val effectMovieComposed: Boolean = false,
    /** 解析时是否把独立的 `BacksideMovie` 背层精灵合成进了根（供渲染修复位判定）。 */
    val backsideMovieComposed: Boolean = false,
    /** 解析时是否去掉了与主体无法对齐的背层精灵（供渲染修复位判定）。 */
    val backsideDropped: Boolean = false,
) {
    val root: SwfSprite? get() = sprites[rootCharId]

    val frameCount: Int get() = root?.frames?.size?.takeIf { it > 0 } ?: 1
}
