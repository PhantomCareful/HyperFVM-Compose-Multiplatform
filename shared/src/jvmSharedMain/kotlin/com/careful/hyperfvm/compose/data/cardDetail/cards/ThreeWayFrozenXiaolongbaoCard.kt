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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 三向冰冻小笼包：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「三向冰冻小笼包」一行。
 *
 * 形态：只有不转「三向冰冻小笼包」，一转 / 二转暂未开放。
 * 星级曲线、技能与食神谱都与小笼包同一套口径；CSV 没有凭证、分解兑换与真爱结晶。
 * 「减速」收进「查看卡片属性」弹层，没有附加说明。
 *
 * 售后服务：子弹打「一行 + 一列」（[AttackRoutes.RowAndColumn]）：水平一行吃平射增幅，
 * 垂直一列不吃；子弹被反弹时每一路都吃反弹卡的附伤。
 */
internal object ThreeWayFrozenXiaolongbaoCard : DefenseCard {

    override val id: String = "x11130170"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "三向冰冻小笼包",
            image = "x11130170",
            stage = CardStage.Base,
            ability = "可以向一行和一列发射冰冻包子",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "传统直线类",
        energy = "225",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12211510", "x12211520", "x12211530", "x12211540"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "南翔小笼包", effect = "体力提升20%", image = "card_data_cookery_1_1"),
        CardCookery(name = "王府井包子", effect = "冷却时间减少1秒", image = "card_data_cookery_2_1"),
        CardCookery(name = "狗不理包子", effect = "攻击力提升10%", image = "card_data_cookery_3_1"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "子弹附带减速效果"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.RowAndColumn
}
