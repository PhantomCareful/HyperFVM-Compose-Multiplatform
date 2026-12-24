package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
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
 * 喵喵炉：生肖卡（防御类/护罩类/B.产能护罩）。
 *
 * 形态：喵喵炉（可套在卡片上使用，提供保护的同时还可以生产能量）→ 靓粉喵喵炉（体力可以强化）→
 * 炫紫喵喵炉（同时生产2朵火苗）。星级曲线（0~16 星）有「产火间隔」（25 → 9 秒）与
 * 「体力(不转、一转)」两条曲线（不转体力全程 200；一转体力 200 → 900），按原表顺序拆成
 * 两个 Block 各占一列，体力块分不转 / 一转两行；M / U 没有数据。技能「火苗产量」分两行：
 * 不转一轮（每轮 1 朵）与二转一轮（每轮 2 朵）是整轮产量，后面各补一列增幅产量；技能点
 * 1000 / 1500 / 2000 / 2500 / 3000 / 3500 / 4000 / 8000，技能书 x12256810..x12256840。
 * 没有转职凭证（生肖卡）；分解兑换的货币是「生肖宝珠」（12 行：本体 2/6/15，技能书全 0，
 * 一转凭证分解 2、二转凭证分解 3，兑换列全 0 照录）。没有食神谱、图鉴与真爱结晶；
 * 转职变化与「不支持任何秒产」拆进 [traits]，没有附加说明。
 *
 * 售后服务：挂产能增幅槽（炎焱兔 / 防萤草灯笼二转），技能表的产量行按产能增幅计算；
 * 没有攻击力星级表，不做攻击力计算，也不挂拐卡槽位。
 */
internal object MeowStoveCard : DefenseCard {

    override val id: String = "x11230024"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "喵喵炉",
            image = "x11230024",
            stage = CardStage.Base,
            ability = "可套在卡片上使用，提供保护的同时还可以生产能量",
        ),
        CardForm(
            name = "靓粉喵喵炉",
            image = "x1123002e",
            stage = CardStage.First,
            ability = "体力可以强化",
        ),
        CardForm(
            name = "炫紫喵喵炉",
            image = "x1123002f",
            stage = CardStage.Second,
            ability = "同时生产2朵火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "200/可强化",
        cooldown = "15",
        category = "防御类/护罩类/B.产能护罩",
        energy = "125",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「产火间隔」与「体力(不转、一转)」各一条曲线；M / U 没有数据。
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
        StatBlock(
            title = "体力(不转、一转)",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转体力",
                    kind = StatKind.Health,
                    values = stars(
                        200.0, 200.0, 200.0, 200.0, 200.0, 200.0, 200.0, 200.0, 200.0,
                        200.0, 200.0, 200.0, 200.0, 200.0, 200.0, 200.0, 200.0,
                    ),
                ),
                StatRow(
                    label = "一转体力",
                    kind = StatKind.Health,
                    values = stars(
                        200.0, 200.0, 200.0, 300.0, 300.0, 300.0, 400.0, 400.0, 400.0,
                        500.0, 500.0, 500.0, 600.0, 650.0, 700.0, 800.0, 900.0,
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
        costImages = listOf("x12256810", "x12256820", "x12256830", "x12256840"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(28.0, 30.0, 32.0, 34.0, 36.0, 40.0, 44.0, 48.0, 52.0),
                productionCopies = 1,
            ),
            SkillSeries(
                label = "二转一轮",
                values = skillValues(56.0, 60.0, 64.0, 68.0, 72.0, 80.0, 88.0, 96.0, 104.0),
                productionCopies = 2,
            ),
        ),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11230024", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1123002e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1123002f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12256810", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256820", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256830", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256840", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611148", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612148", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621148", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622148", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623148", decompose = 3, exchange = 0),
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

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 产能增幅槽：炎焱兔 / 防萤草灯笼二转。
    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
