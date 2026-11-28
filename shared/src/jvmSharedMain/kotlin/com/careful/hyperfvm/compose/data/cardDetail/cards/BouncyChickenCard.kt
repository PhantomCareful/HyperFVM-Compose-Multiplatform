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
 * 弹弹鸡：生肖卡，CSV `card_data_4.csv` 的「弹弹鸡」一行。
 *
 * 形态：弹弹鸡 → 寒冰弹弹鸡 → 月光弹弹鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由卡种模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「弹弹鸡结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object BouncyChickenCard : DefenseCard {

    override val id: String = "x111303c4"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "弹弹鸡",
            image = "x111303c4",
            stage = CardStage.Base,
            ability = "投掷两发强力鸡蛋并产生溅射伤害40%，威力强大！",
        ),
        CardForm(
            name = "寒冰弹弹鸡",
            image = "x111303ce",
            stage = CardStage.First,
            ability = "子弹附带减速效果",
        ),
        CardForm(
            name = "月光弹弹鸡",
            image = "x111303cf",
            stage = CardStage.Second,
            ability = "子弹威力增加25%",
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
            title = "攻击力(不转、一转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        40.0, 50.0, 60.0, 70.0, 90.0, 100.0, 120.0, 150.0,
                        180.0, 200.0, 260.0, 340.0, 430.0, 530.0, 640.0, 760.0,
                        910.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        42.0, 52.0, 62.0, 73.0, 94.0, 104.0, 125.0, 156.0,
                        187.0, 208.0, 270.0, 354.0, 447.0, 551.0, 666.0, 790.0,
                        946.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        52.0, 65.0, 78.0, 91.0, 117.0, 130.0, 156.0, 195.0,
                        234.0, 260.0, 338.0, 442.0, 559.0, 689.0, 832.0, 988.0,
                        1183.0,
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
            2.5, 2.45, 2.4, 2.35, 2.3, 2.25, 2.2, 2.1,
            1.95,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111303c4", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x111303ce", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x111303cf", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12241d10", decompose = 1, exchange = 3),
            DecomposeEntry(image = "x12241d20", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12241d30", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12241d40", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13611074", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13612074", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13621074", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13622074", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13623074", decompose = 4, exchange = 12),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2"),
        CardTrait(title = "溅射伤害", content = "3×3范围25%/40%/40%"),
        CardTrait(title = "一转", content = "子弹附带减速效果，减速10秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，鸡年生肖卡收集点≥16可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「弹弹鸡结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "弹弹鸡结晶",
        image = "x14900031",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，子弹附带减速效果，减速10秒"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
