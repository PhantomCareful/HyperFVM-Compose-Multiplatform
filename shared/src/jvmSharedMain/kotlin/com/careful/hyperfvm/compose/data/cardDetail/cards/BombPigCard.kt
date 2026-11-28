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
 * 投弹猪：生肖卡，CSV `card_data_4.csv` 的「投弹猪」一行。
 *
 * 形态：投弹猪 → 獠牙投弹猪 → 振金投弹猪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由卡种模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「投弹猪结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object BombPigCard : DefenseCard {

    override val id: String = "x11120090"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "投弹猪",
            image = "x11120090",
            stage = CardStage.Base,
            ability = "发射2发投掷类型子弹，能够将老鼠定身4S",
        ),
        CardForm(
            name = "獠牙投弹猪",
            image = "x1112009e",
            stage = CardStage.First,
            ability = "攻击力大幅提升30%",
        ),
        CardForm(
            name = "振金投弹猪",
            image = "x1112009f",
            stage = CardStage.Second,
            ability = "连续投掷3发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "225",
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
                        200.0, 230.0, 280.0, 360.0, 460.0, 570.0, 690.0, 820.0,
                        960.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        65.0, 78.0, 91.0, 104.0, 130.0, 156.0, 182.0, 221.0,
                        260.0, 299.0, 364.0, 468.0, 598.0, 741.0, 897.0, 1066.0,
                        1248.0,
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
            2.0, 1.9, 1.85, 1.8, 1.75, 1.7, 1.7, 1.65,
            1.6,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120090", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1112009e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112009f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12245010", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12245020", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12245030", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x12245040", decompose = 32, exchange = 96),
            DecomposeEntry(image = "x13611121", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612121", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621121", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622121", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623121", decompose = 16, exchange = 48),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3"),
        CardTrait(title = "溅射伤害", content = "单体无溅射"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，猪年生肖卡收集点≥36可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「投弹猪结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "投弹猪结晶",
        image = "x14900057",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "子弹附带定身效果，定身4秒"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
