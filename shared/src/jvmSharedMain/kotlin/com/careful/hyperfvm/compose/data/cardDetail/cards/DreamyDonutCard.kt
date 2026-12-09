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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 梦幻多拿滋：普通卡（专业防空/陆空兼备类/A），CSV `card_data_1.csv` 的「梦幻多拿滋」一行。
 *
 * 形态：梦幻多拿滋 → 仙女多拿滋 → 女王多拿滋。
 * 转职凭证的价格与解锁层数照 CSV 原文；凭证图从 `card_desc.xml` 反查
 * （一转 90/90 层对应 A/B 两件，二转 140/140/140 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 食神谱「星云奶茶」攻击力 +15%。
 *
 * 售后服务：对空对地都是直线炮弹，但 CSV 的拐卡名单是「无」——
 * 任何子弹类 / 名单类增幅都不作用于它（[AttackRoutes.GroundAir]）；全能增幅照常生效，
 * 陆空兼备类不支持反弹，不挂反弹槽。
 *
 * 相关卡片：本卡是合成金卡埃罗斯神使的材料之一（CSV 的 corresponding_golden_card_name）。
 */
internal object DreamyDonutCard : DefenseCard {

    override val id: String = "x11122250"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "梦幻多拿滋",
            image = "x11122250",
            stage = CardStage.Base,
            ability = "连续发射2个美味的多拿滋子弹攻击本行鼠军，优先空中",
        ),
        CardForm(
            name = "仙女多拿滋",
            image = "x1112225e",
            stage = CardStage.First,
            ability = "攻击附加溅射伤害",
        ),
        CardForm(
            name = "女王多拿滋",
            image = "x1112225f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        energy = "200",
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
                        100.0, 110.0, 120.0, 130.0, 140.0, 160.0, 180.0, 200.0,
                        230.0, 260.0, 290.0, 320.0, 360.0, 400.0, 440.0, 480.0,
                        520.0,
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
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.0,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264510", "x12264520", "x12264530", "x12264540"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3500",
            totalPrice = "7000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611235", layer = "90"),
                TransferCertificatePiece(image = "x13612235", layer = "90"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "11000",
            totalPrice = "33000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621235", layer = "140"),
                TransferCertificatePiece(image = "x13622235", layer = "140"),
                TransferCertificatePiece(image = "x13623235", layer = "140"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3"),
        CardTrait(title = "溅射伤害", content = "3×3范围0/25%/25%"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "星云奶茶", effect = "攻击力提升15%", image = "card_data_cookery_3_40"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「梦幻多拿滋结晶」（0x14900115）补，
    // 「嵌入真爱谱中，可以加强梦幻多拿滋的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "梦幻多拿滋结晶",
        image = "x14900115",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 子弹可以穿过岩浆和障碍攻击老鼠
        - 溅射可同时攻击到空中、陆地、地下的老鼠
    """.trimIndent()

    // 相关卡片：这张卡是「埃罗斯神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ErosEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
