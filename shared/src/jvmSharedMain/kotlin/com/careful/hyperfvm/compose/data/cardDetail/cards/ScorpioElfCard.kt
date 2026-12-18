package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 天蝎座精灵：星座卡（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「天蝎座精灵」一行。
 *
 * 形态：天蝎座精灵 → 天蝎座战将；CSV 的二转写的是「暂未开放」，只记两个形态。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「星座碎片」；二转没开放，分解表只有
 * 两个形态行，二转三张凭证是占位图 `card_data_x`（照录 11 行）。
 * 食神谱「海鲜烧烤」攻击力 +10%、图鉴「攻速提升10%」都参与计算，攻速按帧折算技能表。
 *
 * 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「天蝎座结晶」（0x14900026）补，
 * 「嵌入真爱谱中，可以加强天蝎座的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：子弹附带穿透、沿正前方直飞，但不可过火、不可反弹；
 * CSV 的拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马），
 * 走只吃全能增幅的直射路线（[AttackRoutes.StraightPiercing]）。
 */
internal object ScorpioElfCard : DefenseCard {

    override val id: String = "x111300a4"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "天蝎座精灵",
            image = "x111300a4",
            stage = CardStage.Base,
            ability = "猩红毒针，分裂式穿透攻击！对一行连续4格造成100%伤害，无视障碍！",
        ),
        CardForm(
            name = "天蝎座战将",
            image = "x111300ce",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        energy = "200+/200",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        40.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0,
                        120.0, 130.0, 160.0, 190.0, 220.0, 250.0, 280.0, 310.0,
                        340.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.05,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241910", "x12241920", "x12241930", "x12241940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    // 二转没开放，这里只有两个形态行，后面接四个技能书与两块凭证；二转三张凭证照录占位图。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111300a4", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x111300ce", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x12241910", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12241920", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12241930", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12241940", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13611057", decompose = 5, exchange = 15),
            DecomposeEntry(image = "x13612057", decompose = 5, exchange = 15),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 是「无」；穿透取自 additional_info 的穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "海鲜烧烤", effect = "攻击力提升10%", image = "card_data_cookery_3_14"),
    )

    // 图鉴（格式为「加成，激活条件」）：攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，星座卡收集点≥18可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「天蝎座结晶」（0x14900026）补，
    // 「嵌入真爱谱中，可以加强天蝎座的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "天蝎座结晶",
        image = "x14900026",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的攻击范围说明小节。
    override val notes: String = """
        ## 攻击范围说明
        - 范围：最左边老鼠所在格起连续4格
        - 自身&前方一格为盲区
    """.trimIndent()

    // 拐卡名单是「无」：不可过火、不可反弹，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercing
}
