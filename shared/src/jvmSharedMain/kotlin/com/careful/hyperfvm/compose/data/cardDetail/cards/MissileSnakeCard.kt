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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.ThrowTrackingExclusiveGroup
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.trackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 导弹蛇：生肖卡（炸弹I类/轰炸型）。
 *
 * 形态：导弹蛇 → 舰地导弹蛇 → 洲际导弹蛇；不转向目标位置发射 1 枚可定点轰炸的柿子导弹，
 * 一转攻击力提升并眩晕巨型鼠，二转子弹数量 +2。星级曲线（0~16 星），只有「攻击间隔」一条
 * 曲线；攻击力 900/1200/1200 写在转职信息里、不随星级成长，为让售后服务能给出各形态的
 * 增幅攻击力，照补三行 17 星恒定攻击力行（0~16 星，M / U 没有数据）。技能 Lv0~Lv8 共 9 级。
 * 凭证一栏留空。分解兑换的货币是「生肖宝珠」。没有食神谱、图鉴与真爱结晶；附加说明记进
 * [notes]，眩晕记在人话解释的一转条目里。
 *
 * 售后服务：柿子导弹定点轰炸目标位置（[AttackRoutes.BombardThrowTracking]）；拐卡名单是
 * 投掷增幅卡、塔利亚神使、精灵龙（后两张共用追踪槽），游戏内多个增幅卡同时在场时只取
 * 倍率最高的一张，因此投掷槽与追踪槽标同一互斥组（[ThrowTrackingExclusiveGroup]，
 * 小标题「投掷增幅&追踪增幅」），另挂全能槽。导弹落下即炸，不会被反弹，不挂反弹槽。
 */
internal object MissileSnakeCard : DefenseCard {

    override val id: String = "x11122410"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "导弹蛇",
            image = "x11122410",
            stage = CardStage.Base,
            ability = "向目标位置发射1枚可以定点轰炸的柿子导弹",
        ),
        CardForm(
            name = "舰地导弹蛇",
            image = "x1112241e",
            stage = CardStage.First,
            ability = "攻击力提升，眩晕巨型鼠",
        ),
        CardForm(
            name = "洲际导弹蛇",
            image = "x1112241f",
            stage = CardStage.Second,
            ability = "子弹数量+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "炸弹I类/轰炸型",
        energy = "400",
        subCard = "好卡😀",
    )

    // 星级：0~16 星。
    // 攻击力不随星级成长（900/1200/1200 来自转职信息），补恒定值让增幅攻击力能分形态展示。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击间隔",
            kind = StatKind.AttackInterval,
            rows = listOf(
                StatRow(
                    label = "攻击间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        34.0, 33.0, 32.0, 31.0, 29.0, 27.0, 25.0, 23.0,
                        21.0, 19.0, 17.0, 14.0, 12.0, 9.0, 7.0, 4.0,
                        2.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "攻击力(不转、一转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0,
                        900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0,
                        900.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0,
                        1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0,
                        1200.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0,
                        1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0, 1200.0,
                        1200.0,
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
            35.0, 32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265910", "x12265920", "x12265930", "x12265940"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122410", decompose = 12, exchange = 132),
            DecomposeEntry(image = "x1112241e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112241f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12265910", decompose = 6, exchange = 41),
            DecomposeEntry(image = "x12265920", decompose = 10, exchange = 62),
            DecomposeEntry(image = "x12265930", decompose = 18, exchange = 104),
            DecomposeEntry(image = "x12265940", decompose = 32, exchange = 188),
            DecomposeEntry(image = "x13611252", decompose = 18, exchange = 165),
            DecomposeEntry(image = "x13612252", decompose = 18, exchange = 165),
            DecomposeEntry(image = "x13621252", decompose = 24, exchange = 210),
            DecomposeEntry(image = "x13622252", decompose = 24, exchange = 210),
            DecomposeEntry(image = "x13623252", decompose = 24, exchange = 210),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/3"),
        CardTrait(title = "攻击范围", content = "3×3"),
        CardTrait(title = "攻击力", content = "900/1200/1200"),
        CardTrait(title = "一转", content = "眩晕1.5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 定频率固定攻击卡片所在行左数第八格，子弹爆炸范围3×3
        - 可被投掷增幅卡&宴飨女神&精灵龙加成，取最大值
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：投掷增幅卡、塔利亚神使、精灵龙；投掷槽与追踪槽标同一互斥组
    // （ThrowTrackingExclusiveGroup），游戏内多个增幅卡同时在场时只取倍率最高的一张；
    // 再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        throwSlot(ThrowTrackingExclusiveGroup),
        trackingSlot(ThrowTrackingExclusiveGroup),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BombardThrowTracking
}
