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
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 炭烧海星：普通卡，CSV `card_data_1.csv` 的「炭烧海星」一行。
 *
 * 形态：炭烧海星 → 芝士焗海星 → 芥末海星刺身。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「炭烧海星结晶」补，「嵌入真爱谱中，可以加强炭烧海星的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向的子弹对增幅卡一视同仁：
 * 五向增幅、反弹增伤、全能增幅对五个方向全部有效，所以不分方向。
 * CSV 的拐卡名单只有「五向增幅卡」，不挂平射槽；二转后子弹可以被反弹，挂反弹槽。
 * 二转「芥末海星刺身」是融合卡「仙人球海星刺身」初级融合的材料（[relatedFusionCard]）。
 */
internal object CharcoalGrilledSeaStarCard : DefenseCard {

    override val id: String = "x11130200"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "炭烧海星",
            image = "x11130200",
            stage = CardStage.Base,
            ability = "同时向5个方向射出星星子弹。可直接在海底生存",
        ),
        CardForm(
            name = "芝士焗海星",
            image = "x1113020e",
            stage = CardStage.First,
            ability = "可在陆地使用",
        ),
        CardForm(
            name = "芥末海星刺身",
            image = "x1113020f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "海星类",
        energy = "175",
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
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 460.0, 570.0, 690.0, 820.0,
                        970.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243910", "x12243920", "x12243930", "x12243940"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1800",
            totalPrice = "3600",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611114", layer = "25"),
                TransferCertificatePiece(image = "x13612114", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3500",
            totalPrice = "10500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621114", layer = "60"),
                TransferCertificatePiece(image = "x13622114", layer = "65"),
                TransferCertificatePiece(image = "x13623114", layer = "70"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "±35.26°，±90°，180°"),
        CardTrait(title = "一转", content = "可在非海底携带"),
        CardTrait(title = "二转", content = "子弹可以被反弹"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "海鲜大咖", effect = "攻击力提升10%", image = "card_data_cookery_3_29"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「炭烧海星结晶」（0x14900054）补，
    // 「嵌入真爱谱中，可以加强炭烧海星的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "炭烧海星结晶",
        image = "x14900054",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「无需气泡」与「反弹」取自 CSV additional_info 的 🫧 / 🍮 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "无需气泡", content = "卡片可直接在海底生存"),
        CardAttribute(title = "反弹", content = "二转后，子弹可以被反弹"),
    )

    override val notes: String = """
        ## 讲故事
        - 2018年初版炭烧海星子弹单发攻击力同小笼包，任何转职形态均不可反弹也不可过火，且基本打不到老鼠
        - 一次更新后，攻击力同双鱼，且二转可被反弹并且子弹可以过火(至少2019年二月还是这个状态），当时海星威力高于四转金卡
        - 二次更新后移除了子弹过火的特性（也就是现在的海星）
        - 以前**炭烧海星配方**在**北极贝湍流**即可掉落，后被移除
        - 以前**炭烧海星-究极技能书**在大富翁宝箱中可以开出，后被移除
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 二转「芥末海星刺身」还是融合卡仙人球海星刺身的初级融合材料。
    // 写成 getter，金卡 / 融合卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HadesEnvoyCard) +
            relatedFusionCard(CactusBallSeaStarSashimiCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(fiveWaySlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
