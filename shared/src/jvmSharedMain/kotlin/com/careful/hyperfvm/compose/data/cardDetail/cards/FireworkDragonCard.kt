package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 花火龙：生肖卡，产能类/主职产火/特殊型，CSV `card_data_4.csv` 的「花火龙」一行。
 *
 * 形态：花火龙 → 灼灼花火龙 → 炽焰花火龙。
 * 星级曲线是「火苗产量」的两行（不转 / 二转），不是产火间隔；产值固定、
 * 不参与炎焱兔与太阳饼的增幅计算，两张表只作展示。
 * 技能「准备时间」是放下后开始释放烟花的等待时间。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张卡不可被升降星。
 * 没有真爱结晶与食神谱；售后服务的拐卡槽位为空。
 */
internal object FireworkDragonCard : DefenseCard {

    override val id: String = "x11122100"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "花火龙",
            image = "x11122100",
            stage = CardStage.Base,
            ability = "种下卡片准备一段时间之后，开始释放产生火苗能量的烟花",
        ),
        CardForm(
            name = "灼灼花火龙",
            image = "x1112210e",
            stage = CardStage.First,
            ability = "种下即产火",
        ),
        CardForm(
            name = "炽焰花火龙",
            image = "x1112210f",
            stage = CardStage.Second,
            ability = "产能提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "产能类/主职产火/特殊型",
        energy = "150",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行都是单轮释放的火苗产值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗产量(不转、二转)",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "不转",
                    kind = StatKind.FireValue,
                    values = stars(
                        450.0, 486.0, 522.0, 558.0, 612.0, 666.0, 738.0, 810.0,
                        882.0, 954.0, 1098.0, 1242.0, 1386.0, 1602.0, 1818.0, 2250.0,
                        2700.0,
                    ),
                ),
                StatRow(
                    label = "二转",
                    kind = StatKind.FireValue,
                    values = stars(
                        900.0, 972.0, 1044.0, 1116.0, 1224.0, 1332.0, 1476.0, 1620.0,
                        1764.0, 1908.0, 2196.0, 2484.0, 2772.0, 3204.0, 3636.0, 4500.0,
                        5400.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "准备时间",
        detail = "",
        values = skillValues(8.0, 7.5, 7.0, 6.5, 6.0, 5.0, 4.0, 3.0, 1.0),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12263310", "x12263320", "x12263330", "x12263340"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122100", decompose = 8, exchange = 89),
            DecomposeEntry(image = "x1112210e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112210f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12263310", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263320", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263330", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611223", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13612223", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13621223", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13622223", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13623223", decompose = 16, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "放置立刻返还150火苗"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 不可被升降星
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
