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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 炙烤灯笼鱼：普通卡（管线类/三线类），CSV `card_data_1.csv` 的「炙烤灯笼鱼」一行。
 *
 * 形态：炙烤灯笼鱼 → 炙烤辣灯笼鱼 → 炙烤五香灯笼鱼。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 子弹带穿透（`additional_info` 的「穿透」小节），但没有附加说明。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。
 *
 * 相关卡片：二转形态炙烤五香灯笼鱼是金卡奥丁神使的合成材料之一（CSV 的 corresponding_golden_card_name）。
 */
internal object GrilledLanternfishCard : DefenseCard {

    override val id: String = "x11120460"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "炙烤灯笼鱼",
            image = "x11120460",
            stage = CardStage.Base,
            ability = "向前方3行，发射穿透型带电子弹",
        ),
        CardForm(
            name = "炙烤辣灯笼鱼",
            image = "x1112046e",
            stage = CardStage.First,
            ability = "中行增加1发子弹",
        ),
        CardForm(
            name = "炙烤五香灯笼鱼",
            image = "x1112046f",
            stage = CardStage.Second,
            ability = "两行侧路各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "10",
        category = "管线类/三线类",
        energy = "325",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        11.0, 13.0, 15.0, 17.0, 19.0, 21.0, 25.0, 29.0,
                        33.0, 43.0, 53.0, 68.0, 83.0, 103.0, 123.0, 143.0,
                        163.0,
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
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.05,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258610", "x12258620", "x12258630", "x12258640"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611172", layer = "80"),
                TransferCertificatePiece(image = "x13612172", layer = "80"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "11000",
            totalPrice = "33000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621172", layer = "115"),
                TransferCertificatePiece(image = "x13622172", layer = "115"),
                TransferCertificatePiece(image = "x13623172", layer = "115"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/6（一转加中路，二转加侧路）"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "雷城全家桶", effect = "攻击力提升15%", image = "card_data_cookery_3_31"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「炙烤灯笼鱼结晶」（0x14900112）补，
    // 「嵌入真爱谱中，可以加强炙烤灯笼鱼的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "炙烤灯笼鱼结晶",
        image = "x14900112",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 相关卡片：本卡是合成金卡奥丁神使的材料之一（CSV 的 corresponding_golden_card_name）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(OdinEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
