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
 * 精灵龙：生肖卡，CSV `card_data_4.csv` 的「精灵龙」一行。
 *
 * 形态：精灵龙 → 蛋筒精灵龙 → 樱桃精灵龙。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object SpiritDragonCard : DefenseCard {

    override val id: String = "x11122270"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "精灵龙",
            image = "x11122270",
            stage = CardStage.Base,
            ability = "为周围冰神类卡片增加攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "蛋筒精灵龙",
            image = "x1112227e",
            stage = CardStage.First,
            ability = "范围扩大到5*5",
        ),
        CardForm(
            name = "樱桃精灵龙",
            image = "x1112227f",
            stage = CardStage.Second,
            ability = "攻击力再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/A.追踪增幅",
        energy = "285",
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
                        1.03, 1.04, 1.05, 1.1, 1.15, 1.2, 1.25, 1.3,
                        1.4, 1.5, 1.6, 1.8, 2.0, 2.2, 2.5, 2.8,
                        3.1,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.43, 1.44, 1.45, 1.5, 1.55, 1.6, 1.65, 1.7,
                        1.8, 1.9, 2.0, 2.2, 2.4, 2.6, 2.9, 3.2,
                        3.5,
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
            38.0, 35.0, 32.0, 29.0, 26.0, 23.0, 20.0, 17.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264710", "x12264720", "x12264730", "x12264740"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11122270",
                name = "精灵龙",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112227e",
                name = "蛋筒精灵龙",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112227f",
                name = "樱桃精灵龙",
                decompose = 39,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12264710",
                name = "精灵龙-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12264720",
                name = "精灵龙-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12264730",
                name = "精灵龙-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12264740",
                name = "精灵龙-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611237",
                name = "精灵龙(一转凭证A)",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612237",
                name = "精灵龙(一转凭证B)",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621237",
                name = "精灵龙(二转凭证A)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622237",
                name = "精灵龙(二转凭证B)",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623237",
                name = "精灵龙(二转凭证C)",
                decompose = 8,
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

    // 真爱结晶：精灵龙结晶给增幅倍率加固定值（0.04~1.5，其它增幅卡数值表）。
    override val crystal: CardCrystal = CardCrystal(
        name = "精灵龙结晶",
        image = "x14900122",
        kind = CrystalKind.Amplify,
        values = CrystalValues.Amplify,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
