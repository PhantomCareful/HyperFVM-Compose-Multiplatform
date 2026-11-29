package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 融合卡专属的品阶数据（CSV 的 `star_fusion` 那一套表）。
 *
 * 品阶从 I 到 XVIII：`star_fusion_1..16` 对应 I~XVI，`star_fusion_M` / `star_fusion_U`
 * 对应 XVII / XVIII——这两个等级还没有卡片开放，CSV 里也全是空值，所以每列只存前 16 级。
 * CSV 的「附加倍率总和」是初级 + 灵魂相加的结果（Java 版没写计算才手动补的），
 * 不单独迁移，界面上按当前开关与品阶现算。
 *
 * 每张融合卡的品阶表都由若干 [FusionSeries] 组成：行数、大标题与数值单位各卡不同
 * （刺梨烧烤盘是附加倍率与深度寒气，雪芭煮蛋器是定身概率 / 定身时间 / 毒气伤害 / 附加攻击力）。
 * 其中带 [FusionEffect] 的几行参与「售后服务」里的计算：初级 / 灵魂附加倍率按开关与滑杆
 * 选出这一档后相加，加在星级数据的增幅倍率表上；灵魂融合的附加攻击力进攻击力公式的
 * 「品阶附加攻击力」；其余行（深度寒气、定身、毒气伤害）只展示，不参与任何运算。
 */
internal class CardFusion(
    /** 品阶表的各行数据，顺序即页面上的展示顺序。 */
    private val series: List<FusionSeries>,
) {
    init {
        require(series.isNotEmpty()) { "品阶数据至少要有一行" }
        val levels = series.maxOf { it.values.size }
        require(series.all { it.values.size == levels }) {
            "品阶数据必须逐列等长：${series.joinToString { "${it.title} ${it.values.size} 格" }}"
        }
        val effects = series.mapNotNull { it.effect }
        require(effects.distinct().size == effects.size) { "同一段计算只能对应一行品阶数据：$effects" }
        require(series.all { row -> row.effect == null || row.values.all { it is StatValue.Num } }) {
            "参与计算的品阶行必须是数字：${series.filter { it.effect != null }.map { it.title }}"
        }
    }

    /** 当前可选的最高品阶：滑杆只到 XVI（XVII / XVIII 还没开放）。 */
    val maxLevel: Int = series.maxOf { it.values.size }

    /** 品阶表：按大标题分块，同一块的几行共用一张表。 */
    val tiers: List<StatBlock> = series
        .groupBy { it.title }
        .map { (title, rows) ->
            StatBlock(
                title = title,
                kind = rows.first().kind,
                rows = rows.map { StatRow(it.label, it.kind, it.values) },
            )
        }

    private val primaryAmplify: List<Double>? = series.numbersOf(FusionEffect.PrimaryAmplify)
    private val soulAmplify: List<Double>? = series.numbersOf(FusionEffect.SoulAmplify)
    private val soulAttack: List<Double>? = series.numbersOf(FusionEffect.SoulAttack)

    /** 品阶表里有没有初级 / 灵魂附加倍率：决定「售后服务」里出哪几个开关。 */
    val hasPrimaryAmplify: Boolean get() = primaryAmplify != null
    val hasSoulAmplify: Boolean get() = soulAmplify != null
    val hasSoulAttack: Boolean get() = soulAttack != null

    /** 当前选择下实际生效的附加倍率：初级没开是 0，灵魂没开只算初级那一段。 */
    fun amplifyAt(selection: FusionSelection): Double {
        val primary = primaryAmplify ?: return 0.0
        if (!selection.primaryEnabled) return 0.0
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return primary[index] + if (selection.soulEnabled) soulAmplify?.get(index) ?: 0.0 else 0.0
    }

    /**
     * 当前选择下灵魂融合的品阶附加攻击力：没开灵魂融合、或品阶表里没有这一栏时是 0。
     *
     * 它按攻击力公式加在基础攻击力上（[AttackFactors.tierBonus]），在食神谱 / 结晶 /
     * 图鉴的乘法之前生效。
     */
    fun attackAt(selection: FusionSelection): Double {
        val attack = soulAttack ?: return 0.0
        if (!selection.soulEnabled) return 0.0
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return attack[index]
    }
}

/**
 * 品阶表里的一行：大标题、行标签、逐级数值，以及它在「售后服务」里参与哪一段计算。
 *
 * [title] 是表格的大标题（「定身概率」）；[label] 是行标签，与大标题相同时表头只写大标题，
 * 只写融合形态（「初级融合」）时表格把它当小标题写在大标题下面——
 * 品阶表「定身概率 · 初级融合」的两行表头就来自这里。
 */
internal class FusionSeries(
    /** 大标题（「定身概率」「附加倍率」）；同一标题的连续几行共用一张表。 */
    val title: String,
    /** 行标签；与大标题相同时表头只写大标题。 */
    val label: String = title,
    val kind: StatKind,
    /** 逐级数值，index 0 对应品阶 I；各列必须等长（目前 I~XVI 共 16 格）。 */
    val values: List<StatValue>,
    /** 这一行参与哪一段计算；null 表示只展示。 */
    val effect: FusionEffect? = null,
)

/** 品阶数据参与「售后服务」计算的几段：两个附加倍率与灵魂融合的附加攻击力。 */
internal enum class FusionEffect {
    /** 初级融合附加倍率：叠到星级表的增幅倍率上。 */
    PrimaryAmplify,

    /** 灵魂融合附加倍率：在初级之上再叠一份。 */
    SoulAmplify,

    /** 灵魂融合附加攻击力：进攻击力公式的「品阶附加攻击力」。 */
    SoulAttack,
}

/** 品阶表的数字行：逐级数值直接按数字展示。 */
internal fun fusionNumbers(vararg values: Double): List<StatValue> = values.map { StatValue.Num(it) }

/** 品阶表的百分比行：逐级数值写成「5%」这样的文本，表格原样展示。 */
internal fun fusionPercents(vararg values: Double): List<StatValue> =
    values.map { StatValue.Text("${formatStatNumber(it)}%") }

/** 取某一计算段的逐级数值；这张卡的品阶表没有这一栏时为 null。 */
private fun List<FusionSeries>.numbersOf(effect: FusionEffect): List<Double>? =
    firstOrNull { it.effect == effect }?.values?.map { (it as StatValue.Num).value }

/**
 * 「售后服务」品阶小节的开关与滑杆状态。
 *
 * 默认两个开关全关；打开初级融合后灵魂开关与滑杆才出现，滑杆默认停在 I 级。
 * 没有初级附加倍率的卡（雪芭煮蛋器）由灵魂开关直接当闸门，打开后才出滑杆。
 * 关掉闸门时整段收起并回到默认值，再次打开仍从 I 级开始。
 */
internal data class FusionSelection(
    val primaryEnabled: Boolean = false,
    val soulEnabled: Boolean = false,
    /** 滑杆位置：1 对应品阶 I，16 对应品阶 XVI。 */
    val level: Int = 1,
)

/** 品阶的罗马数字写法（I~XVIII）：滑杆的当前档位与品阶徽章的无障碍描述都用它。 */
internal fun tierNumeral(level: Int): String = TierNumerals.getOrElse(level - 1) { level.toString() }

private val TierNumerals = listOf(
    "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X",
    "XI", "XII", "XIII", "XIV", "XV", "XVI", "XVII", "XVIII",
)
