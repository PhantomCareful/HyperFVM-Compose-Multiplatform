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
 * 开水壶炸弹：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：开水壶炸弹 → 汽油壶炸弹（增加 30% 的爆炸伤害）→ 汽油干冰弹（无需咖啡粉引爆，附加冰冻
 * 减速）。星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证、分解兑换数据、图鉴与真爱结晶；附加说明只有「减速」小节，记进 [traits]。
 * 食神谱「茶叶蛋」的增幅名单列了开水壶炸弹，记在 [cookeries]（冷却时间减少 1 秒）：基础资料的
 * 冷却写的是「可强化」（非数字），勾选后基础资料的冷却数值不变，直接减在星级表的冷却时间行上。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object KettleBombCard : DefenseCard {

    override val id: String = "x11121010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "开水壶炸弹",
            image = "x11121010",
            stage = CardStage.Base,
            ability = "爆炸面积巨大的炸弹",
        ),
        CardForm(
            name = "汽油壶炸弹",
            image = "x1112101e",
            stage = CardStage.First,
            ability = "增加30%的爆炸伤害",
        ),
        CardForm(
            name = "汽油干冰弹",
            image = "x1112101f",
            stage = CardStage.Second,
            ability = "无需咖啡粉引爆,附加冰冻减速",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "2500",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "275/300/350",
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

    // 附加说明的「减速」小节（🧊 只是强调标记）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "5×5"),
        CardTrait(title = "二转", content = "爆炸附带减速效果，减速10秒"),
    )

    // 食神谱「茶叶蛋」：冷却时间减少 1 秒（增幅名单里列了开水壶炸弹）。基础资料的冷却写的是
    // 「可强化」（非数字），勾选后基础资料的冷却数值不变，直接减在星级表的冷却时间行上。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "茶叶蛋",
            effect = "冷却时间减少1秒",
            image = "card_data_cookery_3_7",
        ),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
