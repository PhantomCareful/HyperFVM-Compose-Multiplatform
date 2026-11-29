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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 三线酒架：普通卡（管线类/三线类），CSV `card_data_1.csv` 的「三线酒架」一行。
 *
 * 形态：三线酒架 → 强力三线酒架 → 终结者酒架。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 *
 * 食神谱「拉菲限量版」在游戏里写「攻速提升5%」，实际数据是 3%：3% 在 20 帧 / 秒下
 * 只缩减 0.6 帧，向下取整后为 0，对攻击间隔没有实际效果，这里按实测的 3% 记。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。这张卡是「丘比特神使」的原材料，相关卡片里能跳过去。
 */
internal object TripleLineRackCard : DefenseCard {

    override val id: String = "x111300b0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "三线酒架",
            image = "x111300b0",
            stage = CardStage.Base,
            ability = "可以同时攻击前方三条线",
        ),
        CardForm(
            name = "强力三线酒架",
            image = "x111300be",
            stage = CardStage.First,
            ability = "中间增加一发子弹",
        ),
        CardForm(
            name = "终结者酒架",
            image = "x111300bf",
            stage = CardStage.Second,
            ability = "两边各增加一发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 4000),
        costImages = listOf("x12210910", "x12210920", "x12210930", "x12210940"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611030", layer = "35"),
                TransferCertificatePiece(image = "x13612030", layer = "40"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3900",
            totalPrice = "11700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621030", layer = "65"),
                TransferCertificatePiece(image = "x13622030", layer = "70"),
                TransferCertificatePiece(image = "x13623030", layer = "75"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/6（一转加中路，二转加侧路）"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "葡式蛋挞", effect = "冷却时间减少1秒", image = "card_data_cookery_1_6"),
        CardCookery(name = "葡萄美酒", effect = "攻击力提升10%", image = "card_data_cookery_2_5"),
        // 游戏原文写「攻速提升5%」，实际数据为 3%；3% 只缩减 0.6 帧，不足 1 帧，无实际效果。
        CardCookery(name = "拉菲限量版", effect = "攻速提升3%", image = "card_data_cookery_3_8"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「三线酒架结晶」（0x14900005）补，
    // 「嵌入真爱谱中，可以加强三线酒架的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "三线酒架结晶",
        image = "x14900005",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡既是「丘比特神使」的原材料，也是雪芭煮蛋器灵魂融合的材料；
    // 写成 getter，金卡、融合卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(CupidEnvoyCard) +
            relatedFusionCard(SorbetEggBoilerCard, CardStage.FusionSoul)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
