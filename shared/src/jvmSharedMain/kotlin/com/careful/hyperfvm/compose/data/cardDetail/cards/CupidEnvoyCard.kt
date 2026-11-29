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
import com.careful.hyperfvm.compose.data.cardDetail.CardGoldenSupport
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
import com.careful.hyperfvm.compose.data.cardDetail.goldenSupport
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 丘比特神使：金卡（管线类/三线类），CSV `card_data_3.csv` 的「丘比特神使」一行。
 *
 * 形态：丘比特神使 → 丘比特圣神（三转）→ 爱神·丘比特（四转）→ 至尊爱神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * `support_1` / `support_2` 是金卡援护：横轴射手座、纵轴三线酒架的技能等级。
 *
 * 攻速有两条来源：食神谱「汉帝茅台」5%、图鉴 10%。顺序与攻击力一致——
 * 先把技能表里的攻击间隔按食神谱缩减一次、再按图鉴缩减一次，每一步的缩减量都向下取整
 * （见 `CalculationBonus.attackSpeeds` 与 `attackInterval`，食神谱在 `calculationSources()` 里排在前面）。
 *
 * 售后服务：三行子弹都沿正前方直飞（[AttackRoutes.ThreeLane]），全部吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。合成材料是三线酒架与射手座精灵。
 */
internal object CupidEnvoyCard : DefenseCard {

    override val id: String = "x111300ea"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "丘比特神使",
            image = "x111300ea",
            stage = CardStage.Base,
            ability = "向正前方三行分别射出2发子弹，一共6发",
        ),
        CardForm(
            name = "丘比特圣神",
            image = "x111300eb",
            stage = CardStage.Third,
            ability = "中路增加1发攻击力50%的子弹",
        ),
        CardForm(
            name = "爱神·丘比特",
            image = "x111300ec",
            stage = CardStage.Fourth,
            ability = "2行侧路各增加1发子弹",
        ),
        CardForm(
            name = "至尊爱神",
            image = "x111300ed",
            stage = CardStage.Final,
            ability = "两行侧路间隔发射穿透效果超级子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/三线类",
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
                        17.0, 20.0, 23.0, 26.0, 29.0, 32.0, 35.0, 41.0,
                        51.0, 63.0, 87.0, 111.0, 135.0, 158.0, 185.0, 210.0,
                        235.0, 325.0, 488.0,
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
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.05,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242310", "x12242320", "x12242330", "x12242340"),
    )

    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111300ea", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x111300eb", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x111300ec", decompose = 55, exchange = 0),
            DecomposeEntry(image = "x111300ed", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242310", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242320", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242330", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242340", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631082", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13632082", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13633082", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13641082", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13642082", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13643082", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13651082", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13652082", decompose = 0, exchange = 100),
            DecomposeEntry(image = "x13653082", decompose = 0, exchange = 100),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100000", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "6/6.5/8.5/8.5（三转加中路，四转加侧路）"),
        CardTrait(title = "攻击前摇", content = "0.4/0/0/0秒"),
        CardTrait(title = "三转", content = "中路增加的子弹仅50%伤害"),
        CardTrait(title = "终转", content = "终转第4n+1轮（n∈N）攻击的侧路额外发射1发3倍伤害穿透**不过火**的超级子弹（即首轮攻击发射后间隔3轮发射1次）"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "汉帝茅台", effect = "攻击力提升20%、攻速提升5%", image = "card_data_cookery_3_18"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，金卡收集点≥90可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「爱神结晶」（0x14900039）补，
    // 「嵌入真爱谱中，可以加强爱神的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "爱神结晶",
        image = "x14900039",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 存在边路补偿机制，放在1或7路边路无法发射的超级子弹会转到中路发射
        - 超级子弹均**不可过火**
        - 爱神上下贴着布丁类卡片放置会导致侧路子弹无法正常发射
        """.trimIndent()

    // 金卡援护：横轴是射手座的技能等级、纵轴是三线酒架的技能等级，格子里是加在
    // 总攻击力上的固定值。表格按 Markdown 原文存，goldenSupport() 负责解析与校验。
    override val goldenSupport: CardGoldenSupport = goldenSupport(
        axisNotes = listOf(
            "横轴为射手座技能等级",
            "纵轴为三线酒架技能等级",
        ),
        markdown = """
            | |0|1|2|3|4|5|6|7|8|
            |:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
            |0|0|1|2|3|6|8|12|15|24|
            |1|0|1|2|4|6|9|12|16|25|
            |2|1|2|2|4|7|9|13|16|25|
            |3|1|2|3|5|7|10|13|17|26|
            |4|2|3|4|6|8|11|14|18|27|
            |5|3|4|5|7|9|12|15|19|28|
            |6|5|6|6|8|11|13|17|21|29|
            |7|6|8|7|10|12|15|19|22|31|
            |8|10|11|9|14|16|19|22|26|35|
        """.trimIndent(),
    )

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(TripleLineRackCard, SagittariusElfCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ThreeLane
}
