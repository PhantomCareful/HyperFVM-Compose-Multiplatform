package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCarry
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
 * 三向国王小笼包：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「三向国王小笼包」一行。
 *
 * 形态：三向国王小笼包 → 红心三向国王小笼包 → 黑心三向国王小笼包，承载上限 2 / 3 / 5 张。
 * 承载的是三向小笼包，子弹方向跟随被承载的卡：一行 + 一列（[AttackRoutes.RowAndColumn]）。
 * 冷却 14 秒，技能「冷却时间」2.5~1.7 秒；转职凭证照 CSV 的价格与解锁层数拆开，
 * 凭证图从 `card_desc.xml` 反查。
 *
 * 售后服务：水平一行吃平射增幅，垂直一列不吃；子弹被反弹时每一路都吃反弹卡的附伤。
 * 另有一节「承载」（[carry]）：选三向小笼包的星级与它自己的非拐卡增幅，
 * 算出的总攻击力在增幅攻击力之后整体加上。
 */
internal object ThreeWayKingXiaolongbaoCard : DefenseCard {

    override val id: String = "x11630100"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "三向国王小笼包",
            image = "x11630100",
            stage = CardStage.Base,
            ability = "可在一格中同时承载2张三向小笼包卡，并加强承载卡片攻击力",
        ),
        CardForm(
            name = "红心三向国王小笼包",
            image = "x1163010e",
            stage = CardStage.First,
            ability = "同时承载3张三向小笼包卡",
        ),
        CardForm(
            name = "黑心三向国王小笼包",
            image = "x1163010f",
            stage = CardStage.Second,
            ability = "同时承载5张三向小笼包卡",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "14",
        category = "传统直线类",
        energy = "175",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 13.0,
                        16.0, 20.0, 28.0, 36.0, 46.0, 56.0, 66.0, 76.0,
                        86.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            2.5, 2.4, 2.3, 2.2, 2.1, 2.0, 1.9, 1.8,
            1.7,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12240810", "x12240820", "x12240830", "x12240840"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1500",
            totalPrice = "3000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611058", layer = "60"),
                TransferCertificatePiece(image = "x13612058", layer = "65"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3500",
            totalPrice = "10500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621058", layer = "75"),
                TransferCertificatePiece(image = "x13622058", layer = "75"),
                TransferCertificatePiece(image = "x13623058", layer = "75"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "单方向子弹上限", content = "3/4/6"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 不受包子类食神谱加成🤯
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.RowAndColumn

    override val carry: CardCarry = CardCarry(
        card = ThreeWayXiaolongbaoCard,
        title = "三向小笼包",
        summary = "单发攻击力 = 自身攻击力 + 所有填入三向小笼包里的最大攻击力",
    )
}
