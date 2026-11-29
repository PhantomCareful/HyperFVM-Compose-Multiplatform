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
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 索尔神使：金卡，CSV `card_data_3.csv` 的「索尔神使」一行。
 *
 * 形态：索尔神使 → 索尔圣神 → 雷神·索尔 → 至尊雷神。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，金卡另有 M / U），行标签照 `star_detail` 原文。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名由卡种模板按行补齐。
 * 食神谱记在 [cookeries]；图鉴的攻速加成参与技能表的攻速计算。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶一栏不写。
 * 售后服务：投掷物是抛物线，吃投掷增幅而不是平射（[AttackRoutes.SingleLineThrow]）；投掷物不会被反弹，不挂反弹槽。
 * `support_1` / `support_2` 是金卡援护：横轴双鱼座技能等级、纵轴煮蛋器投手技能等级，格子里是加在总攻击力上的固定值，售后服务里用两把滑杆选等级。
 */
internal object ThorEnvoyCard : DefenseCard {

    override val id: String = "x111300ca"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "索尔神使",
            image = "x111300ca",
            stage = CardStage.Base,
            ability = "连续发出2发带有强力溅射伤害40%和减速效果的冰锤",
        ),
        CardForm(
            name = "索尔圣神",
            image = "x111300cb",
            stage = CardStage.Third,
            ability = "增加1发冰锤",
        ),
        CardForm(
            name = "雷神·索尔",
            image = "x111300cc",
            stage = CardStage.Fourth,
            ability = "溅射伤害提升，间隔3组投掷超级冰锤，首发即为超级冰锤",
        ),
        CardForm(
            name = "至尊雷神",
            image = "x111300cd",
            stage = CardStage.Final,
            ability = "每组首发的子弹变为超级冰锤，溅射再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/单线投手",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        121.0, 148.0, 175.0, 202.0, 229.0, 270.0, 310.0, 351.0,
                        391.0, 499.0, 607.0, 742.0, 877.0, 1026.0, 1228.0, 1444.0,
                        1660.0, 2160.0, 3240.0,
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
            2.5, 2.45, 2.4, 2.35, 2.3, 2.25, 2.2, 2.1,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111300ca", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x111300cb", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x111300cc", decompose = 55, exchange = 0),
            DecomposeEntry(image = "x111300cd", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242510", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242520", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242530", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242540", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631084", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13632084", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13633084", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13641084", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13642084", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13643084", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13651084", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13652084", decompose = 0, exchange = 115),
            DecomposeEntry(image = "x13653084", decompose = 0, exchange = 115),
            DecomposeEntry(image = "x12100200", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/3/3/3"),
        CardTrait(title = "溅射伤害", content = "3×3范围40%/40%/45%/100%"),
        CardTrait(title = "三转", content = "降攻击力加锤子数，实际输出能力往上走"),
        CardTrait(title = "四转", content = "第4n+1轮（n∈N）攻击的首发子弹为2倍伤害的超级子弹，受投掷增幅（即首轮攻击发射后间隔3轮发射1次）"),
        CardTrait(title = "终转", content = "每轮攻击首发均为2倍伤害的超级子弹"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "复活节彩蛋", effect = "攻击力提升15%、攻速提升5%", image = "card_data_cookery_3_20"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升10%，金卡收集点≥45可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「雷神结晶」（0x14900040）补，
    // 「嵌入真爱谱中，可以加强雷神的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "雷神结晶",
        image = "x14900040",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "子弹附带减速效果"),
        CardAttribute(title = "溅射", content = "溅射可对空"),
    )

    override val notes: String = """
        ## 你知道吗
        - 0技能图鉴雷神攻速等同于5技能无图鉴雷神
        ## 郑重声明
        - 攻击间隔是“某一轮攻击第一发子弹射出到下一轮攻击第一发子弹射出”的时间间隔，故**有关“雷神三转导致攻速降低进而导致负提升”等言论均为谣言！！！**
        """.trimIndent()

    // 金卡援护：表格按 Markdown 原文存，goldenSupport() 负责解析与校验。
    override val goldenSupport: CardGoldenSupport = goldenSupport(
        axisNotes = listOf(
            "横轴为双鱼座技能等级",
            "纵轴为煮蛋器投手技能等级",
        ),
        markdown = """
            | |0|1|2|3|4|5|6|7|8|
            |:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
            |0|0|4|8|12|21|29|42|54|84|
            |1|1|6|10|14|22|31|43|56|85|
            |2|3|7|12|16|24|33|45|58|87|
            |3|5|9|13|18|26|34|47|60|80|
            |4|9|13|17|21|30|38|51|63|93|
            |5|12|16|21|25|33|42|54|67|96|
            |6|18|22|26|30|39|47|60|72|102|
            |7|23|27|31|36|44|52|65|78|107|
            |8|36|40|44|48|57|65|78|90|120|
        """.trimIndent(),
    )

    // 相关卡片：金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(EggBoilerThrowerCard, PiscesElfCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SingleLineThrow
}
