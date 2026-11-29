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
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 元宝饺子鼎：普通卡，CSV `card_data_1.csv` 的「元宝饺子鼎」一行。
 *
 * 形态：元宝饺子鼎 → 四喜饺子鼎 → 八珍饺子鼎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 没有食神谱，也没有真爱结晶。
 *
 * 售后服务：子弹沿螺旋固定轨迹飞行（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，所以挂固定轨迹槽（[fixedPathSlot]，
 * 阿斯特神使 / 漂浮茶杯 / 音乐盒马三张任选）；子弹不会被反弹，不挂反弹槽。
 */
internal object YuanbaoDumplingPotCard : DefenseCard {

    override val id: String = "x11122930"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "元宝饺子鼎",
            image = "x11122930",
            stage = CardStage.Base,
            ability = "发射1个螺旋固定轨迹飞行的元宝饺子，攻击沿途水陆空鼠军",
        ),
        CardForm(
            name = "四喜饺子鼎",
            image = "x1112293e",
            stage = CardStage.First,
            ability = "攻击力大幅提高",
        ),
        CardForm(
            name = "八珍饺子鼎",
            image = "x1112293f",
            stage = CardStage.Second,
            ability = "子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/C.旋涡类",
        energy = "180",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「攻击力」，两条曲线分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 75.0, 90.0, 120.0, 150.0, 180.0, 220.0, 260.0,
                        320.0, 380.0, 440.0, 540.0, 640.0, 860.0, 1080.0, 1330.0,
                        1580.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        81.0, 101.0, 121.0, 162.0, 202.0, 243.0, 297.0, 351.0,
                        432.0, 513.0, 594.0, 729.0, 864.0, 1161.0, 1458.0, 1795.0,
                        2133.0,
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
            3.5, 3.45, 3.4, 3.3, 3.2, 3.1, 3.0, 2.5,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0610", "x122a0620", "x122a0630", "x122a0640"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3000",
            totalPrice = "6000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611336", layer = "60"),
                TransferCertificatePiece(image = "x13612336", layer = "60"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "6000",
            totalPrice = "18000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621336", layer = "90"),
                TransferCertificatePiece(image = "x13622336", layer = "90"),
                TransferCertificatePiece(image = "x13623336", layer = "90"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 子弹顺时针螺旋线型穿透攻击陆、空鼠军
        - 有无老鼠都会攻击
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
