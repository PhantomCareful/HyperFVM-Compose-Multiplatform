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
 * 月蟾兔：普通卡（炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标））。
 *
 * 形态：只有不转「月蟾兔」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线（0~16 星），
 * 只有一条「火苗单值」曲线（[StatKind.FireValue]）；M / U 没有数据。这张卡不支持技能，没有
 * 转职凭证、分解兑换数据与转职变化；附加说明保存在 [notes]。没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：火苗单值星级表只作展示，不参与增幅计算；没有攻击力星级表，不挂拐卡槽位、
 * 不做攻击力计算。
 */
internal object MoonToadRabbitCard : DefenseCard {

    override val id: String = "x11120230"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "月蟾兔",
            image = "x11120230",
            stage = CardStage.Base,
            ability = "自动生产火苗，并且可以将啃咬自己的老鼠转化成火苗",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "30",
        category = "炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标）",
        energy = "50",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条「火苗单值」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗单值",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "火苗单值",
                    kind = StatKind.FireValue,
                    values = stars(
                        28.0, 29.0, 30.0, 31.0, 32.0, 33.0, 34.0, 35.0,
                        36.0, 37.0, 38.0, 39.0, 40.0, 41.0, 42.0, 43.0,
                        44.0,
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

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "2×1"),
        CardTrait(title = "生产火苗", content = "每20秒产25火"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
