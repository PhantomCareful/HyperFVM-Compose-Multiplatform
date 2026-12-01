package com.careful.hyperfvm.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.basic.TooltipState
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope

/**
 * 全站统一的道具名称提示：Tooltip 只负责显示，长按手势交给卡片自己派发。
 *
 * `enabled = false` 关掉 Tooltip 自带的输入处理，卡片才能同时保留「长按看名字、
 * 单击看详情」两种手势（周氪、兑换清单、套装合集与扭蛋奖励清单都走这一份）。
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
        modifier = modifier,
        content = content,
    )
}
