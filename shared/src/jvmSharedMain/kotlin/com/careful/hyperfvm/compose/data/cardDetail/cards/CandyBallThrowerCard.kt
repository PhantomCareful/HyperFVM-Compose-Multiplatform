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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 全能糖球投手：普通卡（投掷类/多线投手·追踪投手），CSV `card_data_1.csv` 的「全能糖球投手」一行。
 *
 * 形态：全能糖球投手 → 水果糖全能投手 → 可可糖全能投手。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 食神谱「多元料理」记在 [cookeries]；子弹索敌机制照抄进 [notes]。
 *
 * 售后服务：投掷物在 3 行范围内追踪老鼠（[AttackRoutes.TrackingThrow]）。
 * 「追踪」只是索敌方式，这张卡不属于追踪类，CSV 的拐卡名单只有「投手增幅卡」，
 * 所以吃的是投掷增幅而不是追踪增幅；投掷物不会被反弹，不挂反弹槽。
 */
internal object CandyBallThrowerCard : DefenseCard {

    override val id: String = "x11122520"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "全能糖球投手",
            image = "x11122520",
            stage = CardStage.Base,
            ability = "向3行范围内任意方向投掷出1发可追踪老鼠的溅射子弹",
        ),
        CardForm(
            name = "水果糖全能投手",
            image = "x1112252e",
            stage = CardStage.First,
            ability = "攻击力和溅射伤害提升",
        ),
        CardForm(
            name = "可可糖全能投手",
            image = "x1112252f",
            stage = CardStage.Second,
            ability = "子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/多线投手/B.追踪投手",
        energy = "375",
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
                        55.0, 65.0, 75.0, 85.0, 110.0, 135.0, 160.0, 195.0,
                        230.0, 265.0, 320.0, 400.0, 500.0, 600.0, 720.0, 840.0,
                        960.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        66.0, 78.0, 90.0, 102.0, 132.0, 162.0, 192.0, 234.0,
                        276.0, 318.0, 384.0, 480.0, 600.0, 720.0, 864.0, 1008.0,
                        1152.0,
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
            3.2, 3.1, 3.0, 2.9, 2.8, 2.6, 2.4, 2.2,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267510", "x12267520", "x12267530", "x12267540"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3800",
            totalPrice = "7600",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611279", layer = "85"),
                TransferCertificatePiece(image = "x13612279", layer = "90"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10900",
            totalPrice = "32700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621279", layer = "100"),
                TransferCertificatePiece(image = "x13622279", layer = "105"),
                TransferCertificatePiece(image = "x13623279", layer = "120"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "溅射伤害", content = "3×3范围30%/45%/45%"),
        CardTrait(title = "攻击范围", content = "3行"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "多元料理", effect = "攻击力提升20%", image = "card_data_cookery_3_41"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「全能糖球投手结晶」（0x14900139）补，
    // 「嵌入真爱谱中，可以加强全能糖球投手的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "全能糖球投手结晶",
        image = "x14900139",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 子弹索敌机制说明
        - 场地坐标x以向右为正方向，y以向下为正方向，即越靠左x值越小，越靠上y值越小
        - 目标数量>子弹数时，优先索敌范围内离自身最近的老鼠，目标x值相同时，y方向按“0>+1>-1”的优先级索敌
        - 目标数量=子弹数时，每个目标各1发子弹
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingThrow
}
