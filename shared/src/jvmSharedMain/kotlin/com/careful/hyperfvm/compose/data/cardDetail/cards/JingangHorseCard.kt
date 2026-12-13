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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.lineTrackingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 金刚马：生肖卡（追踪类/直线追踪），CSV `card_data_4.csv` 的「金刚马」一行。
 *
 * 形态：金刚马 → 魔铃金刚马 → 梵音金刚马；不转全屏发射 1 个群体追踪音波、可伤害幽灵鼠，
 * 一转音波 +1、攻击附加几率定身，二转音波 +1、秒杀平民鼠。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：音波全屏飞向最远的目标、沿途穿透（[AttackRoutes.LineTracking]）；
 * 拐卡名单是「喷壶增幅卡」，实际候选是加速榨汁机、魔杖蛇、塔拉萨神使
 * （[lineTrackingSpraySlot]），另挂全能槽。音波不会被反弹，不挂反弹槽。
 *
 * 相关卡片：二转（梵音金刚马）是金卡俱吠罗神使的合成材料之一。
 */
internal object JingangHorseCard : DefenseCard {

    override val id: String = "x11122660"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "金刚马",
            image = "x11122660",
            stage = CardStage.Base,
            ability = "全屏范围发射1个群体追踪攻击音波，可伤害幽灵鼠",
        ),
        CardForm(
            name = "魔铃金刚马",
            image = "x1112266e",
            stage = CardStage.First,
            ability = "音波数量+1，攻击附加几率定身",
        ),
        CardForm(
            name = "梵音金刚马",
            image = "x1112266f",
            stage = CardStage.Second,
            ability = "音波数量+1，秒杀平民鼠",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/直线追踪",
        energy = "285",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 100.0, 120.0, 140.0, 160.0, 200.0, 240.0, 280.0, 340.0,
                        400.0, 460.0, 520.0, 640.0, 800.0, 960.0, 1120.0, 1330.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12279210", "x12279220", "x12279230", "x12279240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122660", decompose = 12, exchange = 132),
            DecomposeEntry(image = "x1112266e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112266f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12279210", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12279220", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12279230", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12279240", decompose = 32, exchange = 180),
            DecomposeEntry(image = "x13611303", decompose = 18, exchange = 180),
            DecomposeEntry(image = "x13612303", decompose = 18, exchange = 180),
            DecomposeEntry(image = "x13621303", decompose = 24, exchange = 240),
            DecomposeEntry(image = "x13622303", decompose = 24, exchange = 240),
            DecomposeEntry(image = "x13623303", decompose = 24, exchange = 240),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是直线追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/2/3"),
        CardTrait(title = "一转", content = "音波附带定身效果，15%概率定身1.5秒"),
        CardTrait(title = "二转", content = "秒杀非精英鼠"),
        CardTrait(title = "索敌方式", content = "全屏索敌**最远**目标，穿透攻击沿途陆、空鼠军，命中后直线飞出"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 「定身」取自 CSV additional_info 的 🎯 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "一转后，音波附带定身效果，15%概率定身1.5秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 可直接攻击幽灵鼠且无视魂系鬼火减伤并对魂系老鼠造成1.5倍伤害
    """.trimIndent()

    // 相关卡片：这张卡是「俱吠罗神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(KuberaEnvoyCard)

    // 拐卡名单：加速榨汁机、魔杖蛇、塔拉萨神使都不限形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        lineTrackingSpraySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.LineTracking
}
