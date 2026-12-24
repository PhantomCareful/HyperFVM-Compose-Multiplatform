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
 * 鼠乐宝味觉糖：普通卡（强力辅助类/变道控制聚怪）。
 *
 * 形态：鼠乐宝味觉糖（释放诱惑气味，将定力不足的老鼠吸引到本行）→ 黑加仑味觉糖
 * （释放气味的同时留下1行毒气）→ 车厘子味觉糖（范围扩大到5×5）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，
 * 没有分解兑换数据；凭证一栏写「无」不代表没有转职凭证（道具 x13611175 / x13612175 /
 * x13621175 / x13622175 / x13623175），而是这些转职凭证不能通过威望商店获取；
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object MouseJoyCandyCard : DefenseCard {

    override val id: String = "x11120480"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "鼠乐宝味觉糖",
            image = "x11120480",
            stage = CardStage.Base,
            ability = "释放诱惑气味，将定力不足的老鼠吸引到本行",
        ),
        CardForm(
            name = "黑加仑味觉糖",
            image = "x1112048e",
            stage = CardStage.First,
            ability = "释放气味的同时留下1行毒气",
        ),
        CardForm(
            name = "车厘子味觉糖",
            image = "x1112048f",
            stage = CardStage.Second,
            ability = "范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "150",
        cooldown = "可强化",
        category = "强力辅助类/变道控制聚怪",
        energy = "95",
        subCard = "差卡😡",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
                        7.0,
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

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "毒气每1秒对本行造成350物理伤害，共5次"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
