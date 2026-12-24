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
 * 辣椒粉：普通卡（炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标））。
 *
 * 形态：辣椒粉 → 火爆辣椒粉（产生火苗数量翻倍）→ 魔鬼辣椒粉（爆炸范围扩大至 1 行+1 列）。
 * 星级曲线（0~16 星），只有一条「火苗单值」曲线（[StatKind.FireValue]）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」。这张卡没有分解兑换数据；
 * 转职凭证按价格与解锁层数拆分（一转凭证 1500×2、二转凭证 7800×3）。没有食神谱、图鉴与
 * 真爱结晶；转职变化拆进 [traits]，[notes] 留空。二转形态魔鬼辣椒粉参与融合卡
 * 「麻辣负离子面包」的深度融合，两张通过「相关卡片」互跳。
 *
 * 售后服务：火苗单值星级表只作展示，不参与增幅计算；没有攻击力星级表，不挂拐卡槽位、
 * 不做攻击力计算。
 */
internal object ChiliPowderCard : DefenseCard {

    override val id: String = "x11120220"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "辣椒粉",
            image = "x11120220",
            stage = CardStage.Base,
            ability = "老鼠吃掉后立即死亡并剩下数个火苗",
        ),
        CardForm(
            name = "火爆辣椒粉",
            image = "x1112022e",
            stage = CardStage.First,
            ability = "产生火苗数量翻倍",
        ),
        CardForm(
            name = "魔鬼辣椒粉",
            image = "x1112022f",
            stage = CardStage.Second,
            ability = "爆炸范围扩大至1行+1列",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "技能可提升",
        category = "炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标）",
        energy = "10",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「火苗单值」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗单值",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "火苗单值",
                    kind = StatKind.FireValue,
                    values = stars(
                        25.0, 26.0, 27.0, 28.0, 29.0, 30.0, 31.0, 32.0,
                        33.0, 34.0, 35.0, 36.0, 37.0, 38.0, 39.0, 40.0,
                        41.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 18.0, 16.0,
            14.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12241210", "x12241220", "x12241230", "x12241240"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1500",
            totalPrice = "3000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611285", layer = "90"),
                TransferCertificatePiece(image = "x13612285", layer = "95"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "7800",
            totalPrice = "23400",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621285", layer = "100"),
                TransferCertificatePiece(image = "x13622285", layer = "105"),
                TransferCertificatePiece(image = "x13623285", layer = "110"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "3×3十字/3×3十字/全屏十字"),
        CardTrait(title = "生产火苗", content = "2/4/4朵"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转形态魔鬼辣椒粉参与融合卡「麻辣负离子面包」的深度融合。
    // 写成 getter，融合卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(SpicyNegativeIonBreadCard, CardStage.FusionDeep)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
