package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardFusion
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionEffect
import com.careful.hyperfvm.compose.data.cardDetail.FusionHealthKind
import com.careful.hyperfvm.compose.data.cardDetail.FusionSeries
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fusionNumbers
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 葡萄味软糖：融合卡，承载类（木盘 / 棉花两用），CSV `card_data_2.csv` 的「葡萄味软糖」一行。
 *
 * 形态：葡萄味软糖 → 彩虹棉花软糖（体力大幅度提升）→ 无敌猫猫软糖（一次可种下3个）。
 * 合成材料：魔导士软糖（魔法软糖二转）+ 萄萄泡泡糖（泡泡糖二转）→ 葡萄味软糖；
 * 彩虹棉花糖（棉花糖二转）→ 彩虹棉花软糖；无敌猫猫盘（猫猫盘二转）→ 无敌猫猫软糖。
 * 四张材料卡的详情页都已重制，相关卡片一栏双向互相跳转（[relatedFusionMaterials]）。
 *
 * 融合卡没有转职凭证，凭证一栏不展示。
 * 星级曲线取自 CSV 的 `star`：一张「体力」表两行——作为盘子（实际数值）、作为棉花
 * （CSV 以万为单位，0.36 万 → 3600）、一张「承受时长」表（岩浆/海底与毒气，单位为分钟）。
 * 承受时长由棉花体力现算：岩浆 / 海底每秒 10 点、毒气每秒 100 点，最多撑到
 * 20 分钟（棉花自动销毁）；品阶附加抬高棉花体力后，时长跟着变长（[StatRow.healthDrainPerSecond]）。
 * 品阶数据取自 CSV 的 `star_fusion`：泡泡时间只展示；深度融合 / 灵魂融合各给一次
 * 木盘体力与棉花体力附加，两路附加在星级表的对应体力行上现算（[StatRow.fusionHealth]），
 * 棉花那两行同样把「万」换成实际数值。CSV 的「木盘总附加 / 棉花总附加」是两段相加的结果，
 * 不迁移，界面上按开关与滑杆现算。`star_fusion_M` / `star_fusion_U`（XVII / XVIII）没开放，不迁移。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据、食神谱与图鉴，也没有卡片属性。
 *
 * 这张卡既当木盘又当棉花，和材料里「承载类」不分细分类别的魔法软糖一样；拐槽留空。
 */
internal object GrapeGummyCard : DefenseCard {

