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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.thaliaTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 御风马：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「御风马」一行。
 *
 * 形态：御风马 → 净化御风马 → 菩提御风马。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」，本体 / 技能书 / 凭证都有数值。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶留空；也没有食神谱与图鉴。
 *
 * 售后服务：龙卷风贯穿整行、不可过火、不可反弹；CSV 的拐卡名单是「塔利亚神使」，
 * 塔利亚神使全部形态都能增幅，所以走吃追踪增幅（名单类）的直射路线
 * （[AttackRoutes.StraightPiercingTracking]），挂追踪槽（[thaliaTrackingSlot]，不限形态）
 * 与全能槽（战旗马）；不在平射名单里，也不挂反弹槽。
 */
internal object WindRiderHorseCard : DefenseCard {

    override val id: String = "x11122650"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "御风马",
            image = "x11122650",
            stage = CardStage.Base,
            ability = "召唤1个贯穿攻击本行的龙卷风，可击退，与扇类卡片联动",
        ),
        CardForm(
            name = "净化御风马",
            image = "x1112265e",
            stage = CardStage.First,
            ability = "龙卷风威力提升，增加吹飞效果",
        ),
        CardForm(
            name = "菩提御风马",
            image = "x1112265f",
            stage = CardStage.Second,
            ability = "龙卷风数量+1，秒杀部分空军",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        energy = "280",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、一转)」，
    // 不转与一转各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        90.0, 100.0, 110.0, 130.0, 150.0, 170.0, 190.0, 210.0,
                        240.0, 330.0, 450.0, 600.0, 750.0, 900.0, 1100.0, 1350.0,
                        1600.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        117.0, 130.0, 143.0, 169.0, 195.0, 221.0, 247.0, 273.0,
                        312.0, 429.0, 585.0, 780.0, 975.0, 1170.0, 1430.0, 1755.0,
                        2080.0,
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
            2.0, 1.95, 1.9, 1.85, 1.8, 1.7, 1.6, 1.5,
            1.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12278210", "x12278220", "x12278230", "x12278240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122650", decompose = 12, exchange = 116),
            DecomposeEntry(image = "x1112265e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112265f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12278210", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12278220", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12278230", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12278240", decompose = 32, exchange = 180),
            DecomposeEntry(image = "x13611302", decompose = 18, exchange = 160),
            DecomposeEntry(image = "x13612302", decompose = 18, exchange = 160),
            DecomposeEntry(image = "x13621302", decompose = 24, exchange = 200),
            DecomposeEntry(image = "x13622302", decompose = 24, exchange = 200),
            DecomposeEntry(image = "x13623302", decompose = 24, exchange = 200),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量、一转击飞与二转秒杀各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "击退", content = "陆、空军后退0.5格"),
        CardTrait(title = "一转", content = "击中鼠军死亡直接击飞"),
        CardTrait(
            title = "二转",
            content = "秒杀：(僵尸)滑翔鼠、废品飞兵鼠、神风滑翔鼠、(僵尸)飞行路障鼠、伞兵鼠、" +
                "机械投弹鼠、飞行喷火鼠、虫洞、烟花鼠、(热/僵尸)气球鼠、迷雾鼠、火箭鼠、堕天使鼠",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明取自 CSV additional_info 的附加说明小节。
    override val notes: String = """
        ## 附加说明
        - 可被宴飨女神增幅
        - 常规攻击为1行，场上任意位置存在**换气扇/9周年幸运草扇/旋风牛**时，攻击范围变成3行
    """.trimIndent()

    // 拐卡名单是「塔利亚神使」：全部形态都能增幅、吃追踪增幅（不限形态），不可反弹、
    // 不挂反弹槽；另挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        thaliaTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingTracking
}
