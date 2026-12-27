package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardFusion
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionEffect
import com.careful.hyperfvm.compose.data.cardDetail.FusionSeries
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.RotatingKettleStarTableWarning
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fusionNumbers
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.rotatingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 红温旋转咖啡壶：融合卡（旋转喷壶类）。
 *
 * 形态：红温旋转咖啡壶 → 果味旋转咖啡壶 → 觉醒旋转咖啡壶（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：原子咖啡壶（旋转咖啡喷壶二转，见 [RotatingCoffeeKettleCard]）+ 红温咖啡喷壶
 * （咖啡喷壶二转，见 [CoffeeKettleCard]）→ 红温旋转咖啡壶；果味弹珠汽水（弹珠汽水二转，
 * 见 [MarbleSodaCard]）→ 果味旋转咖啡壶；觉醒曼德拉（尖叫马咖二转，见 [ScreamingMochaCard]）
 * → 觉醒旋转咖啡壶。四张材料卡与融合卡通过「相关卡片」互跳。
 *
 * 星级曲线（0~16 星），一行攻击力；M / U 没有数据。品阶数据：初级 / 深度 / 灵魂三段附加攻击力
 * 各一行，三行共用一张表（初级与深度逐级数值相同，灵魂是它们的 2 倍），三段都加在唯一一行
 * 「攻击力」上（[FusionEffect.PrimarySingleAttack] / [FusionEffect.DeepSingleAttack] /
 * [FusionEffect.SoulSingleAttack]），按品阶滑杆与三个开关叠加。「两个附加总和 / 三个附加总和」
 * 是手动相加的结果，界面按开关现算。技能 Lv0~Lv8 共 9 级；技能书沿用旋转咖啡喷壶
 * 那一套。融合卡没有转职凭证；真爱结晶跟随第一张材料卡旋转咖啡喷壶的「旋转喷壶结晶」，
 * 没有食神谱，也没有分解兑换数据。附加说明只有一轮总伤害口径，写在 [starTableWarning]。
 *
 * 售后服务：向周边喷出攻击气体，吃喷壶增幅（[AttackRoutes.SprayLine]）。拐卡名单是「喷壶增幅卡」：
 * 魔杖蛇与塔拉萨神使之外，加速榨汁机只增幅旋转喷壶类（[rotatingSpraySlot]），另挂全能槽
 * （战旗马）；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object RedWarmRotatingCoffeeKettleCard : DefenseCard {

    override val id: String = "x11700130"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "红温旋转咖啡壶",
            image = "x11700130",
            stage = CardStage.FusionInitial,
            ability = "无需底座",
        ),
        CardForm(
            name = "果味旋转咖啡壶",
            image = "x1170013e",
            stage = CardStage.FusionDeep,
            ability = "攻击附加减速和碎冰效果，可全天使用",
        ),
        CardForm(
            name = "觉醒旋转咖啡壶",
            image = "x1170013f",
            stage = CardStage.FusionSoul,
            ability = "攻击范围扩大到5×7",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "旋转喷壶类",
        energy = "150",
        subCard = "好卡😀",
    )

    // 星级：0~16 星；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 64.0, 68.0, 72.0, 76.0, 80.0, 84.0, 88.0, 94.0,
                        100.0, 120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 240.0,
                    ),
                ),
            ),
        ),
    )

    // 三段附加共用一张表：大标题统一「附加攻击力」，行标签写融合形态；
    // 「两个附加总和 / 三个附加总和」是手动相加的结果，界面按开关现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    32.0, 34.0, 36.0, 38.0, 40.0, 42.0, 44.0, 47.0,
                    50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 120.0,
                ),
                effect = FusionEffect.PrimarySingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "深度融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    32.0, 34.0, 36.0, 38.0, 40.0, 42.0, 44.0, 47.0,
                    50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 120.0,
                ),
                effect = FusionEffect.DeepSingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    64.0, 68.0, 72.0, 76.0, 80.0, 84.0, 88.0, 94.0,
                    100.0, 120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 240.0,
                ),
                effect = FusionEffect.SoulSingleAttack,
            ),
        ),
    )

    // 技能：Lv0~Lv8 共 9 级；技能书沿用旋转咖啡喷壶那一套。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 47.0, 44.0, 41.0, 37.0, 33.0, 29.0, 24.0,
            19.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12220210", "x12220220", "x12220230", "x12220240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：攻击间隔与攻击范围是固定值，初级 / 深度融合各一条形态变化。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击间隔", content = "2.1秒"),
        CardTrait(title = "攻击范围", content = "5×5/5×5/5×7"),
        CardTrait(title = "初级融合", content = "无需底座"),
        CardTrait(title = "深度融合", content = "附加减速效果1.5秒，死亡碎冰效果，白天不睡觉"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶跟随第一张材料卡旋转咖啡喷壶（[RotatingCoffeeKettleCard]）的「旋转喷壶结晶」（0x14900016）。
    override val crystal: CardCrystal = CardCrystal(
        name = "旋转喷壶结晶",
        image = "x14900016",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 星级表提醒：附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    // 相关卡片：原子咖啡壶（旋转咖啡喷壶二转）与红温咖啡喷壶（咖啡喷壶二转）参与初级融合，
    // 果味弹珠汽水（弹珠汽水二转）参与深度融合，觉醒曼德拉（尖叫马咖二转）参与灵魂融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            RotatingCoffeeKettleCard to CardStage.FusionInitial,
            CoffeeKettleCard to CardStage.FusionInitial,
            MarbleSodaCard to CardStage.FusionDeep,
            ScreamingMochaCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
