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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 鲁班神使：金卡（直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类），
 * CSV `card_data_3.csv` 的「鲁班神使」一行。
 *
 * 形态：鲁班神使 → 鲁班圣神（三转）→ 工匠神·鲁班（四转）→ 至尊工匠神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），
 * 「不转」「三转」「终转」三条攻击力行分别对应不转、三转与终转形态（四转没有单独的曲线）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * 食神谱「印度飞饼」记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「工匠神结晶」（0x14900140）补，
 * 「嵌入真爱谱中，可以加强工匠神鲁班的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：河豚子弹与竖向子弹都沿固定轨迹飞行（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，挂固定轨迹槽（[fixedPathSlot]，
 * 音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）；
 * 子弹不可过火、不可反弹，不挂反弹槽。
 * 合成材料是赖皮蛇与迷你披萨炉（CSV 的 `name_1_1` / `name_1_2` 依次为大王赖皮蛇 / 拉丝披萨炉）。
 */
internal object LubanEnvoyCard : DefenseCard {

    override val id: String = "x1112270a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "鲁班神使",
            image = "x1112270a",
            stage = CardStage.Base,
            ability = "使用精巧的炮筒发射4发沿着固定轨迹飞行的河豚子弹",
        ),
        CardForm(
            name = "鲁班圣神",
            image = "x1112270b",
            stage = CardStage.Third,
            ability = "子弹威力提升，攻击几率附加河豚毒素",
        ),
        CardForm(
            name = "工匠神·鲁班",
            image = "x1112270c",
            stage = CardStage.Fourth,
            ability = "正反方向各增加1发子弹",
        ),
        CardForm(
            name = "至尊工匠神",
            image = "x1112270d",
            stage = CardStage.Final,
            ability = "后排增加两条交互的固定轨迹，子弹威力再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        energy = "385",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转、终转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        110.0, 140.0, 170.0, 200.0, 250.0, 300.0, 350.0, 400.0,
                        450.0, 550.0, 700.0, 900.0, 1100.0, 1500.0, 1900.0, 2300.0,
                        2880.0, 3720.0, 4830.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        148.0, 189.0, 229.0, 270.0, 337.0, 405.0, 472.0, 540.0,
                        607.0, 742.0, 945.0, 1215.0, 1485.0, 2025.0, 2565.0, 3105.0,
                        3888.0, 5022.0, 6520.0,
                    ),
                ),
                StatRow(
                    label = "终转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        187.0, 238.0, 289.0, 340.0, 425.0, 510.0, 595.0, 680.0,
                        765.0, 935.0, 1190.0, 1530.0, 1870.0, 2550.0, 3230.0, 3910.0,
                        4896.0, 6324.0, 8211.0,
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
            3.5, 3.4, 3.3, 3.2, 3.1, 3.0, 2.8, 2.6,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12283210", "x12283220", "x12283230", "x12283240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112270a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112270b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112270c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112270d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12283210", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12283220", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12283230", decompose = 0, exchange = 84),
            DecomposeEntry(image = "x12283240", decompose = 0, exchange = 168),
            DecomposeEntry(image = "x13611307", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612307", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13613307", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621307", decompose = 0, exchange = 88),
            DecomposeEntry(image = "x13622307", decompose = 0, exchange = 88),
            DecomposeEntry(image = "x13623307", decompose = 0, exchange = 88),
            DecomposeEntry(image = "x13631307", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632307", decompose = 28, exchange = 116),
            DecomposeEntry(image = "x13633307", decompose = 28, exchange = 116),
            // 进化凭证：`decompose_compose` / `get_compose`；图是「工匠神鲁班进化凭证」x12101c00。
            DecomposeEntry(image = "x12101c00", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，单方向子弹数量、三转定身与终转竖向子弹各一条；
    // 三转定身在 additional_info 的 🎯定身 小节里重复出现，只记一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "单方向子弹数量", content = "2/2/3/3"),
        CardTrait(title = "三转", content = "子弹附带定身效果，20%概率定身1.5秒"),
        CardTrait(title = "终转", content = "在1、2列各增加2发竖向子弹️⬇️⬆️"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "印度飞饼", effect = "攻击力提升35%", image = "card_data_cookery_3_42"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「工匠神结晶」（0x14900140）补，
    // 「嵌入真爱谱中，可以加强工匠神鲁班的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "工匠神结晶",
        image = "x14900140",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 子弹方向
        - 方向①：子弹从卡片所在格出发依次经过（9，1）格和（9，4）格后返回卡片所在格，攻击沿途陆、空鼠军
        - 方向②：子弹从卡片所在格出发依次经过（9，7）格和（9，4）格后返回卡片所在格，攻击沿途陆、空鼠军
        ## 附加说明
        - 击杀泡沫效果
        - 无论有无鼠军都会定间隔一直攻击
        - 无法攻击未显形的幽灵鼠、非主流鼠
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(LaiPiSnakeCard, MiniPizzaOvenCard)

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
