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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 坚果爆炒机：普通卡，CSV `card_data_1.csv` 的「坚果爆炒机」一行。
 *
 * 形态：坚果爆炒机 → 橡子搅拌机 → 松塔爆破机。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「坚果爆炒机结晶」补，「嵌入真爱谱中，可以加强坚果爆炒机的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向的子弹对增幅卡一视同仁：
 * 五向增幅、全能增幅对五个方向全部有效，所以不分方向。
 * CSV 的拐卡名单只有「五向增幅卡」，这是「所有五向增幅卡都能增幅」的 5 方向类卡片之一，
 * 四张五向增幅卡不限形态、全部可挂（[fiveWaySlot]）；子弹不会被反弹，不挂反弹槽。
 * 合成材料是里格神使的两张原材料卡之一。
 */
internal object NutStirFryerCard : DefenseCard {

    override val id: String = "x11120950"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "坚果爆炒机",
            image = "x11120950",
            stage = CardStage.Base,
            ability = "向前方5路分别发射1枚坚果子弹",
        ),
        CardForm(
            name = "橡子搅拌机",
            image = "x1112095e",
            stage = CardStage.First,
            ability = "子弹攻击力提升30%",
        ),
        CardForm(
            name = "松塔爆破机",
            image = "x1112095f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "10/7/7",
        category = "类海星类/A.扇形类",
        energy = "215",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「攻击力」，两条曲线分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        25.0, 29.0, 33.0, 38.0, 43.0, 48.0, 60.0, 72.0,
                        84.0, 102.0, 140.0, 178.0, 230.0, 300.0, 390.0, 480.0,
                        570.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        32.0, 37.0, 42.0, 49.0, 55.0, 62.0, 78.0, 93.0,
                        109.0, 132.0, 182.0, 231.0, 299.0, 390.0, 507.0, 624.0,
                        741.0,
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
            1.1,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262410", "x12262420", "x12262430", "x12262440"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "5500",
            totalPrice = "11000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611212", layer = "85"),
                TransferCertificatePiece(image = "x13612212", layer = "85"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "12000",
            totalPrice = "36000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621212", layer = "125"),
                TransferCertificatePiece(image = "x13622212", layer = "125"),
                TransferCertificatePiece(image = "x13623212", layer = "125"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量、方向与冷却各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "0°、±22.5°、±45°"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "营地炖肉", effect = "攻击力提升15%", image = "card_data_cookery_3_39"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「坚果爆炒机结晶」（0x14900114）补，
    // 「嵌入真爱谱中，可以加强坚果爆炒机的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "坚果爆炒机结晶",
        image = "x14900114",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 二转（松塔爆破机）还参与「火影怪味鱿鱼」的灵魂融合；
    // 写成 getter，互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(RiegEnvoyCard) +
            relatedFusionCard(FireShadowStinkySquidCard, CardStage.FusionSoul)

    override val amplifierSlots: List<AmplifierSlot> = listOf(fiveWaySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
