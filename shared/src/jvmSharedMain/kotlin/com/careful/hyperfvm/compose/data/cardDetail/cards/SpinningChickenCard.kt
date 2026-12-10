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
 * 转转鸡：生肖卡（喷壶类/旋转喷壶类），CSV `card_data_4.csv` 的「转转鸡」一行。
 *
 * 形态：转转鸡 → 五彩转转鸡 → 王室转转鸡；一转双发旋转攻击，二转范围威力 +20%。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），三行攻击力
 * （不转 / 一转 / 二转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 食神谱「冰摇桃桃」攻击力 +25%。
 * 图鉴加成是「冷却时间减少5秒」，鸡年生肖卡收集点≥8 可激活。
 * CSV 的附加说明是一轮总伤害口径，写在 [starTableWarning]。
 * 真爱结晶按 `card_desc.xml` 的「转转鸡结晶」（0x14900037）补。
 *
 * 售后服务：向周边发出猛烈旋转攻击，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使只增幅「本行」的旋转喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏）；加速榨汁机同样只认旋转喷壶类（不认咖啡喷壶类），
 * 三张都挂喷壶槽，另挂全能槽；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object SpinningChickenCard : DefenseCard {

    override val id: String = "x11930374"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "转转鸡",
            image = "x11930374",
            stage = CardStage.Base,
            ability = "连续快速向周边发出猛烈攻击，海陆空兼顾",
        ),
        CardForm(
            name = "五彩转转鸡",
            image = "x1193037e",
            stage = CardStage.First,
            ability = "双发旋转攻击",
        ),
        CardForm(
            name = "王室转转鸡",
            image = "x1193037f",
            stage = CardStage.Second,
            ability = "范围威力增加20%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "35",
        category = "旋转喷壶类",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，三行攻击力（不转、一转、二转）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 24.0, 27.0, 32.0,
                        37.0, 47.0, 57.0, 67.0, 77.0, 87.0, 97.0, 112.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        25.0, 29.0, 33.0, 37.0, 41.0, 45.0, 49.0, 55.0, 65.0,
                        76.0, 95.0, 115.0, 135.0, 155.0, 175.0, 195.0, 225.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        30.0, 34.0, 39.0, 44.0, 49.0, 54.0, 58.0, 66.0, 78.0,
                        90.0, 114.0, 138.0, 162.0, 186.0, 210.0, 234.0, 270.0,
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
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.4,
            1.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242210", "x12242220", "x12242230", "x12242240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（这张卡全部为 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11930374", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1193037e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1193037f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242210", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x12242220", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x12242230", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x12242240", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13611079", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13612079", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13621079", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13622079", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13623079", decompose = 4, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "5×5"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰摇桃桃", effect = "攻击力提升25%", image = "card_data_cookery_3_36"),
    )

    // 图鉴加成：冷却时间减少 5 秒，鸡年生肖卡收集点≥8 可激活。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，鸡年生肖卡收集点≥8可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「转转鸡结晶」（0x14900037）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "转转鸡结晶",
        image = "x14900037",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 星级表提醒：CSV 附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
