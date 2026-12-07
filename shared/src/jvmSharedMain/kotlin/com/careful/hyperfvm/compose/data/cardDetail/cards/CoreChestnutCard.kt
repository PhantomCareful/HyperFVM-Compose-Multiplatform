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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 地心火栗：普通卡，产能类/主职产火/特殊型，CSV `card_data_1.csv` 的「地心火栗」一行。
 *
 * 形态：地心火栗 → 碳烤地心火栗 → 焦糖地心火栗。
 * 星级曲线是「火苗产量」的两行（不转 / 二转），不是产火间隔；产量固定、
 * 不参与炎焱兔与太阳饼的增幅计算，两张表只作展示。
 * 技能「准备时间」是放下后释放火苗的等待时间。
 * 这张卡没有真爱结晶、食神谱与图鉴；附加说明补一句总产量的构成。
 * 售后服务的拐卡槽位为空：特殊型不挂炎焱兔。
 */
internal object CoreChestnutCard : DefenseCard {

    override val id: String = "x11123030"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "地心火栗",
            image = "x11123030",
            stage = CardStage.Base,
            ability = "清除范围内魂火，并在准备过后释放大量火苗",
        ),
        CardForm(
            name = "碳烤地心火栗",
            image = "x1112303e",
            stage = CardStage.First,
            ability = "额外返还放卡消耗的火苗",
        ),
        CardForm(
            name = "焦糖地心火栗",
            image = "x1112303f",
            stage = CardStage.Second,
            ability = "产能提升，清除魂火范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "产能类/主职产火/特殊型",
        energy = "50",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行都是释放的火苗产量。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗产量(不转、二转)",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "不转",
                    kind = StatKind.FireValue,
                    values = stars(
                        114.0, 120.0, 126.0, 132.0, 138.0, 144.0, 150.0, 156.0,
                        162.0, 168.0, 174.0, 180.0, 195.0, 210.0, 240.0, 285.0,
                        351.0,
                    ),
                ),
                StatRow(
                    label = "二转",
                    kind = StatKind.FireValue,
                    values = stars(
                        147.0, 156.0, 162.0, 171.0, 177.0, 186.0, 195.0, 201.0,
                        210.0, 216.0, 225.0, 234.0, 252.0, 273.0, 312.0, 369.0,
                        456.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "准备时间",
        detail = "准备时间",
        values = skillValues(13.0, 12.5, 12.0, 11.5, 11.0, 10.0, 9.0, 8.0, 5.0),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a1210", "x122a1220", "x122a1230", "x122a1240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611348", layer = "85"),
                TransferCertificatePiece(image = "x13612348", layer = "85"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10500",
            totalPrice = "31500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621348", layer = "155"),
                TransferCertificatePiece(image = "x13622348", layer = "155"),
                TransferCertificatePiece(image = "x13623348", layer = "155"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change 两条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "准备结束返还50火苗"),
        CardTrait(
            title = null,
            content = "清除3×3/3×3/5×5范围内的魂火和15层魂护盾值，单次清魂增加20/20/32火，上限200/200/390",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal? = null

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 总产量 = 火苗产量 + 清魂火苗附加
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
