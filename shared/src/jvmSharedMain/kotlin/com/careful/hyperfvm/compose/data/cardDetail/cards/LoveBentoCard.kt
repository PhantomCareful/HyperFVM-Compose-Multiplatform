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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 爱心便当：普通卡（专业防空/陆空兼备类/A），CSV `card_data_1.csv` 的「爱心便当」一行。
 *
 * 形态：爱心便当 → 烤肠爱心便当 → 八爪鱼爱心便当。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空；也没有分解数据、食神谱与图鉴。
 *
 * 售后服务：对空对地都是直线炮弹，但 CSV 的拐卡名单是「无」——
 * 任何子弹类 / 名单类增幅都不作用于它（[AttackRoutes.GroundAir]）；全能增幅照常生效，
 * 陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object LoveBentoCard : DefenseCard {

    override val id: String = "x11122200"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "爱心便当",
            image = "x11122200",
            stage = CardStage.Base,
            ability = "连续发射2发溅射子弹攻击本行老鼠，优先整治熊孩子类鼠",
        ),
        CardForm(
            name = "烤肠爱心便当",
            image = "x1112220e",
            stage = CardStage.First,
            ability = "溅射伤害提高",
        ),
        CardForm(
            name = "八爪鱼爱心便当",
            image = "x1112220f",
            stage = CardStage.Second,
            ability = "增加1发穿透类型普通子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        energy = "180",
        subCard = "中卡😭/好卡😀/好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        110.0, 120.0, 130.0, 140.0, 160.0, 180.0, 200.0, 220.0,
                        260.0, 300.0, 340.0, 380.0, 420.0, 460.0, 510.0, 560.0,
                        610.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264210", "x12264220", "x12264230", "x12264240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2"),
        CardTrait(title = "溅射伤害", content = "3×3范围15%/35%/35%"),
        CardTrait(title = "二转", content = "发射普通子弹时追加1发穿透子弹"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「爱心便当结晶」（0x14900135）补，
    // 「嵌入真爱谱中，可以加强爱心便当的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "爱心便当结晶",
        image = "x14900135",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 子弹可以穿过岩浆和障碍攻击老鼠
        - 溅射可同时攻击到空中、陆地、地下的老鼠
        - 可以打到自身所在格的鼹鼠
        - 可以攻击身后单位，优先攻击整行任意位置的：（僵尸）非主流鼠、（变异）熊孩子鼠、电流骷髅鼠
        - 对熊孩子类鼠的溅射无法作用于其他老鼠
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
