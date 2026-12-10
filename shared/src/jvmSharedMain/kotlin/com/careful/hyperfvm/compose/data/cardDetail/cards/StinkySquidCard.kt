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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.eightDirectionFiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 怪味鱿鱼：普通卡，CSV `card_data_1.csv` 的「怪味鱿鱼」一行。
 *
 * 形态：怪味鱿鱼 → 爆汁怪味鱿鱼 → 天椒怪味鱿鱼。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「怪味鱿鱼结晶」补，「嵌入真爱谱中，可以加强怪味鱿鱼的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：8 方向子弹（[AttackRoutes.SeaStarFiveWay]），是海星类里五向名单第二复杂的卡：
 * 只有三转及以后的弗雷神使与二转的龙须面能增幅（[eightDirectionFiveWaySlot]），
 * 五谷丰登 / 五行蛇的名单不认 8 方向卡；一转后子弹可以被反弹，再挂反弹槽。
 * CSV 的拐卡名单同时写了「五向增幅卡」与「反弹」，但只有这两张五向增幅卡对这张卡生效。
 */
internal object StinkySquidCard : DefenseCard {

    override val id: String = "x11120760"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "怪味鱿鱼",
            image = "x11120760",
            stage = CardStage.Base,
            ability = "套在章鱼烧卡片上使用，向8个方向分别发射1发子弹",
        ),
        CardForm(
            name = "爆汁怪味鱿鱼",
            image = "x1112076e",
            stage = CardStage.First,
            ability = "子弹可以反弹",
        ),
        CardForm(
            name = "天椒怪味鱿鱼",
            image = "x1112076f",
            stage = CardStage.Second,
            ability = "各路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/B.章鱼类",
        energy = "155",
        subCard = "中卡😭",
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
                        32.0, 39.0, 45.0, 52.0, 65.0, 78.0, 91.0, 110.0,
                        130.0, 149.0, 182.0, 234.0, 299.0, 370.0, 448.0, 533.0,
                        630.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.05,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261010", "x12261020", "x12261030", "x12261040"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3000",
            totalPrice = "6000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611197", layer = "60"),
                TransferCertificatePiece(image = "x13612197", layer = "60"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "8500",
            totalPrice = "25500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621197", layer = "130"),
                TransferCertificatePiece(image = "x13622197", layer = "130"),
                TransferCertificatePiece(image = "x13623197", layer = "130"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "0°、±45°、±90°、±135°、180°"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "奇境下午茶", effect = "攻击力提升15%", image = "card_data_cookery_3_32"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「怪味鱿鱼结晶」（0x14900113）补，
    // 「嵌入真爱谱中，可以加强怪味鱿鱼的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "怪味鱿鱼结晶",
        image = "x14900113",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「子弹不可过火」「反弹」「需要底座」取自 CSV additional_info 的 🚫 / 🍮 / 🥣 小节；
    // 「子弹不可过火」原文只有标题、没有正文，内容留空。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "不可过火", content = "子弹不可过火"),
        CardAttribute(title = "反弹", content = "一转后，子弹可以被反弹"),
        CardAttribute(title = "需要底座", content = "以章鱼烧为底座"),
    )

    override val notes: String = ""

    // 相关卡片：二转（天椒怪味鱿鱼）参与「火影怪味鱿鱼」的初级融合；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(FireShadowStinkySquidCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        eightDirectionFiveWaySlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
