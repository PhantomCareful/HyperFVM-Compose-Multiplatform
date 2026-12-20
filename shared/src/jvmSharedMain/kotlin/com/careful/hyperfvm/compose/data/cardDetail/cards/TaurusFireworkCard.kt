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
 * 金牛烟花：普通卡（炸弹II类/瞬爆型/D.冲撞型）。
 *
 * 形态：金牛烟花 → 迷幻金牛烟花（一转，耗能减少，基础资料的耗能是 325/275/275）→
 * 璀璨金牛烟花（二转，无需格子，同时召唤两批对冲的烟花牛）。星级曲线（0~16 星），只有一条
 * 「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证与分解兑换数据；转职变化
 * 与附加说明的前摇、范围都拆进 [traits]，[notes] 留空。没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object TaurusFireworkCard : DefenseCard {

    override val id: String = "x11140220"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "金牛烟花",
            image = "x11140220",
            stage = CardStage.Base,
            ability = "召唤3只烟花牛，冲撞3行老鼠",
        ),
        CardForm(
            name = "迷幻金牛烟花",
            image = "x1114022e",
            stage = CardStage.First,
            ability = "耗能减少",
        ),
        CardForm(
            name = "璀璨金牛烟花",
            image = "x1132207f",
            stage = CardStage.Second,
            ability = "无需格子，同时召唤两批对冲的烟花牛",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "10000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/D.冲撞型",
        energy = "325/275/275",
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

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；附加说明的前摇与范围也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "无需格子，且在右侧召唤3行向左冲锋的金牛，造成同等效果"),
        CardTrait(title = "前摇", content = "1秒"),
        CardTrait(title = "范围", content = "3行"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
