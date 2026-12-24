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
 * 天使猪：生肖卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：天使猪（复活上一张死亡的卡片）→ 魔法天使猪（一转，减低耗能）→ 神力天使猪（二转，放置后产生 3×3 爆炸）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 这张卡不支持技能，没有转职凭证；分解兑换用生肖卡模板，货币是「生肖宝珠」，
 * 本体与凭证的兑换列有数值（本体行兑换 24），4 本技能书是占位图 `card_data_x`。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object AngelPigCard : DefenseCard {

    override val id: String = "x11390500"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "天使猪",
            image = "x11390500",
            stage = CardStage.Base,
            ability = "复活上一张死亡的卡片（其它复制类卡片无效）",
        ),
        CardForm(
            name = "魔法天使猪",
            image = "x1139050e",
            stage = CardStage.First,
            ability = "减低耗能",
        ),
        CardForm(
            name = "神力天使猪",
            image = "x1139050f",
            stage = CardStage.Second,
            ability = "放置后产生3×3爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "225/125/125",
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

    // 分解兑换：货币是「生肖宝珠」；本体与凭证的兑换列有数值，技能书是占位图 `card_data_x`。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11390500", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1139050e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1139050f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611127", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612127", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621127", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622127", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623127", decompose = 16, exchange = 48),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "2.7/2.4/2.4秒"),
        CardTrait(title = "二转", content = "3×3十字900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
