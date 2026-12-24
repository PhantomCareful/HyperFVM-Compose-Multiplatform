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
import com.careful.hyperfvm.compose.data.cardDetail.texts

/**
 * 咖啡粉：普通卡（强力辅助类/特殊增益/C.情绪价值增益）。
 *
 * 形态：咖啡粉（可以唤醒沉睡的防御卡，携带它可以在白天地图中使用夜间卡片）→ 名贵咖啡粉
 * （耗能为0）→ 皇族咖啡粉（唤醒范围扩大至3*3格，附加清醒buff）。星级表是「空气」——
 * 原表里全是没有实际数值的填充占位文案（拉完了 / ? / 夯 / NPC / 仌 / 顶级），照原样用文本格
 * 展示，不参与任何计算。这张卡不支持技能，没有分解兑换数据；转职凭证按价格与解锁层数拆分：
 * 一转 500×2=1000 威望（解锁 20 / 25，凭证图 x13611286 / x13612286），
 * 二转 3000×3=9000 威望（解锁 30 / 35 / 40，凭证图 x13621286 / x13622286 / x13623286）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明（清醒BUFF说明）保存在 [notes]。
 * 二转形态皇族咖啡粉参与融合卡「麻辣负离子面包」的灵魂融合，两张通过「相关卡片」互跳。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CoffeePowderCard : DefenseCard {

    override val id: String = "x113e0025"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "咖啡粉",
            image = "x113e0025",
            stage = CardStage.Base,
            ability = "可以唤醒沉睡的防御卡（携带它可以在白天地图中使用夜间卡片）",
        ),
        CardForm(
            name = "名贵咖啡粉",
            image = "x113e002e",
            stage = CardStage.First,
            ability = "耗能为0",
        ),
        CardForm(
            name = "皇族咖啡粉",
            image = "x113e002f",
            stage = CardStage.Second,
            ability = "唤醒范围扩大至3×3格，附加清醒buff",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "强力辅助类/特殊增益/C.情绪价值增益",
        energy = "75/0/0",
        subCard = "差卡😡/好卡😀/好卡😀",
    )

    // 星级：原表标题是「空气」，0~16 星全是占位文案，照原样展示；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "空气",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "空气",
                    kind = StatKind.Other,
                    values = texts(
                        "拉完了", "?", "?", "?", "?", "夯", "?", "?",
                        "?", "NPC", "?", "?", "仌", "?", "?", "?",
                        "顶级",
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：一转与二转都按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "500",
            totalPrice = "1000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611286", layer = "20"),
                TransferCertificatePiece(image = "x13612286", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3000",
            totalPrice = "9000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621286", layer = "30"),
                TransferCertificatePiece(image = "x13622286", layer = "35"),
                TransferCertificatePiece(image = "x13623286", layer = "40"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "1×1/1×1/3×3"),
        CardTrait(title = "清醒buff", content = "10秒内不会陷入沉睡"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保存在小贴士。
    override val notes: String = ""

    // 相关卡片：二转形态皇族咖啡粉参与融合卡「麻辣负离子面包」的灵魂融合。
    // 写成 getter，融合卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(SpicyNegativeIonBreadCard, CardStage.FusionSoul)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
