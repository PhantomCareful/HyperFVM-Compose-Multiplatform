package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind

/**
 * 形态阶段。
 *
 * 普通卡 / 生肖卡 / 星座卡至多三种：不转、一转、二转；
 * 金卡至多四种：不转、三转、四转、终转；融合卡固定三种：初级、深度、灵魂融合。
 * 金卡的第一形态是「三转」而不是「一转」，所以阶段必须显式写，不能靠下标推。
 */
internal enum class CardStage(val label: String) {
    Base("不转"),
    First("一转"),
    Second("二转"),
    Third("三转"),
    Fourth("四转"),
    Final("终转"),
    FusionInitial("初级融合"),
    FusionDeep("深度融合"),
    FusionSoul("灵魂融合");

    /** 拐卡 chip 第二行的写法：转职阶段带上「形态」二字（如「一转形态」），融合阶段保持原名。 */
    val formText: String get() = if (ordinal <= Final.ordinal) "${label}形态" else label
}

/** 一个形态：名字、小图、阶段、能力描述。 */
internal class CardForm(
    val name: String,
    /** 小图 id。 */
    val image: String,
    val stage: CardStage,
    /** 该形态的能力描述。 */
    val ability: String = "",
) {
    /** 大图 id：数据包里每张小图都配一张同名的 `_big` 图。 */
    val bigImage: String get() = image + "_big"
}

/**
 * 增幅类别，与游戏内的「增幅类/…」一一对应。
 *
 * [lane] 决定这个类别落在攻击力公式的哪个倍率位：
 * 子弹类进 `bulletAmplifier`，名单类进 `listAmplifier`，
 * 全能增幅独立加在最外层，反弹是固定加值。
 */
internal enum class AmplifierCategory(val label: String, val lane: AmplifierLane) {
    Straight("平射增幅", AmplifierLane.Bullet),
    Throw("投掷增幅", AmplifierLane.Bullet),
    Tracking("追踪增幅", AmplifierLane.Roster),
    FiveWay("五向增幅", AmplifierLane.Roster),
    Spray("喷壶增幅", AmplifierLane.Roster),
    FixedPath("固定轨迹增幅", AmplifierLane.Roster),
    Production("产能增幅", AmplifierLane.Roster),
    Universal("全能增幅", AmplifierLane.Universal),
    Rebound("反弹增伤", AmplifierLane.Rebound),
}

/** 增幅倍率在攻击力公式里的落点。 */
internal enum class AmplifierLane { Bullet, Roster, Universal, Rebound }

/**
 * 一个可选增幅源：某张拐卡的某个类别。
 *
 * 能量喵同时是平射与投手两套数据，它会在两个类别下各出现一次，
 * 两个引用互不冲突，可以同时选中。
 */
internal class AmplifierRef(
    /** 拐卡的图片 id。 */
    val cardId: String,
    val category: AmplifierCategory,
    /** 限定生效的形态下标；为空表示该拐的全部形态都能增幅本卡。 */
    val forms: List<Int> = emptyList(),
    /**
     * 固定倍率：非 null 时这一候选直接按这个值入公式，不看星级、不叠拐卡自身加成；
     * 候选只列 [forms] 限定的形态（如防萤草灯笼二转固定 ×1.3），界面据此隐藏拐卡星级卡片。
     * null 表示照旧按拐卡自己的星级表与售后服务算倍率。
     */
    val fixedValue: Double? = null,
)

/**
 * 固定倍率增幅：这张卡某个形态作为增幅卡时，不看星级、不叠拐卡自身加成的固定倍率。
 *
 * [formIndex] 是生效形态在 [DefenseCard.forms] 里的下标，只有这一个形态能当拐；
 * [value] 是固定倍率（1.3 即 ×1.3）。目前只有防萤草灯笼二转「圣辉防萤草灯」：
 * 使周围 3×3 产火卡产量 ×1.3，星级表里没有对应的增幅倍率曲线，所以由数据模型直接给出。
 */
internal class FixedAmplifier(
    val category: AmplifierCategory,
    val formIndex: Int,
    val value: Double,
)

/**
 * 二维数组的一行：同一行内的候选互斥，只能选一个。
 *
 * 行数就是这张卡能吃几种拐。原表里「莓果点心 / 香料虎 / 塔利亚神使」这种多行值
 * 是同一类别的备选，折成一行三个候选；「平射增幅卡 + 五向增幅卡」才是两行。
 *
 * 一个槽位默认只放同一类别的候选；盖亚神使、导弹蛇同时吃投掷增幅与追踪增幅，
 * 游戏里多个增幅卡同时在场只取倍率最高的一张，所以把两类的候选并进同一个槽位
 * （同一排 chip 单选），用 [title] 改小标题。候选自己的 [AmplifierRef.category]
 * 决定它落在公式的哪一路；[category] 只作这个槽位的选择键与排序口径。
 */
