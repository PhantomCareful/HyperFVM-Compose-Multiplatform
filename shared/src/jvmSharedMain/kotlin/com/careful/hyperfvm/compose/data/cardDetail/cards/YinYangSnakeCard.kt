package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
 * 阴阳蛇：生肖卡（直线射击类/特殊直线类），CSV `card_data_4.csv` 的「阴阳蛇」一行。
 *
 * 形态：阴阳蛇 → 伯仲阴阳蛇 → 龙虎阴阳蛇。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：子弹沿正前方直线飞行，能过火（吃平射增幅）、可被反弹
 * （[AttackRoutes.SpecialStraight]），二转阳蛇子弹附带穿透不另配路。
 * CSV 的拐卡名单是「平射增幅卡」，挂平射 / 全能 / 反弹三个槽位。
 */
internal object YinYangSnakeCard : DefenseCard {

    override val id: String = "x11122600"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "阴阳蛇",
            image = "x11122600",
            stage = CardStage.Base,
            ability = "阴蛇向前连续发射5发直线子弹",
        ),
        CardForm(
            name = "伯仲阴阳蛇",
            image = "x1112260e",
            stage = CardStage.First,
            ability = "阴蛇阳蛇同时向前发射5发子弹",
        ),
        CardForm(
            name = "龙虎阴阳蛇",
            image = "x1112260f",
            stage = CardStage.Second,
            ability = "阳蛇子弹变穿透，阴蛇子弹掉血效果增强",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/特殊直线类",
        energy = "295",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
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
            2.2, 2.15, 2.1, 2.0, 1.9, 1.8, 1.7, 1.6,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12271210", "x12271220", "x12271230", "x12271240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122600", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112260e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112260f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12271210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12271220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12271230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12271240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611292", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612292", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621292", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622292", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623292", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量、阴蛇毒伤倍率与二转穿透各一条；
    // 子弹可以被反弹、可以过火按实际规则补两条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "5/10/10"),
        CardTrait(title = "阴蛇毒伤倍率", content = "1/1/1.5"),
        CardTrait(title = "二转", content = "阳蛇子弹附带穿透效果"),
        CardTrait(title = "反弹", content = "子弹可以被反弹"),
        CardTrait(title = "可过火", content = "子弹可以过火"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明取自 CSV additional_info 的两个 🤔 小节（穿透 / 附加说明）。
    override val notes: String = """
        ## 附加说明
        - 阴蛇可直接攻击幽灵鼠且首发附带“攻击力×火盆倍率×毒伤倍率”的毒伤，间隔1秒攻击1次，共3次，持续2.1秒
    """.trimIndent()

    // 拐卡名单是「平射增幅卡」：子弹能过火吃平射增幅、可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SpecialStraight
}
