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
import com.careful.hyperfvm.compose.data.cardDetail.multiDirectionFiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 弩箭牛：生肖卡，CSV `card_data_4.csv` 的「弩箭牛」一行。
 *
 * 形态：弩箭牛 → 精英弩箭牛 → 暴力弩箭牛。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 非 0，说明这张卡可以在商店兑换。
 * `additional_info` 分三段：「穿透」收进 [attributes]，附加说明与「讲故事」照抄进 [notes]。
 *
 * 售后服务：前方三行、后方一发共四发子弹，全部沿水平线直飞，吃平射增幅；
 * CSV 的拐卡名单同时写了「平射增幅卡」与「五向增幅卡」（x1112258a，即弗雷神使），
 * 五向增幅对这张卡的每一发子弹都生效（见 [notes] 里的讲故事），所以走 [AttackRoutes.GunTowerFiveWay]；
 * 五向槽与威风虎同口径——只认弗雷神使三转 / 四转 / 终转三个形态，不转 / 一转 / 二转不增幅；
 * 子弹被反弹时吃反弹卡的附伤。
 */
internal object CrossbowCowCard : DefenseCard {

    override val id: String = "x11120300"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "弩箭牛",
            image = "x11120300",
            stage = CardStage.Base,
            ability = "向前方3行，后方1行，射出4发强力飞箭",
        ),
        CardForm(
            name = "精英弩箭牛",
            image = "x1112030e",
            stage = CardStage.First,
            ability = "两侧路各增加1发子弹",
        ),
        CardForm(
            name = "暴力弩箭牛",
            image = "x1112030f",
            stage = CardStage.Second,
            ability = "子弹变为直线穿透类型",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/枪塔类",
        energy = "375",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        16.0, 19.0, 22.0, 25.0, 28.0, 31.0, 34.0, 40.0,
                        49.0, 61.0, 84.0, 107.0, 132.0, 154.0, 179.0, 204.0,
                        234.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257610", "x12257620", "x12257630", "x12257640"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120300", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x1112030e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112030f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12257610", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12257620", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12257630", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12257640", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611161", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612161", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621161", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13622161", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13623161", decompose = 16, exchange = 84),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(正后方+前方3路)", content = "1+3/1+5/1+5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「弩箭牛结晶」（0x14900072）补，
    // 「嵌入真爱谱中，可以加强弩箭牛的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "弩箭牛结晶",
        image = "x14900072",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "二转后，子弹附带穿透效果"),
    )

    override val notes: String = """
        ## 附加说明
        - 此类卡在使用后的下一局中，与其同星级的卡的星级图标会出现大小异常的bug😡
        ## 讲故事
        - 按理来说三转弗雷应该是给散弹牛提供增幅的，但是由于官方不知道 **弩箭牛** 和 **散弹牛** 是两张不同的卡，因此在实装的时候填的是弩箭牛的代码😅
    """.trimIndent()

    // 五向槽与威风虎同口径：只认弗雷神使三转（弗雷圣神）起的三个形态。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        multiDirectionFiveWaySlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GunTowerFiveWay
}
