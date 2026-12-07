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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 棉花糖：普通卡，承载类/棉花类，CSV `card_data_1.csv` 的「棉花糖」一行。
 *
 * 形态：棉花糖 → 草莓棉花糖（耗能为0）→ 彩虹棉花糖（体力大幅度提升，死亡产生单格爆炸）。
 * 星级表按 CSV 的 `star_detail` 拆两块：
 * 「体力」两行分别是不转与二转的体力，CSV 以万为单位（0.36 万 → 3600），迁过来直接写实际数值；
 * 「承受时长」带单位说明「单位为分钟」，四行按转数与场景拆分（不转 / 二转 × 岩浆/海底、毒气），
 * 二转在岩浆/海底的承受时长恒为 20 分钟。
 *
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * CSV 的 `additional_info` 是三条通用说明，进小贴士；没有食神谱、图鉴与分解兑换数据。
 *
 * 二转「彩虹棉花糖」是融合卡「葡萄味软糖」深度融合的材料（[relatedFusionCard]）。
 * 承载卡不发子弹、也不参与攻击力计算，拐槽留空。
 */
internal object CottonCandyCard : DefenseCard {

    override val id: String = "x11370025"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "棉花糖",
            image = "x11370025",
            stage = CardStage.Base,
            ability = "只能放在空中或岩浆上承载卡片",
        ),
        CardForm(
            name = "草莓棉花糖",
            image = "x1137002e",
            stage = CardStage.First,
            ability = "耗能为0",
        ),
        CardForm(
            name = "彩虹棉花糖",
            image = "x1137002f",
            stage = CardStage.Second,
            ability = "体力大幅度提升，死亡产生单格爆炸",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：不转 25，一转后不耗能。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "承载类/棉花类",
        energy = "25/0/0",
        subCard = "差卡😡/中卡😭/好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转体力",
                    kind = StatKind.Health,
                    // CSV 以万为单位（0.36 ~ 1.25 万），这里写实际数值。
                    values = stars(
                        3600.0, 3800.0, 4000.0, 4200.0, 4500.0, 4800.0, 5100.0, 5700.0,
                        6300.0, 6900.0, 7700.0, 8500.0, 9300.0, 10100.0, 10900.0, 11700.0,
                        12500.0,
                    ),
                ),
                StatRow(
                    label = "二转体力",
                    kind = StatKind.Health,
                    // CSV 以万为单位（3.6 ~ 12.5 万），这里写实际数值。
                    values = stars(
                        36000.0, 38000.0, 40000.0, 42000.0, 45000.0, 48000.0, 51000.0, 57000.0,
                        63000.0, 69000.0, 77000.0, 85000.0, 93000.0, 101000.0, 109000.0, 117000.0,
                        125000.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "承受时长",
            kind = StatKind.Other,
            // 表头第三行；表头两行是「承受时长」与行标签（不转·岩浆/海底、二转·毒气……）。
            unit = "单位为分钟",
            rows = listOf(
                StatRow(
                    label = "不转·岩浆/海底",
                    kind = StatKind.Other,
                    values = stars(
                        6.0, 6.33, 6.67, 7.0, 7.5, 8.0, 8.5, 9.5,
                        10.5, 11.5, 12.8, 14.2, 15.5, 16.8, 18.2, 19.5,
                        20.0,
                    ),
                ),
                StatRow(
                    label = "不转·毒气",
                    kind = StatKind.Other,
                    values = stars(
                        0.6, 0.63, 0.67, 0.7, 0.75, 0.8, 0.85, 0.95,
                        1.05, 1.15, 1.28, 1.42, 1.55, 1.68, 1.82, 1.95,
                        2.08,
                    ),
                ),
                StatRow(
                    label = "二转·岩浆/海底",
                    kind = StatKind.Other,
                    // CSV 原文每格都是 20，承受时长封顶 20 分钟。
                    values = stars(
                        20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0,
                        20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0,
                        20.0,
                    ),
                ),
                StatRow(
                    label = "二转·毒气",
                    kind = StatKind.Other,
                    values = stars(
                        6.0, 6.33, 6.67, 7.0, 7.5, 8.0, 8.5, 9.5,
                        10.5, 11.5, 12.8, 14.2, 15.5, 16.8, 18.2, 19.5,
                        20.0,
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
            10.0, 9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0,
            2.0,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 8000),
        costImages = listOf("x12220710", "x12220720", "x12220730", "x12220740"),
    )

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    // 转职凭证：价格与解锁层数照 CSV 的 transfer_certificate_info。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "300",
            totalPrice = "600",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611277", layer = "20"),
                TransferCertificatePiece(image = "x13612277", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2500",
            totalPrice = "7500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621277", layer = "45"),
                TransferCertificatePiece(image = "x13622277", layer = "50"),
                TransferCertificatePiece(image = "x13623277", layer = "55"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "死亡造成单格灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 岩浆&海水的伤害为每秒10点
        - 毒气的伤害为每秒100点
        - 在场20分钟后自动销毁
    """.trimIndent()

    // 相关卡片：二转是葡萄味软糖深度融合的材料；写成 getter，两边互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(GrapeGummyCard, CardStage.FusionDeep)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
