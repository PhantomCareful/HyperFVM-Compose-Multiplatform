package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 赖皮蛇：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类），
 * CSV `card_data_4.csv` 的「赖皮蛇」一行。
 *
 * 形态：赖皮蛇 → 宝石赖皮蛇 → 大王赖皮蛇。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；本体 / 技能书 / 凭证都有数值。
 * 食神谱「印度飞饼」记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「赖皮蛇结晶」（0x14900125）补，
 * 「嵌入真爱谱中，可以加强赖皮蛇的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：海胆子弹沿固定轨迹飞行（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，挂固定轨迹槽（[fixedPathSlot]，
 * 音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）；
 * 子弹不可过火、不可反弹，不挂反弹槽。
 */
internal object LaiPiSnakeCard : DefenseCard {

    override val id: String = "x11122400"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "赖皮蛇",
            image = "x11122400",
            stage = CardStage.Base,
            ability = "召唤一个延固定轨迹飞行的海胆子弹，伤害沿途的海陆空老鼠",
        ),
        CardForm(
            name = "宝石赖皮蛇",
            image = "x1112240e",
            stage = CardStage.First,
            ability = "子弹数量+1",
        ),
        CardForm(
            name = "大王赖皮蛇",
            image = "x1112240f",
            stage = CardStage.Second,
            ability = "子弹数量+1，附加泡沫效果",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        energy = "365",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条攻击力曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        70.0, 90.0, 110.0, 130.0, 160.0, 190.0, 220.0, 270.0,
                        320.0, 370.0, 420.0, 480.0, 540.0, 620.0, 700.0, 980.0,
                        1280.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // 技能书图取分解兑换表里的 decompose_image_id_skill_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.5, 3.4, 3.3, 3.2, 3.1, 3.0, 2.8, 2.6,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265810", "x12265820", "x12265830", "x12265840"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122400", decompose = 12, exchange = 102),
            DecomposeEntry(image = "x1112240e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112240f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12265810", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12265820", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12265830", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12265840", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611251", decompose = 18, exchange = 135),
            DecomposeEntry(image = "x13612251", decompose = 18, exchange = 135),
            DecomposeEntry(image = "x13621251", decompose = 24, exchange = 180),
            DecomposeEntry(image = "x13622251", decompose = 24, exchange = 180),
            DecomposeEntry(image = "x13623251", decompose = 24, exchange = 180),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与二转击杀泡沫各一条；
    // 穿透取自 additional_info 的 🪡穿透 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/2/3"),
        CardTrait(title = "二转", content = "击杀附带泡沫效果（类似灰烬）"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "印度飞饼", effect = "攻击力提升30%", image = "card_data_cookery_3_42"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「赖皮蛇结晶」（0x14900125）补，
    // 「嵌入真爱谱中，可以加强赖皮蛇的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "赖皮蛇结晶",
        image = "x14900125",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 子弹方向
        - 子弹从卡片所在格出发依次经过（9，7）和（9，1）格后返回卡片所在格，攻击沿途陆、空鼠军
        ## 附加说明
        - 无论有无鼠军都会定间隔一直攻击
        - 无法攻击未显形的幽灵鼠、非主流鼠
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡鲁班神使的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(LubanEnvoyCard)

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
