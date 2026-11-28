package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 冰煮蛋器：普通卡，CSV `card_data_1.csv` 的「冰煮蛋器」一行。
 *
 * 形态：冰煮蛋器 → 节能冰煮蛋器 → 冰河煮蛋器。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 真爱结晶按 `card_desc.xml` 的「冰煮蛋器结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 * 这张卡要放在煮蛋器投手上面才生效（CSV 的「需要底座」一节），卡图与数据仍是独立的一张卡。
 */
internal object IceEggBoilerCard : DefenseCard {

    override val id: String = "x11930020"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰煮蛋器",
            image = "x11930020",
            stage = CardStage.Base,
            ability = "投掷强力冰鸡蛋的同时会产生溅射(需要放在煮蛋器上)",
        ),
        CardForm(
            name = "节能冰煮蛋器",
            image = "x1193002e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "冰河煮蛋器",
            image = "x1193002f",
            stage = CardStage.Second,
            ability = "溅射范围扩大5x5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "50",
        category = "投掷类/单线投手",
        energy = "200+/200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        70.0, 90.0, 110.0, 120.0, 150.0, 180.0, 210.0, 250.0,
                        290.0, 330.0, 380.0, 430.0, 480.0, 530.0, 580.0, 630.0,
                        680.0,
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
            3.0, 2.9, 2.8, 2.7, 2.6, 2.4, 2.2, 2.0,
            1.8,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12210e10", "x12210e20", "x12210e30", "x12210e40"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "750",
            totalPrice = "1500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611012", layer = "20"),
                TransferCertificatePiece(image = "x13612012", layer = "30"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2400",
            totalPrice = "7200",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621012", layer = "35"),
                TransferCertificatePiece(image = "x13622012", layer = "40"),
                TransferCertificatePiece(image = "x13623012", layer = "45"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1"),
        CardTrait(title = "溅射伤害", content = "二转后，5×5范围25%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「冰煮蛋器结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "冰煮蛋器结晶",
        image = "x14900008",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "以煮蛋器投手为底座"),
        CardAttribute(title = "减速", content = "子弹附带减速效果"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
