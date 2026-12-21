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
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 娇娇虎：生肖卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：娇娇虎 → 贵族娇娇虎（自爆后产生 1 格毒气）→ 皇室娇娇虎（自爆范围扩大）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有
 * 转职凭证。分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书占位图 `card_data_x` +
 * 一转 / 二转凭证 5 张；本体与凭证有分解数、兑换列有数，技能书全 0，照录）。没有食神谱、
 * 图鉴与真爱结晶；魅惑老鼠拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object JiaoJiaoTigerCard : DefenseCard {

    override val id: String = "x11120550"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "娇娇虎",
            image = "x11120550",
            stage = CardStage.Base,
            ability = "被老鼠吃掉后，可魅惑老鼠保护美食",
        ),
        CardForm(
            name = "贵族娇娇虎",
            image = "x1112055e",
            stage = CardStage.First,
            ability = "自爆后产生1格毒气",
        ),
        CardForm(
            name = "皇室娇娇虎",
            image = "x1112055f",
            stage = CardStage.Second,
            ability = "自爆范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "炸弹II类/触发型/B.常规型",
        energy = "75",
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
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，数值全 0，照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120550", decompose = 8, exchange = 54),
            DecomposeEntry(image = "x1112055e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112055f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611180", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612180", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621180", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13622180", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13623180", decompose = 16, exchange = 84),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 魅惑老鼠拆进人话解释，附加说明保存在 [notes]。
    override val traits: List<CardTrait> = listOf(
        CardTrait(
            title = "魅惑老鼠",
            content = "反向行走触碰正常老鼠后爆炸，秒杀3×3/3×3/5×5范围陆军（精英鼠造成2000物理伤害，二类防具可抵抗1次秒杀）\n魅惑老鼠可被炸弹炸死以及被冲撞类卡片&猫撞飞"
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 死亡对自身&前方1格造成900灰烬爆炸
        - 魅惑老鼠死亡毒气间隔1.6秒对0×0/3×3/5×5范围陆军造成共5次500物理伤害
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
