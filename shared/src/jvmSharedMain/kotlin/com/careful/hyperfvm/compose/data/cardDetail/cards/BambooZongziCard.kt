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
 * 竹筒粽子：普通卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：只有不转「竹筒粽子」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线
 * （0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、
 * 分解兑换数据与转职变化；「减速」小节拆进 [traits]，附加说明保存在 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object BambooZongziCard : DefenseCard {

    override val id: String = "x11121050"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "竹筒粽子",
            image = "x11121050",
            stage = CardStage.Base,
            ability = "被老鼠吃掉后，产生3×3范围轻微爆炸，同时附加减速",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "可强化",
        category = "炸弹II类/触发型/B.常规型",
        energy = "225",
        subCard = "中卡😭",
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
                        52.0, 50.0, 48.0, 46.0, 43.0, 40.0, 37.0, 34.0,
                        30.0,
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

    // 「减速」小节拆进人话解释，附加说明保存在 [notes]。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "减速", content = "攻击附带减速效果，减速5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 3×3十字300物理伤害（附加一个等于没有的灰烬动画），为常规炸弹的1/3
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
