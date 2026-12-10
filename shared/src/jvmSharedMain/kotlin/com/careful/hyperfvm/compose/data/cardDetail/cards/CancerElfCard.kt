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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.dartTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 巨蟹座精灵：星座卡（追踪类/飞镖追踪），CSV `card_data_4.csv` 的「巨蟹座精灵」一行。
 *
 * 形态：巨蟹座精灵 → 巨蟹座战将 → 巨蟹座星宿。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没有 `skill_image_id`，
 * 技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「星座碎片」；物品名由星座卡模板按行补齐。
 * 食神谱「海鲜烧烤」的激活条件（星座卡收集点≥21）没有独立字段，写进 effect 括号里，
 * 不影响攻击力提升的正则解析；图鉴原文是「收集7张卡片，攻击力提升10%」，
 * 按现有「加成，激活条件」口径归一化。真爱结晶按 `card_desc.xml` 的「巨蟹座结晶」补。
 *
 * 售后服务：大钳子全屏跟踪（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[dartTrackingSlot]），另挂全能槽；钳子不是反弹子弹，不挂反弹槽。
 * 这张卡是合成狄安娜神使的必要素材（二转巨蟹座星宿）。
 */
internal object CancerElfCard : DefenseCard {

    override val id: String = "x11130064"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "巨蟹座精灵",
            image = "x11130064",
            stage = CardStage.Base,
            ability = "扔出4发强力大钳子，全屏跟踪，无死角攻击！",
        ),
        CardForm(
            name = "巨蟹座战将",
            image = "x111300de",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "巨蟹座星宿",
            image = "x111300df",
            stage = CardStage.Second,
            ability = "增加2发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "追踪类/飞镖追踪",
        energy = "225+/225/225",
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
                        12.0, 14.0, 17.0, 19.0, 22.0, 24.0, 26.0, 31.0,
                        38.0, 48.0, 66.0, 84.0, 102.0, 120.0, 138.0, 156.0,
                        176.0,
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
            3.5, 3.45, 3.4, 3.35, 3.3, 3.25, 3.2, 3.15,
            2.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241710", "x12241720", "x12241730", "x12241740"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130064", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x111300de", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x111300df", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12241710", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12241720", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12241730", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12241740", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13611055", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13612055", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13621055", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13622055", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13623055", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "4/4/6"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    // 食神谱的攻击力提升要星座卡收集点≥21 才激活，条件写进 effect 括号。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "海鲜烧烤",
            effect = "攻击力提升10%（星座卡收集点≥21可激活）",
            image = "card_data_cookery_3_14",
        ),
    )

    // 图鉴原文是「收集7张卡片，攻击力提升10%」，按「加成，激活条件」口径归一化。
    override val collections: List<String> = listOf(
        "攻击力提升10%，收集7张卡片可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「巨蟹座结晶」（0x14900024）补，
    // 「嵌入真爱谱中，可以加强巨蟹座的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "巨蟹座结晶",
        image = "x14900024",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(DianaEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
