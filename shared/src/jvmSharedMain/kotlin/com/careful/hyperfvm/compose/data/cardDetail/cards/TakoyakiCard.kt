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
import com.careful.hyperfvm.compose.data.cardDetail.dartTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 章鱼烧：普通卡（追踪类/飞镖追踪），CSV `card_data_1.csv` 的「章鱼烧」一行。
 *
 * 形态：章鱼烧 → 两栖章鱼烧 → 火影章鱼烧。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能提升的是冷却时间，
 * 攻击间隔固定 3 秒，记在人话解释里。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具
 * （章鱼烧(一转凭证A/B)、章鱼烧(二转凭证A/B/C)）。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「章鱼烧结晶」补，「嵌入真爱谱中，可以加强章鱼烧的攻击力」→
 * 攻击力 ×1.01~×1.5。
 * 「需要底座」取自 CSV additional_info 的 🥣 小节。
 *
 * 售后服务：回旋镖全屏索敌单个目标（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[dartTrackingSlot]），另挂全能槽；飞镖不是反弹子弹，不挂反弹槽。
 * 这张卡是合成狄安娜神使的必要素材（二转火影章鱼烧）。
 */
internal object TakoyakiCard : DefenseCard {

    override val id: String = "x11430030"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "章鱼烧",
            image = "x11430030",
            stage = CardStage.Base,
            ability = "甩出的回旋镖能攻击任意一格",
        ),
        CardForm(
            name = "两栖章鱼烧",
            image = "x1113004e",
            stage = CardStage.First,
            ability = "陆地可用",
        ),
        CardForm(
            name = "火影章鱼烧",
            image = "x1113005f",
            stage = CardStage.Second,
            ability = "一次甩出两发回旋镖",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "追踪类/飞镖追踪",
        energy = "225+",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 47.0, 44.0, 41.0, 37.0, 33.0, 29.0, 24.0,
            19.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12220310", "x12220320", "x12220330", "x12220340"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611013", layer = "15"),
                TransferCertificatePiece(image = "x13612013", layer = "20"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2900",
            totalPrice = "8700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621013", layer = "30"),
                TransferCertificatePiece(image = "x13622013", layer = "35"),
                TransferCertificatePiece(image = "x13623013", layer = "40"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量与固定攻击间隔各一条；
    // 追踪类的共同补充说明（全屏索敌、单体伤害、可对空、被岩浆阻挡）归「索敌方式」。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/4"),
        CardTrait(title = "攻击间隔", content = "3秒"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "关东煮", effect = "攻击力提升10%", image = "card_data_cookery_3_6"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「章鱼烧结晶」（0x14900013）补，
    // 「嵌入真爱谱中，可以加强章鱼烧的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "章鱼烧结晶",
        image = "x14900013",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「需要底座」取自 CSV additional_info 的 🥣 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "不转时，以木盘子为底座\n一转后，无需底座"),
    )

    override val notes: String = ""

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 二转（火影章鱼烧）还参与「火影怪味鱿鱼」的初级融合；
    // 写成 getter，互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(DianaEnvoyCard) +
            relatedFusionCard(FireShadowStinkySquidCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
