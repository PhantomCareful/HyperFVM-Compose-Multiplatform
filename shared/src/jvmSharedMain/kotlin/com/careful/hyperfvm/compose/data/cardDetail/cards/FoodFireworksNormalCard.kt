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
 * 美食烟花普通版：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：只有不转「美食烟花普通版」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线（0~16
 * 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、分解兑换
 * 数据、人话解释、食神谱、图鉴与真爱结晶；附加说明保存在 [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object FoodFireworksNormalCard : DefenseCard {

    override val id: String = "x11120054"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "美食烟花普通版",
            image = "x11120054",
            stage = CardStage.Base,
            ability = "爆炸后就会消失",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "150",
        subCard = "不显示概率故无法判断",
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
                        8.0,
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
        CardTrait(title = "爆炸范围", content = "4×3"),
        CardTrait(title = "爆炸前摇", content = "1.33秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
