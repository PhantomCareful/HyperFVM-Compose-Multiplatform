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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 浮生茶：普通卡，CSV `card_data_1.csv` 的「浮生茶」一行。
 *
 * 形态：浮生茶 → 清心浮生茶 → 忘忧浮生茶。
 * 转职凭证的价格与解锁层数照 CSV 原文；凭证图还没收进数据包，页面上那几格先空着。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 */
internal object FloatingTeaCard : DefenseCard {

    override val id: String = "x11122860"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "浮生茶",
            image = "x11122860",
            stage = CardStage.Base,
            ability = "为范围内固定轨迹类卡片提高攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "清心浮生茶",
            image = "x1112286e",
            stage = CardStage.First,
            ability = "加成范围扩大至5×5",
        ),
        CardForm(
            name = "忘忧浮生茶",
            image = "x1112286f",
            stage = CardStage.Second,
            ability = "攻击力大幅提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/D.固定轨迹增幅",
        energy = "265",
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
                        1.05, 1.1, 1.15, 1.2, 1.25, 1.3, 1.35, 1.4,
                        1.45, 1.5, 1.6, 1.8, 2.0, 2.2, 2.4, 2.7,
                        3.0,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.35, 1.4, 1.45, 1.5, 1.55, 1.6, 1.65, 1.7,
                        1.75, 1.8, 1.9, 2.1, 2.3, 2.5, 2.7, 3.0,
                        3.3,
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
            50.0, 48.0, 46.0, 44.0, 40.0, 35.0, 30.0, 25.0,
            18.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12299210", "x12299220", "x12299230", "x12299240"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2500",
            totalPrice = "5000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611329", layer = "60"),
                TransferCertificatePiece(image = "x13612329", layer = "60"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5500",
            totalPrice = "16500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621329", layer = "110"),
                TransferCertificatePiece(image = "x13622329", layer = "110"),
                TransferCertificatePiece(image = "x13623329", layer = "110"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/5×5/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 以防你不知道
        - 这是唯一一个有范围增幅特效的平民卡
        """.trimIndent()

    // 相关卡片：这张卡是「阿斯特神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(AsterEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
