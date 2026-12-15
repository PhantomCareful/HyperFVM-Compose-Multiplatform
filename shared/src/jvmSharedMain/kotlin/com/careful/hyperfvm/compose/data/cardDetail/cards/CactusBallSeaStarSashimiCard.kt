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
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.fusionNumbers
import com.careful.hyperfvm.compose.data.cardDetail.fusionPercents
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 仙人球海星刺身：融合卡（海星类），CSV `card_data_2.csv` 的「仙人球海星刺身」一行。
 *
 * 形态：仙人球海星刺身 → 奶油海星刺身 → 王冠海星刺身（初级 / 深度 / 灵魂融合）。
 * 合成材料：芥末海星刺身（炭烧海星二转）+ 仙人掌花刺身（仙人掌刺身二转）→ 仙人球海星刺身；
 * 8周年红丝绒（8周年蛋糕二转）→ 奶油海星刺身；王冠蜜糖陷阱（蜜糖陷阱二转）→ 王冠海星刺身。
 * 四张材料卡的详情页都已重制，相关卡片一栏双向互相跳转（[relatedFusionMaterials]）。
 *
 * 融合卡没有转职凭证，凭证一栏不展示。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），一行攻击力；
 * `star_M` / `star_U` 没有数据。
 * 品阶数据取自 CSV 的 `star_fusion`：初级与灵魂两段附加攻击力都加在唯一一行「攻击力」上
 * （[FusionEffect.PrimarySingleAttack] / [FusionEffect.SoulSingleAttack]），按品阶滑杆与开关叠加；
 * 深度融合的溅射伤害（百分比）只展示。
 * CSV 的「两个附加总和」是初级 + 灵魂手动相加的结果，不迁移，界面按开关现算。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书沿用炭烧海星那一套。
 * 没有可展示的分解兑换数据，没有图鉴与真爱结晶；附加说明为空（[notes] 不写）。
 * 食神谱「海鲜大咖」攻击力提升 10%，记在 [cookeries]；
 * CSV `additional_info` 的 🫧 / 🍮 小节（无需气泡、反弹）记进 [attributes]。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向对增幅卡一视同仁、不分方向；
 * CSV 的拐卡名单是「五向增幅卡」，与其它海星类卡一样挂五向 / 反弹 / 全能三个槽位。
 * 灵魂融合后 ±35.26° 方向的子弹触碰上下边框改为追踪子弹，只是弹道变化，仍走五向路线。
 */
internal object CactusBallSeaStarSashimiCard : DefenseCard {

    override val id: String = "x11700120"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "仙人球海星刺身",
            image = "x11700120",
            stage = CardStage.FusionInitial,
            ability = "向后的子弹数量+1",
        ),
        CardForm(
            name = "奶油海星刺身",
            image = "x1170012e",
            stage = CardStage.FusionDeep,
            ability = "攻击附加单格溅射",
        ),
        CardForm(
            name = "王冠海星刺身",
            image = "x1170012f",
            stage = CardStage.FusionSoul,
            ability = "斜向子弹触碰上下边框后，可变为追踪子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "海星类",
        energy = "175",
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
                        200.0, 230.0, 280.0, 360.0, 460.0, 570.0, 690.0, 820.0,
                        970.0,
                    ),
                ),
            ),
        ),
    )

    // 品阶：CSV 的 star_fusion / star_fusion_detail / star_fusion_1..16。
    // 初级与灵魂两段附加攻击力共用一张表，加在唯一一行「攻击力」上；深度溅射伤害只展示。
    // CSV 的「两个附加总和」是手动相加的结果，不迁移，界面按开关现算。
    override val fusion: CardFusion = CardFusion(
        listOf(
            FusionSeries(
                title = "附加攻击力",
                label = "初级融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    18.0, 21.0, 24.0, 30.0, 35.0, 40.0, 50.0, 60.0,
                    70.0, 85.0, 100.0, 130.0, 160.0, 200.0, 240.0, 300.0,
                ),
                effect = FusionEffect.PrimarySingleAttack,
            ),
            FusionSeries(
                title = "溅射伤害",
                label = "深度融合",
                kind = StatKind.Other,
                values = fusionPercents(
                    7.0, 8.0, 9.0, 10.0, 11.0, 12.0, 13.0, 14.0,
                    15.0, 16.0, 17.0, 18.0, 20.0, 25.0, 35.0, 50.0,
                ),
            ),
            FusionSeries(
                title = "附加攻击力",
                label = "灵魂融合",
                kind = StatKind.Attack,
                values = fusionNumbers(
                    20.0, 25.0, 30.0, 35.0, 40.0, 55.0, 70.0, 85.0,
                    100.0, 115.0, 130.0, 150.0, 180.0, 250.0, 300.0, 400.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243910", "x12243920", "x12243930", "x12243940"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量 / 方向与三种融合形态各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "2"),
        CardTrait(title = "子弹方向", content = "±35.26°，±90°，180°"),
        CardTrait(title = "初级融合", content = "180°方向增加1发子弹"),
        CardTrait(title = "深度融合", content = "子弹附加单格溅射"),
        CardTrait(
            title = "灵魂融合",
            content = "±35.26°方向的子弹触碰第1行或第7行的上下边框后转变为追踪子弹，攻击距离触碰位置最近的鼠军",
        ),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "海鲜大咖", effect = "攻击力提升10%", image = "card_data_cookery_3_29"),
    )

    override val collections: List<String> = emptyList()

    // 「无需气泡」与「反弹」取自 CSV additional_info 的 🫧 / 🍮 小节；没有附加说明。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "无需气泡", content = "卡片可直接在海底生存"),
        CardAttribute(title = "反弹", content = "子弹可以被反弹"),
    )

    override val notes: String = ""

    // 相关卡片：四张材料卡的详情页都已建好，按 CSV 的合成顺序列出它们参与的融合阶段；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionMaterials(
            CharcoalGrilledSeaStarCard to CardStage.FusionInitial,
            CactusSashimiCard to CardStage.FusionInitial,
            Anniversary8CakeCard to CardStage.FusionDeep,
            HoneyTrapCard to CardStage.FusionSoul,
        )

    override val amplifierSlots: List<AmplifierSlot> = listOf(fiveWaySlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
