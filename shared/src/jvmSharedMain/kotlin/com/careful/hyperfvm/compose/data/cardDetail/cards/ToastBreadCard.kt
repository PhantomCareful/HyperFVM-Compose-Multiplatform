package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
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
 * 土司面包：普通卡（防御类/面包类）。
 *
 * 形态：只有不转「土司面包」一个形态（一转 / 二转暂未开放）。星级曲线（0~16 星），
 * 只有一条体力曲线（500 → 1740）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写
 * 「冷却时间」。技能点 800→3200 逐级 +400，最高级 8000；技能书 x12220410..x12220440。
 * 没有可展示的分解兑换数据。凭证一栏原表写「无」（不代表没有转职凭证，而是这些转职凭证
 * 不能通过威望商店获取）。食神谱「面包家族」体力提升 20%，记在 [cookeries]；没有图鉴与
 * 真爱结晶。附加说明保存在 [notes]。
 *
 * 售后服务：只负责阻挡老鼠的进攻，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 */
internal object ToastBreadCard : DefenseCard {

    override val id: String = "x11140014"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "土司面包",
            image = "x11140014",
            stage = CardStage.Base,
            ability = "能暂时阻挡老鼠的进攻",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/面包类",
        energy = "50",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条体力曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        500.0, 540.0, 580.0, 620.0, 680.0, 740.0, 800.0, 880.0, 960.0,
                        1040.0, 1140.0, 1240.0, 1340.0, 1440.0, 1540.0, 1640.0, 1740.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；技能点 800→3200（最高级 8000）。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 18.0, 15.0,
            12.0,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 8000),
        costImages = listOf("x12220410", "x12220420", "x12220430", "x12220440"),
    )

    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "面包家族", effect = "体力提升20%", image = "card_data_cookery_3_5"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 可以抵挡竞技卡的攻击
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
