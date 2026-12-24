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
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 碎冰喵：生肖卡（强力辅助类/清除场地事件/D.去冰（将范围内冰块还原成卡片））。
 *
 * 形态：碎冰喵（放置后瞬间爆炸，并且将周围3×3范围的冰块炸碎）→ 闹钟碎冰喵（一转，
 * 破冰附加伤害效果）→ 发条碎冰喵（二转，范围提升至5×5）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，
 * 没有转职凭证；分解兑换用生肖卡模板，货币是「生肖宝珠」（本体 2/6/15、一转凭证分解 2、
 * 二转凭证分解 3，4 本技能书是占位图 `card_data_x`，兑换列全 0 照录）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明与吐槽保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object IceCrushCatCard : DefenseCard {

    override val id: String = "x11120250"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "碎冰喵",
            image = "x11120250",
            stage = CardStage.Base,
            ability = "放置后瞬间爆炸，并且将周围3×3范围的冰块炸碎",
        ),
        CardForm(
            name = "闹钟碎冰喵",
            image = "x1112025e",
            stage = CardStage.First,
            ability = "破冰附加伤害效果",
        ),
        CardForm(
            name = "发条碎冰喵",
            image = "x1112025f",
            stage = CardStage.Second,
            ability = "范围提升至5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/D.去冰（将范围内冰块还原成卡片）",
        energy = "75",
        subCard = "差卡😡",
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

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，兑换列全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120250", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112025e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112025f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611152", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612152", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621152", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622152", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623152", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "伤害效果", content = "无/3×3/5×5范围300物理伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明与吐槽保存在小贴士。
    override val notes: String = """
        ## 附加说明
        - 可以解除美杜莎鼠技能变成的雕像
        ## 吐槽
        - 咱就是说这俩卡为什么不能设计成类似 **咖啡粉** 的悬浮类卡呢
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
