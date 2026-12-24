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
 * 百变蛇：生肖卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：百变蛇（变身成为范围内下一张可种下的卡片，复制类卡片无法变身）→ 孪生百变蛇（一转，变身范围扩大到全屏）→
 * 双子百变蛇（二转，变身数量 +2）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证；分解兑换用生肖卡模板，
 * 货币是「生肖宝珠」，4 本技能书是占位图 `card_data_x`，数值保持原值。没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，「复制机制说明」保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object ShapeshiftSnakeCard : DefenseCard {

    override val id: String = "x11390730"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "百变蛇",
            image = "x11390730",
            stage = CardStage.Base,
            ability = "变身成为范围内，下一张可种下的卡片，复制类卡片无法变身",
        ),
        CardForm(
            name = "孪生百变蛇",
            image = "x1139073e",
            stage = CardStage.First,
            ability = "变身范围扩大到全屏",
        ),
        CardForm(
            name = "双子百变蛇",
            image = "x1139073f",
            stage = CardStage.Second,
            ability = "变身数量+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "375",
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
                        55.0, 54.0, 53.0, 52.0, 50.0, 48.0, 46.0, 43.0,
                        40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
                        16.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11390730", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x1139073e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1139073f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611248", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x13612248", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x13621248", decompose = 24, exchange = 0),
            DecomposeEntry(image = "x13622248", decompose = 24, exchange = 0),
            DecomposeEntry(image = "x13623248", decompose = 24, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "2.6秒"),
        CardTrait(title = "检索范围", content = "5×5/全屏/全屏"),
        CardTrait(title = "变身数量", content = "1/1/3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 复制机制说明
        - [检索范围] 内变身下一张放下的卡片
        - 二转在全屏范围内由近及远找寻空位变身3个
        - 可直接变身需底座的卡😮
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
