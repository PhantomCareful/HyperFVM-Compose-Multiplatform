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
 * 罐罐牛：生肖卡，产能类/储能产火，CSV `card_data_4.csv` 的「罐罐牛」一行。
 *
 * 形态：罐罐牛 → 五香罐罐牛 → 香辣罐罐牛。
 * 星级曲线是「储能比例」的百分比（10% → 80%），不参与产火增幅计算，只作展示。
 * 技能提升的是冷却时间（85 → 50 秒）。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」。
 * 没有真爱结晶、食神谱与图鉴；储能上限与铲卡触发收在人话解释里。
 */
internal object CannedOxCard : DefenseCard {

    override val id: String = "x11120440"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "罐罐牛",
            image = "x11120440",
            stage = CardStage.Base,
            ability = "额外储存火苗，啃咬死亡后返还，并产生爆炸伤害",
        ),
        CardForm(
            name = "五香罐罐牛",
            image = "x1112044e",
            stage = CardStage.First,
            ability = "铲卡可触发卡片技能",
        ),
        CardForm(
            name = "香辣罐罐牛",
            image = "x1112044f",
            stage = CardStage.Second,
            ability = "储存上限大幅提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "产能类/储能产火",
        energy = "90",
        subCard = "差卡😡",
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
                        "10%", "11%", "12%", "13%", "14%", "15%", "16%", "17%",
                        "18%", "20%", "25%", "30%", "40%", "50%", "60%", "70%",
                        "80%",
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
        values = skillValues(85.0, 83.0, 81.0, 79.0, 77.0, 75.0, 73.0, 70.0, 50.0),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258410", "x12258420", "x12258430", "x12258440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120440", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112044e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112044f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12258410", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258420", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258430", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258440", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611170", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612170", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621170", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622170", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623170", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 两条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "储能上限", content = "1800/1800/4000"),
        CardTrait(title = "一转", content = "可铲触"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 死亡产生3×3十字灰烬
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
