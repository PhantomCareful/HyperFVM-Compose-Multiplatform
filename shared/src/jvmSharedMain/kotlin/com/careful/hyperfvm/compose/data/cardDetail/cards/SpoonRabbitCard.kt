package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 勺勺兔：生肖卡，CSV `card_data_4.csv` 的「勺勺兔」一行。
 *
 * 形态：勺勺兔 → 增强勺勺兔 → 盖世勺勺兔。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，说明这张卡目前不可兑换。
 * 食神谱「锤子肉片」记在 [cookeries]；溅射收进 [attributes]，附加说明照抄进 [notes]。
 *
 * 售后服务：向前方三行分别投掷一枚胡萝卜炮弹（[AttackRoutes.ThreeLaneThrow]），
 * 投掷物是抛物线，吃的是投掷增幅而不是平射；投掷物不会被反弹，所以不挂反弹槽。
 */
internal object SpoonRabbitCard : DefenseCard {

    override val id: String = "x11122050"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "勺勺兔",
            image = "x11122050",
            stage = CardStage.Base,
            ability = "一口气向前方3行分别投掷1个胡萝卜炮弹",
        ),
        CardForm(
            name = "增强勺勺兔",
            image = "x1112205e",
            stage = CardStage.First,
            ability = "中路增加1发炮弹",
        ),
        CardForm(
            name = "盖世勺勺兔",
            image = "x1112205f",
            stage = CardStage.Second,
            ability = "2行侧路各增加1发炮弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/多线投手/A.三线投手",
        energy = "300",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        30.0, 36.0, 42.0, 48.0, 60.0, 72.0, 84.0, 102.0,
                        120.0, 138.0, 168.0, 216.0, 276.0, 342.0, 414.0, 492.0,
                        576.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.2, 2.15, 2.1, 2.05, 2.0, 1.95, 1.9, 1.85,
            1.75,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262810", "x12262820", "x12262830", "x12262840"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122050", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112205e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112205f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12262810", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262820", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262830", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262840", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611216", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612216", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621216", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622216", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623216", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/6"),
        CardTrait(title = "溅射伤害", content = "3×3范围35%"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "锤子肉片", effect = "攻击力提升10%", image = "card_data_cookery_3_24"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「勺勺兔结晶」（0x14900092）补，
    // 「嵌入真爱谱中，可以加强勺勺兔的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "勺勺兔结晶",
        image = "x14900092",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "溅射", content = "溅射受投掷增幅类卡加成"),
    )

    override val notes: String = """
        ## 附加说明
        - 子弹移速为雷神的1.33倍
        - 投掷增幅类卡可增强本行的子弹和邻行溅射到本行的溅射伤害
        - 没有砸中老鼠的子弹也会爆炸
        - 老鼠可同时吃多路溅射
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLaneThrow
}
