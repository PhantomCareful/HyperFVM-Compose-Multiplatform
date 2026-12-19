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
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 摩羯座精灵：星座卡（炸弹I类/持续型/B.攻击跟随自身）。
 *
 * 形态：只有不转「摩羯座精灵」一个形态；一转 / 二转暂未开放，只记不转形态（分解表 10 行，
 * 未开放的形态与凭证照录占位图 `card_data_x`、数值全 0）。不转对范围内造成巨大冰暴型伤害，
 * 老鼠持续减速减血，卡片存在一段时间后消失。星级曲线（0~16 星），只有一条攻击力曲线；
 * M / U 没有数据。这张卡不支持技能。凭证一栏留空。分解兑换的货币是「星座碎片」。
 * 没有食神谱、图鉴与真爱结晶（摩羯座结晶尚未上线）。「攻击范围」取自转职说明，「减速」
 * 取自附加说明的 🧊 减速小节（「减速10秒🤯」，`🤯` 只是强调标记），记进 [traits]。
 * 附加说明从 🤔 小节起原样记进 [notes]：「攻击目标」里带「在场类型 / 老鼠类型」两张
 * Markdown 表格与正文 emoji，小贴士弹层的 MarkdownText 按表格渲染。
 *
 * 售后服务：以自身为中心持续造成冰暴伤害并减速（附加说明的时效型·固定间隔攻击，
 * [AttackRoutes.PersistentSelf]），没有子弹飞行过程；拐卡名单是「无」，
 * 只挂全能槽（战旗马）。范围伤害不会被反弹，不挂反弹槽。
 */
internal object CapricornElfCard : DefenseCard {

    override val id: String = "x11130234"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "摩羯座精灵",
            image = "x11130234",
            stage = CardStage.Base,
            ability = "对范围内造成巨大冰暴型伤害，老鼠持续减速减血，卡片存在一段时间后消失！",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "2730",
        cooldown = "60",
        category = "炸弹I类/持续型/B.攻击跟随自身",
        energy = "300",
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
                        150.0, 180.0, 210.0, 240.0, 270.0, 300.0, 350.0, 400.0,
                        450.0, 500.0, 580.0, 650.0, 725.0, 800.0, 875.0, 950.0,
                        1030.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「星座碎片」。一转 / 二转暂未开放，只有不转形态；技能书与凭证
    // 照录占位图 `card_data_x`，数值全 0（卡片数据里未开放形态的两行占位行不录入）。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130234", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「攻击范围」取自转职说明，「减速」取自附加说明的 🧊 减速小节（`🤯` 只是强调标记）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3"),
        CardTrait(title = "减速", content = "攻击附带减速效果，减速10秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明从 🤔 小节起原样保存：「攻击目标」里带「在场类型 / 老鼠类型」两张 Markdown 表格，
    // 表内 emoji 与图例照旧，小贴士弹层的 MarkdownText 按表格渲染；两个小节之间不空行。
    override val notes: String = """
        ## 附加说明
        - 攻击间隔4秒，攻击5次，攻击完毕后消失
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
        |地鼠|🤬|
        |潜水|🚧|
        |空军|🚧|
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

    // 没有对应金卡与融合卡。
    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.PersistentSelf
}
