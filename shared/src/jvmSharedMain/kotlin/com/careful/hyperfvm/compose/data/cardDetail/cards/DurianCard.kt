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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 榴莲：普通卡（炸弹I类/持续型/A.攻击跟随时间轴）。
 *
 * 形态：榴莲 → 雪山榴莲（增加范围减速效果）→ 冰河世纪榴莲（范围扩大至 5×5 格）；
 * 不转放下后在一段时间内对 3×3 范围内的老鼠持续造成伤害，时间到就消失
 * （能力原文「范围内的老鼠在都会受到超强力持续伤害」多一个「在」字，照录）。
 * 星级曲线（0~16 星），只有一条攻击力曲线；M / U 没有数据。技能 Lv0~Lv8 共 9 级。
 * 这张卡没有分解兑换数据，分解一栏留空；没有食神谱、图鉴与真爱结晶。
 * 「攻击范围」来自转职，「一转后，减速 4 秒🤯」取自附加说明的 🧊 减速小节
 * （`🤯` 只是强调标记），记进 [traits]。附加说明从 🤔 小节起原样记进 [notes]：
 * 「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：范围内按固定间隔持续造成伤害（附加说明的时效型·固定间隔攻击，
 * [AttackRoutes.PersistentTimeline]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：二转冰河世纪榴莲既是金卡黑暗神使的合成材料（[relatedGoldenCard]），
 * 也是融合卡刺梨烧烤盘深度融合的材料（[relatedFusionCard]），两边通过「相关卡片」互跳。
 */
internal object DurianCard : DefenseCard {

    override val id: String = "x11130210"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "榴莲",
            image = "x11130210",
            stage = CardStage.Base,
            ability = "范围内的老鼠在都会受到超强力持续伤害，一段时间后消失",
        ),
        CardForm(
            name = "雪山榴莲",
            image = "x1113021e",
            stage = CardStage.First,
            ability = "增加范围减速效果",
        ),
        CardForm(
            name = "冰河世纪榴莲",
            image = "x1113021f",
            stage = CardStage.Second,
            ability = "范围扩大至5×5格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1820",
        cooldown = "90",
        category = "炸弹I类/持续型/A.攻击跟随时间轴",
        energy = "375",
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
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 270.0, 310.0, 350.0, 390.0, 430.0, 470.0,
                        510.0,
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
        costImages = listOf("x12240210", "x12240220", "x12240230", "x12240240"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」取自转职，「一转」取自附加说明的 🧊 减速小节（`🤯` 只是强调标记）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "攻击附带减速效果，减速4秒"),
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

    // 相关卡片：二转冰河世纪榴莲既是金卡「黑暗神使」的原材料之一，也是融合卡「刺梨烧烤盘」
    // 深度融合的材料（对应融合形态冰榴莲烤盘）；写成 getter，金卡、融合卡与原材料互相引用，
    // 初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(DarkEnvoyCard) +
            relatedFusionCard(CactusGrillCard, CardStage.FusionDeep)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentTimeline
}
