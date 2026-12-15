package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 8周年蛋糕：普通卡，CSV `card_data_1.csv` 的「8周年蛋糕」一行。
 *
 * 形态：8周年蛋糕 → 8周年慕斯 → 8周年红丝绒。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 没有可展示的分解兑换数据。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶一栏不写。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 * 附加说明里的「不吃增幅」指击杀灰烬那一段伤害，投掷出去的蛋糕子弹本身仍吃投掷增幅。
 * 相关卡片：二转「8周年红丝绒」是融合卡「奶油海星刺身」（仙人球海星刺身深度融合）的材料
 * （[relatedFusionCard]）。
 */
internal object Anniversary8CakeCard : DefenseCard {

    override val id: String = "x11131090"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "8周年蛋糕",
            image = "x11131090",
            stage = CardStage.Base,
            ability = "投掷带有伤害的蛋糕子弹，以及有燃烧效果的蜡烛子弹",
        ),
        CardForm(
            name = "8周年慕斯",
            image = "x1113109e",
            stage = CardStage.First,
            ability = "子弹威力提升50%",
        ),
        CardForm(
            name = "8周年红丝绒",
            image = "x1113109f",
            stage = CardStage.Second,
            ability = "几率投掷可乐炸弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "150",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        45.0, 55.0, 65.0, 70.0, 90.0, 110.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 450.0, 550.0, 660.0, 780.0,
                        900.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        67.0, 82.0, 97.0, 105.0, 135.0, 270.0, 210.0, 255.0,
                        300.0, 345.0, 420.0, 540.0, 675.0, 825.0, 990.0, 1170.0,
                        1350.0,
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
            2.0, 1.95, 1.9, 1.85, 1.8, 1.75, 1.7, 1.65,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267710", "x12267720", "x12267730", "x12267740"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1"),
        CardTrait(title = "蜡烛子弹", content = "第3n次（n∈N+）投掷蜡烛子弹，效果为间隔1秒造成共3次单格 **50%攻击力** 的燃烧，击杀灰烬（不吃增幅）"),
        CardTrait(title = "可乐炸弹", content = "二转后，额外在第10n次（n∈N+）投掷可乐炸弹，效果为3×3范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "底座", content = "可作为巧克力大炮的底座"),
    )

    override val notes: String = """
        ## 附加说明
        - 可乐炸弹与蜡烛子弹发射相互独立
        """.trimIndent()

    // 相关卡片：二转「8周年红丝绒」参与融合卡仙人球海星刺身的深度融合；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CactusBallSeaStarSashimiCard, CardStage.FusionDeep)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
