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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 黯然销魂饭：普通卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：黯然销魂饭 → 培根香肠饭（耗能降低，并附加伤害）→ 天妇罗盖饭（复活 3×3 范围内 1 个死亡的美食）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 这张卡不支持技能，没有分解兑换数据，也没有转职凭证；没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，「吐槽」保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡奥西里斯神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object SorrowfulRiceCard : DefenseCard {

    override val id: String = "x11390600"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "黯然销魂饭",
            image = "x11390600",
            stage = CardStage.Base,
            ability = "复活区域内最后1个死亡的美食，对复制类卡片无效",
        ),
        CardForm(
            name = "培根香肠饭",
            image = "x1139060e",
            stage = CardStage.First,
            ability = "耗能降低，并附加伤害",
        ),
        CardForm(
            name = "天妇罗盖饭",
            image = "x1139060f",
            stage = CardStage.Second,
            ability = "复活3×3范围内1个死亡的美食",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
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

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "2秒"),
        CardTrait(title = "作用范围", content = "3×3十字/3×3/3×3"),
        CardTrait(title = "一转", content = "3×3范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 可在黯然销魂饭放置的位置复活作用范围内最后死亡的1张卡
        ## 吐槽
        - 卡片属性描述中“对复制类卡片无效”其实是句废话，**其自身就是一张“复制类卡片”**（也就是表13里的‘冷却辅助’的同类），本来就**不可相互作用**（除冰沙冷却全体卡片），并且复制类卡片因无实体也不会造成损卡
        - 冷却数据套用了贪吃兔&冰兔菓子的数据，所以此卡为非实体卡的冷却"天花板“（即冷却最慢的非实体类卡）🤬
    """.trimIndent()

    // 相关卡片：本卡是合成金卡奥西里斯神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(OsirisEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
