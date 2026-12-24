package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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

/**
 * 麻辣负离子面包：融合卡（杂项类/连携类，来源 `new_card_data/new_card_data.txt`）。
 *
 * 形态：麻辣负离子面包 → 魔鬼辣负离子面包 → 皇族负离子面包（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：负离子面包（雷电长棍面包二转，见 [ThunderBaguetteCard]）与变态辣仔鸡
 * （椒麻靓仔鸡二转，见 [NumbingChickenCard]）参与初级融合；魔鬼辣椒粉（辣椒粉二转，
 * 见 [ChiliPowderCard]）参与深度融合；皇族咖啡粉（咖啡粉二转，见 [CoffeePowderCard]）
 * 参与灵魂融合。融合卡与四张材料卡通过「相关卡片」双向互跳。
 *
 * 星级曲线（0~16 星）两条：「链接攻击力」全部 900（归入 [StatKind.Other]，不进攻击力公式），
 * 灵魂融合启用后叠上 [FusionEffect.SoulLinkAttack] 的纯加值；「攻击间隔」10→2 秒，
 * 食神谱「面包家族」勾选后直接减 1.5 秒。M / U 没有数据。
 *
 * 品阶数据 I~XVI 共 16 格，五条：电流攻击力、生产概率、火苗单值、两段「附加攻击力」
 * （链接 / 电流各一行，与「灵魂融合」拼成三行表头）。灵魂融合的两段附加攻击力按开关与
 * 滑杆选档：链接附加叠在星级表「链接攻击力」行上（[FusionEffect.SoulLinkAttack]），
 * 电流附加叠在品阶表「电流攻击力」行上（[FusionEffect.SoulCurrentAttack]，
 * 该行同时带 `effect` 与 `bonusEffect` 承接纯加值）。两段只做纯数值相加，不乘食神谱 /
 * 图鉴 / 结晶，不吃战旗马增幅，也不进攻击力公式。生产概率（%）、火苗单值与电流攻击力
 * 其余行只展示，不参与任何运算。
 *
 * 技能 Lv0~Lv8 共 9 级：冷却时间 60→28 与雷电长棍面包一致，技能点与技能书暂沿用
 * 雷电长棍面包那一套（x12211310..40，1000→8000）。这张卡没有分解兑换数据、没有真爱结晶、
 * 没有转职凭证与图鉴；食神谱「面包家族」记在 [cookeries]。人话解释拆进 [traits]，
 * 附加说明保存在 [notes]。
 *
 * 售后服务：只有灵魂融合按行纯加值的附加攻击力，没有初级 / 深度段，灵魂开关直接当闸门，
 * 标题为「启用灵魂融合附加攻击力」。虽然有产火数据与攻击力数据，但不接入产能增幅卡，
 * 也不吃战旗马增幅：不挂任何拐卡槽位（[amplifierSlots] 为空），也没有攻击路线。
 */
internal object SpicyNegativeIonBreadCard : DefenseCard {

