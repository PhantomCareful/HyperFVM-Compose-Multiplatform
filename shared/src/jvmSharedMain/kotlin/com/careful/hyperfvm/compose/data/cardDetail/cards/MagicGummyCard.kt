package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionHealthKind
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 魔法软糖：普通卡，承载类（木盘 / 棉花两用），CSV `card_data_1.csv` 的「魔法软糖」一行。
 *
 * 形态：魔法软糖 → 魔法师软糖 → 魔导士软糖（不需要耗能）。
 * 星级表按 CSV 的 `star_detail` 拆两块：
 * 「体力」一张表两行——「作为盘子」是木盘类体力（实际数值），
 * 「作为棉花」是棉花类体力，CSV 以万为单位（0.36 万 → 3600），迁过来直接写实际数值；
 * 「承受时长」带单位说明「单位为分钟」，两行分别是在岩浆/海底与毒气中的承受时长。
 * 它既能当木盘又能当棉花，所以 CSV 的 `category` 只写「承载类」，没有细分类别。
 *
 * 这个「两用」正好对应融合卡葡萄味软糖的品阶附加：木盘体力与棉花体力两条曲线
 * 各吃一路附加（[StatRow.fusionHealth]），数据取自 CSV 的 `star` 前两行。
 * 转职凭证与 `additional_info` 都按 CSV 原文；没有分解兑换数据。
 *
 * 二转「魔导士软糖」是融合卡「葡萄味软糖」初级融合的材料（[relatedFusionCard]）。
 * 承载卡不发子弹、也不参与攻击力计算，拐槽留空。
 */
internal object MagicGummyCard : DefenseCard {

    override val id: String = "x11370070"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "魔法软糖",
            image = "x11370070",
            stage = CardStage.Base,
            ability = "能够变形的软糖精灵，放在水面、岩浆上或者空中都可以承载卡片",
        ),
        CardForm(
            name = "魔法师软糖",
            image = "x1137007e",
            stage = CardStage.First,
            ability = "水面消失产生3×3十字爆炸",
        ),
        CardForm(
            name = "魔导士软糖",
            image = "x1137007f",
            stage = CardStage.Second,
            ability = "不需要耗能",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：不转 25，一转后不耗能。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "承载类",
        energy = "25/25/0",
        subCard = "差卡😡",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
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
            rows = listOf(
                StatRow(
                    label = "岩浆/海底",
                    kind = StatKind.Other,
                    values = stars(
                        6.0, 6.33, 6.67, 7.0, 7.5, 8.0, 8.5, 9.5,
                        10.5, 11.5, 12.8, 14.2, 15.5, 16.8, 18.2, 19.5,
                        20.0,
                    ),
                ),
                StatRow(
                    label = "毒气",
                    kind = StatKind.Other,
                    values = stars(
                        0.6, 0.63, 0.67, 0.7, 0.75, 0.8, 0.85, 0.95,
                        1.05, 1.15, 1.28, 1.42, 1.55, 1.68, 1.82, 1.95,
                        2.08,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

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

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    /** CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。 */
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "死亡造成3×3十字灰烬爆炸，作为盘子时可铲触"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 岩浆&海水的伤害为每秒10点
        - 毒气的伤害为每秒100点
        - 作为棉花糖使用时，在场**20分钟**后自动销毁
    """.trimIndent()

    // 相关卡片：二转是葡萄味软糖初级融合的材料；写成 getter，两边互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(GrapeGummyCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
