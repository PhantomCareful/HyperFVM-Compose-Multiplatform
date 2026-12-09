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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 糖葫芦炮弹：普通卡（专业防空/纯对空类），CSV `card_data_1.csv` 的「糖葫芦炮弹」一行。
 *
 * 形态：糖葫芦炮弹 → 水果糖葫芦弹 → 七彩糖葫芦弹。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态（一转威力提高20%）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱「冰糖葫芦」同时增幅大力神（赫丘利神使）与本卡，攻击力 +15%；
 * 真爱结晶按 `card_desc.xml` 的「糖葫芦结晶」补成攻击型（1.01~1.5 倍）。
 * CSV 的 `corresponding_fusion_card_name` 是融合卡「糖葫芦耗油双菇」，二转形态七彩糖葫芦弹
 * 参与那张卡的灵魂融合，已通过「相关卡片」互跳（[HotdogMushroomCard]）。
 *
 * 售后服务：纯对空炮弹（[AttackRoutes.AntiAir]）自动索敌、只打空中鼠军，CSV 的拐卡
 * 名单是「无」——任何子弹类 / 名单类增幅都不作用于它；食神谱、图鉴、真爱结晶与
 * 全能增幅照常生效，这个大类不支持反弹，不挂反弹槽。
 */
internal object TanghuluCannonCard : DefenseCard {

    override val id: String = "x11130280"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "糖葫芦炮弹",
            image = "x11130280",
            stage = CardStage.Base,
            ability = "释放炮弹轰击空中敌人",
        ),
        CardForm(
            name = "水果糖葫芦弹",
            image = "x1113028e",
            stage = CardStage.First,
            ability = "威力提高20%",
        ),
        CardForm(
            name = "七彩糖葫芦弹",
            image = "x1113028f",
            stage = CardStage.Second,
            ability = "增加一发炮弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/纯对空类",
        energy = "175/200/250",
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
                        100.0, 110.0, 120.0, 130.0, 150.0, 170.0, 190.0, 230.0,
                        270.0, 310.0, 360.0, 410.0, 460.0, 510.0, 560.0, 610.0,
                        660.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 132.0, 144.0, 156.0, 180.0, 204.0, 228.0, 276.0,
                        324.0, 372.0, 432.0, 492.0, 552.0, 612.0, 672.0, 732.0,
                        792.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.0, 2.8, 2.6, 2.4, 2.2, 2.0, 1.8, 1.6,
            1.4,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241010", "x12241020", "x12241030", "x12241040"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611069", layer = "75"),
                TransferCertificatePiece(image = "x13612069", layer = "85"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10000",
            totalPrice = "30000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621069", layer = "95"),
                TransferCertificatePiece(image = "x13622069", layer = "105"),
                TransferCertificatePiece(image = "x13623069", layer = "115"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰糖葫芦", effect = "攻击力提升15%", image = "card_data_cookery_3_28"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「糖葫芦结晶」（0x14900014）补，
    // 「嵌入真爱谱中，可以加强糖葫芦的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "糖葫芦结晶",
        image = "x14900014",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 攻击前摇0.95秒
    """.trimIndent()

    // 相关卡片：本卡是合成金卡赫丘利神使的材料之一（CSV 的 corresponding_golden_card_name），
    // 二转七彩糖葫芦弹同时参与融合卡糖葫芦耗油双菇的灵魂融合（CSV 的 corresponding_fusion_card_name）。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HerculesEnvoyCard) +
            relatedFusionCard(HotdogMushroomCard, CardStage.FusionSoul)

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.AntiAir
}
