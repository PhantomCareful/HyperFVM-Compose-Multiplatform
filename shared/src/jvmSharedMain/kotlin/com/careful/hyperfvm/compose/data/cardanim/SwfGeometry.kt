package com.careful.hyperfvm.compose.data.cardanim

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType

/**
 * 把 SWF 的边序列按填充 / 描边风格构建成 Compose [Path]，坐标为形状本地 twips。
 *
 * - EvenOdd（本数据集全部 shape4 的 UsesFillWindingRule 均为 0）：边属于 fill0 或 fill1 任一侧即加入一次；
 * - NonZero：fill1 正向加入，仅 fill0 的边按整段轮廓反向加入；
 * - 描边：按边顺序连接成连续子路径，仅在轮廓首尾重合时闭合。
 */
internal object SwfGeometry {

    /** [styleIndex] 为 1-based；没有任何匹配边时返回 null。 */
    fun buildFillPath(edges: List<SwfShapeEdge>, styleIndex: Int, evenOdd: Boolean): Path? {
        val path = Path()
        path.fillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero
        var any = false
        if (evenOdd) {
            any = appendForwardContours(path, edges) { it.fill0 == styleIndex || it.fill1 == styleIndex }
        } else {
            if (appendForwardContours(path, edges) { it.fill1 == styleIndex }) any = true
            if (appendReversedContours(path, edges) { it.fill0 == styleIndex && it.fill1 != styleIndex }) any = true
        }
        return if (any) path else null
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

    private fun appendForwardContours(
        path: Path,
        edges: List<SwfShapeEdge>,
        predicate: (SwfShapeEdge) -> Boolean,
    ): Boolean {
        var any = false
        var open = false
        var lastX = 0f
        var lastY = 0f
        for (e in edges) {
            if (!predicate(e)) continue
            if (!open || e.startX != lastX || e.startY != lastY) {
                if (open) path.close()
                path.moveTo(e.startX, e.startY)
                open = true
            }
            appendSegment(path, e.segment)
            any = true
            lastX = e.segment.endX
            lastY = e.segment.endY
        }
        if (open) path.close()
        return any
    }

    private fun appendReversedContours(
        path: Path,
        edges: List<SwfShapeEdge>,
        predicate: (SwfShapeEdge) -> Boolean,
    ): Boolean {
        val run = ArrayList<SwfShapeEdge>()
        var any = false
        fun flush() {
            if (run.isEmpty()) return
            val last = run.last()
            path.moveTo(last.segment.endX, last.segment.endY)
            for (i in run.indices.reversed()) {
                val e = run[i]
                when (val seg = e.segment) {
                    is SwfSegment.Line -> path.lineTo(e.startX, e.startY)
                    is SwfSegment.Quad -> path.quadraticTo(seg.cx, seg.cy, e.startX, e.startY)
                }
            }
            path.close()
            any = true
            run.clear()
        }
        var hasPrev = false
        var prevEndX = 0f
        var prevEndY = 0f
        for (e in edges) {
            if (predicate(e)) {
                if (hasPrev && (prevEndX != e.startX || prevEndY != e.startY)) flush()
                run.add(e)
                prevEndX = e.segment.endX
                prevEndY = e.segment.endY
                hasPrev = true
            } else {
                flush()
                hasPrev = false
            }
        }
        flush()
        return any
    }

    private fun appendSegment(path: Path, segment: SwfSegment) {
        when (segment) {
            is SwfSegment.Line -> path.lineTo(segment.x, segment.y)
            is SwfSegment.Quad -> path.quadraticTo(segment.cx, segment.cy, segment.ax, segment.ay)
        }
    }
}
