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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 子母三线酒架：融合卡（管线类/三线类）。
 *
 * 形态：子母三线酒架 → 仙人掌花酒架 → 烤灯笼鱼酒架（初级 / 深度 / 灵魂融合）。
 * 合成材料：终结者酒架（三线酒架二转）+ 子母酒瓶弹（酒瓶炸弹二转）→ 子母三线酒架；
 * 仙人掌花刺身（仙人掌刺身二转）→ 仙人掌花酒架；炙烤五香灯笼鱼（炙烤灯笼鱼二转）
 * → 烤灯笼鱼酒架。四张材料卡均有详情页，相关卡片一栏双向互相跳转
 * （[relatedFusionMaterials]）。
 *
 * 融合卡没有转职凭证，凭证一栏不展示。星级曲线（0~16 星），一行攻击力；M / U 没有数据。
 * 品阶数据三行：燃烧伤害（初级融合）与穿透数量（灵魂融合）只展示，深度融合的附加攻击力
 * 加在唯一一行「攻击力」上（[FusionEffect.DeepSingleAttack]），这张卡没有初级段，
 * 由深度开关直接当闸门，按品阶滑杆与开关叠加。技能 Lv0~Lv8 共 9 级；技能书沿用三线酒架
 * 那一套。没有可展示的分解兑换数据，没有图鉴；真爱结晶跟随第一张材料卡三线酒架的「三线酒架结晶」。
 * 附加说明为空（[notes] 不写）。食神谱「葡式蛋挞」冷却时间减少 1 秒、「葡萄美酒」攻击力提升 10%、
 * 「拉菲限量版」攻速提升 3%（游戏原文写 5%，与三线酒架同样按实测记 3%，20 帧 / 秒下只缩减 0.6 帧、
 * 无实际效果）。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤，与其它三线类卡一样挂平射 / 全能 / 反弹三个槽位。
 */
internal object SubmachineThreeLineRackCard : DefenseCard {

    override val id: String = "x11700070"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "子母三线酒架",
            image = "x11700070",
            stage = CardStage.FusionInitial,
            ability = "老鼠被击中后额外附加燃烧buff",
        ),
        CardForm(
            name = "仙人掌花酒架",
            image = "x1170007e",
            stage = CardStage.FusionDeep,
            ability = "每行增加1发子弹",
        ),
        CardForm(
            name = "烤灯笼鱼酒架",
            image = "x1170007f",
            stage = CardStage.FusionSoul,
            ability = "子弹可穿透一定数量老鼠+障碍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/三线类",
        energy = "325",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
            ),
        ),
    )

    // 品阶数据：燃烧伤害与穿透数量只展示；只有深度融合的附加攻击力加在唯一一行「攻击力」上，
    // 深度开关直接当闸门。「两个附加总和」界面按开关现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "燃烧伤害",
                label = "初级融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    13.0, 16.0, 19.0, 22.0, 25.0, 28.0, 31.0, 34.0,
                    42.0, 50.0, 70.0, 90.0, 110.0, 135.0, 160.0, 190.0,
                ),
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
                title = "穿透数量",
                label = "灵魂融合",
                kind = StatKind.Other,
                values = fusionNumbers(
                    3.0, 3.0, 3.0, 3.0, 3.0, 3.0, 3.0, 3.0,
                    3.0, 4.0, 5.0, 6.0, 7.0, 9.0, 11.0, 16.0,
                ),
            ),
        ),
    )

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 4000),
        costImages = listOf("x12210910", "x12210920", "x12210930", "x12210940"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：子弹数量 / 初级融合 / 穿透各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "6/9/9"),
        CardTrait(title = "初级融合", content = "子弹命中后，30%概率每1秒造成共3次 [燃烧伤害] 伤害灼烧，可叠加"),
        CardTrait(title = "穿透", content = "灵魂融合后，子弹可穿透攻击至最多 [穿透数量] 只老鼠后消失"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "葡式蛋挞", effect = "冷却时间减少1秒", image = "card_data_cookery_1_6"),
        CardCookery(name = "葡萄美酒", effect = "攻击力提升10%", image = "card_data_cookery_2_5"),
        // 游戏原文写「攻速提升5%」，实际数据为 3%；3% 只缩减 0.6 帧，不足 1 帧，无实际效果。
        CardCookery(name = "拉菲限量版", effect = "攻速提升3%", image = "card_data_cookery_3_8"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶跟随第一张材料卡三线酒架（[TripleLineRackCard]）的「三线酒架结晶」（0x14900005），
    // 「嵌入真爱谱中，可以加强三线酒架的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "三线酒架结晶",
        image = "x14900005",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 相关卡片：四张材料卡均已登记，按合成顺序列出它们参与的融合阶段；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            TripleLineRackCard to CardStage.FusionInitial,
            WineBottleBombCard to CardStage.FusionInitial,
            CactusSashimiCard to CardStage.FusionDeep,
            GrilledLanternfishCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
