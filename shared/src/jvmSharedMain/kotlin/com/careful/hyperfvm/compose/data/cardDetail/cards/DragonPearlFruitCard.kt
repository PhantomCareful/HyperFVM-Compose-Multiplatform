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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 龙珠果：生肖卡（炸弹I类/持续型/B.攻击跟随自身）。
 *
 * 形态：龙珠果 → 烈火龙珠果（火焰伤害附加几率定身）→ 燃爆龙珠果（5 颗触发全屏火焰风暴）；
 * 不转强烈灼烧周围的鼠军，集齐 7 颗可以触发全屏火焰风暴。星级曲线（0~16 星），只有一条
 * 攻击力曲线；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」。
 * 凭证一栏留空。分解兑换的货币是「生肖宝珠」。没有食神谱、图鉴与真爱结晶。「攻击范围」
 * 与「火焰风暴」取自转职说明，「一转」取自附加说明的 🎯 定身小节（「一转后，10%定身1.5秒」，
 * 与转职说明「一转后10%定身1.5秒」一致），都记进 [traits]。附加说明从 🤔 小节起原样记进
 * [notes]：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：以自身为中心持续灼烧周围鼠军（附加说明的常驻型·固定间隔攻击，
 * [AttackRoutes.PersistentSelf]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：二转（燃爆龙珠果）是金卡巴德尔神使的合成材料（[relatedGoldenCard]）；
 * 没有对应融合卡。
 */
internal object DragonPearlFruitCard : DefenseCard {

    override val id: String = "x11122080"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "龙珠果",
            image = "x11122080",
            stage = CardStage.Base,
            ability = "强烈灼烧周围的鼠军，集齐7颗可以触发全屏火焰风暴",
        ),
        CardForm(
            name = "烈火龙珠果",
            image = "x1112208e",
            stage = CardStage.First,
            ability = "火焰伤害附加几率定身",
        ),
        CardForm(
            name = "燃爆龙珠果",
            image = "x1112208f",
            stage = CardStage.Second,
            ability = "5颗触发全屏火焰风暴",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "300",
        cooldown = "技能可提升",
        category = "炸弹I类/持续型/B.攻击跟随自身",
        energy = "385",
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
                        273.0, 351.0, 429.0, 468.0, 585.0, 702.0, 819.0, 975.0,
                        1131.0, 1287.0, 1482.0, 1677.0, 1872.0, 2067.0, 2262.0, 2457.0,
                        2652.0,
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
            58.0, 55.0, 52.0, 47.0, 42.0, 37.0, 32.0, 27.0,
            22.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12263110", "x12263120", "x12263130", "x12263140"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122080", decompose = 8, exchange = 69),
            DecomposeEntry(image = "x1112208e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112208f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12263110", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12263120", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12263130", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12263140", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611221", decompose = 12, exchange = 99),
            DecomposeEntry(image = "x13612221", decompose = 12, exchange = 99),
            DecomposeEntry(image = "x13621221", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622221", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623221", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」「火焰风暴」取自转职说明，「一转」取自附加说明的 🎯 定身小节
    // （与转职说明「一转后10%定身1.5秒」一致）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3"),
        CardTrait(title = "攻击间隔", content = "2秒"),
        CardTrait(title = "一转", content = "攻击附带定身效果，10%概率定身1.5秒"),
        CardTrait(title = "火焰风暴", content = "每集齐7/7/5个龙珠果造成全屏900灰烬爆炸，爆炸后消失"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；两个小节之间不空行。
    override val notes: String = """
        ## 攻击目标
        - 常驻型：指常驻在场攻击
        - 时效型：指持续时间结束或攻击次数用尽后消失

        |在场类型|攻击类型|
        |:----:|:----:|
        |常驻型|固定间隔攻击|

        - 😀表示任意状态下均可直接攻击
        - 🏮/🚧表示幽灵显形后或非主流被拦截后可攻击
        - 🤬表示任意状态下均不可攻击

        |老鼠类型|是否攻击|
        |:----:|:----:|
        |陆军|😀|
        |地鼠|😀|
        |潜水|😀|
        |空军|😀|
        |幽灵鼠|🤬|
        |神风幽灵|🤬|
        |加速幽灵1|🤬|
        |加速幽灵2|🤬|
        |深渊幽灵|😀|
        |非主流|🤬|
        |变异非主流|🤬|
        |熊孩子|🤬|
        |变异熊孩子|😀|
        |电流骷髅|😀|
        |深渊骷髅|😀|
    """.trimIndent()

    // 相关卡片：二转（燃爆龙珠果）是金卡「巴德尔神使」的原材料之一；反向入口用金卡的
    // 不转形态；写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(BalderEnvoyCard)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentSelf
}
