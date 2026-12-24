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
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 啵啵跳跳糖：普通卡（炸弹I类/持续型/C.固定轨迹类）。
 *
 * 形态：啵啵跳跳糖 → 香梨跳跳糖（威力提升，可伤害地下老鼠）→ 星辰跳跳糖（解锁新的轨迹）；
 * 不转召唤跳跳糖在固定轨迹持续伤害老鼠，卡片数量可升级阵型。星级曲线（0~16 星），
 * 「不转 / 一转」两条攻击力行分别对应不转与一转形态；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 标题与副标题都写「冷却时间」。这张卡没有分解兑换数据，分解一栏留空；凭证一栏留空
 * （卡片数据写「无」）。没有食神谱、图鉴与真爱结晶。「攻击间隔」与「一转」取自转职说明
 * （攻击陆军，一转追加地鼠），记进 [traits]。附加说明从第一个 🤔 小节起原样记进 [notes]：
 * 阵法说明带四张 9×7 布阵表格，攻击目标带「在场类型 / 老鼠类型」两张表格与正文 emoji。
 * 卡片数据里第四张阵型表第 3 行第 5 列的字节不是合法 UTF-8（ed bd ac），按阵型补回 🍬。
 *
 * 售后服务：跳跳糖按阵型固定在轨迹格上持续伤害（附加说明的常驻型·固定间隔攻击，
 * [AttackRoutes.FixedPath]），没有子弹飞行过程；拐卡名单是「固定轨迹增幅卡」，
 * 挂固定轨迹槽（[fixedPathSlot]，音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）。
 * 阵法不会被反弹，不挂反弹槽。
 */
internal object BoboPoppingCandyCard : DefenseCard {

    override val id: String = "x11122950"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "啵啵跳跳糖",
            image = "x11122950",
            stage = CardStage.Base,
            ability = "召唤跳跳糖在固定轨迹持续伤害老鼠，卡片数量可升级阵型",
        ),
        CardForm(
            name = "香梨跳跳糖",
            image = "x1112295e",
            stage = CardStage.First,
            ability = "威力提升，可伤害地下老鼠",
        ),
        CardForm(
            name = "星辰跳跳糖",
            image = "x1112295f",
            stage = CardStage.Second,
            ability = "解锁新的轨迹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "炸弹I类/持续型/C.固定轨迹类",
        energy = "235",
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
                        55.0, 65.0, 75.0, 90.0, 105.0, 120.0, 135.0, 170.0,
                        205.0, 240.0, 290.0, 340.0, 390.0, 470.0, 550.0, 630.0,
                        730.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        71.5, 84.5, 97.5, 117.0, 137.0, 156.0, 176.0, 221.0,
                        267.0, 312.0, 377.0, 442.0, 507.0, 611.0, 715.0, 819.0,
                        949.0,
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
            20.0, 19.0, 18.0, 17.0, 16.0, 15.0, 14.0, 12.0,
            10.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0810", "x122a0820", "x122a0830", "x122a0840"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 卡片数据的凭证信息写「无」，凭证一栏留空。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击间隔」与「一转」取自转职说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击间隔", content = "1.5秒"),
        CardTrait(title = "一转", content = "追加地鼠"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从第一个 🤔 小节起原样保存：「阵法说明」带四张 9×7 布阵表格，「攻击目标」里带
    // 「在场类型 / 老鼠类型」两张 Markdown 表格，表内 emoji 与图例照旧，小贴士弹层的
    // MarkdownText 按表格渲染。第四张阵型表第 3 行第 5 列卡片数据的字节不是合法 UTF-8，按阵型补 🍬。
    override val notes: String = """
        ## 阵法说明
        - 在场1-7个时：布阵第5列的中间3格和第9列的2、3、5、6格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1||||||||||
        |2|||||||||🍬|
        |3|||||🍬||||🍬|
        |4|||||🍬|||||
        |5|||||🍬||||🍬|
        |6|||||||||🍬|
        |7||||||||||

        - 在场8-14个时：布阵第5列的中间5格和第1、9列的2、3、5、6格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1||||||||||
        |2|🍬||||🍬||||🍬|
        |3|🍬||||🍬||||🍬|
        |4|||||🍬|||||
        |5|🍬||||🍬||||🍬|
        |6|🍬||||🍬||||🍬|
        |7||||||||||

        - 在场超过14个时：布阵第3、5、7列的中间5格和第1、9列的2、3、5、6格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1||||||||||
        |2|🍬||🍬||🍬||🍬||🍬|
        |3|🍬||🍬||🍬||🍬||🍬|
        |4|||🍬||🍬||🍬|||
        |5|🍬||🍬||🍬||🍬||🍬|
        |6|🍬||🍬||🍬||🍬||🍬|
        |7||||||||||

        - 在场超过21个且二转数量≥1时：布阵第3、5、7整列和第1、9列的1、2、3、5、6、7格

        ||1|2|3|4|5|6|7|8|9|
        |:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|:----:|
        |1|🍬||🍬||🍬||🍬||🍬|
        |2|🍬||🍬||🍬||🍬||🍬|
        |3|🍬||🍬||🍬||🍬||🍬|
        |4|||🍬||🍬||🍬|||
        |5|🍬||🍬||🍬||🍬||🍬|
        |6|🍬||🍬||🍬||🍬||🍬|
        |7|🍬||🍬||🍬||🍬||🍬|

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
        |地鼠|一转后😀|
        |潜水|😀|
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

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 阵法不会被反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
