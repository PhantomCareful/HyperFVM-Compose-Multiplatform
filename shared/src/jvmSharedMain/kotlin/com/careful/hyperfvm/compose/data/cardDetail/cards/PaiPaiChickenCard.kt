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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 派派鸡：生肖卡（直线射击类/B型穿透类（可过火，可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「派派鸡」一行。
 *
 * 形态：派派鸡 → 少校派派鸡 → 将军派派鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「二转攻击力」两条曲线；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 穿透与反弹取自 additional_info 的 🪡穿透 / 🍮反弹小节；图鉴记在 [collections]。
 * 真爱结晶按 `card_desc.xml` 的「派派鸡结晶」（0x14900035）补，
 * 「嵌入真爱谱中，可以加强派派鸡的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：子弹沿正前方直飞并附带穿透，能过火（吃平射增幅）、可被反弹吃反弹增伤
 * （[AttackRoutes.StraightPiercingFire]）；CSV 的拐卡名单是「平射增幅卡」
 * （图标 x11190154 金牛座精灵），挂平射 / 全能 / 反弹三个槽位。
 */
internal object PaiPaiChickenCard : DefenseCard {

    override val id: String = "x111303a4"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "派派鸡",
            image = "x111303a4",
            stage = CardStage.Base,
            ability = "连续发出三枚穿透整行的子弹，并且火盆加成",
        ),
        CardForm(
            name = "少校派派鸡",
            image = "x111303ae",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "将军派派鸡",
            image = "x111303af",
            stage = CardStage.Second,
            ability = "增加1发子弹，威力增加35%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/A.直射类",
        energy = "145",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        150.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        13.0, 16.0, 18.0, 21.0, 24.0, 27.0, 29.0, 35.0,
                        43.0, 54.0, 74.0, 94.0, 114.0, 135.0, 155.0, 175.0,
                        202.0,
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
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.4,
            1.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242010", "x12242020", "x12242030", "x12242040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111303a4", decompose = 2, exchange = 18),
            DecomposeEntry(image = "x111303ae", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x111303af", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242010", decompose = 1, exchange = 9),
            DecomposeEntry(image = "x12242020", decompose = 2, exchange = 18),
            DecomposeEntry(image = "x12242030", decompose = 4, exchange = 36),
            DecomposeEntry(image = "x12242040", decompose = 8, exchange = 72),
            DecomposeEntry(image = "x13611077", decompose = 3, exchange = 27),
            DecomposeEntry(image = "x13612077", decompose = 3, exchange = 27),
            DecomposeEntry(image = "x13621077", decompose = 4, exchange = 36),
            DecomposeEntry(image = "x13622077", decompose = 4, exchange = 36),
            DecomposeEntry(image = "x13623077", decompose = 4, exchange = 36),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；穿透与反弹取自 additional_info 的 🪡穿透 / 🍮反弹小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/5"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
        CardTrait(title = "反弹", content = "子弹可被反弹"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻速提升10%，鸡年生肖卡收集点≥40可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「派派鸡结晶」（0x14900035）补，
    // 「嵌入真爱谱中，可以加强派派鸡的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "派派鸡结晶",
        image = "x14900035",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 拐卡名单是「平射增幅卡」：子弹能过火吃平射增幅、可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingFire
}
