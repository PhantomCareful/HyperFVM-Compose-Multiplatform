package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
 * 脆心死神大炮：融合卡（炸弹I类/轰炸型）。
 *
 * 形态：脆心死神大炮 → 霸王死神大炮 → 乾坤死神大炮（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：死神大炮（巧克力大炮二转，见 [ChocolateCannonCard]）+ 脆心巧克力投手
 * （巧克力投手二转，见 [ChocolateThrowerCard]）→ 脆心死神大炮；霸王美味电鳗（美味电鳗二转，
 * 见 [DeliciousEelCard]）→ 霸王死神大炮；乾坤分身袋（面粉袋二转，见 [FlourBagCard]）
 * → 乾坤死神大炮。四张材料卡通过「相关卡片」互跳。
 *
 * 星级曲线（0~16 星），「攻击力」块只有一行「物理伤害」（初始全 0，标 [StatRow.fusionAttack]）、
 * 「攻击间隔」块一行；M / U 没有数据。原有对普通鼠军的固定 900 灰烬爆炸不变，
 * 品阶的初级 / 深度 / 灵魂三段附加攻击力（[FusionEffect.PrimarySingleAttack] /
 * [FusionEffect.DeepSingleAttack] / [FusionEffect.SoulSingleAttack]）都是额外的物理伤害，
 * 按三个开关与滑杆叠加成单行附加攻击力（[CardFusion.singleAttackAt]），再按攻击力公式算在
 * 「物理伤害」行上（食神谱 / 真爱结晶 / 图鉴 → 金卡援护 → 战旗马全能增幅）；没有攻击路线，
 * 不出「增幅攻击力」列；「两个附加总和 / 三个附加总和」不迁移，界面按开关现算。
 * 品阶小节下方挂一张提示卡（[CardFusion.tips]）说明附加攻击力是额外的物理伤害、击杀灰烬。
 * 技能 Lv0~Lv8 共 9 级，技能书沿用巧克力大炮那一套。食神谱「巧克力雪球」；融合卡没有
 * 转职凭证、分解兑换数据与图鉴。附加说明记进 [notes]。
 *
 * 售后服务：固定位置轰炸（所在行左数第八格，与巧克力大炮一致），没有攻击路线；
 * 真爱结晶沿用巧克力大炮的「巧克力大炮结晶」，但在这张卡上有效、正常参与计算
 * （与 [ChocolateCannonCard] 那张实测不生效的结晶不同），另挂全能增幅槽（战旗马）。
 * 灰烬爆炸固定 900 不变，物理伤害行的数值吃品阶附加、结晶与战旗马的全能增幅。
 */
internal object CrispyHeartDeathCannonCard : DefenseCard {

    override val id: String = "x11700110"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "脆心死神大炮",
            image = "x11700110",
            stage = CardStage.FusionInitial,
            ability = "无需底座",
        ),
        CardForm(
            name = "霸王死神大炮",
            image = "x1170011e",
            stage = CardStage.FusionDeep,
            ability = "爆炸范围扩大至3×5",
        ),
        CardForm(
            name = "乾坤死神大炮",
            image = "x1170011f",
            stage = CardStage.FusionSoul,
            ability = "爆炸属性改为压扁老鼠",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "炸弹I类/轰炸型",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：0~16 星。「物理伤害」初始全 0，标 fusionAttack，由品阶三段附加攻击力
    // 按攻击力公式（含真爱结晶与战旗马全能增幅）算在这一行上；没有攻击路线，不出「增幅攻击力」列。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "物理伤害",
                    kind = StatKind.Attack,
                    values = stars(
                        0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
                        0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0,
                        0.0,
                    ),
                    fusionAttack = true,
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
                        35.0, 34.0, 33.0, 32.0, 30.0, 28.0, 26.0, 24.0,
                        22.0, 20.0, 18.0, 15.0, 13.0, 10.0, 8.0, 5.0,
                        3.0,
                    ),
                ),
            ),
        ),
    )

    // 三段附加攻击力各一行、逐级数值相同，都是额外的物理伤害，直接加在「物理伤害」行上；
    // 「两个附加总和 / 三个附加总和」是手动相加的结果，不迁移，界面按开关现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0,
                    1000.0, 1200.0, 1400.0, 1600.0, 1800.0, 2000.0, 2500.0, 3000.0,
                ),
                effect = FusionEffect.PrimarySingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "深度融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0,
                    1000.0, 1200.0, 1400.0, 1600.0, 1800.0, 2000.0, 2500.0, 3000.0,
                ),
                effect = FusionEffect.DeepSingleAttack,
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    100.0, 200.0, 300.0, 400.0, 500.0, 600.0, 700.0, 800.0,
                    1000.0, 1200.0, 1400.0, 1600.0, 1800.0, 2000.0, 2500.0, 3000.0,
                ),
                effect = FusionEffect.SoulSingleAttack,
            ),
        ),
        tips = "融合巧克力大炮的附加攻击力为额外的物理伤害，击杀灰烬。",
    )

    // 技能：Lv0~Lv8 共 9 级，技能书沿用巧克力大炮那一套。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 47.0, 44.0, 41.0, 38.0, 35.0, 32.0, 29.0,
            26.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12211010", "x12211020", "x12211030", "x12211040"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：转职变化与附加说明的三段效果拆进来，保留 `**` 粗体；同一形态多条合并成一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2"),
        CardTrait(title = "攻击范围", content = "3×3/3×5/3×5"),
        CardTrait(title = "结晶", content = "**结晶有效**"),
        CardTrait(
            title = "初级融合",
            content = "无需底座；对普通鼠军造成 **900灰烬爆炸**；对精英鼠军造成 **900+初级攻击附加** 伤害，击杀灰烬",
        ),
        CardTrait(
            title = "深度融合",
            content = "对普通鼠军造成 **900灰烬爆炸**；对精英鼠军造成 **900+初级攻击附加+深度攻击附加** 伤害，击杀灰烬",
        ),
        CardTrait(
            title = "灵魂融合",
            content = "对精英鼠军造成 **900+初级攻击附加+深度攻击附加+灵魂攻击附加** 伤害；灰烬爆炸变为碾压且鼠军死亡直接消失（BOSS除外）",
        ),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "巧克力雪球",
            effect = "攻击间隔减少1秒、冷却时间减少2秒",
            image = "card_data_cookery_2_6",
        ),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶沿用巧克力大炮的「巧克力大炮结晶」：巧克力大炮本体上实测不生效（那份数据固定禁用），
    // 到这张融合卡上结晶有效，开关可正常启用并参与计算，加成乘在物理伤害行的攻击力公式里。
    override val crystal: CardCrystal = CardCrystal(
        name = "巧克力大炮结晶",
        image = "x14900015",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明照录；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 无目标也会攻击，子弹落在所在行第8列
    """.trimIndent()

    // 相关卡片：初级融合的两张材料卡（巧克力大炮二转死神大炮、巧克力投手二转脆心巧克力投手）、
    // 深度融合的美味电鳗（二转霸王美味电鳗）与灵魂融合的面粉袋（二转乾坤分身袋）。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            ChocolateCannonCard to CardStage.FusionInitial,
            ChocolateThrowerCard to CardStage.FusionInitial,
            DeliciousEelCard to CardStage.FusionDeep,
            FlourBagCard to CardStage.FusionSoul,
        )

    // 没有攻击路线；物理伤害行的攻击力公式吃全能增幅（战旗马），挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())
}
