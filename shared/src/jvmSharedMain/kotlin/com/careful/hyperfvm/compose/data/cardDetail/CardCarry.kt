package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 国王小笼包的专属规则：往体内塞一张小笼包，单发攻击力变成「自身攻击力 + 填入的小笼包攻击力」。
 *
 * 游戏里是直接把（三向）小笼包放进（三向）国王小笼包体内，所以被承载卡吃不到任何拐卡增幅，
 * 只有它自己的星级与食神谱 / 图鉴加成生效。售后服务里一节「承载」：一个开关加一把
 * 星级滑杆，被承载卡的总攻击力在国王的增幅攻击力之后整体加上。
 *
 * 长按售后服务里的说明行可以打开被承载卡自己的售后服务（拐卡小节留空），细调它的
 * 食神谱 / 结晶；滑杆标题里的附加攻击力跟着这些选择走。
 */
internal class CardCarry(
    /** 被承载的那张卡（小笼包 / 三向小笼包）。 */
    val card: DefenseCard,
    /** 售后服务里说明行的标题，如「小笼包」。 */
    val title: String,
    /** 售后服务里说明行的摘要，写清这条规则的算法。 */
    val summary: String,
)

/**
 * 「承载」小节的开关与滑杆状态。
 *
 * 默认关、滑杆停在 0 星；打开后附加攻击力才计入国王的增幅攻击力。
 */
internal data class CarrySelection(
    val enabled: Boolean = false,
    /** 滑杆位置：被承载卡自己的星级（0~16），与星级表同一套下标。 */
    val star: Int = 0,
)

/**
 * 被承载卡在 [star] 星、加上 [adjustment] 选出的非拐卡增幅之后的总攻击力。
 *
 * 只走内部四段（食神谱 / 结晶 / 图鉴），不乘任何拐卡倍率——（三向）小笼包直接放在
 * （三向）国王小笼包体内，碰不到外面的拐。取第一条攻击力行；没有攻击力行或这一档
 * 没有数据时返回 0。
 *
 * 总攻击力与星级表的内部一段同一口径（[computeAttack] 的 `total`）：金卡援护、品阶
 * 附加这类被承载卡用不上的段直接不传，等价于不参与计算。
 */
internal fun DefenseCard.carriedAttack(
    star: Int,
    adjustment: AmplifierAdjustment = AmplifierAdjustment(),
): Int {
    val row = blocks.filter { it.kind == StatKind.Attack }.flatMap { it.rows }.firstOrNull() ?: return 0
    val base = (row.values.getOrNull(star) as? StatValue.Num)?.value ?: return 0
    val bonus = calculationSources().calculationBonus(adjustment.enabled)
    return computeAttack(
        AttackFactors(
            base = base,
            cookery = bonus.cookeryAttack,
            crystal = crystal?.attackScaleAt(adjustment.crystal) ?: 1.0,
            collection = bonus.collectionAttack,
        ),
    ).total
}
