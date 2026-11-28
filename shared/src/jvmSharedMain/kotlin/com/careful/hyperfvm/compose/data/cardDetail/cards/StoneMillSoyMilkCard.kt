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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 石磨豆浆：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「石磨豆浆」一行。
 *
 * 形态：石磨豆浆 → 超空石磨豆浆 → 激流石磨豆浆。
 * 星级表「攻击力(不转、一转)」两条行分别对应不转与一转形态（二转没有独立倍率行）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 「穿透」是卡片属性，收进「查看卡片属性」弹层；没有附加说明与真爱结晶。
 *
 * 售后服务：子弹只往正前方一条直线飞（[AttackRoutes.StraightLine]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。
 */
internal object StoneMillSoyMilkCard : DefenseCard {

    override val id: String = "x11123010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "石磨豆浆",
            image = "x11123010",
            stage = CardStage.Base,
            ability = "向前方连续发射2发豆浆子弹，几率附加击退效果",
        ),
        CardForm(
            name = "超空石磨豆浆",
            image = "x1112301e",
            stage = CardStage.First,
            ability = "攻击力提升，子弹可过障碍",
        ),
        CardForm(
            name = "激流石磨豆浆",
            image = "x1112301f",
            stage = CardStage.Second,
            ability = "子弹数量+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "传统直线类",
        energy = "290",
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
                        35.0, 40.0, 45.0, 50.0, 60.0, 70.0, 80.0, 90.0,
                        100.0, 140.0, 180.0, 220.0, 280.0, 340.0, 400.0, 500.0,
                        600.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        47.0, 54.0, 60.0, 67.0, 81.0, 94.0, 108.0, 121.0,
                        135.0, 189.0, 243.0, 297.0, 378.0, 459.0, 540.0, 675.0,
                        810.0,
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
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.4,
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a1010", "x122a1020", "x122a1030", "x122a1040"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3500",
            totalPrice = "7000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611346", layer = "55"),
                TransferCertificatePiece(image = "x13612346", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "9500",
            totalPrice = "28500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621346", layer = "130"),
                TransferCertificatePiece(image = "x13622346", layer = "130"),
                TransferCertificatePiece(image = "x13623346", layer = "130"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/4"),
        CardTrait(title = "击退效果", content = "第1、3发子弹击退0.5格"),
        CardTrait(title = "一转", content = "子弹可穿透障碍"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "一转后，子弹可穿透障碍"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLine
}
