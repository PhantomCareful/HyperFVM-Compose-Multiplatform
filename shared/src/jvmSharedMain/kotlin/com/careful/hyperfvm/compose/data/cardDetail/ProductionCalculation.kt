package com.careful.hyperfvm.compose.data.cardDetail

import kotlin.math.floor

/**
 * 产火计算的全部输入。
 *
 * 火苗产量的公式只有一条：火苗单值先加真爱结晶与金卡援护的固定加值，乘食神谱的
 * 产量百分比，再乘产能增幅卡的增幅倍率（炎焱兔 / 防萤草灯笼二转），每一步向下取整，
 * 最后乘产火朵数得到一轮产量。
 *
 * [bonus] 里的火苗产量倍率与产火间隔减免都来自太阳饼这类食神谱：
 * 产量倍率乘在单值上（本文件的公式），间隔减免直接减星级表的产火间隔行（界面处理）。
 */
internal class ProductionInputs(
    /** 食神谱 / 图鉴算出的加成：这里只用 [CalculationBonus.productionScale]。 */
    val bonus: CalculationBonus,
    /** 真爱结晶的火苗产量固定加值（生产型结晶 0~16 级 +1~+15）；没有时为 0。 */
    val crystal: Double = 0.0,
    /** 金卡援护的火苗产量固定加值（阿波罗的援护表）；只有阿波罗有。 */
    val goldenSupport: Double = 0.0,
    /** 产能增幅卡的增幅倍率（炎焱兔 / 防萤草灯笼二转）；没挂拐时为 1。 */
    val amplifier: Double = 1.0,
) {
    /**
     * 有没有任何一项增益生效，决定技能表里的增幅列要不要换强调色。
     *
     * 只看固定加值与两个倍率：食神谱只开了产火间隔减免时，产量列不变、不点亮。
     */
    val hasBoost: Boolean
        get() = bonus.productionScale != 1.0 || crystal != 0.0 ||
            goldenSupport != 0.0 || amplifier != 1.0
}

/**
 * 一轮产量行在第 [level] 级技能下的增幅结果；缺格或这一行不是产量行时返回 null。
 *
 * [SkillSeries.productionCopies] 为 null 的行（火苗单值、准备时间）不出增幅列。
 */
internal fun amplifiedProductionAt(series: SkillSeries, level: Int, inputs: ProductionInputs): Int? {
    val copies = series.productionCopies ?: return null
    val raw = (series.values.getOrNull(level) as? StatValue.Num)?.value ?: return null
    return amplifiedProduction(raw, copies, inputs)
}

/**
 * 一轮产量的增幅结果。
 *
 * 单值由「一轮产量 ÷ 朵数」反推：一轮产量本来就是单值 × 朵数，不必再引一行单值
 * （咕咕鸡二转 130 火 ÷ 5 朵 = 26，与它的「二转单值」行一致）；
 * 单朵的增幅口径见 [amplifiedSingleValue]。
 *
 * 没有开任何加成时结果退回原始的一轮产量。
 */
internal fun amplifiedProduction(rawRound: Double, copies: Int, inputs: ProductionInputs): Int {
    require(copies > 0) { "产火朵数必须大于 0，实际 $copies" }
    return amplifiedSingleValue(rawRound / copies, inputs) * copies
}

/**
 * 增幅后的单朵火苗产量（不乘回朵数）。
 *
 * 计算顺序按游戏口径逐层走：
 * 1. 单值 + 真爱结晶 + 金卡援护；
 * 2. × 食神谱的产量倍率（太阳饼 25% / 30% / 35%），向下取整；
 * 3. × 产能增幅卡增幅倍率（炎焱兔 / 防萤草灯笼二转），向下取整。
 *
 * 炎焱兔的说明写的是「火苗单值×增幅倍率，结果向下取整」，第 3 步与它一致；
 * 防萤草灯笼二转「圣辉防萤草灯」固定 ×1.3，按同一口径乘在单值上。
 * 常规产火卡经 [amplifiedProduction] 复用它；储能产火卡（烈火虎）没有一轮产量
 * 技能行，直接用固定单朵值（[DefenseCard.productionSingle]）算，只展示在人话解释里。
 */
internal fun amplifiedSingleValue(rawSingle: Double, inputs: ProductionInputs): Int {
    val withFlat = rawSingle + inputs.crystal + inputs.goldenSupport
    val scaled = floor(withFlat * inputs.bonus.productionScale + 1e-9)
    return floor(scaled * inputs.amplifier + 1e-9).toInt()
}
