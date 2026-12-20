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
 * 威士忌炸弹：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：威士忌炸弹 → 水晶威士忌炸弹（耗能降低）→ 钻石威士忌炸弹（左右分别增加一列减弱的爆炸
 * 伤害）。星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能。
 * 转职凭证按价格与解锁层数拆分（一转凭证 3500×2、二转凭证 9900×3）。这张卡没有分解兑换数据。
 * 没有食神谱、图鉴与真爱结晶；附加说明为空，转职变化拆进 [traits]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object WhiskeyBombCard : DefenseCard {

    override val id: String = "x11120070"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "威士忌炸弹",
            image = "x11120070",
            stage = CardStage.Base,
            ability = "爆炸后就会消失",
        ),
        CardForm(
            name = "水晶威士忌炸弹",
            image = "x1112039e",
            stage = CardStage.First,
            ability = "耗能降低",
        ),
        CardForm(
            name = "钻石威士忌炸弹",
            image = "x1112039f",
            stage = CardStage.Second,
            ability = "左右分别增加一列减弱的爆炸伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "200/150/150",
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
            unitPrice = "3500",
            totalPrice = "7000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611278", layer = "75"),
                TransferCertificatePiece(image = "x13612278", layer = "80"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "9900",
            totalPrice = "29700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621278", layer = "100"),
                TransferCertificatePiece(image = "x13622278", layer = "120"),
                TransferCertificatePiece(image = "x13623278", layer = "130"),
            ),
        ),
    )

    // 转职变化拆进人话解释（最后一条没有可提炼的标题）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "1/1/3列"),
        CardTrait(title = "一转", content = "对精英鼠造成900击杀灰烬"),
        CardTrait(title = "二转", content = "中路对BOSS造成900击杀灰烬，左右列对精英鼠造成450击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
