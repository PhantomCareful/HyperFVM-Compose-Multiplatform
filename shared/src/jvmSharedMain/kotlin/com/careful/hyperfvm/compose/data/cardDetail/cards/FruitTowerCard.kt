package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 美味水果塔：普通卡，CSV `card_data_1.csv` 的「美味水果塔」一行。
 *
 * 形态：美味水果塔 → 风车水果塔 → 巧克力风车塔。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 */
internal object FruitTowerCard : DefenseCard {

    override val id: String = "x11120700"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "美味水果塔",
            image = "x11120700",
            stage = CardStage.Base,
            ability = "转动风车，为本行投掷类子弹增加攻击力",
        ),
        CardForm(
            name = "风车水果塔",
            image = "x1112070e",
            stage = CardStage.First,
            ability = "种卡时对周围老鼠产生伤害",
        ),
        CardForm(
            name = "巧克力风车塔",
            image = "x1112070f",
            stage = CardStage.Second,
            ability = "攻击力再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/子弹类增幅/投掷增幅",
        energy = "150",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Throw,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9,
                        2.0, 2.1, 2.2, 2.4, 2.7, 3.0, 3.3, 3.5,
                        3.9,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.32, 1.43, 1.54, 1.65, 1.76, 1.87, 1.98, 2.09,
                        2.2, 2.31, 2.42, 2.64, 2.97, 3.3, 3.63, 3.85,
                        4.29,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            35.0, 33.0, 31.0, 29.0, 27.0, 25.0, 23.0, 20.0,
            17.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260510", "x12260520", "x12260530", "x12260540"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "放置时，对3×3范围造成1000物理伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 此类卡还可增幅[大地女神&导弹蛇&生煎锅类]
        - 同行多个增幅时取最大为生效数值
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    // 相关卡片：这张卡是「欧若拉神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(AuroraEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
