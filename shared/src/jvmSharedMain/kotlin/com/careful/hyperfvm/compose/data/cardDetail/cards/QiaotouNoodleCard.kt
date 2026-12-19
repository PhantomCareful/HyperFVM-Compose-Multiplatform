package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 桥头米线：普通卡（炸弹I类/持续型/B.攻击跟随自身）。
 *
 * 形态：桥头米线 → 灵泉桥头米线（啃咬反伤）→ 金汤桥头米线（伤害大幅提高）；不转连接并净化
 * 范围内 1 根龙柱，同时伤害范围内路过的老鼠。星级曲线（0~16 星），大标题写「攻击力(不转、二转)」，
 * 「不转攻击力」「二转攻击力」两条曲线分别对应不转与二转；一转沿用不转的数值。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「攻击间隔」。这张卡没有分解兑换数据，分解一栏留空；
 * 转职凭证按价格与解锁层数拆分（一转 55/55 层对应 A/B 两件，二转 80/80/80 层对应 A/B/C 三件）。
 * 没有食神谱、图鉴与真爱结晶。转职说明一栏写「无」，「一转：啃咬反伤」取自形态能力，记进
 * [traits]；二转「伤害大幅提高」由二转攻击力行体现，不单列条目。附加说明从 🤔 小节起
 * 原样记进 [notes]：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：连接龙柱时伤害范围内路过的老鼠（附加说明的常驻型·有目标才攻击，
 * [AttackRoutes.PersistentSelf]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。伤害不会被反弹，不挂反弹槽。
 */
internal object QiaotouNoodleCard : DefenseCard {

    override val id: String = "x11122870"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "桥头米线",
            image = "x11122870",
            stage = CardStage.Base,
            ability = "连接并净化范围内1根龙柱，同时伤害范围内路过的老鼠",
        ),
        CardForm(
            name = "灵泉桥头米线",
            image = "x1112287e",
            stage = CardStage.First,
            ability = "啃咬反伤",
        ),
        CardForm(
            name = "金汤桥头米线",
            image = "x1112287f",
            stage = CardStage.Second,
            ability = "伤害大幅提高",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "150",
        cooldown = "15",
        category = "炸弹I类/持续型/B.攻击跟随自身",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，大标题写「攻击力(不转、二转)」，两条曲线分别写进行行小标题；
    // 一转沿用不转的数值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        42.0, 50.0, 58.0, 66.0, 82.0, 98.0, 114.0, 138.0,
                        162.0, 186.0, 220.0, 270.0, 320.0, 370.0, 420.0, 470.0,
                        550.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        54.0, 65.0, 75.0, 85.0, 106.0, 127.0, 148.0, 179.0,
                        210.0, 241.0, 286.0, 351.0, 416.0, 481.0, 546.0, 611.0,
                        715.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.1, 2.05, 2.0, 1.95, 1.9, 1.85, 1.8, 1.7,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0010", "x122a0020", "x122a0030", "x122a0040"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1300",
            totalPrice = "2600",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611330", layer = "55"),
                TransferCertificatePiece(image = "x13612330", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "4000",
            totalPrice = "12000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621330", layer = "80"),
                TransferCertificatePiece(image = "x13622330", layer = "80"),
                TransferCertificatePiece(image = "x13623330", layer = "80"),
            ),
        ),
    )

    // 人话解释：「一转」取自形态能力；二转「伤害大幅提高」由二转攻击力行体现，不单列条目。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "啃咬反伤"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；两个小节之间不空行。
    override val notes: String = """
        ## 附加说明
        - 范围内有老鼠才会攻击
        - 连接5×5范围内的1个龙柱，放置2个桥头米线连接同一个龙柱才可净化龙柱
        ## 攻击目标
        - 常驻型：指常驻在场攻击
        - 时效型：指持续时间结束或攻击次数用尽后消失

        |在场类型|攻击类型|
        |:----:|:----:|
        |常驻型|有目标才攻击|

        - 😀表示任意状态下均可直接攻击
        - 🏮/🚧表示幽灵显形后或非主流被拦截后可攻击
        - 🤬表示任意状态下均不可攻击

        |老鼠类型|是否攻击|
        |:----:|:----:|
        |陆军|😀|
        |地鼠|🤬|
        |潜水|🤬|
        |空军|🤬|
        |幽灵鼠|🏮|
        |神风幽灵|🏮|
        |加速幽灵1|🏮|
        |加速幽灵2|🏮|
        |深渊幽灵|🏮|
        |非主流|🚧|
        |变异非主流|🚧|
        |熊孩子|🚧|
        |变异熊孩子|🚧|
        |电流骷髅|🚧|
        |深渊骷髅|🚧|
    """.trimIndent()

    // 没有对应金卡与融合卡。
    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentSelf
}
