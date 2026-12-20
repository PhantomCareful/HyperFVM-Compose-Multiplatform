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
 * 冰兔菓子：普通卡（炸弹II类/瞬爆型/C.控制型）。
 *
 * 形态：冰兔菓子 → 流心冰兔菓子（伤害范围 3×3）→ 糯叽叽冰兔菓子（秒杀的老鼠变成小冰兔）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职
 * 凭证与分解兑换数据。没有食神谱、图鉴与真爱结晶；转职变化与附加说明的「冰冻减速」小节拆进
 * [traits]，「附加说明」小节保存在 [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object IceRabbitCandyCard : DefenseCard {

    override val id: String = "x11120840"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰兔菓子",
            image = "x11120840",
            stage = CardStage.Base,
            ability = "冰冻全屏老鼠，并对老鼠产生一定量伤害",
        ),
        CardForm(
            name = "流心冰兔菓子",
            image = "x1112084e",
            stage = CardStage.First,
            ability = "伤害范围3×3",
        ),
        CardForm(
            name = "糯叽叽冰兔菓子",
            image = "x1112084f",
            stage = CardStage.Second,
            ability = "秒杀的老鼠变成小冰兔",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "300",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/C.控制型",
        energy = "235",
        subCard = "好卡😀",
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
                        60.0, 58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 46.0,
                        44.0, 42.0, 40.0, 38.0, 36.0, 34.0, 32.0, 30.0,
                        28.0,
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

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；附加说明的「冰冻减速」小节也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "冰冻减速", content = "全屏冰冻减速，先冰冻4秒，解除后再造成减速效果20秒"),
        CardTrait(title = "伤害", content = "3×3十字/3×3/3×3范围900灰烬爆炸"),
        CardTrait(title = "二转", content = "老鼠死亡变为小冰兔，每格只生成1个；老鼠触碰或在场25秒后造成5×5范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
