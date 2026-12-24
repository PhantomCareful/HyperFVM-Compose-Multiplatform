package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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

/**
 * 菠萝爆炸面包：普通卡（防御类/面包类）。
 *
 * 形态：菠萝爆炸面包（需要放在土司面包上）→ 独角菠萝面包（无需底座）→ 皇冠菠萝面包
 * （能量守恒(不+)）。星级曲线（0~16 星），大标题写「体力(不转、一转)」：不转体力 1100 → 1302，
 * 一转起体力固定 1000（食谱 1200）；二转沿用一转的固定体力，不另开一行。M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」，技能点 400→1600（最高级 8000），
 * 技能书 x12220810..x12220840；原表第 4、5 级的 32 / 38 不是单调递减，照录不改。
 * 转职凭证：一转凭证 550 / 1100（x13611020 层 5、x13612020 层 15）；二转凭证 1800 / 5400
 * （x13621020 层 30、x13622020 层 40、x13623020 层 50）。没有可展示的分解兑换数据；
 * 食神谱「面包家族」体力提升 20%，记在 [cookeries]；没有图鉴与真爱结晶。
 * 「体力固定 1000 点」「需要底座」记进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：只负责阻挡老鼠的进攻、死亡时自爆，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 *
 * 相关卡片：二转形态皇冠菠萝面包是融合卡「火炉菠萝面包」初级融合的材料
 * （[relatedFusionCard]），相关卡片写成 getter，两张卡互相引用。
 */
internal object PineappleBombBreadCard : DefenseCard {

    override val id: String = "x11930080"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "菠萝爆炸面包",
            image = "x11930080",
            stage = CardStage.Base,
            ability = "阻挡老鼠的进攻,体力为零时就会自爆(需要放在土司面包上)",
        ),
        CardForm(
            name = "独角菠萝面包",
            image = "x1113008e",
            stage = CardStage.First,
            ability = "无需底座",
        ),
        CardForm(
            name = "皇冠菠萝面包",
            image = "x1113008f",
            stage = CardStage.Second,
            ability = "能量守恒(不+)",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/面包类",
        energy = "150+/150+/150",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，大标题写「体力(不转、一转)」；不转与一转各占一条曲线，二转沿用一转的固定 1000。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力(不转、一转)",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转体力",
                    kind = StatKind.Health,
                    values = stars(
                        1100.0, 1105.0, 1110.0, 1115.0, 1123.0, 1131.0, 1139.0, 1150.0, 1161.0,
                        1172.0, 1182.0, 1202.0, 1222.0, 1242.0, 1262.0, 1282.0, 1302.0,
                    ),
                ),
                StatRow(
                    label = "一转体力",
                    kind = StatKind.Health,
                    values = stars(
                        1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0,
                        1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0, 1000.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；第 4、5 级的 32 / 38 原表如此，照录不改。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 48.0, 45.0, 32.0, 38.0, 34.0, 30.0, 25.0,
            20.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12220810", "x12220820", "x12220830", "x12220840"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "550",
            totalPrice = "1100",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611020", layer = "5"),
                TransferCertificatePiece(image = "x13612020", layer = "15"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "1800",
            totalPrice = "5400",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621020", layer = "30"),
                TransferCertificatePiece(image = "x13622020", layer = "40"),
                TransferCertificatePiece(image = "x13623020", layer = "50"),
            ),
        ),
    )

    // 人话解释：「体力固定 1000 点」与「需要底座」取自转职说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "体力固定1000"),
        CardTrait(title = "需要底座", content = "不转时，以土司面包为底座\n一转后，无需底座"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "面包家族", effect = "体力提升20%", image = "card_data_cookery_3_5"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 4×3灰烬爆炸
        - 可以抵挡竞技卡的攻击
    """.trimIndent()

    // 相关卡片：二转形态皇冠菠萝面包是融合卡「火炉菠萝面包」的初级融合材料；融合卡用
    // 初级融合形态展示。写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(FurnacePineappleBreadCard, CardStage.FusionInitial)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
