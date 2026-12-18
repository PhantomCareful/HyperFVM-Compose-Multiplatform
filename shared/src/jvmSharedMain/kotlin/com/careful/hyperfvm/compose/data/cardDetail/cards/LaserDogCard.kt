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
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 激光汪：生肖卡（直线射击类/特殊直线类），CSV `card_data_4.csv` 的「激光汪」一行。
 *
 * 形态：激光汪 → 高频激光汪 → 超频激光汪。
 * 游戏内一共有三个成长阶段（每 30 秒自动成长一次，共成长 2 次），三个阶段的攻击力
 * 各是一条曲线：星级表按 CSV 的 `star_detail` 分成「1阶段」「2阶段」「3阶段」三条行
 * （0~16 星）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级：CSV 的 `skill_detail`
 * 把 1 阶段与 2/3 阶段的攻击间隔分成两列排开，技能书是 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」，本体 / 技能书 / 凭证都有数值。
 * 食神谱没有；图鉴是「攻速提升5%」。
 *
 * 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「激光汪结晶」（0x14900052）补，
 * 「嵌入真爱谱中，可以加强激光汪的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：CSV 的拐卡名单是「无」：没有专属拐卡（名单类 / 子弹类增幅都吃不到），
 * 所有形态的子弹也不能被反弹，所以只挂全能槽（[universalSlot]）——战旗马的全能增幅
 * 仍然生效；三个阶段的攻击力行共用单向直线路线（[AttackRoutes.StraightLineNoAmplifier]，
 * 只吃全能增幅），「各种数据」里照常出三条增幅攻击力列。
 * 图鉴的「攻速提升5%」在技能表里按帧折算两列攻击间隔：省下的帧数向下取整，不足 1 帧不生效。
 */
internal object LaserDogCard : DefenseCard {

    override val id: String = "x11130164"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "激光汪",
            image = "x11130164",
            stage = CardStage.Base,
            ability = "超强直线攻击，每隔30秒后自动成长，共成长2次",
        ),
        CardForm(
            name = "高频激光汪",
            image = "x1113016e",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "超频激光汪",
            image = "x1113016f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "直线射击类/特殊直线类",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(1阶段、2阶段、3阶段)」，
    // 三个成长阶段各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(1阶段、2阶段、3阶段)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "1阶段",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 100.0, 110.0, 120.0, 140.0, 160.0, 180.0, 210.0,
                        260.0, 330.0, 450.0, 570.0, 700.0, 830.0, 960.0, 1090.0,
                        1240.0,
                    ),
                ),
                StatRow(
                    label = "2阶段",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 90.0, 100.0, 110.0, 130.0, 150.0, 170.0, 190.0,
                        230.0, 320.0, 430.0, 540.0, 650.0, 760.0, 880.0, 1000.0,
                        1140.0,
                    ),
                ),
                StatRow(
                    label = "3阶段",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 55.0, 60.0, 65.0, 70.0, 80.0, 90.0, 110.0,
                        140.0, 170.0, 230.0, 300.0, 360.0, 430.0, 490.0, 560.0,
                        640.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill_detail 把「1阶段」「2/3阶段」分两行，技能表按两列排开，
    // Lv0~Lv8 共 9 级；技能书图取 decompose_image_id_skill_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔(1阶段、2/3阶段)",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243510", "x12243520", "x12243530", "x12243540"),
        series = listOf(
            SkillSeries(
                label = "1阶段",
                values = skillValues(
                    1.1, 1.05, 1.0, 0.95, 0.9, 0.85, 0.8, 0.75,
                    0.7,
                ),
            ),
            SkillSeries(
                label = "2/3阶段",
                values = skillValues(
                    1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0,
                    0.95,
                ),
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130164", decompose = 4, exchange = 36),
            DecomposeEntry(image = "x1113016e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x1113016f", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x12243510", decompose = 2, exchange = 18),
            DecomposeEntry(image = "x12243520", decompose = 4, exchange = 36),
            DecomposeEntry(image = "x12243530", decompose = 8, exchange = 72),
            DecomposeEntry(image = "x12243540", decompose = 16, exchange = 144),
            DecomposeEntry(image = "x13611106", decompose = 6, exchange = 54),
            DecomposeEntry(image = "x13612106", decompose = 6, exchange = 54),
            DecomposeEntry(image = "x13621106", decompose = 8, exchange = 72),
            DecomposeEntry(image = "x13622106", decompose = 8, exchange = 72),
            DecomposeEntry(image = "x13623106", decompose = 8, exchange = 72),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，中路与侧路子弹数量各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "中路子弹数量", content = "1/2/2"),
        CardTrait(title = "侧路子弹数量", content = "1/2/3**（仅第3阶段存在侧路子弹）**"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里两列攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升5%，狗年生肖卡收集点≥24可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「激光汪结晶」（0x14900052）补，
    // 「嵌入真爱谱中，可以加强激光汪的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "激光汪结晶",
        image = "x14900052",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 里第一个 🤔 小节；图鉴加成不在这里。
    override val notes: String = """
        ## 附加说明
        - 每30秒成长一次
    """.trimIndent()

    // 拐卡名单是「无」：没有专属拐卡，也不能被反弹，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLineNoAmplifier
}