    override val id: String = "x11700090"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "葡萄味软糖",
            image = "x11700090",
            stage = CardStage.FusionInitial,
            ability = "放置时在本格产生一个泡泡黏住路过的老鼠",
        ),
        CardForm(
            name = "彩虹棉花软糖",
            image = "x1170009e",
            stage = CardStage.FusionDeep,
            ability = "体力大幅度提升",
        ),
        CardForm(
            name = "无敌猫猫软糖",
            image = "x1170009f",
            stage = CardStage.FusionSoul,
            ability = "一次可种下3个",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：0。
    override val profile: CardProfile = CardProfile(
        health = "可强化/升阶",
        cooldown = "技能可提升",
        category = "承载类",
        energy = "0",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
    // 同一块「体力」表的两行各吃品阶里的对应一路附加：盘子对盘子、棉花对棉花。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            // 行标签带「体力」词尾，表头拆成「体力」与「作为盘子 / 作为棉花」两行。
            rows = listOf(
                StatRow(
                    label = "作为盘子体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 130.0,
                        150.0, 170.0, 210.0, 250.0, 290.0, 330.0, 370.0, 410.0,
                        450.0,
                    ),
                    fusionHealth = FusionHealthKind.Plate,
                ),
                StatRow(
                    label = "作为棉花体力",
                    kind = StatKind.Health,
                    // CSV 以万为单位（0.36 ~ 1.25 万），这里写实际数值。
                    values = stars(
                        3600.0, 3800.0, 4000.0, 4200.0, 4500.0, 4800.0, 5100.0, 5700.0,
                        6300.0, 6900.0, 7700.0, 8500.0, 9300.0, 10100.0, 10900.0, 11700.0,
                        12500.0,
                    ),
                    fusionHealth = FusionHealthKind.Cotton,
                ),
            ),
        ),
        StatBlock(
            title = "承受时长",
            kind = StatKind.Other,
            // 表头第三行；表头两行是「承受时长」与行标签（岩浆/海底、毒气）。
            unit = "单位为分钟",
            // 两行都带 `healthDrainPerSecond`：界面按棉花体力（含品阶附加）现算，
            // `values` 保留 CSV 原值当底稿，与旧数据逐格对得上。
            rows = listOf(
                StatRow(
                    label = "岩浆/海底",
                    kind = StatKind.Other,
                    values = stars(
                        6.0, 6.33, 6.67, 7.0, 7.5, 8.0, 8.5, 9.5,
                        10.5, 11.5, 12.8, 14.2, 15.5, 16.8, 18.2, 19.5,
                        20.0,
                    ),
                    healthDrainPerSecond = 10.0,
                ),
                StatRow(
                    label = "毒气",
                    kind = StatKind.Other,
                    values = stars(
                        0.6, 0.63, 0.67, 0.7, 0.75, 0.8, 0.85, 0.95,
                        1.05, 1.15, 1.28, 1.42, 1.55, 1.68, 1.82, 1.95,
                        2.08,
                    ),
                    healthDrainPerSecond = 100.0,
                ),
            ),
        ),
    )

    // 品阶：CSV 的 star_fusion / star_fusion_detail / star_fusion_1..16。
    // 泡泡时间只展示；四个体力附加行按深度融合 / 灵魂融合两段参与星级表的体力列计算，
    // 棉花那两行把 CSV 的「万」换成实际数值。CSV 的「木盘总附加 / 棉花总附加」两列是
    // 深度 + 灵魂手动相加的结果，不迁移，界面上按开关与滑杆现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "泡泡时间",
                kind = StatKind.Other,
                values = fusionNumbers(
                    16.0, 17.0, 18.0, 19.0, 20.0, 21.0, 22.0, 23.0,
                    25.0, 27.0, 29.0, 31.0, 34.0, 37.0, 40.0, 45.0,
                ),
            ),
            FusionSeries(
                title = "木盘体力附加",
                label = "深度融合",
                kind = StatKind.Health,
                values = fusionNumbers(
                    50.0, 80.0, 110.0, 140.0, 170.0, 200.0, 230.0, 260.0,
                    310.0, 360.0, 410.0, 510.0, 620.0, 750.0, 900.0, 1100.0,
                ),
                effect = FusionEffect.DeepPlateHealth,
            ),
            FusionSeries(
                title = "木盘体力附加",
                label = "灵魂融合",
                kind = StatKind.Health,
                values = fusionNumbers(
                    50.0, 80.0, 110.0, 140.0, 170.0, 200.0, 230.0, 260.0,
                    310.0, 360.0, 410.0, 510.0, 620.0, 750.0, 900.0, 1100.0,
                ),
                effect = FusionEffect.SoulPlateHealth,
            ),
            FusionSeries(
                title = "棉花体力附加",
                label = "深度融合",
                kind = StatKind.Health,
                // CSV 以万为单位（3.04 ~ 10 万），这里写实际数值。
                values = fusionNumbers(
                    30400.0, 32000.0, 33600.0, 36000.0, 38400.0, 40800.0, 45600.0, 50400.0,
                    55200.0, 61600.0, 68000.0, 74400.0, 80800.0, 87200.0, 93600.0, 100000.0,
                ),
                effect = FusionEffect.DeepCottonHealth,
            ),
            FusionSeries(
                title = "棉花体力附加",
                label = "灵魂融合",
                kind = StatKind.Health,
                // CSV 以万为单位（0.76 ~ 2.5 万），这里写实际数值。
                values = fusionNumbers(
                    7600.0, 8000.0, 8400.0, 9000.0, 9600.0, 10200.0, 11400.0, 12600.0,
                    13800.0, 15400.0, 17000.0, 18600.0, 20200.0, 21800.0, 23400.0, 25000.0,
                ),
                effect = FusionEffect.SoulCottonHealth,
            ),
        ),
    )

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            7.0, 6.5, 6.0, 5.5, 5.0, 4.5, 4.0, 3.5,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262110", "x12262120", "x12262130", "x12262140"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(
            title = "初级融合",
            content = "释放泡泡黏住路过陆、地鼠军，泡泡持续 [泡泡时间] 秒后消失，对自身和右方1格造成灰烬爆炸",
        ),
        CardTrait(title = "深度融合", content = "体力大幅度提升"),
        CardTrait(title = "灵魂融合", content = "一次可种下3个"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 死亡产生3×3十字范围灰烬爆炸
        - 岩浆&海水的伤害为每秒10点
        - 毒气的伤害为每秒100点
        - 作为棉花糖使用时，在场**20分钟**后自动销毁
    """.trimIndent()

    // 相关卡片：四张材料卡的详情页都已建好，按 CSV 的合成顺序列出它们参与的融合阶段；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            MagicGummyCard to CardStage.FusionInitial,
            BubbleGumCard to CardStage.FusionInitial,
            CottonCandyCard to CardStage.FusionDeep,
            CatPlateCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
