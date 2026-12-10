package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.berryDessertThaliaLateTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 冰块冷萃机：普通卡（追踪类/散点追踪），CSV `card_data_1.csv` 的「冰块冷萃机」一行。
 *
 * 形态：冰块冷萃机 → 低温冷萃机 → 迅捷冷萃机；不转全屏发射冰块攻击最多 4 只老鼠，
 * 一转攻击附加溅射、子弹 +1，二转子弹可集火、子弹 +1。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具
 * （冰块冷萃机(一转凭证A/B)、冰块冷萃机(二转凭证A/B/C)）。
 * 这张卡只在 `card_data_1.csv` 里有数据，且该表没有分解兑换字段，[decompose] 留空。
 * 食神谱「星云奶茶」攻击力 +20%。
 * 真爱结晶按 `card_desc.xml` 的「冰块冷萃机结晶」补。
 *
 * 售后服务：冰块全屏飞向单个目标（[AttackRoutes.ScatterTracking]）；拐卡名单是
 * 莓果点心 + 精灵龙加塔利亚神使的四转与终转（[berryDessertThaliaLateTrackingSlot]），
 * 另挂全能槽。冰块不会被反弹，不挂反弹槽。
 */
internal object IceColdBrewerCard : DefenseCard {

    override val id: String = "x11122260"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰块冷萃机",
            image = "x11122260",
            stage = CardStage.Base,
            ability = "全屏发射冰块攻击最多4只老鼠",
        ),
        CardForm(
            name = "低温冷萃机",
            image = "x1112226e",
            stage = CardStage.First,
            ability = "攻击附加溅射，子弹+1",
        ),
        CardForm(
            name = "迅捷冷萃机",
            image = "x1112226f",
            stage = CardStage.Second,
            ability = "子弹可集火，子弹+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "追踪类/散点追踪",
        energy = "295",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 70.0, 85.0, 100.0, 115.0, 130.0, 150.0, 180.0, 210.0,
                        240.0, 280.0, 360.0, 440.0, 540.0, 640.0, 840.0, 1040.0,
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
            6.0, 5.8, 5.6, 5.4, 5.2, 5.0, 4.8, 4.6,
            4.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264610", "x12264620", "x12264630", "x12264640"),
    )

    // 这张卡只在 card_data_1.csv 里出现，该表没有 decompose_* / get_* 字段，没有可展示的分解数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：价格与解锁层数照 CSV 的 transfer_certificate_info，凭证图取自 card_desc.xml。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611236", layer = "100"),
                TransferCertificatePiece(image = "x13612236", layer = "100"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "9500",
            totalPrice = "28500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621236", layer = "125"),
                TransferCertificatePiece(image = "x13622236", layer = "125"),
                TransferCertificatePiece(image = "x13623236", layer = "125"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change；「索敌方式」是散点追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击上限", content = "4/5/6"),
        CardTrait(title = "一转", content = "冰块附加3×3范围20%溅射伤害"),
        CardTrait(title = "二转", content = "冰块可集火"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "星云奶茶", effect = "攻击力提升20%", image = "card_data_cookery_3_40"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「冰块冷萃机结晶」（0x14900116）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "冰块冷萃机结晶",
        image = "x14900116",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 伤害为单体
        - 可索敌&攻击地鼠
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：莓果点心与精灵龙不限形态，另加塔利亚神使的四转与终转；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        berryDessertThaliaLateTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ScatterTracking
}
