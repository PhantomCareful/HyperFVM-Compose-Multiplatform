package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 蜜糖陷阱：普通卡（追踪类/专注追踪），CSV `card_data_1.csv` 的「蜜糖陷阱」一行。
 *
 * 形态：蜜糖陷阱 → 香浓蜜糖陷阱 → 王冠蜜糖陷阱；在格子上留下蜜糖陷阱，
 * 吸引蜜蜂攻击精英鼠军，一转痛击 BOSS，二转蜜蜂 +3。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * `card_data_1.csv` 没有分解字段、CSV 的 `transfer_certificate_info` 是「无」，
 * 分解与凭证两栏都留空（`card_desc.xml` 有凭证道具图，但没有价格与解锁层数）。
 * 食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：CSV 的拐卡名单是「无」，没有专属拐卡；但战旗马的全能增幅仍然生效，
 * 所以只挂全能槽（[universalSlot]）。蜜蜂仍走攻击路线（[AttackRoutes.FocusTracking]），
 * 星级表的攻击力照常展示。
 * 相关卡片：二转形态「王冠蜜糖陷阱」是融合卡「王冠海星刺身」（仙人球海星刺身灵魂融合）的材料
 * （[relatedFusionCard]）。
 */
internal object HoneyTrapCard : DefenseCard {

    override val id: String = "x11122750"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "蜜糖陷阱",
            image = "x11122750",
            stage = CardStage.Base,
            ability = "在格子上留下蜜糖陷阱，吸引3只群体攻击精英鼠的蜜蜂🐝",
        ),
        CardForm(
            name = "香浓蜜糖陷阱",
            image = "x1112275e",
            stage = CardStage.First,
            ability = "可对BOSS造成痛击",
        ),
        CardForm(
            name = "王冠蜜糖陷阱",
            image = "x1112275f",
            stage = CardStage.Second,
            ability = "吸引蜜蜂数量+3🐝🐝🐝",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/专注追踪",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        100.0, 110.0, 120.0, 140.0, 160.0, 180.0, 200.0, 250.0,
                        300.0, 350.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0,
                        1000.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "准备时间",
        detail = "准备时间",
        values = skillValues(
            15.0, 14.1, 13.2, 12.3, 10.8, 9.3, 7.8, 6.3,
            4.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12286210", "x12286220", "x12286230", "x12286240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；索敌优先级取自 additional_info 的 🤔 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "对BOSS造成2倍伤害"),
        CardTrait(title = "召唤", content = "每 **攻击间隔÷3** 秒召唤1/1/2只蜜蜂，集满3/3/6只后飞出攻击全屏鼠军"),
        CardTrait(title = "索敌方式", content = "优先攻击BOSS，后优先攻击最高血量的鼠军"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 不占格子
    """.trimIndent()

    // 相关卡片：二转「王冠蜜糖陷阱」参与融合卡仙人球海星刺身的灵魂融合；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CactusBallSeaStarSashimiCard, CardStage.FusionSoul)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FocusTracking
}