internal class AmplifierSlot(
    val category: AmplifierCategory,
    val candidates: List<AmplifierRef>,
    /** 小节标题覆盖（如「投掷增幅&追踪增幅」）；null 时用 [category].label。 */
    val title: String? = null,
) {
    /** 售后服务里这个槽位的小标题：自定义标题优先，否则用类别名。 */
    val sectionTitle: String get() = title ?: category.label
}

/**
 * 一张转职凭证：图片 id 与它解锁的层数。
 *
 * 一转的 A/B 对应 75、85，二转的 A/B/C 对应 95、105、115——一张凭证抬一级层数上限，
 * 所以图片与层数是绑定关系，必须成对存。手机上一张凭证一条 BasicComponent，
 * 这里拆开存，两种排法都能拼回去。
 */
internal class TransferCertificatePiece(
    /** 凭证图片 id（一转 A/B，二转 A/B/C）。 */
    val image: String,
    /** 这张凭证解锁的层数，如「75」。 */
    val layer: String,
)

/**
 * 一次转职的凭证。
 *
 * 原始数据是一整串（「价格：3000×2=6000威望 / 解锁层数：75、85」），这里拆成单张价格与
 * 总花费两个数，PAD 上一行还原成原文，手机上一张凭证一条、末尾再补一条总花费。
 */
internal class TransferCertificate(
    /** 「一转凭证」「二转凭证」。 */
    val title: String,
    /** 单张价格（威望），如「3000」。 */
    val unitPrice: String,
    /** 这一步的总花费（威望），如「6000」。 */
    val totalPrice: String,
    /** 按 A/B/C 顺序排的凭证，每张解锁一个层数。 */
    val pieces: List<TransferCertificatePiece>,
) {
    /** PAD 版摘要里的「3000×2=6000威望」。 */
    val priceSummary: String get() = "$unitPrice×${pieces.size}=${totalPrice}威望"

    /** PAD 版摘要里的「75、85」。 */
    val layerSummary: String get() = pieces.joinToString("、") { it.layer }

    /** 第 [index] 张凭证的叫法，如「一转凭证A」。 */
    fun pieceName(index: Int): String = "$title${'A' + index}"
}

/**
 * 一张能增幅这张卡的食神谱。
 *
 * 每条形如「麻辣烫；体力提升20%；card_data_cookery_1_5」，
 * 分号切开的依次是食神谱名、这一条加成、数据包里的食神谱卡图。这里只记「吃哪几张
 * 食神谱」，打开食神谱详情页时再用 [image] 去 CookeryData 反查完整内容——获取途径、
 * 合成材料、增幅名单都只有那一份，不会在 379 张卡的数据里各抄一遍。
 */
internal class CardCookery(
    /** 食神谱名，如「麻辣烫」。 */
    val name: String,
    /** 这一条加成的原文，如「体力提升20%」。 */
    val effect: String,
    /** 食神谱卡图 id（`card_data_cookery_*`），反查详情与列表缩略图都用它。 */
    val image: String,
)

/**
 * 技能表的一行：一个提升对象与 Lv0~Lv8 的数值。
 *
 * 多数卡的技能只提升一项（冷却时间、攻击力……），单行就够；产能卡一次列出
 * 「不转一轮 / 二转一轮」等多行，用 [CardSkill.series] 逐行排开。
 */
internal class SkillSeries(
    /** 这一行提升的对象，如「不转一轮」「二转一轮(大)」。 */
    val label: String,
    /** Lv0 ~ Lv8 共 9 格技能数值。 */
    val values: List<StatValue>,
    /**
     * 这一行是「一轮产量」时每轮产出的火苗朵数；null 表示这一行不参与产火增幅计算
     * （准备时间这类只作展示的行）。
     *
     * 产火单值由「一轮产量 ÷ 朵数」反推，所以产量行必须写朵数；同一张卡不同形态的
     * 朵数不同（小火炉 1/1/2），逐行写各自的朵数即可。
     */
    val productionCopies: Int? = null,
) {
    init {
        require(values.size == CardSkill.LevelCount) {
            "技能数值必须正好 ${CardSkill.LevelCount} 格，实际 ${values.size} 格"
        }
    }
}

