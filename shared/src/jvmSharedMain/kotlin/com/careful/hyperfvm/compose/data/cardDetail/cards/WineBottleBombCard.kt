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
 * 酒瓶炸弹：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：酒瓶炸弹 → 高爆酒瓶弹（增加 30% 的爆炸伤害）→ 子母酒瓶弹（增加一列攻击爆炸伤害）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证与分解兑换数据。食神谱「酒蒸鸡」冷却时间减少 1 秒记在 [cookeries]：基础资料的
 * 冷却写的是「可强化」（非数字），勾选后基础资料的冷却数值不变，直接减在星级表的冷却时间行上。
 * 没有图鉴与真爱结晶；附加说明为空。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 *
 * 相关卡片：二转（子母酒瓶弹）是融合卡「子母三线酒架」初级融合的材料（[relatedFusionCard]）。
 */
internal object WineBottleBombCard : DefenseCard {

    override val id: String = "x11120020"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "酒瓶炸弹",
            image = "x11120020",
            stage = CardStage.Base,
            ability = "爆炸后就会消失",
        ),
        CardForm(
            name = "高爆酒瓶弹",
            image = "x1112002e",
            stage = CardStage.First,
            ability = "增加30%的爆炸伤害",
        ),
        CardForm(
            name = "子母酒瓶弹",
            image = "x1112002f",
            stage = CardStage.Second,
            ability = "增加一列攻击爆炸伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "125/150/200",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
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

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "1行/1张/1行+1列**（十字中心无2倍伤）**"),
    )

    // 食神谱「酒蒸鸡」：冷却时间减少 1 秒。基础资料的冷却写的是「可强化」（非数字），
    // 勾选后基础资料的冷却数值不变，直接减在星级表的冷却时间行上。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "酒蒸鸡",
            effect = "冷却时间减少1秒",
            image = "card_data_cookery_2_3",
        ),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转（子母酒瓶弹）参与融合卡子母三线酒架的初级融合；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(SubmachineThreeLineRackCard, CardStage.FusionInitial)

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
