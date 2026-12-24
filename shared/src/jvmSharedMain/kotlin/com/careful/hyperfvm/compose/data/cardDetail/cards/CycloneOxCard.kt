package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 旋风牛：生肖卡（强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物））。
 *
 * 形态：旋风牛（吹走全屏特定空中老鼠）→ 强压旋风牛（一转，附加吹走全屏老鼠产生的障碍）→
 * 极速旋风牛（二转，不需要格子；卡图 id 前缀是 x1132037f）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证；分解兑换用生肖卡模板，货币是「生肖宝珠」（本体 8/32/80、一转凭证分解 12、
 * 二转凭证分解 16，4 本技能书是占位图 `card_data_x`；本体首行兑换列照录 42，
 * 一转两张凭证兑换列照录 63、二转三张凭证兑换列照录 84，其余全 0 照录）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]。
 *
 * 附加说明保存在 [notes]：只有「能被吹走的老鼠名单」一节，带一张 10 行的 Markdown 表格
 * （表内文字照原样保存，小贴士弹层的 MarkdownText 按表格渲染）。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CycloneOxCard : DefenseCard {

    override val id: String = "x11120370"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "旋风牛",
            image = "x11120370",
            stage = CardStage.Base,
            ability = "吹走全屏特定空中老鼠",
        ),
        CardForm(
            name = "强压旋风牛",
            image = "x1112037e",
            stage = CardStage.First,
            ability = "附加吹走全屏老鼠产生的障碍",
        ),
        CardForm(
            name = "极速旋风牛",
            image = "x1132037f",
            stage = CardStage.Second,
            ability = "不需要格子",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物）",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        40.0, 39.0, 38.0, 37.0, 36.0, 35.0, 34.0, 33.0,
                        32.0, 30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 17.0,
                        14.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，本体首行与凭证的兑换列照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120370", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x1112037e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1132037f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611165", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612165", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621165", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13622165", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13623165", decompose = 16, exchange = 84),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "全屏"),
        CardTrait(title = "一转", content = "吹风可铲触"),
        CardTrait(title = "二转", content = "不占格子"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明：「能被吹走的老鼠名单」带 Markdown 表格（表内文字照原样保存，
    // 小贴士弹层的 MarkdownText 按表格渲染）。
    override val notes: String = """
        ## 能被吹走的老鼠名单

        |老鼠|
        |:----:|
        |滑翔鼠|
        |飞行路障鼠|
        |废品飞兵鼠|
        |伞兵鼠|
        |神风滑翔鼠|
        |机械投弹鼠|
        |飞行喷火鼠|
        |虫洞（虫洞鼠召唤）|
        |东风鼠|
        |魔豆鼠|
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
