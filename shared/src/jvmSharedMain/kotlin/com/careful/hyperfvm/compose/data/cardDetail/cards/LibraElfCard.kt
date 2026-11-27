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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 天秤座精灵：星座卡，CSV `card_data_4.csv` 的「天秤座精灵」一行。
 *
 * 形态：天秤座精灵 → 天秤座战将 → 天秤座星宿。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「星座碎片」；物品名从 `card_desc.xml` 反查。
 * 食神谱「川香冒菜」的攻击力加成参与攻击力公式；图鉴的「攻速提升5%」参与技能表的攻速计算。
 *
 * 售后服务：子弹全部往前后两个方向直飞（[AttackRoutes.ForwardBack]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。这张卡同时是「阿瑞斯神使」的原材料，相关卡片里能跳过去。
 * 图鉴的攻速在技能表里按帧折算攻击间隔：省下的帧数向下取整，不足 1 帧不生效。
 */
internal object LibraElfCard : DefenseCard {

    override val id: String = "x11130074"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "天秤座精灵",
            image = "x11130074",
            stage = CardStage.Base,
            ability = "对前后方各发射3发强力子弹，威力与实力的象征！",
        ),
        CardForm(
            name = "天秤座战将",
            image = "x1113007e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "天秤座星宿",
            image = "x1113000f",
            stage = CardStage.Second,
            ability = "前后各再多出一发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "150+/150/150",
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
                        12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0, 32.0,
                        40.0, 55.0, 70.0, 85.0, 100.0, 120.0, 140.0, 160.0,
                        185.0,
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
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.05,
            0.95,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241310", "x12241320", "x12241330", "x12241340"),
    )

    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130074", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x1113007e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1113000f", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12241310", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12241320", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12241330", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12241340", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13611051", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13612051", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13621051", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13622051", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13623051", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(后+前)", content = "3+3/3+3/4+4"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "川香冒菜", effect = "攻击力提升10%", image = "card_data_cookery_3_12"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升5%，星座卡收集点≥36可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「天秤座结晶」（0x14900023）补，
    // 「嵌入真爱谱中，可以加强天秤座的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "天秤座结晶",
        image = "x14900023",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是「阿瑞斯神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(AresEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ForwardBack
}
