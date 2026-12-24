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
 * 治愈喵：生肖卡（强力辅助类/特殊增益/B.体力强化）。
 *
 * 形态：治愈喵（为范围内卡片瞬间恢复5点体力）→ 武装治愈喵（额外增加3秒补血buff）→
 * 全能治愈喵（全屏补血）。星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；
 * M / U 没有数据。这张卡不支持技能；分解兑换用生肖宝珠（12 行：本体 8/32/80 且不转行兑换照录 30、
 * 4 本技能书是占位图 `card_data_x` 且全 0、一转凭证分解 12 与兑换 45、二转凭证分解 16 与兑换 60）。
 * 凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取；没有食神谱、
 * 图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object HealingCatCard : DefenseCard {

    override val id: String = "x11120180"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "治愈喵",
            image = "x11120180",
            stage = CardStage.Base,
            ability = "为范围内卡片瞬间恢复5点体力",
        ),
        CardForm(
            name = "武装治愈喵",
            image = "x1112018e",
            stage = CardStage.First,
            ability = "额外增加3秒补血buff",
        ),
        CardForm(
            name = "全能治愈喵",
            image = "x1112018f",
            stage = CardStage.Second,
            ability = "全屏补血",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/特殊增益/B.体力强化",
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
                        47.0, 45.0, 43.0, 41.0, 39.0, 37.0, 35.0, 33.0,
                        31.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
                        8.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」，按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120180", decompose = 8, exchange = 30),
            DecomposeEntry(image = "x1112018e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112018f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611144", decompose = 12, exchange = 45),
            DecomposeEntry(image = "x13612144", decompose = 12, exchange = 45),
            DecomposeEntry(image = "x13621144", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x13622144", decompose = 16, exchange = 60),
            DecomposeEntry(image = "x13623144", decompose = 16, exchange = 60),
        ),
    )

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "补血buff", content = "5×5/5×5/全屏卡片增加50/80/80体力"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
