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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 巧克力投手：普通卡，CSV `card_data_1.csv` 的「巧克力投手」一行。
 *
 * 形态：巧克力投手 → 浓情巧克力投手 → 脆心巧克力投手。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 没有可展示的分解兑换数据。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶一栏不写。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object ChocolateThrowerCard : DefenseCard {

    override val id: String = "x11130080"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "巧克力投手",
            image = "x11130080",
            stage = CardStage.Base,
            ability = "1/3的几率投掷出附加定身效果的巧克力，定身时间4s",
        ),
        CardForm(
            name = "浓情巧克力投手",
            image = "x1113001e",
            stage = CardStage.First,
            ability = "定身时间延长3秒",
        ),
        CardForm(
            name = "脆心巧克力投手",
            image = "x1113001f",
            stage = CardStage.Second,
            ability = "连投2发炮巧克力",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "125",
        subCard = "中卡😭",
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
                        20.0, 25.0, 30.0, 35.0, 40.0, 50.0, 60.0, 70.0,
                        85.0, 100.0, 120.0, 140.0, 160.0, 180.0, 200.0, 220.0,
                        240.0,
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
            3.0, 2.9, 2.8, 2.7, 2.6, 2.4, 2.2, 2.0,
            1.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210b10", "x12210b20", "x12210b30", "x12210b40"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "巧克力", content = "单体定身4/7/7秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute("底座", "可作为巧克力大炮的底座"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
