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
import com.careful.hyperfvm.compose.data.cardDetail.dartTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 飞盘汪：生肖卡（追踪类/飞镖追踪），CSV `card_data_4.csv` 的「飞盘汪」一行。
 *
 * 形态：飞盘汪 → 大厨飞盘汪 → 名厨飞盘汪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没有 `skill_image_id`，
 * 技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 图鉴加成是「冷却时间减少5秒」，狗年生肖卡收集点≥48 可激活。
 * 真爱结晶按 `card_desc.xml` 的「飞盘汪结晶」补，「嵌入真爱谱中，可以加强飞盘汪的攻击力」→
 * 攻击力 ×1.01~×1.5。CSV 的 `corresponding_golden_card_name` 是「无」，不列相关卡片。
 *
 * 售后服务：飞盘全屏跟踪（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[dartTrackingSlot]），另挂全能槽；飞盘不是反弹子弹，不挂反弹槽。
 */
internal object FrisbeeDogCard : DefenseCard {

    override val id: String = "x11430034"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "飞盘汪",
            image = "x11430034",
            stage = CardStage.Base,
            ability = "扔出3发全屏跟踪攻击子弹",
        ),
        CardForm(
            name = "大厨飞盘汪",
            image = "x1143003e",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "名厨飞盘汪",
            image = "x1143003f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "追踪类/飞镖追踪",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 14.0, 16.0, 19.0, 22.0, 25.0, 30.0,
                        40.0, 50.0, 65.0, 80.0, 95.0, 115.0, 135.0, 155.0,
                        185.0,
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
            3.1, 3.05, 3.0, 2.95, 2.9, 2.85, 2.8, 2.75,
            2.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243410", "x12243420", "x12243430", "x12243440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11430034", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x1143003e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x1143003f", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x12243410", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12243420", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12243430", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12243440", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13611104", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13612104", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13621104", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13622104", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13623104", decompose = 8, exchange = 24),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/5"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴加成：冷却时间减少 5 秒，狗年生肖卡收集点≥48 可激活。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，狗年生肖卡收集点≥48可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「飞盘汪结晶」（0x14900051）补，
    // 「嵌入真爱谱中，可以加强飞盘汪的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "飞盘汪结晶",
        image = "x14900051",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
