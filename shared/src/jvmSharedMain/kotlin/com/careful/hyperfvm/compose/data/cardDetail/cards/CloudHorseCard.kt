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
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 云霞马：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「云霞马」一行。
 *
 * 形态：云霞马 → 绵绵云霞马 → 绚丽云霞马。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`：两组数量全是 0（游戏里还没上架），照录 12 行。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶留空；也没有食神谱与图鉴。
 *
 * 售后服务：云雾子弹向前方三行依次喷射、穿透，不可过火、不可反弹；
 * CSV 的拐卡名单是「喷壶增幅卡」（图标 x11122530 魔杖蛇），实际可被魔杖蛇与塔拉萨神使增幅，
 * 所以走吃喷壶增幅（名单类）的直射路线（[AttackRoutes.StraightPiercingSpray]），
 * 挂喷壶槽（[spraySlot]）与全能槽（战旗马）；不在平射名单里，也不挂反弹槽。
 */
internal object CloudHorseCard : DefenseCard {

    override val id: String = "x11122840"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "云霞马",
            image = "x11122840",
            stage = CardStage.Base,
            ability = "按固定频向前方3行依次喷射1发穿透云雾子弹，几率致盲",
        ),
        CardForm(
            name = "绵绵云霞马",
            image = "x1112284e",
            stage = CardStage.First,
            ability = "攻击力大幅提升",
        ),
        CardForm(
            name = "绚丽云霞马",
            image = "x1112284f",
            stage = CardStage.Second,
            ability = "子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        energy = "285",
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
                        150.0, 180.0, 210.0, 270.0, 330.0, 420.0, 510.0, 600.0,
                        690.0, 840.0, 990.0, 1140.0, 1290.0, 1440.0, 1600.0, 1800.0,
                        2050.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        202.0, 243.0, 283.0, 364.0, 445.0, 567.0, 688.0, 810.0,
                        931.0, 1134.0, 1336.0, 1539.0, 1741.0, 1944.0, 2160.0, 2430.0,
                        2767.0,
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
            2.6, 2.55, 2.5, 2.45, 2.4, 2.35, 2.3, 2.2,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12296210", "x12296220", "x12296230", "x12296240"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 两组数量全是 0，照录 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122840", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112284e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112284f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12296210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12296220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12296230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12296240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611326", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612326", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621326", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622326", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623326", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，单行子弹数量与致盲轮次各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单行)", content = "1/1/2"),
        CardTrait(title = "致盲", content = "老鼠对卡片攻击伤害变为0。第4n/4n/2n轮攻击产生致盲效果（n∈N+），持续3秒"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果，可穿透**岩浆&障碍**"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明取自 CSV additional_info 的致盲效果说明与附加说明两个小节。
    override val notes: String = """
        ## 附加说明
        - 被魔杖蛇、海洋女神增幅
        - 无论有无老鼠都会一直攻击陆、空鼠军
    """.trimIndent()

    // 拐卡名单是「喷壶增幅卡」：只吃喷壶增幅（魔杖蛇、塔拉萨神使），不可过火、不可反弹、
    // 不挂反弹槽；另挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spraySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingSpray
}
