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
 * 酸柠檬爆弹：普通卡（强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物））。
 *
 * 形态：酸柠檬爆弹（腐蚀大范围内一定数量的老鼠障碍物，几率定身老鼠）→ 电子柠檬爆弹
 * （腐蚀范围扩大至5×7，定身加强）→ 质子柠檬爆弹（清障数量+2，一共5个）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，
 * 没有分解兑换数据，也没有转职凭证；没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object SourLemonBombCard : DefenseCard {

    override val id: String = "x11120710"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "酸柠檬爆弹",
            image = "x11120710",
            stage = CardStage.Base,
            ability = "腐蚀大范围内一定数量的老鼠障碍物，几率定身老鼠",
        ),
        CardForm(
            name = "电子柠檬爆弹",
            image = "x1112071e",
            stage = CardStage.First,
            ability = "腐蚀范围扩大至5×7，定身加强",
        ),
        CardForm(
            name = "质子柠檬爆弹",
            image = "x1112071f",
            stage = CardStage.Second,
            ability = "清障数量+2（一共5个）",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物）",
        energy = "275",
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
                        31.0, 30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 24.0,
                        23.0, 22.0, 20.0, 18.0, 16.0, 14.0, 12.0, 10.0,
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

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "5×5/5×7/5×7"),
        CardTrait(title = "清障数量", content = "3/3/5，优先外圈，左上角起逆/顺/顺时针旋转"),
        CardTrait(title = "定身", content = "20%/30%/30%概率定身1.5/2.5/2.5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保存在小贴士。
    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
