package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 刺梨烧烤盘：融合卡，CSV `card_data_2.csv` 的「刺梨烧烤盘」一行。
 *
 * 形态：刺梨烧烤盘 → 冰榴莲烤盘 → 缤纷杂果冰盘。
 * 合成材料：岩烧烤盘（火盆二转）+ 生腌酸刺梨（糖渍刺梨二转）→ 刺梨烧烤盘；
 * 深度融合与灵魂融合的材料卡还没迁移详情页，相关卡片先列已建好详情页的两张初级材料卡
 * （[relatedFusionMaterials]，双向互相跳转）。
 * 融合卡没有转职凭证，凭证一栏不展示。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据取自 CSV 的 `star_fusion`：初级 / 灵魂附加倍率参与「售后服务」里的计算，
 * 深度寒气威力与间隔只展示；`star_fusion_M` / `star_fusion_U`（XVII / XVIII）没开放，不迁移。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 没有可展示的分解兑换数据。
 */
internal object CactusGrillCard : DefenseCard {

    override val id: String = "x11700080"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "刺梨烧烤盘",
            image = "x11700080",
            stage = CardStage.FusionInitial,
            ability = "啃咬反伤",
        ),
        CardForm(
            name = "冰榴莲烤盘",
            image = "x1170008e",
            stage = CardStage.FusionDeep,
            ability = "每隔一段时间，在周围5×5范围内召唤寒冰之气攻击鼠军",
        ),
        CardForm(
            name = "缤纷杂果冰盘",
            image = "x1170008f",
            stage = CardStage.FusionSoul,
            ability = "子弹变为冰弹，附加碎冰特效",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "7",
        category = "增幅类/子弹类增幅/平射增幅",
        energy = "175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Straight,
            rows = listOf(
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.65, 1.65, 1.76, 1.76, 1.87, 1.87, 1.98, 1.98,
                        2.09, 2.2, 2.42, 2.64, 2.86, 3.08, 3.3, 3.52, 3.74,
                    ),
                ),
            ),
        ),
    )

    // 品阶：CSV 的 star_fusion / star_fusion_detail / star_fusion_1..16。
    // CSV 里的「附加倍率总和」是初级 + 灵魂手动相加的结果，不迁移，界面上按开关与滑杆现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加倍率",
                label = "初级附加倍率",
                kind = StatKind.Amplify,
                values = fusionNumbers(
                    0.66, 0.72, 0.77, 0.83, 0.88, 0.94, 0.99, 1.05,
                    1.1, 1.21, 1.32, 1.43, 1.54, 1.65, 1.76, 1.87,
                ),
                effect = FusionEffect.PrimaryAmplify,
            ),
            FusionSeries(
                title = "附加倍率",
                label = "灵魂附加倍率",
                kind = StatKind.Amplify,
                values = fusionNumbers(
                    0.66, 0.72, 0.77, 0.83, 0.88, 0.94, 0.99, 1.05,
                    1.1, 1.21, 1.32, 1.43, 1.54, 1.65, 1.76, 1.87,
                ),
                effect = FusionEffect.SoulAmplify,
            ),
            FusionSeries(
                title = "深度寒气",
                label = "深度寒气威力",
                kind = StatKind.Other,
                values = fusionNumbers(
                    48.0, 56.0, 64.0, 80.0, 96.0, 112.0, 136.0, 160.0,
                    184.0, 216.0, 248.0, 280.0, 312.0, 344.0, 376.0, 408.0,
                ),
            ),
            FusionSeries(
                title = "深度寒气",
                label = "深度寒气间隔",
                kind = StatKind.Cooldown,
                values = fusionNumbers(
                    45.0, 45.0, 45.0, 45.0, 45.0, 45.0, 45.0, 45.0,
                    45.0, 42.0, 39.0, 36.0, 33.0, 30.0, 25.0, 18.0,
                ),
            ),
        ),
    )

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "初级融合", content = "增加啃咬反伤"),
        CardTrait(title = "深度融合", content = "每 [寒气间隔] 秒释放5×5寒气，间隔1秒造成 [寒气威力] 伤害，减速4秒，共8次"),
        CardTrait(title = "灵魂融合", content = "子弹附加死亡碎冰效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "麻辣烫", effect = "体力提升20%", image = "card_data_cookery_1_5"),
        CardCookery(name = "冷烤火鸡", effect = "冷却时间减少1秒", image = "card_data_cookery_2_7"),
        CardCookery(name = "毛血旺", effect = "增幅倍率提升0.1", image = "card_data_cookery_3_3"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 同行多个增幅时取最大为生效数值
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    // 相关卡片：初级融合的两张材料卡（火盆的二转岩烧烤盘、糖渍刺梨的二转生腌酸刺梨）；
    // 深度融合与灵魂融合的材料卡还没迁移详情页，先不列。写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            FirePotCard to CardStage.FusionInitial,
            CandiedCactusCard to CardStage.FusionInitial,
        )

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
