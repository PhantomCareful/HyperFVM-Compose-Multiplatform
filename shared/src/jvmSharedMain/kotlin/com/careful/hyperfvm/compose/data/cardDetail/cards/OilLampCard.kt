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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 油灯：普通卡（强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠））。
 *
 * 形态：油灯（在一个范围内让大雾退散）→ 高亮油灯（全屏光亮）；二转暂未开放，只记两个形态。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 这张卡不支持技能，没有分解兑换数据；转职凭证只有一转（450×2=900 威望，解锁 5 / 10，
 * 凭证图 x13611017 / x13612017）。没有食神谱、图鉴与真爱结晶，也没有转职变化；
 * 附加说明原文没有列表前缀，与同小类的肉松清明粿统一写成列表项后保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object OilLampCard : DefenseCard {

    override val id: String = "x11191160"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "油灯",
            image = "x11191160",
            stage = CardStage.Base,
            ability = "在一个范围内让大雾退散",
        ),
        CardForm(
            name = "高亮油灯",
            image = "x1119116e",
            stage = CardStage.First,
            ability = "全屏光亮",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）",
        energy = "25",
        subCard = "差卡😡/好卡😀",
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
                        30.0, 29.0, 28.0, 27.0, 25.0, 23.0, 21.0, 18.0,
                        15.0, 12.0, 11.0, 10.0, 9.0, 8.0, 7.0, 7.0,
                        7.0,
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

    // 转职凭证：只有一转，按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "450",
            totalPrice = "900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611017", layer = "5"),
                TransferCertificatePiece(image = "x13612017", layer = "10"),
            ),
        ),
    )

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
