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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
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
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 机械汪：生肖卡，CSV `card_data_4.csv` 的「机械汪」一行。
 *
 * 形态：机械汪 → 改装机械汪 → 自律机械汪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由卡种模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「机械汪结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object MechanicalDogCard : DefenseCard {

    override val id: String = "x11130124"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "机械汪",
            image = "x11130124",
            stage = CardStage.Base,
            ability = "向正前方连续投掷2颗溅射子弹，子弹可弹射1次",
        ),
        CardForm(
            name = "改装机械汪",
            image = "x1113012e",
            stage = CardStage.First,
            ability = "变成冰子弹附加减速效果",
        ),
        CardForm(
            name = "自律机械汪",
            image = "x1113012f",
            stage = CardStage.Second,
            ability = "子弹威力增加10%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 460.0, 570.0, 690.0, 820.0,
                        960.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 66.0, 77.0, 88.0, 110.0, 132.0, 154.0, 187.0,
                        220.0, 253.0, 308.0, 396.0, 506.0, 627.0, 759.0, 902.0,
                        960.0,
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
            2.15, 2.1, 2.05, 2.0, 1.95, 1.9, 1.85, 1.8,
            1.6,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130124", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x1113012e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x1113012f", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x12243310", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12243320", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12243330", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12243340", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13611103", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13612103", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13621103", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13622103", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13623103", decompose = 8, exchange = 24),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2"),
        CardTrait(title = "溅射伤害", content = "“甲”字型35%（3×3+中下方1格）溅射，**无弹跳**"),
        CardTrait(title = "一转", content = "子弹附带减速效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升5%，狗年生肖卡收集点≥28可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「机械汪结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "机械汪结晶",
        image = "x14900050",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，子弹附带减速效果"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
