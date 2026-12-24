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
 * 棕榈吹风机：普通卡（强力辅助类/清除场地事件/B.吹风（吹走迷雾、沙尘暴或特定老鼠））。
 *
 * 形态：棕榈吹风机（转动棕榈叶子，吹走沙尘暴）→ 金棕榈吹风机（对3×3范围老鼠产生少量伤害）；
 * 二转暂未开放，只记两个形态。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有分解兑换数据；
 * 转职凭证只有一转（1500×2=3000 威望，解锁 10 / 10，凭证图 x13611150 / x13612150）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object PalmHairDryerCard : DefenseCard {

    override val id: String = "x11140210"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "棕榈吹风机",
            image = "x11140210",
            stage = CardStage.Base,
            ability = "转动棕榈叶子，吹走沙尘暴",
        ),
        CardForm(
            name = "金棕榈吹风机",
            image = "x1114021e",
            stage = CardStage.First,
            ability = "对3×3范围老鼠产生少量伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "30",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/B.吹风（吹走迷雾、沙尘暴或特定老鼠）",
        energy = "75",
        subCard = "差卡😡",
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
                        60.0, 59.0, 58.0, 57.0, 56.0, 55.0, 54.0, 53.0,
                        52.0, 50.0, 48.0, 45.0, 40.0, 35.0, 30.0, 25.0,
                        20.0,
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
            unitPrice = "1500",
            totalPrice = "3000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611150", layer = "10"),
                TransferCertificatePiece(image = "x13612150", layer = "10"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "放置造成3×3范围600物理伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 吹走沙尘暴，可铲触
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
