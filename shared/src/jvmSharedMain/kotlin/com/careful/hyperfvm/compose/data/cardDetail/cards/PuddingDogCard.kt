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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 布丁汪：生肖卡，反弹类，CSV `card_data_4.csv` 的「布丁汪」一行。
 *
 * 形态：布丁汪 → 双拼布丁汪（耗能减少 30）→ 什锦布丁汪（增加的攻击力再提高 50%）。
 * 星级表两条附加伤害曲线加一条体力；附加伤害是固定加值，落在攻击力公式外层的「反弹」一项。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；技能书一格在数据包里只有占位图。
 */
internal object PuddingDogCard : DefenseCard {

    override val id: String = "x111911d0"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "布丁汪",
            image = "x111911d0",
            stage = CardStage.Base,
            ability = "改变子弹方向，被布丁反弹的子弹可以增加少量攻击力",
        ),
        CardForm(
            name = "双拼布丁汪",
            image = "x111911de",
            stage = CardStage.First,
            ability = "耗能减少30",
        ),
        CardForm(
            name = "什锦布丁汪",
            image = "x111911df",
            stage = CardStage.Second,
            ability = "增加的攻击力再提高50%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "10",
        category = "反弹类",
        energy = "100/70/70",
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
                        6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 13.0, 16.0,
                        20.0, 28.0, 35.0, 43.0, 50.0, 60.0, 70.0, 80.0,
                        100.0,
                    ),
                ),
                StatRow(
                    label = "二转反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0, 32.0,
                        40.0, 56.0, 70.0, 86.0, 100.0, 120.0, 140.0, 160.0,
                        190.0,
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
                        460.0,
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
                image = "x111911d0",
                decompose = 1,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x111911de",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x111911df",
                decompose = 14,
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
                image = "x13611112",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612112",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621112",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622112",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623112",
                decompose = 3,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，页面上不铺开。
    override val collections: List<String> = listOf(
        "冷却时间减少3秒，狗年生肖卡收集点≥40可激活",
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加伤害说明
        - 无论是先过火还是先反弹，总伤害皆为：**(子弹原攻击力+反弹附伤)×火盆倍率**
        """.trimIndent()

    // 相关卡片：这张卡是「忒提丝神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThetisEnvoyCard)

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * CSV 里没有为反弹卡单独记白名单；等「各种数据」版块开始做反弹增伤计算时，
     * 再按目标卡的星表与附加说明反查哪些攻击卡的子弹能吃到它。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
