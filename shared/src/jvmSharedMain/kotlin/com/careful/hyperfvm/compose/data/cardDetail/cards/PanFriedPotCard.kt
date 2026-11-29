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
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 生煎锅：普通卡，CSV `card_data_1.csv` 的「生煎锅」一行。
 *
 * 形态：生煎锅 → 水煎包锅 → 驴肉火烧锅。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「生煎锅结晶」补，「嵌入真爱谱中，可以加强生煎锅的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：灼烧物是抛物线投掷物，吃投掷增幅而不是平射（[AttackRoutes.BurnThrow]）；
 * CSV 的拐卡名单是「投手增幅卡」，与其它投掷类卡一样挂投掷与全能两个槽位。
 */
internal object PanFriedPotCard : DefenseCard {

    override val id: String = "x11130260"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "生煎锅",
            image = "x11130260",
            stage = CardStage.Base,
            ability = "让前方范围持续燃烧，老鼠持续伤血",
        ),
        CardForm(
            name = "水煎包锅",
            image = "x1113026e",
            stage = CardStage.First,
            ability = "威力提高10%",
        ),
        CardForm(
            name = "驴肉火烧锅",
            image = "x1113026f",
            stage = CardStage.Second,
            ability = "攻击范围3x3格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "150/175/225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        6.0, 7.0, 8.0, 10.0, 12.0, 14.0, 17.0, 20.0,
                        24.0, 28.0, 32.0, 38.0, 44.0, 50.0, 56.0, 62.0,
                        68.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        6.0, 7.0, 8.0, 11.0, 13.0, 15.0, 18.0, 22.0,
                        26.0, 30.0, 35.0, 41.0, 48.0, 55.0, 61.0, 68.0,
                        74.0,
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
            4.0, 3.8, 3.6, 3.4, 3.2, 3.0, 2.8, 2.6,
            2.4,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12240610", "x12240620", "x12240630", "x12240640"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611067", layer = "60"),
                TransferCertificatePiece(image = "x13612067", layer = "70"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10000",
            totalPrice = "30000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621067", layer = "70"),
                TransferCertificatePiece(image = "x13622067", layer = "80"),
                TransferCertificatePiece(image = "x13623067", layer = "90"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，攻击距离与逐形态的攻击范围各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "4格"),
        CardTrait(title = "攻击范围", content = "3×3十字/3×3十字/3×3"),
        CardTrait(title = "二转", content = "四个角的小火焰为**25%伤害**"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "老北京涮锅", effect = "攻击力提升10%", image = "card_data_cookery_3_16"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「生煎锅结晶」补，
    // 「嵌入真爱谱中，可以加强生煎锅的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "生煎锅结晶",
        image = "x14900019",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ZhurongEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BurnThrow
}
