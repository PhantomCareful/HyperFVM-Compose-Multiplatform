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
 * 微波炉爆弹：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：微波炉爆弹 → 星际微波爆弹（加热时间大大缩短）→ 宇宙微波核弹（爆炸范围扩大）。星级曲线
 * （0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能。转职凭证按价格与
 * 解锁层数拆分（一转凭证 3000×2、二转凭证 5500×3）。这张卡没有分解兑换数据，没有食神谱、
 * 图鉴与真爱结晶；转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object MicrowaveBombCard : DefenseCard {

    override val id: String = "x11122230"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "微波炉爆弹",
            image = "x11122230",
            stage = CardStage.Base,
            ability = "放了外星鸟蛋的微波炉，加热后产生范围爆炸，可引发吞噬过悬浮粒的卡片一同爆炸",
        ),
        CardForm(
            name = "星际微波爆弹",
            image = "x1112223e",
            stage = CardStage.First,
            ability = "加热时间大大缩短",
        ),
        CardForm(
            name = "宇宙微波核弹",
            image = "x1112223f",
            stage = CardStage.Second,
            ability = "爆炸范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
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

    // 转职凭证按解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3000",
            totalPrice = "6000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611234", layer = "85"),
                TransferCertificatePiece(image = "x13612234", layer = "85"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5500",
            totalPrice = "16500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621234", layer = "130"),
                TransferCertificatePiece(image = "x13622234", layer = "130"),
                TransferCertificatePiece(image = "x13623234", layer = "130"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "准备时间", content = "3.5秒/0秒/0秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 爆炸时可使吃过太空悬浮粒（有光圈标记）的年糕蟹爆炸
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
