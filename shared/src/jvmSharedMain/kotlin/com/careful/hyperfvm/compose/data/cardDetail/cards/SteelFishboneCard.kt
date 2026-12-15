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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 钢鱼刺：普通卡（杂项类/近战类/B.鱼刺类（无法被啃食）），CSV `card_data_1.csv` 的「钢鱼刺」一行。
 *
 * 形态：钢鱼刺 → 无座钢鱼刺（无需放在鱼刺上）→ 海贼王鱼刺（可对鱼刺上的老鼠减速）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能点照 CSV 原文
 * （400→1600 逐级 +200，最高级 8000），比常规卡便宜。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 人话解释取自 `transfer_change`（二转减速 12 秒）；`additional_info` 里 🤔 之前的
 * 「需要底座」「减速」两小节进 [attributes]，附加说明进 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：刺破路过老鼠的双脚，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 */
internal object SteelFishboneCard : DefenseCard {

    override val id: String = "x11930050"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "钢鱼刺",
            image = "x11930050",
            stage = CardStage.Base,
            ability = "能卡坏3次垃圾车，抵御住巨人鼠的3次攻击(需要放在鱼刺上)",
        ),
        CardForm(
            name = "无座钢鱼刺",
            image = "x1113005e",
            stage = CardStage.First,
            ability = "无需放在鱼刺上",
        ),
        CardForm(
            name = "海贼王鱼刺",
            image = "x1113007f",
            stage = CardStage.Second,
            ability = "可对鱼刺上的老鼠减速",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "3600",
        cooldown = "50",
        category = "杂项类/近战类/B.鱼刺类（无法被啃食）",
        energy = "125+",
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
                        20.0, 24.0, 28.0, 32.0, 38.0, 44.0, 50.0, 58.0,
                        68.0, 80.0, 100.0, 120.0, 140.0, 160.0, 180.0, 200.0,
                        220.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // 技能点照 CSV 原文（400→1600，最高级 8000）。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12210f10", "x12210f20", "x12210f30", "x12210f40"),
    )

    override val decompose: CardDecompose? = null

    // 转职凭证：凭证图从 card_desc.xml 反查，层数照 CSV 的「解锁层数」。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "550",
            totalPrice = "1100",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611037", layer = "5"),
                TransferCertificatePiece(image = "x13612037", layer = "15"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2400",
            totalPrice = "7200",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621037", layer = "20"),
                TransferCertificatePiece(image = "x13622037", layer = "25"),
                TransferCertificatePiece(image = "x13623037", layer = "35"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "无需底座"),
        CardTrait(title = "二转", content = "攻击附带减速效果，减速12秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 卡片属性：additional_info 里 🤔 之前的两个小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "不转时，以鱼刺为底座\n一转后，无需底座"),
        CardAttribute(title = "减速", content = "二转后，攻击附带减速效果，减速12秒"),
    )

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
