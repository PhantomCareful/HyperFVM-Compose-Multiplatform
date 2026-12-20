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
 * 萌虎高压锅：普通卡（炸弹II类/瞬爆型/D.冲撞型）。
 *
 * 形态：只有不转「萌虎高压锅」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、分解兑换数据与
 * 转职变化；附加说明的召唤时间、眩晕与伤害拆进 [traits]，[notes] 留空。没有食神谱、图鉴与
 * 真爱结晶。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CuteTigerPressureCookerCard : DefenseCard {

    override val id: String = "x11120600"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "萌虎高压锅",
            image = "x11120600",
            stage = CardStage.Base,
            ability = "高温蒸汽炸晕部分敌人，并召唤萌虎",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/D.冲撞型",
        energy = "300",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
                        8.0,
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

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 附加说明的数值型机制拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "召唤时间", content = "1.1秒"),
        CardTrait(title = "眩晕", content = "攻击附带眩晕效果，全屏眩晕2秒"),
        CardTrait(title = "伤害", content = "对陆+空2000物理伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
