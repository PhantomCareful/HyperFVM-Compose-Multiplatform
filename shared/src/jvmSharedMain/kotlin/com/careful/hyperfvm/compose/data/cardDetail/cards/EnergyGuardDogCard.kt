package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
 * 守能汪：生肖卡（防御类/护罩类/B.产能护罩）。
 *
 * 形态：守能汪（保护其它卡片，同时可以生产1朵火苗能量）→ 蓝焰守能汪（耗火减少25）→
 * 耀金守能汪（同时生产2朵火苗）。星级曲线（0~16 星）只有一条产火间隔曲线（25 → 9 秒），
 * M / U 没有数据。技能「火苗产量」分两行：不转一轮（每轮 1 朵）与二转一轮（每轮 2 朵）是
 * 整轮产量，后面各补一列增幅产量；技能点 1000 / 1500 / 2000 / 2500 / 3000 / 3500 / 4000 / 8000，
 * 技能书 x12243010..x12243040。没有转职凭证（生肖卡）；分解兑换的货币是「生肖宝珠」
 * （12 行：本体 4/16/40，技能书 2/4/8/16，一转凭证分解 6、二转凭证分解 8，兑换列
 * 首行 12、技能书 6/12/24/48、凭证 18/24 照录）。没有食神谱；图鉴「冷却时间减少5秒，
 * 狗年生肖卡收集点≥32可激活」记在 [collections]。真爱结晶是「守能汪结晶」（产火型，
 * x14900047），直接加固定值；转职变化与「不支持任何秒产」拆进 [traits]，没有附加说明。
 *
 * 售后服务：挂产能增幅槽（炎焱兔 / 防萤草灯笼二转），技能表的产量行按产能增幅计算；
 * 没有攻击力星级表，不做攻击力计算，也不挂拐卡槽位。
 */
internal object EnergyGuardDogCard : DefenseCard {

    override val id: String = "x11210024"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "守能汪",
            image = "x11210024",
            stage = CardStage.Base,
            ability = "保护其它卡片，同时可以生产1朵火苗能量",
        ),
        CardForm(
            name = "蓝焰守能汪",
            image = "x1121002e",
            stage = CardStage.First,
            ability = "耗火减少25",
        ),
        CardForm(
            name = "耀金守能汪",
            image = "x1121002f",
            stage = CardStage.Second,
            ability = "同时生产2朵火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1200",
        cooldown = "25",
        category = "防御类/护罩类/B.产能护罩",
        energy = "150/125/125",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，一条产火间隔曲线（25 → 9 秒）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "产火间隔",
            kind = StatKind.FireRate,
            rows = listOf(
                StatRow(
                    label = "产火间隔",
                    kind = StatKind.FireRate,
                    values = stars(
                        25.0, 24.0, 23.0, 22.0, 21.0, 20.0, 19.0, 18.0, 17.0,
                        16.0, 15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 9.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：两行整轮产量，不转一轮单朵、二转一轮双朵。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243010", "x12243020", "x12243030", "x12243040"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(25.0, 27.0, 29.0, 31.0, 33.0, 37.0, 41.0, 45.0, 49.0),
                productionCopies = 1,
            ),
            SkillSeries(
                label = "二转一轮",
                values = skillValues(50.0, 54.0, 58.0, 62.0, 66.0, 74.0, 82.0, 90.0, 98.0),
                productionCopies = 2,
            ),
        ),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11210024", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x1121002e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x1121002f", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x12243010", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12243020", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12243030", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12243040", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13611100", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13612100", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13621100", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13622100", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13623100", decompose = 8, exchange = 24),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化与「不支持任何秒产」拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "1/1/2"),
        CardTrait(
            title = "不支持任何秒产",
            content = "既没有延迟秒产，也没有落地秒产",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，狗年生肖卡收集点≥32可激活",
    )

    // 真爱结晶：产火型固定加值。
    override val crystal: CardCrystal = CardCrystal(
        name = "守能汪结晶",
        image = "x14900047",
        kind = CrystalKind.Production,
        values = CrystalValues.Production,
    )

    override val notes: String = ProductionCrystalNote

    // 产能增幅槽：炎焱兔 / 防萤草灯笼二转。
    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
