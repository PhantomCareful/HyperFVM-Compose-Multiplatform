package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 大火炉：普通卡，产能类/主职产火/常规型，CSV `card_data_1.csv` 的「大火炉」一行。
 *
 * 形态：大火炉 → 高能火炉 → 超能燃气炉。
 * 星级曲线只有一条产火间隔（25 → 9 秒）。
 * 技能「火苗产量」分两行：不转一轮（双朵）与一转一轮（三朵）
 * 是整轮产量，后面各跟一列增幅产量。
 * 食神谱一栏 CSV 没有记录；真爱结晶是生产型，直接加固定值。
 * 「需要放在小火炉上」是底座要求，收进卡片属性；售后服务的拐卡槽位只有产能增幅（炎焱兔）。
 */
internal object BigStoveCard : DefenseCard {

    override val id: String = "x11930040"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "大火炉",
            image = "x11930040",
            stage = CardStage.Base,
            ability = "生产双倍的火苗（需要放在小火炉上）",
        ),
        CardForm(
            name = "高能火炉",
            image = "x1193004e",
            stage = CardStage.First,
            ability = "多产出一朵火苗",
        ),
        CardForm(
            name = "超能燃气炉",
            image = "x1193004f",
            stage = CardStage.Second,
            ability = "能量守恒(不+)",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "50",
        category = "产能类/主职产火/常规型",
        energy = "150+/150+/150",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "产火间隔",
            kind = StatKind.FireRate,
            rows = listOf(
                StatRow(
                    label = "产火间隔",
                    kind = StatKind.FireRate,
                    values = stars(
                        25.0, 24.0, 23.0, 22.0, 21.0, 20.0, 19.0, 18.0,
                        17.0, 16.0, 15.0, 14.0, 13.0, 12.0, 11.0, 10.0,
                        9.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：两行整轮产量分别按 2 朵 / 3 朵反推单值。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12230310", "x12230320", "x12230330", "x12230340"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(50.0, 54.0, 58.0, 62.0, 68.0, 74.0, 80.0, 88.0, 96.0),
                productionCopies = 2,
            ),
            SkillSeries(
                label = "一转一轮",
                values = skillValues(75.0, 81.0, 87.0, 93.0, 102.0, 111.0, 120.0, 132.0, 144.0),
                productionCopies = 3,
            ),
        ),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "750",
            totalPrice = "1500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611016", layer = "15"),
                TransferCertificatePiece(image = "x13612016", layer = "20"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2400",
            totalPrice = "7200",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621016", layer = "25"),
                TransferCertificatePiece(image = "x13622016", layer = "30"),
                TransferCertificatePiece(image = "x13623016", layer = "35"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "2/3/3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal = CardCrystal(
        name = "大火炉结晶",
        image = "x14900003",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "以小火炉为底座"),
        CardAttribute(
            title = "支持延迟秒产",
            content = "关卡开始至卡片产火间隔后，放置卡片约2秒后会立即产一次火（无生产动画）",
        ),
    )

    override val notes: String = ProductionCrystalNote

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
