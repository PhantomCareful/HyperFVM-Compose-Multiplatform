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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 老虎蟹面包：普通卡（防御类/面包类）。
 *
 * 形态：老虎蟹面包（可直接在海底生存）→ 帝王蟹面包（可在陆地使用）→ 二转暂未开放，
 * 只记两个形态。星级曲线（0~16 星），只有一条体力曲线（1200 → 3420）；M / U 没有数据。
 * 这张卡不支持技能。转职凭证：一转凭证 750 / 1500（x13611116 层 20、x13612116 层 25）。
 * 没有可展示的分解兑换数据；没有食神谱、图鉴与真爱结晶。附加说明为空（[notes] 不写）。
 * 「一转后可在陆地上使用」与「卡片可直接在海底生存（无需气泡）」记进 [traits]。
 *
 * 售后服务：只负责阻挡老鼠的进攻并抵挡剑鱼鼠冲刺，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 */
internal object TigerCrabBreadCard : DefenseCard {

    override val id: String = "x11140034"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "老虎蟹面包",
            image = "x11140034",
            stage = CardStage.Base,
            ability = "阻挡老鼠进攻，还可抵挡剑鱼鼠冲刺。可以直接在海底生存",
        ),
        CardForm(
            name = "帝王蟹面包",
            image = "x1114003e",
            stage = CardStage.First,
            ability = "可在陆地使用",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "28",
        category = "防御类/面包类",
        energy = "155",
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
                        1200.0, 1250.0, 1300.0, 1350.0, 1430.0, 1510.0, 1690.0, 1800.0, 1910.0,
                        2020.0, 2120.0, 2420.0, 2620.0, 2820.0, 3020.0, 3220.0, 3420.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "750",
            totalPrice = "1500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611116", layer = "20"),
                TransferCertificatePiece(image = "x13612116", layer = "25"),
            ),
        ),
    )

    // 人话解释：「一转后，可上陆地」与「无需气泡」两条拆出来写。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "可上陆地"),
        CardTrait(title = "无需气泡", content = "卡片可直接在海底生存"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
