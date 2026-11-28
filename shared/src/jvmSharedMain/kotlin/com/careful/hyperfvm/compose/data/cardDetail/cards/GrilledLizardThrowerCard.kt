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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 烤蜥蜴投手：普通卡，CSV `card_data_1.csv` 的「烤蜥蜴投手」一行。
 *
 * 形态：烤蜥蜴投手 → 坚果蜥蜴投手 → 花椒蜥蜴投手。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]；图鉴的攻速加成参与技能表的攻速计算。
 * 真爱结晶按 `card_desc.xml` 的「烤蜥蜴投手结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object GrilledLizardThrowerCard : DefenseCard {

    override val id: String = "x111304c0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "烤蜥蜴投手",
            image = "x111304c0",
            stage = CardStage.Base,
            ability = "向前方投掷1枚配料爆弹",
        ),
        CardForm(
            name = "坚果蜥蜴投手",
            image = "x111304ce",
            stage = CardStage.First,
            ability = "提高炸弹威力45%",
        ),
        CardForm(
            name = "花椒蜥蜴投手",
            image = "x111304cf",
            stage = CardStage.Second,
            ability = "增加1发配料爆弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 450.0, 550.0, 660.0, 780.0,
                        900.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        72.0, 87.0, 101.0, 116.0, 145.0, 174.0, 203.0, 246.0,
                        290.0, 333.0, 406.0, 522.0, 652.0, 797.0, 957.0, 1131.0,
                        1305.0,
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
            2.2, 2.15, 2.1, 2.05, 2.0, 1.95, 1.9, 1.85,
            1.75,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257210", "x12257220", "x12257230", "x12257240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3500",
            totalPrice = "7000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611154", layer = "55"),
                TransferCertificatePiece(image = "x13612154", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10500",
            totalPrice = "31500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621154", layer = "85"),
                TransferCertificatePiece(image = "x13622154", layer = "85"),
                TransferCertificatePiece(image = "x13623154", layer = "85"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "溅射伤害", content = "3×3范围25%"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "沙坑羊排", effect = "攻击力提升10%", image = "card_data_cookery_3_30"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「烤蜥蜴投手结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "烤蜥蜴投手结晶",
        image = "x14900110",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(YmirEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
