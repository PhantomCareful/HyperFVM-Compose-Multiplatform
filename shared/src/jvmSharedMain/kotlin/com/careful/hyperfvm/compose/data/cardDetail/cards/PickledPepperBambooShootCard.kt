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
 * 泡椒春笋：普通卡（炸弹I类/持续型/B.攻击跟随自身）。
 *
 * 形态：泡椒春笋 → 火辣泡椒笋（笋子存在时间延长）→ 望乡泡椒笋（笋子生长范围扩大到 3×5）；
 * 不转准备一段时间之后，可以长出穿刺老鼠的春笋。星级曲线（0~16 星），只有一条攻击力曲线；
 * M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「准备时间」。这张卡没有分解兑换
 * 数据，分解一栏留空；转职凭证按价格与解锁层数拆分（一转 80/80 层对应 A/B 两件，
 * 二转 135/135/135 层对应 A/B/C 三件）。没有食神谱、图鉴与真爱结晶。「攻击范围」「持续时间」
 * 取自转职说明，记进 [traits]。附加说明从 🤔 小节起原样记进 [notes]：「攻击目标」里带
 * 「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，小贴士弹层的 MarkdownText 按表格
 * 渲染；正文的 `**攻击力**` 粗体标记照旧保留。
 *
 * 售后服务：准备时间结束后长出春笋穿刺老鼠（附加说明的时效型·有目标才攻击，
 * [AttackRoutes.PersistentSelf]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。伤害不会被反弹，不挂反弹槽。
 */
internal object PickledPepperBambooShootCard : DefenseCard {

    override val id: String = "x11122920"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "泡椒春笋",
            image = "x11122920",
            stage = CardStage.Base,
            ability = "准备一段时间之后，可以长出穿刺老鼠的春笋",
        ),
        CardForm(
            name = "火辣泡椒笋",
            image = "x1112292e",
            stage = CardStage.First,
            ability = "笋子存在时间延长",
        ),
        CardForm(
            name = "望乡泡椒笋",
            image = "x1112292f",
            stage = CardStage.Second,
            ability = "笋子生长范围扩大到3×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "炸弹I类/持续型/B.攻击跟随自身",
        energy = "210",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条攻击力曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 700.0,
                        800.0, 900.0, 1000.0, 1100.0, 1200.0, 1400.0, 1700.0, 2000.0,
                        2500.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "准备时间",
        detail = "准备时间",
        values = skillValues(
            6.5, 6.3, 6.1, 5.9, 5.7, 5.5, 5.3, 5.0,
            3.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0510", "x122a0520", "x122a0530", "x122a0540"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3500",
            totalPrice = "7000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611335", layer = "80"),
                TransferCertificatePiece(image = "x13612335", layer = "80"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "9000",
            totalPrice = "27000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621335", layer = "135"),
                TransferCertificatePiece(image = "x13622335", layer = "135"),
                TransferCertificatePiece(image = "x13623335", layer = "135"),
            ),
        ),
    )

    // 人话解释：「攻击范围」「持续时间」取自转职说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/3×5"),
        CardTrait(title = "持续时间", content = "攻击5次或持续45/90/90秒后消失"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，粗体标记照旧，小贴士弹层的 MarkdownText 按表格渲染；
    // 两个小节之间不空行。
    override val notes: String = """
        ## 附加说明
        - 攻击间隔2秒，共5次
        - 不占格子
        - 准备时间结束后对陆、地精英鼠造成 **攻击力** 伤害，直接秒杀击飞陆地非精英鼠
        ## 攻击目标
        - 常驻型：指常驻在场攻击
        - 时效型：指持续时间结束或攻击次数用尽后消失

        |在场类型|攻击类型|
        |:----:|:----:|
        |时效型|有目标才攻击|

        - 😀表示任意状态下均可直接攻击
        - 🏮/🚧表示幽灵显形后或非主流被拦截后可攻击
        - 🤬表示任意状态下均不可攻击

        |老鼠类型|是否攻击|
        |:----:|:----:|
        |陆军|😀|
        |地鼠|😀|
        |潜水|😀|
        |空军|🤬|
        |幽灵鼠|😀|
        |神风幽灵|😀|
        |加速幽灵1|😀|
        |加速幽灵2|😀|
        |深渊幽灵|😀|
        |非主流|😀|
        |变异非主流|😀|
        |熊孩子|😀|
        |变异熊孩子|😀|
        |电流骷髅|😀|
        |深渊骷髅|😀|
    """.trimIndent()

    // 没有对应金卡与融合卡。
    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentSelf
}
