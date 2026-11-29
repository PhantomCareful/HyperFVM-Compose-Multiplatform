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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 风车龙：生肖卡，CSV `card_data_4.csv` 的「风车龙」一行。
 *
 * 形态：风车龙 → 暴击风车龙 → 迅猛风车龙。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴。
 * 真爱结晶按 `card_desc.xml` 的「风车龙结晶」补，「嵌入真爱谱中，可以加强风车龙的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：子弹沿螺线向四面八方飞出（[AttackRoutes.SeaStarFiveWay]），
 * 五个方向的判定口径与海星类一致，五向 / 全能一视同仁，所以不分方向。
 * CSV 的拐卡名单只写了「五向增幅卡」，但名单比 5 方向类窄——
 * 只有三转及以后的弗雷神使能增幅这张卡（[multiDirectionFiveWaySlot]），
 * 龙须面 / 五谷丰登 / 五行蛇都不列；全能增幅照常挂。
 * 子弹不可过火也不可反弹，不挂平射与反弹槽。
 */
internal object WindmillDragonCard : DefenseCard {

    override val id: String = "x11122290"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "风车龙",
            image = "x11122290",
            stage = CardStage.Base,
            ability = "随着扇叶转动，向四面八方飞出漩涡状的糖豆子弹",
        ),
        CardForm(
            name = "暴击风车龙",
            image = "x1112229e",
            stage = CardStage.First,
            ability = "攻击力提升",
        ),
        CardForm(
            name = "迅猛风车龙",
            image = "x1112229f",
            stage = CardStage.Second,
            ability = "子弹数量增加",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/C.旋涡类",
        energy = "400",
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
                        60.0, 70.0, 80.0, 90.0, 110.0, 130.0, 150.0, 180.0,
                        210.0, 250.0, 300.0, 380.0, 500.0, 610.0, 740.0, 870.0,
                        1020.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        69.0, 80.0, 92.0, 103.0, 126.0, 149.0, 172.0, 207.0,
                        241.0, 287.0, 345.0, 437.0, 575.0, 701.0, 851.0, 1000.0,
                        1173.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264910", "x12264920", "x12264930", "x12264940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122290", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112229e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112229f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12264910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611239", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612239", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621239", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622239", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623239", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹总数与初始方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹总数", content = "6/6/9"),
        CardTrait(
            title = "子弹初始方向(不转)",
            content = "230°、290°、350°、50°、110°、170°",
        ),
        CardTrait(
            title = "子弹初始方向(二转)",
            content = "160°、200°、240°、280°、320°、0°、40°、80°、120°",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「风车龙结晶」（0x14900102）补，
    // 「嵌入真爱谱中，可以加强风车龙的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "风车龙结晶",
        image = "x14900102",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「子弹不可过火」「子弹不可反弹」取自 CSV additional_info 的 🚫 小节；
    // 两节原文都只有标题、没有正文，内容留空。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "不可过火", content = "子弹不可过火"),
        CardAttribute(title = "不可反弹", content = "子弹不可被反弹"),
    )

    override val notes: String = """
        ## 附加说明
        - 子弹呈螺线形
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        multiDirectionFiveWaySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
