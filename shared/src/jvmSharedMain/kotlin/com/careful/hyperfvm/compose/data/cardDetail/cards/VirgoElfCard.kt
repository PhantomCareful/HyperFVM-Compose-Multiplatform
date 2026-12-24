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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 处女座精灵：星座卡（防御类/护罩类/A.反伤护罩）。
 *
 * 形态：处女座精灵（保护被它罩住的卡片，对啃它的老鼠造成一定伤害，体力更高！）→
 * 处女座战将（爆破伤害增加30%）→ 处女座星宿（爆破范围增加到5×5）。星级曲线（0~16 星）有
 * 「体力」与「反伤(不转、一转)」两块，反伤块的两条曲线只作展示（[StatKind.Other]），不参与
 * 任何增幅计算；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」
 * （30 → 12），技能书 x12242d10..x12242d40。没有转职凭证；分解兑换的货币是「星座碎片」
 * （12 行，分解与兑换列全是 0 照录）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不做攻击力计算，也不挂拐卡槽位。
 */
internal object VirgoElfCard : DefenseCard {

    override val id: String = "x11240014"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "处女座精灵",
            image = "x11240014",
            stage = CardStage.Base,
            ability = "保护被它罩住的卡片，对啃它的老鼠造成一定伤害，体力更高！",
        ),
        CardForm(
            name = "处女座战将",
            image = "x1124002e",
            stage = CardStage.First,
            ability = "爆破伤害增加30%",
        ),
        CardForm(
            name = "处女座星宿",
            image = "x1124002f",
            stage = CardStage.Second,
            ability = "爆破范围增加到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/护罩类/A.反伤护罩",
        energy = "175/200/250",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，体力与反伤两块曲线；反伤归入 Other 只作展示；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        800.0, 850.0, 900.0, 950.0, 1000.0, 1100.0, 1200.0, 1300.0, 1400.0,
                        1550.0, 1700.0, 1850.0, 2000.0, 2200.0, 2400.0, 2600.0, 2800.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "反伤(不转、一转)",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "不转反伤",
                    kind = StatKind.Other,
                    values = stars(
                        800.0, 850.0, 900.0, 950.0, 1000.0, 1100.0, 1200.0, 1300.0, 1400.0,
                        1550.0, 1700.0, 1850.0, 2000.0, 2200.0, 2400.0, 2600.0, 2800.0,
                    ),
                ),
                StatRow(
                    label = "一转反伤",
                    kind = StatKind.Other,
                    values = stars(
                        1040.0, 1105.0, 1170.0, 1235.0, 1300.0, 1430.0, 1560.0, 1690.0,
                        1820.0, 2015.0, 2210.0, 2405.0, 2600.0, 2860.0, 3120.0, 3380.0,
                        3640.0,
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
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 18.0, 15.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242d10", "x12242d20", "x12242d30", "x12242d40"),
    )

    // 分解兑换：货币是「星座碎片」（数量全是 0）。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11240014", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1124002e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1124002f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242d10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242d20", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242d30", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242d40", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611064", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612064", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621064", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622064", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623064", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（星座卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆破", content = "3×3/3×3/5×5范围100%/130%/130%伤害反伤，可铲触"),
        CardTrait(title = null, content = "转职体力不变"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 反伤：反弹所受到的伤害数值并扣除对应体力，可超越自身体力值
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
