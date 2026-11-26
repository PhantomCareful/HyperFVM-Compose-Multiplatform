package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/**
 * 卡片里次要文字（summary）行的不透明度：主文字用 `contentColor` 原色，摘要行用它的六成。
 *
 * 选中态整卡换 Important 底色时，摘要跟着卡片配套色一起变淡；未选中时也适用。
 * 增幅拐卡 chip 与强卡成功率计算器选择弹层里的选中卡都用这一档，两处主次关系保持一致。
 */
const val AppCardSummaryAlpha = 0.6f

/**
 * 全站统一的卡片。
 *
 * 卡片属于内容层的「轻透磨砂」语义，不跟随「柔光玻璃」主题风格切换：
 * OS4 的玻璃材质只用在顶栏、底栏、悬浮按钮与弹层这类浮在页面之上的控件上。
 * 所以这里直接落到 miuix 原生 [Card]，不再按主题风格分支。
 *
 * 参数与 miuix 的可点击版 [Card] 一一对应，调用方换名字即可。
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    colors: CardColors = CardDefaults.defaultColors(),
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        cornerRadius = cornerRadius,
        insideMargin = insideMargin,
        colors = colors,
        pressFeedbackType = pressFeedbackType,
        showIndication = showIndication,
        holdDownState = holdDownState,
        onClick = onClick,
        onLongPress = onLongPress,
        content = content,
    )
}
