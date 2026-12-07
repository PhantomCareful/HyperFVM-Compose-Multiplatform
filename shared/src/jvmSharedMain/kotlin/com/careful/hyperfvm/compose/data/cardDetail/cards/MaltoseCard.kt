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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 麦芽糖：普通卡，承载类/棉花类，CSV `card_data_1.csv` 的「麦芽糖」一行。
 *
 * 形态：麦芽糖 → 莓莓麦芽糖（不消耗能量）；CSV 的二转写的是「暂未开放」，只记两个形态。
 * 星级表按 CSV 的 `star_detail` 拆两块：
 * 「体力」的 CSV 以万为单位（3.6 万 → 36000），迁过来直接写实际数值；
 * 「承受时长」带单位说明「单位为分钟」，两行分别是在岩浆/海底与毒气中的承受时长，
 * 岩浆/海底恒定 20 分钟。
 * 没有二转，转职凭证只有一转的两张（两张的解锁层数在 CSV 里都写 95）。
 * CSV 的 `transfer_change` 是「无」，没有转职变化的人话解释；
 * `additional_info` 是三条通用说明，进小贴士；没有食神谱、图鉴与分解兑换数据。
 *
 * 承载卡不发子弹、也不参与攻击力计算，拐槽留空。
 */
internal object MaltoseCard : DefenseCard {

    override val id: String = "x11370060"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "麦芽糖",
            image = "x11370060",
            stage = CardStage.Base,
            ability = "可在果汁上承载美食卡片，在空中变身棉花糖",
        ),
        CardForm(
            name = "莓莓麦芽糖",
            image = "x1137006e",
            stage = CardStage.First,
            ability = "不消耗能量",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：不转 55，一转后不耗能。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "承载类/棉花类",
        energy = "55/0",
        subCard = "差卡😡",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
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
            // 表头第三行；表头两行是「承受时长」与行标签（岩浆/海底、毒气）。
            unit = "单位为分钟",
            rows = listOf(
                StatRow(
                    label = "岩浆/海底",
                    kind = StatKind.Other,
                    // CSV 原文每格都是 20，承受时长封顶 20 分钟。
                    values = stars(
                        20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0,
                        20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0, 20.0,
                        20.0,
                    ),
                ),
                StatRow(
                    label = "毒气",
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
            7.0, 6.5, 6.0, 5.5, 5.0, 4.5, 4.0, 3.5,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258810", "x12258820", "x12258830", "x12258840"),
    )

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    // 转职凭证：二转还没开放，只有一转的两张（两张的解锁层数都写 95）。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2000",
            totalPrice = "4000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611174", layer = "95"),
                TransferCertificatePiece(image = "x13612174", layer = "95"),
            ),
        ),
    )

    /** CSV 的 `transfer_change` 是「无」，没有转职变化的人话解释。 */
    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 岩浆&海水的伤害为每秒10点
        - 毒气的伤害为每秒100点
        - 在场20分钟后自动销毁
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
