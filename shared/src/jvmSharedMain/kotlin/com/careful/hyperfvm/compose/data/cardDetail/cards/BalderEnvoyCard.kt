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
 * 巴德尔神使：金卡（炸弹I类/持续型/B.攻击跟随自身）。
 *
 * 形态：巴德尔神使 → 巴德尔圣神（三转：放置黑暗神时部分光明神产生光影爆炸）→
 * 光明神·巴德尔（四转：黑暗神存在时光影爆炸效果和圣光威力提升）→ 至尊光明神
 * （终转：光影爆炸和圣光效果增强，至尊黑暗神解锁爆炸输出）。四个形态的能力按现行游戏文案
 * 录入：不转改为「每隔一段时间在自身周围召唤5×5格圣光攻击范围内鼠军」，不再提定身。
 * 星级曲线（0~16 星 + M / U），只有一条攻击力曲线。技能 Lv0~Lv8 共 9 级，标题与副标题都写
 * 「攻击间隔」。凭证一栏留空。分解兑换的货币是「神谕之石」（进化凭证 x12101a00 是真图）。
 * 食神谱记在 [cookeries]（杏仁芝麻茶：攻击力提升 65%、冷却时间减少 14 秒，按卡片数据原文照录；
 * 食神谱页数据里这张卡与黑暗神使的 14 / 30 秒写反了，以卡片数据为准）。「攻击范围」「三转」
 * 「四转」「终转」取自转职说明，记进 [traits]。真爱结晶：「光明神结晶」（0x14900120），
 * 「嵌入真爱谱中，可以加强光明神巴德尔的攻击力」→ 攻击力 ×1.01~×1.5。附加说明从 🤔 小节起
 * 原样记进 [notes]：保留「附加说明」小节，「攻击目标」里带「在场类型 / 老鼠类型」两张
 * Markdown 表格与正文 emoji，小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：以自身为中心召唤圣光按固定间隔攻击范围内鼠军（附加说明的常驻型·固定间隔攻击，
 * [AttackRoutes.PersistentSelf]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 *
 * 相关卡片：两张原材料卡（默认二转形态）——燃爆龙珠果（龙珠果）与九天皓日火龙果（火龙果）
 * （[relatedMaterials]）。
 */
internal object BalderEnvoyCard : DefenseCard {

    override val id: String = "x1112256a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "巴德尔神使",
            image = "x1112256a",
            stage = CardStage.Base,
            ability = "每隔一段时间在自身周围召唤5×5格圣光攻击范围内鼠军",
        ),
        CardForm(
            name = "巴德尔圣神",
            image = "x1112256b",
            stage = CardStage.Third,
            ability = "每放置1次黑暗神，部分光明神就产生1次光影爆炸",
        ),
        CardForm(
            name = "光明神·巴德尔",
            image = "x1112256c",
            stage = CardStage.Fourth,
            ability = "黑暗神存在时，光影爆炸效果和圣光威力提升",
        ),
        CardForm(
            name = "至尊光明神",
            image = "x1112256d",
            stage = CardStage.Final,
            ability = "光影爆炸和圣光效果增强，至尊黑暗神解锁爆炸输出",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "21",
        category = "炸弹I类/持续型/B.攻击跟随自身",
        energy = "395",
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
                        12.0, 14.0, 16.0, 18.0, 20.0, 25.0, 30.0, 36.0,
                        42.0, 48.0, 54.0, 66.0, 78.0, 90.0, 102.0, 116.0,
                        132.0, 198.0, 300.0,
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
            3.5, 3.45, 3.4, 3.35, 3.3, 3.2, 3.1, 3.0,
            2.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267910", "x12267920", "x12267930", "x12267940"),
    )

    // 分解兑换：货币是「神谕之石」；进化凭证的图是真图 x12101a00。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112256a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112256b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112256c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112256d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611288", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612288", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613288", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621288", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622288", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623288", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631288", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632288", decompose = 28, exchange = 95),
            DecomposeEntry(image = "x13633288", decompose = 28, exchange = 95),
            DecomposeEntry(image = "x12101a00", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」「三转」「四转」「终转」取自转职说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "5×5/5×5/5×5/5×7"),
        CardTrait(title = "三转", content = "在放置黑暗神时，距离最近的5/7/7个光明神产生3×3/5×5/5×7范围1100/1500/2000伤害爆炸，灰烬非精英鼠"),
        CardTrait(title = "四转", content = "有黑暗神在场时造成4倍伤害"),
        CardTrait(title = "终转", content = "在有非终转/终转黑暗神在场时造成5/8倍伤害；光明神和黑暗神均为终转时，距离最近的7个光明神产生7×7范围3000伤害爆炸，灰烬非精英鼠"),
    )

    // 食神谱：名字、加成与卡图 id 取自附加说明的 😋 食神谱小节；
    // 加成原文照录，「攻击力提升65%」「冷却时间减少14秒」由计算框架解析。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "杏仁芝麻茶",
            effect = "攻击力提升65%、冷却时间减少14秒",
            image = "card_data_cookery_3_35",
        ),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：「光明神结晶」（0x14900120），「嵌入真爱谱中，可以加强光明神巴德尔的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "光明神结晶",
        image = "x14900120",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明从 🤔 小节起原样保存：保留「附加说明」小节，「攻击目标」里带「在场类型 / 老鼠类型」
    // 两张 Markdown 表格，表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；
    // 两个小节之间不空行。
    override val notes: String = """
        ## 附加说明
        - 每次攻击持续2.1秒造成10次伤害，击杀灰烬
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
        |幽灵鼠|😀|
        |神风幽灵|😀|
        |加速幽灵1|😀|
        |加速幽灵2|😀|
        |深渊幽灵|😀|
        |非主流|🤬|
        |变异非主流|🤬|
        |熊孩子|🤬|
        |变异熊孩子|🤬|
        |电流骷髅|🤬|
        |深渊骷髅|😀|
    """.trimIndent()

    // 相关卡片：两张原材料卡（默认二转形态：燃爆龙珠果、九天皓日火龙果）；写成 getter，
    // 金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(DragonPearlFruitCard, DragonFruitCard)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentSelf
}
