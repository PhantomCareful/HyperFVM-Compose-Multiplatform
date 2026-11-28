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
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 幻影蛇：生肖卡，CSV `card_data_4.csv` 的「幻影蛇」一行。
 *
 * 形态：幻影蛇 → 羽翼幻影蛇 → 金盔幻影蛇。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`decompose_*` 全是 0、`get_*` 非 0，
 * 说明这张卡不能在商店兑换，只能分解成宝珠。
 * 溅射收进 [attributes]，子弹索敌机制照抄进 [notes]。
 *
 * 售后服务：投掷物在 3 行（金盔幻影蛇 5 行）范围内追踪老鼠（[AttackRoutes.TrackingThrow]）。
 * 「追踪」只是索敌方式，这张卡不属于追踪类，CSV 的拐卡名单只有「投手增幅卡」，
 * 所以吃的是投掷增幅而不是追踪增幅；投掷物不会被反弹，不挂反弹槽。
 */
internal object PhantomSnakeCard : DefenseCard {

    override val id: String = "x11122450"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "幻影蛇",
            image = "x11122450",
            stage = CardStage.Base,
            ability = "同时向前方3行投掷3发带有追踪效果的溅射蛇蛋攻击鼠军",
        ),
        CardForm(
            name = "羽翼幻影蛇",
            image = "x1112245e",
            stage = CardStage.First,
            ability = "攻击力和溅射伤害提升",
        ),
        CardForm(
            name = "金盔幻影蛇",
            image = "x1112245f",
            stage = CardStage.Second,
            ability = "范围扩大至前方5路，子弹+3",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/多线投手/B.追踪投手",
        energy = "325",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        45.0, 54.0, 63.0, 72.0, 90.0, 108.0, 126.0, 153.0,
                        180.0, 207.0, 252.0, 324.0, 405.0, 495.0, 594.0, 702.0,
                        810.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        58.0, 70.0, 81.0, 93.0, 117.0, 140.0, 163.0, 198.0,
                        234.0, 269.0, 327.0, 421.0, 526.0, 643.0, 772.0, 912.0,
                        1053.0,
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
            2.3, 2.25, 2.2, 2.15, 2.1, 2.05, 1.95, 1.85,
            1.7,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266810", "x12266820", "x12266830", "x12266840"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122450", decompose = 0, exchange = 150),
            DecomposeEntry(image = "x1112245e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112245f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266810", decompose = 0, exchange = 52),
            DecomposeEntry(image = "x12266820", decompose = 0, exchange = 76),
            DecomposeEntry(image = "x12266830", decompose = 0, exchange = 125),
            DecomposeEntry(image = "x12266840", decompose = 0, exchange = 220),
            DecomposeEntry(image = "x13611264", decompose = 0, exchange = 187),
            DecomposeEntry(image = "x13612264", decompose = 0, exchange = 188),
            DecomposeEntry(image = "x13621264", decompose = 0, exchange = 240),
            DecomposeEntry(image = "x13622264", decompose = 0, exchange = 240),
            DecomposeEntry(image = "x13623264", decompose = 0, exchange = 240),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/6"),
        CardTrait(title = "溅射伤害", content = "3×3范围30%/45%/45%"),
        CardTrait(title = "攻击范围", content = "3/3/5行"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「幻影蛇结晶」（0x14900126）补，
    // 「嵌入真爱谱中，可以加强幻影蛇的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "幻影蛇结晶",
        image = "x14900126",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "溅射", content = "溅射受投掷增幅类卡加成"),
    )

    override val notes: String = """
        ## 子弹索敌机制说明
        - 场地坐标x以向右为正方向，y以向下为正方向，即越靠左x值越小，越靠上y值越小
        - 目标数量>子弹数时，优先索敌范围内最靠左(x值更小)的老鼠，目标x值相同时，y方向按“0>+1>-1>+2>-2”的优先级索敌
        - 目标数量=子弹数时，每个目标各1发子弹
        - 目标数量<子弹数时，在每个目标平均分配子弹的基础上，多余子弹按前面的优先级机制索敌
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingThrow
}
