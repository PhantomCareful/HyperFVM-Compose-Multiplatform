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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 芥末牛：生肖卡（炸弹II类/瞬爆型/B.生产型（火苗数量=炸死的鼠军数，某些鼹鼠不算作击杀目标））。
 *
 * 形态：芥末牛 → 微辣芥末牛（耗能降低 50）→ 辛辣芥末牛（爆炸范围 5×5）。星级曲线（0~16 星），
 * 只有一条「火苗单值」曲线（[StatKind.FireValue]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与
 * 副标题都写「冷却时间」。没有转职凭证。分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书 +
 * 一转 / 二转凭证 5 张）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明的吐槽
 * 放进劝退提示。
 *
 * 售后服务：产出方式按击杀鼠军数折算火苗，没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object MustardCowCard : DefenseCard {

    override val id: String = "x11120360"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "芥末牛",
            image = "x11120360",
            stage = CardStage.Base,
            ability = "3×3范围爆炸，秒杀老鼠变成火苗",
        ),
        CardForm(
            name = "微辣芥末牛",
            image = "x1112036e",
            stage = CardStage.First,
            ability = "耗能降低50",
        ),
        CardForm(
            name = "辛辣芥末牛",
            image = "x1112036f",
            stage = CardStage.Second,
            ability = "爆炸范围5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "技能可提升",
        category = "炸弹II类/瞬爆型/B.生产型",
        energy = "215/165/165",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「火苗单值」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗单值",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "火苗单值",
                    kind = StatKind.FireValue,
                    values = stars(
                        5.0, 5.0, 5.0, 10.0, 10.0, 10.0, 15.0, 15.0,
                        15.0, 20.0, 20.0, 20.0, 25.0, 30.0, 35.0, 40.0,
                        45.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 47.0, 44.0, 41.0, 38.0, 34.0, 30.0, 25.0,
            20.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257910", "x12257920", "x12257930", "x12257940"),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列（get_*）有数值。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120360", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x1112036e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112036f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12257910", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12257920", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12257930", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12257940", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611166", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612166", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621166", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13622166", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13623166", decompose = 16, exchange = 84),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "3×3/3×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 劝退提示：原附加说明的「🤬吐槽」小节，`**重点**` 会渲染成粗体。
    override val warning: String =
        "不是为了介绍什么特性，咱就是说这东西16星火苗单值还比不过 **10周年烟花** 真的看得下去吗？"

    override val notes: String = """
        ## 附加说明
        - 火苗数 = 炸死的鼠军数（某些鼹鼠不算作击杀目标）
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
