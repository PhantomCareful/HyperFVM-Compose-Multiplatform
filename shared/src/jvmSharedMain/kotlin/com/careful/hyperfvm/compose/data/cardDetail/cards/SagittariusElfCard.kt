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
 * 射手座精灵：星座卡（管线类/三线类），CSV `card_data_4.csv` 的「射手座精灵」一行。
 *
 * 形态：射手座精灵 → 射手座战将 → 射手座星宿。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「星座碎片」；物品名从 `card_desc.xml` 反查。
 *
 * 攻速有两条来源：食神谱「钻石风味香槟」5%、图鉴 10%。顺序与攻击力一致——
 * 先把技能表里的攻击间隔按食神谱缩减一次、再按图鉴缩减一次，每一步的缩减量都向下取整
 * （见 `CalculationBonus.attackSpeeds` 与 `attackInterval`，食神谱在 `calculationSources()` 里排在前面）。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。这张卡是「丘比特神使」的原材料，相关卡片里能跳过去。
 */
internal object SagittariusElfCard : DefenseCard {

    override val id: String = "x111300e4"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "射手座精灵",
            image = "x111300e4",
            stage = CardStage.Base,
            ability = "同时向正前方三行发射4发强力箭，中间2发，两边各1发，威力巨大！",
        ),
        CardForm(
            name = "射手座战将",
            image = "x111300ee",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "射手座星宿",
            image = "x111300ef",
            stage = CardStage.Second,
            ability = "两边各增加一发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/三线类",
        energy = "300+/300/300",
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
                        15.0, 18.0, 21.0, 24.0, 27.0, 30.0, 33.0, 39.0,
                        48.0, 60.0, 83.0, 105.0, 128.0, 150.0, 172.0, 192.0,
                        224.0,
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
        costImages = listOf("x12241410", "x12241420", "x12241430", "x12241440"),
    )

    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111300e4", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x111300ee", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x111300ef", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12241410", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12241420", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12241430", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12241440", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13611052", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13612052", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13621052", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13622052", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13623052", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(二转加侧路)", content = "4/4/6"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "钻石风味香槟", effect = "攻击力提升10%、攻速提升5%", image = "card_data_cookery_3_11"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，星座卡收集点≥42可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「射手座结晶」（0x14900021）补，
    // 「嵌入真爱谱中，可以加强射手座的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "射手座结晶",
        image = "x14900021",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是「丘比特神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(CupidEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
