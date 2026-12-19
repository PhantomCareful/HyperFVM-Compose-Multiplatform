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
 * 焚寂马：生肖卡（直线射击类/特殊直线类）。
 *
 * 形态：焚寂马 → 星火焚寂马 → 烈日焚寂马。星级曲线（0~16 星）：「直线子弹」「不转冲击波」
 * 「一转冲击波」三条攻击力行分别对应直线子弹与两种冲击波。技能 Lv0~Lv8 共 9 级。凭证一栏留空。
 * 分解兑换的货币是「生肖宝珠」；目前不可兑换。食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：三条攻击力行分行配路（[AttackRoutes.StraightShockwave]）——只有「直线子弹」行能过火
 * （吃平射增幅）、可被反弹并吃反弹增伤；命中后分裂出的穿透冲击波不吃平射、不可反弹，
 * 两行冲击波只吃内部四段与全能增幅。拐卡名单是「平射增幅卡」，挂平射 / 全能 / 反弹三个槽位。
 */
internal object FenjiHorseCard : DefenseCard {

    override val id: String = "x11122670"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "焚寂马",
            image = "x11122670",
            stage = CardStage.Base,
            ability = "向前发射1发直线子弹，击中老鼠后分裂成3向穿透冲击波",
        ),
        CardForm(
            name = "星火焚寂马",
            image = "x1112267e",
            stage = CardStage.First,
            ability = "穿透冲击波威力提高",
        ),
        CardForm(
            name = "烈日焚寂马",
            image = "x1112267f",
            stage = CardStage.Second,
            ability = "增加2路穿透冲击波",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/特殊直线类",
        energy = "320",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，大标题写「攻击力(直线子弹、不转冲击波、一转冲击波)」，
    // 直线子弹与两种冲击波各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(直线子弹、不转冲击波、一转冲击波)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "直线子弹",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        160.0, 200.0, 240.0, 280.0, 380.0, 580.0, 780.0, 980.0,
                        1180.0,
                    ),
                ),
                StatRow(
                    label = "不转冲击波",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        160.0, 200.0, 240.0, 280.0, 380.0, 580.0, 780.0, 980.0,
                        1180.0,
                    ),
                ),
                StatRow(
                    label = "一转冲击波",
                    kind = StatKind.Attack,
                    values = stars(
                        75.0, 90.0, 105.0, 120.0, 135.0, 150.0, 180.0, 210.0,
                        240.0, 300.0, 360.0, 420.0, 570.0, 870.0, 1170.0, 1470.0,
                        1770.0,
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
            1.8, 1.75, 1.7, 1.65, 1.6, 1.5, 1.4, 1.3,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12280210", "x12280220", "x12280230", "x12280240"),
    )

    // 分解兑换：货币是「生肖宝珠」（数量全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122670", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112267e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112267f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12280210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12280220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12280230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12280240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611304", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612304", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621304", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622304", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623304", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：子弹数量、冲击波数与方向、冲击波攻击力各一条；仅直线子弹可被反弹、
    // 可以过火按附加说明补两条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1"),
        CardTrait(title = "冲击波数", content = "3/3/5"),
        CardTrait(title = "冲击波方向", content = "0°，±90°，二转追加±45°"),
        CardTrait(title = "冲击波攻击力", content = "不转同直线子弹攻击力，一转仅冲击波攻击力提升"),
        CardTrait(title = "反弹", content = "仅直线子弹可被反弹"),
        CardTrait(title = "可过火", content = "仅直线子弹可以过火"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 仅直线子弹反弹&过火，命中后分裂成穿透冲击波(可穿岩浆)
        - 目标所在格吃满冲击波
    """.trimIndent()

    // 拐卡名单是「平射增幅卡」：仅直线子弹能过火吃平射增幅、可被反弹吃反弹增伤
    // （冲击波两行由 AttackRoutes.StraightShockwave 关掉平射与反弹），另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightShockwave
}
