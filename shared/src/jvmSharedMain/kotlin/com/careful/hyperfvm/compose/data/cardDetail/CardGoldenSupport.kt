package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 金卡的「金卡援护」数据：两条轴说明 + 一张加值表。
 *
 * CSV 的 `support_1` 记两条轴（横轴 / 纵轴分别是哪张材料卡的技能等级），
 * `support_2` 是一张 Markdown 表格：第一行是列头（0~8），第一列是纵轴等级。
 *
 * 售后服务里只放两把滑杆（横轴 / 纵轴各一把）与当前加值，表格本身不给用户看；
 * 这里保持解析后的原样，取值由 [valueAt] 负责。
 *
 * 援护加值在攻击卡上直接加在总攻击力上（[AttackFactors.goldenSupport]），
 * 在产火卡（阿波罗神使）上加在火苗单值上；两把滑杆选完就并入对应的计算。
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

    /** 横轴的名字（去掉「横轴为」前缀），如「天秤座技能等级」。 */
    val horizontalLabel: String get() = axisNotes.getOrNull(0)?.removePrefix("横轴为").orEmpty()

    /** 纵轴的名字（去掉「纵轴为」前缀），如「双向水管技能等级」。 */
    val verticalLabel: String get() = axisNotes.getOrNull(1)?.removePrefix("纵轴为").orEmpty()

    /** 两轴的技能等级上限（表格是 0~8，最后一行 / 一列即上限）。 */
    val maxLevel: Int get() = maxOf(columnCount, rows.size) - 1

    /** 横轴 [horizontal]、纵轴 [vertical] 这一格的援护加值；缺格或不是数字时为 0。 */
    fun valueAt(horizontal: Int, vertical: Int): Double {
        val row = rows.getOrNull(vertical.coerceIn(0, rows.lastIndex)) ?: return 0.0
        return row.getOrNull(horizontal.coerceIn(0, columnCount - 1) + 1)?.toDoubleOrNull() ?: 0.0
    }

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
 * 金卡援护的两轴选择：横轴 / 纵轴各停在哪一级技能。
 *
 * 默认都停在 0 级（加值 0），玩家按自己材料卡的技能等级拖滑杆即可。
 */
internal data class GoldenSupportSelection(
    val horizontal: Int = 0,
    val vertical: Int = 0,
)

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
