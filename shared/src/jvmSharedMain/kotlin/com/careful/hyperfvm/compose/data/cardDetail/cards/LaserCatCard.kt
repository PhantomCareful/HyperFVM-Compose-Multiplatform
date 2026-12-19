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
 * 镭射喵：生肖卡（炸弹I类/持续型/A.攻击跟随时间轴）。
 *
 * 形态：镭射喵 → 荧光镭射喵（伤害附加几率眩晕效果）→ 电音镭射喵（伤害范围扩大至 5×5）；
 * 不转放下后在一段时间内对 3×3 范围内的老鼠造成大量伤害，时间到就消失。
 * 一转能力原文写「伤害附加几率眩晕效果」，但转职说明（「一转后 15% 定身 3 秒」）与附加说明的
 * 🎯 定身小节都写「定身」，这里按定身记进 [traits]。星级曲线（0~16 星），只有一条攻击力曲线；
 * M / U 没有数据。技能 Lv0~Lv8 共 9 级。凭证一栏留空。分解兑换的货币是「生肖宝珠」。
 * 没有食神谱、图鉴与真爱结晶。附加说明从 🤔 小节起原样记进 [notes]：「攻击目标」里带
 * 「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：范围内按固定间隔持续造成伤害（附加说明的时效型·固定间隔攻击，
 * [AttackRoutes.PersistentTimeline]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：二转（电音镭射喵）是金卡黑暗神使的合成材料（[relatedGoldenCard]）。
 */
internal object LaserCatCard : DefenseCard {

    override val id: String = "x11130330"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "镭射喵",
            image = "x11130330",
            stage = CardStage.Base,
            ability = "给范围内老鼠造成大量伤害，一段时间后消失",
        ),
        CardForm(
            name = "荧光镭射喵",
            image = "x1113033e",
            stage = CardStage.First,
            ability = "伤害附加几率眩晕效果",
        ),
        CardForm(
            name = "电音镭射喵",
            image = "x1113033f",
            stage = CardStage.Second,
            ability = "伤害范围扩大至5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "2000",
        cooldown = "55",
        category = "炸弹I类/持续型/A.攻击跟随时间轴",
        energy = "325",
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
                        60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0, 200.0,
                        230.0, 260.0, 300.0, 340.0, 380.0, 420.0, 460.0, 500.0,
                        540.0,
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
            10.0, 11.0, 12.0, 13.0, 15.0, 17.0, 20.0, 23.0,
            26.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12256710", "x12256720", "x12256730", "x12256740"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130330", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1113033e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1113033f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12256710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256720", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256730", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256740", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611147", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612147", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621147", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622147", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623147", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」取自转职，「一转」取自附加说明的 🎯 定身小节（15% 定身 3 秒；
    // 卡面能力写的「眩晕」与转职说明、附加说明的「定身」不一致，按定身记）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "攻击附带定身效果，15%概率定身3秒"),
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

    // 相关卡片：二转（电音镭射喵）是金卡「黑暗神使」的原材料之一；反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(DarkEnvoyCard)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentTimeline
}
