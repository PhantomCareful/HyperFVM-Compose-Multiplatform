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
 * 结界马：生肖卡（杂项类/连携类），CSV `card_data_4.csv` 的「结界马」一行。
 *
 * 形态：结界马 → 虚空结界马（伤害效果递增）→ 镜反结界马（悬浮，并且伤害大幅度提高）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「二转攻击力」两条曲线分别对应不转与二转；一转沿用不转的数值。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；凭证一栏留空。
 * 人话解释取自 `transfer_change`（攻击间隔与一转递增倍率）；附加说明照 CSV 保存进 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：结界攻击没有子弹飞行过程，拐卡名单是「无」，吃不到任何外部增幅，
 * 走无外部倍率的连携路线（[AttackRoutes.LinkStrike]）；但战旗马的全能增幅仍然生效，
 * 所以只挂全能槽（[universalSlot]），星级表的攻击力照常展示。
 */
internal object BarrierHorseCard : DefenseCard {

    override val id: String = "x11122680"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "结界马",
            image = "x11122680",
            stage = CardStage.Base,
            ability = "与特定位置的同伴连成一片可以大量伤害老鼠的结界",
        ),
        CardForm(
            name = "虚空结界马",
            image = "x1112268e",
            stage = CardStage.First,
            ability = "伤害效果递增",
        ),
        CardForm(
            name = "镜反结界马",
            image = "x1139063f",
            stage = CardStage.Second,
            ability = "悬浮，并且伤害大幅度提高",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "350",
        cooldown = "25",
        category = "杂项类/连携类",
        energy = "180",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、二转)」，
    // 两条曲线分别写进行小标题；一转沿用不转的数值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        70.0, 80.0, 90.0, 120.0, 140.0, 160.0, 180.0, 220.0,
                        260.0, 300.0, 340.0, 380.0, 450.0, 520.0, 590.0, 660.0,
                        730.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        140.0, 160.0, 180.0, 240.0, 280.0, 320.0, 360.0, 440.0,
                        520.0, 600.0, 680.0, 760.0, 900.0, 1040.0, 1180.0, 1320.0,
                        1460.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            25.0, 26.0, 27.0, 28.0, 30.0, 33.0, 36.0, 40.0,
            45.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12281210", "x12281220", "x12281230", "x12281240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122680", decompose = 12, exchange = 128),
            DecomposeEntry(image = "x1112268e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1139063f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12281210", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12281220", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12281230", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12281240", decompose = 32, exchange = 180),
            DecomposeEntry(image = "x13611305", decompose = 18, exchange = 165),
            DecomposeEntry(image = "x13612305", decompose = 18, exchange = 165),
            DecomposeEntry(image = "x13621305", decompose = 24, exchange = 210),
            DecomposeEntry(image = "x13622305", decompose = 24, exchange = 210),
            DecomposeEntry(image = "x13623305", decompose = 24, exchange = 210),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，两条按阶段拆出标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击间隔", content = "2秒"),
        CardTrait(
            title = "一转",
            content = "每只老鼠受到的前7次攻击分别造成1/1.2/1.4/1.6/1.8/2/2.5倍伤害，后续均为3倍",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 秒杀不防爆非精英鼠
        - 单独在场时，对本格及前方1格造成 **攻击力** 伤害
        - 2个在场时，（非同行）连成一条线
        - 多个在场时，以最外圈的结界马为顶点围成多边形，攻击内部空、陆、地鼠军
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.LinkStrike
}
