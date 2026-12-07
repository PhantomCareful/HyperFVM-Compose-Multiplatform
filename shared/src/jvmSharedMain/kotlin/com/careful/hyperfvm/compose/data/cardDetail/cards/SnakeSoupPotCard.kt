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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 蛇羹煲：普通卡，产能类/主职产火/特殊型，CSV `card_data_1.csv` 的「蛇羹煲」一行。
 *
 * 形态：蛇羹煲 → 厨圣蛇羹煲 → 帝王蛇羹煲。
 * 星级曲线只有一条冷却时间（48 → 7 秒）。
 * 这张卡不支持技能，也不占格子：对准想回收能量的格子种卡，返还该格全部卡片的火苗能量。
 * 一转变「不消耗能量」、二转返还翻倍都写在人话解释里。
 * 没有真爱结晶、食神谱与图鉴；售后服务的拐卡槽位为空。
 */
internal object SnakeSoupPotCard : DefenseCard {

    override val id: String = "x11390740"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "蛇羹煲",
            image = "x11390740",
            stage = CardStage.Base,
            ability = "无需格子，对准想要回收能量的格子种卡，可以返还该格全部卡片的火苗能量",
        ),
        CardForm(
            name = "厨圣蛇羹煲",
            image = "x1139074e",
            stage = CardStage.First,
            ability = "不消耗能量",
        ),
        CardForm(
            name = "帝王蛇羹煲",
            image = "x1139074f",
            stage = CardStage.Second,
            ability = "回收能量翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "产能类/主职产火/特殊型",
        energy = "25/0/0",
        subCard = "差卡😡",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，一条冷却时间曲线（48 → 7 秒）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        48.0, 47.0, 46.0, 45.0, 43.0, 41.0, 39.0, 37.0,
                        35.0, 32.0, 29.0, 26.0, 23.0, 20.0, 16.0, 12.0,
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 一条；「二转后」的形态进标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "返还能量×2"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 无需格子🥰
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
