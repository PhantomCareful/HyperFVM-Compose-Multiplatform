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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 13周年时光机：普通卡（强力辅助类/冷却&复制&变星/C.星级变换）。
 *
 * 形态：13周年时光机（随机为本格卡片升星或者降星）→ 超载时光机（一转，作用范围扩大到 3×3）→
 * 未来时光机（二转，升星效果加强）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证（卡片数据为「无」），
 * 没有分解兑换数据。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，「变星机制说明」
 * （不转 / 一转 / 二转按 `### X转` 分节）与「附加说明」保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡克洛托神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object Anniversary13TimeMachineCard : DefenseCard {

    override val id: String = "x11322040"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "13周年时光机",
            image = "x11322040",
            stage = CardStage.Base,
            ability = "种下卡片后，随机为本格卡片升星或者降星",
        ),
        CardForm(
            name = "超载时光机",
            image = "x1132204e",
            stage = CardStage.First,
            ability = "作用范围扩大到3*3",
        ),
        CardForm(
            name = "未来时光机",
            image = "x1132204f",
            stage = CardStage.Second,
            ability = "升星效果加强",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/C.星级变换",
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
                        55.0, 54.0, 53.0, 52.0, 50.0, 48.0, 46.0, 43.0,
                        40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
                        16.0,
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

    // 没有转职凭证（卡片数据为「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.9秒"),
        CardTrait(title = "作用范围", content = "1×1/3×3/3×3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 变星机制说明的「不转 / 一转 / 二转」按 `### X转` 三级标题分节，表格保留原文。
    override val notes: String = """
        ## 变星机制说明
        ### 不转
        |-3|-2|-1|+1|+2|+3|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |/|15%|45%|30%|10%|/|

        ### 一转
        |-3|-2|-1|+1|+2|+3|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |/|15%|45%|30%|10%|/|

        ### 二转
        |-3|-2|-1|+1|+2|+3|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |5%|15%|20%|35%|20%|5%|

        ## 附加说明
        - 该类卡为范围内卡升降星，最高16星，最低0星
        - 未作用于任何卡则清空自身CD
    """.trimIndent()

    // 相关卡片：本卡是合成金卡克洛托神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ClothoEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
