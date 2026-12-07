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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 小火炉：普通卡，产能类/主职产火/常规型，CSV `card_data_1.csv` 的「小火炉」一行。
 *
 * 形态：小火炉 → 日光炉 → 太阳能高效炉。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条产火间隔曲线。
 * 技能「火苗产量」分两行：不转一轮（单朵）与二转一轮（双朵），两行的数值都是整轮产量，
 * 单值由「一轮产量 ÷ 朵数」反推；一轮产量行后面由产火公式补一列增幅产量。
 * 食神谱「太阳饼」的火苗产量提升30% 乘在单值上；真爱结晶是生产型，直接加固定值。
 * 售后服务的拐卡槽位只有产能增幅一类（炎焱兔）。
 *
 * 相关卡片：小火炉是合成阿波罗神使的原材料（[relatedGoldenCard]）；
 * CSV 里对应的融合卡「火炉菠萝面包」尚未重制，暂不列出。
 */
internal object SmallStoveCard : DefenseCard {

    override val id: String = "x11110014"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "小火炉",
            image = "x11110014",
            stage = CardStage.Base,
            ability = "生产火苗",
        ),
        CardForm(
            name = "日光炉",
            image = "x1111001e",
            stage = CardStage.First,
            ability = "消耗能量减少到25火",
        ),
        CardForm(
            name = "太阳能高效炉",
            image = "x1111001f",
            stage = CardStage.Second,
            ability = "可一次产出两朵火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "产能类/主职产火/常规型",
        energy = "50/25/25",
        subCard = "差卡😡/好卡😀/好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，一条产火间隔曲线（25 → 9 秒）。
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

    // 技能：两行整轮产量。不转一轮是单朵、二转一轮是双朵，朵数记在 SkillSeries 上。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12230210", "x12230220", "x12230230", "x12230240"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(25.0, 27.0, 29.0, 31.0, 34.0, 37.0, 40.0, 44.0, 48.0),
                productionCopies = 1,
            ),
            SkillSeries(
                label = "二转一轮",
                values = skillValues(50.0, 54.0, 58.0, 62.0, 68.0, 74.0, 80.0, 88.0, 96.0),
                productionCopies = 2,
            ),
        ),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611035", layer = "40"),
                TransferCertificatePiece(image = "x13612035", layer = "45"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3900",
            totalPrice = "11700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621035", layer = "60"),
                TransferCertificatePiece(image = "x13622035", layer = "65"),
                TransferCertificatePiece(image = "x13623035", layer = "70"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change 一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "1/1/2"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "太阳饼", effect = "火苗产量提升30%", image = "card_data_cookery_3_34"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "小火炉结晶",
        image = "x14900002",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(
            title = "支持延迟秒产",
            content = "关卡开始至卡片产火间隔后，放置卡片约2秒后会立即产一次火（无生产动画）",
        ),
    )

    override val notes: String = ProductionCrystalNote

    // 相关卡片：写成 getter，金卡与原材料互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ApolloEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
