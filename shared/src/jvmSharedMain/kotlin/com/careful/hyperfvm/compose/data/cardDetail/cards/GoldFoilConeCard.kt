package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 金箔甜筒：普通卡（强力辅助类/特殊增益/A.定点保护）。
 *
 * 形态：金箔甜筒（种下卡片后，保护周围3×3卡片不受雷电干扰）→ 金箔可可甜筒
 * （范围5×5，恢复血量，可灭火）；二转暂未开放，只记两个形态。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 提升的是「持续时间」（10 → 21 秒，技能书 x12258510..x12258540）。没有分解兑换数据；
 * 转职凭证只有一转（1350×2=2700 威望，解锁 20 / 20，凭证图 x13611171 / x13612171）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object GoldFoilConeCard : DefenseCard {

    override val id: String = "x11120450"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "金箔甜筒",
            image = "x11120450",
            stage = CardStage.Base,
            ability = "种下卡片后，保护周围3×3卡片不受雷电干扰",
        ),
        CardForm(
            name = "金箔可可甜筒",
            image = "x1112045e",
            stage = CardStage.First,
            ability = "范围5×5，恢复血量，可灭火",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/特殊增益/A.定点保护",
        energy = "60",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        60.0, 59.0, 58.0, 57.0, 56.0, 55.0, 54.0, 53.0,
                        52.0, 50.0, 48.0, 46.0, 41.0, 36.0, 31.0, 26.0,
                        21.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；提升的是持续时间。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            10.0, 11.0, 12.0, 13.0, 14.0, 15.0, 16.0, 18.0,
            21.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258510", "x12258520", "x12258530", "x12258540"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：只有一转，按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1350",
            totalPrice = "2700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611171", layer = "20"),
                TransferCertificatePiece(image = "x13612171", layer = "20"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/5×5"),
        CardTrait(title = "一转", content = "5×5范围灭火&加10点血"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
