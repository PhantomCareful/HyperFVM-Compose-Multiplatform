package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastFirstOrNull
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import kotlin.math.abs

/**
 * 桌面端给横向滚动容器补鼠标操作：按住左键拖动、未按 Shift 的滚轮都能让内容横滑。
 *
 * Compose Desktop 的 `horizontalScroll` 自己接不了这两种操作：
 * - 拖拽被 `CanDragCalculation` 按指针类型排除，只有 [PointerType.Mouse] 以外的指针才拖得动；
 * - 普通滚轮的位移只有 y 分量，横向容器把它投影到 x 轴后恒为 0，判定「无可滚动」就不处理，
 *   事件既不消费也不滚动。
 *
 * 修饰符要挂在 `horizontalScroll` 之前（外层）：Main pass 从内往外派发，滚动容器先处理
 * 横向滚轮（Shift + 滚轮 / 触控板横滑）并消费事件，本层看到已消费就跳过，不会滚两遍。
 * 横向拖动超过 touch slop 才消费，点按 chip、滑杆不受影响；竖向滚轮在横滑区域里只横滑，
 * 不再带动外层竖向列表。Android 的触摸拖拽仍由 `horizontalScroll` 自己处理，
 * 本修饰符在非桌面平台原样返回。
 */
internal fun Modifier.desktopHorizontalScroll(state: ScrollableState): Modifier =
    if (isDesktopPlatform) {
        this
            .mouseWheelToHorizontal(state)
            .mouseDragToHorizontal(state)
    } else {
        this
    }

/** 普通滚轮的竖直分量转成横向位移：一格滚过行宽的 1/20，与 Windows 下竖向列表的手感一致。 */
private fun Modifier.mouseWheelToHorizontal(state: ScrollableState): Modifier = pointerInput(state) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type != PointerEventType.Scroll) continue
            val change = event.changes.firstOrNull() ?: continue
            // 横向滚轮已经由 horizontalScroll 处理并消费，这里只补它不认的竖直滚轮。
            if (change.isConsumed) continue
            val delta = change.scrollDelta
            val step = if (delta.x != 0f) delta.x else delta.y
            if (step == 0f) continue
            state.dispatchRawDelta(step * size.width / 20f)
            change.consume()
        }
    }
}

/** 鼠标按住左键拖动：位移超过 touch slop 才认拖拽，拖动期间消费指针事件，松手不会误触点击。 */
private fun Modifier.mouseDragToHorizontal(state: ScrollableState): Modifier = pointerInput(state) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        // 触摸屏的拖拽照旧交给 horizontalScroll，这里只补鼠标。
        if (down.type != PointerType.Mouse) return@awaitEachGesture
        var lastX = down.position.x
        var dragging = false
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.fastFirstOrNull { it.id == down.id } ?: break
            if (!change.pressed) break
            if (!dragging) {
                if (abs(change.position.x - down.position.x) > viewConfiguration.touchSlop) {
                    dragging = true
                    lastX = change.position.x
                }
            }
            if (dragging) {
                val dx = change.position.x - lastX
                lastX = change.position.x
                // dispatchRawDelta 是同步的，不会像 scrollBy 那样阻塞指针派发循环。
                state.dispatchRawDelta(-dx)
                change.consume()
            }
        }
    }
}
