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
import com.careful.hyperfvm.compose.data.cardDetail.multiDirectionFiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 大师兔：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类），
 * CSV `card_data_4.csv` 的「大师兔」一行。
 *
 * 形态：大师兔 → 黑带大师兔 → 功夫大师兔。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」，本体 / 技能书 / 凭证都有数值。
 * 真爱结晶按 `card_desc.xml` 的「大师兔结晶」（0x14900087）补，
 * 「嵌入真爱谱中，可以加强大师兔的攻击力」→ 攻击力 ×1.01~×1.5。
 * 没有食神谱与图鉴，附加说明只有 🪡穿透 一条。
 *
 * 售后服务：向前方 3 行分别发射回旋子弹，附带穿透效果，不可过火、不可反弹；
 * CSV 的拐卡名单是「五向增幅卡」（图标 x1112258a 弗雷神使），但名单比 5 方向类窄——
 * 只有三转及以后的弗雷神使能增幅多向类卡（[multiDirectionFiveWaySlot]），
 * 龙须面 / 五谷丰登 / 五行蛇都不列；走吃五向增幅（名单类）的回旋路线
 * （[AttackRoutes.StraightPiercingBoomerangFiveWay]），另挂全能槽（战旗马），不挂反弹槽。
 */
internal object MasterRabbitCard : DefenseCard {

    override val id: String = "x11120810"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "大师兔",
            image = "x11120810",
            stage = CardStage.Base,
            ability = "向前方3行分别发射1发回旋子弹",
        ),
        CardForm(
            name = "黑带大师兔",
            image = "x1112081e",
            stage = CardStage.First,
            ability = "子弹攻击力提高30%",
        ),
        CardForm(
            name = "功夫大师兔",
            image = "x1112081f",
            stage = CardStage.Second,
            ability = "每路增加2发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、一转)」，
    // 不转与一转各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        35.0, 40.0, 45.0, 55.0, 65.0, 75.0, 85.0, 95.0,
                        105.0, 135.0, 165.0, 195.0, 225.0, 345.0, 465.0, 580.0,
                        705.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        45.0, 52.0, 58.0, 71.0, 84.0, 97.0, 110.0, 123.0,
                        136.0, 175.0, 214.0, 253.0, 292.0, 448.0, 604.0, 754.0,
                        916.0,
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
        costImages = listOf("x12261310", "x12261320", "x12261330", "x12261340"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120810", decompose = 8, exchange = 66),
            DecomposeEntry(image = "x1112081e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112081f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12261310", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12261320", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12261330", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12261340", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611201", decompose = 12, exchange = 81),
            DecomposeEntry(image = "x13612201", decompose = 12, exchange = 81),
            DecomposeEntry(image = "x13621201", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622201", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623201", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，单方向子弹数量与背击伤害倍数各一条；
    // 穿透取自 additional_info 的 🪡穿透 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "单方向子弹数量", content = "1/1/3"),
        CardTrait(title = "背击伤害倍数", content = "2/2/3"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「大师兔结晶」（0x14900087）补，
    // 「嵌入真爱谱中，可以加强大师兔的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "大师兔结晶",
        image = "x14900087",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 一转提升30%，二转提升300%，所以二转起用
    """.trimIndent()

    // 拐卡名单是「五向增幅卡」：只认三转及以后的弗雷神使（多向类五向槽），
    // 不可过火、不可反弹、不挂反弹槽；另挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        multiDirectionFiveWaySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingBoomerangFiveWay
}
