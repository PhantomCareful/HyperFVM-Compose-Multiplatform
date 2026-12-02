package com.careful.hyperfvm.compose.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 筛选 / 排序切换后刷新结果区的过渡时长：旧结果淡出与新结果淡入同步进行。
 * 200ms 在实机上像闪了一下，500ms 才能看清「旧结果退场、新结果入场」的过程，
 * 又不至于拖沓；两份内容半透明叠在一起的时间也控制在这段时长内。
 */
private const val FilterCrossfadeMillis = 500

/**
 * 筛选 / 排序变化时的结果过渡：旧结果整体淡出，新结果整体淡入。
 *
 * 全站筛选页共用这一套过渡语言。[targetState] 传「决定这次结果长什么样」的
 * 筛选参数（年份集合、排序、性别、平台……），每次变化都会换一份内容实例：
 * 过渡期间新旧两份内容同时组合、各自按自己那份参数渲染，旧结果不会先闪成
 * 新数据的错位，新结果也不会带着旧的滚动位置出现。
 *
 * 内容里通常是一个 Lazy 列表，要按 [targetState] 自己 `rememberSaveable` 一份
 * 滚动状态（两份内容不能共享）；新结果从顶部开始——筛选后本就该从头看，
 * 调用方不必再单独处理「回顶」。
 *
 * 输入框的实时搜索不适用：每敲一个字符都会触发一次整体淡化，输入过程中画面
 * 会持续闪烁；搜索仍用列表项自身的增删位移动画（`animateItem`）。
 */
@Composable
fun <T> FilterCrossfade(
    targetState: T,
    modifier: Modifier = Modifier,
    label: String = "filterCrossfade",
    content: @Composable (T) -> Unit,
) {
    Crossfade(
        targetState = targetState,
        modifier = modifier,
        animationSpec = tween(FilterCrossfadeMillis),
        label = label,
    ) { content(it) }
}
