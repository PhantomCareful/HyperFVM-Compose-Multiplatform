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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 科技喵：生肖卡（专业防空/陆空兼备类/C），CSV `card_data_4.csv` 的「科技喵」一行。
 *
 * 形态：科技喵 → 坦克科技喵 → 重坦科技喵。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （对空 / 对地，对空在前）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空（CSV 的 price 原文是「255(关卡内225)」，
 * 耗能照原文记成「255（关卡内225）」。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；本卡部分兑换项需要宝珠
 * （不转卡 30、技能书 15/30/60/120、凭证 45/60），照 CSV 记在 exchange 列。
 * 真爱结晶按 `card_desc.xml` 的「科技喵结晶」补成攻击型。
 *
 * 售后服务：对地子弹直线飞行、对空子弹全屏追踪，但 CSV 的拐卡名单是「无」——
 * 无论直线还是追踪都不在任何子弹类 / 名单类增幅的名单里，两行都吃不到外部倍率
 * （[AttackRoutes.GroundAir]）；真爱结晶与全能增幅照常生效。陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object TechCatCard : DefenseCard {

    override val id: String = "x11132140"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "科技喵",
            image = "x11132140",
            stage = CardStage.Base,
            ability = "分别发射对地和对空两种子弹，优先攻击空中敌人",
        ),
        CardForm(
            name = "坦克科技喵",
            image = "x1113214e",
            stage = CardStage.First,
            ability = "增加1发对空子弹",
        ),
        CardForm(
            name = "重坦科技喵",
            image = "x1113214f",
            stage = CardStage.Second,
            ability = "对陆对空各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/陆空兼备类/C.直线对地，全屏追踪对空，优先对空，对地可过火",
        energy = "255（关卡内225）",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（对空在前、对地在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "对空攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 60.0, 65.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        170.0, 200.0, 230.0, 260.0, 290.0, 320.0, 350.0, 380.0,
                    ),
                ),
                StatRow(
                    label = "对地攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 65.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        200.0, 260.0, 320.0, 380.0, 460.0, 540.0, 610.0, 690.0,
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
            2.0, 1.95, 1.9, 1.85, 1.8, 1.7, 1.6, 1.5,
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12256210", "x12256220", "x12256230", "x12256240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11132140", decompose = 8, exchange = 30),
            DecomposeEntry(image = "x1113214e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1113214f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12256210", decompose = 4, exchange = 15),
            DecomposeEntry(image = "x12256220", decompose = 8, exchange = 30),
            DecomposeEntry(image = "x12256230", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x12256240", decompose = 32, exchange = 120),
            DecomposeEntry(image = "x13611140", decompose = 12, exchange = 45),
            DecomposeEntry(image = "x13612140", decompose = 12, exchange = 45),
            DecomposeEntry(image = "x13621140", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x13622140", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x13623140", decompose = 16, exchange = 60),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2+2/3+2/4+3（对空+对地）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「科技喵结晶」（0x14900066）补，
    // 「嵌入真爱谱中，可以加强科技喵的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "科技喵结晶",
        image = "x14900066",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
