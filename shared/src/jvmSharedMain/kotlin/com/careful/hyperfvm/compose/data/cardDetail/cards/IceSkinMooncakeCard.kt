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
 * 冰皮月饼：普通卡（防御类/面包类）。
 *
 * 形态：只有不转「冰皮月饼」一个形态（一转 / 二转暂未开放），图 id 是 x111400f4，
 * 与「月饼」（[MooncakeCard]）同名不同卡，数据与月饼完全一致。星级曲线（0~16 星），
 * 只有一条体力曲线（500 → 1740）；M / U 没有数据。这张卡不支持技能。没有可展示的分解兑换数据。
 * 凭证一栏原表写「无」（不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取）。
 * 没有食神谱、图鉴与真爱结晶；附加说明为空（[notes] 不写）。
 *
 * 售后服务：只负责阻挡老鼠的进攻，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 */
internal object IceSkinMooncakeCard : DefenseCard {

    override val id: String = "x111400f4"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰皮月饼",
            image = "x111400f4",
            stage = CardStage.Base,
            ability = "能暂时阻挡老鼠的进攻",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "30",
        category = "防御类/面包类",
        energy = "50",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条体力曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        500.0, 540.0, 580.0, 620.0, 680.0, 740.0, 800.0, 880.0, 960.0,
                        1040.0, 1140.0, 1240.0, 1340.0, 1440.0, 1540.0, 1640.0, 1740.0,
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

    override val notes: String = ""

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
