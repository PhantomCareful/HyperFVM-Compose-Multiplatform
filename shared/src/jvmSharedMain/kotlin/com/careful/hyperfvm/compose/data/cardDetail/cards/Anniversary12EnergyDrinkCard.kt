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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 12周年能量饮料：普通卡（强力辅助类/特殊增益/B.体力强化）。
 *
 * 形态：12周年能量饮料（为我方美食增加血量，同时伤害敌方老鼠）→ 12周年活力饮料
 * （对老鼠伤害提升）→ 12周年狂暴饮料（美食恢复满血）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，
 * 没有分解兑换数据；凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取；
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object Anniversary12EnergyDrinkCard : DefenseCard {

    override val id: String = "x11120770"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "12周年能量饮料",
            image = "x11120770",
            stage = CardStage.Base,
            ability = "为我方美食增加血量，同时伤害敌方老鼠",
        ),
        CardForm(
            name = "12周年活力饮料",
            image = "x1112077e",
            stage = CardStage.First,
            ability = "对老鼠伤害提升",
        ),
        CardForm(
            name = "12周年狂暴饮料",
            image = "x1112077f",
            stage = CardStage.Second,
            ability = "美食恢复满血",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/特殊增益/B.体力强化",
        energy = "240",
        subCard = "好卡😀",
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
                        60.0, 58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 46.0,
                        44.0, 42.0, 40.0, 38.0, 36.0, 34.0, 32.0, 30.0,
                        28.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释：第一条没有冒号，只作正文。
    override val traits: List<CardTrait> = listOf(
        CardTrait(
            title = null,
            content = "对全屏美食增加20体力，对老鼠造成100/300/300物理伤害",
        ),
        CardTrait(title = "二转", content = "直接回满体力后再加20体力"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
