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
import com.careful.hyperfvm.compose.data.cardDetail.RotatingKettleStarTableWarning
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.goldenSupport
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.rotatingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 波塞冬神使：金卡（喷壶类/旋转喷壶类），CSV `card_data_3.csv` 的「波塞冬神使」一行。
 *
 * 形态：波塞冬神使 → 波塞冬圣神（三转）→ 海神·波塞冬（四转）→ 至尊海神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），
 * 四行攻击力（不转 / 三转 / 四转 / 终转）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * 这张表没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名由金卡模板按行补齐。
 * 食神谱「冰摇桃桃」攻击力 +55%；图鉴加成是「冷却时间减少5秒」，金卡收集点≥54 可激活。
 * CSV 的附加说明是一轮总伤害口径，写在 [starTableWarning]。
 * 真爱结晶按 `card_desc.xml` 的「海神结晶」（0x14900041）补。
 *
 * 售后服务：向周围 5×5 格发出水波攻击，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使只增幅「本行」的旋转喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏）；加速榨汁机同样只认旋转喷壶类（不认咖啡喷壶类），
 * 三张都挂喷壶槽，另挂全能槽；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 *
 * 金卡援护：横轴为狮子座技能等级、纵轴为旋转咖啡喷壶技能等级，格子里的加值直接加在
 * 总攻击力上（[CardGoldenSupport]）。合成材料是原子咖啡壶与狮子座星宿
 * （旋转咖啡喷壶与狮子座精灵的二转形态）。
 */
internal object PoseidonEnvoyCard : DefenseCard {

    override val id: String = "x1193007a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "波塞冬神使",
            image = "x1193007a",
            stage = CardStage.Base,
            ability = "连续向周围5×5格发出2发水波攻击，范围伤害能力高度提升",
        ),
        CardForm(
            name = "波塞冬圣神",
            image = "x1193007b",
            stage = CardStage.Third,
            ability = "攻击伤害提升25%并附加减速效果",
        ),
        CardForm(
            name = "海神·波塞冬",
            image = "x1193007c",
            stage = CardStage.Fourth,
            ability = "增加1发水波攻击",
        ),
        CardForm(
            name = "至尊海神",
            image = "x1193007d",
            stage = CardStage.Final,
            ability = "威力和范围再次提升，附加泡沫效果",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "35",
        category = "旋转喷壶类",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U，四行攻击力。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转、四转、终转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 88.0, 96.0, 104.0, 112.0, 120.0, 128.0, 140.0, 160.0,
                        180.0, 220.0, 260.0, 340.0, 360.0, 400.0, 440.0, 480.0,
                        640.0, 960.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        100.0, 110.0, 120.0, 130.0, 140.0, 150.0, 160.0, 175.0, 200.0,
                        225.0, 275.0, 325.0, 425.0, 450.0, 500.0, 550.0, 600.0,
                        800.0, 1200.0,
                    ),
                ),
                StatRow(
                    label = "四转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        150.0, 165.0, 180.0, 195.0, 210.0, 225.0, 240.0, 262.0, 300.0,
                        337.0, 412.0, 487.0, 637.0, 675.0, 750.0, 825.0, 900.0,
                        1200.0, 1800.0,
                    ),
                ),
                StatRow(
                    label = "终转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        277.0, 305.0, 333.0, 360.0, 388.0, 416.0, 444.0, 485.0, 555.0,
                        624.0, 763.0, 901.0, 1179.0, 1248.0, 1387.0, 1526.0, 1665.0,
                        2220.0, 3330.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // 这张表没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.45,
            1.4,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242710", "x12242720", "x12242730", "x12242740"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1193007a", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x1193007b", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1193007c", decompose = 38, exchange = 0),
            DecomposeEntry(image = "x1193007d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242710", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242720", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242730", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242740", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631087", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13632087", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13633087", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13641087", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13642087", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13643087", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13651087", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13652087", decompose = 0, exchange = 95),
            DecomposeEntry(image = "x13653087", decompose = 0, exchange = 95),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100500", decompose = 8, exchange = 24),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "5×5/5×5/5×5/7×5"),
        CardTrait(title = "三转和四转", content = "攻击附带减速效果，减速10秒"),
        CardTrait(title = "终转", content = "攻击附带泡沫特效（类似灰烬）"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰摇桃桃", effect = "攻击力提升55%", image = "card_data_cookery_3_36"),
    )

    // 图鉴加成：冷却时间减少 5 秒，金卡收集点≥54 可激活。
    override val collections: List<String> = listOf(
        "冷却时间减少5秒，金卡收集点≥54可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「海神结晶」（0x14900041）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "海神结晶",
        image = "x14900041",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 卡片属性：CSV additional_info 的「无需气泡」「减速」两个小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "无需气泡", content = "卡片可直接在海底生存"),
        CardAttribute(title = "减速", content = "三转和四转，攻击附带减速效果，减速10秒"),
    )

    override val notes: String = ""

    // 星级表提醒：CSV 附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    // 金卡援护：横轴是狮子座的技能等级、纵轴是旋转咖啡喷壶的技能等级，格子里是加在
    // 总攻击力上的固定值。表格按 Markdown 原文存，goldenSupport() 负责解析与校验。
    override val goldenSupport: CardGoldenSupport = goldenSupport(
        axisNotes = listOf(
            "横轴为狮子座技能等级",
            "纵轴为旋转咖啡喷壶技能等级",
        ),
        markdown = """
            | |0|1|2|3|4|5|6|7|8|
            |:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
            |0|0|0|1|1|2|3|5|6|10|
            |1|0|0|1|1|2|3|5|7|10|
            |2|0|0|1|2|3|4|5|7|10|
            |3|0|1|1|2|3|4|5|7|11|
            |4|1|1|2|2|3|4|6|7|11|
            |5|1|2|2|3|4|5|6|8|12|
            |6|2|2|3|3|4|5|7|9|12|
            |7|3|3|3|4|5|6|8|9|13|
            |8|4|5|5|6|7|8|9|11|15|
        """.trimIndent(),
    )

    // 相关卡片：CSV 的 base_info 指到这张金卡的两张原材料卡（二转形态）：原子咖啡壶与
    // 狮子座星宿；写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(RotatingCoffeeKettleCard, LeoElfCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
