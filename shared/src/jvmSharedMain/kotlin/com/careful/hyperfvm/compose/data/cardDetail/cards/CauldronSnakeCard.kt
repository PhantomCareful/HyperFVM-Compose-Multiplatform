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
 * 坩埚蛇：生肖卡，CSV `card_data_4.csv` 的「坩埚蛇」一行。
 *
 * 形态：坩埚蛇 → 灵力坩埚蛇 → 幻术坩埚蛇。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object CauldronSnakeCard : DefenseCard {

    override val id: String = "x11122570"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "坩埚蛇",
            image = "x11122570",
            stage = CardStage.Base,
            ability = "为穿过的直线子弹附魔，变成高伤害的神奇魔力子弹",
        ),
        CardForm(
            name = "灵力坩埚蛇",
            image = "x1112257e",
            stage = CardStage.First,
            ability = "魔力子弹可以穿过障碍和岩浆",
        ),
        CardForm(
            name = "幻术坩埚蛇",
            image = "x1112257f",
            stage = CardStage.Second,
            ability = "魔力子弹威力大幅度提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/子弹类增幅",
        energy = "280",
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
                        2.2, 2.3, 2.4, 2.5, 2.6, 2.7, 2.8, 2.9,
                        3.0, 3.1, 3.2, 3.3, 3.5, 3.7, 3.9, 4.1,
                        4.3,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.86, 2.99, 3.12, 3.25, 3.38, 3.51, 3.64, 3.77,
                        3.9, 4.03, 4.16, 4.29, 4.55, 4.81, 5.07, 5.33,
                        5.59,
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
            15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 9.0, 8.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12268010", "x12268020", "x12268030", "x12268040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11122570",
                name = "坩埚蛇",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112257e",
                name = "灵力坩埚蛇",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112257f",
                name = "幻术坩埚蛇",
                decompose = 39,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268010",
                name = "坩埚蛇-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268020",
                name = "坩埚蛇-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268030",
                name = "坩埚蛇-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268040",
                name = "坩埚蛇-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611289",
                name = "坩埚蛇(一转凭证A)",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612289",
                name = "坩埚蛇(一转凭证B)",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621289",
                name = "坩埚蛇(二转凭证A)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622289",
                name = "坩埚蛇(二转凭证B)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623289",
                name = "坩埚蛇(二转凭证C)",
                decompose = 8,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = null, content = "使穿透子弹5%/5%/15%定身1.5秒，20%/20%/50%秒杀(秒杀无法作用于精英鼠)"),
        CardTrait(title = null, content = "一转子弹穿岩浆&障碍"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 当增幅倍率＞5倍时(注意是大于)，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
