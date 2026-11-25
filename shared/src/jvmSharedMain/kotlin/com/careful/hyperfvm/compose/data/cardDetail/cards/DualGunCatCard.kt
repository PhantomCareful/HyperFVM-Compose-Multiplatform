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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 双枪喵：生肖卡，CSV `card_data_4.csv` 的「双枪喵」一行。
 *
 * 形态：双枪喵 → 左轮双枪喵 → 等离子双枪喵。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，说明这张卡目前不可兑换。
 * `additional_info` 只有「穿透」一条附加属性，没有附加说明。
 *
 * 售后服务：子弹全部往前后两个方向直飞（[AttackRoutes.ForwardBack]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。
 */
internal object DualGunCatCard : DefenseCard {

    override val id: String = "x11120260"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "双枪喵",
            image = "x11120260",
            stage = CardStage.Base,
            ability = "分别向前后两方向射出穿透型子弹",
        ),
        CardForm(
            name = "左轮双枪喵",
            image = "x1112026e",
            stage = CardStage.First,
            ability = "后方增加1发子弹",
        ),
        CardForm(
            name = "等离子双枪喵",
            image = "x1112026f",
            stage = CardStage.Second,
            ability = "前方增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "305",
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
                        16.0, 19.0, 22.0, 25.0, 28.0, 31.0, 35.0, 40.0,
                        50.0, 60.0, 85.0, 110.0, 140.0, 170.0, 200.0, 230.0,
                        260.0,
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
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.4,
            1.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257410", "x12257420", "x12257430", "x12257440"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120260", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112026e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112026f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12257410", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257420", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257430", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257440", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611156", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612156", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621156", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622156", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623156", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(后+前)", content = "2+2/3+2/3+3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ForwardBack
}
