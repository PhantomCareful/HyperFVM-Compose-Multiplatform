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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 焦油喷壶：普通卡（直线射击类/B型穿透类（可过火，不可反弹）/A.直射类），
 * CSV `card_data_1.csv` 的「焦油喷壶」一行。
 *
 * 形态：焦油喷壶 → 强力焦油喷壶 → 祝融喷壶。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「二转攻击力」两条曲线；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * CSV 的 `transfer_certificate_info` 写「无」，凭证一栏留空。
 * 第一张表没有 `decompose_*` / `get_*` 列，拿不到分解兑换数据；
 * 没有食神谱、图鉴与真爱结晶。
 * 穿透取自 `additional_info` 的 🪡穿透小节。
 *
 * 售后服务：油滴沿正前方直飞并附带穿透，能过火（吃平射增幅）、不可反弹
 * （[AttackRoutes.StraightPiercingFireNoRebound]，路线关闭 rebound）。
 * CSV 的拐卡名单是「平射增幅卡」（图标 x11190141 火盆），挂平射槽与全能槽（战旗马），
 * 不挂反弹槽。
 */
internal object TarKettleCard : DefenseCard {

    override val id: String = "x11130090"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "焦油喷壶",
            image = "x11130090",
            stage = CardStage.Base,
            ability = "喷出有贯穿横排效果的高伤害油滴，穿过火盆可喷射火焰提高伤害",
        ),
        CardForm(
            name = "强力焦油喷壶",
            image = "x1113009e",
            stage = CardStage.First,
            ability = "攻击范围6格",
        ),
        CardForm(
            name = "祝融喷壶",
            image = "x1113009f",
            stage = CardStage.Second,
            ability = "威力提高至2倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，不可反弹）/A.直射类",
        energy = "150",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        20.0, 24.0, 28.0, 32.0, 36.0, 40.0, 44.0, 52.0,
                        64.0, 80.0, 110.0, 140.0, 170.0, 200.0, 230.0, 260.0,
                        290.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        40.0, 48.0, 56.0, 64.0, 72.0, 80.0, 88.0, 104.0,
                        128.0, 160.0, 220.0, 280.0, 340.0, 400.0, 460.0, 520.0,
                        580.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12211710", "x12211720", "x12211730", "x12211740"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，攻击范围一条；穿透取自 additional_info 的 🪡穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "4/4/6格"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 拐卡名单是「平射增幅卡」：子弹能过火吃平射增幅，另挂全能槽；
    // 属于不可反弹的 B 型穿透类，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingFireNoRebound
}
