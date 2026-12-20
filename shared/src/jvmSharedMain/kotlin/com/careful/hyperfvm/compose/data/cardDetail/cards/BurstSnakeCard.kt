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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 爆裂蛇：生肖卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：爆裂蛇 → 凤梨爆裂蛇（第二次爆炸范围和伤害提升）→ 西瓜爆裂蛇（两次爆炸范围和伤害再次
 * 提升）。星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 标题与副标题都写「准备时间」。没有转职凭证。分解兑换的货币是「生肖宝珠」（本体 3 形态 +
 * 4 本技能书 + 一转 / 二转凭证 5 张）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 附加说明保存在 [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object BurstSnakeCard : DefenseCard {

    override val id: String = "x11122370"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "爆裂蛇",
            image = "x11122370",
            stage = CardStage.Base,
            ability = "准备一段时间后可以连续产生2次范围爆炸",
        ),
        CardForm(
            name = "凤梨爆裂蛇",
            image = "x1112237e",
            stage = CardStage.First,
            ability = "第二次爆炸范围和伤害提升",
        ),
        CardForm(
            name = "西瓜爆裂蛇",
            image = "x1112237f",
            stage = CardStage.Second,
            ability = "两次爆炸范围和伤害再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "300",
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
                        58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 46.0, 43.0,
                        40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
                        16.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "准备时间",
        detail = "准备时间",
        values = skillValues(
            4.0, 3.8, 3.6, 3.4, 3.2, 3.0, 2.5, 2.0,
            0.05,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265510", "x12265520", "x12265530", "x12265540"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122370", decompose = 12, exchange = 92),
            DecomposeEntry(image = "x1112237e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112237f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12265510", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12265520", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12265530", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12265540", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611247", decompose = 18, exchange = 125),
            DecomposeEntry(image = "x13612247", decompose = 18, exchange = 125),
            DecomposeEntry(image = "x13621247", decompose = 24, exchange = 160),
            DecomposeEntry(image = "x13622247", decompose = 24, exchange = 160),
            DecomposeEntry(image = "x13623247", decompose = 24, exchange = 160),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围(第1次+第2次)", content = "3×3+3×3/3×3+5×5/5×5+全屏，附带击杀灰烬"),
        CardTrait(title = "爆炸伤害(第1次+第2次)", content = "900+900/900+1000/1200+1500，附带击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 两次爆炸相差1.8秒左右
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
