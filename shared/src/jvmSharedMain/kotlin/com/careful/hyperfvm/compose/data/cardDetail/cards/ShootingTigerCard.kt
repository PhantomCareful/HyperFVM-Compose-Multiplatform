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
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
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
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 投篮虎：生肖卡，CSV `card_data_4.csv` 的「投篮虎」一行。
 *
 * 形态：投篮虎 → 职业投篮虎 → 球星投篮虎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由卡种模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「投篮虎结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object ShootingTigerCard : DefenseCard {

    override val id: String = "x11120540"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "投篮虎",
            image = "x11120540",
            stage = CardStage.Base,
            ability = "向前方投掷篮球蛋糕，固定几率投射1枚炸弹",
        ),
        CardForm(
            name = "职业投篮虎",
            image = "x1112054e",
            stage = CardStage.First,
            ability = "老鼠被炸死后变灰烬",
        ),
        CardForm(
            name = "球星投篮虎",
            image = "x1112054f",
            stage = CardStage.Second,
            ability = "连投2球，炸弹威力增加",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "275",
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
                        80.0, 100.0, 120.0, 140.0, 160.0, 180.0, 210.0, 240.0,
                        270.0, 380.0, 450.0, 540.0, 630.0, 720.0, 810.0, 960.0,
                        1120.0,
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
            2.2, 2.15, 2.1, 2.05, 2.0, 1.95, 1.9, 1.85,
            1.75,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120540", decompose = 8, exchange = 54),
            DecomposeEntry(image = "x1112054e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112054f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12259210", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12259220", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12259230", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12259240", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611179", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612179", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621179", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622179", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623179", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "溅射伤害-普通子弹", content = "3×3范围30%，**吃投掷增幅**"),
        CardTrait(title = "溅射伤害-炸弹", content = "3×3范围100%，**吃投掷增幅**"),
        CardTrait(title = "一转", content = "炸弹击杀灰烬，**可被增幅**"),
        CardTrait(title = "二转", content = "炸弹秒杀不防爆老鼠，但固定900伤害，不可被增幅"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「投篮虎结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "投篮虎结晶",
        image = "x14900078",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "溅射", content = "各形态的炸弹和不转普通子弹的溅射可以对空、吃投掷增幅"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
