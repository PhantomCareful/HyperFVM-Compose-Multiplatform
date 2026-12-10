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
 * 海盗兔：生肖卡（追踪类/飞镖追踪），CSV `card_data_4.csv` 的「海盗兔」一行。
 *
 * 形态：海盗兔 → 首领海盗兔 → 洛克斯海贼兔。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没有 `skill_image_id`，
 * 技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴。
 * 真爱结晶按 `card_desc.xml` 的「海盗兔结晶」补，「嵌入真爱谱中，可以加强海盗兔的攻击力」→
 * 攻击力 ×1.01~×1.5。CSV 的 `corresponding_golden_card_name` 是「无」，不列相关卡片。
 *
 * 售后服务：金属船锚全屏追踪（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[dartTrackingSlot]）。若被命中老鼠未死亡，船锚会分裂出 1~3 发子弹（分裂数 = 周边
 * 老鼠数），CSV 写明分裂出的子弹同样享受追踪增幅，所以不拆行；另挂全能槽。
 * 船锚不是反弹子弹，不挂反弹槽。
 */
internal object PirateRabbitCard : DefenseCard {

    override val id: String = "x11120920"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "海盗兔",
            image = "x11120920",
            stage = CardStage.Base,
            ability = "全屏追踪金属船锚，如果老鼠未死亡，可以分裂出攻击更高的子弹",
        ),
        CardForm(
            name = "首领海盗兔",
            image = "x1112092e",
            stage = CardStage.First,
            ability = "分裂攻击伤害提高",
        ),
        CardForm(
            name = "洛克斯海贼兔",
            image = "x1112092f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "20",
        category = "追踪类/飞镖追踪",
        energy = "200",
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
        costImages = listOf("x12262210", "x12262220", "x12262230", "x12262240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0，目前不可兑换）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120920", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112092e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112092f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12262210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611210", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612210", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621210", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622210", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623210", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/4"),
        CardTrait(title = "弹射数量", content = "2/3/3"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「海盗兔结晶」（0x14900090）补，
    // 「嵌入真爱谱中，可以加强海盗兔的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "海盗兔结晶",
        image = "x14900090",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节。
    override val notes: String = """
        ## 附加说明
        - 若被命中老鼠未死亡，子弹会以其为中心向周边5×5范围分裂出1~3发子弹（分裂数 = 周边老鼠数），每发子弹造成一次伤害
        - 优先级：0行 > ±1行 > ±2行（“0行”指被命中老鼠所在行）
        - 分裂出的子弹也可享受追踪增幅类卡的加成
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
