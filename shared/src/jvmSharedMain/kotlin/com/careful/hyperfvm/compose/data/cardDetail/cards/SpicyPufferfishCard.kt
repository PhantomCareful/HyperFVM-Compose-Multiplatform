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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 爆辣河豚：普通卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：爆辣河豚 → 朝天椒河豚（毒素效果降低）→ 青芥末河豚（中毒几率降低）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证、分解兑换数据、
 * 人话解释、食神谱、图鉴与真爱结晶；机制说明保存在 [notes]，末行的 B 站视频用
 * `[点击跳转](url)` 超链接，由详情页按站内视频跳转打开。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object SpicyPufferfishCard : DefenseCard {

    override val id: String = "x11120620"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "爆辣河豚",
            image = "x11120620",
            stage = CardStage.Base,
            ability = "是美食也可能是毒药。种卡后清除全屏老鼠，或者清除部分卡片",
        ),
        CardForm(
            name = "朝天椒河豚",
            image = "x1112062e",
            stage = CardStage.First,
            ability = "毒素效果降低",
        ),
        CardForm(
            name = "青芥末河豚",
            image = "x1112062f",
            stage = CardStage.Second,
            ability = "中毒几率降低",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "200",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "325",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        55.0, 54.0, 53.0, 52.0, 50.0, 48.0, 46.0, 43.0,
                        40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
                        15.0,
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

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 没有人话解释。
    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 末行的「双人机制见B战视频」改成 Markdown 超链接；详情页识别 bilibili 视频链接后走站内播放。
    override val notes: String = """
        ## 机制说明
        - 当放置河豚的次数为3/3/2的倍数时对全屏老鼠造成900灰烬伤害，否则清除场上任意10/5/5格防御卡**（算损卡）**
        - 卡片套上瓜皮类卡算作1格，棉花糖等卡无法清除
        - 可在非炸老鼠次数时铲掉河豚来避免炸掉卡片从而手动控制达到预期效果
        - 双人机制请见：[点击跳转](https://www.bilibili.com/video/BV1jDvQeWECG)
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
