package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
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
 * 可乐汪：生肖卡（喷壶类/旋转喷壶类），CSV `card_data_4.csv` 的「可乐汪」一行。
 *
 * 形态：可乐汪 → 冰摇可乐汪 → 星杯可乐汪；不转形态向周边大范围区域发 2 波群攻，
 * 一转攻击力 +5% 并附加减速，二转再加 1 波攻击。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），三行攻击力
 * （不转 / 一转 / 二转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 食神谱「冰摇桃桃」攻击力 +25%。
 * 图鉴加成是「冷却时间减少5秒」，狗年生肖卡收集点≥12 可激活。
 * CSV 的附加说明是一轮总伤害口径，写在 [starTableWarning]。
 * `card_desc.xml` 里没有可乐汪结晶，真爱结晶一栏留空。
 *
 * 售后服务：向周边大范围区域发出群攻，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使只增幅「本行」的旋转喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏）；加速榨汁机同样只认旋转喷壶类（不认咖啡喷壶类），
 * 三张都挂喷壶槽，另挂全能槽；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object ColaDogCard : DefenseCard {

    override val id: String = "x11930084"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "可乐汪",
            image = "x11930084",
            stage = CardStage.Base,
            ability = "连续快速向周边大范围区域发出2波猛烈群攻，海陆空兼顾",
        ),
        CardForm(
            name = "冰摇可乐汪",
            image = "x1193008e",
            stage = CardStage.First,
            ability = "攻击力提升5%，并且攻击附加减速效果",
        ),
        CardForm(
            name = "星杯可乐汪",
            image = "x1193008f",
            stage = CardStage.Second,
            ability = "再次增加1波攻击",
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
                        20.0, 24.0, 28.0, 32.0, 36.0, 40.0, 44.0, 48.0, 54.0,
                        60.0, 80.0, 100.0, 120.0, 140.0, 160.0, 180.0, 210.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        21.0, 25.0, 29.0, 33.0, 37.0, 42.0, 46.0, 50.0, 56.0,
                        63.0, 84.0, 105.0, 126.0, 147.0, 168.0, 189.0, 220.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        31.0, 37.0, 43.0, 49.0, 55.0, 63.0, 69.0, 75.0, 84.0,
                        94.0, 126.0, 157.0, 189.0, 220.0, 252.0, 283.0, 330.0,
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
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243610", "x12243620", "x12243630", "x12243640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（这张卡全部为 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11930084", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1193008e", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1193008f", decompose = 14, exchange = 0),
            DecomposeEntry(image = "x12243610", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12243620", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12243630", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12243640", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611110", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612110", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621110", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622110", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623110", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；攻击范围按 CSV 原文保留动画错误的注记。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "5×5（动画错画为3×3）"),
        CardTrait(title = "一转", content = "攻击附带减速效果，减速10秒"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰摇桃桃", effect = "攻击力提升25%", image = "card_data_cookery_3_36"),
    )

    // 图鉴加成：冷却时间减少 5 秒，狗年生肖卡收集点≥12 可激活。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，狗年生肖卡收集点≥12可激活",
    )

    // 卡片属性：CSV additional_info 的「减速」小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，攻击附带减速效果，减速10秒"),
    )

    override val notes: String = ""

    // 星级表提醒：CSV 附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
