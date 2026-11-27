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
 * 威风虎：生肖卡，CSV `card_data_4.csv` 的「威风虎」一行。
 *
 * 形态：威风虎 → 爆气威风虎 → 连弩威风虎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，说明这张卡目前不可兑换。
 *
 * 售后服务：子弹往五个方向打（[AttackRoutes.FiveWay]），水平那一路同时吃五向与平射；
 * 其余方向只吃五向，且五向槽只认丰饶神三转及后续形态（其余五向增幅卡不增幅多向类卡）；
 * 子弹被反弹时每一路都吃反弹卡的附伤。四个槽位都能换卡、调星级。
 */
internal object MajesticTigerCard : DefenseCard {

    override val id: String = "x11120720"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "威风虎",
            image = "x11120720",
            stage = CardStage.Base,
            ability = "分别向前后左右四方向发射1发穿透子弹",
        ),
        CardForm(
            name = "爆气威风虎",
            image = "x1112072e",
            stage = CardStage.First,
            ability = "攻击力提升",
        ),
        CardForm(
            name = "连弩威风虎",
            image = "x1112072f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "195",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0, 32.0,
                        40.0, 55.0, 70.0, 85.0, 100.0, 120.0, 140.0, 160.0,
                        185.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        19.0, 23.0, 26.0, 29.0, 33.0, 36.0, 42.0, 52.0,
                        66.0, 90.0, 115.0, 140.0, 165.0, 198.0, 231.0, 264.0,
                        305.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260610", "x12260620", "x12260630", "x12260640"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120720", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x1112072e", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x1112072f", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12260610", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260620", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260630", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260640", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611194", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13612194", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13621194", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13622194", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13623194", decompose = 6, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(每个方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "0°、180°、±90°"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「威风虎结晶」（0x14900085）补，
    // 「嵌入真爱谱中，可以加强威风虎的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "威风虎结晶",
        image = "x14900085",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val notes: String = """
        ## 附加说明
        - 索敌范围仅为本行
        - ±90°的子弹过火后子弹方向变为向右
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        multiDirectionFiveWaySlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FiveWay
}
