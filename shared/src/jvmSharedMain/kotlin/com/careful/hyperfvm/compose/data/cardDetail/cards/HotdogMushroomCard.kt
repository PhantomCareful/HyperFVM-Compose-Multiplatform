package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 热狗耗油双菇：融合卡（专业防空/陆空兼备类/B），CSV `card_data_2.csv` 的「热狗耗油双菇」一行。
 *
 * 形态：热狗耗油双菇 → 喷壶耗油双菇 → 糖葫芦耗油双菇（初级 / 深度 / 灵魂融合）。
 * 合成材料：皇家耗油双菇（耗油双菇二转，见 [OysterMushroomCard]）+ 热狗榴弹炮
 * （热狗大炮二转，见 [HotdogCannonCard]）→ 热狗耗油双菇；红温咖啡喷壶（咖啡喷壶二转，
 * 见 [CoffeeKettleCard]）→ 喷壶耗油双菇；七彩糖葫芦弹（糖葫芦炮弹二转，见 [TanghuluCannonCard]）
 * → 糖葫芦耗油双菇。四张材料卡通过「相关卡片」互跳。
 *
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （对地 / 对空，对地在前）；`star_M` / `star_U` 没有数据。
 * 品阶数据取自 CSV 的 `star_fusion`：初级对地 / 初级对空 / 深度对地 / 灵魂对空四行，
 * 四行共用一张表——大标题「附加攻击力」，行标签按「形态·对地 / 对空」写
 * （「初级融合·对地」「初级融合·对空」「深度融合·对地」「灵魂融合·对空」）。
 * 四行按行附加攻击力参与「售后服务」里的计算（[FusionEffect.PrimaryGroundAttack] /
 * [FusionEffect.PrimaryAirAttack] / [FusionEffect.DeepGroundAttack] /
 * [FusionEffect.SoulAirAttack]），按品阶滑杆与三个开关分到对应行；CSV 的「对地 / 对空附加总和」
 * 是初级 + 深度 / 灵魂手动相加的结果，不迁移，界面按当前开关现算。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 融合卡没有转职凭证；没有结晶。
 * 食神谱「奇境下午茶」攻击力 +15%。
 * CSV 的 🪡 小节（穿透）记进 [attributes]；🤔 / 💡 小节记进 [notes]。
 *
 * 售后服务：对地子弹来自耗油双菇——直线飞行、能过火，吃平射增幅；对空子弹来自
 * 热狗大炮（CSV 拐卡名单是「无」），吃不到任何外部倍率，所以只有对地行吃平射增幅
 * （[AttackRoutes.GroundStraightOnly]），对空行只吃内部四段与全能增幅。
 * 灵魂融合后对空子弹变成全屏追踪，同样不在平射增幅的名单里，口径不变。
 * 挂平射与全能两个槽位；陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object HotdogMushroomCard : DefenseCard {

    override val id: String = "x11700060"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "热狗耗油双菇",
            image = "x11700060",
            stage = CardStage.FusionInitial,
            ability = "对空对地子弹分别+1",
        ),
        CardForm(
            name = "喷壶耗油双菇",
            image = "x1170006e",
            stage = CardStage.FusionDeep,
            ability = "对地子弹变穿透",
        ),
        CardForm(
            name = "糖葫芦耗油双菇",
            image = "x1170006f",
            stage = CardStage.FusionSoul,
            ability = "对空子弹变全屏追踪",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "90",
        cooldown = "7",
        category = "专业防空/陆空兼备类/B.对空对地均为直线，空地同级，对地可过火",
        energy = "255",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（对地在前、对空在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "对地攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        28.0, 34.0, 40.0, 46.0, 52.0, 58.0, 64.0, 70.0, 76.0,
                        86.0, 96.0, 106.0, 116.0, 136.0, 156.0, 176.0, 216.0,
                    ),
                ),
                StatRow(
                    label = "对空攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 60.0, 65.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        170.0, 200.0, 230.0, 260.0, 290.0, 320.0, 350.0, 380.0,
                    ),
                ),
            ),
        ),
    )

    // 品阶：CSV 的 star_fusion / star_fusion_detail / star_fusion_1..16。
    // 四行共用一张表：大标题统一「附加攻击力」，行标签写「形态·对地 / 对空」；
    // 「对地 / 对空附加总和」是手动相加的结果，不迁，界面按开关现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合·对地",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    17.0, 20.0, 23.0, 26.0, 29.0, 32.0, 35.0, 38.0,
                    43.0, 48.0, 53.0, 58.0, 68.0, 78.0, 88.0, 108.0,
                ),
                effect = FusionEffect.PrimaryGroundAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合·对空",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    27.0, 30.0, 32.0, 37.0, 42.0, 47.0, 57.0, 67.0,
                    90.0, 95.0, 110.0, 125.0, 140.0, 155.0, 170.0, 185.0,
                ),
                effect = FusionEffect.PrimaryAirAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "深度融合·对地",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    24.0, 29.0, 34.0, 39.0, 44.0, 49.0, 54.0, 59.0,
                    64.0, 69.0, 74.0, 82.0, 90.0, 110.0, 135.0, 170.0,
                ),
                effect = FusionEffect.DeepGroundAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合·对空",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    40.0, 44.0, 48.0, 52.0, 60.0, 68.0, 76.0, 92.0,
                    108.0, 128.0, 152.0, 176.0, 200.0, 310.0, 340.0, 380.0,
                ),
                effect = FusionEffect.SoulAirAttack,
            ),
        ),
    )

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.5, 2.4, 2.3, 2.2, 2.1, 2.0, 1.9, 1.8,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260410", "x12260420", "x12260430", "x12260440"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，按三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "4+4（对空+对地）"),
        CardTrait(title = "深度融合", content = "对地子弹附带穿透效果"),
        CardTrait(title = "灵魂融合", content = "对空子弹可以全屏追踪"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "奇境下午茶", effect = "攻击力提升15%", image = "card_data_cookery_3_32"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute("穿透", "深度融合后，对地子弹附带穿透效果"),
    )

    // CSV 的 🪡 小节记进 [attributes]；附加说明取自 🤔 / 💡 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 可同时发射对空对地的子弹
        ## 讲故事
        - 确定不应该叫 **蚝油双菇** 吗？
        - 午茶庭院(日)地图刚出时，论坛有人说耗油双菇可以抵挡花瓣的攻击，按照我的理解TA应该是看花瓣没有一次性打死耗油双菇才下的结论，但其实这是因为花瓣伤害为50，就是大部分普通卡的体力，而耗油双菇体力为90，所以可以抵挡下1次花瓣的攻击
    """.trimIndent()

    // 相关卡片：皇家耗油双菇（耗油双菇二转）与热狗榴弹炮（热狗大炮二转）参与初级融合、
    // 红温咖啡喷壶（咖啡喷壶二转）参与深度融合、七彩糖葫芦弹（糖葫芦炮弹二转）参与灵魂融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            OysterMushroomCard to CardStage.FusionInitial,
            HotdogCannonCard to CardStage.FusionInitial,
            CoffeeKettleCard to CardStage.FusionDeep,
            TanghuluCannonCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundStraightOnly
}
