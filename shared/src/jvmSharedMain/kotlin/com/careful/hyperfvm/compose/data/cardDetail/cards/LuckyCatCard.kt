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
 * 招财喵：生肖卡（追踪类/散点追踪），CSV `card_data_4.csv` 的「招财喵」一行。
 *
 * 形态：招财喵 → 贵族招财喵 → 御守招财喵；不转召唤大量金币攻击全屏最多 8 个敌人，
 * 一转攻击附加 20% 眩晕，二转攻击力提升并追加眩晕、攻击数 +2。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「二转攻击力」两条曲线分别对应不转与二转形态；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「招财喵结晶」补。
 *
 * 售后服务：金币全屏飞向单个目标（[AttackRoutes.ScatterTracking]）；拐卡名单是精灵龙
 * 加塔利亚神使的四转与终转（[spiritDragonThaliaLateTrackingSlot]），另挂全能槽。
 * 金币不会被反弹，不挂反弹槽。
 */
internal object LuckyCatCard : DefenseCard {

    override val id: String = "x11120210"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "招财喵",
            image = "x11120210",
            stage = CardStage.Base,
            ability = "召唤大量金币攻击全屏范围内最多8只老鼠",
        ),
        CardForm(
            name = "贵族招财喵",
            image = "x1112021e",
            stage = CardStage.First,
            ability = "攻击附加20%眩晕",
        ),
        CardForm(
            name = "御守招财喵",
            image = "x1112021f",
            stage = CardStage.Second,
            ability = "攻击35%，攻击数+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "20",
        category = "追踪类/散点追踪",
        energy = "275",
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
                        60.0, 75.0, 90.0, 105.0, 125.0, 145.0, 165.0, 195.0, 225.0,
                        265.0, 305.0, 345.0, 395.0, 495.0, 695.0, 895.0, 1195.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        81.0, 101.0, 121.0, 141.0, 168.0, 195.0, 222.0, 263.0, 303.0,
                        357.0, 411.0, 465.0, 522.0, 668.0, 938.0, 1208.0, 1613.0,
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
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12256910", "x12256920", "x12256930", "x12256940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120210", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112021e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112021f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12256910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611149", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612149", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621149", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622149", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623149", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是散点追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击上限", content = "8/8/10"),
        CardTrait(title = "定身", content = "0/20%/**2%**概率定身1.5秒"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体/群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「招财喵结晶」（0x14900069）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "招财喵结晶",
        image = "x14900069",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「定身」取自 CSV additional_info 的 🎯 小节，两行分别记一转与二转。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "金币附带定身效果，0/20%/**2%**概率定身1.5秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 伤害为单体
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
