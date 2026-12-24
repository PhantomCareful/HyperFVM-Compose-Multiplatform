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
 * 火龙果：普通卡（炸弹I类/持续型/B.攻击跟随自身）。
 *
 * 形态：火龙果 → 炎阳火龙果（增加范围对空效果）→ 九天皓日火龙果（范围扩大至 5×5 格）；
 * 不转放下后在 12 秒内每隔一定时间对范围内老鼠造成强力火焰爆炸伤害。星级曲线（0~16 星），
 * 只有一条攻击力曲线；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」。
 * 这张卡没有分解兑换数据，分解一栏留空；凭证一栏留空（卡片数据写「无」，道具表里虽有
 * 对应凭证图，但没有价格与解锁层数）。没有食神谱、图鉴与真爱结晶。「攻击范围」与「一转」
 * 取自转职说明（一转后追加对空），记进 [traits]。附加说明从 🤔 小节起原样记进 [notes]：
 * 「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：范围内按固定间隔持续造成火焰爆炸伤害（附加说明的时效型·固定间隔攻击，
 * [AttackRoutes.PersistentSelf]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：二转（九天皓日火龙果）是金卡巴德尔神使的合成材料（[relatedGoldenCard]），
 * 同时参与融合卡「火炉菠萝面包」的深度融合（[relatedFusionCard]），两条入口都列出。
 */
internal object DragonFruitCard : DefenseCard {

    override val id: String = "x11130220"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "火龙果",
            image = "x11130220",
            stage = CardStage.Base,
            ability = "范围内的老鼠在12秒内每隔一定时间受到强力火焰爆炸伤害",
        ),
        CardForm(
            name = "炎阳火龙果",
            image = "x1113022e",
            stage = CardStage.First,
            ability = "增加范围对空效果",
        ),
        CardForm(
            name = "九天皓日火龙果",
            image = "x1113022f",
            stage = CardStage.Second,
            ability = "范围扩大至5×5格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1820",
        cooldown = "技能可提升",
        category = "炸弹I类/持续型/B.攻击跟随自身",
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
                        210.0, 270.0, 330.0, 360.0, 450.0, 540.0, 630.0, 750.0,
                        870.0, 990.0, 1140.0, 1290.0, 1440.0, 1590.0, 1740.0, 1890.0,
                        1890.0,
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
            60.0, 58.0, 56.0, 54.0, 51.0, 48.0, 41.0, 34.0,
            27.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12240310", "x12240320", "x12240330", "x12240340"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 卡片数据的凭证信息写「无」，凭证一栏留空（道具表里有对应凭证图，但没有价格与解锁层数）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」与「一转」取自转职说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "追加空中"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；两个小节之间不空行。
    override val notes: String = """
        ## 附加说明
        - 攻击间隔4秒，共3次，攻击完毕后消失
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
        |空军|一转后😀|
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

    // 相关卡片：二转（九天皓日火龙果）是金卡「巴德尔神使」的原材料之一，同时参与融合卡
    // 「火炉菠萝面包」的深度融合；写成 getter，金卡、融合卡与原材料互相引用，初始化值会在
    // object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(BalderEnvoyCard) +
            relatedFusionCard(FurnacePineappleBreadCard, CardStage.FusionDeep)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentSelf
}
