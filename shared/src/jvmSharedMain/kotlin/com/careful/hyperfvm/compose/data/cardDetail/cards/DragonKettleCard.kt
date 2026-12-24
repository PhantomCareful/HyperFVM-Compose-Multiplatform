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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 转龙壶：生肖卡（强力辅助类/冷却&复制&变星/A.冷却类）。
 *
 * 形态：转龙壶 → 充能转龙壶（缩短时间能力提升）→ 巨星转龙壶（能力影响范围提升）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 这张卡不支持技能，没有转职凭证；分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书
 * 占位图 `card_data_x` + 一转 / 二转凭证 5 张，兑换数值保持原值）。没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，附加说明的「作用卡片名单」留在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡柯罗诺斯神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object DragonKettleCard : DefenseCard {

    override val id: String = "x11390700"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "转龙壶",
            image = "x11390700",
            stage = CardStage.Base,
            ability = "缩减范围内美食的冷却时间",
        ),
        CardForm(
            name = "充能转龙壶",
            image = "x1139070e",
            stage = CardStage.First,
            ability = "缩短时间能力提升",
        ),
        CardForm(
            name = "巨星转龙壶",
            image = "x1139070f",
            stage = CardStage.Second,
            ability = "能力影响范围提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/A.冷却类",
        energy = "200",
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
                        60.0, 59.0, 58.0, 57.0, 55.0, 53.0, 51.0, 48.0,
                        45.0, 42.0, 39.0, 36.0, 33.0, 30.0, 27.0, 24.0,
                        21.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，兑换列有数值。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11390700", decompose = 8, exchange = 78),
            DecomposeEntry(image = "x1139070e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1139070f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611220", decompose = 12, exchange = 117),
            DecomposeEntry(image = "x13612220", decompose = 12, exchange = 117),
            DecomposeEntry(image = "x13621220", decompose = 16, exchange = 156),
            DecomposeEntry(image = "x13622220", decompose = 16, exchange = 156),
            DecomposeEntry(image = "x13623220", decompose = 16, exchange = 156),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.5秒"),
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "冷却缩减", content = "30%/50%/50%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 作用卡片名单
        - 使范围内正在冷却的 **生产类、攻击类、护罩类、增幅类、炸弹类、水盘承载类** 卡片的冷却时间减少 [总冷却×缩减百分比] 秒
        - 额外冷却：泡椒春笋
    """.trimIndent()

    // 相关卡片：本卡是合成金卡柯罗诺斯神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ChronosEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
