package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 鱼刺：普通卡（杂项类/近战类/B.鱼刺类（无法被啃食）），CSV `card_data_1.csv` 的「鱼刺」一行。
 *
 * 形态：只有不转「鱼刺」一个形态；CSV 的一转 / 二转写「暂未开放」，只记不转形态。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级，标题与副标题都写「攻击间隔」。
 * CSV 的 `transfer_certificate_info` 与 `transfer_change` 都写「无」，凭证与人话解释留空。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 附加说明（秒杀轮胎鼠等）照 CSV 的 🤔 小节保存进 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：刺破路过老鼠的双脚，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 */
internal object FishboneCard : DefenseCard {

    override val id: String = "x11130120"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "鱼刺",
            image = "x11130120",
            stage = CardStage.Base,
            ability = "会攻击所有路过的老鼠",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/近战类/B.鱼刺类（无法被啃食）",
        energy = "100",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210810", "x12210820", "x12210830", "x12210840"),
    )

    override val decompose: CardDecompose? = null

    // CSV 的 transfer_certificate_info 写「无」，凭证一栏留空。
    override val certificates: List<TransferCertificate> = emptyList()

    // CSV 的 transfer_change 写「无」，人话解释留空。
    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 秒杀轮胎鼠，消耗900体力秒杀：垃圾车、越野车、运输鼠、爆米花鼠
        - 对玛门鼠、贪婪魔鼠、玛门玩偶造成10000伤害
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.MeleeStrike
}
