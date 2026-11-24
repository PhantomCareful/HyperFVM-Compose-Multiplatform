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
 * 五行蛇：生肖卡，CSV `card_data_4.csv` 的「五行蛇」一行。
 *
 * 形态：五行蛇 → 通灵五行蛇 → 泰斗五行蛇。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object FiveElementSnakeCard : DefenseCard {

    override val id: String = "x11122380"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "五行蛇",
            image = "x11122380",
            stage = CardStage.Base,
            ability = "汇聚了灵蛇能力的神奇法阵，可为范围内5方向卡片增加攻击力",
        ),
        CardForm(
            name = "通灵五行蛇",
            image = "x1112238e",
            stage = CardStage.First,
            ability = "攻击力提升",
        ),
        CardForm(
            name = "泰斗五行蛇",
            image = "x1112238f",
            stage = CardStage.Second,
            ability = "攻击大幅提升，范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/B.五向增幅",
        energy = "280",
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
                        1.045, 1.06, 1.075, 1.09, 1.12, 1.15, 1.18, 1.21,
                        1.24, 1.27, 1.3, 1.45, 1.75, 2.05, 2.35, 2.7,
                        3.16,
                    ),
                ),
                StatRow(
                    label = "一转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.395, 1.41, 1.425, 1.44, 1.47, 1.5, 1.53, 1.56,
                        1.59, 1.62, 1.65, 1.8, 2.1, 2.4, 2.7, 3.05,
                        3.51,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.895, 1.91, 1.925, 1.94, 1.97, 2.0, 2.03, 2.06,
                        2.09, 2.12, 2.15, 2.3, 2.6, 2.9, 3.2, 3.55,
                        4.01,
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
        costImages = listOf("x12265610", "x12265620", "x12265630", "x12265640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11122380",
                name = "五行蛇",
                decompose = 12,
                exchange = 102,
            ),
            DecomposeEntry(
                image = "x1112238e",
                name = "通灵五行蛇",
                decompose = 48,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112238f",
                name = "泰斗五行蛇",
                decompose = 120,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12265610",
                name = "五行蛇-初级技能书",
                decompose = 6,
                exchange = 21,
            ),
            DecomposeEntry(
                image = "x12265620",
                name = "五行蛇-高级技能书",
                decompose = 10,
                exchange = 42,
            ),
            DecomposeEntry(
                image = "x12265630",
                name = "五行蛇-终极技能书",
                decompose = 18,
                exchange = 84,
            ),
            DecomposeEntry(
                image = "x12265640",
                name = "五行蛇-究极技能书",
                decompose = 32,
                exchange = 168,
            ),
            DecomposeEntry(
                image = "x13611249",
                name = "五行蛇(一转凭证A)",
                decompose = 18,
                exchange = 135,
            ),
            DecomposeEntry(
                image = "x13612249",
                name = "五行蛇(一转凭证B)",
                decompose = 18,
                exchange = 135,
            ),
            DecomposeEntry(
                image = "x13621249",
                name = "五行蛇(二转凭证A)",
                decompose = 24,
                exchange = 165,
            ),
            DecomposeEntry(
                image = "x13622249",
                name = "五行蛇(二转凭证B)",
                decompose = 24,
                exchange = 165,
            ),
            DecomposeEntry(
                image = "x13623249",
                name = "五行蛇(二转凭证C)",
                decompose = 24,
                exchange = 165,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/3×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：五行蛇结晶给增幅倍率加固定值（0.04~1.5，其它增幅卡数值表）。
    override val crystal: CardCrystal = CardCrystal(
        name = "五行蛇结晶",
        image = "x14900131",
        kind = CrystalKind.Amplify,
        values = CrystalValues.Amplify,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
