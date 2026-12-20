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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 逗猫棒：生肖卡（炸弹II类/瞬爆型/D.冲撞型）。
 *
 * 形态：逗猫棒（召唤战斗力强大的猫猫，撞伤整行老鼠）→ 金鱼逗猫棒（一转，伤害对空、地下有效）→
 * 鼠鼠逗猫棒（二转，召唤 3 只猫猫）。星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U
 * 没有数据。这张卡不支持技能，没有转职凭证。分解兑换的货币是「生肖宝珠」。没有食神谱、图鉴
 * 与真爱结晶；附加说明的冲撞行数与召唤时间拆进 [traits]，其余开发备注（加粗强调）保存在
 * [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡灵鱼摩蹉神使的材料之一，与金卡互相引用（写成 getter）。
 */
internal object CatTeaserCard : DefenseCard {

    override val id: String = "x11120290"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "逗猫棒",
            image = "x11120290",
            stage = CardStage.Base,
            ability = "召唤战斗力强大的猫猫，撞伤整行老鼠",
        ),
        CardForm(
            name = "金鱼逗猫棒",
            image = "x1112029e",
            stage = CardStage.First,
            ability = "伤害对空、地下有效",
        ),
        CardForm(
            name = "鼠鼠逗猫棒",
            image = "x1112029f",
            stage = CardStage.Second,
            ability = "召唤3只猫猫",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "30",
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
                        60.0, 58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 45.0,
                        42.0, 39.0, 36.0, 32.0, 28.0, 24.0, 20.0, 15.0,
                        10.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120290", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112029e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112029f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611160", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612160", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621160", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622160", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623160", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化与附加说明的召唤时间拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "冲撞行数", content = "1/1/3行"),
        CardTrait(title = "召唤时间", content = "2.5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保留其余开发备注，按用户要求加粗强调。
    override val notes: String = """
        ## 附加说明
        - **容易被淹死/烧死**
    """.trimIndent()

    // 相关卡片：本卡是合成金卡灵鱼摩蹉神使的材料之一；写成 getter 避免互相初始化。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(MokshaFishEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
