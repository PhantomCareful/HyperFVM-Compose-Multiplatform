package com.careful.hyperfvm.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp

/**
 * 宽屏网格的布局结果：[columns] 是每行的卡片数，[sideGutter] 是内容栏两侧各留的空白。
 */
data class NaturalGridLayout(
    val columns: Int,
    val sideGutter: Dp,
)

/**
 * 按卡片的原始尺寸算每行能放几张。
 *
 * 卡片宽度固定为 [cardWidth]（由图片的原始像素加上卡内留白推出来），列数取
 * 「刚好放得下」的最大值，除不尽的宽度平分到两侧——卡片不会被拉宽，
 * 图片也就不会被强行放大失真。
 *
 * [minGutter] 是两侧至少留的空白（也是网格的基础边距）；可用宽度连一张卡
 * 都放不下时（极窄窗口）列数退化为 1，由网格把卡片等比压窄，不会溢出。
 */
fun naturalGridLayout(
    availableWidth: Dp,
    cardWidth: Dp,
    spacing: Dp,
    minGutter: Dp,
): NaturalGridLayout {
    val usable = (availableWidth - minGutter * 2).coerceAtLeast(cardWidth)
    val columns = ((usable + spacing) / (cardWidth + spacing)).toInt().coerceAtLeast(1)
    val contentWidth = cardWidth * columns + spacing * (columns - 1)
    val sideGutter = ((availableWidth - contentWidth) / 2).coerceAtLeast(minGutter)
    return NaturalGridLayout(columns = columns, sideGutter = sideGutter)
}

/**
 * 一行按原始尺寸摆满 [count] 张 [cardWidth] 的卡片时，内容需要的宽度。
 *
 * 上限是 [availableWidth]：放不满一行时返回自然宽度（居中块的标题横线就以此
 * 为宽，不横跨整行）；超过一行时返回可用宽度，由调用方换行。
 */
fun naturalRowWidth(
    count: Int,
    cardWidth: Dp,
    spacing: Dp,
    availableWidth: Dp,
): Dp {
    val columns = count.coerceAtLeast(1)
    val natural = cardWidth * columns + spacing * (columns - 1)
    return natural.coerceAtMost(availableWidth).coerceAtLeast(minOf(cardWidth, availableWidth))
}

/**
 * 是否使用「按原始尺寸排卡」的宽屏网格：手机横屏、平板（含竖屏）与桌面窗口为 true。
 *
 * 手机竖屏为 false，保持原有的固定列数——竖屏本来就放不下原始尺寸的卡片，
 * 卡片小于原图只是缩小展示，不会失真，与宽屏的放大问题不是一回事。
 */
@Composable
fun isWideGridLayout(): Boolean {
    val windowSize = LocalWindowInfo.current.containerSize
    return isTabletLayout() || windowSize.width > windowSize.height
}
