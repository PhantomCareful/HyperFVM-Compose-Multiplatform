package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 香肠：普通卡（专业防空/陆空兼备类/A）。
 *
 * 形态：只有不转「香肠」，一转 / 二转都是「暂未开放」。星级曲线（0~16 星），单行攻击力。
 * 技能表对空、对地各一行间隔（「对空间隔」「对地间隔」），Lv0~Lv8 共 9 级。凭证一栏留空；
 * 也没有分解数据、食神谱与图鉴。没有真爱结晶。
 *
 * 售后服务：对空对地都是直线炮弹，但拐卡名单是「无」——任何子弹类 / 名单类增幅都不作用于它
 * （[AttackRoutes.GroundAir]）；全能增幅照常生效，陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object SausageCard : DefenseCard {

    override val id: String = "x11130110"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "香肠",
            image = "x11130110",
            stage = CardStage.Base,
            ability = "能攻击地上和空中的老鼠",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        energy = "125",
        subCard = "中卡😭",
    )

    // 星级：0~16 星。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 14.0, 15.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：「攻击间隔(对空、对地)」两行数值，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔(对空、对地)",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210610", "x12210620", "x12210630", "x12210640"),
        series = listOf(
            SkillSeries(
                label = "对空间隔",
                values = skillValues(
                    2.5, 2.45, 2.4, 2.35, 2.3, 2.25, 2.2, 2.15,
                    2.1,
                ),
            ),
            SkillSeries(
                label = "对地间隔",
                values = skillValues(
                    1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
                    0.9,
                ),
            ),
        ),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 攻击空军时长高
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
