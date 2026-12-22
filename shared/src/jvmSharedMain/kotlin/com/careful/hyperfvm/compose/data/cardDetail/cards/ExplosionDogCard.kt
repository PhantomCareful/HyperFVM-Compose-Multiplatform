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
 * 爆炸汪：生肖卡（炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标））。
 *
 * 形态：爆炸汪 → 时尚爆炸汪（爆炸范围再延长 1 格）→ 魔幻爆炸汪（产生火苗翻倍）。
 * 星级曲线（0~16 星），只有一条「火苗单值」曲线（[StatKind.FireValue]）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」。没有转职凭证。分解兑换的货币是
 * 「生肖宝珠」（本体 3 形态 + 4 本技能书 + 一转 / 二转凭证 5 张；兑换列全 0，照录）。
 * 没有食神谱、图鉴与真爱结晶；转职变化与附加说明的「中心双倍伤害」都并入 [traits]，
 * [notes] 留空。
 *
 * 售后服务：火苗单值星级表只作展示，不参与增幅计算；没有攻击力星级表，不挂拐卡槽位、
 * 不做攻击力计算。
 */
internal object ExplosionDogCard : DefenseCard {

    override val id: String = "x11120234"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "爆炸汪",
            image = "x11120234",
            stage = CardStage.Base,
            ability = "炸掉十字范围内的老鼠并将老鼠变成火苗",
        ),
        CardForm(
            name = "时尚爆炸汪",
            image = "x1112023e",
            stage = CardStage.First,
            ability = "爆炸范围再延长1格",
        ),
        CardForm(
            name = "魔幻爆炸汪",
            image = "x1112023f",
            stage = CardStage.Second,
            ability = "产生火苗翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "技能可提升",
        category = "炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标）",
        energy = "10",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「火苗单值」曲线（16 星 43 之后直接到 45，按原表照录）；
    // M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "火苗单值",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "火苗单值",
                    kind = StatKind.FireValue,
                    values = stars(
                        28.0, 29.0, 30.0, 31.0, 32.0, 33.0, 34.0, 35.0,
                        36.0, 37.0, 38.0, 39.0, 40.0, 41.0, 42.0, 43.0,
                        45.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 29.0, 28.0, 27.0, 25.0, 23.0, 20.0, 17.0,
            13.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243710", "x12243720", "x12243730", "x12243740"),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列（get_*）全 0，照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120234", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1112023e", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112023f", decompose = 14, exchange = 0),
            DecomposeEntry(image = "x12243710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12243720", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12243730", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12243740", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611111", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612111", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621111", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622111", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623111", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化与附加说明的「中心双倍伤害」都并入人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "3×3/3×3/5×5十字**（中心双倍伤害）**"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
