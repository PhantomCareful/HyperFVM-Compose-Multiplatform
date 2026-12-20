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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 美味电鳗：普通卡（炸弹I类/持续型/A.攻击跟随时间轴）。
 *
 * 形态：美味电鳗 → 变异美味电鳗（伤害提升 25%）→ 霸王美味电鳗（范围扩大至 3×5）；
 * 不转放下后在一段时间内对 3×3 范围内的老鼠造成大量伤害并附带 2 秒定身，时间到就消失。
 * 星级曲线（0~16 星），「不转攻击力」「一转攻击力」两条曲线（一转为不转 ×1.25，取整）；
 * M / U 没有数据。4 星一格原表是「70 / 87」，低于 3 星的「80 / 100」，照录不改。
 * 技能 Lv0~Lv8 共 9 级。这张卡没有分解兑换数据，分解一栏留空；没有食神谱、图鉴与真爱结晶。
 * 「每次攻击定身 2 秒」取自附加说明的 🎯 定身小节，记进 [traits]。
 * 附加说明从 🤔 小节起原样记进 [notes]：「攻击目标」里带「在场类型 / 老鼠类型」两张
 * Markdown 表格与正文 emoji，小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：范围内按固定间隔持续造成伤害并定身（附加说明的时效型·固定间隔攻击，
 * [AttackRoutes.PersistentTimeline]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：没有对应金卡；二转（霸王美味电鳗）是融合卡「脆心死神大炮」（融合形态
 * 「霸王死神大炮」）深度融合的材料，与融合卡通过「相关卡片」互跳（[relatedFusionCard]）。
 */
internal object DeliciousEelCard : DefenseCard {

    override val id: String = "x11130230"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "美味电鳗",
            image = "x11130230",
            stage = CardStage.Base,
            ability = "范围内老鼠受到大量伤害，并产生2秒的定身。一段时间后消失",
        ),
        CardForm(
            name = "变异美味电鳗",
            image = "x1113023e",
            stage = CardStage.First,
            ability = "伤害提升25%",
        ),
        CardForm(
            name = "霸王美味电鳗",
            image = "x1113023f",
            stage = CardStage.Second,
            ability = "范围扩大至3×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "2000",
        cooldown = "60",
        category = "炸弹I类/持续型/A.攻击跟随时间轴",
        energy = "325",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「不转攻击力」「一转攻击力」两条曲线（一转为不转 ×1.25，取整）；
    // M / U 没有数据。4 星一格原表是 70 / 87，低于 3 星的 80 / 100，照录不改。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 70.0, 80.0, 70.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 270.0, 310.0, 350.0, 390.0, 430.0, 470.0,
                        520.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        75.0, 87.0, 100.0, 87.0, 125.0, 150.0, 175.0, 212.0,
                        250.0, 287.0, 337.0, 387.0, 437.0, 487.0, 537.0, 587.0,
                        650.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            10.0, 11.0, 12.0, 13.0, 15.0, 17.0, 22.0, 27.0,
            32.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12244310", "x12244320", "x12244330", "x12244340"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」取自转职，「定身」取自附加说明的 🎯 定身小节（每次攻击定身 2 秒）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/3×5"),
        CardTrait(title = "定身", content = "攻击附带定身效果，定身2秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；两个小节之间不空行。
    override val notes: String = """
        ## 附加说明
        - 攻击间隔1秒
        ## 攻击目标
        - 常驻型：指常驻在场攻击
        - 时效型：指持续时间结束或攻击次数用尽后消失

        |在场类型|攻击类型|
        |:----:|:----:|
        |时效型|固定间隔攻击|

        - 😀表示任意状态下均可直接攻击
        - 🏮/🚧表示幽灵显形后或非主流被拦截后可攻击
        - 🤬表示任意状态下均不可攻击

        |老鼠类型|是否攻击|
        |:----:|:----:|
        |陆军|😀|
        |地鼠|😀|
        |潜水|😀|
        |空军|😀|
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

    // 没有对应金卡；二转（霸王美味电鳗）是融合卡脆心死神大炮深度融合的材料；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CrispyHeartDeathCannonCard, CardStage.FusionDeep)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentTimeline
}