/**
 * 技能数据：技能提升的对象与 Lv0~Lv8 的数值，外加升到下一级所需的技能点。
 *
 * 原表的技能写「该防御卡不支持技能」时用 [Unsupported]；[supported] 为 false，
 * 「技能数据」版块整块不出现。
 *
 * 单行技能填 [values]；产能卡这类一表多行的技能填 [series]，两者不能同时填写。
 */
internal class CardSkill(
    /** 技能提升的对象，如「冷却时间」「持续时间」。 */
    val title: String,
    /** 表头的第二行，如「攻击间隔」；没写时与 [title] 相同。 */
    val detail: String,
    /** Lv0 ~ Lv8 共 9 格技能数值；不支持技能、或改用 [series] 的多行技能时为空。 */
    val values: List<StatValue>,
    /** Lv1 ~ Lv8 升到下一级所需的技能点，共 8 格。 */
    val costs: List<Int>,
    /** 技能书图 id，与技能点的四段一一对应。 */
    val costImages: List<String> = emptyList(),
    /**
     * 多行技能数值（产能卡这类一张表列多行的卡）：每行一个提升对象，行的顺序即表格的列顺序。
     *
     * 单行技能把它留空、照旧填 [values]；两者不能同时填写。
     */
    val series: List<SkillSeries> = emptyList(),
) {
    init {
        require(values.isEmpty() || values.size == LevelCount) {
            "技能数值必须正好 $LevelCount 格，实际 ${values.size} 格"
        }
        require(costs.isEmpty() || costs.size == LevelCount - 1) {
            "技能点必须正好 ${LevelCount - 1} 格，实际 ${costs.size} 格"
        }
        require(values.isEmpty() || series.isEmpty()) {
            "单行技能数值 values 与多行技能数值 series 不能同时填写"
        }
    }

    val supported: Boolean get() = values.isNotEmpty() || series.isNotEmpty()

    /**
     * 技能表的全部行：单行技能退化成一行（行名用技能名），多行技能原样返回。
     *
     * 表头与数值列都按行排：单行卡只有一列数值；产能卡铺「不转一轮 / 二转一轮 / …」多列。
     */
    val rows: List<SkillSeries>
        get() = when {
            series.isNotEmpty() -> series
            values.isNotEmpty() -> listOf(SkillSeries(label = title, values = values))
            else -> emptyList()
        }

    /** 从 Lv0 升到 Lv8 一共要多少技能点。 */
    val totalCost: Int get() = costs.sum()

    companion object {
        /** 技能等级数：Lv0 ~ Lv8。 */
        const val LevelCount = 9

        /** 这张卡不支持技能。 */
        val Unsupported: CardSkill = CardSkill("", "", emptyList(), emptyList())
    }
}

/** 一件可分解 / 兑换的物品。 */
internal class DecomposeEntry(
    /** 物品图 id。 */
    val image: String,
    /** 分解可得数量；0 表示不能分解。 */
    val decompose: Int,
    /** 兑换所需数量；0 表示不能兑换。 */
    val exchange: Int,
)

/**
 * 分解兑换数据：分解得到、兑换消耗同一种货币（如「生肖宝珠」）。
 *
 * 分解所得与兑换所需共用同一张物品图；
 * 行结构由卡种决定，用 [goldenDecompose] / [constellationDecompose] / [zodiacDecompose]
 * 三个模板构造，展示名按行自动补齐。
 */
internal class CardDecompose(
    /** 分解得到、兑换消耗的货币名。 */
    val currency: String,
    val entries: List<DecomposeEntry>,
    /** 与 [entries] 同序的展示名（如「三转凭证A」「初级技能书」），由卡种模板按行填好。 */
    val labels: List<String>,
)

/**
 * 售后服务里的独立开关小节，目前用于「四转后每多放一张卡叠倍率」这类规则。
 *
 * 卡片自己的固定规则（不含可选项），所以只有一份 [title] / [summary] 文案与一个固定加值；
 * 开关默认关，打开后 [bonus] 叠到星级倍率表的每一格上。
 */
internal class CardAmplifyToggle(
    /** 小节标题（弹层里的 SmallTitle 文案）。 */
    val section: String,
    /** 开关标题。 */
    val title: String,
    /** 开关摘要。 */
    val summary: String,
    /** 打开后叠到星级倍率表上的加值。 */
    val bonus: Double,
)

/**
 * 图鉴加成的开关样式（目前只有水瓶座精灵用），参考 [CardCrystal] 的不可用样式。
 *
 * [enabled] 为 false 表示这项图鉴没有必要参与计算：售后服务里的开关固定禁用，
 * 标题与摘要换成 [switchTitle] / [switchSummary]，且不参与任何计算。
 */
