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
 * 暖暖鸡：生肖卡，产能类/主职产火/常规型，CSV `card_data_4.csv` 的「暖暖鸡」一行。
 *
 * 形态：暖暖鸡 → 焰羽暖暖鸡 → 日耀暖暖鸡。
 * 星级曲线只有一条产火间隔（25 → 9 秒）。
 * 技能「火苗产量」分三行：不转一轮（3 朵）、一转一轮（4 朵）与
 * 二转一轮（5 朵）是整轮产量，后面各补一列增幅产量；表尾补一句
 * 「加成采用四舍五入取整」（与咕咕鸡的向下取整不同）。
 * 真爱结晶是生产型，直接加固定值；食神谱一栏 CSV 没有记录。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 「不支持任何秒产」收进属性；二转前的劝退提示单独放在基本资料顶部的警告卡。
 */
internal object WarmChickenCard : DefenseCard {

    override val id: String = "x11110354"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "暖暖鸡",
            image = "x11110354",
            stage = CardStage.Base,
            ability = "能量产生近乎达到极限，可同时产出3朵火苗",
        ),
        CardForm(
            name = "焰羽暖暖鸡",
            image = "x1111035e",
            stage = CardStage.First,
            ability = "增加1朵火苗",
        ),
        CardForm(
            name = "日耀暖暖鸡",
            image = "x1111035f",
            stage = CardStage.Second,
            ability = "增加1朵火苗且产量增加5%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "50",
        category = "产能类/主职产火/常规型",
        energy = "125",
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

    // 技能：三条整轮产量行按 3 / 4 / 5 朵反推单值。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "加成采用四舍五入取整",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241f10", "x12241f20", "x12241f30", "x12241f40"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(75.0, 78.0, 81.0, 84.0, 87.0, 90.0, 93.0, 96.0, 102.0),
                productionCopies = 3,
            ),
            SkillSeries(
                label = "一转一轮",
                values = skillValues(100.0, 104.0, 108.0, 112.0, 116.0, 120.0, 124.0, 128.0, 136.0),
                productionCopies = 4,
            ),
            SkillSeries(
                label = "二转一轮",
                values = skillValues(130.0, 135.0, 140.0, 145.0, 150.0, 160.0, 165.0, 170.0, 180.0),
                productionCopies = 5,
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11110354", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x1111035e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1111035f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12241f10", decompose = 1, exchange = 3),
            DecomposeEntry(image = "x12241f20", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12241f30", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12241f40", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13611076", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13612076", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13621076", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13622076", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13623076", decompose = 4, exchange = 12),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "3/4/5"),
        CardTrait(title = "二转", content = "产能加成采用四舍五入取整"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，鸡年生肖卡收集点≥12可激活",
    )

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "暖暖鸡结晶",
        image = "x14900033",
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

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
