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
import com.careful.hyperfvm.compose.data.cardDetail.eightDirectionFiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.fusionNumbers
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 火影怪味鱿鱼：融合卡（类海星类/B.章鱼类），CSV `card_data_2.csv` 的「火影怪味鱿鱼」一行。
 *
 * 形态：火影怪味鱿鱼 → 合金怪味鱿鱼 → 松香怪味鱿鱼（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：天椒怪味鱿鱼（怪味鱿鱼二转，见 [StinkySquidCard]）+ 火影章鱼烧（章鱼烧二转，
 * 见 [TakoyakiCard]）→ 火影怪味鱿鱼；合金水管（双向水管二转，见 [DoubleWaterPipeCard]）
 * → 合金怪味鱿鱼；松塔爆破机（坚果爆炒机二转，见 [NutStirFryerCard]）→ 松香怪味鱿鱼。
 *
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），一行攻击力；
 * `star_M` / `star_U` 没有数据。
 * 品阶数据取自 CSV 的 `star_fusion`：初级 / 深度 / 灵魂三段附加攻击力各一行，
 * 三行共用一张表、逐级数值相同；三段都加在唯一一行「攻击力」上
 * （[FusionEffect.PrimarySingleAttack] / [FusionEffect.DeepSingleAttack] /
 * [FusionEffect.SoulSingleAttack]），按品阶滑杆与三个开关叠加。
 * CSV 的「两个附加总和 / 三个附加总和」是手动相加的结果，不迁移，界面按开关现算。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书沿用怪味鱿鱼那一套。
 * 融合卡没有转职凭证；没有真爱结晶。
 * 食神谱「奇境下午茶」攻击力提升15%。
 * CSV 的 🤔 过火说明与 🍮 反弹小节记进 [notes]。
 *
 * 售后服务：子弹向 0°、±30°、±60°、±90°、±135°、180° 十个方向射出，
 * 拐卡名单是「平射增幅卡 + 五向增幅卡」：本体的五向名单（[eightDirectionFiveWaySlot]：
 * 龙须面二转与丰饶神三转起）之外，多挂一个平射槽（[straightSlot]）。
 * 但附加说明写明只有深度融合后中路子弹能过火——平射只点亮中路这一路，
 * 其余方向只吃五向（[AttackRoutes.SeaStarMiddleFire]）；
 * 子弹可以被反弹，再挂反弹槽（[reboundSlot]）；另挂全能槽（[universalSlot]）。
 */
internal object FireShadowStinkySquidCard : DefenseCard {

    override val id: String = "x11700010"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "火影怪味鱿鱼",
            image = "x11700010",
            stage = CardStage.FusionInitial,
            ability = "无需底座",
        ),
        CardForm(
            name = "合金怪味鱿鱼",
            image = "x1170001e",
            stage = CardStage.FusionDeep,
            ability = "前后路各增加1发子弹，并且中路子弹可以过火",
        ),
        CardForm(
            name = "松香怪味鱿鱼",
            image = "x1170001f",
            stage = CardStage.FusionSoul,
            ability = "向前再增加2路子弹，共计22发",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/B.章鱼类",
        energy = "155",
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
                        32.0, 39.0, 45.0, 52.0, 65.0, 78.0, 91.0, 110.0,
                        130.0, 149.0, 182.0, 234.0, 299.0, 370.0, 448.0, 533.0,
                        630.0,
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
                    19.0, 23.0, 27.0, 31.0, 38.0, 45.0, 55.0, 65.0,
                    75.0, 90.0, 120.0, 150.0, 180.0, 220.0, 270.0, 330.0,
                ),
                effect = FusionEffect.PrimarySingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "深度融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    19.0, 23.0, 27.0, 31.0, 38.0, 45.0, 55.0, 65.0,
                    75.0, 90.0, 120.0, 150.0, 180.0, 220.0, 270.0, 330.0,
                ),
                effect = FusionEffect.DeepSingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    19.0, 23.0, 27.0, 31.0, 38.0, 45.0, 55.0, 65.0,
                    75.0, 90.0, 120.0, 150.0, 180.0, 220.0, 270.0, 330.0,
                ),
                effect = FusionEffect.SoulSingleAttack,
            ),
        ),
    )

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；技能书沿用怪味鱿鱼那一套。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.05,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261010", "x12261020", "x12261030", "x12261040"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，按三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "初级融合", content = "无需底座"),
        CardTrait(title = "深度融合", content = "前后各3发，中路子弹可过火"),
        CardTrait(title = "灵魂融合", content = "子弹方向 0°、±30°、±60°、±90°、±135°、180°"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "奇境下午茶", effect = "攻击力提升15%", image = "card_data_cookery_3_32"),
    )

    override val collections: List<String> = emptyList()

    // 「反弹」取自 CSV additional_info 的 🍮 小节
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute("反弹", "子弹可以被反弹"),
    )

    override val notes: String = """
        ## 过火说明
        - 深度融合前，所有子弹均不可过火🚫
        - 深度融合后，中路子弹可过火，其余子弹不可过火
    """.trimIndent()

    // 相关卡片：天椒怪味鱿鱼与火影章鱼烧（都是二转形态）参与初级融合，
    // 合金水管（双向水管二转）参与深度融合，松塔爆破机（坚果爆炒机二转）参与灵魂融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            StinkySquidCard to CardStage.FusionInitial,
            TakoyakiCard to CardStage.FusionInitial,
            DoubleWaterPipeCard to CardStage.FusionDeep,
            NutStirFryerCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        eightDirectionFiveWaySlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarMiddleFire
}
