package com.careful.hyperfvm.compose.data.cardanim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import com.careful.hyperfvm.compose.platform.createDataImageDecoder
import java.io.ByteArrayOutputStream
import java.util.IdentityHashMap
import java.util.TreeMap
import java.util.zip.Inflater
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * 把解析后的 [SwfMovie] 用 Compose 通用图形 API 离屏渲染成像素。
 *
 * 渲染以根精灵为坐标系原点，忽略 SWF 主时间轴（主时间轴里还会放子弹等其它内容）。
 * 每次 [renderFrameInto] 都是纯内存操作，可在任意后台线程调用；实例内部带缓存，
 * 不保证线程安全，每个渲染线程单独创建一个实例即可。
 */
internal class SwfMovieRenderer(private val movie: SwfMovie) {

    val frameCount: Int = movie.frameCount
    val frameRate: Float = movie.frameRate

    private val decoder = createDataImageDecoder()

    /** 位图角色缓存；null 表示缺失或解码失败（占位 id 65535 也落在这里）。 */
    private val bitmaps = HashMap<Int, ImageBitmap?>()

    private val preparedShapes = HashMap<Int, PreparedShape>()
    private val spriteSnapshots = HashMap<Int, List<List<SwfDisplayNode>>>()
    private val colorFilters = HashMap<SwfColorTransform, ColorFilter>()
    private val brushCache = IdentityHashMap<SwfFill, ShaderBrush>()

    /** 当前帧画布尺寸，供滤镜图层裁剪使用。 */
    private var frameWidth = 0
    private var frameHeight = 0

    /** 当前帧全局导出缩放（设备像素 / SWF 像素），滤镜半径与偏移按它换算成设备像素。 */
    private var filterScale = 1f

