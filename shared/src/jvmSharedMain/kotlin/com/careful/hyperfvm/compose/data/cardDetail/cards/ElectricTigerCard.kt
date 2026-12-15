package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 电流虎：生肖卡（追踪类/特殊追踪），CSV `card_data_4.csv` 的「电流虎」一行。
 *
 * 形态：电流虎 → 磁铁电流虎（溅射附近 3 只老鼠）→ 氢能电流虎（增加 1 条闪电链）；
 * 向周围发射闪电链，对敌人持续造成高强度伤害。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线；
 * 体力照 CSV 的 `strength` 写 200。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表里没有凭证的价格与解锁层数，
 * 凭证一栏留空。真爱结晶按 `card_desc.xml` 的「电流虎结晶」补成攻击型；
 * 没有食神谱与图鉴。附加说明里的卡顿提醒单独放在基本资料顶部的警告卡（劝退提示）。
 *
 * 售后服务：闪电链走特殊追踪路线（[AttackRoutes.SpecialTracking]）；CSV 的拐卡名单是「无」，
 * 没有专属拐卡，只挂全能槽（[universalSlot]），吃不到追踪增幅。
 */
internal object ElectricTigerCard : DefenseCard {

    override val id: String = "x11120580"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "电流虎",
            image = "x11120580",
            stage = CardStage.Base,
            ability = "向周围发射1条闪电链，对敌人持续高强度的伤害",
        ),
        CardForm(
            name = "磁铁电流虎",
            image = "x1112058e",
            stage = CardStage.First,
            ability = "溅射附近3只老鼠",
        ),
        CardForm(
            name = "氢能电流虎",
            image = "x1112058f",
            stage = CardStage.Second,
            ability = "增加1条闪电链",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "200",
        cooldown = "7",
        category = "追踪类/特殊追踪",
        energy = "335",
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
                        75.0, 90.0, 105.0, 120.0, 150.0, 180.0, 210.0, 255.0, 300.0,
                        345.0, 405.0, 465.0, 525.0, 585.0, 645.0, 705.0, 780.0,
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
            2.5, 2.45, 2.4, 2.35, 2.3, 2.2, 2.1, 2.0,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259510", "x12259520", "x12259530", "x12259540"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120580", decompose = 8, exchange = 54),
            DecomposeEntry(image = "x1112058e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112058f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12259510", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12259520", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12259530", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12259540", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611183", decompose = 12, exchange = 81),
            DecomposeEntry(image = "x13612183", decompose = 12, exchange = 81),
            DecomposeEntry(image = "x13621183", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622183", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623183", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 与 additional_info。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "5×5/5×5/7×7"),
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "一转", content = "闪电每次都向当前目标为中心索敌 [攻击范围] 内最近目标溅射，总计3只"),
        CardTrait(
            title = "索敌方式",
            content = "索敌 [攻击范围] 内最靠左的目标造成2次电击（8技能1次），间隔1秒",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「电流虎结晶」（0x14900080）补，
    // 「嵌入真爱谱中，可以加强电流虎的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "电流虎结晶",
        image = "x14900080",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val warning: String =
        "1.当电流虎在场数量较多时，攻击容易造成卡顿\n2.电流虎经过三番五次的加强后仍然是这幅局面"

    override val notes: String = """
        ## 附加说明
        - 仅攻击陆军
        - 击杀灰烬
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SpecialTracking
}
