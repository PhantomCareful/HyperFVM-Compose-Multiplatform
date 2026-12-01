package com.careful.hyperfvm.compose.component.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 标题两侧的分隔线：1dp 细线，颜色与 summary 文字一致。 */
private val LineThickness = 1.dp
private val LineGap = 12.dp

/**
 * 居中分节标题：左右各一条细线，把不同版块从视觉上分开。
 *
 * 与防御卡「各种数据」里的星级 / 品阶 / 技能标题同款（headline1 字号 + Medium +
 * onBackground）；充值活动的档位标题也用它，几个页面的版块分隔观感一致。
 *
 * [horizontalPadding] 按调用方的版心调整：卡片详情页的表格自带左右边距，
 * 充值页的网格贴着内容区排，所以默认不缩进。
 */
@Composable
fun LineSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 0.dp,
    verticalPadding: Dp = 8.dp,
) {
    val lineColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Line(color = lineColor)
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = LineGap),
            fontSize = MiuixTheme.textStyles.headline1.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onBackground,
            maxLines = 1,
        )
        Line(color = lineColor)
    }
}

/** 标题两侧的细分隔线：占满剩余宽度，与标题垂直居中。 */
@Composable
private fun RowScope.Line(color: Color) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(LineThickness)
            .background(color),
    )
}
