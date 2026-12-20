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
 * 面粉袋：普通卡（炸弹II类/触发型/A.碾压型）。
 *
 * 形态：面粉袋 → 影分身袋（左右各召唤一个分身）→ 乾坤分身袋（左右各多召唤一个分身）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证与分解兑换数据；附加说明的「体力」拆进 [traits]，[notes] 留空。
 * 食神谱「劲爆鸡米花」的增幅名单列了面粉袋，记在 [cookeries]（冷却时间减少 1 秒）：
 * 基础资料的冷却写的是「可强化」（非数字），勾选后基础资料的冷却数值不变，直接减在
 * 星级表的冷却时间行上。没有图鉴与真爱结晶；星级评价只取文字（卡片数据里跟在后面的
 * 宣传图不迁移）。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：二转（乾坤分身袋）是融合卡「脆心死神大炮」灵魂融合的材料（[relatedFusionCard]）。
 */
internal object FlourBagCard : DefenseCard {

    override val id: String = "x111300d0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "面粉袋",
            image = "x111300d0",
            stage = CardStage.Base,
            ability = "发出致命一击后就会消失",
        ),
        CardForm(
            name = "影分身袋",
            image = "x111300fe",
            stage = CardStage.First,
            ability = "左右各召唤一个分身",
        ),
        CardForm(
            name = "乾坤分身袋",
            image = "x111300ff",
            stage = CardStage.Second,
            ability = "左右各多召唤一个分身",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "500/20000",
        cooldown = "可强化",
        category = "炸弹II类/触发型/A.碾压型",
        energy = "50",
        subCard = "差卡😡",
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

    // 附加说明的「体力」拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "体力变为20000，可抵挡高伤技能"),
        CardTrait(title = "索敌范围", content = "3×1/5×1/7×1"),
        CardTrait(title = "横向分身数", content = "0/2/4，每个面粉袋独立造成单格900伤害"),
    )

    // 食神谱「劲爆鸡米花」：冷却时间减少 1 秒（增幅名单里列了面粉袋）。基础资料的冷却写的是
    // 「可强化」（非数字），勾选后基础资料的冷却数值不变，直接减在星级表的冷却时间行上。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "劲爆鸡米花",
            effect = "冷却时间减少1秒",
            image = "card_data_cookery_2_4",
        ),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转（乾坤分身袋）参与融合卡脆心死神大炮的灵魂融合；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CrispyHeartDeathCannonCard, CardStage.FusionSoul)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
