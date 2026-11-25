package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 凉粉牛：生肖卡，反弹类，CSV `card_data_4.csv` 的「凉粉牛」一行。
 *
 * 形态：凉粉牛 → 焦糖凉粉牛（反弹附加减速）→ 山楂凉粉牛（反弹攻击翻倍）。
 * 星级表两条附加伤害曲线加一条体力；附加伤害是固定加值，落在攻击力公式外层的「反弹」一项。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；技能书一格在数据包里只有占位图。
 * 「减速」是卡片属性，收进「查看卡片属性」弹层；「讲故事」跟在 🤔 小节之后，算小贴士。
 */
internal object JellyCowCard : DefenseCard {

    override val id: String = "x11120320"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "凉粉牛",
            image = "x11120320",
            stage = CardStage.Base,
            ability = "改变直线子弹的方向，反弹时附加攻击力",
        ),
        CardForm(
            name = "焦糖凉粉牛",
            image = "x1112032e",
            stage = CardStage.First,
            ability = "反弹附加减速",
        ),
        CardForm(
            name = "山楂凉粉牛",
            image = "x1112032f",
            stage = CardStage.Second,
            ability = "反弹攻击翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "10",
        category = "反弹类",
        energy = "125",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "反弹增伤(不转、二转)",
            kind = StatKind.Rebound,
            amplifierCategory = AmplifierCategory.Rebound,
            rows = listOf(
                StatRow(
                    label = "不转反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        8.0, 9.0, 10.0, 12.0, 13.0, 14.0, 17.0, 21.0,
                        26.0, 36.0, 46.0, 56.0, 66.0, 78.0, 91.0, 104.0,
                        118.0,
                    ),
                ),
                StatRow(
                    label = "二转反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        16.0, 18.0, 20.0, 24.0, 26.0, 28.0, 34.0, 42.0,
                        52.0, 72.0, 92.0, 112.0, 132.0, 156.0, 182.0, 208.0,
                        236.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        70.0, 80.0, 90.0, 100.0, 110.0, 120.0, 130.0, 150.0,
                        170.0, 190.0, 220.0, 250.0, 290.0, 330.0, 370.0, 410.0,
                        450.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x11120320",
                decompose = 8,
                exchange = 42,
            ),
            DecomposeEntry(
                image = "x1112032e",
                decompose = 32,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112032f",
                decompose = 80,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611163",
                decompose = 12,
                exchange = 63,
            ),
            DecomposeEntry(
                image = "x13612163",
                decompose = 12,
                exchange = 63,
            ),
            DecomposeEntry(
                image = "x13621163",
                decompose = 16,
                exchange = 84,
            ),
            DecomposeEntry(
                image = "x13622163",
                decompose = 16,
                exchange = 84,
            ),
            DecomposeEntry(
                image = "x13623163",
                decompose = 16,
                exchange = 84,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "为反弹的子弹附加减速效果，持续15秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，为反弹的子弹附加减速效果，持续15秒"),
    )

    override val notes: String = """
        ## 附加伤害说明
        - 无论是先过火还是先反弹，总伤害皆为：**(子弹原攻击力+反弹附伤)×火盆倍率**
        ## 讲故事
        - 旧名**冰粉牛**
        """.trimIndent()

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * CSV 里没有为反弹卡单独记白名单；等「各种数据」版块开始做反弹增伤计算时，
     * 再按目标卡的星表与附加说明反查哪些攻击卡的子弹能吃到它。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
