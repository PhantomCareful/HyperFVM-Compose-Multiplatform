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
 * 10周年烟花：普通卡（炸弹II类/瞬爆型/B.生产型（火苗数量=炸死的鼠军数，某些鼹鼠不算作击杀目标））。
 *
 * 形态：10周年烟花 → 10周年爆竹（火苗能量转换提升 40%）→ 10周年礼花（连续造成 2 次爆炸）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职
 * 凭证、分解兑换数据、食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明的「范围5×5」
 * 也并入 [traits]。
 *
 * 售后服务：产出方式按击杀鼠军数折算火苗，没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object Anniversary10FireworksCard : DefenseCard {

    override val id: String = "x11120270"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "10周年烟花",
            image = "x11120270",
            stage = CardStage.Base,
            ability = "爆炸面巨大的烟花，炸死老鼠后转换成火苗能量",
        ),
        CardForm(
            name = "10周年爆竹",
            image = "x1112027e",
            stage = CardStage.First,
            ability = "火苗能量转换提升40%",
        ),
        CardForm(
            name = "10周年礼花",
            image = "x1112027f",
            stage = CardStage.Second,
            ability = "连续造成2次爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/B.生产型",
        energy = "180",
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

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；附加说明的「范围5×5」并入爆炸范围。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "5×5"),
        CardTrait(title = "火苗单值", content = "50/70/70"),
        CardTrait(title = "二转", content = "爆炸间隔3.7秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 火苗数 = 炸死的鼠军数（某些鼹鼠不算作击杀目标）
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
