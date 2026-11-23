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
 * 能量喵：生肖卡，CSV `card_data_4.csv` 的「能量喵」一行。
 *
 * 形态：能量喵 → 蓝焰能量喵 → 樱红能量喵。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object EnergyCatCard : DefenseCard {

    override val id: String = "x11190254"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "能量喵",
            image = "x11190254",
            stage = CardStage.Base,
            ability = "为本行投掷类子弹增加攻击，直线类子弹变火子弹",
        ),
        CardForm(
            name = "蓝焰能量喵",
            image = "x1119025e",
            stage = CardStage.First,
            ability = "耗能减少50，血量可强化",
        ),
        CardForm(
            name = "樱红能量喵",
            image = "x1119025f",
            stage = CardStage.Second,
            ability = "威力提高15%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "60/可强化",
        cooldown = "7",
        category = "增幅类/子弹类增幅",
        energy = "225/175/175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "平射倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Straight,
            rows = listOf(
                StatRow(
                    label = "不转",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.2, 2.3, 2.4, 2.5, 2.6, 2.7, 2.8, 2.9,
                        3.0, 3.1, 3.2, 3.3, 3.5, 3.7, 3.9, 4.1,
                        4.3,
                    ),
                ),
                StatRow(
                    label = "二转",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.53, 2.645, 2.76, 2.875, 2.99, 3.105, 3.22, 3.335,
                        3.45, 3.57, 3.68, 3.8, 4.03, 4.26, 4.49, 4.72,
                        4.95,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "投手倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Throw,
            rows = listOf(
                StatRow(
                    label = "不转",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.3, 1.4, 1.5, 1.6, 1.7, 1.8, 1.9, 2.0,
                        2.1, 2.3, 2.5, 2.7, 2.9, 3.2, 3.5, 3.8,
                        4.1,
                    ),
                ),
                StatRow(
                    label = "二转",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.495, 1.61, 1.725, 1.84, 1.955, 2.07, 2.185, 2.3,
                        2.415, 2.65, 2.88, 3.11, 3.34, 3.68, 4.03, 4.37,
                        4.72,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转",
                    kind = StatKind.Health,
                    values = stars(
                        60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0,
                        60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0,
                        60.0,
                    ),
                ),
                StatRow(
                    label = "一转",
                    kind = StatKind.Health,
                    values = stars(
                        60.0, 110.0, 160.0, 210.0, 260.0, 310.0, 360.0, 410.0,
                        460.0, 510.0, 560.0, 610.0, 660.0, 710.0, 760.0, 810.0,
                        860.0,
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
                image = "x11190254",
                name = "能量喵",
                decompose = 8,
                exchange = 30,
            ),
            DecomposeEntry(
                image = "x1119025e",
                name = "蓝焰能量喵",
                decompose = 32,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119025f",
                name = "樱红能量喵",
                decompose = 80,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "能量喵-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "能量喵-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "能量喵-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "能量喵-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611142",
                name = "能量喵(一转凭证A)",
                decompose = 12,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612142",
                name = "能量喵(一转凭证B)",
                decompose = 12,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621142",
                name = "能量喵(二转凭证A)",
                decompose = 16,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622142",
                name = "能量喵(二转凭证B)",
                decompose = 16,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623142",
                name = "能量喵(二转凭证C)",
                decompose = 16,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 此类卡还可增幅[大地女神&导弹蛇&生煎锅类]
        - 同行多个增幅时取最大为生效数值
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
