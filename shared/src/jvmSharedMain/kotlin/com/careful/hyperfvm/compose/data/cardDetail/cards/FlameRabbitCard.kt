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
 * 炎焱兔：生肖卡，CSV `card_data_4.csv` 的「炎焱兔」一行。
 *
 * 形态：炎焱兔 → 火火炎焱兔 → 燚燚炎焱兔。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object FlameRabbitCard : DefenseCard {

    override val id: String = "x11120790"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "炎焱兔",
            image = "x11120790",
            stage = CardStage.Base,
            ability = "为范围内火炉类卡片提升产能数量",
        ),
        CardForm(
            name = "火火炎焱兔",
            image = "x1112079e",
            stage = CardStage.First,
            ability = "基础产能提高30%",
        ),
        CardForm(
            name = "燚燚炎焱兔",
            image = "x1112079f",
            stage = CardStage.Second,
            ability = "加成范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/E.产能增幅",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Production,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.1, 1.15, 1.2, 1.25, 1.3, 1.35, 1.4, 1.45,
                        1.5, 1.6, 1.7, 1.8, 2.0, 2.2, 2.4, 2.6,
                        2.8,
                    ),
                ),
                StatRow(
                    label = "一转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.4, 1.45, 1.5, 1.55, 1.6, 1.65, 1.7, 1.75,
                        1.8, 1.9, 2.0, 2.1, 2.3, 2.5, 2.7, 2.9,
                        3.1,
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
            40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261210", "x12261220", "x12261230", "x12261240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11120790",
                name = "炎焱兔",
                decompose = 8,
                exchange = 66,
            ),
            DecomposeEntry(
                image = "x1112079e",
                name = "火火炎焱兔",
                decompose = 32,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112079f",
                name = "燚燚炎焱兔",
                decompose = 80,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12261210",
                name = "炎焱兔-初级技能书",
                decompose = 4,
                exchange = 21,
            ),
            DecomposeEntry(
                image = "x12261220",
                name = "炎焱兔-高级技能书",
                decompose = 8,
                exchange = 42,
            ),
            DecomposeEntry(
                image = "x12261230",
                name = "炎焱兔-终极技能书",
                decompose = 16,
                exchange = 84,
            ),
            DecomposeEntry(
                image = "x12261240",
                name = "炎焱兔-究极技能书",
                decompose = 32,
                exchange = 168,
            ),
            DecomposeEntry(
                image = "x13611199",
                name = "炎焱兔(一转凭证A)",
                decompose = 12,
                exchange = 99,
            ),
            DecomposeEntry(
                image = "x13612199",
                name = "炎焱兔(一转凭证B)",
                decompose = 12,
                exchange = 99,
            ),
            DecomposeEntry(
                image = "x13621199",
                name = "炎焱兔(二转凭证A)",
                decompose = 16,
                exchange = 132,
            ),
            DecomposeEntry(
                image = "x13622199",
                name = "炎焱兔(二转凭证B)",
                decompose = 16,
                exchange = 132,
            ),
            DecomposeEntry(
                image = "x13623199",
                name = "炎焱兔(二转凭证C)",
                decompose = 16,
                exchange = 132,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/3×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 增幅方式说明
        - 火苗单值×增幅倍率，结果向下取整
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
