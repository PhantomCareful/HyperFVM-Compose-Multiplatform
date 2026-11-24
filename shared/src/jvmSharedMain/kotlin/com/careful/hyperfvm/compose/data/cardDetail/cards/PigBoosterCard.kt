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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 猪猪加强器：生肖卡，CSV `card_data_4.csv` 的「猪猪加强器」一行。
 *
 * 形态：猪猪加强器 → 猪猪信号塔 → 猪猪发射站。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 图鉴加成只作为「参与计算」弹层里的开关项，不在页面上铺开。
 */
internal object PigBoosterCard : DefenseCard {

    override val id: String = "x11120110"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "猪猪加强器",
            image = "x11120110",
            stage = CardStage.Base,
            ability = "发射强力信号波，为本行投掷类子弹提高攻击力",
        ),
        CardForm(
            name = "猪猪信号塔",
            image = "x1112011e",
            stage = CardStage.First,
            ability = "体力提高",
        ),
        CardForm(
            name = "猪猪发射站",
            image = "x1112011f",
            stage = CardStage.Second,
            ability = "攻击加成大幅提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "60/可强化",
        cooldown = "技能可提升",
        category = "增幅类/子弹类增幅/投掷增幅",
        energy = "175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Throw,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.6, 1.7, 1.8, 1.9, 2.0, 2.1, 2.2, 2.3,
                        2.4, 2.6, 2.8, 3.0, 3.2, 3.5, 3.8, 4.1,
                        4.5,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.92, 2.04, 2.16, 2.28, 2.4, 2.52, 2.64, 2.76,
                        2.88, 3.12, 3.36, 3.6, 3.84, 4.2, 4.56, 4.92,
                        5.4,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转体力",
                    kind = StatKind.Health,
                    values = stars(
                        60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0,
                        60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0, 60.0,
                        60.0,
                    ),
                ),
                StatRow(
                    label = "一转体力",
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

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            35.0, 32.0, 29.0, 26.0, 23.0, 20.0, 16.0, 12.0,
            7.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12244510", "x12244520", "x12244530", "x12244540"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11120110",
                name = "猪猪加强器",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x1112011e",
                name = "猪猪信号塔",
                decompose = 32,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112011f",
                name = "猪猪发射站",
                decompose = 80,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12244510",
                name = "猪猪加强器-初级技能书",
                decompose = 4,
                exchange = 12,
            ),
            DecomposeEntry(
                image = "x12244520",
                name = "猪猪加强器-高级技能书",
                decompose = 8,
                exchange = 24,
            ),
            DecomposeEntry(
                image = "x12244530",
                name = "猪猪加强器-终极技能书",
                decompose = 16,
                exchange = 48,
            ),
            DecomposeEntry(
                image = "x12244540",
                name = "猪猪加强器-究极技能书",
                decompose = 32,
                exchange = 96,
            ),
            DecomposeEntry(
                image = "x13611123",
                name = "猪猪加强器(一转凭证A)",
                decompose = 12,
                exchange = 36,
            ),
            DecomposeEntry(
                image = "x13612123",
                name = "猪猪加强器(一转凭证B)",
                decompose = 12,
                exchange = 36,
            ),
            DecomposeEntry(
                image = "x13621123",
                name = "猪猪加强器(二转凭证A)",
                decompose = 16,
                exchange = 48,
            ),
            DecomposeEntry(
                image = "x13622123",
                name = "猪猪加强器(二转凭证B)",
                decompose = 16,
                exchange = 48,
            ),
            DecomposeEntry(
                image = "x13623123",
                name = "猪猪加强器(二转凭证C)",
                decompose = 16,
                exchange = 48,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，页面上不铺开。
    override val collections: List<String> = listOf(
        "增幅倍率提升0.05，猪年生肖卡收集点≥48可激活",
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 此类卡还可增幅[大地女神&导弹蛇&生煎锅类]
        - 同行多个增幅时取最大为生效数值
        - 当增幅倍率＞5倍时(注意是大于)，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
