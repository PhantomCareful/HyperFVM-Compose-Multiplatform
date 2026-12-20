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
 * 椰子果：普通卡（炸弹II类/触发型/A.碾压型）。
 *
 * 形态：椰子果 → 浓香椰子果（秒杀范围扩大到3*3）→ 金丝椰子果（可连砸3次）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证与分解兑换数据；转职变化与附加说明的索敌范围、伤害都拆进 [traits]，
 * [notes] 留空。没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CoconutCard : DefenseCard {

    override val id: String = "x11140240"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "椰子果",
            image = "x11140240",
            stage = CardStage.Base,
            ability = "跳起秒杀前方单格鼠军，并砸晕周围的老鼠",
        ),
        CardForm(
            name = "浓香椰子果",
            image = "x1114024e",
            stage = CardStage.First,
            ability = "秒杀范围扩大到3×3",
        ),
        CardForm(
            name = "金丝椰子果",
            image = "x1114024f",
            stage = CardStage.Second,
            ability = "可连砸3次",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "炸弹II类/触发型/A.碾压型",
        energy = "75",
        subCard = "差卡😡/好卡😀/好卡😀",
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
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 24.0, 22.0,
                        20.0, 18.0, 16.0, 14.0, 12.0, 10.0, 9.0, 8.0,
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

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；附加说明的索敌范围与伤害也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "索敌范围", content = "3×1"),
        CardTrait(title = "碾压范围", content = "1格/3×3/3×3"),
        CardTrait(title = "伤害", content = "3×3范围50/100/100伤害+眩晕3秒"),
        CardTrait(
            title = "二转",
            content = "间隔1.5秒碾压3次，每次都会在5×5范围寻找最近目标",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
