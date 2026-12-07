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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 火焰牛：生肖卡，产能类/主职产火/常规型，CSV `card_data_4.csv` 的「火焰牛」一行。
 *
 * 形态：火焰牛 → 幽蓝火焰牛 → 幻紫火焰牛。
 * 星级曲线只有一条产火间隔（25 → 9 秒）。
 * 技能「火苗产量」分两行：不转一轮（2 朵）与一转一轮（3 朵）
 * 是整轮产量，后面各补一列增幅产量。
 * 真爱结晶是生产型，直接加固定值；食神谱与图鉴 CSV 都没有记录。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 秒产分形态：不转、一转只有延迟秒产，二转放下即产火（落地秒产）。
 */
internal object FlameOxCard : DefenseCard {

    override val id: String = "x11120310"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "火焰牛",
            image = "x11120310",
            stage = CardStage.Base,
            ability = "用在小火炉身上，大幅提升火苗产量",
        ),
        CardForm(
            name = "幽蓝火焰牛",
            image = "x1112031e",
            stage = CardStage.First,
            ability = "多产一朵火苗",
        ),
        CardForm(
            name = "幻紫火焰牛",
            image = "x1112031f",
            stage = CardStage.Second,
            ability = "放下即产火",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "35",
        category = "产能类/主职产火/常规型",
        energy = "150",
        subCard = "好卡😀",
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

    // 技能：两条整轮产量行按 2 / 3 朵反推单值（110÷2 = 165÷3 = 55）。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257710", "x12257720", "x12257730", "x12257740"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(110.0, 122.0, 134.0, 146.0, 158.0, 170.0, 182.0, 194.0, 216.0),
                productionCopies = 2,
            ),
            SkillSeries(
                label = "一转一轮",
                values = skillValues(165.0, 183.0, 201.0, 219.0, 237.0, 255.0, 273.0, 291.0, 324.0),
                productionCopies = 3,
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120310", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x1112031e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112031f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12257710", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12257720", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12257730", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12257740", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611162", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612162", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621162", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13622162", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13623162", decompose = 16, exchange = 84),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "2/3/3"),
        CardTrait(title = "不转、一转", content = "支持延迟秒产：关卡开始至卡片产火间隔后，放置卡片约2秒后会立即产一次火（无生产动画）"),
        CardTrait(title = "二转", content = "支持落地秒产：不受开局时间影响，任何时间放下后都会立即产一次火"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "火焰牛结晶",
        image = "x14900073",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "以小火炉为底座"),
    )

    override val notes: String = ProductionCrystalNote

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
