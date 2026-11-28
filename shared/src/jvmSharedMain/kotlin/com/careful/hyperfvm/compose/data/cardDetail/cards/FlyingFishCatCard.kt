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
 * 飞鱼喵：生肖卡，CSV `card_data_4.csv` 的「飞鱼喵」一行。
 *
 * 形态：飞鱼喵 → 河滨飞鱼喵 → 深海飞鱼喵。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由卡种模板按行补齐。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶一栏不写。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object FlyingFishCatCard : DefenseCard {

    override val id: String = "x11120200"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "飞鱼喵",
            image = "x11120200",
            stage = CardStage.Base,
            ability = "向前方投掷1枚飞鱼炸弹",
        ),
        CardForm(
            name = "河滨飞鱼喵",
            image = "x1112020e",
            stage = CardStage.First,
            ability = "提高炸弹威力50%",
        ),
        CardForm(
            name = "深海飞鱼喵",
            image = "x1112020f",
            stage = CardStage.Second,
            ability = "增加1发飞鱼炸弹",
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
                        75.0, 90.0, 105.0, 120.0, 150.0, 180.0, 210.0, 255.0,
                        300.0, 345.0, 420.0, 540.0, 675.0, 825.0, 990.0, 1170.0,
                        1350.0,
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
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120200", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112020e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112020f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12256610", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256620", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256630", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256640", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611146", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612146", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621146", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622146", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623146", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "溅射伤害", content = "3×3范围100%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
