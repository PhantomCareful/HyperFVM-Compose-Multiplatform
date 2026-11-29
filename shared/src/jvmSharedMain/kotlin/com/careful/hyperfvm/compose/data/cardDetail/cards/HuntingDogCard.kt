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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 狩猎汪：生肖卡（管线类/三线类），CSV `card_data_4.csv` 的「狩猎汪」一行。
 *
 * 形态：狩猎汪 → 丛林狩猎汪 → 部落狩猎汪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`
 * （与呆呆鸡共用同一组技能书图）。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * `additional_info` 只有图鉴，没有食神谱与附加说明。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。图鉴的「攻速提升5%」在技能表里按帧折算攻击间隔：
 * 省下的帧数向下取整，不足 1 帧不生效。
 */
internal object HuntingDogCard : DefenseCard {

    override val id: String = "x11130114"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "狩猎汪",
            image = "x11130114",
            stage = CardStage.Base,
            ability = "同时分别向正前方三路发射1发子弹，共3发子弹",
        ),
        CardForm(
            name = "丛林狩猎汪",
            image = "x1113011e",
            stage = CardStage.First,
            ability = "中间增加1发子弹，共4发子弹",
        ),
        CardForm(
            name = "部落狩猎汪",
            image = "x1113011f",
            stage = CardStage.Second,
            ability = "三路各增加1发子弹，共7发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "10",
        category = "管线类/三线类",
        energy = "300",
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
                        13.0, 15.0, 18.0, 20.0, 23.0, 25.0, 28.0, 33.0,
                        40.0, 50.0, 70.0, 90.0, 110.0, 130.0, 150.0, 170.0,
                        200.0,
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
            1.15, 1.1, 1.05, 1.0, 0.95, 0.9, 0.85, 0.8,
            0.7,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243210", "x12243220", "x12243230", "x12243240"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130114", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x1113011e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x1113011f", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x12243210", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12243220", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12243230", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x12243240", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13611102", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13612102", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13621102", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13622102", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13623102", decompose = 8, exchange = 24),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/7（一转加中路，二转加三路）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升5%，狗年生肖卡收集点≥36可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「狩猎汪结晶」（0x14900048）补，
    // 「嵌入真爱谱中，可以加强狩猎汪的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "狩猎汪结晶",
        image = "x14900048",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
