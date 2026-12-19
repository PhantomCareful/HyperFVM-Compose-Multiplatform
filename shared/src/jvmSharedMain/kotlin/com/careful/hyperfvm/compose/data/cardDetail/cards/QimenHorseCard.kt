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
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 奇门马：生肖卡（炸弹I类/持续型/C.固定轨迹类）。
 *
 * 形态：奇门马 → 玄妙奇门马（威力和攻击频率提升）→ 神术奇门马（解锁强力阵法，附加死亡灰烬效果）；
 * 不转召唤固定轨迹阵法持续伤害老鼠，卡片数量可以升级阵型。星级曲线（0~16 星），
 * 「不转 / 一转」两条攻击力行分别对应不转与一转形态；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 标题与副标题都写「冷却时间」。凭证一栏留空。分解兑换的货币是「生肖宝珠」，两组数量全是 0
 * （游戏里还没上架），照录 12 行。没有食神谱、图鉴与真爱结晶。「攻击范围」「攻击间隔」
 * 「二转」取自转职说明（攻击间隔 1.5秒/1秒/1秒，二转后击杀灰烬），记进 [traits]。
 * 附加说明从第一个 🤔 小节起原样记进 [notes]：阵法说明带四张 9×7 布阵表格，攻击目标带
 * 「在场类型 / 老鼠类型」两张表格与正文 emoji（深渊幽灵的 🏮 原文加粗，照录）。
 *
 * 售后服务：阵法固定在轨迹格上持续伤害（附加说明的常驻型·固定间隔攻击，
 * [AttackRoutes.FixedPath]），没有子弹飞行过程；拐卡名单是「固定轨迹增幅卡」，
 * 挂固定轨迹槽（[fixedPathSlot]，音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）。
 * 阵法不会被反弹，不挂反弹槽。
 */
internal object QimenHorseCard : DefenseCard {

    override val id: String = "x11122850"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "奇门马",
            image = "x11122850",
            stage = CardStage.Base,
            ability = "召唤固定轨迹阵法持续伤害老鼠，卡片数量可以升级阵型",
        ),
        CardForm(
            name = "玄妙奇门马",
            image = "x1112285e",
            stage = CardStage.First,
            ability = "威力和攻击频率提升",
        ),
        CardForm(
            name = "神术奇门马",
            image = "x1112285f",
            stage = CardStage.Second,
            ability = "解锁强力阵法，附加死亡灰烬效果",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "炸弹I类/持续型/C.固定轨迹类",
        energy = "270",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「不转 / 一转」两条攻击力曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        75.0, 90.0, 105.0, 130.0, 150.0, 170.0, 190.0, 240.0,
                        290.0, 340.0, 400.0, 460.0, 520.0, 580.0, 650.0, 720.0,
                        820.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        97.0, 117.0, 136.0, 169.0, 195.0, 221.0, 247.0, 312.0,
                        377.0, 442.0, 520.0, 598.0, 676.0, 754.0, 845.0, 936.0,
                        1066.0,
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
            15.0, 14.5, 14.0, 13.0, 12.0, 11.0, 10.0, 9.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12297210", "x12297220", "x12297230", "x12297240"),
    )

    // 分解兑换：货币是「生肖宝珠」；两组数量全是 0，照录 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122850", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112285e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112285f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12297210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12297220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12297230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12297240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611327", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612327", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621327", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622327", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623327", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」「攻击间隔」「二转」取自转职说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击间隔", content = "1.5秒/1秒/1秒"),
        CardTrait(title = "二转", content = "击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从第一个 🤔 小节起原样保存：「阵法说明」带四张 9×7 布阵表格，「攻击目标」里带
    // 「在场类型 / 老鼠类型」两张 Markdown 表格，表内 emoji 与图例照旧（深渊幽灵的 🏮 原文
    // 加粗，照录），小贴士弹层的 MarkdownText 按表格渲染。
    override val notes: String = """
        ## 阵法说明
        - 在场1-7个时：布阵第1、5、9列的中间3格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1||||||||||
        |2||||||||||
        |3|🐎||||🐎||||🐎|
        |4|🐎||||🐎||||🐎|
        |5|🐎||||🐎||||🐎|
        |6||||||||||
        |7||||||||||

        - 在场8-14个时：布阵第1、5、9列的中间5格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1||||||||||
        |2|🐎||||🐎||||🐎|
        |3|🐎||||🐎||||🐎|
        |4|🐎||||🐎||||🐎|
        |5|🐎||||🐎||||🐎|
        |6|🐎||||🐎||||🐎|
        |7||||||||||

        - 在场超过14个时：布阵第1、3、5、7、9列的中间5格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1||||||||||
        |2|🐎||🐎||🐎||🐎||🐎|
        |3|🐎||🐎||🐎||🐎||🐎|
        |4|🐎||🐎||🐎||🐎||🐎|
        |5|🐎||🐎||🐎||🐎||🐎|
        |6|🐎||🐎||🐎||🐎||🐎|
        |7||||||||||

        - 在场超过21个且二转数量≥1时：布阵第1、3、5、7、9整列

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1|🐎||🐎||🐎||🐎||🐎|
        |2|🐎||🐎||🐎||🐎||🐎|
        |3|🐎||🐎||🐎||🐎||🐎|
        |4|🐎||🐎||🐎||🐎||🐎|
        |5|🐎||🐎||🐎||🐎||🐎|
        |6|🐎||🐎||🐎||🐎||🐎|
        |7|🐎||🐎||🐎||🐎||🐎|

        ## 附加说明
        - 可被固定轨迹增幅卡&战旗马&增伤宝石增幅阵法所在格
        - 阵法范围不受卡片位置影响
        - 攻击力、频率、阵法均取最高值
        - 最终攻击力 = 单个最高攻击力 × 在场任意形态相应卡数量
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
        |空军|🤬|
        |幽灵鼠|🏮|
        |神风幽灵|🏮|
        |加速幽灵1|🏮|
        |加速幽灵2|🏮|
        |深渊幽灵|**🏮**|
        |非主流|🚧|
        |变异非主流|🚧|
        |熊孩子|🚧|
        |变异熊孩子|🚧|
        |电流骷髅|🚧|
        |深渊骷髅|🚧|
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 阵法不会被反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
