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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.trackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 马卡龙烤箱：普通卡，CSV `card_data_1.csv` 的「马卡龙烤箱」一行。
 *
 * 形态：马卡龙烤箱 → 抹茶马卡龙烤箱 → 幻彩马卡龙烤箱。
 * 星级只有一条「攻击力」曲线，三个形态共用（CSV 的 `star` 单元格没按形态拆）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 没有可展示的分解兑换数据，也没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：这张卡的拐卡名单是个特例——CSV 写的是「塔利亚神使 / 精灵龙」，
 * 两张都是追踪增幅（名单类）而不是投手增幅卡。所以只挂追踪增幅槽（[trackingSlot]）+ 全能增幅槽，
 * 不挂投掷增幅槽；攻击路线也吃追踪增幅而不是投掷增幅（[AttackRoutes.TrackingRosterThrow]）。
 * 「追踪」在二转才解锁，但不转 / 一转打出的 3 行投掷物同样在追踪增幅名单里，槽位不分形态。
 */
internal object MacaronOvenCard : DefenseCard {

    override val id: String = "x11122690"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "马卡龙烤箱",
            image = "x11122690",
            stage = CardStage.Base,
            ability = "向3行范围内发射高温马卡龙，可对目标造成持续伤害",
        ),
        CardForm(
            name = "抹茶马卡龙烤箱",
            image = "x1112269e",
            stage = CardStage.First,
            ability = "可伤害空中老鼠，并对雪山老鼠伤害翻倍",
        ),
        CardForm(
            name = "幻彩马卡龙烤箱",
            image = "x1112269f",
            stage = CardStage.Second,
            ability = "可追踪攻击5行范围内老鼠",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "220",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        6.0, 7.0, 8.0, 9.0, 11.0, 13.0, 16.0, 19.0,
                        23.0, 27.0, 31.0, 35.0, 42.0, 49.0, 56.0, 63.0,
                        70.0,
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
            3.0, 2.9, 2.8, 2.7, 2.6, 2.5, 2.3, 2.1,
            1.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12282210", "x12282220", "x12282230", "x12282240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "索敌范围", content = "3/3/5行中距离最近的鼠军"),
        CardTrait(title = "子弹范围", content = "3×3"),
        CardTrait(title = "一转", content = "可攻击空军，且对雪山老鼠（含变异形态和BOSS以及查理大帝鼠）造成**2倍伤害**",),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.1秒
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(trackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingRosterThrow
}
