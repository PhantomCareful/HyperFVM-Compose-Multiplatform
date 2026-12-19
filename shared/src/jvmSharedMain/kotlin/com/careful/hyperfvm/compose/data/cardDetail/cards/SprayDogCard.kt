package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 喷壶汪：生肖卡（直线射击类/B型穿透类（可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「喷壶汪」一行。
 *
 * 形态：喷壶汪 → 高压喷壶汪 → 连射喷壶汪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。穿透取自 additional_info 的 🪡穿透小节；
 * 图鉴记在 [collections]；食神谱与真爱结晶都没有。
 *
 * 售后服务：子弹沿正前方直飞并附带穿透，能过火（吃平射增幅）、不可反弹
 * （[AttackRoutes.StraightPiercingFireNoRebound]，路线关闭 rebound）。
 * CSV 的拐卡名单是「平射增幅卡」（图标 x11190154 金牛座精灵），挂平射槽与全能槽（战旗马），
 * 不挂反弹槽。
 */
internal object SprayDogCard : DefenseCard {

    override val id: String = "x11130190"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "喷壶汪",
            image = "x11130190",
            stage = CardStage.Base,
            ability = "对正前方一整行发射1颗穿透攻击子弹",
        ),
        CardForm(
            name = "高压喷壶汪",
            image = "x1113019e",
            stage = CardStage.First,
            ability = "攻击力提升30%",
        ),
        CardForm(
            name = "连射喷壶汪",
            image = "x1113019f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "8",
        category = "直线射击类/B型穿透类（可过火，不可反弹）/A.直射类",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 10.0, 10.0, 10.0, 10.0, 10.0, 20.0, 20.0,
                        30.0, 40.0, 60.0, 70.0, 90.0, 100.0, 120.0, 130.0,
                        150.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        13.0, 13.0, 13.0, 13.0, 13.0, 13.0, 26.0, 26.0,
                        39.0, 52.0, 78.0, 91.0, 117.0, 130.0, 156.0, 169.0,
                        195.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // 技能书图取分解兑换表里的 decompose_image_id_skill_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.6, 1.55, 1.5, 1.45, 1.4, 1.35, 1.25, 1.15,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12244110", "x12244120", "x12244130", "x12244140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130190", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1113019e", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1113019f", decompose = 14, exchange = 0),
            DecomposeEntry(image = "x12244110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611117", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612117", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621117", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622117", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623117", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量一条；穿透取自 additional_info 的 🪡穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻速提升10%，狗年生肖卡收集点≥60可激活",
    )

    override val notes: String = ""

    // 拐卡名单是「平射增幅卡」：子弹能过火吃平射增幅，另挂全能槽；
    // 属于不可反弹的 B 型穿透类，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingFireNoRebound
}
