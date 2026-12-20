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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 青涩柿柿：普通卡（炸弹II类/触发型/A.碾压型）。
 *
 * 形态：青涩柿柿 → 成熟柿柿（变身成3个柿柿）→ 柿柿如意（变身成5个柿柿）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证与分解兑换数据；转职变化与附加说明的视野范围、伤害、分身伤害都拆进
 * [traits]，[notes] 留空。没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：二转（柿柿如意）是融合卡「酱香锅烤栗子」灵魂融合的材料（[relatedFusionCard]）。
 */
internal object GreenPersimmonCard : DefenseCard {

    override val id: String = "x11122340"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "青涩柿柿",
            image = "x11122340",
            stage = CardStage.Base,
            ability = "向前方一定范围内的老鼠发起重击",
        ),
        CardForm(
            name = "成熟柿柿",
            image = "x1112234e",
            stage = CardStage.First,
            ability = "变身成3个柿柿",
        ),
        CardForm(
            name = "柿柿如意",
            image = "x1112234f",
            stage = CardStage.Second,
            ability = "变身成5个柿柿",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "炸弹II类/触发型/A.碾压型",
        energy = "140",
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

    // 转职变化拆进人话解释；附加说明的视野范围、伤害与分身伤害也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "索敌范围", content = "3×3"),
        CardTrait(title = "竖向分身数", content = "0/2/4"),
        CardTrait(title = "伤害", content = "每个柿子独立造成3×3范围1800伤害,可叠加"),
        CardTrait(title = "碾压目标", content = "碾压陆地+地下，二转追加空中"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转（柿柿如意）参与融合卡酱香锅烤栗子的灵魂融合；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(SaucePotRoastedChestnutCard, CardStage.FusionSoul)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
