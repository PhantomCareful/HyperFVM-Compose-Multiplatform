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
 * 弗雷神使：金卡，CSV `card_data_3.csv` 的「弗雷神使」一行。
 *
 * 形态：弗雷神使 → 弗雷圣神 → 丰饶神·弗雷 → 至尊丰饶神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 */
internal object FreyrEnvoyCard : DefenseCard {

    override val id: String = "x1112258a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "弗雷神使",
            image = "x1112258a",
            stage = CardStage.Base,
            ability = "可为5*5范围内5方向卡片增加攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "弗雷圣神",
            image = "x1112258b",
            stage = CardStage.Third,
            ability = "可增幅的多向类卡片增加",
        ),
        CardForm(
            name = "丰饶神·弗雷",
            image = "x1112258c",
            stage = CardStage.Fourth,
            ability = "增幅倍率提升",
        ),
        CardForm(
            name = "至尊丰饶神",
            image = "x1112258d",
            stage = CardStage.Final,
            ability = "同类卡片加成可以叠加2次",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/B.五向增幅",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.FiveWay,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.16, 1.18, 1.2, 1.22, 1.27, 1.32, 1.38, 1.44,
                        1.5, 1.56, 1.81, 2.26, 2.71, 3.16, 3.61, 4.06,
                        4.51, 5.0, 5.5,
                    ),
                ),
                StatRow(
                    label = "四转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.16, 2.18, 2.2, 2.22, 2.27, 2.32, 2.38, 2.44,
                        2.5, 2.56, 2.81, 3.26, 3.71, 4.16, 4.61, 5.06,
                        5.51, 6.0, 6.5,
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
            35.0, 33.0, 31.0, 29.0, 27.0, 25.0, 22.0, 18.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12269110", "x12269120", "x12269130", "x12269140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "神谕之石",
        entries = listOf(
            DecomposeEntry(
                image = "x1112258a",
                name = "弗雷神使",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112258b",
                name = "弗雷圣神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112258c",
                name = "丰饶神·弗雷",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112258d",
                name = "至尊丰饶神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269110",
                name = "丰饶神-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269120",
                name = "丰饶神-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269130",
                name = "丰饶神-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269140",
                name = "丰饶神-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611290",
                name = "丰饶神(三转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612290",
                name = "丰饶神(三转凭证B)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613290",
                name = "丰饶神(三转凭证C)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621290",
                name = "丰饶神(四转凭证A)",
                decompose = 0,
                exchange = 92,
            ),
            DecomposeEntry(
                image = "x13622290",
                name = "丰饶神(四转凭证B)",
                decompose = 0,
                exchange = 92,
            ),
            DecomposeEntry(
                image = "x13623290",
                name = "丰饶神(四转凭证C)",
                decompose = 0,
                exchange = 92,
            ),
            DecomposeEntry(
                image = "x13631290",
                name = "丰饶神(终转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632290",
                name = "丰饶神(终转凭证B)",
                decompose = 0,
                exchange = 115,
            ),
            DecomposeEntry(
                image = "x13633290",
                name = "丰饶神(终转凭证C)",
                decompose = 0,
                exchange = 115,
            ),
            DecomposeEntry(
                image = "x12101b00",
                name = "丰饶神弗雷进化凭证",
                decompose = 0,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 叠加机制说明
        - 倍率叠加就是倍率直接相加
        - 可与其他卡片一同叠加
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
