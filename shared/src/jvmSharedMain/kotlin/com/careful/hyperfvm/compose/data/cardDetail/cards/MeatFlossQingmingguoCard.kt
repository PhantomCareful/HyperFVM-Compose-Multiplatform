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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 肉松清明粿：普通卡（炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标））。
 *
 * 所属分类有两行：第一行是「炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标）」，
 * 第二行是「“强力”辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）」，按两行录入。
 *
 * 形态：只有不转「肉松清明粿」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线（0~16 星），
 * 只有一条「火苗单值」曲线（[StatKind.FireValue]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 标题与副标题都写「冷却时间」。没有转职凭证、分解兑换数据与转职变化；附加说明保存在 [notes]。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：火苗单值星级表只作展示，不参与增幅计算；没有攻击力星级表，不挂拐卡槽位、
 * 不做攻击力计算。
 */
internal object MeatFlossQingmingguoCard : DefenseCard {

    override val id: String = "x11120630"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "肉松清明粿",
            image = "x11120630",
            stage = CardStage.Base,
            ability = "让全屏的幽灵鼠显形，并将啃咬自己的老鼠变成火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标）\n“强力”辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）",
        energy = "30",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条「火苗单值」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗单值",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "火苗单值",
                    kind = StatKind.FireValue,
                    values = stars(
                        25.0, 26.0, 27.0, 28.0, 29.0, 30.0, 31.0, 32.0,
                        33.0, 34.0, 35.0, 36.0, 37.0, 38.0, 39.0, 40.0,
                        41.0,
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
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 17.0, 14.0,
            9.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259810", "x12259820", "x12259830", "x12259840"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "3×3十字"),
        CardTrait(title = "生产火苗", content = "2朵"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 可照亮全屏迷雾
        - 该类卡放置和消失都会重置迷雾，例如你用风扇吹走迷雾后再铲掉灯，迷雾会再次显现
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
