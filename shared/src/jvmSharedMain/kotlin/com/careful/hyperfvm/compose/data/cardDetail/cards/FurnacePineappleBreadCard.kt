package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardFusion
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionEffect
import com.careful.hyperfvm.compose.data.cardDetail.FusionSeries
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fusionNumbers
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 火炉菠萝面包：融合卡（防御类/面包类）。
 *
 * 形态：火炉菠萝面包 → 火龙果菠萝包 → 机枪菠萝面包（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：皇冠菠萝面包（菠萝爆炸面包二转，见 [PineappleBombBreadCard]）+ 太阳能高效炉
 * （小火炉二转，见 [SmallStoveCard]）→ 火炉菠萝面包；九天皓日火龙果（火龙果二转，
 * 见 [DragonFruitCard]）→ 火龙果菠萝包；格林机枪笼包（机枪小笼包二转，
 * 见 [MachineGunXiaolongbaoCard]）→ 机枪菠萝面包。四张材料卡都在相关卡片里双向互跳。
 *
 * 星级曲线（0~16 星）：只有一行体力（全程固定 1000），M / U 没有数据；星级表不单列攻击力
 * 行，也不补「增幅攻击力」列。品阶数据三行：初级融合「火苗单值」（10 → 55）、
 * 深度融合「灼烧伤害」（60 → 510）两行只展示，不参与计算；灵魂融合「攻击力」
 * （12 → 145）标 [FusionSeries.fusionTierAttack]，原始值就是品阶附加攻击力，
 * 每一档直接按完整攻击力公式（基础攻击力 0 + 该档附加，吃食神谱 / 结晶 / 图鉴 / 金卡援护、
 * 平射 / 反弹 / 全能增幅）现算并替代原始数值展示，不受任何开关门控。
 * 这张卡只有灵魂段这一项附加，没有初级 / 深度段，也没有可调的档位开关与滑杆：
 * 售后服务与导出图都不出品阶小节（[CardFusion.hasServiceItems] 为 false），
 * 平射 / 反弹 / 全能增幅选好拐后直接作用在品阶表的「攻击力 / 灵魂融合」行上；
 * 「两个附加总和」之类手动相加不迁移。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」，技能点 400→1600（最高级 8000），
 * 技能书 x12220810..x12220840；原表第 4、5 级的 32 / 38 不是单调递减，照录不改。
 * 融合卡没有转职凭证、没有真爱结晶；食神谱「面包家族」体力提升 20%。三种融合形态的
 * 效果记进 [traits]，附加说明记进 [notes]。
 *
 * 售后服务：子弹只往正前方一条直线飞（[AttackRoutes.StraightLine]），吃平射增幅；
 * 子弹可过火、可被反弹，挂平射、全能、反弹三个槽位（[straightSlot] / [universalSlot] /
 * [reboundSlot]）；没有品阶小节（品阶攻击力行常驻现算）。
 */
internal object FurnacePineappleBreadCard : DefenseCard {

    override val id: String = "x11700000"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "火炉菠萝面包",
            image = "x11700000",
            stage = CardStage.FusionInitial,
            ability = "被老鼠啃咬时，几率生产1朵小火苗",
        ),
        CardForm(
            name = "火龙果菠萝包",
            image = "x1170000e",
            stage = CardStage.FusionDeep,
            ability = "每隔一段时间可自动释放5×5范围火焰攻击鼠军",
        ),
        CardForm(
            name = "机枪菠萝面包",
            image = "x1170000f",
            stage = CardStage.FusionSoul,
            ability = "向前连续发射4枚子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/面包类",
        energy = "150",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，体力全程固定 1000；M / U 没有数据。
    // 攻击力相关计算直接作用在品阶表的「攻击力 / 灵魂融合」行上（平射 / 反弹 / 全能增幅都在这一行上），
    // 星级表不加攻击力行与增幅列。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0,
                        1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0,
                    ),
                ),
            ),
        ),
    )

    // 品阶三行：初级火苗单值、深度灼烧伤害只展示；灵魂攻击力按品阶附加攻击力进攻击力公式，
    // 品阶表里逐档按完整公式现算（fusionTierAttack），售后服务不出品阶卡。
    // 行标签用「大标题\n融合形态」两行表头。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "火苗单值",
                label = "火苗单值\n初级融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 24.0,
                    26.0, 28.0, 30.0, 35.0, 40.0, 45.0, 50.0, 55.0,
                ),
            ),
            FusionSeries(
                title = "灼烧伤害",
                label = "灼烧伤害\n深度融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0, 200.0,
                    230.0, 270.0, 310.0, 350.0, 390.0, 430.0, 470.0, 510.0,
                ),
            ),
            FusionSeries(
                title = "攻击力",
                label = "攻击力\n灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0, 32.0,
                    40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0, 145.0,
                ),
                effect = FusionEffect.SoulSingleAttack,
                fusionTierAttack = true,
            ),
        ),
    )

    // 技能：Lv0~Lv8 共 9 级；第 4、5 级的 32 / 38 原表如此，照录不改。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 48.0, 45.0, 32.0, 38.0, 34.0, 30.0, 25.0,
            20.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12220810", "x12220820", "x12220830", "x12220840"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：按三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "初级融合", content = "啃咬产生1朵火苗，每5秒最多产3朵"),
        CardTrait(title = "深度融合", content = "每4.5秒造成5×5范围灼烧伤害"),
        CardTrait(title = "灵魂融合", content = "每1.5秒发射4发子弹，可反弹过火"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "面包家族", effect = "体力提升20%", image = "card_data_cookery_3_5"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 死亡3×3灰烬爆炸
        - 可以抵挡竞技卡的攻击
    """.trimIndent()

    // 相关卡片：皇冠菠萝面包（菠萝爆炸面包二转）与太阳能高效炉（小火炉二转）参与初级融合、
    // 九天皓日火龙果（火龙果二转）参与深度融合、格林机枪笼包（机枪小笼包二转）参与灵魂融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            PineappleBombBreadCard to CardStage.FusionInitial,
            SmallStoveCard to CardStage.FusionInitial,
            DragonFruitCard to CardStage.FusionDeep,
            MachineGunXiaolongbaoCard to CardStage.FusionSoul,
        )

    // 子弹走单向直线，吃平射增幅；可过火、可反弹，挂平射 / 全能 / 反弹三个槽位。
    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLine
}
