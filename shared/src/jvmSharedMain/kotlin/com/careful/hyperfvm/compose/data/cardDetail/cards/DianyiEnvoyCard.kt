package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spiritDragonThaliaLateTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 典伊神使：金卡（追踪类/散点追踪），CSV `card_data_3.csv` 的「典伊神使」一行。
 *
 * 形态：典伊神使 → 典伊圣神（三转）→ 冰神·典伊（四转）→ 至尊冰神（终转）。
 * 不转召唤冰晶攻击全屏 8 个敌人，三转耗能减少并附加减速，四转攻击力大幅提升、攻击数量 +2，
 * 终转子弹 +2、可集火。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）加 `star_M` / `star_U`，
 * 「不转攻击力」「四转攻击力」两条曲线分别对应不转与四转及终转形态（三转沿用不转曲线）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换用金卡模板：本体 4 形态 + 4 本技能书 + 三 / 四 / 终转凭证各 3 张 + 进化凭证；
 * 进化凭证的图在 CSV 里是占位符 `card_data_x`，照录。
 * 食神谱为空；图鉴与附加说明记在 [collections] / [notes]。
 * 真爱结晶按 `card_desc.xml` 的「冰神典伊结晶」补。
 *
 * 售后服务：冰晶全屏飞向单个目标（[AttackRoutes.ScatterTracking]）；拐卡名单是精灵龙
 * 加塔利亚神使的四转与终转（[spiritDragonThaliaLateTrackingSlot]），另挂全能槽。
 * 冰晶不会被反弹，不挂反弹槽。
 */
internal object DianyiEnvoyCard : DefenseCard {

    override val id: String = "x1112012a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "典伊神使",
            image = "x1112012a",
            stage = CardStage.Base,
            ability = "召唤冰晶，攻击全屏8个敌人",
        ),
        CardForm(
            name = "典伊圣神",
            image = "x1112012b",
            stage = CardStage.Third,
            ability = "耗能减少，攻击附加减速",
        ),
        CardForm(
            name = "冰神·典伊",
            image = "x1112012c",
            stage = CardStage.Fourth,
            ability = "攻击力大幅提升，攻击数量+2",
        ),
        CardForm(
            name = "至尊冰神",
            image = "x1112012d",
            stage = CardStage.Final,
            ability = "子弹+2，可集火",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "追踪类/散点追踪",
        energy = "325/225/225/225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 大标题只写「攻击力」，两条曲线（不转 / 四转）分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、四转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        85.0, 100.0, 115.0, 130.0, 150.0, 170.0, 190.0, 230.0,
                        270.0, 320.0, 370.0, 430.0, 530.0, 630.0, 830.0, 1030.0,
                        1330.0, 1630.0, 1950.0,
                    ),
                ),
                StatRow(
                    label = "四转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        114.0, 135.0, 155.0, 175.0, 202.0, 229.0, 256.0, 310.0,
                        364.0, 432.0, 499.0, 580.0, 715.0, 850.0, 1120.0, 1390.0,
                        1795.0, 2200.0, 2632.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            6.0, 5.8, 5.6, 5.4, 5.2, 5.0, 4.8, 4.6,
            4.3,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12251210", "x12251220", "x12251230", "x12251240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112012a", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112012b", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x1112012c", decompose = 17, exchange = 0),
            DecomposeEntry(image = "x1112012d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12251210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12251220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12251230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12251240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611136", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612136", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613136", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621136", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622136", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623136", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631136", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632136", decompose = 0, exchange = 96),
            DecomposeEntry(image = "x13633136", decompose = 0, exchange = 96),
            // 进化凭证：`decompose_compose` / `get_compose`；CSV 的图是占位符 `card_data_x`，照录。
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是散点追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击上限", content = "8/8/10/12"),
        CardTrait(title = "三转", content = "冰晶附带减速效果，减速2.5秒"),
        CardTrait(title = "终转", content = "移除冰晶减速效果，附加3×3范围45%溅射伤害，且可集火"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻击力提升5%，金卡收集点≥198可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「冰神典伊结晶」（0x14900056）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "冰神典伊结晶",
        image = "x14900056",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「减速」取自 CSV additional_info 的 🧊 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "三转后，冰晶附带减速效果，减速2.5秒；终转后移除"),
    )

    override val notes: String = """
        ## 附加说明
        - 伤害为单体
        - 存在**反复去世**的bug，即会攻击正在倒下的尸体，使尸体重新站起来再次倒下
    """.trimIndent()

    // 相关卡片：CSV 没有指向合成原材料的字段，暂无反向入口。
    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：精灵龙不限形态，另加塔利亚神使的四转与终转；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiritDragonThaliaLateTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ScatterTracking
}
