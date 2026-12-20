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
 * 贪吃兔：生肖卡（炸弹II类/瞬爆型/D.冲撞型）。
 *
 * 形态：贪吃兔（召唤 1 列竖向奔跑的兔子，冲撞老鼠）→ 肥肥贪吃兔（一转，卡片左侧增加 1 列）→
 * 暴走贪吃兔（二转，卡片右侧增加 1 列）。星级曲线（0~16 星），只有一条「冷却时间」曲线；
 * M / U 没有数据。这张卡不支持技能，没有转职凭证。分解兑换的货币是「生肖宝珠」，不转本体行的
 * 兑换列照录 66。没有食神谱、图鉴与真爱结晶；附加说明的冲撞列数与召唤时间拆进 [traits]
 * （转职说明按核实结果录入「先加左再加右」，与形态能力「一转左 / 二转右」顺序一致），
 * [notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡灵鱼摩蹉神使的材料之一，与金卡互相引用（写成 getter）。
 */
internal object GluttonousRabbitCard : DefenseCard {

    override val id: String = "x11120800"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "贪吃兔",
            image = "x11120800",
            stage = CardStage.Base,
            ability = "召唤1列竖向奔跑的兔子，冲撞老鼠",
        ),
        CardForm(
            name = "肥肥贪吃兔",
            image = "x1112080e",
            stage = CardStage.First,
            ability = "卡片左侧增加1列",
        ),
        CardForm(
            name = "暴走贪吃兔",
            image = "x1112080f",
            stage = CardStage.Second,
            ability = "卡片右侧增加1列",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "30",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/D.冲撞型",
        energy = "320",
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

    // 分解兑换：货币是「生肖宝珠」；不转本体行的兑换列照录 66。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120800", decompose = 8, exchange = 66),
            DecomposeEntry(image = "x1112080e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112080f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611200", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13612200", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13621200", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13622200", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13623200", decompose = 16, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 附加说明的冲撞列数与召唤时间拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "冲撞列数", content = "1/2/3列，先加左再加右"),
        CardTrait(title = "召唤时间", content = "1.3秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：本卡是合成金卡灵鱼摩蹉神使的材料之一；写成 getter 避免互相初始化。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(MokshaFishEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
