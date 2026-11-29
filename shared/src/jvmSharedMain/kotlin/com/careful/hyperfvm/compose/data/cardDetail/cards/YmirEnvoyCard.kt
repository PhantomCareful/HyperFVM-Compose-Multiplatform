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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 尤弥尔神使：金卡（投掷类/多线投手·三线投手），CSV `card_data_3.csv` 的「尤弥尔神使」一行。
 *
 * 形态：尤弥尔神使 → 尤弥尔圣神 → 巨神·尤弥尔 → 至尊巨神（不转 / 三转 / 四转 / 终转）。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；凭证名从 `card_desc.xml` 反查为「巨神」系列。
 * `support_1` / `support_2` 都是「无」，这张金卡没有援护数据；`card_desc.xml` 里也没有尤弥尔结晶，
 * 真爱结晶一栏不写。
 *
 * 售后服务：向前方三行分别投掷两个金瓜锤（[AttackRoutes.ThreeLaneThrow]），
 * 投掷物是抛物线，吃的是投掷增幅而不是平射；投掷物不会被反弹，所以不挂反弹槽。
 * 溅射伤害同样受投掷增幅加成，见 [attributes] 与 [notes]。
 */
internal object YmirEnvoyCard : DefenseCard {

    override val id: String = "x1112221a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "尤弥尔神使",
            image = "x1112221a",
            stage = CardStage.Base,
            ability = "向前方3行分别投掷2个威力巨大的金瓜锤",
        ),
        CardForm(
            name = "尤弥尔圣神",
            image = "x1112221b",
            stage = CardStage.Third,
            ability = "中路增加1发子弹",
        ),
        CardForm(
            name = "巨神·尤弥尔",
            image = "x1112221c",
            stage = CardStage.Fourth,
            ability = "侧路各增加1发子弹，灰烬效果",
        ),
        CardForm(
            name = "至尊巨神",
            image = "x1112221d",
            stage = CardStage.Final,
            ability = "子弹增加，溅射提高",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/多线投手/A.三线投手",
        energy = "380",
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
                        65.0, 75.0, 90.0, 105.0, 130.0, 155.0, 180.0, 220.0,
                        260.0, 300.0, 340.0, 380.0, 480.0, 580.0, 700.0, 820.0,
                        980.0, 1300.0, 1950.0,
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
            2.1, 2.05, 2.0, 1.95, 1.9, 1.85, 1.8, 1.75,
            1.6,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264310", "x12264320", "x12264330", "x12264340"),
    )

    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112221a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112221b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112221c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112221d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264310", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12264320", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12264330", decompose = 0, exchange = 95),
            DecomposeEntry(image = "x12264340", decompose = 0, exchange = 182),
            DecomposeEntry(image = "x13611232", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13612232", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13613232", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13621232", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13622232", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13623232", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13631232", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632232", decompose = 0, exchange = 107),
            DecomposeEntry(image = "x13633232", decompose = 0, exchange = 107),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12101200", decompose = 12, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "6/7/9/12"),
        CardTrait(title = "溅射伤害", content = "3×3范围45%/45%/45%/50%"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "锤子肉片", effect = "攻击力提升15%", image = "card_data_cookery_3_24"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「巨神结晶」（0x14900093）补，
    // 「嵌入真爱谱中，可以加强巨神尤弥尔的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "巨神结晶",
        image = "x14900093",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "溅射", content = "溅射吃投掷增幅"),
        CardAttribute(title = "击杀灰烬", content = "四转后、金瓜锤附带击杀灰烬效果"),
    )

    override val notes: String = """
        ## 附加说明
        - 子弹移速为雷神的1.33倍
        - 投掷增幅类卡可增强本行的子弹和邻行溅射到本行的溅射伤害
        - 没有砸中老鼠的子弹也会爆炸
        - 老鼠可同时吃多路溅射
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料，
    // 钢爪窃蛋龙与花椒蜥蜴投手（烤蜥蜴投手二转）都已建好详情页。
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(EggStealingDragonCard, GrilledLizardThrowerCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLaneThrow
}
