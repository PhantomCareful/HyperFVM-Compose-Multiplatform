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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 猫猫盒：普通卡（强力辅助类/变道控制聚怪）。
 *
 * 形态：猫猫盒（被它吓到的老鼠会改变行进路线）；一转 / 二转暂未开放，只记不转形态。
 * 星级曲线（0~16 星），只有一条「体力」曲线（[StatKind.Health]）；M / U 没有数据。
 * 这张卡不支持技能，没有分解兑换数据与转职变化；凭证一栏写「无」不代表没有转职凭证，
 * 而是这些转职凭证不能通过威望商店获取；没有食神谱、图鉴与真爱结晶；[traits] 与 [notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CatBoxCard : DefenseCard {

    override val id: String = "x11190190"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "猫猫盒",
            image = "x11190190",
            stage = CardStage.Base,
            ability = "被它吓到的老鼠会改变行进路线",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "7",
        category = "强力辅助类/变道控制聚怪",
        energy = "100",
        subCard = "中卡😭",
    )

    // 星级：0~16 星，只有一条「体力」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 70.0, 90.0, 110.0, 130.0, 150.0, 170.0, 200.0,
                        230.0, 260.0, 300.0, 340.0, 380.0, 420.0, 460.0, 500.0,
                        540.0,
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

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
