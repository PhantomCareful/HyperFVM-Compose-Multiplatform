package com.careful.hyperfvm.compose.component.card

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** [WarningCard] 的默认外边距：左右 12dp、底部 12dp，即页面里卡片之间的标准间距。 */
val WarningCardOuterPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp)

/**
 * 警告卡（WarningCard）：勘误预警等需要醒目红提示的场景，配色见 [warningCardColors]。
 *
 * 名字来自它第一次使用的「勘误警告」卡：淡粉底 + 亮红字，对应 Java 版用
 * `colorErrorContainer` 的那张卡。
 * 概率公示（目录、详情）与食神谱详情的勘误提示共用；卡片默认不跳转，只保留按压反馈，
 * 需要提示的调用方通过 [onClick] 传入动作。
 * [outerPadding] 的约定与 [TipsCard] 一致：已经自带内容边距的容器传 `PaddingValues(0.dp)`
 * 避免双重缩进。
 */
@Composable
fun WarningCard(
    text: String,
    modifier: Modifier = Modifier,
    outerPadding: PaddingValues = WarningCardOuterPadding,
    onClick: () -> Unit = {},
) {
    val colors = warningCardColors()
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(outerPadding),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // showIndication = true，同时要给一个 onClick 事件，才能让 Card 显示点击时的视觉反馈效果
        onClick = onClick,
        cornerRadius = 20.dp,
        colors = colors,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            color = colors.contentColor,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}
