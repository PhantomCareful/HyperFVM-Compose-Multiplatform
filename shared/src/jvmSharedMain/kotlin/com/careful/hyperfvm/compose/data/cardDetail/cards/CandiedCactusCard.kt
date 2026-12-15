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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 糖渍刺梨：普通卡（杂项类/近战类/B.鱼刺类（无法被啃食）），CSV `card_data_1.csv` 的「糖渍刺梨」一行。
 *
 * 形态：糖渍刺梨 → 烟熏刺梨（伤害提升30%）→ 生腌酸刺梨（几率眩晕+死亡爆炸）。
 * 二转形态「生腌酸刺梨」同时是融合卡「刺梨烧烤盘」初级融合的材料（[relatedFusionCard]）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：「不转」「一转」两条
 * 攻击力行分别对应不转与一转形态（一转伤害提升 30%）；二转沿用一转的攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级，标题与副标题都写「攻击间隔」。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 人话解释取自 `transfer_change`（二转眩晕与死亡爆炸）；`additional_info` 里 🤔 之前的
 * 食神谱「营地炖肉」（冷却时间减少 3 秒）进 [cookeries]、「眩晕」小节进 [attributes]，
 * 附加说明进 [notes]。没有图鉴与真爱结晶。
 *
 * 售后服务：刺破路过老鼠的双脚，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 * 食神谱「营地炖肉」只参与冷却计算。
 */
internal object CandiedCactusCard : DefenseCard {

    override val id: String = "x11120940"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "糖渍刺梨",
            image = "x11120940",
            stage = CardStage.Base,
            ability = "刺破路过老鼠的双脚，轮胎也不在话下",
        ),
        CardForm(
            name = "烟熏刺梨",
            image = "x1112094e",
            stage = CardStage.First,
            ability = "伤害提升30%",
        ),
        CardForm(
            name = "生腌酸刺梨",
            image = "x1112094f",
            stage = CardStage.Second,
            ability = "几率眩晕+死亡爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "5400",
        cooldown = "15",
        category = "杂项类/近战类/B.鱼刺类（无法被啃食）",
        energy = "120",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、一转)」，
    // 两条曲线分别写进行小标题；二转沿用一转的数值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        30.0, 36.0, 42.0, 48.0, 54.0, 60.0, 66.0, 78.0,
                        96.0, 120.0, 165.0, 210.0, 255.0, 300.0, 345.0, 390.0,
                        435.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        39.0, 46.0, 54.0, 62.0, 70.0, 78.0, 85.0, 101.0,
                        124.0, 156.0, 214.0, 273.0, 331.0, 390.0, 448.0, 507.0,
                        565.0,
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
            1.2, 1.15, 1.1, 1.05, 1.0, 0.95, 0.9, 0.85,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262310", "x12262320", "x12262330", "x12262340"),
    )

    override val decompose: CardDecompose? = null

    // 转职凭证：凭证图从 card_desc.xml 反查，层数照 CSV 的「解锁层数」。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1500",
            totalPrice = "3000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611211", layer = "10"),
                TransferCertificatePiece(image = "x13612211", layer = "15"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "4000",
            totalPrice = "12000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621211", layer = "30"),
                TransferCertificatePiece(image = "x13622211", layer = "30"),
                TransferCertificatePiece(image = "x13623211", layer = "30"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "攻击附带眩晕效果，10%概率眩晕1.5秒；死亡3×3十字爆炸（中心无2倍伤）"),
    )

    // 食神谱：营地炖肉（冷却时间减少 3 秒），只参与冷却计算。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "营地炖肉",
            effect = "冷却时间减少3秒",
            image = "card_data_cookery_3_39",
        ),
    )

    override val collections: List<String> = emptyList()

    // 卡片属性：additional_info 里 🤔 之前的「眩晕」小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "眩晕", content = "二转后，攻击附带眩晕效果，10%概率眩晕1.5秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 秒杀轮胎鼠，消耗900体力秒杀：垃圾车、越野车、运输鼠、爆米花鼠；对玛门鼠、贪婪魔鼠、玛门玩偶造成10000伤害
    """.trimIndent()

    // 相关卡片：二转「生腌酸刺梨」是融合卡「刺梨烧烤盘」初级融合的材料；
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CactusGrillCard, CardStage.FusionInitial)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.MeleeStrike
}
