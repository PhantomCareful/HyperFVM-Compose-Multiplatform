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
 * 钵钵鸡：普通卡，CSV `card_data_1.csv` 的「钵钵鸡」一行。
 *
 * 形态：钵钵鸡 → 飘香钵钵鸡 → 川香钵钵鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 没有可展示的分解兑换数据。
 * 真爱结晶按 `card_desc.xml` 的「钵钵鸡结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object BoboChickenCard : DefenseCard {

    override val id: String = "x11122160"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "钵钵鸡",
            image = "x11122160",
            stage = CardStage.Base,
            ability = "向前方投掷串串子弹，每隔一段时间冲出能够撞飞陆地老鼠的小鸡",
        ),
        CardForm(
            name = "飘香钵钵鸡",
            image = "x1112216e",
            stage = CardStage.First,
            ability = "小鸡威力增加",
        ),
        CardForm(
            name = "川香钵钵鸡",
            image = "x1112216f",
            stage = CardStage.Second,
            ability = "本体子弹+1，同时召唤3行小鸡",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "投掷类/单线投手",
        energy = "375",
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
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 450.0, 550.0, 660.0, 780.0,
                        900.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "小鸡间隔",
        detail = "小鸡间隔",
        values = skillValues(
            55.0, 53.0, 51.0, 49.0, 47.0, 45.0, 43.0, 41.0,
            39.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12263910", "x12263920", "x12263930", "x12263940"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3"),
        CardTrait(title = "溅射伤害", content = "溅射45%(吃投掷增幅)"),
        CardTrait(title = "攻击间隔", content = "2.5秒"),
        CardTrait(title = "召唤小鸡", content = "每隔 [小鸡时间] 秒召唤1/1/3行小鸡冲击陆军（无视幽灵鼠&非主流鼠），对BOSS造成450伤害；一转后，小鸡可对空对地"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「钵钵鸡结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "钵钵鸡结晶",
        image = "x14900134",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "溅射", content = "溅射吃投掷增幅"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
