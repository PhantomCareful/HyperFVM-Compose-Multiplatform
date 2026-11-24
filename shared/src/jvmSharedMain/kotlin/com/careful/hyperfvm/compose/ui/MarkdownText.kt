package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 附加说明的极简 Markdown 渲染。
 *
 * 只覆盖 CSV `additional_info` 里实际用到的语法：`## ` 标题、`- ` 列表、
 * `**强调**` 与普通段落；空行仅用于断段。表格、图片、链接等后续卡用到再补，
 * 目前遇到会按普通段落原样显示。
 */
@Composable
fun MarkdownText(markdown: String, modifier: Modifier = Modifier) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    // 强调色：正文里的 `**XXXX**` 与 `[XXXX]` 都换成这个颜色。
    val accent = MiuixTheme.colorScheme.primary
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> Text(
                    text = inlineMarkdown(block.text, accent),
                    modifier = Modifier.padding(top = if (block.level <= 2) 6.dp else 2.dp),
                    // 一级 / 二级标题用 title4，`###` 起降一档，跟正文拉开层次。
                    style = if (block.level <= 2) {
                        MiuixTheme.textStyles.title4
                    } else {
                        MiuixTheme.textStyles.headline2
                    },
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                )
                is MarkdownBlock.Bullet -> Row {
                    Text(
                        text = "•",
                        modifier = Modifier.width(14.dp),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                    Text(
                        text = inlineMarkdown(block.text, accent),
                        modifier = Modifier.weight(1f),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                is MarkdownBlock.Paragraph -> Text(
                    text = inlineMarkdown(block.text, accent),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
            }
        }
    }
}

/** 一个 Markdown 块：标题 / 列表项 / 段落。 */
private sealed interface MarkdownBlock {
    class Heading(val level: Int, val text: String) : MarkdownBlock
    class Bullet(val text: String) : MarkdownBlock
    class Paragraph(val text: String) : MarkdownBlock
}

/** 按行切块；空行只用于断段，不单独成块。 */
private fun parseMarkdown(markdown: String): List<MarkdownBlock> = buildList {
    markdown.lineSequence().forEach { raw ->
        val line = raw.trim()
        when {
            line.isEmpty() -> Unit
            line.startsWith("#") -> add(
                MarkdownBlock.Heading(
                    level = line.takeWhile { it == '#' }.length,
                    text = line.trimStart('#').trim(),
                ),
            )
            line == "-" || line.startsWith("- ") -> add(MarkdownBlock.Bullet(line.removePrefix("-").trim()))
            else -> add(MarkdownBlock.Paragraph(line))
        }
    }
}

/**
 * 人话解释的富文本：`[XXXX]` 与 `**XXXX**` 都是强调标记，展示时去掉标记、
 * 内文换成强调色（[MiuixTheme.colorScheme.primary]）。
 *
 * 数据层保留标记本身（CSV 原文、卡表里的解释文案都不改），只在渲染层统一处理，
 * 与 [MarkdownText] 对 `**` 的处理是同一套规则。
 */
@Composable
fun emphasizedText(text: String): AnnotatedString {
    val accent = MiuixTheme.colorScheme.primary
    return remember(text, accent) {
        buildAnnotatedString { appendEmphasized(text, accent) }
    }
}

/** 强调标记：Markdown 的 `**XXXX**` 与人话解释里的 `[XXXX]`，两种可以互相嵌套。 */
private val EmphasisPattern = Regex("""\*\*(.+?)\*\*|\[([^\[\]]+)]""")

/** 按 [EmphasisPattern] 拆段：普通文字原样追加，命中标记的内容去掉标记后包强调色。 */
private fun AnnotatedString.Builder.appendEmphasized(text: String, accent: Color) {
    var cursor = 0
    EmphasisPattern.findAll(text).forEach { match ->
        append(text, cursor, match.range.first)
        val inner = match.groups[1]?.value ?: match.groups[2]?.value.orEmpty()
        // 内层可能还套着另一种标记（如 `**[大地女神]**`），递归再拆一遍。
        withStyle(SpanStyle(color = accent)) { appendEmphasized(inner, accent) }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) append(text, cursor, text.length)
}

/** 行内 Markdown：`**强调**` 与人话解释的 `[XXXX]` 统一换成强调色。 */
private fun inlineMarkdown(text: String, accent: Color): AnnotatedString =
    buildAnnotatedString { appendEmphasized(text, accent) }
