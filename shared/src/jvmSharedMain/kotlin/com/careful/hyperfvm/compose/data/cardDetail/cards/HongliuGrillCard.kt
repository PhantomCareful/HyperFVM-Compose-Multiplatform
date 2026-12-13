package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.lineTrackingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 红柳烤串机：普通卡（追踪类/直线追踪），CSV `card_data_1.csv` 的「红柳烤串机」一行。
 *
 * 形态：红柳烤串机 → 茴香红柳烤串机 → 星火红柳烤串机；不转向全屏喷射追踪鼠军的红柳肉串、
 * 对魂系老鼠造成高额伤害，一转攻击力大幅提高，二转子弹 +1。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转形态；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 的 `transfer_certificate_info`，凭证图 id 取自 `card_desc.xml`
 * 的同名道具（红柳烤串机(一转凭证A/B)、红柳烤串机(二转凭证A/B/C)）。
 * 这张卡只在 `card_data_1.csv` 里有数据，且该表没有分解兑换字段，[decompose] 留空。
 * 食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：红柳肉串全屏飞向最近的目标、沿途穿透（[AttackRoutes.LineTracking]）；
 * 拐卡名单是「喷壶增幅卡」，实际候选是加速榨汁机、魔杖蛇、塔拉萨神使
 * （[lineTrackingSpraySlot]），另挂全能槽。肉串不会被反弹，不挂反弹槽。
 *
 * 相关卡片：二转（星火红柳烤串机）是金卡俱吠罗神使的合成材料之一。
 */
internal object HongliuGrillCard : DefenseCard {

    override val id: String = "x11122890"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "红柳烤串机",
            image = "x11122890",
            stage = CardStage.Base,
            ability = "向全屏喷射追踪鼠军的红柳肉串，对魂系老鼠造成高额伤害",
        ),
        CardForm(
            name = "茴香红柳烤串机",
            image = "x1112289e",
            stage = CardStage.First,
            ability = "攻击力大幅提高",
        ),
        CardForm(
            name = "星火红柳烤串机",
            image = "x1112289f",
            stage = CardStage.Second,
            ability = "子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/直线追踪",
        energy = "230",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0, 200.0, 230.0,
                        280.0, 330.0, 380.0, 480.0, 600.0, 750.0, 900.0, 1130.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        81.0, 94.0, 108.0, 135.0, 162.0, 189.0, 229.0, 270.0, 310.0,
                        378.0, 445.0, 513.0, 648.0, 810.0, 1012.0, 1215.0, 1525.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；技能书是 skill_image_id_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0210", "x122a0220", "x122a0230", "x122a0240"),
    )

    // 这张卡只在 card_data_1.csv 里出现，该表没有 decompose_* / get_* 字段，没有可展示的分解数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：价格与解锁层数照 CSV 的 transfer_certificate_info，凭证图取自 card_desc.xml。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3500",
            totalPrice = "7000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611332", layer = "55"),
                TransferCertificatePiece(image = "x13612332", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "8000",
            totalPrice = "24000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621332", layer = "100"),
                TransferCertificatePiece(image = "x13622332", layer = "100"),
                TransferCertificatePiece(image = "x13623332", layer = "100"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change；「索敌方式」是直线追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "索敌方式", content = "全屏索敌**最近**目标，穿透攻击沿途陆、空鼠军，命中后直线飞出"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 可直接攻击幽灵鼠且无视魂系鬼火减伤并对魂系老鼠造成1.3倍伤害
    """.trimIndent()

    // 相关卡片：这张卡是「俱吠罗神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(KuberaEnvoyCard)

    // 拐卡名单：加速榨汁机、魔杖蛇、塔拉萨神使都不限形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        lineTrackingSpraySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.LineTracking
}
