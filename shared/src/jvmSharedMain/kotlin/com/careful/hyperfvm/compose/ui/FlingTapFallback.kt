package com.careful.hyperfvm.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput

/**
 * 兜住「列表惯性滚动还没结束时就按下」的那一次点击。
 *
 * `LazyColumn` 在 `isScrollInProgress` 为 true 时把按下立即交给内部 `scrollable`
 * 刹停滚动，down 在这一步就被消费；而 `Modifier.clickable` 的 tap 检测用
 * `awaitFirstDown()`（默认要求 down 未被消费），于是这次手势它根本没开始跟踪。
 * 只有 miuix `pressable`（`requireUnconsumed = false`）的按压动画照常出现——
 * 表现就是「有缩小反馈但不跳转，需要再点一次」。
 *
 * 这里在 Main pass 观察 down（该 pass 祖先先于子孙处理，因此此刻的 consumed
 * 状态只可能来自上层容器）：若 down 已被消费、且列表确实在滚动，就在 up 时补一次
 * 点击。位移超过 touch slop 或按住超过长按时长都不补——那时用户是在拖拽或长按。
 *
 * 只在「down 被祖先消费且列表在滚动」时介入：正常点击仍由卡片自己的 clickable
 * 处理，不会重复触发；别的祖先（例如返回转场期的遮罩）消费 down 时列表不在滚动，
 * 也不会把被挡住的点击放进来。
 *
 * @param isScrolling 该列表当前是否处于滚动（含惯性）中。
 * @param onClick 被吞掉的那次点击要执行的动作。
 */
@Composable
fun Modifier.flingTapFallback(
    isScrolling: () -> Boolean,
    onClick: () -> Unit,
): Modifier {
    val currentIsScrolling by rememberUpdatedState(isScrolling)
    val currentOnClick by rememberUpdatedState(onClick)
    return this.then(
        Modifier.pointerInput(Unit) {
            val touchSlop = viewConfiguration.touchSlop
            val longPressTimeout = viewConfiguration.longPressTimeoutMillis
            awaitPointerEventScope {
                var downId: PointerId? = null
                var takeOver = false
                var downAt = 0L
                var downPos = Offset.Zero
                var maxDistance = 0f
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    event.changes.forEach { change ->
                        if (change.changedToDownIgnoreConsumed() && downId == null) {
                            downId = change.id
                            takeOver = change.isConsumed && currentIsScrolling()
                            downAt = System.currentTimeMillis()
                            downPos = change.position
                            maxDistance = 0f
                        } else if (change.id == downId && change.changedToUpIgnoreConsumed()) {
                            if (takeOver) {
                                val elapsed = System.currentTimeMillis() - downAt
                                if (maxDistance <= touchSlop && elapsed < longPressTimeout) {
                                    currentOnClick()
                                }
                            }
                            downId = null
                            takeOver = false
                        } else if (change.id == downId && change.pressed) {
                            val distance = (change.position - downPos).getDistance()
                            if (distance > maxDistance) maxDistance = distance
                        }
                    }
                }
            }
        },
    )
}
