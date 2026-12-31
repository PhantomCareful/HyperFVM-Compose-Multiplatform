package com.careful.hyperfvm.compose.component.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.GameCardImage
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardCatalog.DefenseCard
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.BubbleTags
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 卡片文字与右侧卡图之间的间距（BasicComponent 的 start/center/end 间距）。 */
private val CardActionSpacing = 8.dp

/**
 * 一张防御卡：左侧主名（+ 其余形态名），右侧按顺序排全部卡图，第二行可选一排气泡标签。
 *
 * 排版参照 `BasicComponent`：16dp insideMargin、headline1 Medium 标题、body2 摘要、
 * 文字区与右侧卡图之间 8dp 间距。防御卡全能数据库、食神谱与增幅名单共用本组件，
 * 几处的卡片布局因此始终一致。
 *
 * @param colors 卡片配色；各场景底色不同由调用方传入。
 * @param tags 可选的气泡标签（增幅名单里的形态限定 / 固定倍率），单独占整卡第二行、排在
 *   标题 / 形态名与右侧卡图之下；整卡宽度自动折行，宽屏时多枚标签并排在同一行；空表不占位。
 * @param onClick 点击动作；默认只为按压反馈保留空实现（只需展示的场景）。
 * @param gameAssets 为 true 时右侧卡图直读官方 CDN 的游戏小图（[GameCardImage]），
 *   不依赖 App 数据包（福利打卡本期新卡使用）。
 */
@Composable
internal fun DefenseCardRow(
    card: DefenseCard,
    modifier: Modifier = Modifier,
    colors: CardColors = CardDefaults.defaultColors(),
    tags: List<String> = emptyList(),
    onClick: () -> Unit = {},
    gameAssets: Boolean = false,
) {
    val alias = remember(card) { card.aliasText }
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        insideMargin = BasicComponentDefaults.InsideMargin,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        colors = colors,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.primaryName,
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (alias.isNotEmpty()) {
                    Text(
                        text = alias,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(CardActionSpacing))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                card.forms.forEach { form ->
                    if (gameAssets) {
                        GameCardImage(
                            id = form.image,
                            modifier = Modifier.size(width = 40.dp, height = 50.dp),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        PackImage(
                            id = form.image,
                            modifier = Modifier.size(width = 40.dp, height = 50.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
        }
        // 第二行：整卡宽度的一排气泡标签（形态限定 / 固定倍率），宽屏时多枚可并排在同一行。
        BubbleTags(
            tags = tags,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
