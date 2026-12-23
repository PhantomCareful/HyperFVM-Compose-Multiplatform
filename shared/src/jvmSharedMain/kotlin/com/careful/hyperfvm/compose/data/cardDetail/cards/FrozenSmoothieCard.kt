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
 * 极寒冰沙：普通卡（强力辅助类/冷却&复制&变星/A.冷却类），新增卡片。
 *
 * 形态：只有不转「极寒冰沙」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]，16 星降到 0 秒）；M / U 没有数据。
 * 这张卡不支持技能，没有转职凭证、分解兑换数据；「前摇」与「作用范围」拆进 [traits]，附加说明保存在 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 注意：与冰激凌（[IceCreamCard]）的二转形态「极寒冰沙」同名，但这是完全不同的另一张卡
 * （图片 id 为 x113901e0）；两者可以互相冷却、无限刷新。
 *
 * 警告卡：按需求把 [warningTitle] 设为「温馨提示」，摘要写「此卡片已绝版」。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object FrozenSmoothieCard : DefenseCard {

    override val id: String = "x113901e0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "极寒冰沙",
            image = "x113901e0",
            stage = CardStage.Base,
            ability = "可迅速冷却全体卡片",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/A.冷却类",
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
                        60.0, 59.0, 58.0, 57.0, 55.0, 53.0, 51.0, 48.0,
                        45.0, 42.0, 36.0, 30.0, 24.0, 18.0, 12.0, 6.0,
                        0.0,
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

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "2.4秒"),
        CardTrait(title = "作用范围", content = "除自身外的全部卡槽"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 提示卡：标题与摘要按需求指定。
    override val warningTitle: String = "温馨提示"

    override val warning: String = "此卡片已绝版"

    override val notes: String = """
        ## 讲故事
        - 耗能300，特性均同现在的二转冰激凌
        - [火山岛远征]时期产物、由配方和材料制作（奶油、巧克力、冰沙），现已绝版
        - 可与现在的[极寒冰沙]共同携带，相互冷却，无限刷新
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
