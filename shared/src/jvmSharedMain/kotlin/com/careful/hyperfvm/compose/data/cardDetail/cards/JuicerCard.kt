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
 * 加速榨汁机：普通卡，CSV `card_data_1.csv` 的「加速榨汁机」一行。
 *
 * 形态：加速榨汁机 → 苹果榨汁机 → 大菠萝榨汁机。
 * 转职凭证的价格与解锁层数照 CSV 原文；凭证图还没收进数据包，页面上那几格先空着。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 */
internal object JuicerCard : DefenseCard {

    override val id: String = "x11122500"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "加速榨汁机",
            image = "x11122500",
            stage = CardStage.Base,
            ability = "给范围内的旋转喷射类卡片提高攻击力",
        ),
        CardForm(
            name = "苹果榨汁机",
            image = "x1112250e",
            stage = CardStage.First,
            ability = "攻击力再次提升",
        ),
        CardForm(
            name = "大菠萝榨汁机",
            image = "x1112250f",
            stage = CardStage.Second,
            ability = "加成范围扩大至5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/C.喷壶增幅",
        energy = "260",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Spray,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.1, 1.1, 1.2, 1.2, 1.3, 1.3, 1.4, 1.5,
                        1.6, 1.7, 1.8, 1.9, 2.1, 2.3, 2.5, 2.7,
                        2.9,
                    ),
                ),
                StatRow(
                    label = "一转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.35, 1.35, 1.45, 1.45, 1.55, 1.55, 1.65, 1.75,
                        1.85, 1.95, 2.05, 2.15, 2.35, 2.55, 2.75, 2.95,
                        3.15,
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
            45.0, 42.0, 39.0, 36.0, 33.0, 30.0, 27.0, 24.0,
            18.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267310", "x12267320", "x12267330", "x12267340"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2500",
            totalPrice = "5000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611272", layer = "50"),
                TransferCertificatePiece(image = "x13612272", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "6000",
            totalPrice = "18000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621272", layer = "65"),
                TransferCertificatePiece(image = "x13622272", layer = "70"),
                TransferCertificatePiece(image = "x13623272", layer = "75"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/3×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
    """.trimIndent()

    // 相关卡片：这张卡是「塔拉萨神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThalassaEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
