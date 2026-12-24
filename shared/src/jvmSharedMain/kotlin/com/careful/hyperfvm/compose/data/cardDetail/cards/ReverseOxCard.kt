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
 * 逆转牛：生肖卡（强力辅助类/变道控制聚怪）。
 *
 * 形态：逆转牛（将范围内的普通老鼠逆转到出生时的位置）→ 匀速逆转牛（击退附加伤害）→
 * 光速逆转牛（范围扩大到5×5）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能；分解兑换用生肖宝珠
 * （12 行：本体 2/6/15、技能书是占位图 `card_data_x` 且全 0、一转凭证分解 2、
 * 二转凭证分解 3，兑换列全 0 照录）。凭证一栏写「无」不代表没有转职凭证，而是这些
 * 转职凭证不能通过威望商店获取；凭证道具（x13611178 / x13612178 / x13621178 / x13622178 /
 * x13623178）原表文案是「范围扩大到5*5，能量守恒」「增加1波气泡伤害」，与卡片实际转职
 * 变化不一致（疑似沿用其他卡片的文案），按卡片数据录入；没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，附加说明的「说人话」保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object ReverseOxCard : DefenseCard {

    override val id: String = "x11120520"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "逆转牛",
            image = "x11120520",
            stage = CardStage.Base,
            ability = "将范围内的普通老鼠逆转到出生时的位置",
        ),
        CardForm(
            name = "匀速逆转牛",
            image = "x1112052e",
            stage = CardStage.First,
            ability = "击退附加伤害",
        ),
        CardForm(
            name = "光速逆转牛",
            image = "x1112052f",
            stage = CardStage.Second,
            ability = "范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/变道控制聚怪",
        energy = "150",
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

    // 分解兑换：货币是「生肖宝珠」，按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120520", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112052e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112052f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611178", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612178", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621178", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622178", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623178", decompose = 3, exchange = 0),
        ),
    )

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "附加1000物理伤害（仅对被传送的老鼠有效，对BOSS和鼹鼠无效）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明的「说人话」保存在小贴士。
    override val notes: String = """
        ## 说人话
        - 就是将范围内老鼠传送到自身所在行的最右边
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
