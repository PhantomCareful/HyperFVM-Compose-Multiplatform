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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.trackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 银河马：生肖卡（炸弹I类/轰炸型）。
 *
 * 形态：银河马 → 星渊银河马 → 创世银河马；不转召唤 1 颗陨石对本行老鼠进行海陆空全方位打击，
 * 一转攻击力提升 25% 并眩晕巨型鼠，二转子弹数 +2、溅射范围扩大至 3×5。星级曲线（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级。凭证一栏留空。分解兑换的货币是「生肖宝珠」，兑换数据全是 0。
 * 没有食神谱、图鉴与真爱结晶；附加说明记进 [notes]，眩晕记在人话解释的一转条目里。
 *
 * 售后服务：陨石对本行老鼠进行海陆空全方位轰炸（[AttackRoutes.BombardTracking]）；
 * 拐卡名单是塔利亚神使与精灵龙（[trackingSlot]，两张不限形态，只吃追踪增幅），另挂全能槽。
 * 陨石落下即炸，不会被反弹，不挂反弹槽。
 */
internal object GalaxyHorseCard : DefenseCard {

    override val id: String = "x11123000"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "银河马",
            image = "x11123000",
            stage = CardStage.Base,
            ability = "召唤1颗陨石，对本行老鼠进行海陆空全方位打击",
        ),
        CardForm(
            name = "星渊银河马",
            image = "x1112300e",
            stage = CardStage.First,
            ability = "攻击力提升25%，眩晕巨型鼠",
        ),
        CardForm(
            name = "创世银河马",
            image = "x1112300f",
            stage = CardStage.Second,
            ability = "子弹数+2，溅射范围扩大至3×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "炸弹I类/轰炸型",
        energy = "380",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「不转攻击力」「一转攻击力」两条曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        600.0, 620.0, 640.0, 660.0, 680.0, 700.0, 720.0, 740.0,
                        760.0, 780.0, 800.0, 850.0, 900.0, 950.0, 1000.0, 1050.0,
                        1100.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        750.0, 775.0, 800.0, 825.0, 850.0, 875.0, 900.0, 925.0,
                        950.0, 975.0, 1000.0, 1062.0, 1125.0, 1187.0, 1250.0, 1312.0,
                        1375.0,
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
            19.0, 18.5, 18.0, 17.5, 17.0, 16.0, 15.0, 14.0,
            11.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0f10", "x122a0f20", "x122a0f30", "x122a0f40"),
    )

    // 分解兑换：货币是「生肖宝珠」，全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11123000", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112300e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112300f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0f10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0f20", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0f30", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0f40", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611345", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612345", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621345", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622345", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623345", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/3"),
        CardTrait(title = "溅射伤害", content = "3×3/3×3/3×5范围50%"),
        CardTrait(title = "索敌范围", content = "3/3/5行"),
        CardTrait(title = "一转", content = "陨石附带眩晕效果，眩晕2秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 有目标才会攻击
        - 子弹仅落在本行，仅对本行索敌目标造成 [攻击力] 伤害，其余造成50%溅射，均击杀灰烬
        - 无法攻击非主流&幽灵鼠
        - 可被精灵龙、宴飨女神增幅
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：塔利亚神使、精灵龙都不限形态（追踪增幅）；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        trackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BombardTracking
}
