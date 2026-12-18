package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 迷你披萨炉：普通卡（直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类），
 * CSV `card_data_1.csv` 的「迷你披萨炉」一行。
 *
 * 形态：迷你披萨炉 → 香脆披萨炉 → 拉丝披萨炉。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 食神谱「多元料理」记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「迷你披萨炉结晶」（0x14900117）补，
 * 「嵌入真爱谱中，可以加强迷你披萨炉的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：迷你披萨沿固定轨迹飞行（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，挂固定轨迹槽（[fixedPathSlot]，
 * 音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）；
 * 子弹不可过火、不可反弹，不挂反弹槽。
 */
internal object MiniPizzaOvenCard : DefenseCard {

    override val id: String = "x11122490"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "迷你披萨炉",
            image = "x11122490",
            stage = CardStage.Base,
            ability = "发射1个延固定轨迹飞行的迷你披萨，伤害沿途老鼠",
        ),
        CardForm(
            name = "香脆披萨炉",
            image = "x1112249e",
            stage = CardStage.First,
            ability = "子弹威力提升25%",
        ),
        CardForm(
            name = "拉丝披萨炉",
            image = "x1112249f",
            stage = CardStage.Second,
            ability = "子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        energy = "330",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        45.0, 60.0, 75.0, 90.0, 110.0, 130.0, 150.0, 180.0,
                        210.0, 240.0, 300.0, 360.0, 420.0, 520.0, 620.0, 850.0,
                        1160.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        56.0, 75.0, 93.0, 112.0, 137.0, 162.0, 187.0, 225.0,
                        262.0, 300.0, 375.0, 450.0, 525.0, 650.0, 775.0, 1062.0,
                        1450.0,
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
            3.8, 3.7, 3.6, 3.5, 3.4, 3.3, 3.2, 3.0,
            2.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267210", "x12267220", "x12267230", "x12267240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2000",
            totalPrice = "4000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611271", layer = "25"),
                TransferCertificatePiece(image = "x13612271", layer = "30"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5000",
            totalPrice = "15000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621271", layer = "80"),
                TransferCertificatePiece(image = "x13622271", layer = "80"),
                TransferCertificatePiece(image = "x13623271", layer = "80"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量一条；穿透取自 additional_info 的穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "多元料理", effect = "攻击力提升20%", image = "card_data_cookery_3_41"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「迷你披萨炉结晶」（0x14900117）补，
    // 「嵌入真爱谱中，可以加强迷你披萨炉的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "迷你披萨炉结晶",
        image = "x14900117",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 子弹方向
        - 子弹从卡片所在格出发依次经过（9，1）和（9，7）格后返回卡片所在格，攻击沿途陆、空鼠军
        ## 附加说明
        - 无论有无鼠军都会定间隔一直攻击
        - 无法攻击未显形的幽灵鼠、非主流鼠
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡鲁班神使的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(LubanEnvoyCard)

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
