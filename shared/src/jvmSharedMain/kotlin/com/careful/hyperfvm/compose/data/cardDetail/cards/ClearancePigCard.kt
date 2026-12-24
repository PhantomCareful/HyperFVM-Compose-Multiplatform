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
 * 清障猪：生肖卡（强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物））。
 *
 * 形态：清障猪（炸掉范围内老鼠产生的路障）→ 拉环清障猪（一转，爆炸同时附加伤害）→
 * 核能清障猪（二转，作用范围扩大到5×5）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证；分解兑换用生肖卡模板，
 * 货币是「生肖宝珠」（本体 2/6/15、一转凭证分解 2、二转凭证分解 3，4 本技能书是占位图
 * `card_data_x`，兑换列全 0 照录）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * [notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object ClearancePigCard : DefenseCard {

    override val id: String = "x11120340"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "清障猪",
            image = "x11120340",
            stage = CardStage.Base,
            ability = "炸掉范围内老鼠产生的路障",
        ),
        CardForm(
            name = "拉环清障猪",
            image = "x1112034e",
            stage = CardStage.First,
            ability = "爆炸同时附加伤害",
        ),
        CardForm(
            name = "核能清障猪",
            image = "x1112034f",
            stage = CardStage.Second,
            ability = "作用范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物）",
        energy = "225",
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
                        40.0, 39.0, 38.0, 37.0, 36.0, 35.0, 34.0, 33.0,
                        32.0, 30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 17.0,
                        13.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，兑换列全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120340", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112034e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112034f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611133", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612133", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621133", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622133", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623133", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
