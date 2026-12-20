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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 灵鱼摩蹉神使：金卡（炸弹II类/瞬爆型/D.冲撞型）。
 *
 * 形态：灵鱼摩蹉神使 → 灵鱼摩蹉圣神（三转，无需格子）→ 救世神·灵鱼摩蹉（四转，增加 2 条灵鱼、
 * 几率清理障碍）→ 至尊救世神（终转，增加 2 条灵鱼、清理遇到的路障）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、食神谱、图鉴与
 * 真爱结晶。分解兑换用金卡模板：货币是「神谕之石」，本体 4 形态 + 4 本技能书（占位图
 * `card_data_x`）+ 三 / 四 / 终转凭证各 3 张 + 进化凭证（真图 `x12101400`，「救世神摩蹉进化
 * 凭证」）；终转凭证 B / C 的兑换列照录 92。转职变化体现在形态能力里；附加说明的数值型
 * 机制与四转第 9 列灵鱼的攻击范围拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：两张原材料是逗猫棒与贪吃兔的二转形态（鼠鼠逗猫棒 / 暴走贪吃兔），写成 getter
 * 与两张材料卡互相引用，避免 object 初始化时互相触发。
 */
internal object MokshaFishEnvoyCard : DefenseCard {

    override val id: String = "x1112233a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "灵鱼摩蹉神使",
            image = "x1112233a",
            stage = CardStage.Base,
            ability = "化身为4条灵鱼，冲撞沿途遇到的老鼠",
        ),
        CardForm(
            name = "灵鱼摩蹉圣神",
            image = "x1139072b",
            stage = CardStage.Third,
            ability = "无需格子",
        ),
        CardForm(
            name = "救世神·灵鱼摩蹉",
            image = "x1139072c",
            stage = CardStage.Fourth,
            ability = "增加2条灵鱼，几率清理障碍",
        ),
        CardForm(
            name = "至尊救世神",
            image = "x1139072d",
            stage = CardStage.Final,
            ability = "增加2条灵鱼，清理遇到的路障",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/D.冲撞型",
        energy = "375",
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
                        60.0, 58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 45.0,
                        42.0, 39.0, 36.0, 32.0, 28.0, 24.0, 20.0, 15.0,
                        10.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「神谕之石」；技能书是占位图 `card_data_x`，进化凭证是真图 x12101400。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112233a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139072b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139072c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139072d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611243", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612243", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613243", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621243", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622243", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623243", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631243", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632243", decompose = 28, exchange = 92),
            DecomposeEntry(image = "x13633243", decompose = 28, exchange = 92),
            // 进化凭证：图是「救世神摩蹉进化凭证」x12101400。
            DecomposeEntry(image = "x12101400", decompose = 2, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 附加说明的数值型机制拆进人话解释；四转第 9 列的灵鱼可攻击第 8 和 9 列。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "召唤时间", content = "1.2/1.2/1.2/1.6秒"),
        CardTrait(title = "冲撞范围", content = "4行/4行/5行1列/7行1列"),
        CardTrait(title = "清除沿途障碍概率", content = "0%/0%/40%/100%"),
        CardTrait(title = "四转", content = "在第9列增加的1条灵鱼可以攻击到第8和9列"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：两张原材料默认用二转形态展示（鼠鼠逗猫棒 / 暴走贪吃兔）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(CatTeaserCard, GluttonousRabbitCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
