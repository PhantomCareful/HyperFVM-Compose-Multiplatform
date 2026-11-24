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
 * 暖炉汪：生肖卡，CSV `card_data_4.csv` 的「暖炉汪」一行。
 *
 * 形态：暖炉汪 → 高温暖炉汪 → 火热暖炉汪。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 图鉴加成只作为「参与计算」弹层里的开关项，不在页面上铺开。
 */
internal object WarmStovePupCard : DefenseCard {

    override val id: String = "x11190164"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "暖炉汪",
            image = "x11190164",
            stage = CardStage.Base,
            ability = "经过的子弹变成火子弹并且攻击力翻倍(冰弹除外)",
        ),
        CardForm(
            name = "高温暖炉汪",
            image = "x1119016e",
            stage = CardStage.First,
            ability = "耗火减少50",
        ),
        CardForm(
            name = "火热暖炉汪",
            image = "x1119016f",
            stage = CardStage.Second,
            ability = "火子弹威力增加15%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "7",
        category = "增幅类/子弹类增幅/平射增幅",
        energy = "175/125/125",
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
                        2.2, 2.3, 2.3, 2.3, 2.4, 2.4, 2.5, 2.5,
                        2.6, 2.7, 2.9, 3.1, 3.3, 3.5, 3.7, 3.9,
                        4.2,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.53, 2.645, 2.645, 2.645, 2.76, 2.76, 2.875, 2.875,
                        2.99, 3.11, 3.34, 3.57, 3.8, 4.03, 4.26, 4.49,
                        4.83,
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
                        300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0,
                        700.0, 750.0, 800.0, 850.0, 900.0, 1000.0, 1100.0, 1200.0,
                        1450.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11190164",
                name = "暖炉汪",
                decompose = 4,
                exchange = 12,
            ),
            DecomposeEntry(
                image = "x1119016e",
                name = "高温暖炉汪",
                decompose = 16,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119016f",
                name = "火热暖炉汪",
                decompose = 40,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "暖炉汪-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "暖炉汪-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "暖炉汪-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "暖炉汪-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611105",
                name = "暖炉汪(一转凭证A)",
                decompose = 6,
                exchange = 18,
            ),
            DecomposeEntry(
                image = "x13612105",
                name = "暖炉汪(一转凭证B)",
                decompose = 6,
                exchange = 18,
            ),
            DecomposeEntry(
                image = "x13621105",
                name = "暖炉汪(二转凭证A)",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x13622105",
                name = "暖炉汪(二转凭证B)",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x13623105",
                name = "暖炉汪(二转凭证C)",
                decompose = 8,
                exchange = 24,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，页面上不铺开。
    override val collections: List<String> = listOf(
        "增幅倍率提升0.03，狗年生肖卡收集点≥44可激活",
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 同行多个增幅时取最大为生效数值；附上火的子弹穿过倍率更高的火盆类卡时，移除之前的过火情况并附上新的
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
