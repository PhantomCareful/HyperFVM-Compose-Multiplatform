package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 蓝莓信号塔塔：普通卡。
 *
 * 只有「蓝莓信号塔塔」一个形态（一转、二转都写着「暂未开放」）。没有转职凭证。星级曲线（0~16
 * 星），M / U 没有数据，页面上自动隐藏。这张卡没有品阶数据。技能 Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 */
internal object BlueberrySignalTowerCard : DefenseCard {

    override val id: String = "x11120420"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "蓝莓信号塔塔",
            image = "x11120420",
            stage = CardStage.Base,
            ability = "发射蓝莓信号波，为本行投掷卡片增加攻击力",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/子弹类增幅/B.投掷增幅",
        energy = "160",
        subCard = "中卡😭",
    )

    // 星级：0~16 星 + M / U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Throw,
            rows = listOf(
                StatRow(
                    label = "增幅倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9, 2.0,
                        2.1, 2.2, 2.4, 2.6, 2.9, 3.2, 3.5, 3.8,
                        4.1,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            35.0, 33.0, 31.0, 29.0, 27.0, 25.0, 23.0, 20.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258210", "x12258220", "x12258230", "x12258240"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 此类卡还可增幅[大地女神&导弹蛇&生煎锅类]
        - 同行多个增幅时取最大为生效数值
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