    /**
     * 渲染一帧到调用方提供的离屏位图与像素数组，结果写入 [pixels]（non-premultiplied ARGB）。
     * 连续渲染多帧时可复用同一组 [bitmap] / [pixels] 以免反复分配整幅画布；每帧开始会先清空 [bitmap]。
     */
    fun renderFrameInto(
        frameIndex: Int,
        width: Int,
        height: Int,
        baseMatrix: SwfMatrix,
        bitmap: ImageBitmap,
        pixels: IntArray,
    ) {
        require(width > 0 && height > 0)
        require(bitmap.width == width && bitmap.height == height)
        require(pixels.size >= width * height)
        frameWidth = width
        frameHeight = height
        filterScale = 20f * sqrt(abs(baseMatrix.a * baseMatrix.d - baseMatrix.b * baseMatrix.c))
        val canvas = Canvas(bitmap)
        val clearPaint = Paint()
        clearPaint.blendMode = BlendMode.Clear
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), clearPaint)
        drawScene(canvas, frameIndex, baseMatrix)
        bitmap.readPixels(pixels)
    }

    /**
     * 可见形状在根坐标系（未应用基础矩阵）下的包围盒，单位 twips。
     *
     * 默认统计全部帧；给定 [firstFrame] / [endFrameExclusive] 时只统计该帧区间（含首不含尾，
     * 帧号是根精灵时间轴的绝对帧下标），用于把多段长动画按标签区间切片时只按本段取画布。
     * 用于估算离屏画布尺寸；包含描边扩展与外层变换，偏保守。
     */
    fun computeSceneBounds(firstFrame: Int = 0, endFrameExclusive: Int = Int.MAX_VALUE): SwfRect? {
        val root = movie.root ?: return null
        val frames = snapshotsFor(root)
        if (frames.isEmpty()) return null
        val start = firstFrame.coerceIn(0, frames.size)
        val end = endFrameExclusive.coerceIn(start, frames.size)
        if (end <= start) return null
        val acc = BoundsAccumulator()
        for (frame in start until end) accumulateFrameBounds(frames[frame], frame, acc)
        return acc.result()
    }

    /** 单帧的可见形状包围盒（根坐标系，twips）；与 [computeSceneBounds] 口径一致。 */
    fun computeFrameBounds(frameIndex: Int): SwfRect? {
        val root = movie.root ?: return null
        val frames = snapshotsFor(root)
        if (frames.isEmpty()) return null
        val idx = floorMod(frameIndex, frames.size)
        val acc = BoundsAccumulator()
        accumulateFrameBounds(frames[idx], idx, acc)
        return acc.result()
    }

    private class BoundsAccumulator {
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY

        fun includeRect(rect: SwfRect, matrix: SwfMatrix, pad: Float) {
            val xs = floatArrayOf(rect.xMin, rect.xMax, rect.xMin, rect.xMax)
            val ys = floatArrayOf(rect.yMin, rect.yMin, rect.yMax, rect.yMax)
            for (i in 0 until 4) {
                val x = matrix.a * xs[i] + matrix.b * ys[i] + matrix.tx
                val y = matrix.c * xs[i] + matrix.d * ys[i] + matrix.ty
                if (x - pad < minX) minX = x - pad
                if (x + pad > maxX) maxX = x + pad
                if (y - pad < minY) minY = y - pad
                if (y + pad > maxY) maxY = y + pad
            }
        }

        fun result(): SwfRect? = if (minX > maxX || minY > maxY) null else SwfRect(minX, maxX, minY, maxY)
    }

    private fun accumulateFrameBounds(nodes: List<SwfDisplayNode>, frameIndex: Int, acc: BoundsAccumulator) {
        fun visit(node: SwfDisplayNode, spriteFrame: Int, parentMatrix: SwfMatrix, depth: Int, inheritedPad: Float) {
            if (depth > 16) return
            val matrix = parentMatrix.concat(node.matrix)
            val filterPad = inheritedPad + filterPaddingTwips(node.filters, matrix)
            val shape = movie.shapes[node.charId]
            if (shape != null) {
                val linePad = maxLineWidth(shape.lines) * matrixScale(matrix)
                acc.includeRect(shape.bounds, matrix, filterPad + linePad)
                return
            }
            val morph = movie.morphs[node.charId]
            if (morph != null) {
                val linePad = morph.lines.maxOfOrNull { maxOf(it.startWidth, it.endWidth) } ?: 0f
                val scaledPad = linePad * matrixScale(matrix)
                acc.includeRect(morph.startBounds, matrix, filterPad + scaledPad)
                acc.includeRect(morph.endBounds, matrix, filterPad + scaledPad)
                return
            }
            val sprite = movie.sprites[node.charId] ?: return
            val snapshots = snapshotsFor(sprite)
            if (snapshots.isEmpty()) return
            val local = floorMod(spriteFrame - node.startFrame, snapshots.size)
            for (child in snapshots[local]) visit(child, local, matrix, depth + 1, filterPad)
        }
        for (node in nodes) visit(node, frameIndex, SwfMatrix.Identity, 0, 0f)
    }

    /** 滤镜在根坐标系下的外扩半径（twips）：模糊/偏移单位是 SWF 像素，乘 20 与当前矩阵缩放换算。 */
    private fun filterPaddingTwips(filters: List<SwfFilter>, matrix: SwfMatrix): Float {
        if (filters.isEmpty()) return 0f
        var maxSwfPx = 0f
        for (f in filters) maxSwfPx = maxOf(maxSwfPx, filterRadiusSwfPx(f))
        if (maxSwfPx <= 0f) return 0f
        val linearScale = sqrt(abs(matrix.a * matrix.d - matrix.b * matrix.c))
        return maxSwfPx * 20f * linearScale
    }

    /** 单个滤镜的外扩半径（SWF 像素）：sigma = blur / 2，取 3σ 截断再加偏移距离。 */
    private fun filterRadiusSwfPx(filter: SwfFilter): Float = when (filter) {
        is SwfFilter.Blur -> maxOf(filter.blurX, filter.blurY) * 1.5f + 1f
        is SwfFilter.Glow -> maxOf(filter.blurX, filter.blurY) * 1.5f + 1f
        is SwfFilter.DropShadow -> abs(filter.distance) + maxOf(filter.blurX, filter.blurY) * 1.5f + 1f
        is SwfFilter.Bevel -> abs(filter.distance) + maxOf(filter.blurX, filter.blurY) * 1.5f + 1f
        is SwfFilter.GradientGlow -> abs(filter.distance) + maxOf(filter.blurX, filter.blurY) * 1.5f + 1f
        is SwfFilter.GradientBevel -> abs(filter.distance) + maxOf(filter.blurX, filter.blurY) * 1.5f + 1f
        is SwfFilter.ColorMatrix -> 0f
    }

    // ---- 场景图 ----

    private fun drawScene(canvas: Canvas, frameIndex: Int, baseMatrix: SwfMatrix) {
        val root = movie.root ?: return
        val frames = snapshotsFor(root)
        if (frames.isEmpty()) return
        val idx = floorMod(frameIndex, frames.size)
        drawDisplayList(canvas, frames[idx], idx, baseMatrix, SwfColorTransform.Identity)
    }

    private fun snapshotsFor(sprite: SwfSprite): List<List<SwfDisplayNode>> =
        spriteSnapshots.getOrPut(sprite.id) { buildSnapshots(sprite) }

    private fun buildSnapshots(sprite: SwfSprite): List<List<SwfDisplayNode>> {
        val nodes = TreeMap<Int, SwfDisplayNode>()
        val frames = ArrayList<List<SwfDisplayNode>>(sprite.frames.size)
        for ((frameIndex, ops) in sprite.frames.withIndex()) {
            for (op in ops) {
                when (op) {
                    is SwfPlaceOp -> {
                        val old = nodes[op.depth]
                        if (op.move && old != null) {
                            val charId = op.charId ?: old.charId
                            val restarted = op.charId != null && op.charId != old.charId
                            nodes[op.depth] = SwfDisplayNode(
                                charId = charId,
                                depth = op.depth,
                                matrix = op.matrix ?: old.matrix,
                                colorTransform = op.colorTransform ?: old.colorTransform,
                                ratio = op.ratio ?: old.ratio,
                                clipDepth = op.clipDepth ?: old.clipDepth,
                                startFrame = if (restarted) frameIndex else old.startFrame,
                                filters = op.filters ?: old.filters,
                                blendMode = op.blendMode ?: old.blendMode,
                            )
                        } else {
                            val charId = op.charId
                            if (charId != null) {
                                nodes[op.depth] = SwfDisplayNode(
                                    charId = charId,
                                    depth = op.depth,
                                    matrix = op.matrix ?: SwfMatrix.Identity,
                                    colorTransform = op.colorTransform ?: SwfColorTransform.Identity,
                                    ratio = op.ratio ?: 0f,
                                    clipDepth = op.clipDepth ?: 0,
                                    startFrame = frameIndex,
                                    filters = op.filters ?: emptyList(),
                                    blendMode = op.blendMode ?: 0,
                                )
                            }
                        }
                    }
                    is SwfRemoveOp -> nodes.remove(op.depth)
                }
            }
            frames.add(nodes.values.toList())
        }
        return frames
    }

    private fun drawDisplayList(
        canvas: Canvas,
        nodes: List<SwfDisplayNode>,
        spriteFrame: Int,
        parentMatrix: SwfMatrix,
        parentCxform: SwfColorTransform,
    ) {
        val clipDepths = ArrayList<Int>()
        for (node in nodes) {
            while (clipDepths.isNotEmpty() && node.depth > clipDepths[clipDepths.size - 1]) {
                canvas.restore()
                clipDepths.removeAt(clipDepths.size - 1)
            }
            if (node.charId == 0) continue
            val matrix = parentMatrix.concat(node.matrix)
            if (node.clipDepth > 0) {
                val mask = buildRasterMaskPath(node, spriteFrame, matrix, parentCxform)
                canvas.save()
                if (mask != null) {
                    canvas.clipPath(mask, ClipOp.Intersect)
                } else {
                    canvas.clipRect(Rect(0f, 0f, 0f, 0f))
                }
                clipDepths.add(node.clipDepth)
            } else {
                drawNode(canvas, node, spriteFrame, matrix, parentCxform, 0)
            }
        }
        while (clipDepths.isNotEmpty()) {
            canvas.restore()
            clipDepths.removeAt(clipDepths.size - 1)
        }
    }

    private fun drawNode(
        canvas: Canvas,
        node: SwfDisplayNode,
        spriteFrame: Int,
        matrix: SwfMatrix,
        cxform: SwfColorTransform,
        depth: Int,
    ) {
        if (depth > 16) return
        val hasFilters = node.filters.isNotEmpty()
        val blend = blendModeFor(node.blendMode)
        val ownCxform = node.colorTransform
        if (!hasFilters && blend == BlendMode.SrcOver) {
            drawNodeCore(canvas, node, spriteFrame, matrix, cxform.concat(ownCxform), depth)
            return
        }
        drawNodeLayer(canvas, node, spriteFrame, matrix, cxform, ownCxform, depth, blend, hasFilters)
    }

    private fun drawNodeCore(
        canvas: Canvas,
        node: SwfDisplayNode,
        spriteFrame: Int,
        matrix: SwfMatrix,
        cxform: SwfColorTransform,
        depth: Int,
    ) {
        val shape = movie.shapes[node.charId]
        if (shape != null) {
            drawPrepared(canvas, prepareShape(shape), matrix, cxform)
            return
        }
        val morph = movie.morphs[node.charId]
        if (morph != null) {
            drawMorph(canvas, morph, matrix, cxform, node.ratio)
            return
        }
        val sprite = movie.sprites[node.charId] ?: return
        val frames = snapshotsFor(sprite)
        if (frames.isEmpty()) return
        val local = floorMod(spriteFrame - node.startFrame, frames.size)
        drawDisplayList(canvas, frames[local], local, matrix, cxform)
    }

    /** 带滤镜或非 Normal 混合模式的节点：先画到按包围盒裁剪的离屏图层，再处理像素并混合回主画布。 */
    private fun drawNodeLayer(
        canvas: Canvas,
        node: SwfDisplayNode,
        spriteFrame: Int,
        matrix: SwfMatrix,
        parentCxform: SwfColorTransform,
        ownCxform: SwfColorTransform,
        depth: Int,
        blend: BlendMode,
        hasFilters: Boolean,
    ) {
        val linearScale = sqrt(abs(matrix.a * matrix.d - matrix.b * matrix.c))
        if (linearScale <= 0f) return
        val acc = BoundsAccumulator()
        accumulateNodeDeviceBounds(node, spriteFrame, matrix, depth, acc)
        val rect = acc.result() ?: return
        var sumDx = 0.0
        var sumDy = 0.0
        for (f in node.filters) {
            sumDx += SwfFilterProcessor.deltaX(f)
            sumDy += SwfFilterProcessor.deltaY(f)
        }
        val padX = ceil(sumDx * filterScale).toInt()
        val padY = ceil(sumDy * filterScale).toInt()
        val x0 = (floor(rect.xMin).toInt() - padX).coerceAtLeast(0)
        val y0 = (floor(rect.yMin).toInt() - padY).coerceAtLeast(0)
        val x1 = (ceil(rect.xMax).toInt() + padX).coerceAtMost(frameWidth)
        val y1 = (ceil(rect.yMax).toInt() + padY).coerceAtMost(frameHeight)
        val w = x1 - x0
        val h = y1 - y0
        if (w <= 0 || h <= 0) return
        val layer = ImageBitmap(w, h)
        val layerCanvas = Canvas(layer)
        val clearPaint = Paint()
        clearPaint.blendMode = BlendMode.Clear
        layerCanvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), clearPaint)
        layerCanvas.translate(-x0.toFloat(), -y0.toFloat())
        // 颜色变换顺序遵循 SWF 显示模型：内容先带祖先 cxform 绘制，节点自身的 cxform 留到滤镜输出后再应用。
        drawNodeCore(layerCanvas, node, spriteFrame, matrix, parentCxform, depth)
        val paint = Paint()
        paint.blendMode = blend
        if (!ownCxform.isIdentity) paint.colorFilter = colorFilterFor(ownCxform)
        if (!hasFilters) {
            canvas.drawImage(layer, Offset(x0.toFloat(), y0.toFloat()), paint)
            return
        }
        val pixels = IntArray(w * h)
        layer.readPixels(pixels)
        val filtered = SwfFilterProcessor.applyFilters(pixels, w, h, node.filters, filterScale)
        val outBitmap = decodePng(w, h, filtered) ?: return
        canvas.drawImage(outBitmap, Offset(x0.toFloat(), y0.toFloat()), paint)
    }

    /** 节点子树在当前绝对矩阵（twips → 设备像素）下的包围盒。 */
    private fun accumulateNodeDeviceBounds(
        node: SwfDisplayNode,
        spriteFrame: Int,
        matrix: SwfMatrix,
        depth: Int,
        acc: BoundsAccumulator,
    ) {
        if (depth > 16) return
        val shape = movie.shapes[node.charId]
        if (shape != null) {
            val pad = maxLineWidth(shape.lines) * matrixScale(matrix)
            acc.includeRect(shape.bounds, matrix, pad)
            return
        }
        val morph = movie.morphs[node.charId]
        if (morph != null) {
            val pad = (morph.lines.maxOfOrNull { maxOf(it.startWidth, it.endWidth) } ?: 0f) * matrixScale(matrix)
            acc.includeRect(morph.startBounds, matrix, pad)
            acc.includeRect(morph.endBounds, matrix, pad)
            return
        }
        val sprite = movie.sprites[node.charId] ?: return
        val frames = snapshotsFor(sprite)
        if (frames.isEmpty()) return
        val local = floorMod(spriteFrame - node.startFrame, frames.size)
        for (child in frames[local]) {
            if (child.charId == 0 || child.clipDepth > 0) continue
            accumulateNodeDeviceBounds(child, local, matrix.concat(child.matrix), depth + 1, acc)
        }
    }

    private fun blendModeFor(mode: Int): BlendMode = when (mode) {
        8 -> BlendMode.Plus
        3 -> BlendMode.Multiply
        4 -> BlendMode.Screen
        5 -> BlendMode.Lighten
        6 -> BlendMode.Darken
        7 -> BlendMode.Difference
        13 -> BlendMode.Overlay
        14 -> BlendMode.Hardlight
        else -> BlendMode.SrcOver
    }

    /**
     * 把遮罩节点按当前设备像素渲染成二值裁剪路径：alpha > 0 的像素视为可见。
     * 遮罩节点按普通节点绘制，渐变淡出到透明、滤镜或颜色变换导致透明的地方不参与裁剪；
     * 裁剪边界按整像素对齐，纵向合并相同的像素区间以减少矩形数量。
     */
    private fun buildRasterMaskPath(
        node: SwfDisplayNode,
        spriteFrame: Int,
        matrix: SwfMatrix,
        parentCxform: SwfColorTransform,
    ): Path? {
        val acc = BoundsAccumulator()
        accumulateNodeDeviceBounds(node, spriteFrame, matrix, 0, acc)
        val rect = acc.result() ?: return null
        var padDx = 0.0
        var padDy = 0.0
        for (f in node.filters) {
            padDx += SwfFilterProcessor.deltaX(f)
            padDy += SwfFilterProcessor.deltaY(f)
        }
        val pad = ceil(maxOf(padDx, padDy) * filterScale).toInt()
        val x0 = (floor(rect.xMin).toInt() - pad).coerceAtLeast(0)
        val y0 = (floor(rect.yMin).toInt() - pad).coerceAtLeast(0)
        val x1 = (ceil(rect.xMax).toInt() + pad).coerceAtMost(frameWidth)
        val y1 = (ceil(rect.yMax).toInt() + pad).coerceAtMost(frameHeight)
        val w = x1 - x0
        val h = y1 - y0
        if (w <= 0 || h <= 0) return null
        val bitmap = ImageBitmap(w, h)
        val c = Canvas(bitmap)
        val clear = Paint()
        clear.blendMode = BlendMode.Clear
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), clear)
        c.translate(-x0.toFloat(), -y0.toFloat())
        drawNode(c, node, spriteFrame, matrix, parentCxform, 0)
        val pixels = IntArray(w * h)
        bitmap.readPixels(pixels)
        // 逐行收集 alpha > 0 的像素区间，纵向合并相同区间后生成矩形并集路径。
        val out = Path()
        val active = HashMap<Long, Int>()
        val runs = ArrayList<Long>()
        var any = false
        for (row in 0 until h) {
            runs.clear()
            var x = 0
            while (x < w) {
                if ((pixels[row * w + x] ushr 24) != 0) {
                    val start = x
                    while (x < w && (pixels[row * w + x] ushr 24) != 0) x++
                    runs.add((start.toLong() shl 32) or x.toLong())
                } else {
                    x++
                }
            }
            val it = active.entries.iterator()
            while (it.hasNext()) {
                val e = it.next()
                if (e.key !in runs) {
                    val a = (e.key ushr 32).toInt()
                    val b = e.key.toInt()
                    out.addRect(
                        Rect(
                            a + x0.toFloat(), e.value + y0.toFloat(),
                            b + x0.toFloat(), (row + y0).toFloat(),
                        ),
                        Path.Direction.Clockwise,
                    )
                    it.remove()
                    any = true
                }
            }
            for (run in runs) {
                if (!active.containsKey(run)) active[run] = row
            }
        }
        for ((key, startRow) in active) {
            val a = (key ushr 32).toInt()
            val b = key.toInt()
            out.addRect(
                Rect(
                    a + x0.toFloat(), startRow + y0.toFloat(),
                    b + x0.toFloat(), (h + y0).toFloat(),
                ),
                Path.Direction.Clockwise,
            )
            any = true
        }
        if (!any) return null
        out.fillType = PathFillType.NonZero
        return out
    }

    // ---- 形状绘制 ----

    private class PreparedShape(
        val fills: List<SwfFill>,
        val fillPaths: Array<Path?>,
        val lines: List<SwfLineStyle>,
        val linePaths: Array<Path?>,
    )

    private fun prepareShape(shape: SwfShapeCharacter): PreparedShape =
        preparedShapes.getOrPut(shape.id) {
            val fillPaths = arrayOfNulls<Path>(shape.fills.size)
            for (i in shape.fills.indices) {
                fillPaths[i] = SwfGeometry.buildFillPath(shape.edges, i + 1, shape.evenOdd)
            }
            val linePaths = arrayOfNulls<Path>(shape.lines.size)
            for (i in shape.lines.indices) {
                linePaths[i] = SwfGeometry.buildStrokePath(shape.edges, i + 1)
            }
            PreparedShape(shape.fills, fillPaths, shape.lines, linePaths)
        }

    private fun drawPrepared(
        canvas: Canvas,
        prepared: PreparedShape,
        matrix: SwfMatrix,
        cxform: SwfColorTransform,
    ) {
        val filter = colorFilterFor(cxform)
        val paint = Paint()
        canvas.save()
        canvas.concat(matrix.toComposeMatrix())
        for (i in prepared.fillPaths.indices) {
            val path = prepared.fillPaths[i] ?: continue
            if (applyFill(paint, prepared.fills[i], filter, cache = true)) canvas.drawPath(path, paint)
        }
        for (i in prepared.linePaths.indices) {
            val path = prepared.linePaths[i] ?: continue
            if (applyStroke(paint, prepared.lines[i], filter, cache = true)) canvas.drawPath(path, paint)
        }
        canvas.restore()
    }

    private fun drawMorph(
        canvas: Canvas,
        morph: SwfMorphCharacter,
        matrix: SwfMatrix,
        cxform: SwfColorTransform,
        ratio: Float,
    ) {
        val edges = interpolateMorphEdges(morph, ratio)
        if (edges == null) {
            drawPrepared(canvas, prepareShape(morph.fallbackShape), matrix, cxform)
            return
        }
        val t = ratio.coerceIn(0f, 1f)
        val fills = morph.fills.map { lerpFill(it.start, it.end, t) }
        val lines = morph.lines.map {
            SwfLineStyle(
                width = lerp(it.startWidth, it.endWidth, t),
                fill = lerpFill(it.startFill, it.endFill, t),
                startCap = it.startCap,
                endCap = it.endCap,
                join = it.join,
                miterLimit = it.miterLimit,
            )
        }
        val filter = colorFilterFor(cxform)
        val paint = Paint()
        canvas.save()
        canvas.concat(matrix.toComposeMatrix())
        for (i in fills.indices) {
            val path = SwfGeometry.buildFillPath(edges, i + 1, morph.evenOdd) ?: continue
            if (applyFill(paint, fills[i], filter, cache = false)) canvas.drawPath(path, paint)
        }
        for (i in lines.indices) {
            val path = SwfGeometry.buildStrokePath(edges, i + 1) ?: continue
            if (applyStroke(paint, lines[i], filter, cache = false)) canvas.drawPath(path, paint)
        }
        canvas.restore()
    }

    private fun interpolateMorphEdges(morph: SwfMorphCharacter, ratio: Float): List<SwfShapeEdge>? {
        val morphEdges = morph.edges ?: return null
        val t = ratio.coerceIn(0f, 1f)
        val out = ArrayList<SwfShapeEdge>(morphEdges.size)
        for (e in morphEdges) {
            out.add(
                SwfShapeEdge(
                    startX = lerp(e.startX, e.endX, t),
                    startY = lerp(e.startY, e.endY, t),
                    segment = lerpSegment(e.startSegment, e.endSegment, t),
                    fill0 = e.fill0,
                    fill1 = e.fill1,
                    line = e.line,
                ),
            )
        }
        return out
    }

    private fun applyFill(paint: Paint, fill: SwfFill, filter: ColorFilter?, cache: Boolean): Boolean {
        paint.style = PaintingStyle.Fill
        paint.alpha = 1f
        when (fill) {
            is SwfFill.Solid -> {
                paint.shader = null
                paint.color = Color(fill.argb)
            }
            is SwfFill.Gradient -> {
                val brush = if (cache) cachedGradientBrush(fill) else createGradientBrush(fill)
                if (brush == null) return false
                brush.applyTo(Size(1f, 1f), paint, 1f)
            }
            is SwfFill.Bitmap -> {
                val brush = if (cache) cachedBitmapBrush(fill) else createBitmapBrush(fill)
                if (brush == null) return false
                brush.applyTo(Size(1f, 1f), paint, 1f)
            }
        }
        paint.colorFilter = filter
        return true
    }

    private fun applyStroke(paint: Paint, line: SwfLineStyle, filter: ColorFilter?, cache: Boolean): Boolean {
        if (!applyFill(paint, line.fill, filter, cache)) return false
        paint.style = PaintingStyle.Stroke
        paint.strokeWidth = line.width
        paint.strokeCap = when (line.startCap) {
            1 -> StrokeCap.Butt
            2 -> StrokeCap.Square
            else -> StrokeCap.Round
        }
        paint.strokeJoin = when (line.join) {
            1 -> StrokeJoin.Bevel
            2 -> StrokeJoin.Miter
            else -> StrokeJoin.Round
        }
        paint.strokeMiterLimit = line.miterLimit
        return true
    }

    private fun cachedGradientBrush(fill: SwfFill.Gradient): ShaderBrush? {
        brushCache[fill]?.let { return it }
        val brush = createGradientBrush(fill) ?: return null
        brushCache[fill] = brush
        return brush
    }

    private fun createGradientBrush(fill: SwfFill.Gradient): ShaderBrush? {
        if (fill.stops.isEmpty()) return null
        val colors = ArrayList<Color>()
        val ratios = ArrayList<Float>()
        if (fill.stops.size == 1) {
            val color = Color(fill.stops[0].argb)
            colors.add(color)
            colors.add(color)
            ratios.add(0f)
            ratios.add(1f)
        } else {
            // SWF 渐变在非预乘空间逐通道线性插值；Skia 渐变按预乘 alpha 插值，
            // 直接使用会让半透明区 RGB 过量饱和，这里把每个色标区间细分成多段逼近非预乘曲线。
            val sub = 32
            val firstRatio = fill.stops[0].ratio.coerceIn(0f, 1f)
            colors.add(Color(fill.stops[0].argb))
            ratios.add(firstRatio)
            var prev = firstRatio
            for (i in 1 until fill.stops.size) {
                val c1 = fill.stops[i - 1].argb
                val c2 = fill.stops[i].argb
                val r1 = fill.stops[i - 1].ratio.coerceIn(0f, 1f)
                val r2 = fill.stops[i].ratio.coerceIn(0f, 1f).coerceAtLeast(prev)
                if (r2 > prev && r2 > r1) {
                    val span = r2 - r1
                    for (j in 1..sub) {
                        val ratio = prev + (r2 - prev) * (j.toFloat() / sub)
                        val t = ((ratio - r1) / span).coerceIn(0f, 1f)
                        colors.add(Color(lerpStraightArgb(c1, c2, t)))
                        ratios.add(ratio)
                    }
                    prev = r2
                } else {
                    colors.add(Color(c2))
                    ratios.add(prev)
                }
            }
        }
        val tile = tileMode(fill.spread)
        val shader: Shader = if (fill.linear) {
            LinearGradientShader(Offset(-16384f, 0f), Offset(16384f, 0f), colors, ratios, tile)
        } else {
            val focal = if (fill.focal) fill.focalPoint.coerceIn(-0.95f, 0.95f) else 0f
            val centerX = focal * 16384f
            val radius = (16384f * (1f - abs(focal))).coerceAtLeast(1f)
            RadialGradientShader(Offset(centerX, 0f), radius, colors, ratios, tile)
        }
        return object : ShaderBrush() {
            override fun createShader(size: Size): Shader = shader
        }.apply { transform = fill.matrix.toComposeMatrix() }
    }

    private fun cachedBitmapBrush(fill: SwfFill.Bitmap): ShaderBrush? {
        brushCache[fill]?.let { return it }
        val brush = createBitmapBrush(fill) ?: return null
        brushCache[fill] = brush
        return brush
    }

    private fun createBitmapBrush(fill: SwfFill.Bitmap): ShaderBrush? {
        val image = bitmap(fill.bitmapId) ?: return null
        val tile = if (fill.repeat) TileMode.Repeated else TileMode.Clamp
        val shader = ImageShader(image, tile, tile)
        return object : ShaderBrush() {
            override fun createShader(size: Size): Shader = shader
        }.apply { transform = fill.matrix.toComposeMatrix() }
    }

    private fun lerpStraightArgb(a: Int, b: Int, t: Float): Int {
        val a1 = (a ushr 24) and 0xFF
        val r1 = (a ushr 16) and 0xFF
        val g1 = (a ushr 8) and 0xFF
        val b1 = a and 0xFF
        val a2 = (b ushr 24) and 0xFF
        val r2 = (b ushr 16) and 0xFF
        val g2 = (b ushr 8) and 0xFF
        val b2 = b and 0xFF
        fun ch(x: Int, y: Int): Int = (x + (y - x) * t).toInt().coerceIn(0, 255)
        return (ch(a1, a2) shl 24) or (ch(r1, r2) shl 16) or (ch(g1, g2) shl 8) or ch(b1, b2)
    }

    private fun tileMode(spread: Int): TileMode = when (spread) {
        1 -> TileMode.Mirror
        2 -> TileMode.Repeated
        else -> TileMode.Clamp
    }

    private fun colorFilterFor(cxform: SwfColorTransform): ColorFilter? {
        if (cxform.isIdentity) return null
        return colorFilters.getOrPut(cxform) { buildColorFilter(cxform) }
    }

    private fun buildColorFilter(cxform: SwfColorTransform): ColorFilter {
        val matrix = ColorMatrix()
        matrix[0, 0] = cxform.mulR
        matrix[0, 4] = cxform.addR * 255f
        matrix[1, 1] = cxform.mulG
        matrix[1, 4] = cxform.addG * 255f
        matrix[2, 2] = cxform.mulB
        matrix[2, 4] = cxform.addB * 255f
        matrix[3, 3] = cxform.mulA
        matrix[3, 4] = cxform.addA * 255f
        return ColorFilter.colorMatrix(matrix)
    }

    // ---- 位图角色 ----

    private fun bitmap(id: Int): ImageBitmap? {
        if (id <= 0 || id == 65535) return null
        if (bitmaps.containsKey(id)) return bitmaps[id]
        val def = movie.bitmaps[id]
        val image = if (def == null) null else runCatching { decodeBitmap(def) }.getOrNull()
        bitmaps[id] = image
        return image
    }

    private fun decodeBitmap(def: SwfBitmapDef): ImageBitmap? = when (def.code) {
        6 -> decodeDefineBits(def.payload)
        21 -> decodeJpeg2(def.payload)
        35 -> decodeJpeg3(def.payload)
        36 -> decodeLossless2(def.payload)
        else -> null
    }

    /** DefineBits（tag 6）：JPEG 数据不含编码表，需要与 DefineJPEGTables 拼接。 */
    private fun decodeDefineBits(payload: ByteArray): ImageBitmap? {
        if (payload.size < 4) return null
        val jpeg = payload.copyOfRange(2, payload.size)
        decoder.decodeBytes(jpeg)?.let { return it }
        val tables = movie.jpegTables ?: return null
        return decoder.decodeBytes(mergeJpegTables(tables, jpeg))
    }

    /** DefineBitsJPEG2（tag 21）：可直接是 JPEG / PNG / GIF；JPEG 缺少表时回退拼接 JPEGTables。 */
    private fun decodeJpeg2(payload: ByteArray): ImageBitmap? {
        if (payload.size < 4) return null
        val data = payload.copyOfRange(2, payload.size)
        decoder.decodeBytes(data)?.let { return it }
        if (data.size >= 2 && (data[0].toInt() and 0xFF) == 0xFF && (data[1].toInt() and 0xFF) == 0xD8) {
            val tables = movie.jpegTables ?: return null
            return decoder.decodeBytes(mergeJpegTables(tables, data))
        }
        return null
    }

    private fun mergeJpegTables(tables: ByteArray, jpeg: ByteArray): ByteArray {
        val tblStart = if (tables.size >= 2 &&
            (tables[0].toInt() and 0xFF) == 0xFF &&
            (tables[1].toInt() and 0xFF) == 0xD8
        ) {
            2
        } else {
            0
        }
        val tblEnd = if (tables.size >= 2 &&
            (tables[tables.size - 2].toInt() and 0xFF) == 0xFF &&
            (tables[tables.size - 1].toInt() and 0xFF) == 0xD9
        ) {
            tables.size - 2
        } else {
            tables.size
        }
        val jpgStart = if (jpeg.size >= 2 &&
            (jpeg[0].toInt() and 0xFF) == 0xFF &&
            (jpeg[1].toInt() and 0xFF) == 0xD8
        ) {
            2
        } else {
            0
        }
        val tableLen = (tblEnd - tblStart).coerceAtLeast(0)
        val out = ByteArrayOutputStream(tableLen + jpeg.size - jpgStart + 2)
        out.write(0xFF)
        out.write(0xD8)
        out.write(tables, tblStart, tableLen)
        out.write(jpeg, jpgStart, jpeg.size - jpgStart)
        return out.toByteArray()
    }

    /** DefineBitsJPEG3：JPEG 数据 + 紧跟其后的 zlib 压缩 alpha 通道。 */
    private fun decodeJpeg3(payload: ByteArray): ImageBitmap? {
        if (payload.size < 6) return null
        val alphaOffset = u32le(payload, 2)
        val jpegStart = 6
        val jpegEndLong = jpegStart.toLong() + alphaOffset
        if (alphaOffset <= 0 || jpegEndLong > payload.size) return null
        val jpegEnd = jpegEndLong.toInt()
        val base = decoder.decodeBytes(payload.copyOfRange(jpegStart, jpegEnd)) ?: return null
        if (jpegEnd >= payload.size) return base
        val width = base.width
        val height = base.height
        val alpha = inflateZlib(payload, jpegEnd, payload.size - jpegEnd) ?: return base
        if (alpha.size < width * height) return base
        val pixels = IntArray(width * height)
        base.readPixels(pixels)
        for (i in pixels.indices) {
            val a = alpha[i].toInt() and 0xFF
            pixels[i] = (a shl 24) or (pixels[i] and 0x00FFFFFF)
        }
        return decodePng(width, height, pixels)
    }

    /**
     * DefineBitsLossless2：format 3 = 预乘 8-bit 调色板，format 5 = 预乘 32-bit ARGB，
     * format 6 = 预乘 16-bit ARGB4444。
     *
     * format 3 的调色板不在标签头里，而是与行对齐的索引像素一起被 zlib 压缩：解压后先是
     * `[colorCount] × 4` 字节 RGBA 调色板，随后每行 `(width + 3) and 3.inv()` 字节的调色板索引。
     */
    private fun decodeLossless2(payload: ByteArray): ImageBitmap? {
        if (payload.size < 7) return null
        val format = payload[2].toInt() and 0xFF
        val width = u16le(payload, 3)
        val height = u16le(payload, 5)
        if (width <= 0 || height <= 0 || width > 4096 || height > 4096) return null
        val dataStart = if (format == 3) 8 else 7
        if (payload.size <= dataStart) return null
        val raw = inflateZlib(payload, dataStart, payload.size - dataStart) ?: return null
        return when (format) {
            3 -> {
                val colorCount = (payload[7].toInt() and 0xFF) + 1
                val tableBytes = colorCount * 4
                val rowStride = (width + 3) and 3.inv()
                if (raw.size < tableBytes + rowStride * height) return null
                val palette = IntArray(colorCount)
                var p = 0
                for (i in 0 until colorCount) {
                    val a = raw[p + 3].toInt() and 0xFF
                    val r = raw[p].toInt() and 0xFF
                    val g = raw[p + 1].toInt() and 0xFF
                    val b = raw[p + 2].toInt() and 0xFF
                    p += 4
                    val rr = if (a == 0) 0 else minOf(255, r * 255 / a)
                    val gg = if (a == 0) 0 else minOf(255, g * 255 / a)
                    val bb = if (a == 0) 0 else minOf(255, b * 255 / a)
                    palette[i] = (a shl 24) or (rr shl 16) or (gg shl 8) or bb
                }
                val pixels = IntArray(width * height)
                for (y in 0 until height) {
                    val src = tableBytes + y * rowStride
                    val dst = y * width
                    for (x in 0 until width) {
                        pixels[dst + x] = palette[raw[src + x].toInt() and 0xFF]
                    }
                }
                decodePng(width, height, pixels)
            }
            5 -> {
                if (raw.size < width * height * 4) return null
                val pixels = IntArray(width * height)
                var p = 0
                for (i in pixels.indices) {
                    val a = raw[p].toInt() and 0xFF
                    val r = raw[p + 1].toInt() and 0xFF
                    val g = raw[p + 2].toInt() and 0xFF
                    val b = raw[p + 3].toInt() and 0xFF
                    p += 4
                    val rr = if (a == 0) 0 else minOf(255, r * 255 / a)
                    val gg = if (a == 0) 0 else minOf(255, g * 255 / a)
                    val bb = if (a == 0) 0 else minOf(255, b * 255 / a)
                    pixels[i] = (a shl 24) or (rr shl 16) or (gg shl 8) or bb
                }
                decodePng(width, height, pixels)
            }
            6 -> {
                if (raw.size < width * height * 2) return null
                val pixels = IntArray(width * height)
                var p = 0
                for (i in pixels.indices) {
                    val v = ((raw[p].toInt() and 0xFF) shl 8) or (raw[p + 1].toInt() and 0xFF)
                    p += 2
                    val a4 = (v ushr 12) and 0xF
                    val r4 = (v ushr 8) and 0xF
                    val g4 = (v ushr 4) and 0xF
                    val b4 = v and 0xF
                    val r = if (a4 == 0) 0 else minOf(15, r4 * 15 / a4)
                    val g = if (a4 == 0) 0 else minOf(15, g4 * 15 / a4)
                    val b = if (a4 == 0) 0 else minOf(15, b4 * 15 / a4)
                    pixels[i] = ((a4 * 17) shl 24) or ((r * 17) shl 16) or ((g * 17) shl 8) or (b * 17)
                }
                decodePng(width, height, pixels)
            }
            else -> null
        }
    }

    private fun decodePng(width: Int, height: Int, pixels: IntArray): ImageBitmap? =
        decoder.decodeArgb(width, height, pixels)

    private fun inflateZlib(data: ByteArray, offset: Int, length: Int): ByteArray? {
        if (length <= 0) return null
        val inflater = Inflater()
        val out = ByteArrayOutputStream(length * 2)
        return try {
            inflater.setInput(data, offset, length)
            val buf = ByteArray(16 * 1024)
            while (!inflater.finished()) {
                val n = inflater.inflate(buf)
                if (n > 0) {
                    out.write(buf, 0, n)
                } else if (inflater.needsInput() || inflater.needsDictionary()) {
                    break
                }
            }
            out.toByteArray()
        } catch (_: Exception) {
            null
        } finally {
            inflater.end()
        }
    }

    // ---- 小工具 ----

    private fun maxLineWidth(lines: List<SwfLineStyle>): Float {
        var max = 0f
        for (line in lines) if (line.width > max) max = line.width
        return max
    }

    private fun matrixScale(matrix: SwfMatrix): Float =
        sqrt(matrix.a * matrix.a + matrix.c * matrix.c) + sqrt(matrix.b * matrix.b + matrix.d * matrix.d)

    private fun floorMod(value: Int, mod: Int): Int {
        if (mod <= 0) return 0
        val r = value % mod
        return if (r < 0) r + mod else r
    }

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    private fun lerpChannel(a: Int, b: Int, t: Float): Int =
        (a + (b - a) * t + 0.5f).toInt().coerceIn(0, 255)

    private fun lerpColorArgb(c1: Int, c2: Int, t: Float): Int {
        val a = lerpChannel((c1 ushr 24) and 0xFF, (c2 ushr 24) and 0xFF, t)
        val r = lerpChannel((c1 ushr 16) and 0xFF, (c2 ushr 16) and 0xFF, t)
        val g = lerpChannel((c1 ushr 8) and 0xFF, (c2 ushr 8) and 0xFF, t)
        val b = lerpChannel(c1 and 0xFF, c2 and 0xFF, t)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun lerpMatrix(a: SwfMatrix, b: SwfMatrix, t: Float): SwfMatrix = SwfMatrix(
        a = lerp(a.a, b.a, t),
        b = lerp(a.b, b.b, t),
        c = lerp(a.c, b.c, t),
        d = lerp(a.d, b.d, t),
        tx = lerp(a.tx, b.tx, t),
        ty = lerp(a.ty, b.ty, t),
    )

    private fun lerpSegment(a: SwfSegment, b: SwfSegment, t: Float): SwfSegment = when {
        a is SwfSegment.Line && b is SwfSegment.Line ->
            SwfSegment.Line(lerp(a.x, b.x, t), lerp(a.y, b.y, t))
        a is SwfSegment.Quad && b is SwfSegment.Quad -> SwfSegment.Quad(
            cx = lerp(a.cx, b.cx, t),
            cy = lerp(a.cy, b.cy, t),
            ax = lerp(a.ax, b.ax, t),
            ay = lerp(a.ay, b.ay, t),
        )
        else -> a
    }

    private fun lerpFill(a: SwfFill, b: SwfFill, t: Float): SwfFill = when {
        a is SwfFill.Solid && b is SwfFill.Solid -> SwfFill.Solid(lerpColorArgb(a.argb, b.argb, t))
        a is SwfFill.Gradient && b is SwfFill.Gradient && a.stops.size == b.stops.size -> SwfFill.Gradient(
            linear = a.linear,
            focal = a.focal,
            spread = a.spread,
            matrix = lerpMatrix(a.matrix, b.matrix, t),
            stops = a.stops.mapIndexed { i, s ->
                SwfGradientStop(lerp(s.ratio, b.stops[i].ratio, t), lerpColorArgb(s.argb, b.stops[i].argb, t))
            },
            focalPoint = lerp(a.focalPoint, b.focalPoint, t),
        )
        a is SwfFill.Bitmap && b is SwfFill.Bitmap && a.bitmapId == b.bitmapId -> SwfFill.Bitmap(
            bitmapId = a.bitmapId,
            matrix = lerpMatrix(a.matrix, b.matrix, t),
            repeat = a.repeat,
            smoothed = a.smoothed,
        )
        else -> a
    }

    private fun u16le(data: ByteArray, off: Int): Int =
        (data[off].toInt() and 0xFF) or ((data[off + 1].toInt() and 0xFF) shl 8)

    private fun u32le(data: ByteArray, off: Int): Long =
        (data[off].toLong() and 0xFF) or
            ((data[off + 1].toLong() and 0xFF) shl 8) or
            ((data[off + 2].toLong() and 0xFF) shl 16) or
            ((data[off + 3].toLong() and 0xFF) shl 24)
}

internal fun SwfMatrix.toComposeMatrix(): Matrix {
    val matrix = Matrix()
    val v = matrix.values
    v[0] = a
    v[1] = c
    v[4] = b
    v[5] = d
    v[12] = tx
    v[13] = ty
    return matrix
}
