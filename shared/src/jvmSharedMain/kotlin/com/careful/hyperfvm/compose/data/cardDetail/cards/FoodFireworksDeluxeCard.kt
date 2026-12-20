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
 * 美食烟花华丽版：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：只有不转「美食烟花华丽版」一个形态；一转 / 二转暂未开放，只记不转形态。星级曲线（0~16
 * 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、分解兑换
 * 数据、人话解释、食神谱、图鉴与真爱结晶；「冷却慢得离谱🤯」放进 [warning]（劝退提示）。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object FoodFireworksDeluxeCard : DefenseCard {

    override val id: String = "x11120064"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "美食烟花华丽版",
            image = "x11120064",
            stage = CardStage.Base,
            ability = "爆炸面积巨大的炸弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "200",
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
                        90.0, 88.0, 86.0, 84.0, 82.0, 80.0, 78.0, 75.0,
                        72.0, 69.0, 66.0, 63.0, 60.0, 57.0, 54.0, 51.0,
                        48.0,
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
        CardTrait(title = "爆炸范围", content = "5×5"),
        CardTrait(title = "爆炸前摇", content = "1.25秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 劝退提示：原附加说明里的「冷却慢得离谱🤯」，纯文本，进基本资料顶部警告卡。
    override val warning: String = "冷却慢得离谱🤯"

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
