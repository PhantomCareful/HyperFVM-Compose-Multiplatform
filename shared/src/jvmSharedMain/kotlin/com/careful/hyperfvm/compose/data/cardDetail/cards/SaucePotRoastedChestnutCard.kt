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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fusionNumbers
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 酱香锅烤栗子：融合卡（投掷类/灼烧投手）。
 *
 * 形态：酱香锅烤栗子 → 可乐香烤栗子 → 如意香烤栗子（初级 / 深度融合 / 灵魂融合）。
 * 合成材料：焦香烤栗子（糖炒栗子二转，见 [SugarRoastedChestnutCard]）+ 酱香鱿鱼锅
 * （麻辣香锅二转，见 [SpicyHotpotCard]）→ 酱香锅烤栗子；燃烧可乐弹（可乐炸弹二转，
 * 见 [ColaBombCard]）→ 可乐香烤栗子；柿柿如意（青涩柿柿二转，见 [GreenPersimmonCard]）
 * → 如意香烤栗子。四张材料卡通过「相关卡片」互跳。
 *
 * 星级曲线（0~16 星），只保留二转那一条攻击力曲线，大标题与行标签都写「攻击力」、不写「二转」，
 * 「各种数据」里的攻击力计算只命中这一行。星级表的特别提示
 * 「二转仅增加3×3十字范围的伤害」收进 [traits] 的「二转」。品阶数据：初级 / 灵魂两段附加攻击力
 * （[FusionEffect.PrimarySingleAttack] / [FusionEffect.SoulSingleAttack]）按开关与滑杆叠加，
 * 直接加在唯一的「攻击力」行上；深度融合的爆炸伤害 / 爆炸周期只展示、不参与计算。
 * 技能 Lv0~Lv8 共 9 级，技能书沿用糖炒栗子那一套。融合卡没有转职凭证、分解兑换数据、
 * 食神谱与图鉴；真爱结晶跟随第一张材料卡糖炒栗子的「糖炒栗子结晶」。附加说明记进 [notes]。
 *
 * 售后服务：与糖炒栗子一样，栗子子弹是抛物线投掷物，吃投掷增幅而不是平射
 * （[AttackRoutes.BurnThrow]）；拐卡名单是「投手增幅卡」，挂投掷与全能两个槽位。
 */
internal object SaucePotRoastedChestnutCard : DefenseCard {

    override val id: String = "x11700040"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "酱香锅烤栗子",
            image = "x11700040",
            stage = CardStage.FusionInitial,
            ability = "伤害提高扩大到3×3范围",
        ),
        CardForm(
            name = "可乐香烤栗子",
            image = "x1170004e",
            stage = CardStage.FusionDeep,
            ability = "间隔一段时间，额外产生一次3×3爆炸",
        ),
        CardForm(
            name = "如意香烤栗子",
            image = "x1170004f",
            stage = CardStage.FusionSoul,
            ability = "向前方3行投掷栗子子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "160",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只保留二转那一条攻击力曲线，大标题与行标签都写「攻击力」；
    // 「各种数据」里只针对这一行做攻击力计算。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        7.0, 8.0, 9.0, 13.0, 15.0, 19.0, 22.0, 26.0,
                        31.0, 36.0, 42.0, 48.0, 56.0, 64.0, 73.0, 81.0,
                        90.0,
                    ),
                ),
            ),
        ),
    )

    // 初级 / 灵魂两段附加攻击力直接加在唯一的「攻击力」行上；深度融合的爆炸伤害与
    // 爆炸周期只展示，不参与计算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    2.0, 3.0, 3.0, 4.0, 5.0, 6.0, 7.0, 9.0,
                    10.0, 12.0, 14.0, 16.0, 19.0, 21.0, 24.0, 26.0,
                ),
                effect = FusionEffect.PrimarySingleAttack,
            ),
            FusionSeries(
                title = "爆炸伤害",
                label = "深度融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0,
                    900.0, 920.0, 930.0, 950.0, 970.0, 1000.0, 1100.0, 1200.0,
                ),
            ),
            FusionSeries(
                title = "爆炸周期",
                label = "深度融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    7.0, 7.0, 7.0, 7.0, 7.0, 7.0, 7.0, 7.0,
                    7.0, 7.0, 6.0, 6.0, 6.0, 5.0, 4.0, 3.0,
                ),
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    3.0, 3.0, 4.0, 5.0, 6.0, 7.0, 9.0, 10.0,
                    12.0, 14.0, 16.0, 19.0, 21.0, 24.0, 26.0, 30.0,
                ),
                effect = FusionEffect.SoulSingleAttack,
            ),
        ),
    )

    // 技能：Lv0~Lv8 共 9 级，技能书沿用糖炒栗子那一套。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.8, 3.7, 3.5, 3.3, 3.1, 2.9, 2.7, 2.5,
            2.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264810", "x12264820", "x12264830", "x12264840"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：星级表里的特别提示收进「二转」，三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "初级融合", content = "3×3边角伤害与十字保持一致"),
        CardTrait(
            title = "深度融合",
            content = "每 [爆炸周期] 轮攻击子弹命中产生1次 [爆炸伤害] 同数值的爆炸（优先900灰烬伤害，溢出值造成物理伤害+击杀灰烬），首次攻击即爆炸",
        ),
        CardTrait(title = "灵魂融合", content = "向-1、0、1行各投掷一发3×3的子弹，子弹属性独立可叠加"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶跟随第一张材料卡糖炒栗子（[SugarRoastedChestnutCard]）的「糖炒栗子结晶」（0x14900136），
    // 「嵌入真爱谱中，可以加强糖炒栗子的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "糖炒栗子结晶",
        image = "x14900136",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒
    """.trimIndent()

    // 相关卡片：初级融合的两张材料卡（糖炒栗子二转焦香烤栗子、麻辣香锅二转酱香鱿鱼锅）、
    // 深度融合的可乐炸弹（二转燃烧可乐弹）与灵魂融合的青涩柿柿（二转柿柿如意）。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            SugarRoastedChestnutCard to CardStage.FusionInitial,
            SpicyHotpotCard to CardStage.FusionInitial,
            ColaBombCard to CardStage.FusionDeep,
            GreenPersimmonCard to CardStage.FusionSoul,
        )

    // 拐卡名单是「投手增幅卡」，挂投掷与全能两个槽位。
    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BurnThrow
}
