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
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 糖人马：生肖卡（杂项类/衍生类），CSV `card_data_4.csv` 的「糖人马」一行。
 *
 * 形态：糖人马 → 香芋糖人马 → 缤纷糖人马。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「糖人马攻击力」「小糖马攻击力」两条行分别对应本体与召唤物。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级：CSV 的 `skill_detail`
 * 把糖人马间隔与小糖马间隔分成两行，技能表按两列排开（与香肠同构）；
 * 技能书是 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。
 * 食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：两条攻击力行各吃一种子弹类增幅——糖人马本体糖弹走平射增幅，
 * 小糖马是投掷攻击走投掷增幅（[AttackRoutes.CandyHorse] 按行配路，两行不会串列）；
 * 且只有糖人马子弹可被反弹，小糖马这一路在 [AttackRoutes.CandyHorse] 里用 `rebound = false`
 * 关掉反弹附伤。这张卡同时挂平射槽、投掷槽与反弹槽，另加全能槽。
 */
internal object CandyHorseCard : DefenseCard {

    override val id: String = "x11122720"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "糖人马",
            image = "x11122720",
            stage = CardStage.Base,
            ability = "向前连续发射3个糖弹，每隔一段时间在周围复制出投掷攻击小糖马",
        ),
        CardForm(
            name = "香芋糖人马",
            image = "x1112272e",
            stage = CardStage.First,
            ability = "小糖马溅射伤害100%",
        ),
        CardForm(
            name = "缤纷糖人马",
            image = "x1112272f",
            stage = CardStage.Second,
            ability = "本体增加3发向后的子弹，小糖马子弹+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/衍生类",
        energy = "350",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(糖人马、小糖马)」，
    // 本体与召唤物各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(糖人马、小糖马)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "糖人马攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        45.0, 55.0, 65.0, 70.0, 90.0, 110.0, 140.0, 170.0,
                        200.0, 230.0, 280.0, 360.0, 450.0, 550.0, 660.0, 780.0,
                        900.0,
                    ),
                ),
                StatRow(
                    label = "小糖马攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 150.0, 180.0, 210.0, 240.0, 270.0, 310.0, 350.0,
                        450.0, 550.0, 650.0, 750.0, 850.0, 950.0, 1150.0, 1350.0,
                        1550.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill_detail 把「糖人马间隔」「小糖马间隔」分两行，技能表按两列排开，
    // Lv0~Lv8 共 9 级；技能书图取 decompose_image_id_skill_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔(糖人马、小糖马)",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12285210", "x12285220", "x12285230", "x12285240"),
        series = listOf(
            SkillSeries(
                label = "糖人马间隔",
                values = skillValues(
                    1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
                    0.8,
                ),
            ),
            SkillSeries(
                label = "小糖马间隔",
                values = skillValues(
                    2.5, 2.45, 2.4, 2.35, 2.3, 2.2, 2.1, 2.0,
                    1.75,
                ),
            ),
        ),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）；
    // 技能书图取 decompose_image_id_skill_1..4。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122720", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112272e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112272f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12285210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12285220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12285230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12285240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611309", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612309", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621309", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622309", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623309", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，本体子弹、小糖马子弹与小糖马溅射各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "糖人马子弹数量", content = "3/3/3+3，二转后，前后各3发子弹"),
        CardTrait(title = "小糖马子弹数量", content = "1/1/3"),
        CardTrait(title = "小糖马溅射伤害", content = "3×3范围50%/100%/100%（可被增幅）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 「穿透」「反弹」取自 CSV additional_info 的 🪡 / 🍮 小节，按效果拆成两条属性；
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "糖人马子弹附带穿透效果"),
        CardAttribute(title = "反弹", content = "糖人马子弹可被反弹"),
    )

    // 小糖马召唤说明：按实际召唤规则整理（每 10 秒召唤 2 只、星级跟随母体、
    // 在场 25 秒后消失、不会在已占用格召唤）。
    override val notes: String = """
        ## 小糖马召唤说明
        - 每10秒依次从上至下，从左至右召唤2个投掷攻击小糖马，攻击前方3行内距离最近的老鼠，星级跟随母体，在场25秒后消失
        - 不会在已经占用的地方召唤
    """.trimIndent()

    // 拐卡名单是「平射增幅卡 / 投手增幅卡」：本体糖弹吃平射增幅、小糖马吃投掷增幅；
    // 只有本体糖弹可被反弹，另挂反弹槽（小糖马行由 AttackRoutes.CandyHorse 关掉 rebound）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        throwSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.CandyHorse
}
