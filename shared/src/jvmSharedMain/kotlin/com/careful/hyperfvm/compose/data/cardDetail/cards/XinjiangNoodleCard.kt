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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 新疆拉面：普通卡（杂项类/近战类/A.拳击类），CSV `card_data_1.csv` 的「新疆拉面」一行。
 *
 * 形态：新疆拉面 → 刀削拉面（威力提高50%）→ 真刀削拉面（攻击范围3格）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：「不转」「一转」两条
 * 攻击力行分别对应不转与一转形态（一转威力提高 50%）；二转沿用一转的攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级，标题与副标题都写「攻击间隔」。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 人话解释取自 `transfer_change`（攻击格数）；附加说明照 CSV 的 🤔 小节保存进 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：近身猛击前方敌人，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 */
internal object XinjiangNoodleCard : DefenseCard {

    override val id: String = "x11130270"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "新疆拉面",
            image = "x11130270",
            stage = CardStage.Base,
            ability = "快速猛击前方敌人",
        ),
        CardForm(
            name = "刀削拉面",
            image = "x1113027e",
            stage = CardStage.First,
            ability = "威力提高50%",
        ),
        CardForm(
            name = "真刀削拉面",
            image = "x1113027f",
            stage = CardStage.Second,
            ability = "攻击范围3格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/近战类/A.拳击类",
        energy = "150/175/225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、一转)」，
    // 两条曲线分别写进行行小标题；二转沿用一转的数值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        20.0, 24.0, 28.0, 32.0, 36.0, 40.0, 44.0, 52.0,
                        64.0, 80.0, 110.0, 140.0, 170.0, 200.0, 230.0, 260.0,
                        290.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        30.0, 36.0, 42.0, 48.0, 54.0, 60.0, 66.0, 78.0,
                        96.0, 120.0, 165.0, 210.0, 255.0, 300.0, 345.0, 390.0,
                        435.0,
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
            1.0, 0.95, 0.9, 0.85, 0.8, 0.75, 0.7, 0.65,
            0.6,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12240910", "x12240920", "x12240930", "x12240940"),
    )

    // 这张卡只在 card_data_1.csv 里出现，该表没有 decompose_* / get_* 字段，没有可展示的分解数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：凭证图从 card_desc.xml 反查，层数照 CSV 的「解锁层数」。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2000",
            totalPrice = "4000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611068", layer = "55"),
                TransferCertificatePiece(image = "x13612068", layer = "60"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5000",
            totalPrice = "15000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621068", layer = "70"),
                TransferCertificatePiece(image = "x13622068", layer = "75"),
                TransferCertificatePiece(image = "x13623068", layer = "80"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击格数", content = "3/3/4（包含自身所在格）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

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
