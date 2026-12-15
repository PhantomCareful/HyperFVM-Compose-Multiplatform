package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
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
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 功夫汪：生肖卡（杂项类/近战类/A.拳击类），CSV `card_data_4.csv` 的「功夫汪」一行。
 *
 * 形态：功夫汪 → 铁皮功夫汪（攻击力翻倍）→ 金甲功夫汪（攻击范围增至3格，攻击附加十字格溅射）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：「不转」「一转」两条
 * 攻击力行分别对应不转与一转形态（一转攻击力翻倍）；二转沿用一转的攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；凭证一栏留空。
 * 人话解释取自 `transfer_change`（攻击格数与二转十字溅射）；附加说明照 CSV 的 🤔 小节保存进 [notes]。
 * 图鉴「冷却时间减少2秒，狗年生肖卡收集点≥72可激活」只参与冷却计算，不进攻击力。
 *
 * 售后服务：近身猛击前方老鼠，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 */
internal object KungFuDogCard : DefenseCard {

    override val id: String = "x11130370"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "功夫汪",
            image = "x11130370",
            stage = CardStage.Base,
            ability = "快速猛击前方2格的老鼠，并有几率将老鼠击晕",
        ),
        CardForm(
            name = "铁皮功夫汪",
            image = "x1113037e",
            stage = CardStage.First,
            ability = "攻击力翻倍",
        ),
        CardForm(
            name = "金甲功夫汪",
            image = "x1113037f",
            stage = CardStage.Second,
            ability = "攻击范围增至3格，攻击附加十字格溅射",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "9",
        category = "杂项类/近战类/A.拳击类",
        energy = "145",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、一转)」，
    // 两条曲线分别写进行小标题；二转沿用一转的数值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        22.0, 26.0, 30.0, 34.0, 38.0, 42.0, 46.0, 54.0,
                        66.0, 82.0, 115.0, 145.0, 180.0, 220.0, 250.0, 280.0,
                        290.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        44.0, 52.0, 60.0, 68.0, 76.0, 84.0, 92.0, 108.0,
                        132.0, 164.0, 230.0, 290.0, 360.0, 440.0, 500.0, 560.0,
                        580.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.2, 1.15, 1.1, 1.05, 1.0, 0.95, 0.9, 0.85,
            0.7,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12244210", "x12244220", "x12244230", "x12244240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130370", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1113037e", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1113037f", decompose = 14, exchange = 0),
            DecomposeEntry(image = "x12244210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611118", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612118", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621118", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622118", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623118", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，两条按属性 / 阶段拆出标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击格数", content = "3/3/4（包含自身所在格）"),
        CardTrait(title = "二转", content = "攻击附加3×3十字20%溅射"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴加成：冷却时间减少 2 秒，狗年生肖卡收集点≥72 可激活（只参与冷却计算）。
    override val collections: List<String> = listOf(
        "冷却时间减少2秒，狗年生肖卡收集点≥72可激活",
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "攻击附带定身效果，20%概率定身3秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 无法攻击后方鼠军
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.MeleeStrike
}
