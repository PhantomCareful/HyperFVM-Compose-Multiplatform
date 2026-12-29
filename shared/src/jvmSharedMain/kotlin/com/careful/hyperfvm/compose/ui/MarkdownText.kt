package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.PackImage
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 附加说明的极简 Markdown 渲染。
 *
 * 只覆盖 CSV `additional_info` 里实际用到的语法：`## ` / `### ` 标题（`###` 起降一档）、`- ` 列表、
 * `**强调**`、`[文字](url)` 链接、普通段落与 `|` 表格（表头 + `:---:` 对齐行 + 数据行）；
 * 空行仅用于断段。链接点击交给 [onLinkClick] 处理：不传时（如导出图等静态场景）
 * 链接仍按强调色下划线展示，只是点不动；表格单元格支持整格图片标记 `![替代文字](图片id)`
 * （如梵天神使的复制位置表），按数据包大图渲染。
 *
 * 独占一行的图片标记 `![替代文字](地址)` 交给调用方提供的 [imageRenderer] 渲染（如更新日志的
 * 远程图片）；不传时直接忽略该图片块（卡片附加说明不使用独占行图片）。
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Unit)? = null,
    imageRenderer: (@Composable (alt: String, src: String) -> Unit)? = null,
) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    // 强调色：正文里的 `**XXXX**` 与 `[XXXX]` 都换成这个颜色。
    val accent = MiuixTheme.colorScheme.primary
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEachIndexed { index, block ->
            when (block) {
                is MarkdownBlock.Heading -> Text(
                    text = inlineMarkdown(block.text, accent, onLinkClick),
                    // 首块的标题顶上不额外留白，卡片上下边距才对称。
                    modifier = Modifier.padding(
                        top = when {
                            index == 0 -> 0.dp
                            block.level <= 2 -> 6.dp
                            else -> 2.dp
                        },
                    ),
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
                        text = inlineMarkdown(block.text, accent, onLinkClick),
                        modifier = Modifier.weight(1f),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                is MarkdownBlock.Paragraph -> Text(
                    text = inlineMarkdown(block.text, accent, onLinkClick),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
                is MarkdownBlock.Table -> MarkdownTable(block, accent, onLinkClick)
                // 没提供图片渲染器（如卡片附加说明）时忽略独占行图片块，不占位。
                is MarkdownBlock.Image -> if (imageRenderer != null) {
                    imageRenderer(block.alt, block.src)
                }
            }
        }
    }
}

/** 一个 Markdown 块：标题 / 列表项 / 段落 / 表格 / 独占一行的图片。 */
private sealed interface MarkdownBlock {
    class Heading(val level: Int, val text: String) : MarkdownBlock
    class Bullet(val text: String) : MarkdownBlock
    class Paragraph(val text: String) : MarkdownBlock

    class Table(
        val header: List<String>,
        val rows: List<List<String>>,
        val aligns: List<TableAlign>,
    ) : MarkdownBlock

    class Image(val alt: String, val src: String) : MarkdownBlock
}

/** 表格列的对齐方式，来自 Markdown 对齐行（如 `:---:`）；缺省左对齐。 */
private enum class TableAlign {
    Start, Center, End;

    fun toTextAlign(): TextAlign = when (this) {
        Start -> TextAlign.Start
        Center -> TextAlign.Center
        End -> TextAlign.End
    }
}

/** 对齐行的单元格：至少一道横线，两侧可选冒号。 */
private val TableAlignCellPattern = Regex(""":?-{1,}:?""")

/** 表格单元格的整格图片标记：`![替代文字](图片id)`，替代文字可为空。 */
private val TableImageCellPattern = Regex("""!\[([^\[\]]*)]\(([^)\s]+)\)""")

/** 独占一行的图片标记：`![替代文字](地址)`，地址后可选标题（会被忽略）。 */
private val MarkdownImageLinePattern = Regex("""!\[([^\[\]]*)]\(([^)\s]+)(?:\s+"[^"]*")?\)""")

/** 表格图片格的固定行高：大图比例约 200×175，在列宽内居中铺开。 */
private val TableImageRowHeight = 80.dp

/** 从附加说明 Markdown 里收集图片标记的图片 id（导出图预热用）。 */
internal fun markdownImageIds(markdown: String): List<String> =
    TableImageCellPattern.findAll(markdown).map { it.groupValues[2] }.toList()

/** 按行切块；空行只用于断段，不单独成块。表格是连续以 `|` 开头的行。 */
private fun parseMarkdown(markdown: String): List<MarkdownBlock> = buildList {
    val lines = markdown.lineSequence().map { it.trim() }.toList()
    var index = 0
    while (index < lines.size) {
        val line = lines[index]
        when {
            line.isEmpty() -> index++
            line.startsWith("#") -> {
                add(
                    MarkdownBlock.Heading(
                        level = line.takeWhile { it == '#' }.length,
                        text = line.trimStart('#').trim(),
                    ),
                )
                index++
            }
            line.startsWith("|") -> {
                val tableLines = mutableListOf<String>()
                while (index < lines.size && lines[index].startsWith("|")) {
                    tableLines += lines[index]
                    index++
                }
                add(parseTable(tableLines))
            }
            line == "-" || line.startsWith("- ") -> {
                add(MarkdownBlock.Bullet(line.removePrefix("-").trim()))
                index++
            }
            else -> {
                val image = MarkdownImageLinePattern.matchEntire(line)
                if (image != null) {
                    add(MarkdownBlock.Image(image.groupValues[1], image.groupValues[2]))
                } else {
                    add(MarkdownBlock.Paragraph(line))
                }
                index++
            }
        }
    }
}

