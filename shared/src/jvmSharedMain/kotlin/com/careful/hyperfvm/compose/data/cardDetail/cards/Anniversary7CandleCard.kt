package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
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
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 7周年蜡烛：普通卡，产能类/主职产火/A.常规型。
 *
 * 形态：只有不转的 7周年蜡烛（一转、二转暂未开放）。星级曲线只有一条产火间隔，且 0~16 星恒为 25
 * 秒，升星不缩短间隔。这张卡不支持技能，固定每 25 秒产 15（小）/ 25（大）火。真爱结晶留空：
 * 没有对应物品；食神谱与图鉴也都没有。售后服务的拐卡槽位只有产能增幅（炎焱兔 / 防萤草灯笼二转）。
 */
internal object Anniversary7CandleCard : DefenseCard {

    override val id: String = "x11111034"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "7周年蜡烛",
            image = "x11111034",
            stage = CardStage.Base,
            ability = "7周年纪念卡片。可以在夜晚生产火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "产能类/主职产火/A.常规型",
        energy = "50",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，产火间隔恒 25 秒。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "产火间隔",
            kind = StatKind.FireRate,
            rows = listOf(
                StatRow(
                    label = "产火间隔",
                    kind = StatKind.FireRate,
                    values = stars(
                        25.0, 25.0, 25.0, 25.0, 25.0, 25.0, 25.0, 25.0,
                        25.0, 25.0, 25.0, 25.0, 25.0, 25.0, 25.0, 25.0,
                        25.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "火苗产量", content = "每25秒产火15（小）/25（大）"),
        CardTrait(title = "成长时间", content = "90秒"),
        CardTrait(
            title = "支持延迟秒产",
            content = "关卡开始至卡片产火间隔后，放置卡片约2秒后会立即产一次火（无生产动画）",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
