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
 * 香料虎：生肖卡，CSV `card_data_4.csv` 的「香料虎」一行。
 *
 * 形态：香料虎 → 海洋香料虎 → 魔力香料虎。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object SpiceTigerCard : DefenseCard {

    override val id: String = "x11120560"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "香料虎",
            image = "x11120560",
            stage = CardStage.Base,
            ability = "为周围陆地追踪卡片增加攻击力，同类提升攻击力效果不叠加",
        ),
        CardForm(
            name = "海洋香料虎",
            image = "x1112056e",
            stage = CardStage.First,
            ability = "范围增加到5*5",
        ),
        CardForm(
            name = "魔力香料虎",
            image = "x1112056f",
            stage = CardStage.Second,
            ability = "攻击力提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/A.追踪增幅",
        energy = "215",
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
                        1.3, 1.3, 1.4, 1.4, 1.5, 1.6, 1.7, 1.8,
                        1.9, 2.0, 2.2, 2.4, 2.6, 2.8, 3.0, 3.2,
                        3.5,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.65, 1.65, 1.75, 1.75, 1.85, 1.95, 2.05, 2.15,
                        2.25, 2.35, 2.55, 2.75, 2.95, 3.15, 3.35, 3.55,
                        3.85,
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
        costImages = listOf("x12259310", "x12259320", "x12259330", "x12259340"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11120560",
                name = "香料虎",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112056e",
                name = "海洋香料虎",
                decompose = 6,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112056f",
                name = "魔力香料虎",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12259310",
                name = "香料虎-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12259320",
                name = "香料虎-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12259330",
                name = "香料虎-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12259340",
                name = "香料虎-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611181",
                name = "香料虎(一转凭证A)",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612181",
                name = "香料虎(一转凭证B)",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621181",
                name = "香料虎(二转凭证A)",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622181",
                name = "香料虎(二转凭证B)",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623181",
                name = "香料虎(二转凭证C)",
                decompose = 3,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/5×5/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
