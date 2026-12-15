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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 仙人掌刺身：普通卡（管线类/枪塔类），CSV `card_data_1.csv` 的「仙人掌刺身」一行。
 *
 * 形态：仙人掌刺身 → 仙人球刺身 → 仙人掌花刺身。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 食神谱「沙坑羊排」记在 [cookeries]；`additional_info` 只剩一条附加说明，照抄进 [notes]。
 * 相关卡片：二转「仙人掌花刺身」是融合卡「仙人球海星刺身」初级融合的材料（[relatedFusionCard]）；
 * 融合卡「仙人掌花酒架」还没有详情页，另外的结果先留空。
 *
 * 售后服务：前方三行、正后方各一发共四发子弹，全部沿水平线直飞（[AttackRoutes.GunTower]），
 * 吃平射增幅；子弹被反弹时吃反弹卡的附伤。
 */
internal object CactusSashimiCard : DefenseCard {

    override val id: String = "x111304e0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "仙人掌刺身",
            image = "x111304e0",
            stage = CardStage.Base,
            ability = "向正前方3行，后方1行发射仙人掌刺",
        ),
        CardForm(
            name = "仙人球刺身",
            image = "x111304ee",
            stage = CardStage.First,
            ability = "后方增加1发子弹",
        ),
        CardForm(
            name = "仙人掌花刺身",
            image = "x111304ef",
            stage = CardStage.Second,
            ability = "前方3路各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/枪塔类",
        energy = "275",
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
                        11.0, 13.0, 15.0, 17.0, 19.0, 21.0, 23.0, 28.0,
                        34.0, 45.0, 60.0, 75.0, 92.0, 110.0, 130.0, 150.0,
                        180.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257310", "x12257320", "x12257330", "x12257340"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4800",
            totalPrice = "9600",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611155", layer = "70"),
                TransferCertificatePiece(image = "x13612155", layer = "70"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "11000",
            totalPrice = "33000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621155", layer = "100"),
                TransferCertificatePiece(image = "x13622155", layer = "100"),
                TransferCertificatePiece(image = "x13623155", layer = "100"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(正后方+前方3路)", content = "1+3/2+3/2+6"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "沙坑羊排", effect = "攻击力提升15%", image = "card_data_cookery_3_30"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「仙人掌刺身结晶」（0x14900111）补，
    // 「嵌入真爱谱中，可以加强仙人掌刺身的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "仙人掌刺身结晶",
        image = "x14900111",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 此类卡在使用后的下一局中，与其同星级的卡的星级图标会出现大小异常的bug😡
    """.trimIndent()

    // 相关卡片：二转「仙人掌花刺身」参与融合卡仙人球海星刺身的初级融合；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CactusBallSeaStarSashimiCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GunTower
}
