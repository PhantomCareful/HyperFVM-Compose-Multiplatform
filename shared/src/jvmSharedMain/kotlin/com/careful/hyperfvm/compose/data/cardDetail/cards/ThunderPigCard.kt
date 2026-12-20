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
 * 雷暴猪：生肖卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：雷暴猪 → 离子雷暴猪（大幅提高雷电伤害）→ 电磁雷暴猪（增加一道雷电）。星级曲线（0~16
 * 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证。分解兑换的
 * 货币是「生肖宝珠」（本体 3 形态 + 4 本技能书占位图 `card_data_x` + 一转 / 二转凭证 5 张）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object ThunderPigCard : DefenseCard {

    override val id: String = "x11120170"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "雷暴猪",
            image = "x11120170",
            stage = CardStage.Base,
            ability = "放置后消失并召唤2道连续的雷电清除本行敌人",
        ),
        CardForm(
            name = "离子雷暴猪",
            image = "x1112017e",
            stage = CardStage.First,
            ability = "大幅提高雷电伤害",
        ),
        CardForm(
            name = "电磁雷暴猪",
            image = "x1112017f",
            stage = CardStage.Second,
            ability = "增加一道雷电",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "175",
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
                        41.0, 38.0, 35.0, 32.0, 28.0, 25.0, 22.0, 19.0,
                        16.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120170", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112017e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112017f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611130", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612130", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621130", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622130", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623130", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "1行"),
        CardTrait(title = "雷电", content = "放置1.7秒后，间隔0.8秒召唤2/2/3束2000/2600/2600伤害闪电，击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