internal class CardCollectionSwitch(
    /** 这张卡的图鉴加成是否参与计算；false 时开关固定禁用，不参与任何计算。 */
    val enabled: Boolean = true,
    /** 售后服务里开关的标题；默认「启用图鉴加成」。 */
    val switchTitle: String = "启用图鉴加成",
    /** 售后服务里开关的摘要；默认「将自动计算出启用后的数据」。 */
    val switchSummary: String = "将自动计算出启用后的数据",
)

/**
 * 售后服务里的「叠加增幅」滑杆小节（目前只有元气牛用）。
 *
 * 叠加说明是「最终攻击力=基础攻击力×[1+……]，在场 N 只后到达上限」。
 * 与 [CardAmplifyToggle] 的固定加值不同，它乘在基础攻击力上，所以用滑杆选只数，
 * 而不是一个开关——元气牛实际游戏内可能放不满，只数要能停在中间档。
 *
 * 游戏内一定会放满的自身叠加不做滑杆，改用开关（[CardCrossRowBoost] 的攻击卡用法）。
 */
internal class CardStackAmplify(
    /** 小节标题（弹层里的 SmallTitle 文案）。 */
    val section: String,
    /** 滑杆的标题（这一项在调什么）。 */
    val title: String,
    /** 滑杆下方的说明。 */
    val summary: String,
    /** 场上同类卡数量上限：到这一只后叠加不再增加。 */
    val maxCount: Int,
    /** 每多 1 只同类卡增加的系数（0.1 即 +10%）。 */
    val stepPerCopy: Double,
) {
    /** 场上 [count] 只同类卡时的攻击力系数：1 + [stepPerCopy]×(n-1)，封顶在 [maxCount] 只。 */
    fun scaleAt(count: Int): Double = 1.0 + stepPerCopy * (count.coerceIn(1, maxCount) - 1)
}

/**
 * 售后服务里的档位增幅开关，有两类用法。
 *
 * 拐卡的终转能力（欧若拉 / 弗雷 / 塔利亚）：
 * - 欧若拉神使的「跨行增幅」：终转能力「加成范围扩大到 3 行，上下 2 行加成 20%」，
 *   星级表里跨行加成叠满（上下各 0.2、合计 1.4 倍）单独占一行，另一行是四转的底倍率；
 * - 弗雷神使的「叠加增幅」：终转能力「同类卡片加成可以叠加 2 次」，
 *   星级表里叠满三份（[StatRow.copies] = 3）单独占一行，另一行也是四转的底倍率；
 * - 塔利亚神使的「叠加增幅」：终转能力「同类增幅叠加 1 次」，
 *   星级表里叠满两份（[StatRow.copies] = 2）单独占一行，另一行是三转的底倍率
 *   （四转没有独立的倍率行，沿用三转）。
 * 开关打开用 [boostedRow]、关闭退回 [baseRow]，只在作为拐卡且选中的是
 * [stage] 形态时出现；关是默认档——场上没有另外的同类卡时不叠加。
 *
 * 攻击卡自己的叠加（里格神使的四转/终转、赫斯提亚神使的终转、雪球兔的一转）：
 * 叠加生效形态的增幅前攻击力与 [baseRow] 相同（里格 / 赫斯提亚是三转攻击力，
 * 雪球兔是一转与不转同为「攻击力」），所以星级表不单列叠加行，只在增幅攻击力里
 * 补一列 [attackLabel]（「四转/终转」/「终转」/「一转」）常驻展示；开关打开后只给
 * 这一列乘 [attackMultiplier]（叠满口径），其余列不动。
 */
internal class CardCrossRowBoost(
    /** 小节标题（弹层里的 SmallTitle 文案）。 */
    val section: String,
    /** 开关标题。 */
    val title: String,
    /** 开关摘要。 */
    val summary: String,
    /** 出现这个开关的形态阶段（拐卡是终转，里格神使是四转，雪球兔是一转）。 */
    val stage: CardStage,
    /** 拐卡：打开时取的倍率行标签（「终转×1.4」）；攻击卡自叠加不用。 */
    val boostedRow: String? = null,
    /**
     * 拐卡：关闭时取的倍率行标签（「四转倍率」）；
     * 攻击卡：叠满列的基础来源行（里格神使「三转攻击力」、雪球兔「攻击力」——
     * 叠加生效形态的增幅前攻击力与这一行相同）。
     */
    val baseRow: String? = null,
    /** 攻击卡：打开后基础攻击力乘的倍率（里格神使 1.45、赫斯提亚神使 1.5、雪球兔 1.64）；拐卡为 null。 */
    val attackMultiplier: Double? = null,
    /** 攻击卡：补出的增幅攻击力列的限定文案（「四转/终转」/「终转」/「一转」）；拐卡为 null。 */
    val attackLabel: String? = null,
)

