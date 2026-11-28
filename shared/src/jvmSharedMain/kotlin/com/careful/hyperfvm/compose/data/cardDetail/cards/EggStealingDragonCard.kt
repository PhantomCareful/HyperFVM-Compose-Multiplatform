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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 窃蛋龙：生肖卡，CSV `card_data_4.csv` 的「窃蛋龙」一行。
 *
 * 形态：窃蛋龙 → 蓝角窃蛋龙 → 钢爪窃蛋龙。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），没有 `star_M` / `star_U`。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 非 0，说明这张卡可以在商店兑换。
 * 食神谱「锤子肉片」记在 [cookeries]；溅射收进 [attributes]，附加说明照抄进 [notes]。
 *
 * 售后服务：向前方三行分别投掷一枚带溅射的龙蛋（[AttackRoutes.ThreeLaneThrow]），
 * 投掷物是抛物线，吃的是投掷增幅而不是平射；投掷物不会被反弹，所以不挂反弹槽。
 * 这张卡是和「花椒蜥蜴投手」一起合成金卡「尤弥尔神使」的原材料，相关卡片里能跳过去。
 */
internal object EggStealingDragonCard : DefenseCard {

    override val id: String = "x11122120"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "窃蛋龙",
            image = "x11122120",
            stage = CardStage.Base,
            ability = "向前方3行投掷带有溅射效果的龙蛋",
        ),
        CardForm(
            name = "蓝角窃蛋龙",
            image = "x1112212e",
            stage = CardStage.First,
            ability = "中路增加1发炮弹",
        ),
        CardForm(
            name = "钢爪窃蛋龙",
            image = "x1112212f",
            stage = CardStage.Second,
            ability = "2行侧路各增加1发炮弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/多线投手/A.三线投手",
        energy = "350",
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
                        50.0, 60.0, 70.0, 80.0, 100.0, 120.0, 140.0, 170.0,
                        200.0, 230.0, 260.0, 290.0, 350.0, 410.0, 510.0, 610.0,
                        720.0,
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
        costImages = listOf("x12263510", "x12263520", "x12263530", "x12263540"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122120", decompose = 8, exchange = 81),
            DecomposeEntry(image = "x1112212e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112212f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12263510", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12263520", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12263530", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12263540", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611225", decompose = 12, exchange = 117),
            DecomposeEntry(image = "x13612225", decompose = 12, exchange = 117),
            DecomposeEntry(image = "x13621225", decompose = 16, exchange = 156),
            DecomposeEntry(image = "x13622225", decompose = 16, exchange = 156),
            DecomposeEntry(image = "x13623225", decompose = 16, exchange = 156),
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

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「窃蛋龙结晶」（0x14900099）补，
    // 「嵌入真爱谱中，可以加强窃蛋龙的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "窃蛋龙结晶",
        image = "x14900099",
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

    // 相关卡片：这张卡是金卡「尤弥尔神使」的原材料之一（另一张花椒蜥蜴投手还没建详情页）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(YmirEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLaneThrow
}
