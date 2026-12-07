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
 * 钱罐猪：生肖卡，产能类/储能产火，CSV `card_data_4.csv` 的「钱罐猪」一行。
 *
 * 形态：钱罐猪 → 彩晶钱罐猪 → 招财钱罐猪。
 * 星级曲线是「储能比例」的百分比（5% → 35%），不参与产火增幅计算，只作展示。
 * 技能提升的是冷却时间，但满级也是 90 秒——CSV 的附加说明写着「技能无效果」。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 没有真爱结晶与食神谱；储能上限与附加说明收在人话解释与附加说明里。
 */
internal object PiggyBankCard : DefenseCard {

    override val id: String = "x11120160"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "钱罐猪",
            image = "x11120160",
            stage = CardStage.Base,
            ability = "额外储存当前生产火苗的百分比，被老鼠啃坏后爆出全部火苗",
        ),
        CardForm(
            name = "彩晶钱罐猪",
            image = "x1112016e",
            stage = CardStage.First,
            ability = "被咬破后产生单格爆炸伤害",
        ),
        CardForm(
            name = "招财钱罐猪",
            image = "x1112016f",
            stage = CardStage.Second,
            ability = "额外储存火苗上限量提高",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "2",
        cooldown = "技能可提升",
        category = "产能类/储能产火",
        energy = "75",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，百分比按文本原样展示。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "储能比例",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "储能比例",
                    kind = StatKind.Other,
                    values = texts(
                        "5%", "6%", "7%", "8%", "9%", "10%", "11%", "12%",
                        "13%", "15%", "17%", "19%", "22%", "25%", "28%", "31%",
                        "35%",
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N；数值九级恒 90 秒（技能无效果）。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(90.0, 90.0, 90.0, 90.0, 90.0, 90.0, 90.0, 90.0, 90.0),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        // CSV 没记技能书图，用分解表里的四本技能书。
        costImages = listOf("x12244810", "x12244820", "x12244830", "x12244840"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120160", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1112016e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112016f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12244810", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12244820", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12244830", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x12244840", decompose = 32, exchange = 96),
            DecomposeEntry(image = "x13611128", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612128", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621128", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622128", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623128", decompose = 16, exchange = 48),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "储能上限", content = "1000/1000/3000"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，猪年生肖卡收集点≥36可激活",
    )

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 技能无效果😅😅😅
        - 一转的效果只有二转才有😅😅😅
        - 消失产生的爆炸为单格灰烬爆炸
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
