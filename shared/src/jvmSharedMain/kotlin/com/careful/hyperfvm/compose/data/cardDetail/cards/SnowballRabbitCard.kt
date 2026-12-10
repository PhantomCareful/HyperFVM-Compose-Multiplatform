package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrossRowBoost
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spiritDragonThaliaLateTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 雪球兔：生肖卡（追踪类/散点追踪），CSV `card_data_4.csv` 的「雪球兔」一行。
 *
 * 形态：雪球兔 → 见习雪球兔 → 导师雪球兔；不转召唤雪球同时攻击全屏最多 5 只老鼠，
 * 一转后同类卡伤害可以加成，二转攻击附加溅射、数量 +3。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），CSV 只有一条「攻击力」，
 * 按原样只出一行——叠加不改变增幅前的攻击力，一转与不转数值相同，不为叠加拆同值行；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「雪球兔结晶」补。
 *
 * 叠加增幅（[crossRowBoost]）：CSV 的叠加说明写
 * 「最终攻击力=基础攻击力×[1+0.08×(场上同形态雪球兔数量-1)]，在场 9 只后(1.64 倍)到达上限」，
 * 是一转能力（[CardCrossRowBoost.stage] 是一转）：星级表照常只展示原始曲线（一转与不转
 * 增幅前相同），增幅攻击力分「不转」（基础列）与「一转」两列；售后服务只放一个开关，
 * 打开即按叠满 ×1.64，不做只数滑杆——这类卡游戏内一定会放满。
 *
 * 售后服务：雪球全屏飞向单个目标（[AttackRoutes.ScatterTracking]）；拐卡名单是精灵龙
 * 加塔利亚神使的四转与终转（[spiritDragonThaliaLateTrackingSlot]），另挂全能槽，不挂反弹槽。
 */
internal object SnowballRabbitCard : DefenseCard {

    override val id: String = "x11120830"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "雪球兔",
            image = "x11120830",
            stage = CardStage.Base,
            ability = "召唤雪球同时攻击全屏最多5只老鼠",
        ),
        CardForm(
            name = "见习雪球兔",
            image = "x1112083e",
            stage = CardStage.First,
            ability = "同类卡伤害可以加成",
        ),
        CardForm(
            name = "导师雪球兔",
            image = "x1112083f",
            stage = CardStage.Second,
            ability = "攻击附加溅射，数量+3",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "追踪类/散点追踪",
        energy = "280",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线，按原样出一行；
    // 一转与不转在增幅前的攻击力相同，叠加只体现在增幅攻击力补出的「一转」列上。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 75.0, 90.0, 105.0, 125.0, 145.0, 165.0, 195.0, 225.0,
                        265.0, 305.0, 345.0, 395.0, 495.0, 695.0, 895.0, 1195.0,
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
            5.5, 5.3, 5.1, 4.9, 4.7, 4.5, 4.3, 4.0,
            3.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261510", "x12261520", "x12261530", "x12261540"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120830", decompose = 8, exchange = 66),
            DecomposeEntry(image = "x1112083e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112083f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12261510", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12261520", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12261530", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12261540", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611203", decompose = 12, exchange = 71),
            DecomposeEntry(image = "x13612203", decompose = 12, exchange = 71),
            DecomposeEntry(image = "x13621203", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622203", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623203", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是散点追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击上限", content = "5/5/8"),
        CardTrait(title = "二转", content = "雪球附加3×3范围20%溅射伤害"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「雪球兔结晶」（0x14900089）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "雪球兔结晶",
        image = "x14900089",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明：伤害为单体、可索敌并攻击地鼠；一转叠加说明收进 [crossRowBoost] 的开关。
    override val notes: String = """
        ## 附加说明
        - 伤害为单体
        - 可索敌&攻击地鼠
    """.trimIndent()

    // 档位增幅：一转后场上 9 只同形态雪球兔叠满时基础攻击力 ×1.64。
    // 星级表不加行，增幅攻击力补一列「一转」常驻（基础取「攻击力」）；开关只给这一列乘 1.64。
    // 游戏内一定会放满 9 只，所以不放只数滑杆；关是默认档——没放满时不叠加。
    override val crossRowBoost: CardCrossRowBoost = CardCrossRowBoost(
        section = "叠加增幅",
        title = "在场9只雪球兔后\n攻击力×1.64",
        summary = "将自动计算出启用后的数据",
        stage = CardStage.First,
        baseRow = "攻击力",
        attackMultiplier = 1.64,
        attackLabel = "一转",
    )

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：精灵龙不限形态，另加塔利亚神使的四转与终转；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiritDragonThaliaLateTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ScatterTracking
}
