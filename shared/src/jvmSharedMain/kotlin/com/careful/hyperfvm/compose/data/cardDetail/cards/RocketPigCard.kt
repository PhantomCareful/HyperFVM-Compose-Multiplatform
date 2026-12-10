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
import com.careful.hyperfvm.compose.data.cardDetail.spiceTigerThaliaTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 火箭猪：普通卡（追踪类/群轰追踪），CSV `card_data_4.csv` 的「火箭猪」一行。
 *
 * 形态：火箭猪 → 运载火箭猪 → 反重力火箭猪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `decompose_image_id_skill_*`。
 * CSV 没有转职凭证，价格与层数写进 [decompose] 的兑换列。
 * 没有食神谱；图鉴记在 [collections]。
 * 真爱结晶按 `card_desc.xml` 的「火箭猪结晶」补，「嵌入真爱谱中，可以加强火箭猪的攻击力」→
 * 攻击力 ×1.01~×1.5。
 * CSV 的 🤔 附加说明与 💡 讲故事小节记进 [notes]；🎯 定身小节记进 [attributes]。
 *
 * 售后服务：全屏追踪导弹，索敌单个目标、3×3 群体伤害、可对空
 * （[AttackRoutes.GroupBombardTracking]）；拐卡名单是香料虎（不限形态）与塔利亚神使
 * （任意形态，[spiceTigerThaliaTrackingSlot]），另挂全能槽。导弹不会被反弹，不挂反弹槽。
 */
internal object RocketPigCard : DefenseCard {

    override val id: String = "x11120150"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "火箭猪",
            image = "x11120150",
            stage = CardStage.Base,
            ability = "全屏追踪导弹攻击，强大范围伤害",
        ),
        CardForm(
            name = "运载火箭猪",
            image = "x1112015e",
            stage = CardStage.First,
            ability = "攻击力提升20%，击中的老鼠附加定身效果",
        ),
        CardForm(
            name = "反重力火箭猪",
            image = "x1112015f",
            stage = CardStage.Second,
            ability = "连续发射3枚导弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "60",
        cooldown = "32",
        category = "追踪类/群轰追踪",
        energy = "255",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「攻击力」，两条曲线分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 240.0, 260.0,
                        280.0, 300.0, 340.0, 380.0, 420.0, 460.0, 500.0, 540.0,
                        590.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        144.0, 168.0, 192.0, 216.0, 240.0, 264.0, 288.0, 312.0,
                        336.0, 360.0, 408.0, 456.0, 504.0, 552.0, 600.0, 648.0,
                        708.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            6.0, 5.8, 5.6, 5.4, 5.2, 5.0, 4.8, 4.6,
            4.35,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12244910", "x12244920", "x12244930", "x12244940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120150", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112015e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112015f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12244910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12244940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611129", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612129", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621129", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622129", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623129", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是群轰追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3"),
        CardTrait(title = "一转", content = "炮弹附带定身效果，定身2秒"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成3×3群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻速提升5%，猪年生肖卡收集点≥48可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「火箭猪结晶」（0x14900061）补，
    // 「嵌入真爱谱中，可以加强火箭猪的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "火箭猪结晶",
        image = "x14900061",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「定身」取自 CSV additional_info 的 🎯 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "一转后，炮弹附带定身效果，定身2秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 火箭猪存在发射出多发子弹的bug，目前一次最多可发射6发子弹
        - **火箭猪** 和 **咖喱龙虾炮** 可用于双塔100卡爆击
        ## 讲故事
        - 早期火箭猪虽然文字描述的子弹数是1/1/2，但实际子弹是2/2/3，也就是说bug修复前的火箭猪并不是放置数量少的时候多一发子弹，而是放置数量多的时候少一发子弹
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指向「盖亚神使」（x1112065a），
    // 这张金卡还没迁移，暂时没有反向入口；迁移后在这里补 relatedGoldenCard。
    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：香料虎不限形态，塔利亚神使任意形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiceTigerThaliaTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroupBombardTracking
}
