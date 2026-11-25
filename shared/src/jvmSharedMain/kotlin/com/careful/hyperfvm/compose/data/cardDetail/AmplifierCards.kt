package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.data.cardDetail.cards.AsterEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.AuroraEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.BlueberrySignalTowerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CactusGrillCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CauldronSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.EnergyCatCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FirePotCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FlameRabbitCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FloatingTeaCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FruitTowerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.LokiEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.MusicBoxHorseCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.PigBoosterCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.TaurusElfCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WarmStovePupCard

/**
 * 名单口径统一的四类增幅卡：平射 / 投掷 / 固定轨迹 / 产能。
 *
 * 攻击卡做「售后服务」时，只需要知道自己吃哪一类增幅，就能按类别一次取到整组候选，
 * 不必在每张攻击卡里重复抄一遍拐卡名单：
 * - 平射 / 投掷 是子弹类增幅，按子弹弹道整类生效；
 * - 固定轨迹 / 产能 是名单类增幅，按卡片类别整类生效。
 *
 * 追踪 / 五向 / 喷壶 / 全能 / 反弹不在这里分组——它们的增幅名单在每张卡之间都有
 * 细微差别（限定形态、限定弹道、只认某几张卡），仍由攻击卡自己的
 * [DefenseCard.amplifierSlots] 逐张声明。
 */
internal object AmplifierCards {

    /**
     * 平射增幅卡。
     *
     * 能量喵同时有平射与投掷两套倍率（[DefenseCard.blocks] 里两个块），两个组里各出现一次；
     * 坩埚蛇的 CSV 类别只写到「子弹类增幅」，但能力是给穿过的直线子弹附魔，按平射归组。
     */
    val straight: List<DefenseCard> = listOf(
        FirePotCard,
        CactusGrillCard,
        LokiEnvoyCard,
        TaurusElfCard,
        WarmStovePupCard,
        CauldronSnakeCard,
        EnergyCatCard,
    )

    /** 投掷增幅卡；能量喵的两套倍率见 [straight]。 */
    val thrown: List<DefenseCard> = listOf(
        AuroraEnvoyCard,
        BlueberrySignalTowerCard,
        FruitTowerCard,
        PigBoosterCard,
        EnergyCatCard,
    )

    /** 固定轨迹增幅卡。 */
    val fixedPath: List<DefenseCard> = listOf(
        AsterEnvoyCard,
        FloatingTeaCard,
        MusicBoxHorseCard,
    )

    /** 产能增幅卡。 */
    val production: List<DefenseCard> = listOf(FlameRabbitCard)

    /** 按类别取整组增幅卡；四类之外的类别没有统一名单，返回空表。 */
    fun of(category: AmplifierCategory): List<DefenseCard> = when (category) {
        AmplifierCategory.Straight -> straight
        AmplifierCategory.Throw -> thrown
        AmplifierCategory.FixedPath -> fixedPath
        AmplifierCategory.Production -> production
        else -> emptyList()
    }

    init {
        // 分组口径就是卡片自己的 amplifierCategory：数据一改，这里立刻报出对不上的卡。
        listOf(
            AmplifierCategory.Straight to straight,
            AmplifierCategory.Throw to thrown,
            AmplifierCategory.FixedPath to fixedPath,
            AmplifierCategory.Production to production,
        ).forEach { (category, cards) ->
            cards.forEach { card ->
                require(card.blocks.any { it.amplifierCategory == category }) {
                    "「${card.primaryName}」没有${category.label}的倍率块，分组与卡片数据对不上"
                }
            }
        }
    }
}

/**
 * 这张增幅卡在 [category] 下的增幅块。
 *
 * 能量喵同时有平射与投掷两个块，必须按类别取；其余增幅卡只有一个倍率块，
 * 传它们自己的类别即可。反弹类卡也一样，传 [AmplifierCategory.Rebound]
 * 取到的是带星级曲线的附伤块。
 */
internal fun DefenseCard.amplifierBlock(category: AmplifierCategory): StatBlock? =
    blocks.firstOrNull { it.amplifierCategory == category }
