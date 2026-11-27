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
 * 散弹牛：生肖卡，CSV `card_data_4.csv` 的「散弹牛」一行。
 *
 * 形态：散弹牛 → 威武散弹牛 → 霸气散弹牛。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，说明这张卡目前不可兑换。
 * `additional_info` 是「无」，既没有图鉴也没有附加说明。
 *
 * 售后服务：子弹往前后左右四个方向打（[AttackRoutes.FourDirection]），
 * 水平（前后）那一路吃平射增幅，垂直（左右）那一路不吃；子弹被反弹时两路都吃反弹卡的附伤。
 */
internal object ShotgunCowCard : DefenseCard {

    override val id: String = "x11120490"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "散弹牛",
            image = "x11120490",
            stage = CardStage.Base,
            ability = "分别向前后左右四方向射出2发子弹",
        ),
        CardForm(
            name = "威武散弹牛",
            image = "x1112049e",
            stage = CardStage.First,
            ability = "攻击力提升20%",
        ),
        CardForm(
            name = "霸气散弹牛",
            image = "x1112049f",
            stage = CardStage.Second,
            ability = "每路各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "195",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0, 32.0,
                        40.0, 55.0, 70.0, 85.0, 100.0, 120.0, 140.0, 160.0,
                        185.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        14.0, 16.0, 19.0, 21.0, 24.0, 26.0, 31.0, 38.0,
                        48.0, 66.0, 84.0, 102.0, 120.0, 144.0, 168.0, 192.0,
                        222.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258910", "x12258920", "x12258930", "x12258940"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120490", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112049e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112049f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12258910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611176", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612176", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621176", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622176", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623176", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(每个方向)", content = "2/2/3"),
        CardTrait(title = "子弹方向", content = "0°、180°、±90°"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「散弹牛结晶」（0x14900076）补，
    // 「嵌入真爱谱中，可以加强散弹牛的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "散弹牛结晶",
        image = "x14900076",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 索敌范围仅为本行
        - ±90°的子弹过火后子弹方向变为向右
    """.trimIndent()

    // 四方向卡只有平射这一路能吃到子弹类增幅，另一路留给反弹增伤，所以不放五向槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FourDirection
}
