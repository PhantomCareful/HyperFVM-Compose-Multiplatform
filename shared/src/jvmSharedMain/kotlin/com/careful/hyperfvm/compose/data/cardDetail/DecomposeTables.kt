package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 分解兑换表的三套模板：金卡、星座卡、生肖卡。
 *
 * 各卡种的行结构是固定的，展示用的道具类型由模板按行补齐，卡数据里只写图与两个数量：
 * - 金卡：本体 4 形态 + 4 本技能书 + 三 / 四 / 终转凭证 9 张 + 进化凭证，共 18 行；
 * - 星座卡：本体 3 形态 + 4 本技能书 + 一转凭证 2 张 + 二转凭证 3 张，共 12 行；
 * - 生肖卡：与星座卡同构，共 12 行。
 *
 * 本体行的图必须与 [CardForm] 一一对应（顺序一致），展示名直接取形态的阶段。
 */
private val SkillBookLabels = listOf("初级技能书", "高级技能书", "终极技能书", "究极技能书")

private val GoldenLabels = SkillBookLabels + listOf(
    "三转凭证A", "三转凭证B", "三转凭证C",
    "四转凭证A", "四转凭证B", "四转凭证C",
    "终转凭证A", "终转凭证B", "终转凭证C",
    "进化凭证",
)

private val MinorLabels = SkillBookLabels + listOf(
    "一转凭证A", "一转凭证B",
    "二转凭证A", "二转凭证B", "二转凭证C",
)

/** 金卡分解兑换表：本体 4 形态 + 4 本技能书 + 9 张凭证 + 进化凭证。 */
internal fun goldenDecompose(
    currency: String,
    forms: List<CardForm>,
    entries: List<DecomposeEntry>,
): CardDecompose = decomposeTable(currency, forms, GoldenLabels, entries)

/** 星座卡分解兑换表：本体 3 形态 + 4 本技能书 + 一转 2 张 + 二转 3 张凭证。 */
internal fun constellationDecompose(
    currency: String,
    forms: List<CardForm>,
    entries: List<DecomposeEntry>,
): CardDecompose = decomposeTable(currency, forms, MinorLabels, entries)

/** 生肖卡分解兑换表：与星座卡同构。 */
internal fun zodiacDecompose(
    currency: String,
    forms: List<CardForm>,
    entries: List<DecomposeEntry>,
): CardDecompose = decomposeTable(currency, forms, MinorLabels, entries)

/** 校验行数与本体图片顺序，再按行拼展示名：本体行取形态阶段，其余取卡种模板。 */
private fun decomposeTable(
    currency: String,
    forms: List<CardForm>,
    labels: List<String>,
    entries: List<DecomposeEntry>,
): CardDecompose {
    require(entries.size == forms.size + labels.size) {
        "分解兑换表行数与卡种模板不符：需要 ${forms.size + labels.size} 行，实际 ${entries.size} 行"
    }
    require(entries.take(forms.size).map { it.image } == forms.map { it.image }) {
        "分解兑换表前 ${forms.size} 行必须是卡本体的形态图，且顺序与 forms 一致"
    }
    return CardDecompose(
        currency = currency,
        entries = entries,
        labels = forms.map { it.stage.label } + labels,
    )
}
