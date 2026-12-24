package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 彩虹蛇：生肖卡（防御类/护罩类/C.攻击护罩）。
 *
 * 形态：彩虹蛇（保护被罩卡片，同时又可以发射1枚巧克力糖豆子弹攻击前方老鼠）→
 * 溏心彩虹蛇（啃咬死亡产生3×3范围爆炸）→ 缤纷彩虹蛇（子弹数量+2，爆炸范围5×5）。
 * 星级曲线（0~16 星）有「体力」（850 → 3000）与「攻击力」（50 → 780）两条曲线，按原表顺序
 * 拆成两个 Block 各占一列；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写
 * 「攻击间隔」（2 → 1.5），技能书 x12266010..x12266040。没有转职凭证（生肖卡）；分解兑换的
 * 货币是「生肖宝珠」（12 行全 0 照录）。食神谱「椰子西米露」体力提升 10%、冷却时间减少 5 秒，
 * 记在 [cookeries]；没有图鉴与真爱结晶。转职变化拆进 [traits]，定身与附加说明保存在 [notes]。
 *
 * 售后服务：拐卡名单原表写「无」，后期实测只吃战旗马的全能增幅——平射增幅与反弹增伤
 * 都不生效；子弹仍往正前方一条直线飞（[AttackRoutes.StraightLineNoAmplifier]，吃不到
 * 任何名单类 / 子弹类增幅、不可被反弹），只挂全能槽（[universalSlot]）。
 */
internal object RainbowSnakeCard : DefenseCard {

    override val id: String = "x11240040"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "彩虹蛇",
            image = "x11240040",
            stage = CardStage.Base,
            ability = "保护被罩卡片，同时又可以发射1枚巧克力糖豆子弹攻击前方老鼠",
        ),
        CardForm(
            name = "溏心彩虹蛇",
            image = "x1124004e",
            stage = CardStage.First,
            ability = "啃咬死亡产生3×3范围爆炸",
        ),
        CardForm(
            name = "缤纷彩虹蛇",
            image = "x1124004f",
            stage = CardStage.Second,
            ability = "子弹数量+2，爆炸范围5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "15",
        category = "防御类/护罩类/C.攻击护罩",
        energy = "205",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「体力」与「攻击力」各一条曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        850.0, 900.0, 950.0, 1000.0, 1100.0, 1200.0, 1300.0, 1400.0, 1550.0,
                        1700.0, 1850.0, 2000.0, 2200.0, 2400.0, 2600.0, 2800.0, 3000.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 160.0, 180.0,
                        200.0, 260.0, 320.0, 400.0, 480.0, 580.0, 680.0, 780.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.0, 1.95, 1.9, 1.85, 1.8, 1.75, 1.7, 1.6,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266010", "x12266020", "x12266030", "x12266040"),
    )

    // 分解兑换：货币是「生肖宝珠」；12 行全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11240040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1124004e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1124004f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611253", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612253", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621253", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622253", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623253", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸", content = "死亡产生 无/3×3/5×5范围 900灰烬爆炸，不可铲触"),
        CardTrait(title = "子弹数量", content = "1/1/3"),
        CardTrait(title = "定身", content = "子弹附带定身效果，10%概率定身2秒"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "椰子西米露", effect = "体力提升10%、冷却时间减少5秒", image = "card_data_cookery_3_26"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 单体100%伤害反伤
        - 反伤：反弹所受到的伤害数值并扣除对应体力，可超越自身体力值
    """.trimIndent()

    // 拐卡名单是「无」：平射增幅与反弹增伤实测都不生效，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    // 子弹正前方单向直线飞，只吃全能增幅、不可被反弹。
    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLineNoAmplifier
}