/**
 * 人话解释的一条。
 *
 * 详情页与导出图把 [title] 做成带底色的标签（[com.careful.hyperfvm.compose.ui.TagLabel]），
 * [content] 排在右侧；整句没有冒号时只有正文。原表里「X转后，……」这类按转职阶段解锁的说明，
 * 把阶段（「一转」「二转」）放进 [title]，剩余部分作正文。
 */
internal class CardTrait(
    /** 标题（如「体力」、转职阶段「一转」）；整句没有可提炼的标题时为 null。 */
    val title: String?,
    val content: String,
) {
    /** 整句原文（「体力：50/250/250」）：详情页用它当列表 key，保证同一张卡的条目不撞键。 */
    val fullText: String get() = if (title != null) "$title：$content" else content
}

/**
 * 把附加说明（[DefenseCard.notes]）按 `## ` 小节拆开：每个小节连同它的标题行原样保留。
 *
 * 每个小节是独立的小版块，详情页与导出图都按小节各放一张卡；
 * 不以 `## ` 开头的开头段落（若有）单独作为一段。
 */
internal fun String.toNoteSections(): List<String> {
    if (isBlank()) return emptyList()
    val sections = mutableListOf<String>()
    val current = StringBuilder()
    fun flush() {
        val text = current.toString().trim()
        if (text.isNotEmpty()) sections += text
        current.clear()
    }
    for (line in lineSequence()) {
        if (line.startsWith("## ") && current.isNotBlank()) flush()
        if (current.isNotEmpty()) current.append('\n')
        current.append(line)
    }
    flush()
    return sections
}

/**
 * 基础信息的五个固定属性。体力 50、冷却 7 秒是基准值，详情页据此决定两张卡要不要
 * 换强调底色；判断放在展示值上（[isSpecialHealth] / [isSpecialCooldown]），
 * 食神谱开关把数值改掉后底色会跟着变。
 *
 * 耗能跟着形态走，展示位置在基础信息卡的表尾；其余四个各自成卡。
 */
internal class CardProfile(
    /** 体力，多形态用「/」分隔（如「50/250」）。 */
    val health: String,
    /** 冷却时间，原文；「可强化」「技能可提升」这类非数字值原样保留。 */
    val cooldown: String,
    val category: String,
    val energy: String,
    /** 作为副卡：好卡 / 中卡 / 差卡。 */
    val subCard: String,
)

/**
 * 旋转喷壶类 6 张卡的星级表提醒：星级数据都是一轮攻击的总伤害，旋转圈数不影响总伤害。
 *
 * 六张卡的 [DefenseCard.starTableWarning] 共用这一句（详见各卡片文件）。
 */
internal const val RotatingKettleStarTableWarning = "数据均为卡片一轮攻击所造成的总伤害，无需考虑旋转圈数问题！"

/**
 * 一张防御卡的完整数据。
 *
 * 这里刻意用接口而不是抽象类：379 张卡的计算方式各不相同，没有任何一行实现值得共享；
 * 接口只负责让详情页、目录页、增幅索引能把它们放进同一个列表。
 */
internal interface DefenseCard {
    /** 图片 id，跨进程稳定的标识。 */
    val id: String

    val kind: CardKind

    /** 各形态，第一个是不转 / 初级融合。 */
    val forms: List<CardForm>

    val profile: CardProfile

    /** 星级数据块。 */
    val blocks: List<StatBlock>

    /**
     * 融合卡专属的品阶数据；null 表示这张卡没有品阶数据（普通卡、金卡都没有）。
     *
     * 品阶的附加倍率参与「售后服务」里的计算，星级表要叠上它选出来的加值。
     */
    val fusion: CardFusion? get() = null

    /** 品阶数据块：融合卡由 [fusion] 生成「各种数据」里的品阶表；为空表示不展示这一节。 */
    val tiers: List<StatBlock> get() = fusion?.tiers.orEmpty()

    /** 技能数据；不支持技能时取值 [CardSkill.Unsupported]。 */
    val skill: CardSkill

    /** 分解兑换数据；null 表示这张卡没有这组数据。 */
    val decompose: CardDecompose?

