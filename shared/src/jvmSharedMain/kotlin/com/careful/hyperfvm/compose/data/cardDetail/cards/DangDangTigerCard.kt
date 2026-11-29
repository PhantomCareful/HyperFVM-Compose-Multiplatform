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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 铛铛虎：生肖卡，CSV `card_data_4.csv` 的「铛铛虎」一行。
 *
 * 形态：铛铛虎 → 速热铛铛虎 → 微波铛铛虎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 真爱结晶按 `card_desc.xml` 的「铛铛虎结晶」补，「嵌入真爱谱中，可以加强铛铛虎的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：灼烧糕饼是抛物线投掷物，吃投掷增幅而不是平射（[AttackRoutes.BurnThrow]）；
 * CSV 的拐卡名单是「投手增幅卡」，与其它投掷类卡一样挂投掷与全能两个槽位。
 */
internal object DangDangTigerCard : DefenseCard {

    override val id: String = "x11120570"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "铛铛虎",
            image = "x11120570",
            stage = CardStage.Base,
            ability = "投掷高温糕饼，持续伤害前方老鼠",
        ),
        CardForm(
            name = "速热铛铛虎",
            image = "x1112057e",
            stage = CardStage.First,
            ability = "伤害提高",
        ),
        CardForm(
            name = "微波铛铛虎",
            image = "x1112057f",
            stage = CardStage.Second,
            ability = "攻击范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        7.0, 8.0, 9.0, 12.0, 14.0, 16.0, 19.0, 23.0,
                        27.0, 32.0, 36.0, 43.0, 50.0, 57.0, 64.0, 71.0,
                        78.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        8.0, 9.0, 10.0, 14.0, 16.0, 19.0, 22.0, 27.0,
                        32.0, 38.0, 43.0, 51.0, 60.0, 68.0, 76.0, 85.0,
                        93.0,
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
            3.8, 3.7, 3.5, 3.3, 3.1, 2.9, 2.7, 2.5,
            2.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259410", "x12259420", "x12259430", "x12259440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120570", decompose = 8, exchange = 54),
            DecomposeEntry(image = "x1112057e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112057f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12259410", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12259420", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12259430", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12259440", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611182", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612182", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621182", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622182", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623182", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，攻击距离与逐形态的攻击范围各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "4格"),
        CardTrait(title = "攻击范围", content = "3×3十字/3×3十字/3×3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「铛铛虎结晶」补，
    // 「嵌入真爱谱中，可以加强铛铛虎的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "铛铛虎结晶",
        image = "x14900079",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ZhurongEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BurnThrow
}
