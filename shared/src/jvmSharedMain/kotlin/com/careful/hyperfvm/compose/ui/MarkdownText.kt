package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
 * `**粗体**` 与普通段落；空行仅用于断段。表格、图片、链接等后续卡用到再补，
 * 目前遇到会按普通段落原样显示。
 */
@Composable
fun MarkdownText(markdown: String, modifier: Modifier = Modifier) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> Text(
                    text = inlineMarkdown(block.text),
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
                        text = inlineMarkdown(block.text),
                        modifier = Modifier.weight(1f),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                is MarkdownBlock.Paragraph -> Text(
                    text = inlineMarkdown(block.text),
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

/** `**粗体**` 包成 Medium 字重；其余字符原样保留，包括正文里的 emoji。 */
private val BoldPattern = Regex("""\*\*(.+?)\*\*""")

private fun inlineMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    BoldPattern.findAll(text).forEach { match ->
        append(text, cursor, match.range.first)
        withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
            append(match.groupValues[1])
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) append(text, cursor, text.length)
}
