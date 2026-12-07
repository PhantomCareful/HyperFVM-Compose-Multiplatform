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
 * 咕咕鸡：生肖卡，产能类/主职产火/常规型，CSV `card_data_4.csv` 的「咕咕鸡」一行。
 *
 * 形态：咕咕鸡 → 萤火咕咕鸡 → 梦幻咕咕鸡。
 * 星级曲线只有一条产火间隔（25 → 9 秒）。
 * 技能「火苗产量」共六行：吃掉酒杯灯后火苗在大小之间变化，所以一轮产量
 * 按大 / 小各写一行。六条一轮产量行按各自朵数反推单值（75÷3 = 100÷4 = 25），
 * 后面各补一列增幅产量；表尾补一句「加成采用向下取整」。
 * CSV 的行名把小值写在前，这里按实际数据把 25 那行改叫「(大)」、15 那行改叫「(小)」。
 * 食神谱「太阳饼」同时减 2 秒生产时间、提升 35% 火苗产量；真爱结晶是生产型。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 「需要放在酒杯灯上」是底座要求，收进卡片属性。
 */
internal object GuguChickenCard : DefenseCard {

    override val id: String = "x11111324"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "咕咕鸡",
            image = "x11111324",
            stage = CardStage.Base,
            ability = "将酒杯灯的火苗数量增加至3朵，火苗会长大（需要放在酒杯灯上使用）",
        ),
        CardForm(
            name = "萤火咕咕鸡",
            image = "x1111132e",
            stage = CardStage.First,
            ability = "增加1朵火苗",
        ),
        CardForm(
            name = "梦幻咕咕鸡",
            image = "x1111132f",
            stage = CardStage.Second,
            ability = "增加1朵火苗，产能量增加5%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "25",
        category = "产能类/主职产火/常规型",
        energy = "75",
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

    // 技能：大 / 小两套一轮产量；不转 3 朵、一转 4 朵、二转 5 朵。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "加成采用向下取整",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242110", "x12242120", "x12242130", "x12242140"),
        series = listOf(
            SkillSeries(
                label = "不转一轮(大)",
                values = skillValues(75.0, 78.0, 81.0, 84.0, 87.0, 90.0, 93.0, 96.0, 102.0),
                productionCopies = 3,
            ),
            SkillSeries(
                label = "不转一轮(小)",
                values = skillValues(45.0, 48.0, 51.0, 54.0, 60.0, 66.0, 75.0, 84.0, 96.0),
                productionCopies = 3,
            ),
            SkillSeries(
                label = "一转一轮(大)",
                values = skillValues(100.0, 104.0, 108.0, 112.0, 116.0, 120.0, 124.0, 128.0, 136.0),
                productionCopies = 4,
            ),
            SkillSeries(
                label = "一转一轮(小)",
                values = skillValues(60.0, 64.0, 68.0, 72.0, 80.0, 88.0, 100.0, 112.0, 128.0),
                productionCopies = 4,
            ),
            SkillSeries(
                label = "二转一轮(大)",
                values = skillValues(130.0, 135.0, 140.0, 145.0, 150.0, 155.0, 160.0, 165.0, 175.0),
                productionCopies = 5,
            ),
            SkillSeries(
                label = "二转一轮(小)",
                values = skillValues(75.0, 80.0, 85.0, 90.0, 105.0, 115.0, 130.0, 145.0, 165.0),
                productionCopies = 5,
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11111324", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1111132e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1111132f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242110", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x12242120", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x12242130", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x12242140", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13611078", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13612078", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13621078", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13622078", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13623078", decompose = 4, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "3/4/5"),
        CardTrait(title = "二转", content = "产能加成采用向下取整"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "太阳饼", effect = "生产时间减少2秒、火苗产量提升35%", image = "card_data_cookery_3_34"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，鸡年生肖卡收集点≥4可激活",
    )

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "咕咕鸡结晶",
        image = "x14900036",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "以酒杯灯为底座"),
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
