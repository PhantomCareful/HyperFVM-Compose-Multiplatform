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
 * 金乌马：生肖卡，CSV `card_data_4.csv` 的「金乌马」一行。
 *
 * 形态：金乌马 → 太阳金乌马 → 日冕金乌马。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`decompose_*` 与 `get_*` 都非 0，
 * 说明这张卡既能分解也能在商店兑换。
 * `card_desc.xml` 里没有金乌马结晶，真爱结晶一栏不写。
 * 溅射与击杀灰烬收进 [attributes]，子弹分配规则照抄进 [notes]。
 *
 * 售后服务：投掷物在 3 行范围内追踪老鼠（[AttackRoutes.TrackingThrow]）。
 * 「追踪」只是索敌方式，这张卡不属于追踪类，CSV 的拐卡名单只有「投手增幅卡」，
 * 所以吃的是投掷增幅而不是追踪增幅；投掷物不会被反弹，不挂反弹槽。
 */
internal object GoldenCrowHorseCard : DefenseCard {

    override val id: String = "x11122620"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "金乌马",
            image = "x11122620",
            stage = CardStage.Base,
            ability = "向3行范围内任意方向投掷出3发可追踪老鼠的溅射子弹",
        ),
        CardForm(
            name = "太阳金乌马",
            image = "x1112262e",
            stage = CardStage.First,
            ability = "子弹数量+1，威力提升",
        ),
        CardForm(
            name = "日冕金乌马",
            image = "x1112262f",
            stage = CardStage.Second,
            ability = "子弹数量+1，击杀老鼠变灰烬",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/多线投手/B.追踪投手",
        energy = "380",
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
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 260.0, 300.0, 380.0, 480.0, 580.0, 680.0,
                        800.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        62.0, 75.0, 87.0, 100.0, 125.0, 150.0, 175.0, 212.0,
                        250.0, 287.0, 325.0, 375.0, 475.0, 600.0, 725.0, 850.0,
                        1000.0,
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
            2.5, 2.45, 2.4, 2.35, 2.3, 2.2, 2.1, 2.0,
            1.75,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12275210", "x12275220", "x12275230", "x12275240"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122620", decompose = 12, exchange = 145),
            DecomposeEntry(image = "x1112262e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112262f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12275210", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12275220", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12275230", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12275240", decompose = 32, exchange = 180),
            DecomposeEntry(image = "x13611299", decompose = 18, exchange = 180),
            DecomposeEntry(image = "x13612299", decompose = 18, exchange = 180),
            DecomposeEntry(image = "x13621299", decompose = 24, exchange = 245),
            DecomposeEntry(image = "x13622299", decompose = 24, exchange = 245),
            DecomposeEntry(image = "x13623299", decompose = 24, exchange = 245),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/5"),
        CardTrait(title = "索敌", content = "3行"),
        CardTrait(title = "溅射伤害", content = "3×3范围35%溅射（可增幅）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "溅射", content = "溅射受投掷增幅类卡加成"),
        CardAttribute(title = "击杀灰烬", content = "二转后，击杀老鼠变灰烬"),
    )

    override val notes: String = """
        ## 附加说明
        - 每行分配的子弹数量：1+1+1/2+1+1/2+1+2
        - 索敌每行最靠左的老鼠
        - 如果该行没有老鼠(空行)，则子弹在非空行投出，优先邻行，优先下路
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingThrow
}
