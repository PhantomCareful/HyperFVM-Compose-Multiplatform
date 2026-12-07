package com.careful.hyperfvm.compose.component.card

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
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
            // 内容边距与 BasicComponent 对齐：四边 16dp。
            modifier = Modifier.padding(BasicComponentDefaults.InsideMargin),
            color = colors.contentColor,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/**
 * 警告卡的标题 + 摘要版本：标题用 headline1 Medium、摘要用 body2，两行都染警告红。
 *
 * 详情页「基本资料」顶部的劝退提示用它：「劝退提示」固定作标题，CSV 里的提醒原文作摘要，
 * 不按 Markdown 渲染；版心交给 [BasicComponent]（四边 16dp），与页面里其它卡片对齐。
 * 卡片没有跳转目标，只保留按压反馈。
 */
@Composable
fun WarningCard(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    outerPadding: PaddingValues = WarningCardOuterPadding,
) {
    val colors = warningCardColors()
    // 标题与摘要都跟随警告色；禁用态用同一色（这张卡不会被禁用）。
    val contentColors = BasicComponentColors(colors.contentColor, colors.contentColor)
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(outerPadding),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 与 WarningCard(text) 一致：给一个空动作，才能让 Card 显示点击时的视觉反馈效果
        onClick = {},
        cornerRadius = 20.dp,
        colors = colors,
    ) {
        // 不传 onClick：点击域与按压反馈留在整卡上，BasicComponent 只负责版心与排版。
        BasicComponent(
            title = title,
            titleColor = contentColors,
            summary = summary,
            summaryColor = contentColors,
        )
    }
}
