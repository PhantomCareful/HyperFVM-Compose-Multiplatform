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
 * 霹雳马：生肖卡（追踪类/特殊追踪），CSV `card_data_4.csv` 的「霹雳马」一行。
 *
 * 形态：霹雳马 → 闪电霹雳马（伤害和频率提升）→ 雷霆霹雳马（伤害范围扩大，储存雷云 +2）；
 * 召唤可以全屏追踪攻击的雷云，对目标进行持续攻击。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表里没有凭证的价格与解锁层数，
 * 凭证一栏留空。没有食神谱、图鉴与真爱结晶。
 * 索敌细节（additional_info 第 3 条）提成「索敌方式」，附加说明只留其余两条。
 *
 * 售后服务：雷云全屏追踪攻击（[AttackRoutes.SpecialTracking]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[specialTrackingSlot]），另挂全能槽。与归元马共用这一组拐卡槽位。
 */
internal object ThunderboltHorseCard : DefenseCard {

    override val id: String = "x11122640"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "霹雳马",
            image = "x11122640",
            stage = CardStage.Base,
            ability = "召唤1个可以全屏追踪攻击的雷云，并对目标进行持续攻击",
        ),
        CardForm(
            name = "闪电霹雳马",
            image = "x1112264e",
            stage = CardStage.First,
            ability = "伤害和频率提升",
        ),
        CardForm(
            name = "雷霆霹雳马",
            image = "x1112264f",
            stage = CardStage.Second,
            ability = "伤害范围扩大，储存雷云+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/特殊追踪",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「攻击力(不转、一转)」，两条曲线分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        7.0, 8.0, 9.0, 11.0, 14.0, 17.0, 20.0, 24.0, 28.0,
                        33.0, 38.0, 44.0, 51.0, 59.0, 68.0, 78.0, 90.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        9.0, 10.0, 12.0, 14.0, 18.0, 22.0, 27.0, 32.0, 37.0,
                        44.0, 51.0, 59.0, 68.0, 79.0, 91.0, 105.0, 121.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "召唤间隔",
        detail = "召唤间隔",
        values = skillValues(
            3.2, 3.1, 3.0, 2.9, 2.8, 2.6, 2.4, 2.1,
            1.6,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12277210", "x12277220", "x12277230", "x12277240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122640", decompose = 12, exchange = 128),
            DecomposeEntry(image = "x1112264e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112264f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12277210", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12277220", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12277230", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12277240", decompose = 32, exchange = 180),
            DecomposeEntry(image = "x13611301", decompose = 18, exchange = 165),
            DecomposeEntry(image = "x13612301", decompose = 18, exchange = 165),
            DecomposeEntry(image = "x13621301", decompose = 24, exchange = 215),
            DecomposeEntry(image = "x13622301", decompose = 24, exchange = 215),
            DecomposeEntry(image = "x13623301", decompose = 24, exchange = 215),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；索敌细节取自 additional_info 第 3 条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹上限", content = "4/4/6"),
        CardTrait(
            title = "索敌方式",
            content = "全屏索敌单个横坐标最远且位于下方的目标，发射追踪穿透子弹攻击沿途陆、空鼠军（10倍伤害），命中后以目标为中心3×3/3×3/5×5范围间隔0.2/0.1/0.1秒造成共10次伤害",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 每 [攻击间隔] 秒召唤1朵雷云储存，攻击时全部飞出
        - 击杀灰烬
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：莓果点心、香料虎、塔利亚神使都不限形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        specialTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SpecialTracking
}
