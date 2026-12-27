package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.bubbleBackgroundColor
import com.careful.hyperfvm.compose.component.card.bubbleContentColor
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 小圆角底色标签，默认就是 Card 规范里的「气泡」样式（[bubbleBackgroundColor] / [bubbleContentColor]）。
 *
 * 道具查询里标道具类型、防御卡详情页「人话解释」的每一条标题，
 * 都用这一枚：低饱和 tertiaryContainer 底 + 同系深色文字，Monet 与静态色板都跟着主题走。
 *
 * 需要别的语义时用 [containerColor] / [contentColor] 换色（如商城抢购「已绑定」用 WarningCard 配色），
 * 圆角与内边距不变；不要让调用点自己拼一份标签背景。
 *
 * 长文案（如「爱情徽章|5级」）单行截断；需要换行时把 [maxLines] 传大。
 * 整排展示、自动换行用 [BubbleTags]。
 */
@Composable
fun TagLabel(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    containerColor: Color = bubbleBackgroundColor(),
    contentColor: Color = bubbleContentColor(),
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MiuixTheme.textStyles.footnote1,
        color = contentColor,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * 一排气泡标签：每枚都是默认配色的 [TagLabel]（[bubbleBackgroundColor] / [bubbleContentColor]），
 * 与内容直达的入口气泡同色；同一行放不下时自动折行，标签之间与折行后的行间都留 4dp，
 * 宽屏时多枚标签会并排在同一行。
 *
 * [tags] 为空时整块不占位（调用方给的 modifier 也不会生效），调用点不用再包一层 if。
 */
@Composable
fun BubbleTags(
    tags: List<String>,
    modifier: Modifier = Modifier,
) {
    if (tags.isEmpty()) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tags.forEach { tag ->
            TagLabel(text = tag)
        }
    }
}
