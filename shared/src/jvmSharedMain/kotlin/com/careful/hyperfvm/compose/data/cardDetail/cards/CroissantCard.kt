package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 牛角面包：普通卡，竞技类，CSV `card_data_1.csv` 的「牛角面包」一行。
 *
 * CSV 的 base_info 里一转、二转都写着「暂未开放」，所以只有「牛角面包」一个形态。
 * 星级表是两条体力曲线（「己方体力」「敌方体力」），体力的生存判定与对方的钻地老鼠共用一张卡，
 * 两条曲线分别记在 [blocks] 里。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * `certificate` 是「无」，没有转职凭证；也没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]（体力提升 20%，叠在两条体力曲线上）；没有图鉴，也没有真爱结晶。
 *
 * 售后服务：把卡片放在对方区域、从地下钻出来阻挡子弹，自己不发子弹，
 * 既不挂拐卡槽位，也不做攻击力计算。
 */
internal object CroissantCard : DefenseCard {

    override val id: String = "x11150040"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "牛角面包",
            image = "x11150040",
            stage = CardStage.Base,
            ability = "从对方区域冒出来，阻挡对方的子弹，帮助老鼠跨越此格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "15",
        category = "竞技类",
        energy = "125",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「体力」，己方与敌方写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力(己方、敌方)",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "己方体力",
                    kind = StatKind.Health,
                    values = stars(
                        300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0,
                        700.0, 750.0, 800.0, 850.0, 900.0, 1000.0, 1100.0, 1200.0,
                        1300.0,
                    ),
                ),
                StatRow(
                    label = "敌方体力",
                    kind = StatKind.Health,
                    values = stars(
                        300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0,
                        700.0, 750.0, 800.0, 900.0, 1000.0, 1100.0, 1200.0, 1300.0,
                        1400.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "面包家族", effect = "体力提升20%", image = "card_data_cookery_3_5"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - **己方卡片**指放置遁地的面包卡片，**敌方老鼠**指钻出地面的面包卡片，二者体力相互独立，但有一方死亡则双方均死亡
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
