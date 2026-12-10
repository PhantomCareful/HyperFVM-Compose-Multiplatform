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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.dartTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 铁甲飞镖猪：生肖卡（追踪类/飞镖追踪），CSV `card_data_4.csv` 的「铁甲飞镖猪」一行。
 *
 * 形态：铁甲飞镖猪 → 银甲飞镖猪 → 金甲飞镖猪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没有 `skill_image_id`，
 * 技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶留空。
 * 「减速」取自 CSV additional_info 的 🧊 小节。
 * CSV 的 `corresponding_golden_card_name` 是「无」，不列相关卡片。
 *
 * 售后服务：飞镖全屏跟踪（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[dartTrackingSlot]），另挂全能槽；飞镖不是反弹子弹，不挂反弹槽。
 */
internal object ArmoredDartPigCard : DefenseCard {

    override val id: String = "x11131160"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "铁甲飞镖猪",
            image = "x11131160",
            stage = CardStage.Base,
            ability = "扔出4发全屏跟踪攻击子弹,海陆空兼顾",
        ),
        CardForm(
            name = "银甲飞镖猪",
            image = "x1113116e",
            stage = CardStage.First,
            ability = "增加1发子弹，并附加减速",
        ),
        CardForm(
            name = "金甲飞镖猪",
            image = "x1113116f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "28",
        category = "追踪类/飞镖追踪",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        15.0, 18.0, 21.0, 24.0, 27.0, 30.0, 33.0, 36.0,
                        42.0, 52.0, 70.0, 88.0, 108.0, 126.0, 146.0, 166.0,
                        190.0,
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
            3.4, 3.35, 3.3, 3.25, 3.2, 3.15, 3.1, 2.95,
            2.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12255210", "x12255220", "x12255230", "x12255240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0，目前不可兑换）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11131160", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1113116e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1113116f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12255210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12255220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12255230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12255240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611138", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612138", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621138", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622138", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623138", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "4/5/6"),
        CardTrait(title = "一转", content = "子弹附带减速效果，减速4秒"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 「减速」取自 CSV additional_info 的 🧊 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，子弹附带减速效果，减速4秒"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