    /**
     * 转职凭证，普通卡专属；为空表示卡片数据里凭证一栏写「无」——
     * 不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
     */
    val certificates: List<TransferCertificate>

    /** 人话解释；为空表示不展示这一节。 */
    val traits: List<CardTrait>

    /** 能增幅这张卡的食神谱；为空表示不展示这一节。 */
    val cookeries: List<CardCookery>

    /**
     * 图鉴加成，一条一行原文，格式为「加成，激活条件」，
     * 如「增幅倍率提升0.1，星座卡收集点≥42可激活」。
     *
     * 详情页不铺开，只作为「参与计算」弹层里的开关项。
     */
    val collections: List<String>

    /**
     * 图鉴加成的开关样式（目前只有水瓶座精灵用）；null 表示用默认样式。
     *
     * [CardCollectionSwitch.enabled] 为 false 时，售后服务里的图鉴开关固定禁用，
     * 标题与摘要换成数据里写的不可用文案，也不参与任何计算。
     */
    val collectionSwitch: CardCollectionSwitch? get() = null

    /**
     * 真爱结晶（只有部分增幅卡有）；null 表示这张卡没有结晶。
     *
     * 结晶的增幅倍率参与「售后服务」里的计算，星级倍率表要叠上它选出来的加值。
     */
    val crystal: CardCrystal? get() = null

    /**
     * 售后服务里的独立开关小节（如阿斯特神使的「四转攻击力提升」）；null 表示没有这一节。
     *
     * 打开后把 [CardAmplifyToggle.bonus] 直接加到星级倍率表每一格上，与食神谱、结晶同一口径。
     */
    val amplifyToggle: CardAmplifyToggle? get() = null

    /**
     * 售后服务里的档位增幅开关（欧若拉神使的跨行增幅、弗雷神使与塔利亚神使的叠加增幅、
     * 里格神使 / 赫斯提亚神使 / 雪球兔的叠加增幅）；null 表示没有这一节。
     *
     * 拐卡（欧若拉 / 弗雷 / 塔利亚）只在作为拐卡、且长按选中的是 [CardCrossRowBoost.stage] 形态时
     * 出现在嵌套的售后服务里：打开取 [CardCrossRowBoost.boostedRow] 那一行，关闭取
     * [CardCrossRowBoost.baseRow]。开关状态存在槽位选择（[AmplifierPick.crossRowBoost]）里。
     * 攻击卡（里格神使 / 赫斯提亚神使 / 雪球兔）则在自卡的售后服务里出现：打开后只给
     * [CardCrossRowBoost.attackLabel] 那一列（由 [CardCrossRowBoost.baseRow] 乘倍率而来）
     * 乘 [CardCrossRowBoost.attackMultiplier]，列本身常驻展示；
     * 开关状态存在 [CardServiceConfig.crossRowBoost] 里。
     */
    val crossRowBoost: CardCrossRowBoost? get() = null

    /**
     * 售后服务里的「叠加增幅」滑杆小节（目前只有元气牛）；null 表示没有这一节。
     *
     * 场上每多 1 只同类卡伤害提升一次，11 只时到 2 倍封顶，星级表攻击力行与增幅攻击力列
     * 都乘系数。滑杆只给游戏内可能放不满的卡用；一定会放满的自身叠加改用开关
     * （[CardCrossRowBoost]）。系数见 [CardStackAmplify.scaleAt]；选出来的只数存在
     * [CardServiceConfig.stackCount] 里。
     */
    val stackAmplify: CardStackAmplify? get() = null

    /**
     * 附加说明（Markdown）：第一个以 🤔 开头的小节起的全部内容。
     *
     * 每个小节都保留为 `## ` 标题行（emoji 已去掉），正文里的 emoji 与 `**` 粗体标记保留；
     * 详情页与导出图按小节各放一张卡直接展示（见 [toNoteSections]）；
     * 空串表示不展示这一节。图鉴加成不在这里，留给「各种数据」版块。
     */
    val notes: String

    /**
     * 劝退提示：明确不建议使用这张卡的提醒，支持 `**重点**` 行内加粗，不按完整 Markdown 写。
     *
     * 详情页放在「基本资料」最顶部，用警告卡（淡粉底 + 亮红字）展示：
     * 标题默认用 [warningTitle]（「劝退提示」），这里的内容作摘要；空串表示这张卡没有劝退提示。
     * 它不混进 [notes]，免得用户只看小贴士时漏掉。
     */
    val warning: String get() = ""

    /**
     * 警告卡标题，默认「劝退提示」；需要换标题的提示（如绝版卡的「温馨提示」）才覆盖。
     */
    val warningTitle: String get() = "劝退提示"

