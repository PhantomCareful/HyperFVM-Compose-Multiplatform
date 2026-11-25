package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 金卡的「金卡援护」数据：两条轴说明 + 一张加值表。
 *
 * CSV 的 `support_1` 记两条轴（横轴 / 纵轴分别是哪张材料卡的技能等级），
 * `support_2` 是一张 Markdown 表格：第一行是列头（0~8），第一列是纵轴等级。
 * 表格按行拆开存，「各种数据」页用与星级表同一套单元格表渲染——项目里的
 * Markdown 渲染器不支持表格，直接铺 Markdown 会只剩一行行竖线。
 *
 * 援护加值在游戏里直接加在总攻击力上（[AttackFactors.goldenSupport]），
 * 但要先知道两张材料卡各自的技能等级；两把选择器还没做，所以目前只展示、不并入计算。
 */
internal class CardGoldenSupport(
    /** 两条轴说明，如「横轴为天秤座技能等级」。 */
    val axisNotes: List<String>,
    /** 列头：第一格是左上角（空串），其后是横轴 0~8 的等级文字。 */
    val header: List<String>,
    /** 每一行：第一格是纵轴等级文字，其后是各横轴等级下的援护加值。 */
    val rows: List<List<String>>,
) {
    /** 数据列的列数（9 列对应技能等级 0~8）。 */
    val columnCount: Int get() = header.size - 1

    /** 行首的纵轴等级文字。 */
    val rowLabels: List<String> get() = rows.map { it.first() }

    init {
        require(header.size >= 2) { "金卡援护表至少要有一列数据" }
        require(rows.isNotEmpty()) { "金卡援护表至少要有一行数据" }
        require(rows.all { it.size == header.size }) {
            "金卡援护表的每一行都必须与列头同宽：列头 ${header.size} 格，" +
                "实际 ${rows.map { it.size }} 格"
        }
    }
}

/**
 * 把 CSV `support_2` 的 Markdown 表格解析成 [CardGoldenSupport]。
 *
 * 只认这一种形态（`| |0|1|…|` 列头 + `|:---:|` 对齐行 + 数据行），解析失败直接抛出：
 * 数据是写死的，写错应该在第一次打开这张卡时就炸出来，而不是画一张对不上的表。
 */
internal fun goldenSupport(axisNotes: List<String>, markdown: String): CardGoldenSupport {
    val cells = markdown.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { line ->
            require(line.startsWith("|") && line.endsWith("|")) { "金卡援护表必须是 Markdown 表格：$line" }
            line.trim('|').split('|').map { cell -> cell.trim() }
        }
    val header = cells.firstOrNull() ?: error("金卡援护表为空")
    val rows = cells.drop(1).filterNot { row -> isAlignmentRow(row) }
    return CardGoldenSupport(axisNotes = axisNotes, header = header, rows = rows)
}

/** Markdown 表格的对齐行（`|:---:|:---:|`）：整行每格都只有冒号和横线。 */
private fun isAlignmentRow(row: List<String>): Boolean =
    row.isNotEmpty() && row.all { cell -> cell.isNotEmpty() && cell.all { it == '-' || it == ':' } }
