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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 美味计时器：普通卡（强力辅助类/冷却&复制&变星/A.冷却类）。
 *
 * 形态：美味计时器 → 佳肴计时器（冷却时间缩短至原来的 50%）→ 珍馐计时器（缩减范围扩大到 3 格）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「持续时间」。没有转职凭证（卡片数据为「无」），
 * 没有分解兑换数据。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 「作用卡片名单」与「附加说明」保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡柯罗诺斯神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object GourmetTimerCard : DefenseCard {

    override val id: String = "x11390800"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "美味计时器",
            image = "x11390800",
            stage = CardStage.Base,
            ability = "种卡之后一段时间内，持续给本格内的美食缩短冷却时间",
        ),
        CardForm(
            name = "佳肴计时器",
            image = "x1139080e",
            stage = CardStage.First,
            ability = "冷却时间缩短至原来的50%",
        ),
        CardForm(
            name = "珍馐计时器",
            image = "x1139080f",
            stage = CardStage.Second,
            ability = "缩减范围扩大到3格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/A.冷却类",
        energy = "275",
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
                        62.0, 61.0, 60.0, 59.0, 57.0, 55.0, 53.0, 51.0,
                        48.0, 45.0, 43.0, 40.0, 37.0, 34.0, 31.0, 28.0,
                        25.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            8.5, 9.0, 9.5, 10.0, 10.5, 11.0, 11.5, 12.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266210", "x12266220", "x12266230", "x12266240"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "1×1/1×1/3×1"),
        CardTrait(title = "冷却缩减", content = "30%/50%/50%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 作用卡片名单
        - 使范围内正在冷却的 **生产类、攻击类、护罩类、增幅类、炸弹类、水盘承载类** 卡片的冷却时间减少 [总冷却×缩减百分比] 秒
        - 额外冷却：三转海洋女神、三转星轨神、皇族负离子面包

        ## 附加说明
        - 放下后1.5秒第一次冷却，之后每6.5秒冷却1次（故0技能冷却2次，8技能冷却3次）
    """.trimIndent()

    // 相关卡片：本卡是合成金卡柯罗诺斯神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ChronosEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
