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
import com.careful.hyperfvm.compose.data.cardDetail.focusTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 萌海马：生肖卡（追踪类/专注追踪），CSV `card_data_4.csv` 的「萌海马」一行。
 *
 * 形态：萌海马 → 嘟嘟萌海马 → 咕噜萌海马；连续发射全屏追踪子弹，
 * 一转痛击 BOSS，二转子弹 +2、子弹带专注属性且不再索敌老鼠障碍。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表的数据全是 0。
 * 「无需气泡」取自 CSV additional_info 的 🫧 小节；索敌细节在 🤔 小节。
 *
 * 售后服务：子弹全屏追踪单个目标（[AttackRoutes.FocusTracking]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[focusTrackingSlot]），另挂全能槽。同组的另外三张名单是「无」，只挂全能槽。
 */
internal object CuteSeahorseCard : DefenseCard {

    override val id: String = "x11122790"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "萌海马",
            image = "x11122790",
            stage = CardStage.Base,
            ability = "连续发射3发全屏追踪子弹，优先攻击场上血量高的老鼠",
        ),
        CardForm(
            name = "嘟嘟萌海马",
            image = "x1112279e",
            stage = CardStage.First,
            ability = "对BOSS产生痛击效果",
        ),
        CardForm(
            name = "咕噜萌海马",
            image = "x1112279f",
            stage = CardStage.Second,
            ability = "子弹数量+2，子弹带有专注属性",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/专注追踪",
        energy = "255",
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
                        20.0, 22.0, 24.0, 26.0, 28.0, 30.0, 35.0, 40.0,
                        45.0, 50.0, 70.0, 90.0, 110.0, 130.0, 150.0, 170.0,
                        200.0,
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
            3.0, 2.95, 2.9, 2.85, 2.8, 2.7, 2.6, 2.5,
            2.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12292210", "x12292220", "x12292230", "x12292240"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 全部为 0，仍按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122790", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112279e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112279f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12292210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12292220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12292230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12292240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611319", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612319", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621319", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622319", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623319", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；索敌细节取自 additional_info 的 🤔 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/5"),
        CardTrait(title = "一转", content = "对BOSS造成1.5倍伤害"),
        CardTrait(title = "二转", content = "专注属性：不索敌老鼠障碍"),
        CardTrait(
            title = "索敌方式",
            content = "优先攻击BOSS，后优先攻击最高血量的鼠军；仅在发射子弹时索敌，目标死亡子弹不会转换目标",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 「无需气泡」取自 CSV additional_info 的 🫧 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "无需气泡", content = "卡片可直接在海底生存"),
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：莓果点心、香料虎、塔利亚神使都不限形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        focusTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FocusTracking
}
