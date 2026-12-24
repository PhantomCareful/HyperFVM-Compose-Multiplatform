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
import com.careful.hyperfvm.compose.data.cardDetail.texts

/**
 * 木塞子：普通卡（强力辅助类/特殊增益/C.情绪价值增益）。
 *
 * 形态：木塞子（能堵住老鼠洞）；一转 / 二转暂未开放，只记不转形态。星级表是「空气」——
 * 原表里全是没有实际数值的填充占位文案（拉完了 / ? / 夯 / NPC / 仌 / 顶级），照原样用文本格
 * 展示，不参与任何计算。这张卡不支持技能，没有分解兑换数据与转职变化；凭证一栏写「无」不代表
 * 没有转职凭证，而是这些转职凭证不能通过威望商店获取；没有食神谱、图鉴与真爱结晶；[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CorkCard : DefenseCard {

    override val id: String = "x11190171"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "木塞子",
            image = "x11190171",
            stage = CardStage.Base,
            ability = "能堵住老鼠洞",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "强力辅助类/特殊增益/C.情绪价值增益",
        energy = "75",
        subCard = "差卡😡",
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

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
