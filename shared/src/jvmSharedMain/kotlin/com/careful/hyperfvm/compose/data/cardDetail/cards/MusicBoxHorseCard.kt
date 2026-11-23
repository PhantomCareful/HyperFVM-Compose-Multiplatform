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
 * 音盒马：生肖卡，CSV `card_data_4.csv` 的「音盒马」一行。
 *
 * 形态：音盒马 → 叮咚音盒马 → 玲珑音盒马。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换：数据里 12 件物品全是 0，按 Java 版口径照列不隐藏。
 */
internal object MusicBoxHorseCard : DefenseCard {

    override val id: String = "x11122830"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "音盒马",
            image = "x11122830",
            stage = CardStage.Base,
            ability = "为范围内固定轨迹类卡片提高攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "叮咚音盒马",
            image = "x1112283e",
            stage = CardStage.First,
            ability = "加成范围扩大至5×5",
        ),
        CardForm(
            name = "玲珑音盒马",
            image = "x1112283f",
            stage = CardStage.Second,
            ability = "攻击力大幅提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/D.固定轨迹增幅",
        energy = "320",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.FixedPath,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7, 1.8,
                        1.9, 2.0, 2.2, 2.4, 2.6, 2.8, 3.2, 3.6,
                        4.0,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.6, 1.7, 1.8, 1.9, 2.0, 2.1, 2.2, 2.3,
                        2.4, 2.5, 2.7, 2.9, 3.1, 3.3, 3.7, 4.1,
                        4.5,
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
            45.0, 43.0, 41.0, 39.0, 37.0, 34.0, 30.0, 25.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12295210", "x12295220", "x12295230", "x12295240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "生肖宝珠",
        entries = listOf(
            DecomposeEntry(
                image = "x11122830",
                name = "音盒马",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112283e",
                name = "叮咚音盒马",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112283f",
                name = "玲珑音盒马",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12295210",
                name = "音盒马-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12295220",
                name = "音盒马-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12295230",
                name = "音盒马-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12295240",
                name = "音盒马-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611325",
                name = "音盒马(一转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612325",
                name = "音盒马(一转凭证B)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621325",
                name = "音盒马(二转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622325",
                name = "音盒马(二转凭证B)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623325",
                name = "音盒马(二转凭证C)",
                decompose = 0,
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
