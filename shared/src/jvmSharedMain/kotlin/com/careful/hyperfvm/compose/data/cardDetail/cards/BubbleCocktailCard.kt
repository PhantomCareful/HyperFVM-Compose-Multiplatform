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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 泡泡鸡尾酒：普通卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：泡泡鸡尾酒 → 蜜语鸡尾酒（鸡尾酒爆炸伤害提升）→ 粉红佳人鸡尾酒（魅惑老鼠爆炸范围扩大到
 * 5×5）。星级曲线（0~16 星），只有一条「攻击力」曲线；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 标题与副标题都写「冷却时间」。这张卡没有分解兑换数据；没有转职凭证（卡片数据里是「无」，
 * 道具表另有凭证条目，按数据口径留空）。没有食神谱、图鉴与真爱结晶；附加说明的死亡爆炸、
 * 魅惑爆炸与魅惑老鼠三条都拆进 [traits]，[notes] 留空。
 *
 * 售后服务：按确认口径，星级表只展示攻击力的星级曲线，不参与攻击力计算——不挂拐卡槽位、
 * 不设攻击路线，也不出增幅攻击力列。
 */
internal object BubbleCocktailCard : DefenseCard {

    override val id: String = "x11122760"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "泡泡鸡尾酒",
            image = "x11122760",
            stage = CardStage.Base,
            ability = "魅惑啃咬酒杯的老鼠，保护美食",
        ),
        CardForm(
            name = "蜜语鸡尾酒",
            image = "x1112276e",
            stage = CardStage.First,
            ability = "鸡尾酒爆炸伤害提升",
        ),
        CardForm(
            name = "粉红佳人鸡尾酒",
            image = "x1112276f",
            stage = CardStage.Second,
            ability = "魅惑老鼠爆炸范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "炸弹II类/触发型/B.常规型",
        energy = "125",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「攻击力」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        100.0, 120.0, 140.0, 160.0, 200.0, 250.0, 300.0, 400.0,
                        600.0, 800.0, 1000.0, 1500.0, 2000.0, 2500.0, 3000.0, 3500.0,
                        4000.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 35.0, 30.0,
            25.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12288210", "x12288220", "x12288230", "x12288240"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证（卡片数据里是「无」；道具表虽有凭证条目，按数据口径留空）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 附加说明的三条拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "死亡爆炸", content = "死亡对自身&前方1格造成1/2/2次900灰烬爆炸"),
        CardTrait(
            title = "魅惑老鼠",
            content = "反向行走触碰正常老鼠后爆炸，秒杀3×3/3×3/5×5范围陆军（精英鼠造成2000物理伤害，二类防具可抵抗1次秒杀）\n魅惑老鼠可被炸弹炸死以及被冲撞类卡片&猫撞飞"
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 泡泡鸡尾酒没有娇娇虎的毒气效果，其余一致（见“魅惑老鼠”）
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 按确认口径不参与攻击力计算：不挂拐卡槽位，也不设攻击路线（星级表只展示攻击力曲线）。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
