package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 小圆角底色标签。
 *
 * 道具查询里标道具类型、卡片属性弹层里标属性名，都用这一枚：
 * 配色跟着重要提示卡（TipsCard）走，miuix 静态色板下是 tertiaryContainer，
 * Monet 动态取色也统一落到 tertiary 系，两套主题都是「低饱和底色 + 同系深色文字」。
 *
 * 长文案（如「爱情徽章|5级」）单行截断；需要换行时把 [maxLines] 传大。
 */
@Composable
fun TagLabel(text: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MiuixTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MiuixTheme.textStyles.footnote1,
        color = MiuixTheme.colorScheme.onTertiaryContainer,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
