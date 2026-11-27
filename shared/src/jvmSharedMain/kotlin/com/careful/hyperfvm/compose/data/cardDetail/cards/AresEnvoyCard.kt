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
 * 阿瑞斯神使：金卡（管线类/水管类），CSV `card_data_3.csv` 的「阿瑞斯神使」一行。
 *
 * 形态：阿瑞斯神使 → 阿瑞斯圣神 → 战神·阿瑞斯 → 至尊战神（不转 / 三转 / 四转 / 终转）。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * `support_1` / `support_2` 是金卡援护：两张原材料卡的技能等级越高，援护加值越大，
 * 售后服务里用两把滑杆选等级、直接并入攻击力计算。
 *
 * 售后服务：子弹同样往前后两个方向直飞（[AttackRoutes.ForwardBack]），吃平射增幅；
 * 食神谱「菲丽水」的攻击力加成乘在总攻击力上，战神结晶再乘一段；图鉴只有「攻速提升5%」，
 * 在技能表里按帧折算攻击间隔：省下的帧数向下取整，不足 1 帧不生效。
 * 金卡援护的两把滑杆（天秤座 / 双向水管的技能等级）也加在总攻击力上。
 */
internal object AresEnvoyCard : DefenseCard {

    override val id: String = "x1113000a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "阿瑞斯神使",
            image = "x1113000a",
            stage = CardStage.Base,
            ability = "前后方分别同时发射4发强力子弹，一共8发",
        ),
        CardForm(
            name = "阿瑞斯圣神",
            image = "x1113000b",
            stage = CardStage.Third,
            ability = "前方增加1发子弹",
        ),
        CardForm(
            name = "战神·阿瑞斯",
            image = "x1113000c",
            stage = CardStage.Fourth,
            ability = "后方增加1发子弹。每隔几发射出强力的超级子弹，并且首发即为超级子弹",
        ),
        CardForm(
            name = "至尊战神",
            image = "x1113000d",
            stage = CardStage.Final,
            ability = "超级子弹产生3×3十字爆炸效果",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/水管类",
        energy = "150",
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
                        14.0, 16.0, 18.0, 20.0, 22.0, 24.0, 28.0, 34.0,
                        42.0, 58.0, 74.0, 89.0, 108.0, 128.0, 148.0, 168.0,
                        188.0, 258.0, 387.0,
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
        costImages = listOf("x12242410", "x12242420", "x12242430", "x12242440"),
    )

    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1113000a", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x1113000b", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x1113000c", decompose = 55, exchange = 0),
            DecomposeEntry(image = "x1113000d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242410", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242420", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242430", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242440", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631083", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13632083", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13633083", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13641083", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13642083", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13643083", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13651083", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13652083", decompose = 0, exchange = 90),
            DecomposeEntry(image = "x13653083", decompose = 0, exchange = 90),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100100", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(后+前)", content = "4+4/4+5/5+5/5+5"),
        CardTrait(title = "四转", content = "首轮攻击的首发为4倍伤害**不过火**的超级子弹，后间隔3轮发射1次（即第4n+1(n∈N)轮攻击的首发子弹）"),
        CardTrait(title = "终转", content = "超级子弹对命中者造成7倍伤，对同格者造成6倍伤，对3×3十字的四角造成3倍伤（可对空）"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "菲丽水", effect = "攻击力提升25%", image = "card_data_cookery_3_17"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；攻速加成按帧折算技能表里的攻击间隔。
    override val collections: List<String> = listOf(
        "攻速提升5%，金卡收集点≥72可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「战神结晶」（0x14900038）补，
    // 「嵌入真爱谱中，可以加强战神的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "战神结晶",
        image = "x14900038",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 超级子弹
        - 四转和终转的超级子弹均为替换关系**（即用超级子弹替换普通子弹）**
        """.trimIndent()

    // 金卡援护：横轴是天秤座的技能等级、纵轴是双向水管的技能等级，格子里是加在
    // 总攻击力上的固定值。表格按 Markdown 原文存，goldenSupport() 负责解析与校验。
    override val goldenSupport: CardGoldenSupport = goldenSupport(
        axisNotes = listOf(
            "横轴为天秤座技能等级",
            "纵轴为双向水管技能等级",
        ),
        markdown = """
            | |0|1|2|3|4|5|6|7|8|
            |:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
            |0|0|1|2|3|6|8|12|15|24|
            |1|0|1|2|4|6|9|12|16|25|
            |2|1|2|3|4|7|9|13|16|25|
            |3|1|2|4|5|7|10|13|17|26|
            |4|2|3|5|6|8|11|14|18|27|
            |5|3|4|6|7|9|12|15|19|28|
            |6|5|6|7|8|11|13|17|21|29|
            |7|6|8|9|10|12|15|19|22|31|
            |8|10|11|12|14|16|19|22|26|35|
        """.trimIndent(),
    )

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(DoubleWaterPipeCard, LibraElfCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ForwardBack
}
