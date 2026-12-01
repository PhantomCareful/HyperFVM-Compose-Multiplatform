package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.MutatePriority
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.TooltipState
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope

/**
 * 全站统一的道具名称提示：Tooltip 只负责显示，手势都在外面派发。
 *
 * `enabled = false` 关掉 Tooltip 自带的输入处理，卡片才能同时保留「长按看名字、
 * 单击看详情」两种手势（周氪、兑换清单、套装合集与扭蛋奖励清单都走这一份）。
 * 触摸端的长按由卡片自己触发；鼠标端由 [hoverTooltip] 补上悬停：
 * Windows / 桌面端鼠标扫到卡片就出名字，移出或按下鼠标即收起。
 *
 * 页面开始转场时立即收起提示：
 * - Tooltip 是窗口级 Popup，锚点定在卡片上，页面一边转场一边移动，提示会跟着锚点
 *   每帧重新定位，视觉上就是「乱跳」；
 * - 被 pop 掉的页面在转场结束前仍留在组合里，不主动收起的话提示会一直浮在屏幕上。
 *
 * [LocalNavTransitionScope.isRunning] 是粗粒度的转场开关（进入 / 退出各翻一次），
 * 拿它做一次性收起，不会跟着动画每帧触发。
 */
@Composable
fun AppTooltipBox(
    text: String,
    state: TooltipState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val transitionRunning = LocalNavTransitionScope.current.isRunning
    LaunchedEffect(transitionRunning) {
        if (transitionRunning) state.dismiss()
    }
    TooltipBox(
        text = text,
        state = state,
        enabled = false,
        modifier = modifier.hoverTooltip(state),
        content = content,
    )
}

/**
 * 鼠标悬停：指针移进卡片就显示名称，移出或按下鼠标即收起。
 *
 * 只补鼠标这一条，触摸与手写笔不会产生 Enter / Exit，长按提示仍由卡片自己派发。
 * 显示用 [MutatePriority.UserInput]：悬停期间不触发 Tooltip 自带的超时，鼠标停在卡上
 * 名字就一直都在；移出后收起（与 miuix 内置的悬停手势一致，persistent 状态不收起）。
 * 按下即收起：桌面端单击会弹出道具详情弹层，提示不该继续浮在弹层上面。
 */
private fun Modifier.hoverTooltip(state: TooltipState): Modifier = pointerInput(state) {
    coroutineScope {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                if (event.changes.firstOrNull()?.type != PointerType.Mouse) continue
                when (event.type) {
                    PointerEventType.Enter -> launch { state.show(MutatePriority.UserInput) }
                    PointerEventType.Exit, PointerEventType.Press ->
                        if (!state.isPersistent) state.dismiss()
                    else -> {}
                }
            }
        }
    }
}
