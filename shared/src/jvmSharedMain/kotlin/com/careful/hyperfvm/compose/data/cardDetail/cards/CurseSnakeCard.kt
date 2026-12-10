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
 * 巫蛊蛇：生肖卡（喷壶类/旋转喷壶类），CSV `card_data_4.csv` 的「巫蛊蛇」一行。
 *
 * 形态：巫蛊蛇 → 暗黑巫蛊蛇 → 秘术巫蛊蛇；不转形态向周围 3×3 范围连续发射 2 波蛊毒，
 * 一转增加 1 波蛊毒并提升百分比伤害，二转范围扩大到 5×5。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 食神谱「冰摇桃桃」攻击力 +35%。
 * CSV 的附加说明是一轮总伤害口径，写在 [starTableWarning]；百分比攻击的概率解释
 * 留在 [notes] 里。
 * 真爱结晶按 `card_desc.xml` 的「巫蛊蛇结晶」（0x14900127）补。
 *
 * 售后服务：向周围连续发射蛊毒，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使只增幅「本行」的旋转喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏）；加速榨汁机同样只认旋转喷壶类（不认咖啡喷壶类），
 * 三张都挂喷壶槽，另挂全能槽；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object CurseSnakeCard : DefenseCard {

    override val id: String = "x11122470"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "巫蛊蛇",
            image = "x11122470",
            stage = CardStage.Base,
            ability = "向周围3×3范围连续发射2波蛊毒，5%的几率按照百分比伤害老鼠血量",
        ),
        CardForm(
            name = "暗黑巫蛊蛇",
            image = "x1112247e",
            stage = CardStage.First,
            ability = "增加1波蛊毒，百分比伤害提升",
        ),
        CardForm(
            name = "秘术巫蛊蛇",
            image = "x1112247f",
            stage = CardStage.Second,
            ability = "伤害范围扩大至5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "旋转喷壶类",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（不转在前、一转在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        70.0, 80.0, 90.0, 100.0, 110.0, 120.0, 140.0, 160.0, 200.0,
                        260.0, 340.0, 420.0, 500.0, 620.0, 740.0, 860.0, 980.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        105.0, 120.0, 135.0, 150.0, 165.0, 180.0, 210.0, 240.0, 300.0,
                        390.0, 510.0, 630.0, 750.0, 930.0, 1110.0, 1290.0, 1470.0,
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
        costImages = listOf("x12267010", "x12267020", "x12267030", "x12267040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（这张卡全部为 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122470", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112247e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112247f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12267010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611266", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612266", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621266", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622266", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623266", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；百分比概率与上限按原文保留。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "百分比伤害", content = "5%/8%/8%"),
        CardTrait(title = "百分比伤害上限", content = "1000/1500/1500"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰摇桃桃", effect = "攻击力提升35%", image = "card_data_cookery_3_36"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「巫蛊蛇结晶」（0x14900127）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "巫蛊蛇结晶",
        image = "x14900127",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节；星级口径已移到 [starTableWarning]。
    override val notes: String = """
        ## 百分比攻击说明
        - 每波蛊毒均有5%概率额外触发百分比攻击，秒杀非精英鼠，对精英鼠造成满血百分比伤害；实际1轮至少触发1次概率为9.75%，一转14.2625%
    """.trimIndent()

    // 星级表提醒：CSV 附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
