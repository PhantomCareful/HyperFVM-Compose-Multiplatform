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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 色拉投手：普通卡，CSV `card_data_1.csv` 的「色拉投手」一行。
 *
 * 形态：色拉投手 → 果蔬色拉投手 → 凯撒色拉投手。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]；图鉴的攻速加成参与技能表的攻速计算。
 * 真爱结晶按 `card_desc.xml` 的「色拉投手结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object SaladThrowerCard : DefenseCard {

    override val id: String = "x11130094"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "色拉投手",
            image = "x11130094",
            stage = CardStage.Base,
            ability = "射出的番茄产生1次弹射攻击，弹射攻击为攻击力的50%",
        ),
        CardForm(
            name = "果蔬色拉投手",
            image = "x1113002e",
            stage = CardStage.First,
            ability = "弹射攻击力提高到80%",
        ),
        CardForm(
            name = "凯撒色拉投手",
            image = "x1113002f",
            stage = CardStage.Second,
            ability = "连投2个番茄",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "100",
        subCard = "中卡😭",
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
                        30.0, 40.0, 50.0, 60.0, 70.0, 80.0, 100.0, 120.0,
                        140.0, 160.0, 190.0, 220.0, 250.0, 280.0, 310.0, 340.0,
                        370.0,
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
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210c10", "x12210c20", "x12210c30", "x12210c40"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "弹跳", content = "3×1范围（本格+右边2格）50%/80%/80%溅射"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "番茄炒蛋", effect = "攻击力提升10%", image = "card_data_cookery_3_4"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「色拉投手结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "色拉投手结晶",
        image = "x14900009",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
