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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.texts

/**
 * 11周年美食盒子：普通卡，CSV `card_data_1.csv` 的「11周年美食盒子」一行。
 *
 * 只有「11周年美食盒子」一个形态（一转、二转在 CSV 里都写着「暂未开放」）。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 */
internal object Anniversary11BoxCard : DefenseCard {

    override val id: String = "x11120530"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "11周年美食盒子",
            image = "x11120530",
            stage = CardStage.Base,
            ability = "抵挡伤害，同时为周围卡片增加攻击力",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "增幅类/全能增幅",
        energy = "11",
        subCard = "差卡😡",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅百分比",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Universal,
            rows = listOf(
                StatRow(
                    label = "增幅百分比",
                    kind = StatKind.Amplify,
                    values = texts(
                        "1%", "1%", "1%", "1%", "1%", "1%", "2%", "2%",
                        "2%", "2%", "2%", "2%", "2.5%", "2.5%", "2.5%", "3%",
                        "4%",
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 130.0,
                        150.0, 200.0, 250.0, 300.0, 350.0, 400.0, 450.0, 500.0,
                        550.0,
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
            7.0, 6.5, 6.0, 5.5, 5.0, 4.5, 4.0, 3.5,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259110", "x12259120", "x12259130", "x12259140"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 增幅方式
        - 多个叠加时为倍乘关系
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
