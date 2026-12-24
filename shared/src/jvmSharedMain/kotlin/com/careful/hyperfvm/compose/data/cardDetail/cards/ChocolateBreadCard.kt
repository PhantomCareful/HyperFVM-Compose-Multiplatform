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
 * 巧克力面包：普通卡（防御类/面包类）。
 *
 * 形态：巧克力面包 → 德芙面包（能量守恒(不+)）→ 二转暂未开放，只记两个形态。
 * 星级曲线（0~16 星），只有一条体力曲线（1000 → 3020）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」，技能点 500→2000（最高级 8000），
 * 技能书 x12220610..x12220640。没有可展示的分解兑换数据。凭证一栏原表写「无」
 * （不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取）。食神谱「面包家族」
 * 体力提升 20%，记在 [cookeries]；没有图鉴与真爱结晶。附加说明保存在 [notes]。
 *
 * 售后服务：只负责阻挡老鼠的进攻并保护身后 1 格卡片，没有攻击力星级表，
 * 不做攻击力计算，也不挂拐卡槽位。
 */
internal object ChocolateBreadCard : DefenseCard {

    override val id: String = "x11140020"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "巧克力面包",
            image = "x11140020",
            stage = CardStage.Base,
            ability = "阻挡老鼠的进攻,并且能保护身后1格的卡片不受对战攻击的伤害",
        ),
        CardForm(
            name = "德芙面包",
            image = "x1114002e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/面包类",
        energy = "125+/125",
        subCard = "好卡😀",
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
                        1000.0, 1050.0, 1100.0, 1150.0, 1230.0, 1310.0, 1390.0, 1500.0, 1610.0,
                        1720.0, 1820.0, 2020.0, 2220.0, 2420.0, 2620.0, 2820.0, 3020.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；技能点 500→2000（最高级 8000）。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 18.0, 15.0,
            12.0,
        ),
        costs = listOf(500, 750, 1000, 1250, 1500, 1750, 2000, 8000),
        costImages = listOf("x12220610", "x12220620", "x12220630", "x12220640"),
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
