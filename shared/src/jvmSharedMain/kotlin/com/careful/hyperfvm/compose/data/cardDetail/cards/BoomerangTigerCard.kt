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
 * 回旋虎：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类），
 * CSV `card_data_4.csv` 的「回旋虎」一行。
 *
 * 形态：回旋虎 → 高能回旋虎 → 宗师回旋虎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。
 * 真爱结晶按 `card_desc.xml` 的「回旋虎结晶」（0x14900083）补，
 * 「嵌入真爱谱中，可以加强回旋虎的攻击力」→ 攻击力 ×1.01~×1.5。
 * 没有食神谱与图鉴。
 *
 * 售后服务：回旋镖子弹向前飞出后再飞回，飞回时背击伤害翻倍，附带穿透效果，
 * 不可过火、不可反弹；CSV 的拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，
 * 只挂全能槽（战旗马），走只吃全能增幅的回旋路线（[AttackRoutes.StraightPiercingBoomerang]），
 * 不挂反弹槽。
 */
internal object BoomerangTigerCard : DefenseCard {

    override val id: String = "x11120670"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "回旋虎",
            image = "x11120670",
            stage = CardStage.Base,
            ability = "向前发射2发可以飞回来的回旋镖子弹，飞回时背击伤害翻倍",
        ),
        CardForm(
            name = "高能回旋虎",
            image = "x1112067e",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "宗师回旋虎",
            image = "x1112067f",
            stage = CardStage.Second,
            ability = "背击伤害再翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类",
        energy = "200+",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条攻击力曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        160.0, 200.0, 240.0, 280.0, 380.0, 580.0, 780.0, 980.0,
                        1180.0,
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
            2.6, 2.55, 2.5, 2.45, 2.4, 2.35, 2.3, 2.2,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260210", "x12260220", "x12260230", "x12260240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120670", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112067e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112067f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12260210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611190", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612190", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621190", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622190", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623190", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与背击伤害倍数各一条；
    // 穿透取自 additional_info 的 🪡穿透 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/3/3"),
        CardTrait(title = "背击伤害倍数", content = "2/2/3"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「回旋虎结晶」（0x14900083）补，
    // 「嵌入真爱谱中，可以加强回旋虎的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "回旋虎结晶",
        image = "x14900083",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的 💡讲故事小节。
    override val notes: String = """
        ## 讲故事
        - 测试期回旋虎的攻击力比现在高，攻击速度比现在快，并且能量守恒，但正式更新时迎来一波削弱
    """.trimIndent()

    // 拐卡名单是「无」：吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马）；
    // 子弹不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingBoomerang
}
