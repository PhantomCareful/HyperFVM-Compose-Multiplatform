package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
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
 * 7周年蜡烛：普通卡，产能类/主职产火/常规型，CSV `card_data_1.csv` 的「7周年蜡烛」一行。
 *
 * 形态：只有不转的 7周年蜡烛（一转、二转暂未开放）。
 * 星级曲线只有一条产火间隔，且 0~16 星恒为 25 秒，升星不缩短间隔。
 * 这张卡不支持技能，固定每 25 秒产 15（小）/ 25（大）火。
 * 真爱结晶按 `card_desc.xml` 查找没有对应物品，不记结晶；食神谱与图鉴 CSV 也都没有。
 * 售后服务的拐卡槽位只有产能增幅（炎焱兔）。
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
        category = "产能类/主职产火/常规型",
        energy = "50",
        subCard = "差卡😡",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，产火间隔恒 25 秒。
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

    // 人话解释：CSV 的 transfer_change 一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = null, content = "每25秒产15(小)/25(大)火"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "成长时间", content = "90秒"),
        CardAttribute(
            title = "支持延迟秒产",
            content = "关卡开始至卡片产火间隔后，放置卡片约2秒后会立即产一次火（无生产动画）",
        ),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
