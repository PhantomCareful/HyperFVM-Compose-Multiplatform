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
 * 国王小笼包：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「国王小笼包」一行。
 *
 * 形态：国王小笼包 → 红心国王小笼包 → 黑心国王小笼包，承载上限 2 / 3 / 5 张。
 * 承载卡自己不打子弹：单发攻击力 = 自身攻击力 + 所有填入小笼包里的最大攻击力，
 * 所以星级表照常按自身攻击力参与增幅计算，子弹方向跟随被承载的小笼包（直线）。
 * 冷却 14 秒，技能「冷却时间」2.5~1.7 秒；转职凭证照 CSV 的价格与解锁层数拆开，
 * 凭证图从 `card_desc.xml` 反查。
 * 「不受包子类食谱加成」记在附加说明（小贴士）；没有食神谱与真爱结晶。
 *
 * 售后服务：子弹只往正前方一条直线飞（[AttackRoutes.StraightLine]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。另有一节「承载」（[carry]）：选小笼包的星级与它自己的
 * 非拐卡增幅，算出的总攻击力在增幅攻击力之后整体加上。
 */
internal object KingXiaolongbaoCard : DefenseCard {

    override val id: String = "x11630010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "国王小笼包",
            image = "x11630010",
            stage = CardStage.Base,
            ability = "可在一格中同时承载2张小笼包卡，并加强承载卡片攻击力",
        ),
        CardForm(
            name = "红心国王小笼包",
            image = "x1163001e",
            stage = CardStage.First,
            ability = "同时承载3张小笼包卡",
        ),
        CardForm(
            name = "黑心国王小笼包",
            image = "x1163001f",
            stage = CardStage.Second,
            ability = "同时承载5张小笼包卡",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "14",
        category = "传统直线类",
        energy = "125",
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
        costImages = listOf("x12240710", "x12240720", "x12240730", "x12240740"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2000",
            totalPrice = "4000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611050", layer = "80"),
                TransferCertificatePiece(image = "x13612050", layer = "80"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "4500",
            totalPrice = "13500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621050", layer = "90"),
                TransferCertificatePiece(image = "x13622050", layer = "90"),
                TransferCertificatePiece(image = "x13623050", layer = "90"),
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
        get() = AttackRoutes.StraightLine

    override val carry: CardCarry = CardCarry(
        card = XiaolongbaoCard,
        title = "小笼包",
        summary = "单发攻击力 = 自身攻击力 + 所有填入小笼包里的最大攻击力",
    )
}
