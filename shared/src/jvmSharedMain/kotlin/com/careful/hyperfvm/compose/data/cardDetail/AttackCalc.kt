package com.careful.hyperfvm.compose.data.cardDetail

import kotlin.math.floor

/**
 * 一次攻击力计算的输入。
 *
 * 字段分成两组，与游戏内的两段公式一一对应：
 * - 内部：[base] ~ [weaponGem]，算出来的是「总攻击力」；
 * - 外部：[listAmplifier] ~ [universal]，把总攻击力换成增幅攻击力。
 *
 * 缺项时取默认值即等价于「不参与计算」：乘法位默认 1，加法位默认 0。
 * 拉满的 Slider、空着的下拉，都只是不 copy 对应字段而已。
 */
internal data class AttackFactors(
    /** 基础攻击力 × 自身叠加倍率：数据表里对应星级的那一格，调用方已乘过叠加倍率。 */
    val base: Double,
    /** 品阶附加攻击力，融合卡才有。 */
    val tierBonus: Double = 0.0,
    /** 食神谱增幅，倍率。 */
    val cookery: Double = 1.0,
    /** 真爱结晶增幅，倍率。 */
    val crystal: Double = 1.0,
    /** 图鉴增幅，倍率。 */
    val collection: Double = 1.0,
    /** 金卡援护，固定加值（按位置取表）。 */
    val goldenSupport: Double = 0.0,
    /**
     * 副武器增伤宝石倍率：房主 × 房客，同一把副武器的多颗宝石逐颗连乘。
     *
     * 乘在总攻击力上：内部段的最后一段乘法（金卡援护之后），对应游戏内
     * `m_AttackBuffsTotalRate`——所有宝石的 (1 + 增幅) 连乘成这一个倍率，乘完只向下取整一次。
     * 没有携带宝石时是 1.0，不计入。
     */
    val weaponGem: Double = 1.0,
    /** 名单类增幅卡倍率（追踪 / 五向 / 喷壶 / 固定轨迹 / 产能）。 */
    val listAmplifier: Double = 1.0,
    /** 反弹类增伤，固定加值。 */
    val rebound: Double = 0.0,
    /** 子弹类增幅卡倍率（平射 / 投掷）。 */
    val bulletAmplifier: Double = 1.0,
    /** 全能增幅的附加比例：以总攻击力为基数在最后多算一份，不乘进前面的链条。 */
    val universal: Double = 0.0,
)

/**
 * 计算结果的两种攻击力。
 *
 * [total] 是内部算完的总攻击力，它只是外部计算的基数；
 * [final] 是增幅攻击力，即真正打在怪身上的数值，也是「各种数据」页展示的那一列。
 */
internal class AttackResult(val total: Int, val final: Int)

/**
 * 一条输出。同时产出多种子弹的卡（五向 + 平射、平射 + 投掷）会得到多条：
 * 每条用不同的 [AttackFactors]（换掉对应的增幅倍率）各算一次即可，[label] 标明是哪一路。
 */
internal class AttackOutput(val label: String, val result: AttackResult)

/**
 * 按游戏内的两段公式计算攻击力。
 *
 * 内部：总攻击力 = ((基础攻击力 × 自身叠加倍率 + 品阶附加攻击力) × 食神谱 × 结晶 × 图鉴 + 金卡援护) × 副武器宝石倍率
 * 外部：(总攻击力 × 名单类 + 反弹) × 子弹类 + 总攻击力 × 全能增幅 = 增幅攻击力
 *
 * 每算完一步都向下取整一次——这不是取巧，是游戏内的实际行为：
 * 1.5 倍与 1.65 倍两段乘完的中间值都要先落地成整数，直接合并成一个 2.475 会差出几点。
 */
internal fun computeAttack(factors: AttackFactors): AttackResult {
    var v = floorToInt(factors.base + factors.tierBonus)
    v = floorToInt(v * factors.cookery)
    v = floorToInt(v * factors.crystal)
    v = floorToInt(v * factors.collection)
    v = floorToInt(v + factors.goldenSupport)
    v = floorToInt(v * factors.weaponGem)
    val total = v
    v = floorToInt(v * factors.listAmplifier)
    v = floorToInt(v + factors.rebound)
    v = floorToInt(v * factors.bulletAmplifier)
    v = floorToInt(v + total * factors.universal)
    return AttackResult(total = total, final = v)
}

/**
 * 向下取整，带一个极小的容差。
 *
 * 二进制浮点存不下 2.3 这类小数（`2.3 * 100` 会算出 `229.99999999999997`），
 * 直接 floor 会白掉一整点。加 1e-9 对攻击力量级（最多几十万）完全无感，
 * 又能吃掉这点误差。
 */
private fun floorToInt(value: Double): Int = floor(value + 1e-9).toInt()
