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
 * 战旗马：生肖卡，CSV `card_data_4.csv` 的「战旗马」一行。
 *
 * 形态：战旗马 → 飞天战旗马 → 燎原战旗马。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object WarBannerHorseCard : DefenseCard {

    override val id: String = "x11122610"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "战旗马",
            image = "x11122610",
            stage = CardStage.Base,
            ability = "为5×5范围内攻击类型卡片提高基础攻击力",
        ),
        CardForm(
            name = "飞天战旗马",
            image = "x1139062e",
            stage = CardStage.First,
            ability = "无需格子就可以种卡",
        ),
        CardForm(
            name = "燎原战旗马",
            image = "x1139062f",
            stage = CardStage.Second,
            ability = "加成范围扩大至全屏，提升效果翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "45",
        category = "增幅类/全能增幅",
        energy = "380",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Universal,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        0.38, 0.4, 0.43, 0.46, 0.49, 0.52, 0.55, 0.6,
                        0.65, 0.7, 0.75, 0.8, 0.85, 0.95, 1.05, 1.15,
                        1.25,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        0.76, 0.8, 0.86, 0.92, 0.98, 1.04, 1.1, 1.2,
                        1.3, 1.4, 1.5, 1.6, 1.7, 1.9, 2.1, 2.3,
                        2.5,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            20.0, 21.0, 23.0, 25.0, 27.0, 29.0, 32.0, 35.0,
            45.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12274210", "x12274220", "x12274230", "x12274240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11122610",
                name = "战旗马",
                decompose = 12,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139062e",
                name = "飞天战旗马",
                decompose = 48,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139062f",
                name = "燎原战旗马",
                decompose = 120,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12274210",
                name = "战旗马-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12274220",
                name = "战旗马-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12274230",
                name = "战旗马-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12274240",
                name = "战旗马-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611298",
                name = "战旗马(一转凭证A)",
                decompose = 18,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612298",
                name = "战旗马(一转凭证B)",
                decompose = 18,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621298",
                name = "战旗马(二转凭证A)",
                decompose = 24,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622298",
                name = "战旗马(二转凭证B)",
                decompose = 24,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623298",
                name = "战旗马(二转凭证C)",
                decompose = 24,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "5×5/5×5/全屏"),
        CardTrait(title = null, content = "一转后，无需格子"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 单独在场时倍率+1
        - 与其他名单增幅卡共同在场时倍率相加
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
