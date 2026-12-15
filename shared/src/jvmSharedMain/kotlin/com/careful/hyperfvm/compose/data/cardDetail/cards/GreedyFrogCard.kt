package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 贪食蛙：普通卡（杂项类/吞噬类），CSV `card_data_1.csv` 的「贪食蛙」一行。
 *
 * 形态：只有不转形态「贪食蛙」；CSV 的一转、二转写的是「暂未开放」，只记不转形态。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「消化时间」曲线
 * （15 星写 5 秒，照 CSV 原文抄录）。
 * CSV 的 `skill` 写「该防御卡不支持技能」，技能表留空；
 * `transfer_certificate_info` 与 `transfer_change` 都是「无」，凭证与人话解释两栏留空。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据；
 * 没有食神谱、图鉴与真爱结晶。
 * 吞噬类没有拐卡数据：不挂拐卡槽位，也不做攻击力计算。
 */
internal object GreedyFrogCard : DefenseCard {

    override val id: String = "x111300f1"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "贪食蛙",
            image = "x111300f1",
            stage = CardStage.Base,
            ability = "吞咬前方最近的1只老鼠，并在死亡后产生单格爆炸伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/吞噬类",
        energy = "155",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「消化时间」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "消化时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "消化时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 24.0, 23.0,
                        22.0, 20.0, 18.0, 14.0, 10.0, 6.0, 4.0, 5.0,
                        2.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    /** CSV 的 `skill` 写「该防御卡不支持技能」，技能表留空。 */
    override val skill: CardSkill = CardSkill.Unsupported

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    /** CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。 */
    override val certificates: List<TransferCertificate> = emptyList()

    /** CSV 的 `transfer_change` 是「无」，没有人话解释。 */
    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 对老鼠固定造成1170伤害，死亡造成单格900灰烬伤害
        - 在开局至其 **消化时间** 秒后才会发起攻击
        - 无论有没有咬到老鼠都会进入消化状态
        - 对巨型鼠和部分BOSS固定造成200伤害
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
