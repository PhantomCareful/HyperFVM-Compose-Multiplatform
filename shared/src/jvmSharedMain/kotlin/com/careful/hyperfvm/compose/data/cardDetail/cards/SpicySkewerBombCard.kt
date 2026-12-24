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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 麻辣串炸弹：普通卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：只有不转「麻辣串炸弹」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线
 * （0~16 星），只有一条「准备时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、
 * 分解兑换数据、转职变化与附加说明。没有食神谱、图鉴与真爱结晶。「准备时间」不是冷却时间，
 * 不吃冷却减免，归入 [StatKind.Other] 只作展示；数值以秒计，单独标 [StatUnit.Seconds]，
 * 星级表展示时在值后补「秒」。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object SpicySkewerBombCard : DefenseCard {

    override val id: String = "x11120040"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "麻辣串炸弹",
            image = "x11120040",
            stage = CardStage.Base,
            ability = "经过一段准备时间后，空中老鼠碰触它就会爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "炸弹II类/触发型/B.常规型",
        energy = "25",
        subCard = "中卡😭",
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
                        7.0, 6.0, 5.0, 5.0, 5.0, 4.0, 4.0, 4.0,
                        3.0,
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

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 没有转职变化与附加说明。
    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
