package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 黑暗神使：金卡（炸弹I类/持续型/A.攻击跟随时间轴）。
 *
 * 形态：黑暗神使 → 黑暗圣神（三转：攻击频率提高）→ 黑暗神·霍德尔（四转：伤害范围扩大）→
 * 至尊黑暗神（终转：连续攻击可产生超高暴击，死亡变灰烬）；不转对进入法罩内的鼠军产生
 * 大量伤害和几率定身，持续一段时间后消失。星级曲线（0~16 星 + M / U），只有一条攻击力曲线。
 * 技能 Lv0~Lv8 共 9 级。凭证一栏留空。分解兑换的货币是「神谕之石」，
 * 进化凭证的图是真图 x12100d00。
 * 食神谱记在 [cookeries]（杏仁芝麻茶：攻击力提升 65%、冷却时间减少 30 秒，按卡片数据原文照录，
 * 冷却 50 → 20 由计算框架解析；食神谱页数据里这张卡与巴德尔神使的 14 / 30 秒写反了，以卡片数据为准）。
 * 「攻击范围」「攻击间隔」取自转职，「定身」取自附加说明的 🎯 定身小节，「终转」取自
 * [CardForm] 里终转的能力，都记进 [traits]。真爱结晶：「黑暗神结晶」（0x14900121），
 * 「嵌入真爱谱中，可以加强黑暗神霍德尔的攻击力」→ 攻击力 ×1.01~×1.5。附加说明从 🤔 小节起
 * 原样记进 [notes]：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格与正文 emoji，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：法罩内按固定间隔持续造成伤害并定身（附加说明的时效型·固定间隔攻击，
 * [AttackRoutes.PersistentTimeline]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：两张原材料卡（默认二转形态）——电音镭射喵与冰河世纪榴莲（[relatedMaterials]）。
 */
internal object DarkEnvoyCard : DefenseCard {

    override val id: String = "x1112203a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "黑暗神使",
            image = "x1112203a",
            stage = CardStage.Base,
            ability = "对进入法罩内的鼠军产生大量伤害和几率定身，持续一段时间后消失",
        ),
        CardForm(
            name = "黑暗圣神",
            image = "x1112203b",
            stage = CardStage.Third,
            ability = "攻击频率提高",
        ),
        CardForm(
            name = "黑暗神·霍德尔",
            image = "x1112203c",
            stage = CardStage.Fourth,
            ability = "伤害范围扩大",
        ),
        CardForm(
            name = "至尊黑暗神",
            image = "x1112203d",
            stage = CardStage.Final,
            ability = "连续攻击可产生超高暴击，死亡变灰烬",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "2000",
        cooldown = "50",
        category = "炸弹I类/持续型/A.攻击跟随时间轴",
        energy = "330",
        subCard = "好卡😀",
    )

    // 星级：0~16 星 + M / U，只有一条攻击力曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        85.0, 100.0, 115.0, 145.0, 175.0, 205.0, 235.0, 285.0,
                        325.0, 375.0, 425.0, 475.0, 525.0, 580.0, 640.0, 700.0,
                        760.0, 1160.0, 1860.0,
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
            15.0, 16.0, 17.0, 18.0, 20.0, 22.0, 26.0, 31.0,
            36.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262710", "x12262720", "x12262730", "x12262740"),
    )

    // 分解兑换：货币是「神谕之石」；进化凭证的图是真图 x12100d00。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112203a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112203b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112203c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112203d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262720", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262730", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262740", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611214", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612214", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613214", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621214", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622214", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623214", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631214", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632214", decompose = 0, exchange = 95),
            DecomposeEntry(image = "x13633214", decompose = 0, exchange = 95),
            DecomposeEntry(image = "x12100d00", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」「攻击间隔」取自转职，「定身」取自附加说明的 🎯 定身小节，
    // 「终转」取自终转形态的能力。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "5×5/5×5/5×7/5×7"),
        CardTrait(title = "攻击间隔", content = "1/0.8/0.8/0.8秒"),
        CardTrait(title = "定身", content = "攻击附带定身效果，15%概率定身3秒"),
        CardTrait(title = "终转", content = "前5次造成1/1/1.5/2/3倍伤害，之后攻击倍率等同于攻击次数，上限20倍，死亡产生灰烬效果"),
    )

    // 食神谱：名字、加成与卡图 id 取自附加说明的 😋 食神谱小节；
    // 加成原文照录，「攻击力提升65%」「冷却时间减少30秒」由计算框架解析。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "杏仁芝麻茶",
            effect = "攻击力提升65%、冷却时间减少30秒",
            image = "card_data_cookery_3_35",
        ),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：「黑暗神结晶」（0x14900121），「嵌入真爱谱中，可以加强黑暗神霍德尔的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "黑暗神结晶",
        image = "x14900121",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；两个小节之间不空行。
    override val notes: String = """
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

    // 相关卡片：两张原材料卡（默认二转形态：电音镭射喵、冰河世纪榴莲）；写成 getter，
    // 金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(LaserCatCard, DurianCard)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentTimeline
}
