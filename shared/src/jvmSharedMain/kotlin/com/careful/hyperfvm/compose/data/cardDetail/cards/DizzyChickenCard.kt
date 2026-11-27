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
 * 呆呆鸡：生肖卡，CSV `card_data_4.csv` 的「呆呆鸡」一行。
 *
 * 形态：呆呆鸡 → 水遁呆呆鸡 → 贤圣呆呆鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「二转」两条攻击力行分别对应不转与二转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * `additional_info` 只有图鉴，没有附加说明。
 *
 * 售后服务：子弹全部往前后两个方向直飞（[AttackRoutes.ForwardBack]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。图鉴的「攻速提升5%」在技能表里按帧折算攻击间隔：
 * 省下的帧数向下取整，不足 1 帧不生效。
 */
internal object DizzyChickenCard : DefenseCard {

    override val id: String = "x11130304"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "呆呆鸡",
            image = "x11130304",
            stage = CardStage.Base,
            ability = "对前后方各发射2发强力子弹，威力与实力的象征！",
        ),
        CardForm(
            name = "水遁呆呆鸡",
            image = "x1113030e",
            stage = CardStage.First,
            ability = "前方增加一发子弹",
        ),
        CardForm(
            name = "贤圣呆呆鸡",
            image = "x1113030f",
            stage = CardStage.Second,
            ability = "前后各增加1发,子弹威力提升5%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "115",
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
                        11.0, 13.0, 15.0, 18.0, 20.0, 22.0, 24.0, 29.0,
                        35.0, 44.0, 61.0, 77.0, 94.0, 110.0, 127.0, 143.0,
                        163.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        11.0, 13.0, 15.0, 18.0, 21.0, 23.0, 25.0, 30.0,
                        36.0, 46.0, 64.0, 80.0, 98.0, 115.0, 133.0, 150.0,
                        171.0,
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
        costImages = listOf("x12241b10", "x12241b20", "x12241b30", "x12241b40"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130304", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x1113030e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1113030f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12241b10", decompose = 1, exchange = 3),
            DecomposeEntry(image = "x12241b20", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12241b30", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12241b40", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13611072", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13612072", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13621072", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13622072", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13623072", decompose = 4, exchange = 12),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(后+前)", content = "2+2/2+3/3+4"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升5%，鸡年生肖卡收集点≥24可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「呆呆鸡结晶」（0x14900030）补，
    // 「嵌入真爱谱中，可以加强呆呆鸡的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "呆呆鸡结晶",
        image = "x14900030",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ForwardBack
}
