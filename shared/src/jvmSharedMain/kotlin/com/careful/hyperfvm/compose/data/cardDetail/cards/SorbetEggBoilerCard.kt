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
import com.careful.hyperfvm.compose.data.cardDetail.fusionPercents
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 雪芭煮蛋器：融合卡，CSV `card_data_2.csv` 的「雪芭煮蛋器」一行。
 *
 * 形态：雪芭煮蛋器 → 臭豆腐煮蛋器 → 终结者煮蛋器（初级 / 深度 / 灵魂融合）。
 * 合成材料：强袭煮蛋器（二转）+ 水果雪芭投手（二转）→ 雪芭煮蛋器；
 * 铁板臭豆腐投手（二转）→ 臭豆腐煮蛋器；终结者酒架（二转）→ 终结者煮蛋器。
 * 四张材料卡的详情页都已重制，相关卡片一栏双向互相跳转（[relatedFusionMaterials]）。
 *
 * 融合卡没有转职凭证，凭证一栏不展示。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）；`star_M` / `star_U` 没有数据。
 * 品阶数据取自 CSV 的 `star_fusion`：定身概率与定身时间（初级融合）、毒气伤害（深度融合）
 * 只展示；灵魂融合的附加攻击力参与「售后服务」里的攻击力计算（[FusionEffect.SoulAttack]）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据，也没有结晶与卡片属性。
 * 食神谱记在 [cookeries]；图鉴的攻速加成参与技能表的攻速计算。
 *
 * 售后服务：三种融合形态投出的都是抛物线投掷物，吃投掷增幅而不是平射
 * （[AttackRoutes.ThreeLaneThrow]；初级 / 深度为单线、灵魂融合后三行齐投，数值同构）；
 * 投掷物不会被反弹，不挂反弹槽。CSV 的 `corresponding_auxiliary_card` 是「投手增幅卡」，
 * 与其它投掷类卡一样挂投掷与全能两个槽位。
 */
internal object SorbetEggBoilerCard : DefenseCard {

    override val id: String = "x11700020"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "雪芭煮蛋器",
            image = "x11700020",
            stage = CardStage.FusionInitial,
            ability = "攻击几率定身效果",
        ),
        CardForm(
            name = "臭豆腐煮蛋器",
            image = "x1170002e",
            stage = CardStage.FusionDeep,
            ability = "溅射范围额外附加毒气伤害",
        ),
        CardForm(
            name = "终结者煮蛋器",
            image = "x1170002f",
            stage = CardStage.FusionSoul,
            ability = "可向前方3行投掷子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/中型投手",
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

    // 品阶：CSV 的 star_fusion / star_fusion_detail / star_fusion_1..16。
    // 四个大标题按属性拆开，行标签只写融合形态，表格表头就是「定身概率（初级融合）」这类两行写法。
    // 只有灵魂融合的附加攻击力参与计算，其余三行只展示。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "定身概率",
                label = "初级融合",
                kind = StatKind.Other,
                values = fusionPercents(
                    5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 12.0,
                    13.0, 14.0, 15.0, 16.0, 17.0, 18.0, 19.0, 20.0,
                ),
            ),
            FusionSeries(
                title = "定身时间",
                label = "初级融合",
                kind = StatKind.Cooldown,
                values = fusionNumbers(
                    2.1, 2.1, 2.2, 2.2, 2.3, 2.3, 2.4, 2.4,
                    2.5, 2.5, 2.6, 2.8, 3.0, 3.2, 3.4, 3.6,
                ),
            ),
            FusionSeries(
                title = "毒气伤害",
                label = "深度融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    13.0, 15.0, 18.0, 24.0, 31.0, 38.0, 45.0, 54.0,
                    63.0, 76.0, 90.0, 104.0, 118.0, 132.0, 146.0, 162.0,
                ),
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    30.0, 35.0, 40.0, 50.0, 60.0, 70.0, 85.0, 100.0,
                    115.0, 140.0, 180.0, 225.0, 275.0, 330.0, 390.0, 450.0,
                ),
                effect = FusionEffect.SoulAttack,
            ),
        ),
    )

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

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，按三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "溅射", content = "3×3范围35%"),
        CardTrait(title = "初级融合", content = "[定身概率] 定身 [定身时间] 秒"),
        CardTrait(title = "深度融合", content = "溅射造成3次 [毒气伤害] 投掷伤害"),
        CardTrait(title = "灵魂融合", content = "同时发射3行子弹，每行2发"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "葡式蛋挞", effect = "冷却时间减少1秒", image = "card_data_cookery_1_6"),
        CardCookery(name = "番茄炒蛋", effect = "攻击力提升10%", image = "card_data_cookery_3_4"),
        CardCookery(name = "茶叶蛋", effect = "攻速提升10%", image = "card_data_cookery_3_7"),
        CardCookery(name = "圣诞姜饼", effect = "攻速提升5%", image = "card_data_cookery_3_9"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "[定身概率] 定身 [定身时间] 秒"),
    )

    override val notes: String = ""

    // 相关卡片：四张材料卡的详情页都已建好，按 CSV 的合成顺序列出它们参与的融合阶段；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            EggBoilerThrowerCard to CardStage.FusionInitial,
            IceCreamThrowerCard to CardStage.FusionInitial,
            StinkyTofuThrowerCard to CardStage.FusionDeep,
            TripleLineRackCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLaneThrow
}
