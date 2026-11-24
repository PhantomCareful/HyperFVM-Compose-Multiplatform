package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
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
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 塔利亚神使：金卡，CSV `card_data_3.csv` 的「塔利亚神使」一行。
 *
 * 形态：塔利亚神使 → 塔利亚圣神 → 宴飨女神·塔利亚 → 至尊宴飨女神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 */
internal object ThaliaEnvoyCard : DefenseCard {

    override val id: String = "x1112215a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "塔利亚神使",
            image = "x1112215a",
            stage = CardStage.Base,
            ability = "为周围陆地追踪卡片提升大幅攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "塔利亚圣神",
            image = "x1112215b",
            stage = CardStage.Third,
            ability = "攻击力提升",
        ),
        CardForm(
            name = "宴飨女神·塔利亚",
            image = "x1112215c",
            stage = CardStage.Fourth,
            ability = "冰神类卡片共享增幅",
        ),
        CardForm(
            name = "至尊宴飨女神",
            image = "x1112215d",
            stage = CardStage.Final,
            ability = "范围扩大到5*7，同类增幅叠加1次",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/A.追踪增幅",
        energy = "260",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Tracking,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.5, 1.5, 1.6, 1.6, 1.8, 1.9, 2.0, 2.1,
                        2.2, 2.4, 2.6, 2.8, 3.0, 3.3, 3.6, 3.9,
                        4.2, 4.7, 5.5,
                    ),
                ),
                StatRow(
                    label = "三转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.9, 1.9, 2.0, 2.0, 2.2, 2.3, 2.4, 2.5,
                        2.6, 2.8, 3.0, 3.2, 3.4, 3.7, 4.0, 4.3,
                        4.6, 5.1, 5.9,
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
        costImages = listOf("x12263810", "x12263820", "x12263830", "x12263840"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "神谕之石",
        entries = listOf(
            DecomposeEntry(
                image = "x1112215a",
                name = "塔利亚神使",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112215b",
                name = "塔利亚圣神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112215c",
                name = "宴飨女神·塔利亚",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112215d",
                name = "至尊宴飨女神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12263810",
                name = "宴飨女神-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12263820",
                name = "宴飨女神-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12263830",
                name = "宴飨女神-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12263840",
                name = "宴飨女神-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611227",
                name = "宴飨女神(三转凭证A)",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612227",
                name = "宴飨女神(三转凭证B)",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613227",
                name = "宴飨女神(三转凭证C)",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621227",
                name = "宴飨女神(四转凭证A)",
                decompose = 0,
                exchange = 95,
            ),
            DecomposeEntry(
                image = "x13622227",
                name = "宴飨女神(四转凭证B)",
                decompose = 0,
                exchange = 95,
            ),
            DecomposeEntry(
                image = "x13623227",
                name = "宴飨女神(四转凭证C)",
                decompose = 0,
                exchange = 95,
            ),
            DecomposeEntry(
                image = "x13631227",
                name = "宴飨女神(终转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632227",
                name = "宴飨女神(终转凭证B)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13633227",
                name = "宴飨女神(终转凭证C)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12101100",
                name = "宴飨女神塔利亚进化凭证",
                decompose = 12,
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

    // 真爱结晶：宴飨女神结晶给增幅倍率加固定值（0.04~1.5，其它增幅卡数值表）。
    override val crystal: CardCrystal = CardCrystal(
        name = "宴飨女神结晶",
        image = "x14900106",
        kind = CrystalKind.Amplify,
        values = CrystalValues.Amplify,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 叠加机制说明
        - 终转可叠加1次(相加)
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
