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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 双向水管：普通卡（管线类/水管类），CSV `card_data_1.csv` 的「双向水管」一行。
 *
 * 形态：双向水管 → 控温双向水管 → 合金水管。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 *
 * 售后服务：子弹全部往前后两个方向直飞（[AttackRoutes.ForwardBack]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。两张槽位都能在「售后服务」里换卡、调星级。
 */
internal object DoubleWaterPipeCard : DefenseCard {

    override val id: String = "x11130060"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "双向水管",
            image = "x11130060",
            stage = CardStage.Base,
            ability = "对前后方都可以攻击",
        ),
        CardForm(
            name = "控温双向水管",
            image = "x1113006e",
            stage = CardStage.First,
            ability = "前方多出一发子弹",
        ),
        CardForm(
            name = "合金水管",
            image = "x1113006f",
            stage = CardStage.Second,
            ability = "前后各再多出一发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "125",
        subCard = "中卡😭/好卡😀/好卡😀",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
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
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 8000),
        costImages = listOf("x12210a10", "x12210a20", "x12210a30", "x12210a40"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "750",
            totalPrice = "1500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611014", layer = "5"),
                TransferCertificatePiece(image = "x13612014", layer = "10"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2400",
            totalPrice = "7200",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621014", layer = "30"),
                TransferCertificatePiece(image = "x13622014", layer = "40"),
                TransferCertificatePiece(image = "x13623014", layer = "50"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(后+前)", content = "2+1/2+2/3+3"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "水煮鱼", effect = "攻击力提升10%", image = "card_data_cookery_3_10"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「双向水管结晶」（0x14900011）补，
    // 「嵌入真爱谱中，可以加强双向水管的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "双向水管结晶",
        image = "x14900011",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是「阿瑞斯神使」的原材料，反向入口用金卡的不转形态；
    // 二转（合金水管）还参与「火影怪味鱿鱼」的深度融合；
    // 写成 getter，互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(AresEnvoyCard) +
            relatedFusionCard(FireShadowStinkySquidCard, CardStage.FusionDeep)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ForwardBack
}
