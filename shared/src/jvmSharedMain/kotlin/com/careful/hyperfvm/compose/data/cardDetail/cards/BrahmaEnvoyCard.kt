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
 * 梵天神使：金卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：梵天神使 → 梵天圣神（三转，变身产生 5×5 范围爆炸）→ 创造神·梵天（四转，变身数量增加 1 个）→
 * 至尊创造神（终转，变身数量 +2，可同时复制 5 张卡）。星级曲线（0~16 星），只有一条
 * 「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证、
 * 食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，「复制机制说明」保存在 [notes]，
 * 其中带三张九宫格表格（原序号表 + 两张用四转大图标出「复制中 / 复制后」的位置表）。
 *
 * 分解兑换用金卡模板：货币是「神谕之石」，本体 4 形态 + 4 本技能书（占位图 `card_data_x`）+
 * 三 / 四 / 终转凭证各 3 张 + 进化凭证（x12101000）；三转凭证分解 16、四转凭证兑换 98、
 * 进化凭证分解 12，其余全 0，均照录。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：两张原材料是幻幻鸡与圣诞包裹的二转形态（导师幻幻鸡 / 至尊圣诞包裹），写成 getter，
 * 金卡与材料卡互相引用，避免 object 初始化时互相触发。
 */
internal object BrahmaEnvoyCard : DefenseCard {

    override val id: String = "x1139070a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "梵天神使",
            image = "x1139070a",
            stage = CardStage.Base,
            ability = "变身出2张上一次种下的卡片，不能用于对战和同类卡片",
        ),
        CardForm(
            name = "梵天圣神",
            image = "x1139070b",
            stage = CardStage.Third,
            ability = "变身产生5×5范围爆炸",
        ),
        CardForm(
            name = "创造神·梵天",
            image = "x1139070c",
            stage = CardStage.Fourth,
            ability = "变身数量增加1个",
        ),
        CardForm(
            name = "至尊创造神",
            image = "x1139070d",
            stage = CardStage.Final,
            ability = "变身数量+2，可同时复制5张卡",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "325",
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
                        55.0, 54.0, 53.0, 52.0, 50.0, 48.0, 46.0, 43.0,
                        40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
                        15.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「神谕之石」；技能书是占位图 `card_data_x`，兑换列照录。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1139070a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139070b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139070c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139070d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611219", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13612219", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13613219", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13621219", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13622219", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13623219", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13631219", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13632219", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13633219", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12101000", decompose = 12, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.7/2/2/1.2秒"),
        CardTrait(title = "变身数量", content = "2/2/3/5"),
        CardTrait(title = "三转", content = "5×5范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 复制机制说明：原序号表之后补两张带四转大图的位置表（表格单元格写图片标记）。
    override val notes: String = """
        ## 复制机制说明
        - 在①处放置创造神，按照序号**由小到大**顺序检索，若有障碍则顺延至下一位，以此类推（详见下面的示意图）。并且**有且只会在自身为中心3×3范围内放置**
        - 复制**终转天后**时范围变为5×5

        |👇|👇|👇|
        |:----:|:----:|:----:|
        |⑥|②|⑧|
        |⑤|①|④|
        |⑦|③|⑨|

        |复|制|中|
        |:---:|:---:|:---:|
        | |![水神·忒提丝](x1112207c_big)|![水神·忒提丝](x1112207c_big)|
        |![水神·忒提丝](x1112207c_big)|![创造神·梵天](x1139070c_big)| |
        |![水神·忒提丝](x1112207c_big)|![水神·忒提丝](x1112207c_big)| |

        |复|制|后|
        |:---:|:---:|:---:|
        |![大力神·赫丘利](x1112041c_big)|![水神·忒提丝](x1112207c_big)|![水神·忒提丝](x1112207c_big)|
        |![水神·忒提丝](x1112207c_big)|![大力神·赫丘利](x1112041c_big)|![大力神·赫丘利](x1112041c_big)|
        |![水神·忒提丝](x1112207c_big)|![水神·忒提丝](x1112207c_big)| |
    """.trimIndent()

    // 相关卡片：两张原材料卡（二转形态）；写成 getter，金卡与材料卡互相引用，
    // 初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(PhantomChickenCard, ChristmasParcelCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
