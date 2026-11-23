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
 * 阿斯特神使：金卡，CSV `card_data_3.csv` 的「阿斯特神使」一行。
 *
 * 形态：阿斯特神使 → 阿斯特圣神 → 星轨神·阿斯特 → 至尊星轨神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 */
internal object AsterEnvoyCard : DefenseCard {

    override val id: String = "x1139068a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "阿斯特神使",
            image = "x1139068a",
            stage = CardStage.Base,
            ability = "为范围内固定轨迹类卡片提高攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "阿斯特圣神",
            image = "x1139068b",
            stage = CardStage.Third,
            ability = "无需格子就可以放置卡片",
        ),
        CardForm(
            name = "星轨神·阿斯特",
            image = "x1139068c",
            stage = CardStage.Fourth,
            ability = "每多放置1张卡攻击力提升1次，提升上限3次",
        ),
        CardForm(
            name = "至尊星轨神",
            image = "x1139068d",
            stage = CardStage.Final,
            ability = "场上任意放置4张卡后即可全屏增幅，攻击力再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/D.固定轨迹增幅",
        energy = "345",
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
                        1.7, 1.9, 2.1, 2.3, 2.5, 2.7, 2.9, 3.1,
                        3.3, 3.5, 4.0, 4.5, 5.0, 5.5, 6.0, 6.5,
                        7.0, 8.0, 9.0,
                    ),
                ),
                StatRow(
                    label = "终转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        3.2, 3.4, 3.6, 3.8, 4.0, 4.2, 4.4, 4.6,
                        4.8, 5.0, 5.5, 6.0, 6.5, 7.0, 7.5, 8.0,
                        8.5, 9.5, 10.5,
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
            40.0, 38.0, 36.0, 33.0, 29.0, 25.0, 21.0, 17.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0c10", "x122a0c20", "x122a0c30", "x122a0c40"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "神谕之石",
        entries = listOf(
            DecomposeEntry(
                image = "x1139068a",
                name = "阿斯特神使",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139068b",
                name = "阿斯特圣神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139068c",
                name = "星轨神·阿斯特",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139068d",
                name = "至尊星轨神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x122a0c10",
                name = "星轨神-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x122a0c20",
                name = "星轨神-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x122a0c30",
                name = "星轨神-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x122a0c40",
                name = "星轨神-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611342",
                name = "星轨神(三转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612342",
                name = "星轨神(三转凭证B)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613342",
                name = "星轨神(三转凭证C)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621342",
                name = "星轨神(四转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622342",
                name = "星轨神(四转凭证B)",
                decompose = 0,
                exchange = 96,
            ),
            DecomposeEntry(
                image = "x13623342",
                name = "星轨神(四转凭证C)",
                decompose = 0,
                exchange = 96,
            ),
            DecomposeEntry(
                image = "x13631342",
                name = "星轨神(终转凭证A)",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632342",
                name = "星轨神(终转凭证B)",
                decompose = 0,
                exchange = 118,
            ),
            DecomposeEntry(
                image = "x13633342",
                name = "星轨神(终转凭证C)",
                decompose = 0,
                exchange = 118,
            ),
            DecomposeEntry(
                image = "x12102200",
                name = "星轨神阿斯特进化凭证",
                decompose = 0,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "5×5，终转后，放4张后全屏"),
        CardTrait(title = null, content = "三转后，变悬浮卡"),
        CardTrait(title = null, content = "四转后，每多放置1张四转/终转则倍率+0.7，上限2.1倍"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