/**
 * 解析一组连续的表格行：首行是表头，第二行若是全由 `:?-+:?` 组成的对齐行就取对齐方式，
 * 其余每行是一行数据。数据行按表头列数补齐或截断，列数始终一致。
 */
private fun parseTable(tableLines: List<String>): MarkdownBlock.Table {
    val header = tableCells(tableLines.first())
    val rest = tableLines.drop(1)
    val alignCells = rest.firstOrNull()
        ?.let(::tableCells)
        ?.takeIf { cells -> cells.isNotEmpty() && cells.all { TableAlignCellPattern.matches(it) } }
    val aligns = header.indices.map { column ->
        val cell = alignCells?.getOrNull(column).orEmpty()
        when {
            cell.startsWith(":") && cell.endsWith(":") -> TableAlign.Center
            cell.endsWith(":") -> TableAlign.End
            else -> TableAlign.Start
        }
    }
    val dataLines = if (alignCells != null) rest.drop(1) else rest
    val rows = dataLines.map { line ->
        val cells = tableCells(line)
        List(header.size) { column -> cells.getOrElse(column) { "" } }
    }
    return MarkdownBlock.Table(header = header, rows = rows, aligns = aligns)
}

/** 把一行 `|a|b|` 拆成单元格文本，去掉首尾竖线并 trim 每格。 */
private fun tableCells(line: String): List<String> =
    line.removePrefix("|").removeSuffix("|").split('|').map { it.trim() }

/** 把一张表格画成圆角边框网格：表头加粗，行间横线、列间竖线各一道。 */
@Composable
private fun MarkdownTable(
    table: MarkdownBlock.Table,
    accent: Color,
    onLinkClick: ((String) -> Unit)?,
) {
    val shape = RoundedCornerShape(10.dp)
    val lineColor = MiuixTheme.colorScheme.onSurfaceContainerVariant.copy(alpha = 0.2f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, lineColor, shape),
    ) {
        MarkdownTableRow(
            cells = table.header,
            aligns = table.aligns,
            accent = accent,
            header = true,
            lineColor = lineColor,
            onLinkClick = onLinkClick,
        )
        table.rows.forEach { row ->
            HorizontalDivider(modifier = Modifier.fillMaxWidth(), color = lineColor)
            MarkdownTableRow(
                cells = row,
                aligns = table.aligns,
                accent = accent,
                header = false,
                lineColor = lineColor,
                onLinkClick = onLinkClick,
            )
        }
    }
}

/** 表格的一行：各格均分宽度，格与格之间夹一条竖线；行高按内容最高的那格对齐。 */
@Composable
private fun MarkdownTableRow(
    cells: List<String>,
    aligns: List<TableAlign>,
    accent: Color,
    header: Boolean,
    lineColor: Color,
    onLinkClick: ((String) -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        cells.forEachIndexed { column, cell ->
            if (column > 0) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(lineColor),
                )
            }
            val image = TableImageCellPattern.matchEntire(cell)
            if (image != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(TableImageRowHeight)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PackImage(
                        id = image.groupValues[2],
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = image.groupValues[1].ifEmpty { null },
                        contentScale = ContentScale.Fit,
                    )
                }
            } else {
                Text(
                    text = inlineMarkdown(cell, accent, onLinkClick),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = if (header) FontWeight.Medium else FontWeight.Normal,
                    color = if (header) {
                        MiuixTheme.colorScheme.onSurfaceContainer
                    } else {
                        MiuixTheme.colorScheme.onSurfaceContainerVariant
                    },
                    textAlign = aligns.getOrElse(column) { TableAlign.Start }.toTextAlign(),
                )
            }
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

/** 链接标记：`[文字](url)`，优先于「人话解释」里同形的 `[强调]` 处理。 */
private val LinkPattern = Regex("""\[([^\[\]]+)]\(([^)]+)\)""")

/**
 * 行内 Markdown：`**强调**` 与人话解释的 `[XXXX]` 换成强调色，`[文字](url)` 画成可点链接。
 *
 * 链接文字仍可套 `**强调**` 之类的行内标记；[onLinkClick] 为空时只画样式、不响应点击。
 */
private fun inlineMarkdown(
    text: String,
    accent: Color,
    onLinkClick: ((String) -> Unit)?,
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    LinkPattern.findAll(text).forEach { match ->
        if (match.range.first > cursor) appendEmphasized(text.substring(cursor, match.range.first), accent)
        appendLink(
            label = match.groupValues[1],
            url = match.groupValues[2],
            accent = accent,
            onLinkClick = onLinkClick,
        )
        cursor = match.range.last + 1
    }
    if (cursor < text.length) appendEmphasized(text.substring(cursor), accent)
}

/** 把 `[文字](url)` 画成强调色带下划线的链接，点击时把 url 交给 [onLinkClick]。 */
private fun AnnotatedString.Builder.appendLink(
    label: String,
    url: String,
    accent: Color,
    onLinkClick: ((String) -> Unit)?,
) {
    val link = LinkAnnotation.Clickable(
        tag = url,
        styles = TextLinkStyles(
            style = SpanStyle(color = accent, textDecoration = TextDecoration.Underline),
        ),
        linkInteractionListener = { onLinkClick?.invoke(url) },
    )
    withLink(link) { appendEmphasized(label, accent) }
}
