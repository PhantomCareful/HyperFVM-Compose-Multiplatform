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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 尖叫马咖：普通卡（强力辅助类/特殊增益/C.情绪价值增益）。
 *
 * 形态：尖叫马咖（叫醒3×3范围内沉睡的卡片，同时增加清醒效果）→ 魔法马咖
 * （叫醒和清醒效果的范围扩大至5×5格）→ 觉醒曼德拉（范围再次同步扩大到5×7，并对老鼠产生伤害）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，提升的是「清醒时间」（12 → 22 秒，技能书 x12272210..x12272240）。
 * 这张卡没有分解兑换数据；凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证不能通过威望商店
 * 获取；没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明（清醒效果说明）保存在 [notes]。
 * 对应融合卡「红温旋转咖啡壶」的灵魂融合形态「觉醒旋转咖啡壶」，两张通过「相关卡片」互跳。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object ScreamingMochaCard : DefenseCard {

    override val id: String = "x113e0030"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "尖叫马咖",
            image = "x113e0030",
            stage = CardStage.Base,
            ability = "叫醒3×3范围内沉睡的卡片，同时增加清醒效果",
        ),
        CardForm(
            name = "魔法马咖",
            image = "x113e003e",
            stage = CardStage.First,
            ability = "叫醒和清醒效果的范围扩大至5×5格",
        ),
        CardForm(
            name = "觉醒曼德拉",
            image = "x113e003f",
            stage = CardStage.Second,
            ability = "范围再次同步扩大到5×7，并对老鼠产生伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/特殊增益/C.情绪价值增益",
        energy = "50",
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
                        55.0, 52.0, 49.0, 46.0, 43.0, 40.0, 37.0, 34.0,
                        31.0, 28.0, 25.0, 22.0, 19.0, 16.0, 13.0, 10.0,
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；提升的是清醒时间。
    override val skill: CardSkill = CardSkill(
        title = "清醒时间",
        detail = "清醒时间",
        values = skillValues(
            12.0, 13.0, 14.0, 15.0, 16.0, 17.0, 18.0, 19.0,
            22.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12272210", "x12272220", "x12272230", "x12272240"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/5×5/5×7"),
        CardTrait(title = "清醒效果", content = "[清醒时间] 秒内不会陷入沉睡"),
        CardTrait(title = "二转", content = "5×7范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转形态觉醒曼德拉参与融合卡红温旋转咖啡壶的灵魂融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(RedWarmRotatingCoffeeKettleCard, CardStage.FusionSoul)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
