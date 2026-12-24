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
 * 海盐粉：普通卡（强力辅助类/清除场地事件/D.去冰（将范围内冰块还原成卡片））。
 *
 * 形态：海盐粉（瞬间爆炸产生海盐粉末，可以解冻范围内卡片）→ 芥末海盐粉（一转，耗能减少）→
 * 十三香海盐粉（二转，解冻范围提升至5×5）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有分解兑换数据；
 * 转职凭证按价格与解锁层数拆分（一转 1500×2=3000 威望，解锁 20 / 20，凭证图 x13611135 /
 * x13612135；二转 5000×3=15000 威望，解锁 75 / 75 / 75，凭证图 x13621135 / x13622135 /
 * x13623135）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明与吐槽保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object SeaSaltPowderCard : DefenseCard {

    override val id: String = "x11121030"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "海盐粉",
            image = "x11121030",
            stage = CardStage.Base,
            ability = "瞬间爆炸产生海盐粉末，可以解冻范围内卡片",
        ),
        CardForm(
            name = "芥末海盐粉",
            image = "x1112103e",
            stage = CardStage.First,
            ability = "耗能减少",
        ),
        CardForm(
            name = "十三香海盐粉",
            image = "x1112103f",
            stage = CardStage.Second,
            ability = "解冻范围提升至5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/D.去冰（将范围内冰块还原成卡片）",
        energy = "125/50/50",
        subCard = "中卡😭",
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
                        60.0, 59.0, 58.0, 57.0, 55.0, 53.0, 51.0, 48.0,
                        45.0, 42.0, 39.0, 36.0, 33.0, 30.0, 27.0, 24.0,
                        21.0,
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

    // 转职凭证：按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1500",
            totalPrice = "3000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611135", layer = "20"),
                TransferCertificatePiece(image = "x13612135", layer = "20"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5000",
            totalPrice = "15000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621135", layer = "75"),
                TransferCertificatePiece(image = "x13622135", layer = "75"),
                TransferCertificatePiece(image = "x13623135", layer = "75"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明与吐槽保存在小贴士。
    override val notes: String = """
        ## 附加说明
        - 可以解除美杜莎鼠技能变成的雕像
        ## 吐槽
        - 咱就是说这俩卡为什么不能设计成类似 **咖啡粉** 的悬浮类卡呢
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
