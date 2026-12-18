package com.careful.hyperfvm.compose.data.cardanim

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import kotlin.math.roundToInt

/**
 * 把 SWF 的边序列按填充 / 描边风格构建成 Compose [Path]，坐标为形状本地 twips。
 *
 * 填充：SWF 每条边带左右两侧的填充风格（fill0 在行进方向左侧，fill1 在右侧）。某个风格的
 * 边界由「恰好一侧是该风格」的边组成：fill1 侧保持正向，仅 fill0 侧反向，统一成填充区域落在
 * 右侧的走向；两侧同风格的边是区域内部接缝，直接忽略。边界边在文件里不保证按轮廓连续存放
 * （中间可能夹着其它风格的边、或跨过轮廓跳转），因此要按端点把有向边拼成闭合轮廓再填充，
 * 不能按文件顺序遇到断点就 close()，否则会拉出错弦线并在奇偶规则下切出大片缺色。
 *
 * 描边：按边顺序连接成连续子路径，仅在轮廓首尾重合时闭合。
 */
internal object SwfGeometry {

    /** 拼环用的一条有向边界边：方向已统一为「填充区域在右侧」。 */
    private class DirectedEdge(
        val startX: Float,
        val startY: Float,
        val endX: Float,
        val endY: Float,
        val segment: SwfSegment,
    )

    /** [styleIndex] 为 1-based；没有任何匹配边时返回 null。 */
    fun buildFillPath(edges: List<SwfShapeEdge>, styleIndex: Int, evenOdd: Boolean): Path? {
        val directed = ArrayList<DirectedEdge>()
        for (e in edges) {
            val onLeft = e.fill0 == styleIndex
            val onRight = e.fill1 == styleIndex
            if (onLeft == onRight) continue // 两侧都是（内部接缝）或都不是该风格：不构成边界
            val endX = e.segment.endX
            val endY = e.segment.endY
            if (onRight) {
                directed.add(DirectedEdge(e.startX, e.startY, endX, endY, e.segment))
            } else {
                // 仅左侧是该风格：反向走，使填充区域位于行进方向右侧
                val reversedSegment = when (val seg = e.segment) {
                    is SwfSegment.Line -> SwfSegment.Line(e.startX, e.startY)
                    is SwfSegment.Quad -> SwfSegment.Quad(seg.cx, seg.cy, e.startX, e.startY)
                }
                directed.add(DirectedEdge(endX, endY, e.startX, e.startY, reversedSegment))
            }
        }
        if (directed.isEmpty()) return null

        // 起点 → 尚未使用的边下标；按端点接续拼环，不依赖文件顺序
        val outgoing = HashMap<Long, ArrayDeque<Int>>(directed.size * 2)
        for (i in directed.indices) {
            val e = directed[i]
            outgoing.getOrPut(pointKey(e.startX, e.startY)) { ArrayDeque() }.addLast(i)
        }

        val path = Path()
        path.fillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero
        val used = BooleanArray(directed.size)
        for (seed in directed.indices) {
            if (used[seed]) continue
            val first = directed[seed]
            val startKey = pointKey(first.startX, first.startY)
            path.moveTo(first.startX, first.startY)
            var current = seed
            while (true) {
                used[current] = true
                val e = directed[current]
                appendSegment(path, e.segment)
                if (pointKey(e.endX, e.endY) == startKey) {
                    path.close()
                    break
                }
                var next = -1
                val bucket = outgoing[pointKey(e.endX, e.endY)]
                if (bucket != null) {
                    while (bucket.isNotEmpty()) {
                        val candidate = bucket.removeLast()
                        if (!used[candidate]) {
                            next = candidate
                            break
                        }
                    }
                }
                if (next < 0) {
                    // 非闭合的异常形状：没有可接续的边，直接闭合保底
                    path.close()
                    break
                }
                current = next
            }
        }
        return path
    }

    fun buildStrokePath(edges: List<SwfShapeEdge>, styleIndex: Int): Path? {
        val path = Path()
        var any = false
        var open = false
        var startX = 0f
        var startY = 0f
        var lastX = 0f
        var lastY = 0f
        fun closeContour() {
            if (!open) return
            if (lastX == startX && lastY == startY) path.close()
            open = false
        }
        for (e in edges) {
            if (e.line != styleIndex) continue
            if (!open || e.startX != lastX || e.startY != lastY) {
                closeContour()
                path.moveTo(e.startX, e.startY)
                startX = e.startX
                startY = e.startY
                open = true
            }
            appendSegment(path, e.segment)
            any = true
            lastX = e.segment.endX
            lastY = e.segment.endY
        }
        closeContour()
        return if (any) path else null
    }

    /** 端点量化到 1/64 twip 再拼成 Long 键，兼容变形插值引入的浮点误差。 */
    private fun pointKey(x: Float, y: Float): Long {
        val qx = (x * 64f).roundToInt()
        val qy = (y * 64f).roundToInt()
        return (qx.toLong() shl 32) or (qy.toLong() and 0xFFFFFFFFL)
    }

    private fun appendSegment(path: Path, segment: SwfSegment) {
        when (segment) {
            is SwfSegment.Line -> path.lineTo(segment.x, segment.y)
            is SwfSegment.Quad -> path.quadraticTo(segment.cx, segment.cy, segment.ax, segment.ay)
        }
    }
}
