package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 双刃蛇：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「双刃蛇」一行。
 *
 * 形态：双刃蛇 → 武士双刃蛇 → 游侠双刃蛇。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。没有食神谱与图鉴。
 *
 * 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「双刃蛇结晶」（0x14900128）补，
 * 「嵌入真爱谱中，可以加强双刃蛇的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：剑气子弹附带穿透、沿正前方直飞，但不可过火、不可反弹；
 * CSV 的拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马），
 * 走只吃全能增幅的直射路线（[AttackRoutes.StraightPiercing]）。
 */
internal object DoubleBladeSnakeCard : DefenseCard {

    override val id: String = "x11122460"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "双刃蛇",
            image = "x11122460",
            stage = CardStage.Base,
            ability = "向前发射2发穿透剑气子弹，可斩杀体力不足15%的普通老鼠",
        ),
        CardForm(
            name = "武士双刃蛇",
            image = "x1112246e",
            stage = CardStage.First,
            ability = "子弹数量+1",
        ),
        CardForm(
            name = "游侠双刃蛇",
            image = "x1112246f",
            stage = CardStage.Second,
            ability = "子弹数量+1，斩杀效果提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        energy = "260",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        40.0, 45.0, 50.0, 60.0, 70.0, 80.0, 90.0, 100.0,
                        110.0, 160.0, 210.0, 300.0, 390.0, 480.0, 570.0, 660.0,
                        750.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.85,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266910", "x12266920", "x12266930", "x12266940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122460", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112246e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112246f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12266910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611265", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612265", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621265", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622265", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623265", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与斩杀各一条；穿透取自 additional_info 的穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/3/4"),
        CardTrait(title = "斩杀", content = "秒杀体力≤15%/15%/25%的非精英鼠，对精英鼠造成5/5/10倍的子弹伤害"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「双刃蛇结晶」（0x14900128）补，
    // 「嵌入真爱谱中，可以加强双刃蛇的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "双刃蛇结晶",
        image = "x14900128",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 拐卡名单是「无」：不可过火、不可反弹，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercing
}