    /**
     * 星级表的醒目标注：插在「星级数据」小节标题与表格之间，用警告卡（淡粉底 + 亮红字）展示。
     *
     * 旋转喷壶类 6 张卡的星级数据都是一轮攻击的总伤害（旋转圈数不影响总伤害），
     * 特别提示 / 附加说明统一写成「数据均为卡片一轮攻击所造成的总伤害，无需考虑旋转圈数问题！」；
     * null 表示这张卡的星级表不需要提醒。
     */
    val starTableWarning: String? get() = null

    /**
     * 相关卡片：合成关系的两个方向。
     *
     * 金卡页列出两张原材料（默认二转名 + 二转卡图，少数金卡锁的是一转，如忒提丝神使）；
     * 原材料页反过来只有一张金卡（不转名 + 不转卡图）。金卡对应关系
     * 记在原材料那一行，两边分别用 [relatedMaterials] / [relatedGoldenCard] 拼出来，
     * 展示形态与文案都只在那处定。融合卡与它的材料卡之间用 [relatedFusionMaterials] /
     * [relatedFusionCard] 互列，两边都写材料参与的融合阶段（「参与初级融合」这类）。
     *
     * 覆盖时必须写成 getter：金卡与原材料互相引用，写成初始化值会在 object 初始化时互相触发。
     */
    val relatedCards: List<RelatedCard> get() = emptyList()

    /**
     * 固定单朵火苗产量（储能产火卡专属，目前只有烈火虎）：35 这类不随星级变化的单值。
     *
     * 常规产火卡的单值由技能表「一轮产量 ÷ 朵数」反推，不需要这个字段；
     * 储能产火卡没有产量技能行，人话解释里的「单朵XX」靠它参与产火增幅计算
     * （[amplifiedSingleValue]）。null 表示这张卡没有固定单朵值。
     */
    val productionSingle: Double? get() = null

    /**
     * 固定形态攻击力（不随星级成长的卡专属，目前只有导弹蛇）：按形态顺序（不转 / 一转 / 二转）
     * 列出各形态的基础攻击力，如 900 / 1200 / 1200，每个星级都一样。
     *
     * 这类卡的星级表只放攻击间隔、不列攻击力行（[attackSeries] 因此不出增幅攻击力列）；
     * 人话解释里的「攻击力」条目靠它参与攻击力计算：详情页与导出图按当前售后服务
     * （[AttackInputs]）逐形态算增幅攻击力（[amplifiedFixedAttack]）替换原文。
     * null 表示这张卡没有固定形态攻击力。
     */
    val fixedAttack: List<Double>? get() = null

    /**
     * 固定倍率增幅（目前只有防萤草灯笼二转）：有这一项的卡不必在星级表里挂倍率块，
     * 作为增幅卡时按 [FixedAmplifier.value] 固定计算、不看星级。
     *
     * 分组校验（[AmplifierCards]）与产能槽（[productionSlot]）按它放行，并只列生效形态；
     * 界面选中它时隐藏拐卡星级卡片、不接长按售后服务。null 表示这张卡没有固定倍率增幅。
     */
    val fixedAmplifier: FixedAmplifier? get() = null

    /** 可用增幅来源，一行 = 一个互斥类别。 */
    val amplifierSlots: List<AmplifierSlot>

    /**
     * 金卡援护数据（金卡专属，目前只有阿瑞斯神使有）；null 表示没有这一节。
     *
     * 援护加值在游戏里直接加在总攻击力上（[AttackFactors.goldenSupport]），但取决于两张材料卡
     * 各自的技能等级：售后服务里两卡各一把滑杆，拖到几级就取几级的加值，完整数据表不铺给用户看。
     */
    val goldenSupport: CardGoldenSupport? get() = null

    /**
     * 这张卡子弹的攻击路线；为空表示不做攻击力计算，「各种数据」里不出现这一节。
     *
     * 水管类只有前后两路（[AttackRoutes.ForwardBack]），一路吃平射增幅；四方向卡把水平（前后）
     * 与垂直（左右）拆成两路（[AttackRoutes.FourDirection]）：水平吃平射、垂直不吃；
     * 五向卡的水平方向同时吃五向与平射，其余方向只吃五向（[AttackRoutes.FiveWay]）。
     * 海星类（五向斜射）不分方向，五向 / 反弹 / 全能对五个方向全部有效（[AttackRoutes.SeaStarFiveWay]）；
     * 猪猪料理机例外：背向子弹能过火且数值单独一行，两行各配一路（[AttackRoutes.SeaStarBackward]）。
     */
    val attackRoutes: List<AttackRoute> get() = emptyList()

