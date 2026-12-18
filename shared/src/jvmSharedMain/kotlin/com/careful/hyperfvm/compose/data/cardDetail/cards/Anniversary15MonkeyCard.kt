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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 15周年猴赛雷：普通卡（直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类），
 * CSV `card_data_1.csv` 的「15周年猴赛雷」一行。
 *
 * 形态：15周年猴赛雷 → 捕风手猴赛雷 → 艺术家猴赛雷。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * `card_data_1.csv` 没有分解字段、CSV 的 `transfer_certificate_info` 是「无」，
 * 分解与凭证两栏都留空；也没有食神谱与图鉴。
 * 真爱结晶按 `card_desc.xml` 的「15周年猴赛雷结晶」（0x14900138）补，
 * 「嵌入真爱谱中，可以加强15周年猴赛雷的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：香蕉子弹向前飞出后再飞回，附带穿透效果，不可过火、不可反弹；
 * CSV 的拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马），
 * 走只吃全能增幅的回旋路线（[AttackRoutes.StraightPiercingBoomerang]），不挂反弹槽。
 */
internal object Anniversary15MonkeyCard : DefenseCard {

    override val id: String = "x11122590"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "15周年猴赛雷",
            image = "x11122590",
            stage = CardStage.Base,
            ability = "向前方连续发射2发可以回旋攻击的香蕉子弹",
        ),
        CardForm(
            name = "捕风手猴赛雷",
            image = "x1112259e",
            stage = CardStage.First,
            ability = "攻击力大幅提升",
        ),
        CardForm(
            name = "艺术家猴赛雷",
            image = "x1112259f",
            stage = CardStage.Second,
            ability = "子弹数量+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类",
        energy = "225",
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
                        35.0, 40.0, 45.0, 55.0, 65.0, 75.0, 85.0, 100.0,
                        115.0, 130.0, 165.0, 200.0, 270.0, 420.0, 570.0, 720.0,
                        870.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        52.0, 60.0, 67.0, 82.0, 97.0, 112.0, 127.0, 150.0,
                        172.0, 195.0, 247.0, 300.0, 405.0, 630.0, 855.0, 1080.0,
                        1305.0,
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
        costImages = listOf("x12270210", "x12270220", "x12270230", "x12270240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「15周年猴赛雷结晶」（0x14900138）补，
    // 「嵌入真爱谱中，可以加强15周年猴赛雷的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "15周年猴赛雷结晶",
        image = "x14900138",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的附加说明小节。
    override val notes: String = """
        ## 附加说明
        - 飞出攻击0、-1行，飞回攻击0、+1行（向下为正）
    """.trimIndent()

    // 拐卡名单是「无」：吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马）；
    // 子弹不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingBoomerang
}
