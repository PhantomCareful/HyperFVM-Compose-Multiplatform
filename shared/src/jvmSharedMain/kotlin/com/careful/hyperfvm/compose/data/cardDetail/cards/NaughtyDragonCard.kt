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
 * 顽皮龙：生肖卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：顽皮龙（在需要移动的卡片位置种下顽皮龙，再在范围内想要移动的空格上种顽皮龙，可以移动卡片）→
 * 捣蛋顽皮龙（一转，移动范围扩大到全屏）→ 神奇顽皮龙（二转，可以更换角色位置）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证；
 * 分解兑换用生肖卡模板，货币是「生肖宝珠」，4 本技能书是占位图 `card_data_x`，数值保持原值。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object NaughtyDragonCard : DefenseCard {

    override val id: String = "x11390710"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "顽皮龙",
            image = "x11390710",
            stage = CardStage.Base,
            ability = "在需要移动的卡片位置种下顽皮龙，再在范围内想要移动的空格上种顽皮龙，可以移动卡片",
        ),
        CardForm(
            name = "捣蛋顽皮龙",
            image = "x1139071e",
            stage = CardStage.First,
            ability = "移动范围扩大到全屏",
        ),
        CardForm(
            name = "神奇顽皮龙",
            image = "x1139071f",
            stage = CardStage.Second,
            ability = "可以更换角色位置",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "100",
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
                        55.0, 53.0, 51.0, 49.0, 47.0, 45.0, 43.0, 41.0,
                        39.0, 36.0, 33.0, 30.0, 27.0, 22.0, 17.0, 12.0,
                        7.0,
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
            DecomposeEntry(image = "x11390710", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1139071e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1139071f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611229", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612229", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621229", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622229", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623229", decompose = 8, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "3.1秒"),
        CardTrait(title = "作用范围", content = "5×5/全屏/全屏"),
        CardTrait(title = "一转", content = "3×3范围900灰烬爆炸"),
        CardTrait(title = "二转", content = "可移动人物"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
