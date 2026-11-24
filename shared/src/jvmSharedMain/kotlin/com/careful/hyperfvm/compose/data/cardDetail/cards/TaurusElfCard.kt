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

/**
 * 金牛座精灵：星座卡，CSV `card_data_4.csv` 的「金牛座精灵」一行。
 *
 * 形态：金牛座精灵 → 金牛座战将 → 金牛座星宿。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「星座碎片」；物品名从 `card_desc.xml` 反查。
 * 图鉴加成只作为「参与计算」弹层里的开关项，不在页面上铺开。
 */
internal object TaurusElfCard : DefenseCard {

    override val id: String = "x11190154"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "金牛座精灵",
            image = "x11190154",
            stage = CardStage.Base,
            ability = "凡是穿过它能变成火弹的子弹，威力伤害超强提升(冰弹除外)",
        ),
        CardForm(
            name = "金牛座战将",
            image = "x1119015e",
            stage = CardStage.First,
            ability = "耗火减少50",
        ),
        CardForm(
            name = "金牛座星宿",
            image = "x1119015f",
            stage = CardStage.Second,
            ability = "威力增加12%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "7",
        category = "增幅类/子弹类增幅/平射增幅",
        energy = "225/175/175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Straight,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.3, 2.3, 2.4, 2.4, 2.5, 2.5, 2.6, 2.6,
                        2.7, 2.8, 3.0, 3.2, 3.4, 3.6, 3.8, 4.0,
                        4.2,
                    ),
                    cap = 6.0,
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.576, 2.576, 2.688, 2.688, 2.8, 2.8, 2.912, 2.912,
                        3.024, 3.14, 3.36, 3.58, 3.81, 4.03, 4.26, 4.48,
                        4.7,
                    ),
                    cap = 7.2001,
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
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 130.0,
                        150.0, 170.0, 200.0, 230.0, 260.0, 290.0, 320.0, 350.0,
                        380.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "星座碎片",
        entries = listOf(
            DecomposeEntry(
                image = "x11190154",
                name = "金牛座精灵",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x1119015e",
                name = "金牛座战将",
                decompose = 12,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119015f",
                name = "金牛座星宿",
                decompose = 24,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "金牛座精灵-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "金牛座精灵-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "金牛座精灵-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "金牛座精灵-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611071",
                name = "金牛座精灵(一转凭证A)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612071",
                name = "金牛座精灵(一转凭证B)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621071",
                name = "金牛座精灵(二转凭证A)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622071",
                name = "金牛座精灵(二转凭证B)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623071",
                name = "金牛座精灵(二转凭证C)",
                decompose = 8,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，页面上不铺开。
    override val collections: List<String> = listOf(
        "增幅倍率提升0.1，星座卡收集点≥42可激活",
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 金牛座倍率大于6/6/7.2001，会被强制修正为0
        - 同行多个增幅时取最大为生效数值；附上火的子弹穿过倍率更高的火盆类卡时，移除之前的过火情况并附上新的
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
