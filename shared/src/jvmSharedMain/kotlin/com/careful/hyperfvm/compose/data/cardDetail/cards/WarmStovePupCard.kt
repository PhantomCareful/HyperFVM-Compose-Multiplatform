package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 暖炉汪：生肖卡。
 *
 * 形态：暖炉汪 → 高温暖炉汪 → 火热暖炉汪。凭证一栏留空。星级曲线（0~16 星），M / U 没有数据，
 * 页面上自动隐藏。这张卡没有品阶数据。这张卡不支持技能。分解兑换的货币是「生肖宝珠」。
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
        category = "增幅类/子弹类增幅/A.平射增幅",
        energy = "175/125/125",
        subCard = "好卡😀",
    )

    // 星级：0~16 星 + M / U。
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

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x11190164",
                decompose = 4,
                exchange = 12,
            ),
            DecomposeEntry(
                image = "x1119016e",
                decompose = 16,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119016f",
                decompose = 40,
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
                image = "x13611105",
                decompose = 6,
                exchange = 18,
            ),
            DecomposeEntry(
                image = "x13612105",
                decompose = 6,
                exchange = 18,
            ),
            DecomposeEntry(
                image = "x13621105",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x13622105",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x13623105",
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

    override val notes: String = """
        ## 附加说明
        - 同行多个增幅时取最大为生效数值
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
