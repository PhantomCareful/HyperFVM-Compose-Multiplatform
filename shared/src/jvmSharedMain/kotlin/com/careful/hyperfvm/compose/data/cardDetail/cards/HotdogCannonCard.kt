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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 热狗大炮：普通卡（专业防空/陆空兼备类/A），CSV `card_data_1.csv` 的「热狗大炮」一行。
 *
 * 形态：热狗大炮 → 热狗高射炮 → 热狗榴弹炮。
 * 转职凭证的价格与解锁层数照 CSV 原文；凭证图从 `card_desc.xml` 反查
 * （一转 30/40 层对应 A/B 两件，二转 50/55/60 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * CSV 的 `corresponding_fusion_card_name` 是融合卡「热狗耗油双菇」，二转形态热狗榴弹炮
 * 参与那张卡的初级融合，已通过「相关卡片」互跳（[HotdogMushroomCard]）。
 *
 * 售后服务：对空对地都是直线炮弹，但 CSV 的拐卡名单是「无」——
 * 任何子弹类 / 名单类增幅都不作用于它（[AttackRoutes.GroundAir]）；全能增幅照常生效，
 * 陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object HotdogCannonCard : DefenseCard {

    override val id: String = "x11130140"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "热狗大炮",
            image = "x11130140",
            stage = CardStage.Base,
            ability = "能向地面和空中发射强力热狗炮弹",
        ),
        CardForm(
            name = "热狗高射炮",
            image = "x1113014e",
            stage = CardStage.First,
            ability = "对空多发一粒炮弹",
        ),
        CardForm(
            name = "热狗榴弹炮",
            image = "x1113014f",
            stage = CardStage.Second,
            ability = "对空对地各多发一粒炮弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 55.0, 60.0, 65.0, 75.0, 85.0, 95.0, 115.0,
                        135.0, 155.0, 210.0, 235.0, 260.0, 285.0, 310.0, 335.0,
                        360.0,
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
            3.5, 3.4, 3.3, 3.2, 3.0, 2.8, 2.6, 2.4,
            2.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12211410", "x12211420", "x12211430", "x12211440"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611034", layer = "30"),
                TransferCertificatePiece(image = "x13612034", layer = "40"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3500",
            totalPrice = "10500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621034", layer = "50"),
                TransferCertificatePiece(image = "x13622034", layer = "55"),
                TransferCertificatePiece(image = "x13623034", layer = "60"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2+1/3+1/4+2（对空+对地，**实际二转稳定对空只有3发**）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「热狗大炮结晶」（0x14900006）补，
    // 「嵌入真爱谱中，可以加强热狗大炮的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "热狗大炮结晶",
        image = "x14900006",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 攻击空军时长高
        - 二转热狗大炮的子弹数飘忽不定，忽多忽少，最多可以连射7发子弹，但稳定子弹数为3发
    """.trimIndent()

    // 相关卡片：二转形态热狗榴弹炮参与融合卡热狗耗油双菇的初级融合
    // （CSV 的 corresponding_fusion_card_name）。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(HotdogMushroomCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
