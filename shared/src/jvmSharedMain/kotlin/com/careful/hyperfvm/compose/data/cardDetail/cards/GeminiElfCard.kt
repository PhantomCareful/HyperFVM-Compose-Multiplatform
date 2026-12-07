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
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 双子座精灵：星座卡，产能类/主职产火/常规型，CSV `card_data_4.csv` 的「双子座精灵」一行。
 *
 * 形态：双子座精灵 → 双子座战将 → 双子座星宿。
 * 星级曲线只有一条产火间隔（25 → 9 秒），没有 Max / Ultra。
 * 技能「火苗产量」分两行：不转一轮（4 朵）与二转一轮（6 朵）是整轮产量，
 * 后面各补一列增幅产量。
 * 真爱结晶是生产型，直接加固定值；食神谱一栏 CSV 没有记录。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「星座碎片」。
 * 「不支持任何秒产」收进属性；二转前的劝退提示单独放在基本资料顶部的警告卡。
 *
 * 相关卡片：双子座是合成阿波罗神使的原材料（[relatedGoldenCard]）。
 */
internal object GeminiElfCard : DefenseCard {

    override val id: String = "x11110054"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "双子座精灵",
            image = "x11110054",
            stage = CardStage.Base,
            ability = "能量产生近乎达到极限，可同时产出4朵火苗",
        ),
        CardForm(
            name = "双子座战将",
            image = "x11110064",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "双子座星宿",
            image = "x1111005f",
            stage = CardStage.Second,
            ability = "增加2朵火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "50",
        category = "产能类/主职产火/常规型",
        energy = "200+/200/200",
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

    // 技能：两行整轮产量分别按 4 朵 / 6 朵反推单值。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        // CSV 没记技能书图，用分解表里的四本技能书。
        costImages = listOf("x12241810", "x12241820", "x12241830", "x12241840"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(100.0, 104.0, 108.0, 112.0, 116.0, 120.0, 124.0, 128.0, 136.0),
                productionCopies = 4,
            ),
            SkillSeries(
                label = "二转一轮",
                values = skillValues(150.0, 156.0, 162.0, 168.0, 174.0, 180.0, 186.0, 192.0, 204.0),
                productionCopies = 6,
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11110054", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x11110064", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1111005f", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12241810", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12241820", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12241830", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12241840", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13611048", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13612048", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13621056", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13622056", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13623056", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "4/4/6"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，星座卡收集点≥27可激活",
    )

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "双子座结晶",
        image = "x14900020",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(
            title = "不支持任何秒产",
            content = "既没有延迟秒产，也没有落地秒产",
        ),
    )

    // 劝退提示：CSV transfer_change 里的两条提醒合成一段，作基本资料顶部警告卡的摘要。
    override val warning: String = """
        此卡在未二转时、不仅耗火不低、产量低、冷却慢还没有秒产，完全是天坑级别的卡片。
        没有能力弄二转高技能的话千万不要碰这张卡，尤其是新手和平民玩家！！！
    """.trimIndent()

    override val notes: String = ProductionCrystalNote

    // 相关卡片：双子座是合成阿波罗神使的原材料（二转形态）。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ApolloEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
