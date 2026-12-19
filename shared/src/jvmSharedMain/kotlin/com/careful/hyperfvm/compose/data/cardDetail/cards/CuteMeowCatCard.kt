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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 卖萌喵：生肖卡（直线射击类/B型穿透类（可过火，可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「卖萌喵」一行。
 *
 * 形态：卖萌喵 → 核能卖萌喵 → 原子卖萌喵。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 食神谱「普罗旺斯鱼汤」攻击力提升10%；穿透取自 additional_info 的 🪡穿透小节；
 * 💡讲故事小节记进 [notes]。
 * 真爱结晶按 `card_desc.xml` 的「卖萌喵结晶」（0x14900067）补，
 * 「嵌入真爱谱中，可以加强卖萌喵卡片的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：喵爪沿正前方直飞并附带穿透，能过火（吃平射增幅）、可被反弹吃反弹增伤
 * （[AttackRoutes.StraightPiercingFire]）；CSV 的拐卡名单是「平射增幅卡」
 * （图标 x11190154 金牛座精灵），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：二转形态原子卖萌喵是金卡奥丁神使的合成材料之一（CSV 的 corresponding_golden_card_name）。
 */
internal object CuteMeowCatCard : DefenseCard {

    override val id: String = "x111311a0"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "卖萌喵",
            image = "x111311a0",
            stage = CardStage.Base,
            ability = "向前方发射穿透型攻击喵爪",
        ),
        CardForm(
            name = "核能卖萌喵",
            image = "x111311ae",
            stage = CardStage.First,
            ability = "攻击力提高15%",
        ),
        CardForm(
            name = "原子卖萌喵",
            image = "x111311af",
            stage = CardStage.Second,
            ability = "增加1发喵爪",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/A.直射类",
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
                        46.0, 54.0, 62.0, 70.0, 78.0, 86.0, 94.0, 109.0,
                        130.0, 170.0, 230.0, 300.0, 370.0, 450.0, 580.0, 710.0,
                        830.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        52.0, 62.0, 71.0, 80.0, 89.0, 98.0, 108.0, 125.0,
                        149.0, 195.0, 264.0, 345.0, 425.0, 517.0, 667.0, 816.0,
                        954.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12256310", "x12256320", "x12256330", "x12256340"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111311a0", decompose = 8, exchange = 30),
            DecomposeEntry(image = "x111311ae", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x111311af", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12256310", decompose = 4, exchange = 15),
            DecomposeEntry(image = "x12256320", decompose = 8, exchange = 30),
            DecomposeEntry(image = "x12256330", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x12256340", decompose = 32, exchange = 120),
            DecomposeEntry(image = "x13611141", decompose = 12, exchange = 45),
            DecomposeEntry(image = "x13612141", decompose = 12, exchange = 45),
            DecomposeEntry(image = "x13621141", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x13622141", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x13623141", decompose = 16, exchange = 60),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量一条；穿透取自 additional_info 的 🪡穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "普罗旺斯鱼汤", effect = "攻击力提升10%", image = "card_data_cookery_3_23"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「卖萌喵结晶」（0x14900067）补，
    // 「嵌入真爱谱中，可以加强卖萌喵卡片的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "卖萌喵结晶",
        image = "x14900067",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的 💡讲故事小节。
    override val notes: String = """
        ## 讲故事
        - 早期卖萌喵一转增伤30%，二转增伤35%**（相比基础形态）**，后被修复
    """.trimIndent()

    // 相关卡片：本卡是合成金卡奥丁神使的材料之一（CSV 的 corresponding_golden_card_name）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(OdinEnvoyCard)

    // 拐卡名单是「平射增幅卡」：子弹能过火吃平射增幅、可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingFire
}
