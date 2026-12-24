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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 猫猫箱：普通卡（强力辅助类/变道控制聚怪）。
 *
 * 形态：猫猫箱（它吓到的老鼠会改变行进路线，并且扔掉装备）；一转 / 二转暂未开放，只记不转形态。
 * 星级曲线（0~16 星），只有一条「体力」曲线（[StatKind.Health]）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，提升的是「冷却时间」（30 → 12 秒，技能书 x12220a10..x12220a40）。
 * 这张卡没有分解兑换数据与转职变化；凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证
 * 不能通过威望商店获取；没有食神谱、图鉴与真爱结晶；[traits] 留空，附加说明（攻击力50）
 * 保存在 [notes]。
 *
 * 售后服务：卡片类型是攻击型，但没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object CatChestCard : DefenseCard {

    override val id: String = "x111901f0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "猫猫箱",
            image = "x111901f0",
            stage = CardStage.Base,
            ability = "它吓到的老鼠会改变行进路线，并且扔掉装备",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "强力辅助类/变道控制聚怪",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「体力」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 70.0, 90.0, 110.0, 130.0, 150.0, 170.0, 200.0,
                        230.0, 260.0, 300.0, 340.0, 380.0, 420.0, 460.0, 500.0,
                        540.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；提升的是冷却时间。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 18.0, 15.0,
            12.0,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 8000),
        costImages = listOf("x12220a10", "x12220a20", "x12220a30", "x12220a40"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保存在小贴士。
    override val notes: String = """
        ## 附加说明
        - 攻击力50
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
