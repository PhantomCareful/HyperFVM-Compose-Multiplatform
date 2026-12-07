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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.texts
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 禅心马：生肖卡，产能类/主职产火/特殊型，CSV `card_data_4.csv` 的「禅心马」一行。
 *
 * 形态：禅心马 → 一念禅心马 → 明镜禅心马。
 * 星级曲线是「返还比例」的百分比（10% → 55%），不参与产火增幅计算，只作展示。
 * 技能提升的是冷却时间（55 → 20 秒）。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表的数据全是 0。
 * 没有真爱结晶与食神谱；返还公式与上限写在附加说明里。
 */
internal object ZenHorseCard : DefenseCard {

    override val id: String = "x11390660"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "禅心马",
            image = "x11390660",
            stage = CardStage.Base,
            ability = "按照一定比例回收3×3范围内种卡消耗的火苗",
        ),
        CardForm(
            name = "一念禅心马",
            image = "x1139066e",
            stage = CardStage.First,
            ability = "清除老鼠产生的障碍物同时转化为大量火苗",
        ),
        CardForm(
            name = "明镜禅心马",
            image = "x1139066f",
            stage = CardStage.Second,
            ability = "范围扩大至5×5，同时返还卡片本身耗能",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "产能类/主职产火/特殊型",
        energy = "180",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，百分比按文本原样展示。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "返还比例",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "返还比例",
                    kind = StatKind.Other,
                    values = texts(
                        "10%", "12%", "14%", "16%", "18%", "20%", "22%", "24%",
                        "26%", "28%", "30%", "32%", "35%", "40%", "45%", "50%",
                        "55%",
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
        values = skillValues(55.0, 52.0, 49.0, 46.0, 43.0, 40.0, 35.0, 30.0, 20.0),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12290210", "x12290220", "x12290230", "x12290240"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 全部为 0，仍按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11390660", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139066e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139066f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12290210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12290220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12290230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12290240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611317", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612317", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621317", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622317", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623317", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 四条；「X转后」的形态进标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "可将障碍转化成火苗"),
        CardTrait(title = "二转", content = "返还自身耗能"),
        CardTrait(title = "返还上限", content = "1500/2300/3680"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 无需格子🥰
        - 返还计算规则：范围内卡片总耗能×返还比例+300×障碍数量+自身耗能，上限1500/2300/3680
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
