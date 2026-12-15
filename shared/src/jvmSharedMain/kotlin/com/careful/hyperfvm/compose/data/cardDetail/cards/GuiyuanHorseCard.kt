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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.specialTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 归元马：生肖卡（追踪类/特殊追踪），CSV `card_data_4.csv` 的「归元马」一行。
 *
 * 形态：归元马 → 时空归元马（对鼠军的初始还原能力加强）→ 幻境归元马（范围扩大，子弹数量 +1）；
 * 利用时空回溯之力，将范围内距离最近的老鼠送回起点并初始还原。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表的数据全是 0。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空；没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：子弹走特殊追踪路线（[AttackRoutes.SpecialTracking]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[specialTrackingSlot]），另挂全能槽。与霹雳马共用这一组拐卡槽位。
 */
internal object GuiyuanHorseCard : DefenseCard {

    override val id: String = "x11122710"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "归元马",
            image = "x11122710",
            stage = CardStage.Base,
            ability = "利用时空回溯之力，将范围内距离最近的老鼠送回起点，并对其进行初始还原",
        ),
        CardForm(
            name = "时空归元马",
            image = "x1112271e",
            stage = CardStage.First,
            ability = "对鼠军的初始还原能力加强",
        ),
        CardForm(
            name = "幻境归元马",
            image = "x1112271f",
            stage = CardStage.Second,
            ability = "范围扩大，子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/特殊追踪",
        energy = "375",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 140.0, 160.0, 180.0, 210.0, 240.0, 270.0, 360.0, 450.0,
                        540.0, 630.0, 730.0, 850.0, 1000.0, 1150.0, 1350.0, 1600.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.6, 2.55, 2.5, 2.45, 2.4, 2.35, 2.3, 2.2,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12284210", "x12284220", "x12284230", "x12284240"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 全部为 0，仍按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112271e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112271f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12284210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12284220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12284230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12284240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611308", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612308", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621308", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622308", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623308", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；第二条同时说明索敌方式，归进「索敌方式」。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3/3/5行"),
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(
            title = "索敌方式",
            content = "索敌前方 [攻击范围] 内最近单位，秒杀血量小于30%/50%/50%的鼠军，将非BOSS传送至第9列并变为总血量70%/50%/50%的呆呆鼠**（能力同平民鼠）**",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：莓果点心、香料虎、塔利亚神使都不限形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        specialTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SpecialTracking
}
