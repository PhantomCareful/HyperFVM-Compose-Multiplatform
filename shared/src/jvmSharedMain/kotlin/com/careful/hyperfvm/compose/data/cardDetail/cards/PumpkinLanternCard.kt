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
import com.careful.hyperfvm.compose.data.cardDetail.StatValue
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate

/**
 * 南瓜灯：普通卡（强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠））。
 *
 * 形态：只有不转「南瓜灯」（在一个范围内让大雾退散）一个形态；一转 / 二转暂未开放，只记不转形态。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 其中 13~16 星在原表里是「∞」（代表永远也不能冷却完成，游戏本身如此设定），
 * 用文本格放进 [StatValue.Text]，详情页与导出图都原样显示「∞」；前 12 格仍是数值格。
 * 这张卡不支持技能，没有转职凭证、分解兑换数据与转职变化；没有食神谱、图鉴与真爱结晶；
 * 附加说明原文没有列表前缀，与同小类的肉松清明粿统一写成列表项后保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object PumpkinLanternCard : DefenseCard {

    override val id: String = "x11190180"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "南瓜灯",
            image = "x11190180",
            stage = CardStage.Base,
            ability = "在一个范围内让大雾退散",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）",
        energy = "25",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；13~16 星为「∞」（永远不能冷却完成），用文本格照录；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = listOf(
                        StatValue.Num(30.0), StatValue.Num(29.0), StatValue.Num(28.0), StatValue.Num(27.0),
                        StatValue.Num(25.0), StatValue.Num(23.0), StatValue.Num(21.0), StatValue.Num(18.0),
                        StatValue.Num(15.0), StatValue.Num(12.0), StatValue.Num(8.0), StatValue.Num(4.0),
                        StatValue.Num(0.0),
                        StatValue.Text("∞"), StatValue.Text("∞"), StatValue.Text("∞"), StatValue.Text("∞"),
                        StatValue.Missing, StatValue.Missing,
                    ),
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

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 该类卡放置和消失都会重置迷雾，例如你用风扇吹走迷雾后再铲掉灯，迷雾会再次显现
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
