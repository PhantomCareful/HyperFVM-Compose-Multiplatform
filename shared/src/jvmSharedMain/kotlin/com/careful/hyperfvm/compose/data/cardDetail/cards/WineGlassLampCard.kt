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
 * 酒杯灯：普通卡，产能类/主职产火/常规型，CSV `card_data_1.csv` 的「酒杯灯」一行。
 *
 * 形态：酒杯灯 → 节能灯 → 高效节能灯。
 * 星级曲线只有一条产火间隔（25 → 9 秒）。
 * 技能「火苗产量」分四行：不转一轮与二转一轮各分大 / 小火苗两种产量——咕咕鸡吃掉
 * 酒杯灯后火苗会在大小之间变化，所以两种产量都留着。四行都是一轮产量，
 * 单值由「一轮产量 ÷ 朵数」反推；四个产量行后面各由产火公式补一列增幅产量。
 * 真爱结晶是生产型，直接加固定值；售后服务的拐卡槽位只有产能增幅（炎焱兔）。
 */
internal object WineGlassLampCard : DefenseCard {

    override val id: String = "x11111024"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "酒杯灯",
            image = "x11111024",
            stage = CardStage.Base,
            ability = "在夜晚生产火苗",
        ),
        CardForm(
            name = "节能灯",
            image = "x1111102e",
            stage = CardStage.First,
            ability = "消耗能量减少至15火",
        ),
        CardForm(
            name = "高效节能灯",
            image = "x1111102f",
            stage = CardStage.Second,
            ability = "可一次产出两朵火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "产能类/主职产火/常规型",
        energy = "25/15/15",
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

    // 技能：四行整轮产量，大 / 小火苗各一行；不转一轮单朵、二转一轮双朵。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12230110", "x12230120", "x12230130", "x12230140"),
        series = listOf(
            SkillSeries(
                label = "不转一轮(大)",
                values = skillValues(25.0, 27.0, 29.0, 31.0, 34.0, 37.0, 40.0, 44.0, 48.0),
                productionCopies = 1,
            ),
            SkillSeries(
                label = "不转一轮(小)",
                values = skillValues(15.0, 17.0, 19.0, 21.0, 24.0, 27.0, 30.0, 34.0, 38.0),
                productionCopies = 1,
            ),
            SkillSeries(
                label = "二转一轮(大)",
                values = skillValues(50.0, 54.0, 58.0, 62.0, 68.0, 74.0, 80.0, 88.0, 96.0),
                productionCopies = 2,
            ),
            SkillSeries(
                label = "二转一轮(小)",
                values = skillValues(30.0, 34.0, 38.0, 42.0, 48.0, 54.0, 60.0, 68.0, 76.0),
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
                TransferCertificatePiece(image = "x13611036", layer = "10"),
                TransferCertificatePiece(image = "x13612036", layer = "15"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3900",
            totalPrice = "11700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621036", layer = "55"),
                TransferCertificatePiece(image = "x13622036", layer = "60"),
                TransferCertificatePiece(image = "x13623036", layer = "65"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change 一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "1/1/2"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "酒杯灯结晶",
        image = "x14900004",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "成长时间", content = "90秒"),
        CardAttribute(
            title = "支持延迟秒产",
            content = "关卡开始至卡片产火间隔后，放置卡片约2秒后会立即产一次火（无生产动画）",
        ),
    )

    override val notes: String = ProductionCrystalNote

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
