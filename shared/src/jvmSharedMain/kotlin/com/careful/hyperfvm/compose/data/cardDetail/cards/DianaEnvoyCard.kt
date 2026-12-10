package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrossRowBoost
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
import com.careful.hyperfvm.compose.data.cardDetail.dartTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.goldenSupport
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 狄安娜神使：金卡（追踪类/飞镖追踪），CSV `card_data_4.csv` 的「狄安娜神使」一行。
 *
 * 形态：狄安娜神使 → 狄安娜圣神（三转）→ 月神·狄安娜（四转）→ 至尊月神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名由卡种模板按行补齐。
 * 食神谱记在 [cookeries]，图鉴只做「参与计算」里的开关项。
 * `support_1` / `support_2` 是金卡援护：横轴巨蟹座、纵轴章鱼烧的技能等级。
 *
 * 售后服务：连续发射 6 发全屏追踪型子弹（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——
 * CSV 的拐卡名单是「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂
 * （[dartTrackingSlot]），另挂全能槽；子弹本体与溅射都不是反弹子弹，不挂反弹槽。
 *
 * 档位增幅：[crossRowBoost] 是这张卡自己的叠加机制（终转生效，场上 10 只终转月神
 * 叠满时攻击力 ×1.45，写法与里格神使一致）。星级表不加行，增幅攻击力里补一列
 * 「终转」常驻（基础取「攻击力」行）；开关只给这一列乘 1.45（再走完整公式）。
 * 合成材料是章鱼烧与巨蟹座精灵。
 */
internal object DianaEnvoyCard : DefenseCard {

    override val id: String = "x111300da"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "狄安娜神使",
            image = "x111300da",
            stage = CardStage.Base,
            ability = "连续发射6发全屏追踪型攻击的子弹，海陆空兼顾",
        ),
        CardForm(
            name = "狄安娜圣神",
            image = "x111300db",
            stage = CardStage.Third,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "月神·狄安娜",
            image = "x111300dc",
            stage = CardStage.Fourth,
            ability = "每组首发的子弹变身超级子弹，并附加3×3范围的群伤效果",
        ),
        CardForm(
            name = "至尊月神",
            image = "x111300dd",
            stage = CardStage.Final,
            ability = "同类卡片可提升伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "追踪类/飞镖追踪",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 终转增幅前的攻击力与本行相同，不单列；叠满 10 只终转月神的 ×1.45 由叠加增幅开关
    // 叠在增幅攻击力的「终转」列上。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        20.0, 22.0, 25.0, 27.0, 30.0, 32.0, 34.0, 39.0,
                        46.0, 56.0, 74.0, 92.0, 110.0, 128.0, 150.0, 168.0,
                        186.0, 262.0, 395.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.5, 3.45, 3.4, 3.35, 3.3, 3.25, 3.2, 3.1,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242810", "x12242820", "x12242830", "x12242840"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111300da", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x111300db", decompose = 40, exchange = 0),
            DecomposeEntry(image = "x111300dc", decompose = 55, exchange = 0),
            DecomposeEntry(image = "x111300dd", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242810", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242820", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242830", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242840", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631088", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13632088", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13633088", decompose = 10, exchange = 30),
            DecomposeEntry(image = "x13641088", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13642088", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13643088", decompose = 15, exchange = 45),
            DecomposeEntry(image = "x13651088", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13652088", decompose = 0, exchange = 100),
            DecomposeEntry(image = "x13653088", decompose = 0, exchange = 100),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100600", decompose = 10, exchange = 30),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "6/7/7/7"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "铁板鱿鱼", effect = "冷却时间减少20秒、攻速提升5%", image = "card_data_cookery_3_21"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项。
    override val collections: List<String> = listOf(
        "攻击力提升10%，金卡收集点≥54可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「月神结晶」（0x14900042）补，
    // 「嵌入真爱谱中，可以加强月神的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "月神结晶",
        image = "x14900042",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节：终转叠加说明在前，其余两条在后。
    override val notes: String = """
        ## 终转叠加说明
        - 最终攻击力 = 基础攻击力 × (1 + 0.05 × (在场终转月神数量 - 1))
        - 场上10只后，叠加效果到达上限**（1.45倍）**
        ## 附加说明
        - 超级子弹对本体造成2倍伤害，对3×3范围（含命中单位）内造成普通子弹的75%伤害溅射
        - 子弹本体&溅射伤害均可以吃到各种增幅
    """.trimIndent()

    // 金卡援护：横轴是巨蟹座的技能等级、纵轴是章鱼烧的技能等级，格子里是加在
    // 总攻击力上的固定值。表格按 Markdown 原文存，goldenSupport() 负责解析与校验。
    override val goldenSupport: CardGoldenSupport = goldenSupport(
        axisNotes = listOf(
            "横轴为巨蟹座技能等级",
            "纵轴为章鱼烧技能等级",
        ),
        markdown = """
            | |0|1|2|3|4|5|6|7|8|
            |:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
            |0|0|0|0|1|1|2|3|4|7|
            |1|0|0|0|1|1|2|3|4|7|
            |2|0|0|1|1|2|2|3|4|7|
            |3|0|0|1|1|2|2|3|5|7|
            |4|0|1|1|1|2|3|4|5|7|
            |5|1|1|1|2|2|3|4|5|8|
            |6|1|1|2|2|3|3|5|6|8|
            |7|1|2|2|3|3|4|5|6|8|
            |8|3|3|3|4|4|5|6|7|10|
        """.trimIndent(),
    )

    // 相关卡片：CSV 的 corresponding_golden_card_name 没有，但 base_info 的 name_1_1/name_1_2
    // 指到这张金卡的两张原材料卡（二转形态）：章鱼烧与巨蟹座星宿；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(TakoyakiCard, CancerElfCard)

    // 档位增幅：终转的同类卡叠满 10 只终转月神时基础攻击力 ×1.45。
    // 星级表不加行，增幅攻击力补一列「终转」常驻；开关只给这一列乘 1.45。
    // 关是默认档——场上没有 10 只终转月神时不叠加（写法与里格神使一致）。
    override val crossRowBoost: CardCrossRowBoost = CardCrossRowBoost(
        section = "叠加增幅",
        title = "在场10只终转月神后\n攻击力×1.45",
        summary = "将自动计算出启用后的数据",
        stage = CardStage.Final,
        baseRow = "攻击力",
        attackMultiplier = 1.45,
        attackLabel = "终转",
    )

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
