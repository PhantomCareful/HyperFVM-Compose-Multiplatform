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
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 机枪咖啡杯：融合卡（管线类/传统直线类），CSV `card_data_2.csv` 的「机枪咖啡杯」一行。
 *
 * 形态：机枪咖啡杯 → 喷壶咖啡杯 → 三叠咖啡杯（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：骨瓷咖啡杯（咖啡杯二转，见 [CoffeeCupCard]）+ 格林机枪笼包（机枪小笼包二转，
 * 见 [MachineGunXiaolongbaoCard]）→ 机枪咖啡杯；红温咖啡喷壶（咖啡喷壶二转，
 * 见 [CoffeeKettleCard]）→ 喷壶咖啡杯；骨瓷咖啡杯（同一个二转形态，三个杯子叠起来）
 * → 三叠咖啡杯。骨瓷咖啡杯既是初级融合材料又是灵魂融合材料，相关卡片里合并成一条
 * （「参与初级融合和灵魂融合」）。
 *
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），一行攻击力；
 * `star_M` / `star_U` 没有数据。
 * 品阶数据取自 CSV 的 `star_fusion`：初级 / 深度 / 灵魂三段附加攻击力各一行，
 * 三行共用一张表、逐级数值相同；三段都加在唯一一行「攻击力」上
 * （[FusionEffect.PrimarySingleAttack] / [FusionEffect.DeepSingleAttack] /
 * [FusionEffect.SoulSingleAttack]），按品阶滑杆与三个开关叠加。
 * CSV 的「两个附加总和 / 三个附加总和」是手动相加的结果，不迁移，界面按开关现算。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书沿用咖啡杯那一套。
 * 融合卡没有转职凭证；没有真爱结晶。
 * 食神谱「咖啡奶茶」冷却时间减少 1 秒、「猫屎咖啡」攻击力 +10%。
 * CSV 的 🪡 小节（穿透）记进 [attributes]；附加说明记进 [notes]。
 *
 * 售后服务：CSV 的 `corresponding_auxiliary_card` 是「无」：与普通卡咖啡杯一样，
 * 没有任何名单类 / 子弹类增幅卡对它生效，但战旗马的全能增幅仍然生效（实机确认），
 * 只挂全能槽（[universalSlot]）；子弹仍走攻击路线（[AttackRoutes.StraightLine]），
 * 食神谱与品阶附加照常算进「各种数据」。
 */
internal object MachineGunCoffeeCupCard : DefenseCard {

    override val id: String = "x11700050"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "机枪咖啡杯",
            image = "x11700050",
            stage = CardStage.FusionInitial,
            ability = "向前发射3发子弹",
        ),
        CardForm(
            name = "喷壶咖啡杯",
            image = "x1170005e",
            stage = CardStage.FusionDeep,
            ability = "子弹变穿透",
        ),
        CardForm(
            name = "三叠咖啡杯",
            image = "x1170005f",
            stage = CardStage.FusionSoul,
            ability = "一格可以同时放置3个咖啡杯",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：0。
    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "传统直线类",
        energy = "0",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
            ),
        ),
    )

    // 品阶：CSV 的 star_fusion / star_fusion_detail / star_fusion_1..16。
    // 三段附加共用一张表：大标题统一「附加攻击力」，行标签写融合形态；
    // 「两个附加总和 / 三个附加总和」是手动相加的结果，不迁，界面按开关现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 13.0,
                    16.0, 20.0, 27.0, 35.0, 42.0, 57.0, 65.0, 72.0,
                ),
                effect = FusionEffect.PrimarySingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "深度融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 13.0,
                    16.0, 20.0, 27.0, 35.0, 42.0, 57.0, 65.0, 72.0,
                ),
                effect = FusionEffect.DeepSingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 13.0,
                    16.0, 20.0, 27.0, 35.0, 42.0, 57.0, 65.0, 72.0,
                ),
                effect = FusionEffect.SoulSingleAttack,
            ),
        ),
    )

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210210", "x12210220", "x12210230", "x12210240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，按三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/9"),
        CardTrait(title = "深度融合", content = "子弹附带穿透效果"),
        CardTrait(title = "灵魂融合", content = "放下直接就是3个"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "咖啡奶茶", effect = "冷却时间减少1秒", image = "card_data_cookery_1_2"),
        CardCookery(name = "猫屎咖啡", effect = "攻击力提升10%", image = "card_data_cookery_2_2"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute("穿透", "深度融合后，子弹附带穿透效果"),
    )

    // CSV 的 🪡 小节记进 [attributes]；附加说明记进 [notes]；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 灵魂融合后，放下直接就是3个咖啡杯，而不是要1个1个放3次
    """.trimIndent()

    // 相关卡片：骨瓷咖啡杯（咖啡杯二转）参与初级与灵魂融合，两段合并成一条
    // （「参与初级融合和灵魂融合」）；格林机枪笼包（机枪小笼包二转）参与初级融合、
    // 红温咖啡喷壶（咖啡喷壶二转）参与深度融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            CoffeeCupCard to CardStage.FusionInitial,
            MachineGunXiaolongbaoCard to CardStage.FusionInitial,
            CoffeeKettleCard to CardStage.FusionDeep,
            CoffeeCupCard to CardStage.FusionSoul,
        )

    // 拐卡名单是「无」，与普通卡咖啡杯一样只挂全能槽（战旗马）；子弹仍走单向直线路线。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLine
}
