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
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 查克拉兔：生肖卡，CSV `card_data_4.csv` 的「查克拉兔」一行。
 *
 * 形态：查克拉兔 → 上忍查克拉兔 → 影级查克拉兔。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，说明这张卡目前不可兑换。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶一栏不写；也没有食神谱与图鉴。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向的子弹对增幅卡一视同仁：
 * 五向增幅、反弹增伤、全能增幅对五个方向全部有效，所以不分方向。
 * CSV 的拐卡名单只有「五向增幅卡」，不挂平射槽；子弹可以被反弹，挂反弹槽。
 */
internal object ChakraRabbitCard : DefenseCard {

    override val id: String = "x11122020"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "查克拉兔",
            image = "x11122020",
            stage = CardStage.Base,
            ability = "向5个方向分别发射1个可穿透的能量子弹",
        ),
        CardForm(
            name = "上忍查克拉兔",
            image = "x1112202e",
            stage = CardStage.First,
            ability = "能量守恒",
        ),
        CardForm(
            name = "影级查克拉兔",
            image = "x1112202f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "10",
        category = "海星类",
        energy = "260+/335/335",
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
                        60.0, 70.0, 80.0, 90.0, 110.0, 130.0, 150.0, 180.0,
                        210.0, 250.0, 300.0, 380.0, 500.0, 610.0, 740.0, 870.0,
                        1020.0,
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
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.1,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262610", "x12262620", "x12262630", "x12262640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122020", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112202e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112202f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12262610", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262620", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262630", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262640", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611213", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612213", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621213", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622213", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623213", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "±35.26°，±90°，180°"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 「反弹」与「穿透」取自 CSV additional_info 的 🍮 / 🪡 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "反弹", content = "子弹可以被反弹"),
        CardAttribute(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(fiveWaySlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
