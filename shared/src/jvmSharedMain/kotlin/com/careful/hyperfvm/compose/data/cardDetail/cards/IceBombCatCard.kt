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
 * 冰弹喵：生肖卡（炸弹II类/瞬爆型/C.控制型）。
 *
 * 形态：冰弹喵 → 爆裂冰弹喵（附加 3×3 范围的伤害效果）→ 旋风冰弹喵（伤害范围增加到 5×5）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能。没有转职
 * 凭证。分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书占位图 `card_data_x` + 一转 /
 * 二转凭证 5 张；本体与凭证有分解数，技能书与兑换列全 0，照录）。没有食神谱、图鉴与真爱结晶；
 * 转职变化与附加说明的「冰冻减速」小节拆进 [traits]。
 *
 * 售后服务：固定 1170 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object IceBombCatCard : DefenseCard {

    override val id: String = "x11121040"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰弹喵",
            image = "x11121040",
            stage = CardStage.Base,
            ability = "瞬间冰冻全屏的老鼠",
        ),
        CardForm(
            name = "爆裂冰弹喵",
            image = "x1112104e",
            stage = CardStage.First,
            ability = "附加3×3范围的伤害效果",
        ),
        CardForm(
            name = "旋风冰弹喵",
            image = "x1112104f",
            stage = CardStage.Second,
            ability = "伤害范围增加到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "5000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/C.控制型",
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
                        55.0, 53.0, 51.0, 49.0, 47.0, 45.0, 43.0, 41.0,
                        39.0, 37.0, 35.0, 33.0, 30.0, 27.0, 24.0, 21.0,
                        15.0,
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
            DecomposeEntry(image = "x11121040", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112104e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112104f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611143", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612143", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621143", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622143", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623143", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；附加说明的「冰冻减速」小节也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "冰冻减速", content = "全屏冰冻减速，先冰冻5秒，解除后再造成减速效果30秒"),
        CardTrait(title = "伤害效果", content = "无/3×3/5×5范围1170灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
