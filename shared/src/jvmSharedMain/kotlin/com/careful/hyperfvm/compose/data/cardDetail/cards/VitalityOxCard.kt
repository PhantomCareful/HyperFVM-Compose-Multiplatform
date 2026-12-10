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
import com.careful.hyperfvm.compose.data.cardDetail.CardStackAmplify
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.RotatingKettleStarTableWarning
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.rotatingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 元气牛：生肖卡（喷壶类/旋转喷壶类），CSV `card_data_4.csv` 的「元气牛」一行。
 *
 * 形态：元气牛 → 泡泡元气牛 → 酷酷元气牛；不转形态连续散发全方位伤害气泡波，
 * 场上每多 1 张同类卡伤害提升一次。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 二转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 食神谱「冰摇桃桃」攻击力 +35%。
 * CSV 的附加说明是一轮总伤害口径，写在 [starTableWarning]。
 * 真爱结晶按 `card_desc.xml` 的「元气牛结晶」（0x14900077）补。
 *
 * 叠加增幅（[stackAmplify]）：CSV 的叠加说明写
 * 「最终攻击力=基础攻击力×[1+0.1×(场上元气牛数量-1)]，上场 11 只后(2 倍)到达上限」，
 * 且任何形态的元气牛都参与叠加。系数乘在基础攻击力上：星级表攻击力行与
 * 增幅攻击力列都跟着变，售后服务里用滑杆选场上只数（1~11）。
 *
 * 售后服务：向四周散发伤害气泡波，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使只增幅「本行」的旋转喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏）；加速榨汁机同样只认旋转喷壶类（不认咖啡喷壶类），
 * 三张都挂喷壶槽，另挂全能槽；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object VitalityOxCard : DefenseCard {

    override val id: String = "x11120500"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "元气牛",
            image = "x11120500",
            stage = CardStage.Base,
            ability = "连续散发全方位伤害气泡波，场上每多1张同类卡伤害提升1次",
        ),
        CardForm(
            name = "泡泡元气牛",
            image = "x1112050e",
            stage = CardStage.First,
            ability = "范围扩大到5×5，能量守恒",
        ),
        CardForm(
            name = "酷酷元气牛",
            image = "x1112050f",
            stage = CardStage.Second,
            ability = "增加1波气泡伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "旋转喷壶类",
        energy = "225+/225/225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（不转在前、二转在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 58.0, 66.0, 74.0, 82.0, 90.0, 98.0, 110.0, 130.0,
                        150.0, 190.0, 230.0, 270.0, 310.0, 350.0, 390.0, 450.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        75.0, 87.0, 99.0, 111.0, 123.0, 135.0, 147.0, 165.0, 195.0,
                        225.0, 285.0, 345.0, 405.0, 465.0, 525.0, 585.0, 675.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.45,
            1.4,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259010", "x12259020", "x12259030", "x12259040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（这张卡全部为 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120500", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112050e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112050f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12259010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611177", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612177", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621177", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622177", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623177", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/5×5/5×5"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰摇桃桃", effect = "攻击力提升35%", image = "card_data_cookery_3_36"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「元气牛结晶」（0x14900077）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "元气牛结晶",
        image = "x14900077",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 星级表提醒：CSV 附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    // 叠加增幅：场上每多 1 只元气牛（任何形态）基础攻击力 +10%，11 只时封顶 ×2。
    override val stackAmplify: CardStackAmplify = CardStackAmplify(
        section = "叠加增幅",
        title = "场上元气牛数量",
        summary = "最终攻击力=基础攻击力×[1+0.1×(场上元气牛数量-1)]；任何形态的元气牛都参与叠加，11 只后到达上限×2。",
        maxCount = 11,
        stepPerCopy = 0.1,
    )

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
