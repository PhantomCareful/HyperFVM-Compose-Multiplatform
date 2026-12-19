package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 贪食蛙：普通卡（杂项类/吞噬类）。
 *
 * 形态：只有不转形态「贪食蛙」；一转、二转暂未开放，只记不转形态。星级曲线（0~16 星），只有一条
 * 「消化时间」曲线（15 星写 5 秒，照录）。这张卡不支持技能；没有转职凭证与人话解释。
 * 这张卡没有分解兑换数据。没有食神谱、图鉴与真爱结晶。吞噬类没有拐卡数据：不挂拐卡槽位，
 * 也不做攻击力计算。
 */
internal object GreedyFrogCard : DefenseCard {

    override val id: String = "x111300f1"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "贪食蛙",
            image = "x111300f1",
            stage = CardStage.Base,
            ability = "吞咬前方最近的1只老鼠，并在死亡后产生单格爆炸伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/吞噬类",
        energy = "155",
        subCard = "中卡😭",
    )

    // 星级：0~16 星，只有一条「消化时间」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "消化时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "消化时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 24.0, 23.0,
                        22.0, 20.0, 18.0, 14.0, 10.0, 6.0, 4.0, 5.0,
                        2.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    /** 这张卡不支持技能。 */
    override val skill: CardSkill = CardSkill.Unsupported

    /** 这张卡没有分解兑换数据。 */
    override val decompose: CardDecompose? = null

    /** 没有转职凭证。 */
    override val certificates: List<TransferCertificate> = emptyList()

    /** 没有人话解释。 */
    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 对老鼠固定造成1170伤害，死亡造成单格900灰烬伤害
        - 在开局至其 **消化时间** 秒后才会发起攻击
        - 无论有没有咬到老鼠都会进入消化状态
        - 对巨型鼠和部分BOSS固定造成200伤害
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
