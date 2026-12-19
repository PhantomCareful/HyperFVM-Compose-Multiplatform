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
 * 小猪米花机：生肖卡（直线射击类/B型穿透类（可过火，可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「小猪米花机」一行。
 *
 * 形态：小猪米花机 → 巧克力米花机 → 金箔米花机。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 需要底座（以玉蜀黍为底座）与穿透（一转后子弹才附带）取自 additional_info 的小节；
 * 图鉴记在 [collections]；食神谱没有。
 * 真爱结晶按 `card_desc.xml` 的「小猪米花机结晶」（0x14900058）补，
 * 「嵌入真爱谱中，可以加强小猪米花机的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：子弹沿正前方直飞并附带穿透，能过火（吃平射增幅）、可被反弹吃反弹增伤
 * （[AttackRoutes.StraightPiercingFire]）；CSV 的拐卡名单是「平射增幅卡」
 * （图标 x11190154 金牛座精灵），挂平射 / 全能 / 反弹三个槽位。
 */
internal object PigPopcornMachineCard : DefenseCard {

    override val id: String = "x11120100"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "小猪米花机",
            image = "x11120100",
            stage = CardStage.Base,
            ability = "套在玉蜀黍卡片上使用，使玉蜀黍的子弹变成穿透",
        ),
        CardForm(
            name = "巧克力米花机",
            image = "x1112010e",
            stage = CardStage.First,
            ability = "子弹威力增加30%",
        ),
        CardForm(
            name = "金箔米花机",
            image = "x1112010f",
            stage = CardStage.Second,
            ability = "增加3发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/A.直射类",
        energy = "325",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        14.0, 19.0, 23.0, 26.0, 29.0, 33.0, 36.0, 42.0,
                        53.0, 67.0, 92.0, 118.0, 143.0, 169.0, 193.0, 219.0,
                        244.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12244410", "x12244420", "x12244430", "x12244440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120100", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1112010e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112010f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12244410", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12244420", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12244430", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x12244440", decompose = 32, exchange = 96),
            DecomposeEntry(image = "x13611122", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612122", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621122", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622122", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623122", decompose = 16, exchange = 48),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量一条；需要底座与穿透取自 additional_info 的小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/6"),
        CardTrait(title = "需要底座", content = "以玉蜀黍为底座"),
        CardTrait(title = "穿透", content = "一转后，子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻击力提升10%，猪年生肖卡收集点≥72可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「小猪米花机结晶」（0x14900058）补，
    // 「嵌入真爱谱中，可以加强小猪米花机的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "小猪米花机结晶",
        image = "x14900058",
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
