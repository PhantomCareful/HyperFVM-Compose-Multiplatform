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
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 煮蛋器投手：普通卡，CSV `card_data_1.csv` 的「煮蛋器投手」一行。
 *
 * 形态：煮蛋器投手 → 威力煮蛋器 → 强袭煮蛋器。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]；图鉴的攻速加成参与技能表的攻速计算。
 * 真爱结晶按 `card_desc.xml` 的「煮蛋器投手结晶」补，「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 */
internal object EggBoilerThrowerCard : DefenseCard {

    override val id: String = "x111300a0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "煮蛋器投手",
            image = "x111300a0",
            stage = CardStage.Base,
            ability = "投掷强力鸡蛋的同时会产生溅射",
        ),
        CardForm(
            name = "威力煮蛋器",
            image = "x111300ae",
            stage = CardStage.First,
            ability = "溅射伤害提高到35%",
        ),
        CardForm(
            name = "强袭煮蛋器",
            image = "x111300af",
            stage = CardStage.Second,
            ability = "连射2发鸡蛋",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "250",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 450.0, 550.0, 660.0, 780.0,
                        900.0,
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
            3.0, 2.9, 2.8, 2.7, 2.6, 2.4, 2.2, 2.0,
            1.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210d10", "x12210d20", "x12210d30", "x12210d40"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611032", layer = "35"),
                TransferCertificatePiece(image = "x13612032", layer = "45"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3900",
            totalPrice = "11700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621032", layer = "70"),
                TransferCertificatePiece(image = "x13622032", layer = "75"),
                TransferCertificatePiece(image = "x13623032", layer = "85"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "溅射伤害", content = "25%/35%/35%"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "葡式蛋挞", effect = "冷却时间减少1秒", image = "card_data_cookery_1_6"),
        CardCookery(name = "番茄炒蛋", effect = "攻击力提升10%", image = "card_data_cookery_3_4"),
        CardCookery(name = "茶叶蛋", effect = "攻速提升10%", image = "card_data_cookery_3_7"),
        CardCookery(name = "圣诞姜饼", effect = "攻速提升5%", image = "card_data_cookery_3_9"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「煮蛋器投手结晶」补，
    // 「嵌入真爱谱中，可以加强XX的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "煮蛋器投手结晶",
        image = "x14900007",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 一转后盲区增大，二转后恢复
        """.trimIndent()

    // 相关卡片：这张卡既是合成金卡的必要素材，也是雪芭煮蛋器的初级融合材料；
    // 写成 getter，金卡、融合卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThorEnvoyCard) +
            relatedFusionCard(SorbetEggBoilerCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
