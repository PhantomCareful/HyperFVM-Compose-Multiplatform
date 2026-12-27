package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 双鱼座精灵：星座卡。
 *
 * 形态：双鱼座精灵 → 双鱼座战将 → 双鱼座星宿。星级曲线（0~16 星，金卡另有 M / U）。
 * 技能 Lv0~Lv8 共 9 级。凭证一栏留空。分解兑换的货币是「星座碎片」。食神谱记在 [cookeries]；
 * 图鉴的攻速加成参与技能表的攻速计算。真爱结晶「双鱼座结晶」（0x14900022）。售后服务：
 * 投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，
 * 不挂反弹槽。
 */
internal object PiscesElfCard : DefenseCard {

    override val id: String = "x111300c4"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "双鱼座精灵",
            image = "x111300c4",
            stage = CardStage.Base,
            ability = "投掷两发强力冰鱼并产生溅射伤害40%，威力强大！",
        ),
        CardForm(
            name = "双鱼座战将",
            image = "x111300d4",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "双鱼座星宿",
            image = "x111300cf",
            stage = CardStage.Second,
            ability = "子弹伤害增35%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "200+/200/200",
        subCard = "好卡😀",
    )

    // 星级：0~16 星 + M / U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 460.0, 570.0, 690.0, 820.0,
                        970.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        67.0, 81.0, 94.0, 108.0, 135.0, 162.0, 189.0, 229.0,
                        270.0, 310.0, 378.0, 486.0, 621.0, 769.0, 931.0, 1107.0,
                        1309.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.5, 2.45, 2.4, 2.35, 2.3, 2.25, 2.2, 2.15,
            1.95,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
    )

    // 分解兑换：货币是「星座碎片」。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111300c4", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x111300d4", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x111300cf", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12241510", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12241520", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12241530", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12241540", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13611053", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13612053", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13621053", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13622053", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13623053", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2"),
        CardTrait(title = "溅射伤害", content = "3×3范围40%"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "咖喱鱼蛋", effect = "攻击力提升10%、攻速提升5%", image = "card_data_cookery_3_13"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，星座卡收集点≥30可激活",
    )

    // 真爱结晶「双鱼座结晶」（0x14900022），「嵌入真爱谱中，可以加强双鱼座的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "双鱼座结晶",
        image = "x14900022",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThorEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