    override val id: String = "x11700140"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "麻辣负离子面包",
            image = "x11700140",
            stage = CardStage.FusionInitial,
            ability = "向周围5×5格发射1条麻辣电流，持续高强度伤害老鼠",
        ),
        CardForm(
            name = "魔鬼辣负离子面包",
            image = "x1170014e",
            stage = CardStage.FusionDeep,
            ability = "老鼠死亡几率转化为火苗",
        ),
        CardForm(
            name = "皇族负离子面包",
            image = "x1170014f",
            stage = CardStage.FusionSoul,
            ability = "无需格子就可以放卡",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "350",
        cooldown = "技能可提升",
        category = "杂项类/连携类",
        energy = "175",
        subCard = "好卡😀",
    )

    // 星级：0~16 星；M / U 没有数据。「链接攻击力」叠灵魂融合链接附加（纯加值）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "链接攻击力",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "链接攻击力",
                    kind = StatKind.Other,
                    values = stars(
                        900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0,
                        900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0,
                    ),
                    fusionBonus = FusionEffect.SoulLinkAttack,
                ),
            ),
        ),
        StatBlock(
            title = "攻击间隔",
            kind = StatKind.AttackInterval,
            rows = listOf(
                StatRow(
                    label = "攻击间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        10.0, 9.5, 9.0, 8.5, 8.0, 7.5, 7.0, 6.5,
                        6.0, 5.5, 5.0, 4.5, 4.0, 3.5, 3.0, 2.5,
                        2.0,
                    ),
                ),
            ),
        ),
    )

    // 品阶：I~XVI 共 16 格。行标签保留原始写法，三行表头由「附加攻击力 / 链接攻击力 / 灵魂融合」
    // 拆出；两条灵魂附加只做纯加值（不进攻击力公式、不吃增幅）。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "电流攻击力",
                kind = StatKind.Other,
                values = fusionNumbers(
                    50.0, 60.0, 80.0, 100.0, 125.0, 150.0, 175.0, 200.0,
                    240.0, 280.0, 320.0, 380.0, 450.0, 520.0, 600.0, 720.0,
                ),
                // 本行只展示并承接纯加值；计算段由「附加攻击力 / 电流攻击力 / 灵魂融合」那一行定义，
                // 同一个 FusionEffect 不能出现在两行上。
                bonusEffect = FusionEffect.SoulCurrentAttack,
            ),
            FusionSeries(
                title = "生产概率",
                label = "生产概率\n深度融合",
                kind = StatKind.Other,
                values = fusionPercents(
                    12.0, 13.0, 14.0, 15.0, 16.0, 17.0, 18.0, 19.0,
                    20.0, 21.0, 23.0, 25.0, 27.0, 30.0, 35.0, 45.0,
                ),
            ),
            FusionSeries(
                title = "火苗单值",
                label = "火苗单值\n深度融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0,
                    10.0, 11.0, 12.0, 14.0, 16.0, 18.0, 20.0, 25.0,
                ),
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "附加攻击力\n链接攻击力\n灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    10.0, 10.0, 10.0, 20.0, 30.0, 40.0, 50.0, 60.0,
                    80.0, 100.0, 150.0, 200.0, 300.0, 400.0, 600.0, 900.0,
                ),
                effect = FusionEffect.SoulLinkAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "附加攻击力\n电流攻击力\n灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    50.0, 60.0, 80.0, 100.0, 125.0, 150.0, 175.0, 200.0,
                    240.0, 280.0, 320.0, 380.0, 450.0, 520.0, 600.0, 720.0,
                ),
                effect = FusionEffect.SoulCurrentAttack,
            ),
        ),
    )

    // 技能：Lv0~Lv8 共 9 级；技能点与技能书沿用雷电长棍面包那一套。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            60.0, 57.0, 54.0, 51.0, 47.0, 43.0, 38.0, 33.0,
            28.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12211310", "x12211320", "x12211330", "x12211340"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 融合卡没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：三条融合阶段说明原样收录。
    override val traits: List<CardTrait> = listOf(
        CardTrait(
            title = "初级融合",
            content = "索敌5×5最近陆地目标（BOSS＞精英鼠>非精英鼠）造成4次 [电流攻击力] 电击，间隔1秒，击杀灰烬，休息1秒后再次攻击，3×3范围30%溅射（无灰烬）",
        ),
        CardTrait(
            title = "深度融合",
            content = "链接、电流和溅射击杀目标有 [生产概率] 生产 [火苗单值] 火苗",
        ),
        CardTrait(
            title = "灵魂融合",
            content = "不占格子",
        ),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "面包家族",
            effect = "攻击间隔减少1.5秒、体力提升20%",
            image = "card_data_cookery_3_5",
        ),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 与同列电棍建立链接，对空、陆、地鼠军造成900灰烬爆炸
        - 连续电击间隔1秒，攻速小于1.45秒则同时电击2次
        - 无法攻击下方电棍所在格
    """.trimIndent()

    // 相关卡片：四张材料卡按参与的融合阶段列出，与材料卡页的反向入口对应；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            ThunderBaguetteCard to CardStage.FusionInitial,
            NumbingChickenCard to CardStage.FusionInitial,
            ChiliPowderCard to CardStage.FusionDeep,
            CoffeePowderCard to CardStage.FusionSoul,
        )

    // 虽然有产火与攻击力数据，但不接入产能增幅卡，也不吃战旗马增幅：不挂任何拐卡槽位。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
