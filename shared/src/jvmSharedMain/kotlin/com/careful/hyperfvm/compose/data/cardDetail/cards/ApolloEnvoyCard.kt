package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardGoldenSupport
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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.goldenSupport
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 阿波罗神使：金卡，产能类/主职产火/常规型，CSV `card_data_3.csv` 的「阿波罗神使」一行。
 *
 * 形态：阿波罗神使 → 阿波罗圣神 → 太阳神·阿波罗 → 至尊太阳神（不转 / 三转 / 四转 / 终转）。
 * 星级曲线取自 `star` / `star_detail` / `star_N`（0~16 星 + M / U）。
 * 技能「火苗产量」分五行：五条一轮产量行各写各自的朵数
 * （不转 6 / 三转 7 / 四转 8 / 终转 16 / 终转首轮 24），后面各补一列增幅产量。
 * 食神谱「太阳饼」同时减 2 秒生产时间、提升 25% 火苗产量：前者减星级表的产火间隔，
 * 后者乘在火苗单值上；真爱结晶是生产型，直接加固定值。
 * `support_1` / `support_2` 是金卡援护：横轴双子座、纵轴小火炉，加值直接并入火苗单值。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」。
 *
 * 相关卡片：两张原材料卡是双子座精灵与小火炉（[relatedMaterials]）。
 */
internal object ApolloEnvoyCard : DefenseCard {

    override val id: String = "x1111005a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "阿波罗神使",
            image = "x1111005a",
            stage = CardStage.Base,
            ability = "产能效果突破极限，可同时产出6朵火苗",
        ),
        CardForm(
            name = "阿波罗圣神",
            image = "x1111005b",
            stage = CardStage.Third,
            ability = "增加1朵火苗",
        ),
        CardForm(
            name = "太阳神·阿波罗",
            image = "x1111005c",
            stage = CardStage.Fourth,
            ability = "增加1朵火苗并且放置卡片时立即产火",
        ),
        CardForm(
            name = "至尊太阳神",
            image = "x1111005d",
            stage = CardStage.Final,
            ability = "耗能减少，产能效率翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "50",
        category = "产能类/主职产火/常规型",
        energy = "200/200/200/25",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U，产火间隔 25 → 9 秒，Max 8、Ultra 7。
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
                        9.0, 8.0, 7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：五条整轮产量行按各自的朵数反推单值（150÷6 = 175÷7 = … = 25）。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 3200),
        costImages = listOf("x12242610", "x12242620", "x12242630", "x12242640"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(150.0, 156.0, 162.0, 168.0, 174.0, 180.0, 186.0, 192.0, 210.0),
                productionCopies = 6,
            ),
            SkillSeries(
                label = "三转一轮",
                values = skillValues(175.0, 182.0, 189.0, 196.0, 203.0, 210.0, 217.0, 224.0, 245.0),
                productionCopies = 7,
            ),
            SkillSeries(
                label = "四转一轮",
                values = skillValues(200.0, 208.0, 216.0, 224.0, 232.0, 240.0, 248.0, 256.0, 280.0),
                productionCopies = 8,
            ),
            SkillSeries(
                label = "终转一轮",
                values = skillValues(400.0, 416.0, 432.0, 448.0, 464.0, 480.0, 496.0, 512.0, 560.0),
                productionCopies = 16,
            ),
            SkillSeries(
                label = "终转首轮",
                values = skillValues(600.0, 624.0, 648.0, 672.0, 696.0, 720.0, 744.0, 768.0, 840.0),
                productionCopies = 24,
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1111005a", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x1111005b", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1111005c", decompose = 38, exchange = 0),
            DecomposeEntry(image = "x1111005d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242610", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242620", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242630", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242640", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631085", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13632085", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13633085", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13641085", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13642085", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13643085", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13651085", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13652085", decompose = 28, exchange = 98),
            DecomposeEntry(image = "x13653085", decompose = 28, exchange = 98),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100300", decompose = 8, exchange = 24),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "6/7/8/16，终转首轮24"),
        CardTrait(title = "不转、三转", content = "不支持任何秒产"),
        CardTrait(title = "四转、终转", content = "支持落地秒产：不受开局时间影响，任何时间放下后都会立即产一次火"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "太阳饼", effect = "生产时间减少2秒、火苗产量提升25%", image = "card_data_cookery_3_34"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，金卡收集点≥63可激活",
    )

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，按 card_desc.xml 的「太阳神结晶」补。
    override val crystal: CardCrystal = CardCrystal(
        name = "太阳神结晶",
        image = "x14900043",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ProductionCrystalNote

    // 金卡援护：横轴是双子座的技能等级、纵轴是小火炉的技能等级，格子里是加在
    // 火苗单值上的固定值。表格按 Markdown 原文存，goldenSupport() 负责解析与校验。
    override val goldenSupport: CardGoldenSupport = goldenSupport(
        axisNotes = listOf(
            "横轴为双子座技能等级",
            "纵轴为小火炉技能等级",
        ),
        markdown = """
            | |0|1|2|3|4|5|6|7|8|
            |:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
            |0|0|0|0|0|0|0|0|0|1|
            |1|0|0|0|0|0|0|0|0|1|
            |2|0|0|0|0|0|0|0|0|1|
            |3|0|0|0|0|0|0|0|1|1|
            |4|0|0|0|0|0|0|0|1|1|
            |5|0|0|0|0|0|0|0|1|1|
            |6|0|0|0|0|0|0|1|1|1|
            |7|0|0|0|0|0|0|1|1|1|
            |8|0|0|0|0|0|1|1|1|2|
        """.trimIndent(),
    )

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(GeminiElfCard, SmallStoveCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
