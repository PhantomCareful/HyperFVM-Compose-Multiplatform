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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.texts
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 烈火虎：生肖卡，产能类/储能产火，CSV `card_data_4.csv` 的「烈火虎」一行。
 *
 * 形态：烈火虎 → 煤气烈火虎 → 燃油烈火虎。
 * 星级曲线有两条：储能比例（12% → 85%）与产火间隔（25 → 9 秒），拆成两个数据块，
 * 产火间隔那块才能吃到太阳饼的减秒。
 * 技能提升的是冷却时间（55 → 30 秒）。
 * 火苗产量固定（单朵 35，不转 1 朵 / 一转、二转各 2 朵）：挂产能增幅槽，人话解释里的
 * 「单朵35」按产火公式算增幅后的单值（结晶、食神谱、炎焱兔都参与）；储能是主要功能，
 * 技能表不出增幅列，也不算一轮总产量。
 * 真爱结晶按 CSV 的说明保留（生产型固定加值）；分解货币是「生肖宝珠」。
 */
internal object BlazeTigerCard : DefenseCard {

    override val id: String = "x11120740"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "烈火虎",
            image = "x11120740",
            stage = CardStage.Base,
            ability = "生产火苗，同时可以额外储存火苗并在消失后返还",
        ),
        CardForm(
            name = "煤气烈火虎",
            image = "x1112074e",
            stage = CardStage.First,
            ability = "同时生产2朵火苗",
        ),
        CardForm(
            name = "燃油烈火虎",
            image = "x1112074f",
            stage = CardStage.Second,
            ability = "储存火苗上限提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "产能类/储能产火",
        energy = "85",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star 是「储能比例、产火间隔」两行，拆成两块——产火间隔那块才吃太阳饼减秒。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "储能比例",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "储能比例",
                    kind = StatKind.Other,
                    values = texts(
                        "12%", "13%", "14%", "15%", "16%", "17%", "18%", "19%",
                        "20%", "25%", "30%", "35%", "45%", "55%", "65%", "75%",
                        "85%",
                    ),
                ),
            ),
        ),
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

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(55.0, 52.0, 49.0, 49.0, 43.0, 40.0, 37.0, 34.0, 30.0),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260810", "x12260820", "x12260830", "x12260840"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120740", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x1112074e", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x1112074f", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12260810", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260820", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260830", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260840", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611195", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13612195", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13621195", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13622195", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13623195", decompose = 6, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 三条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "储能上限", content = "1500/1500/3000"),
        // 「单朵35」是底稿，详情页按产火公式换成增幅后的单值。
        CardTrait(title = "产火朵数", content = "1/2/2，单朵35"),
        CardTrait(title = null, content = "不转即可铲触"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV additional_info 的「真爱结晶等级说明」，产火型固定加值；只展示等级表。
    override val crystal: CardCrystal = CardCrystal(
        name = "烈火虎结晶",
        image = "x14900084",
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

    override val relatedCards: List<RelatedCard> = emptyList()

    // 固定单朵产量：储能卡没有产量技能行，人话解释里的「单朵35」靠它算增幅。
    override val productionSingle: Double? = 35.0

    // 挂产能增幅槽（炎焱兔）：只用于人话解释的单朵计算，技能表不出增幅列、不算总产量。
    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
