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
 * 丸子厨师：普通卡（杂项类/近战类/A.拳击类），CSV `card_data_1.csv` 的「丸子厨师」一行。
 *
 * 形态：丸子厨师 → 盛宴丸子厨师（攻击范围扩大到前方3×3格）→ 传奇丸子厨师（拍击前方4×3格范围老鼠，几率暴击）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级，标题与副标题都写「攻击间隔」。
 * CSV 的 `transfer_certificate_info` 写「无」，凭证一栏留空。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 人话解释取自 `transfer_change`（攻击范围与二转暴击）；附加说明照 CSV 的 🤔 小节保存进 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：近身拍击前方老鼠，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 */
internal object MeatballChefCard : DefenseCard {

    override val id: String = "x11130300"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "丸子厨师",
            image = "x11130300",
            stage = CardStage.Base,
            ability = "使用手里的锅铲，拍击前方的老鼠",
        ),
        CardForm(
            name = "盛宴丸子厨师",
            image = "x1112282e",
            stage = CardStage.First,
            ability = "攻击范围扩大到前方3×3格",
        ),
        CardForm(
            name = "传奇丸子厨师",
            image = "x1112282f",
            stage = CardStage.Second,
            ability = "拍击前方4×3格范围老鼠，几率暴击",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "90",
        cooldown = "7",
        category = "杂项类/近战类/A.拳击类",
        energy = "135",
        subCard = "好卡😀",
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
                        20.0, 24.0, 28.0, 32.0, 36.0, 40.0, 44.0, 52.0,
                        64.0, 82.0, 115.0, 145.0, 180.0, 220.0, 250.0, 280.0,
                        290.0,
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
            1.2, 1.15, 1.1, 1.05, 1.0, 0.9, 0.85, 0.8,
            0.7,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12247010", "x12247020", "x12247030", "x12247040"),
    )

    override val decompose: CardDecompose? = null

    // CSV 的 transfer_certificate_info 写「无」，凭证一栏留空。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，两条按属性 / 阶段拆出标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3/4×3/5×3格（攻击范围包含自身所在格/列）"),
        CardTrait(title = "二转", content = "第4n次攻击造成1.5倍伤害（n∈N+）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 无法攻击后方鼠军
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.MeleeStrike
}
