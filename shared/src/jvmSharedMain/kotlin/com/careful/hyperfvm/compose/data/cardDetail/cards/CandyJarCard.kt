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
 * 糖果罐子：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：糖果罐子 → 瞬息糖果罐子（前摇时间缩短，强力爆炸概率提高）→ 核爆糖果罐子（低威力的炸弹
 * 会再触发 1 次全屏爆炸）。星级曲线（0~16 星），只有一条「攻击力」曲线；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」。这张卡没有分解兑换数据，没有转职凭证、
 * 食神谱、图鉴与真爱结晶；二转机制记在 [traits]，附加说明的糖果概率按不转 / 一转拆成两张
 * Markdown 表格保存在 [notes]。
 *
 * 售后服务：虽然星级表有攻击力曲线，但实际伤害是固定 900 灰烬爆炸（各类糖果的爆炸范围不同），
 * 不挂拐槽、不做攻击力计算。
 */
internal object CandyJarCard : DefenseCard {

    override val id: String = "x11120960"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "糖果罐子",
            image = "x11120960",
            stage = CardStage.Base,
            ability = "种下糖果罐子可以随机变出不同爆炸效果的糖果",
        ),
        CardForm(
            name = "瞬息糖果罐子",
            image = "x1112096e",
            stage = CardStage.First,
            ability = "前摇时间缩短，强力爆炸概率提高",
        ),
        CardForm(
            name = "核爆糖果罐子",
            image = "x1112096f",
            stage = CardStage.Second,
            ability = "低威力的炸弹会再触发1次全屏爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "技能可提升",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "315",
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
                        450.0, 500.0, 550.0, 600.0, 650.0, 700.0, 750.0, 800.0,
                        850.0, 900.0, 950.0, 1000.0, 1100.0, 1200.0, 1300.0, 1400.0,
                        1500.0,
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
            40.0, 38.0, 36.0, 34.0, 32.0, 30.0, 25.0, 20.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262510", "x12262520", "x12262530", "x12262540"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(
            title = "二转",
            content = "蓝色3×3十字爆炸后附加1次粉色全屏十字爆炸；绿色3×3爆炸后附加1次红色全屏爆炸",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 各种糖果效果说明：按游戏原文的「不转 / 一转」概率拆成两张 Markdown 表格
    // （爆炸类型 / 爆炸效果 / 概率），最后一条附加说明保持不动。
    override val notes: String = """
        ## 附加说明
        ### 不转概率
        |爆炸类型|爆炸效果|概率|
        |:----:|:----:|:----:|
        |蓝色十字|3×3十字|33.33%|
        |绿色星星|3×3|33.33%|
        |粉色十字|全屏十字|22.22%|
        |红色星星|全屏|11.11%|

        ### 一转概率
        |爆炸类型|爆炸效果|概率|
        |:----:|:----:|:----:|
        |蓝色十字|3×3十字|20%|
        |绿色星星|3×3|25%|
        |粉色十字|全屏十字|30%|
        |红色星星|全屏|25%|

        ### 两种十字爆炸中心均无二倍伤
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 实际伤害是固定 900 灰烬爆炸、没有攻击力计算：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
