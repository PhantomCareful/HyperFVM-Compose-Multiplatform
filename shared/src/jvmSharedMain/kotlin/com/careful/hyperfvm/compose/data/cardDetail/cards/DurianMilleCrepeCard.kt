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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 榴莲千层饼：普通卡（防御类/面包类）。
 *
 * 形态：只有不转「榴莲千层饼」一个形态（一转 / 二转暂未开放）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（50 → 8 秒）；M / U 没有数据。体力是固定值 1300，
 * 冷却写「可强化」；这张卡不支持技能。没有可展示的分解兑换数据。凭证一栏原表写「无」
 * （不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取）。没有食神谱、图鉴与
 * 真爱结晶。附加说明保存在 [notes]（被啃反伤与死亡灰烬爆炸等口径）。
 *
 * 售后服务：对啃咬卡片的老鼠产生伤害，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 */
internal object DurianMilleCrepeCard : DefenseCard {

    override val id: String = "x11140230"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "榴莲千层饼",
            image = "x11140230",
            stage = CardStage.Base,
            ability = "对啃咬卡片的老鼠产生伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1300",
        cooldown = "可强化",
        category = "防御类/面包类",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条冷却时间曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0, 32.0,
                        29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0, 8.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 被啃单次反伤50，最多10次
        - 死亡后对3×3范围造成900灰烬伤害
        - 可永久抵挡巨人鼠的攻击✌
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
