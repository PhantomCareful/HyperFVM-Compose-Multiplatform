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
 * 符文马：生肖卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：符文马（化作符文，复活本格被老鼠啃咬死亡的卡片，复活上限 2 次）→ 赤霞符文马（一转，复活同时在周围
 * 5×5 范围内再复制 1 张）→ 琉光符文马（二转，复活上限 +1、复制数量 +1）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证；
 * 分解兑换用生肖卡模板，货币是「生肖宝珠」，12 行全 0，4 本技能书是占位图 `card_data_x`，照录。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object RuneHorseCard : DefenseCard {

    override val id: String = "x11390690"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "符文马",
            image = "x11390690",
            stage = CardStage.Base,
            ability = "化作符文，复活本格被老鼠啃咬死亡的卡片，复活上限2次",
        ),
        CardForm(
            name = "赤霞符文马",
            image = "x1139069e",
            stage = CardStage.First,
            ability = "复活同时在周围5×5范围内再复制1张",
        ),
        CardForm(
            name = "琉光符文马",
            image = "x1139069f",
            stage = CardStage.Second,
            ability = "复活上限+1，复制数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "400",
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

    // 分解兑换：货币是「生肖宝珠」（12 行全 0，技能书是占位图 `card_data_x`，照录）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11390690", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139069e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139069f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611344", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612344", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621344", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622344", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623344", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.5秒"),
        CardTrait(title = "复活次数", content = "2/2/3次本格死亡卡片"),
        CardTrait(
            title = "一转",
            content = "复活时5×5复制1/2张目标卡（优先内圈，内圈优先十字；外圈优先左侧，优先外侧）",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
