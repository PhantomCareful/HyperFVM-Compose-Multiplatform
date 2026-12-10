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
 * 冰晶龙：生肖卡（追踪类/散点追踪），CSV `card_data_4.csv` 的「冰晶龙」一行。
 *
 * 形态：冰晶龙 → 四棱冰晶龙 → 独角冰晶龙；不转召唤冰晶攻击全屏最多 6 个敌人，
 * 一转多余子弹可集火，二转攻击附加溅射、攻击数 +2。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 真爱结晶按 `card_desc.xml` 的「冰晶龙结晶」补。
 *
 * 售后服务：冰晶全屏飞向单个目标（[AttackRoutes.ScatterTracking]）；拐卡名单是精灵龙
 * 加塔利亚神使的四转与终转（[spiritDragonThaliaLateTrackingSlot]），另挂全能槽。
 * 冰晶不会被反弹，不挂反弹槽。
 */
internal object IceCrystalDragonCard : DefenseCard {

    override val id: String = "x11122190"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰晶龙",
            image = "x11122190",
            stage = CardStage.Base,
            ability = "召唤冰晶攻击全屏最多6只老鼠",
        ),
        CardForm(
            name = "四棱冰晶龙",
            image = "x1112219e",
            stage = CardStage.First,
            ability = "多余子弹集火",
        ),
        CardForm(
            name = "独角冰晶龙",
            image = "x1112219f",
            stage = CardStage.Second,
            ability = "攻击附加溅射，数量+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "追踪类/散点追踪",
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
                        80.0, 100.0, 120.0, 140.0, 160.0, 190.0, 220.0, 260.0, 300.0,
                        350.0, 400.0, 460.0, 520.0, 660.0, 920.0, 1180.0, 1580.0,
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
        costImages = listOf("x12264110", "x12264120", "x12264130", "x12264140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122190", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112219e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112219f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12264110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611231", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612231", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621231", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622231", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623231", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是散点追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击上限", content = "6/6/8"),
        CardTrait(title = "一转", content = "多余冰晶可集火"),
        CardTrait(title = "二转", content = "冰晶附加3×3范围25%溅射伤害"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体/群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「冰晶龙结晶」（0x14900101）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "冰晶龙结晶",
        image = "x14900101",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 伤害为单体
        - 可索敌&攻击地鼠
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
