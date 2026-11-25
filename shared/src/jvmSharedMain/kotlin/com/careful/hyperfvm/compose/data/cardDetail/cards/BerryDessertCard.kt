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
 * 莓果点心：普通卡，CSV `card_data_1.csv` 的「莓果点心」一行。
 *
 * 形态：莓果点心 → 薄荷莓果点心 → 流心莓果点心。
 * 转职凭证的价格与解锁层数照 CSV 原文；凭证图还没收进数据包，页面上那几格先空着。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 */
internal object BerryDessertCard : DefenseCard {

    override val id: String = "x11120470"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "莓果点心",
            image = "x11120470",
            stage = CardStage.Base,
            ability = "为周围陆地追踪卡片增加攻击力，同类提升攻击力效果不叠加",
        ),
        CardForm(
            name = "薄荷莓果点心",
            image = "x1112047e",
            stage = CardStage.First,
            ability = "范围增加到5×5",
        ),
        CardForm(
            name = "流心莓果点心",
            image = "x1112047f",
            stage = CardStage.Second,
            ability = "攻击力提高",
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
                        1.1, 1.1, 1.1, 1.2, 1.2, 1.2, 1.3, 1.3,
                        1.3, 1.4, 1.4, 1.4, 1.5, 1.55, 1.6, 1.65,
                        1.7,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.4, 1.4, 1.4, 1.5, 1.5, 1.5, 1.6, 1.6,
                        1.6, 1.7, 1.7, 1.7, 1.8, 1.85, 1.9, 1.95,
                        2.0,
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
        costImages = listOf("x12258710", "x12258720", "x12258730", "x12258740"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3000",
            totalPrice = "6000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611173", layer = "95"),
                TransferCertificatePiece(image = "x13612173", layer = "95"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "9500",
            totalPrice = "28500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621173", layer = "120"),
                TransferCertificatePiece(image = "x13622173", layer = "120"),
                TransferCertificatePiece(image = "x13623173", layer = "120"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/5×5/5×5"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "雷城全家桶", effect = "冷却时间减少3秒", image = "card_data_cookery_3_31"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是「塔利亚神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThaliaEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
