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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 奶茶猪：生肖卡（专业防空/陆空兼备类/C），CSV `card_data_4.csv` 的「奶茶猪」一行。
 *
 * 形态：奶茶猪 → 紫薯奶茶猪 → 爆弹奶茶猪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （对空 / 对地，对空在前）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 图鉴「攻击力提升5%」记在 [collections]；没有结晶。
 *
 * 售后服务：对地子弹直线飞行、对空子弹全屏追踪，但 CSV 的拐卡名单是「无」——
 * 无论直线还是追踪都不在任何子弹类 / 名单类增幅的名单里，两行都吃不到外部倍率
 * （[AttackRoutes.GroundAir]）；图鉴与全能增幅照常生效。陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object MilkTeaPigCard : DefenseCard {

    override val id: String = "x11131140"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "奶茶猪",
            image = "x11131140",
            stage = CardStage.Base,
            ability = "发射对陆对空两种子弹，优先攻击空中敌人",
        ),
        CardForm(
            name = "紫薯奶茶猪",
            image = "x1113114e",
            stage = CardStage.First,
            ability = "对空攻击增加1发子弹",
        ),
        CardForm(
            name = "爆弹奶茶猪",
            image = "x1113114f",
            stage = CardStage.Second,
            ability = "对陆对空各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "90",
        cooldown = "7",
        category = "专业防空/陆空兼备类/C.直线对地，全屏追踪对空，优先对空，对地可过火",
        energy = "255",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（对空在前、对地在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "对空攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 55.0, 60.0, 65.0, 75.0, 85.0, 95.0, 115.0, 135.0,
                        160.0, 190.0, 220.0, 250.0, 280.0, 310.0, 340.0, 370.0,
                    ),
                ),
                StatRow(
                    label = "对地攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 55.0, 60.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        200.0, 260.0, 320.0, 380.0, 460.0, 540.0, 620.0, 700.0,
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
            2.0, 1.95, 1.9, 1.85, 1.8, 1.7, 1.6, 1.5,
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12248210", "x12248220", "x12248230", "x12248240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11131140", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1113114e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1113114f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12248210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12248220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12248230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12248240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611132", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612132", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621132", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622132", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623132", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2+1/3+1/4+2（对空+对地）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = listOf(
        "攻击力提升5%，猪年生肖卡收集点≥48可激活",
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
