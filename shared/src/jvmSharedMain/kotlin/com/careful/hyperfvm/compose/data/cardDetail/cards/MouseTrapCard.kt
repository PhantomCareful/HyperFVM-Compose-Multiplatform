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
import com.careful.hyperfvm.compose.data.cardDetail.StatUnit
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 老鼠夹子：普通卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：老鼠夹子 → 多用老鼠夹子（可攻击空中目标）→ 黑猫鼠夹（爆炸范围 3×3）。
 * 星级曲线（0~16 星），只有一条「准备时间」曲线；M / U 没有数据。这张卡不支持技能，
 * 没有分解兑换数据；转职凭证按价格与解锁层数拆分（一转凭证 550×2、二转凭证 2400×3）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 * 「准备时间」不是冷却时间，不吃冷却减免，归入 [StatKind.Other] 只作展示；数值以秒计，
 * 单独标 [StatUnit.Seconds]，星级表展示时在值后补「秒」。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object MouseTrapCard : DefenseCard {

    override val id: String = "x11120010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "老鼠夹子",
            image = "x11120010",
            stage = CardStage.Base,
            ability = "爆炸之前需要一段准备时间",
        ),
        CardForm(
            name = "多用老鼠夹子",
            image = "x1112001e",
            stage = CardStage.First,
            ability = "可攻击空中目标",
        ),
        CardForm(
            name = "黑猫鼠夹",
            image = "x1112001f",
            stage = CardStage.Second,
            ability = "爆炸范围3×3",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "炸弹II类/触发型/B.常规型",
        energy = "25",
        subCard = "差卡😡/好卡😀/好卡😀",
    )

    // 星级：0~16 星，只有一条「准备时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "准备时间",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "准备时间",
                    kind = StatKind.Other,
                    values = stars(
                        15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 9.0, 8.0,
                        7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0, 1.0,
                        0.5,
                    ),
                    valueUnit = StatUnit.Seconds,
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "550",
            totalPrice = "1100",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611039", layer = "15"),
                TransferCertificatePiece(image = "x13612039", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2400",
            totalPrice = "7200",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621039", layer = "35"),
                TransferCertificatePiece(image = "x13622039", layer = "40"),
                TransferCertificatePiece(image = "x13623039", layer = "55"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "**15、16星无法完成准备**"),
        CardTrait(title = "二转", content = "实际爆炸范围4×3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
