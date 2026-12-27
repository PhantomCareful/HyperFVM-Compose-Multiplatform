package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind

/** 金卡 / 星座卡 / 生肖卡的分解兑换表里固定的技能书行数。 */
private const val SkillBookCount = 4

private const val FormGroupTitle = "卡片本体"
private const val SkillBookGroupTitle = "技能书"

/** 数据里不存在的物品（未开放形态 / 凭证等）统一用这个占位图 id。 */
internal const val DecomposePlaceholderImage = "card_data_x"

/**
 * 分解兑换计算器里的一行可选物品。
 *
 * [index] 与 [CardDecompose.entries] 下标一致，用来在勾选位掩码里记这一行；
 * [decompose] / [exchange] 为 0 表示这一行在对应子页里不可选（多选框与整行禁用）。
 * [image] 直接用数据里的物品图：数据本身用 `card_data_x` 占位的行（不存在的物品）才显示占位图，
 * 有实际图片的行即使当前子页不可选也照常显示实际图片。
 */
internal data class DecomposeCalculatorItem(
    val index: Int,
    val label: String,
    val image: String,
    /** 分解可得数量；0 表示不可分解。 */
    val decompose: Int,
    /** 兑换所需数量；0 表示不可兑换。 */
    val exchange: Int,
    /** 是否是卡片本体形态图（「卡片本体」组）：按数据包原始尺寸 40×50 展示，不缩进 40dp 方框。 */
    val isCardForm: Boolean,
)

/** 计算器里的一组：一个 SmallTitle + 一张分组卡。 */
internal data class DecomposeCalculatorGroup(
    val title: String,
    val items: List<DecomposeCalculatorItem>,
)

/**
 * 把一张卡的分解兑换表拆成计算器的分组：卡片本体 → 技能书 → 各转职凭证（A/B/C 合成一组）→ 进化凭证。
 *
 * 行结构与 DecomposeTables.kt 的模板一致：前 forms.size 行是本体，紧跟 4 行技能书，
 * 其余按「X转凭证」前缀分组（凭证行的展示名自带 A/B/C 后缀，分组时把后缀去掉）。
 */
internal fun decomposeCalculatorGroups(card: DefenseCard): List<DecomposeCalculatorGroup> {
    val decompose = card.decompose ?: return emptyList()
    val formCount = card.forms.size.coerceAtMost(decompose.entries.size)
    val items = decompose.entries.mapIndexed { index, entry ->
        DecomposeCalculatorItem(
            index = index,
            label = decompose.labels.getOrElse(index) { "" },
            image = entry.image,
            decompose = entry.decompose,
            exchange = entry.exchange,
            isCardForm = index < formCount,
        )
    }
    val skillEnd = (formCount + SkillBookCount).coerceAtMost(items.size)
    val groups = mutableListOf<DecomposeCalculatorGroup>()
    if (formCount > 0) {
        groups += DecomposeCalculatorGroup(FormGroupTitle, items.subList(0, formCount).toList())
    }
    if (skillEnd > formCount) {
        groups += DecomposeCalculatorGroup(SkillBookGroupTitle, items.subList(formCount, skillEnd).toList())
    }
    val transferGroups = LinkedHashMap<String, MutableList<DecomposeCalculatorItem>>()
    for (index in skillEnd until items.size) {
        val item = items[index]
        transferGroups.getOrPut(transferGroupTitle(item.label)) { mutableListOf() }.add(item)
    }
    transferGroups.forEach { (title, groupItems) ->
        groups += DecomposeCalculatorGroup(title, groupItems)
    }
    return groups
}

/** 凭证行的分组名：「三转凭证A」→「三转凭证」；没有「凭证」二字时原样返回。 */
private fun transferGroupTitle(label: String): String {
    val marker = label.indexOf("凭证")
    return if (marker >= 0) label.substring(0, marker) + "凭证" else label
}

/**
 * 计算结果副标题里的货币名称，按玩家口径叫法：星座卡「星座水晶」、生肖卡「生肖宝珠」、金卡「神谕之石」。
 *
 * 数据里星座卡的 currency 写「星座碎片」，与游戏内道具名不同，界面统一用「星座水晶」，
 * 所以按卡种取展示名，而不是直接用 [CardDecompose.currency]。
 */
internal fun decomposeCurrencyName(kind: CardKind): String = when (kind) {
    CardKind.Constellation -> "星座水晶"
    CardKind.Zodiac -> "生肖宝珠"
    CardKind.Golden -> "神谕之石"
    else -> "道具"
}

/** 卡片详情页入口左侧的货币图：星座水晶 / 生肖宝珠 / 神谕之石；其它卡种没有计算器入口。 */
internal fun decomposeCurrencyIcon(kind: CardKind): String? = when (kind) {
    CardKind.Constellation -> "yellow_crystal"
    CardKind.Zodiac -> "animal_pearl"
    CardKind.Golden -> "god_stone"
    else -> null
}
