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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spiritDragonThaliaLateTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 魔法猪：生肖卡（追踪类/散点追踪），CSV `card_data_4.csv` 的「魔法猪」一行。
 *
 * 形态：魔法猪 → 冰霜魔法猪 → 暴雪元素猪；不转召唤大量雪球攻击全屏最多 7 个敌人，
 * 一转耗能减少、攻击上限 +1，二转攻击力大幅提升并附加减速。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「二转攻击力」两条曲线分别对应不转与二转形态；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 图鉴「攻击力提升10%」进 [collections]；真爱结晶按 `card_desc.xml` 的「魔法猪结晶」补。
 *
 * 售后服务：雪球全屏飞向单个目标（[AttackRoutes.ScatterTracking]）；拐卡名单是精灵龙
 * 加塔利亚神使的四转与终转（[spiritDragonThaliaLateTrackingSlot]），另挂全能槽。
 * 雪球不会被反弹，不挂反弹槽。
 */
internal object MagicPigCard : DefenseCard {

    override val id: String = "x11120120"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "魔法猪",
            image = "x11120120",
            stage = CardStage.Base,
            ability = "能够召唤大量雪球，攻击全屏最多7个敌人",
        ),
        CardForm(
            name = "冰霜魔法猪",
            image = "x1112012e",
            stage = CardStage.First,
            ability = "耗能减少，攻击上限+1",
        ),
        CardForm(
            name = "暴雪元素猪",
            image = "x1112012f",
            stage = CardStage.Second,
            ability = "攻击力大幅提升，附加减速效果",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "60",
        category = "追踪类/散点追踪",
        energy = "325/225/225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 70.0, 80.0, 95.0, 110.0, 125.0, 140.0, 155.0, 190.0,
                        255.0, 350.0, 455.0, 550.0, 655.0, 750.0, 855.0, 960.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        81.0, 94.0, 108.0, 128.0, 148.0, 168.0, 189.0, 209.0, 256.0,
                        344.0, 472.0, 614.0, 742.0, 884.0, 1012.0, 1154.0, 1296.0,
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
        costImages = listOf("x12244610", "x12244620", "x12244630", "x12244640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120120", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1112012e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112012f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12244610", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12244620", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12244630", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x12244640", decompose = 32, exchange = 96),
            DecomposeEntry(image = "x13611124", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612124", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621124", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622124", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623124", decompose = 16, exchange = 48),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是散点追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击上限", content = "7/8/8"),
        CardTrait(title = "二转", content = "雪球附带减速效果，减速2秒"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体/群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻击力提升10%，猪年生肖卡收集点≥36可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「魔法猪结晶」（0x14900059）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "魔法猪结晶",
        image = "x14900059",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「减速」取自 CSV additional_info 的 🧊 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "二转后，雪球附带减速效果，减速2秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 魔法猪单格AOE，总伤害 = 基础攻击力 × 单格内老鼠数量
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：精灵龙不限形态，另加塔利亚神使的四转与终转；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiritDragonThaliaLateTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ScatterTracking
}
