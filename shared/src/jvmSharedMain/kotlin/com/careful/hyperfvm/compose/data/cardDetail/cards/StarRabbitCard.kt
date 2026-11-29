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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 星星兔：生肖卡，CSV `card_data_4.csv` 的「星星兔」一行。
 *
 * 形态：星星兔 → 科技星星兔 → 宇宙星星兔。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 除本体外全是 0，
 * 说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴。
 * 真爱结晶按 `card_desc.xml` 的「星星兔结晶」补，「嵌入真爱谱中，可以加强星星兔的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：五向扇形子弹（0°、±22.5°、±45°），是海星类里唯一同时写了两张拐卡名单的卡——
 * CSV 的拐卡名单是「平射增幅卡」+「五向增幅卡」，而附加说明写了中路能过火：
 * 中路是水平直线，同时吃五向与平射；侧路只吃五向（[AttackRoutes.SeaStarFanFire]）。
 * 这张卡属于「所有五向增幅卡都能增幅」，四张五向增幅卡不限形态全部可挂（[fiveWaySlot]），
 * 平射槽与全能增幅照常挂；子弹不可反弹，不挂反弹槽。
 * 合成材料是里格神使的两张原材料卡之一。
 */
internal object StarRabbitCard : DefenseCard {

    override val id: String = "x11120820"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "星星兔",
            image = "x11120820",
            stage = CardStage.Base,
            ability = "向前方发射5个星星子弹",
        ),
        CardForm(
            name = "科技星星兔",
            image = "x1112082e",
            stage = CardStage.First,
            ability = "每路增加1发子弹",
        ),
        CardForm(
            name = "宇宙星星兔",
            image = "x1112082f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/A.扇形类",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        40.0, 48.0, 56.0, 64.0, 72.0, 80.0, 100.0, 120.0,
                        140.0, 170.0, 200.0, 230.0, 330.0, 430.0, 530.0, 630.0,
                        730.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261410", "x12261420", "x12261430", "x12261440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120820", decompose = 8, exchange = 66),
            DecomposeEntry(image = "x1112082e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112082f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12261410", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12261420", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12261430", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12261440", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611202", decompose = 12, exchange = 81),
            DecomposeEntry(image = "x13612202", decompose = 12, exchange = 81),
            DecomposeEntry(image = "x13621202", decompose = 16, exchange = 132),
            DecomposeEntry(image = "x13622202", decompose = 16, exchange = 132),
            DecomposeEntry(image = "x13623202", decompose = 16, exchange = 132),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量、方向与溅射各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/2/3"),
        CardTrait(title = "子弹方向", content = "0°、±22.5°、±45°"),
        CardTrait(title = "溅射伤害", content = "单格范围30%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「星星兔结晶」（0x14900088）补，
    // 「嵌入真爱谱中，可以加强星星兔的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "星星兔结晶",
        image = "x14900088",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 中路可过火**（就这么设定的）**
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(RiegEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        fiveWaySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFanFire
}
