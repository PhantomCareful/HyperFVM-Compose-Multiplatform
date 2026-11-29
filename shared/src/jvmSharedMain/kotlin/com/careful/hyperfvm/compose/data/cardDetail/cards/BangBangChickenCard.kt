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
 * 砰砰鸡：生肖卡（管线类/三线类），CSV `card_data_4.csv` 的「砰砰鸡」一行。
 *
 * 形态：砰砰鸡 → 固岩砰砰鸡 → 暗殇砰砰鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转」「二转」两条攻击力行分别对应不转与二转形态（二转额外提升子弹威力）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * `additional_info` 只有图鉴，没有食神谱与附加说明。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。图鉴的「攻速提升10%」在技能表里按帧折算攻击间隔：
 * 省下的帧数向下取整，不足 1 帧不生效。
 */
internal object BangBangChickenCard : DefenseCard {

    override val id: String = "x111303e4"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "砰砰鸡",
            image = "x111303e4",
            stage = CardStage.Base,
            ability = "可以同时攻击前方三条线",
        ),
        CardForm(
            name = "固岩砰砰鸡",
            image = "x111303ee",
            stage = CardStage.First,
            ability = "中间增加1发子弹",
        ),
        CardForm(
            name = "暗殇砰砰鸡",
            image = "x111303ef",
            stage = CardStage.Second,
            ability = "两边各增加1发,子弹威力提升5%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/三线类",
        energy = "225",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        13.0, 16.0, 18.0, 21.0, 23.0, 26.0, 29.0, 34.0,
                        42.0, 52.0, 72.0, 91.0, 111.0, 130.0, 150.0, 169.0,
                        194.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        13.0, 16.0, 18.0, 22.0, 24.0, 27.0, 30.0, 35.0,
                        44.0, 54.0, 75.0, 95.0, 116.0, 136.0, 157.0, 177.0,
                        203.0,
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
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.05,
            0.95,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241c10", "x12241c20", "x12241c30", "x12241c40"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111303e4", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x111303ee", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x111303ef", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12241c10", decompose = 1, exchange = 3),
            DecomposeEntry(image = "x12241c20", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12241c30", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12241c40", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13611073", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13612073", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13621073", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13622073", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13623073", decompose = 4, exchange = 12),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/6（一转加中路，二转加侧路）"),
        CardTrait(title = "二转", content = "子弹威力提升5%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，鸡年生肖卡收集点≥24可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「砰砰鸡结晶」（0x14900034）补，
    // 「嵌入真爱谱中，可以加强砰砰鸡的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "砰砰鸡结晶",
        image = "x14900034",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