    /**
     * 「承载」数据（国王小笼包 / 三向国王小笼包专属）；null 表示这张卡没有这一节。
     *
     * 游戏里把（三向）小笼包直接放进国王体内，单发攻击力 = 自身攻击力 + 所有填入里面的
     * 最大攻击力。被承载卡吃不到拐卡增幅，售后服务里选它的星级与非拐卡增幅，
     * 算出来的总攻击力在增幅攻击力之后整体加上（见 [CardCarry]）。
     */
    val carry: CardCarry? get() = null

    /** 不转 / 初级融合的名字，页面标题用它。 */
    val primaryName: String get() = forms.first().name

    /** 二转形态（金卡页的相关卡片用它展示二转名与二转卡图）；没有二转的卡退回第一个形态。 */
    val secondForm: CardForm get() = forms.firstOrNull { it.stage == CardStage.Second } ?: forms.first()
}

/**
 * 相关卡片的一条：指向哪张卡、用哪个形态展示、下面那句说明。
 *
 * 金卡页与原材料页的方向不同：金卡列两张原材料（默认二转形态），原材料反过来列它合成的那张
 * 金卡（不转形态）。形态与文案都由 [relatedMaterials] / [relatedGoldenCard] 定，界面只按条目渲染。
 */
internal class RelatedCard(
    /** 要跳转过去的那张卡。 */
    val card: DefenseCard,
    /** 展示名与卡图用的形态。 */
    val form: CardForm,
    /** 这一行的小字说明。 */
    val summary: String,
)

/** 金卡页的两张原材料：默认用二转形态展示。 */
internal fun relatedMaterials(vararg materials: DefenseCard): List<RelatedCard> =
    relatedMaterials(*materials.map { it to it.secondForm }.toTypedArray())

/**
 * 指定形态的原材料：少数金卡合成时锁的不是二转。
 *
 * 忒提丝神使出卡时樱桃反弹布丁还没开放二转，游戏直接拿一转「节能反弹布丁」合的，
 * 之后也没再改，所以这张金卡的两条原材料要逐张指定形态。文案与默认口径一致。
 */
internal fun relatedMaterials(vararg materials: Pair<DefenseCard, CardForm>): List<RelatedCard> =
    materials.map { (card, form) -> RelatedCard(card, form, "此卡片是合成本金卡的必要素材") }

/** 原材料页合成出的那张金卡：用不转形态展示。 */
internal fun relatedGoldenCard(golden: DefenseCard): List<RelatedCard> =
    listOf(RelatedCard(golden, golden.forms.first(), "本卡片是合成此金卡的必要素材"))

/**
 * 融合卡页的合成材料：默认用二转形态展示（与金卡页一致），[stage] 写这张材料参与的融合阶段，
 * 文案统一写「参与初级融合」这类。
 *
 * 雪芭煮蛋器的四张材料里，强袭煮蛋器与水果雪芭投手参与初级融合、铁板臭豆腐投手参与深度融合、
 * 终结者酒架参与灵魂融合；材料卡页再用 [relatedFusionCard] 反向列出同一个阶段。
 * 同一张卡参与多个阶段时只出一条（如机枪咖啡杯的骨瓷咖啡杯既是初级又是灵魂材料），
 * 文案合并成「参与初级融合和灵魂融合」。
 */
internal fun relatedFusionMaterials(vararg materials: Pair<DefenseCard, CardStage>): List<RelatedCard> =
    materials.groupBy { it.first }.map { (card, stages) ->
        val labels = stages.map { it.second }.distinct()
        RelatedCard(card, card.secondForm, "参与${labels.joinToString("和") { it.label }}")
    }

/**
 * 材料卡页的融合卡入口：融合卡用 [stage] 对应的形态展示（初级 / 深度 / 灵魂融合），
 * 文案与融合卡页一致，两个方向对得上。
 *
 * 同一张材料卡对应多个名字不同的融合结果时（咖啡杯的「机枪咖啡杯」与「三叠咖啡杯」），
 * 按名字在调用处各列一条，不合并：合并只用于同一张融合卡里的多阶段材料
 * （见 [relatedFusionMaterials]）。
 */
internal fun relatedFusionCard(fusion: DefenseCard, stage: CardStage): List<RelatedCard> {
    val form = fusion.forms.firstOrNull { it.stage == stage } ?: fusion.forms.first()
    return listOf(RelatedCard(fusion, form, "参与${stage.label}"))
}
