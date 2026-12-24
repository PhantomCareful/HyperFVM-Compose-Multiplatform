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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.StatUnit
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 9周年幸运草扇：普通卡（强力辅助类/清除场地事件/B.吹风（吹走迷雾、沙尘暴或特定老鼠））。
 *
 * 形态：9周年幸运草扇（转动四叶草叶子，吹散大雾、伤害空中老鼠）→ 9周年超能扇
 * （伤害范围扩大至全屏地面鼠军（对全屏老鼠造成一次伤害））→ 9周年SSR草扇
 * （消失前发射5发全屏追踪+分裂攻击的三叶草子弹）。星级曲线（0~16 星），只有一条
 * 「吹雾时间」曲线；M / U 没有数据。这张卡不支持技能，没有分解兑换数据，也没有转职凭证；
 * 没有食神谱、图鉴与真爱结晶。转职变化拆进 [traits]（二转原文末尾重复成「子弹子弹」，
 * 人话解释只保留一个「子弹」）。「吹雾时间」不是冷却时间，不吃冷却减免，归入
 * [StatKind.Other] 只作展示；数值以秒计，单独标 [StatUnit.Seconds]，星级表展示时在值后补「秒」。
 *
 * 附加说明保存在 [notes]：「能被吹走的老鼠名单」带一张 Markdown 表格（表内文字照原样保存，
 * 小贴士弹层的 MarkdownText 按表格渲染），后接「附加说明」小节。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object Anniversary9LuckyCloverFanCard : DefenseCard {

    override val id: String = "x11190160"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "9周年幸运草扇",
            image = "x11190160",
            stage = CardStage.Base,
            ability = "转动四叶草叶子，吹散大雾、伤害空中老鼠",
        ),
        CardForm(
            name = "9周年超能扇",
            image = "x1119021e",
            stage = CardStage.First,
            ability = "伤害范围扩大至全屏地面鼠军（对全屏老鼠造成一次伤害）",
        ),
        CardForm(
            name = "9周年SSR草扇",
            image = "x1119021f",
            stage = CardStage.Second,
            ability = "消失前发射5发全屏追踪+分裂攻击的三叶草子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "强力辅助类/清除场地事件/B.吹风（吹走迷雾、沙尘暴或特定老鼠）",
        energy = "99",
        subCard = "中卡😭/好卡😀/好卡😀",
    )

    // 星级：0~16 星，只有一条「吹雾时间」曲线（不吃冷却减免，只作展示，数值以秒计）；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "吹雾时间",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "吹雾时间",
                    kind = StatKind.Other,
                    values = stars(
                        25.0, 45.0, 65.0, 85.0, 115.0, 145.0, 175.0, 215.0,
                        255.0, 295.0, 345.0, 395.0, 445.0, 495.0, 545.0, 595.0,
                        645.0,
                    ),
                    valueUnit = StatUnit.Seconds,
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释（二转原文末尾重复成「子弹子弹」，只保留一个「子弹」）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "对全屏除地鼠造成300物理伤害（无法作用于蛤蜊鼠）"),
        CardTrait(title = "二转", content = "发射5发90伤害的追踪子弹，每个击中后分裂4个180伤害的子弹"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明：「能被吹走的老鼠名单」带 Markdown 表格（表内文字照原样保存，小贴士弹层的
    // MarkdownText 按表格渲染），后接「附加说明」。
    override val notes: String = """
        ## 附加说明
        - 该类卡铲掉即可立即生效，也可以秒杀特定老鼠
        ## 能被吹走的老鼠名单

        |老鼠|
        |:----:|
        |滑翔鼠|
        |废品飞兵鼠|
        |神风滑翔鼠|
        |飞行喷火鼠|
        |虫洞（虫洞鼠召唤）|
        |蝇营鼠（别西卜召唤）|
        |堕天使鼠|
        |东风鼠|
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
