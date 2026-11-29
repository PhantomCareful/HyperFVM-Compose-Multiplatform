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
 * 猪猪猎手：生肖卡（管线类/三线类），CSV `card_data_4.csv` 的「猪猪猎手」一行。
 *
 * 形态：猪猪猎手 → 青铜猪猪猎手 → 王者猪猪猎手。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 子弹带穿透（`additional_info` 的「穿透」小节）；图鉴是攻击力加成，不是攻速。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。图鉴的「攻击力提升10%」乘在攻击力公式的图鉴一段。
 */
internal object PigHunterCard : DefenseCard {

    override val id: String = "x11120130"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "猪猪猎手",
            image = "x11120130",
            stage = CardStage.Base,
            ability = "向正前方3行射出带有穿透效果的子弹",
        ),
        CardForm(
            name = "青铜猪猪猎手",
            image = "x1112013e",
            stage = CardStage.First,
            ability = "中间行增加1发子弹",
        ),
        CardForm(
            name = "王者猪猪猎手",
            image = "x1112013f",
            stage = CardStage.Second,
            ability = "侧路2行各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/三线类",
        energy = "325",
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
                        13.0, 15.0, 18.0, 20.0, 23.0, 25.0, 28.0, 33.0,
                        41.0, 52.0, 71.0, 91.0, 110.0, 130.0, 149.0, 169.0,
                        194.0,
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
            1.2, 1.15, 1.1, 1.05, 1.0, 0.95, 0.9, 0.85,
            0.8,
        ),
        // 这张卡前 7 级的技能点是全表最低的一档（400 起），第 8 级跳到 8000。
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12244710", "x12244720", "x12244730", "x12244740"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120130", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1112013e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112013f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12244710", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12244720", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12244730", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x12244740", decompose = 32, exchange = 96),
            DecomposeEntry(image = "x13611125", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612125", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621125", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622125", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623125", decompose = 16, exchange = 48),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/6（一转加中路，二转加侧路）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；这条是攻击力加成，乘在攻击力公式的图鉴一段。
    override val collections: List<String> = listOf(
        "攻击力提升10%，猪年生肖卡收集点≥72可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「猪猪猎手结晶」（0x14900060）补，
    // 「嵌入真爱谱中，可以加强猪猪猎手的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "猪猪猎手结晶",
        image = "x14900060",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
