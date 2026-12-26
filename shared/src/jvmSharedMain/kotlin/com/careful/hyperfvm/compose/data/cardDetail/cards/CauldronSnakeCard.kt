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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 坩埚蛇：生肖卡。
 *
 * 形态：坩埚蛇 → 灵力坩埚蛇 → 幻术坩埚蛇。凭证一栏留空。星级曲线（0~16 星），M / U 没有数据，
 * 页面上自动隐藏。这张卡没有品阶数据。技能 Lv0~Lv8 共 9 级。分解兑换的货币是「生肖宝珠」。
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
        category = "增幅类/子弹类增幅/A.平射增幅",
        energy = "280",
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

    // 技能：Lv0~Lv8 共 9 级。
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

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x11122570",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112257e",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112257f",
                decompose = 39,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268010",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268020",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268030",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12268040",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611289",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612289",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621289",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622289",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623289",
                decompose = 8,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "魔力子弹", content = "使穿透子弹5%/5%/15%概率定身1.5秒，20%/20%/50%概率秒杀（秒杀无法作用于精英鼠）"),
        CardTrait(title = "一转", content = "子弹可穿透**岩浆&障碍**"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
