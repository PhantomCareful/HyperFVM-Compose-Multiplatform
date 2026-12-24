package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 星级。游戏内 [Max] / [Ultra] 分别叫 Max 级、Ultra 级，从数据角度看就是第 17、18 级，
 * 所以下标直接取枚举序号，星级表按 19 格存。
 *
 * 目前只有部分金卡开放了这两级，其余卡片在这两格上留 [StatValue.Missing] 占位，
 * 等游戏后续开放时补数据即可，不用改结构。
 */
internal enum class StarLevel(val label: String) {
    S0("0"), S1("1"), S2("2"), S3("3"), S4("4"), S5("5"), S6("6"), S7("7"), S8("8"),
    S9("9"), S10("10"), S11("11"), S12("12"), S13("13"), S14("14"), S15("15"), S16("16"),
    Max("Max"), Ultra("Ultra");

    /** 在星级表里的下标，0~18。 */
    val index: Int get() = ordinal

    /** 状态行里的一档写法：0~16 写「Lv0」，Max / Ultra 直接写档位名。 */
    val starText: String get() = if (ordinal <= S16.ordinal) "Lv$label" else label

    companion object {
        /** 常规可强化的 0~16 星，界面上的星级选择器用它。 */
        val Standard: List<StarLevel> = entries.filter { it.ordinal <= S16.ordinal }

        /** 星级表固定长度：0~16 + Max + Ultra。 */
        const val Count = 19

        fun of(index: Int): StarLevel = entries[index.coerceIn(0, entries.lastIndex)]
    }
}

/** 数值单位，只用于展示与时序换算，不参与增幅运算。 */
internal enum class StatUnit { Plain, Seconds, Percent, Times }

/**
 * 属性类别。这是「能不能算」的分界线：归入 [Other] 的属性一律不参与任何增幅，
 * 后续发现某项需要参与运算时，把它移出 [Other] 即可。
 */
internal enum class StatKind(val label: String, val unit: StatUnit) {
    Attack("攻击力", StatUnit.Plain),
    Health("体力", StatUnit.Plain),
    Amplify("增幅倍率", StatUnit.Times),
    Cooldown("冷却时间", StatUnit.Seconds),
    AttackInterval("攻击间隔", StatUnit.Seconds),
    FireRate("产火间隔", StatUnit.Seconds),
    FireValue("火苗单值", StatUnit.Plain),
    /** 反弹类卡的附加伤害：固定加值，参与攻击力公式外层的「反弹」一项。 */
    Rebound("反弹附伤", StatUnit.Plain),
    Other("其他", StatUnit.Plain),
}

/**
 * 一格数据。原始数据里同一个单元格混着数字、"∞"、"拉完了"、空串与 "null"，
 * 这里分三态收口：能算的进 [Num]，只展示的进 [Text]，没有数据的进 [Missing]。
 */
internal sealed interface StatValue {
    data class Num(val value: Double) : StatValue

    data class Text(val text: String) : StatValue

    data object Missing : StatValue
}

/**
 * 棉花糖在场上的最长存活时间（分钟）：「承受时长」折算结果的上限。
 *
 * 承载卡的附加说明写「作为棉花糖使用时，在场上 20 分钟后自动销毁」，
 * 所以体力堆得再高，承受时长也只显示到 20 分钟。
 */
internal const val CottonLifetimeMinutes = 20.0

/**
 * 属性行：一整条星级曲线。
 *
 * [label] 只用于展示（如「不转攻击力」），[kind] 才决定参与哪种运算。
 * 同一个 Block 内可以有多行同类属性（如「不转攻击力」「二转攻击力」都算攻击力），
 * 计算时这些行同时参与。
 */
internal class StatRow(
    val label: String,
    val kind: StatKind,
    /**
     * 逐级数据，缺数据的格填 [StatValue.Missing]。
     *
     * 星级表由 [stars] / [texts] 补齐 [StarLevel.Count] 格；品阶表（[CardFusion]）
     * 按融合卡自己的品阶数走（目前 I~XVI 共 16 格），所以这里不锁死长度。
     */
    val values: List<StatValue>,
    /**
     * 游戏内强制归零的上限：这一行倍率大于 [cap] 时按 0 展示。
     *
     * 火盆的附加说明说「倍率大于 3.2/3.2/3.52 会被强制修正为0」，对应
     * 不转行 3.2、二转行 3.52；金牛座是 6 / 7.2001。null 表示没有这条规则。
     */
    val cap: Double? = null,
    /**
     * 这一行是同一张卡的几份叠加（终转叠加一次 = 2 份、叠加两次 = 3 份）。
     *
     * [values] 里已经是叠加后的总和；售后服务算出的增幅加值要按份数逐份加，
     * 相当于「先把每份的增幅算完，再相加」：[copies] 用来补这个差额。
     */
    val copies: Int = 1,
    /**
     * 这一行体力吃产品阶里哪一路附加（木盘 / 棉花），null 表示不吃。
     *
     * 目前只有承载类融合卡「葡萄味软糖」用得上：它的品阶表分深度融合、灵魂融合
     * 各给一次木盘体力与棉花体力附加，选中的档位在星级表的对应体力行上现算
     * （[CardFusion.healthAt]）。同一块「体力」表里的两行各标各的路，互不影响。
     */
    val fusionHealth: FusionHealthKind? = null,
    /**
     * 把棉花体力折算成承受时长时每秒消耗的体力（岩浆 / 海底 10、毒气 100），null 表示这行不做折算。
     *
     * 承载卡的「承受时长」本来就是从棉花体力算出来的（体力 ÷ 每秒伤害，上限
     * [CottonLifetimeMinutes] 分钟），葡萄味软糖的品阶附加把棉花体力抬高后，时长跟着现算；
     * [values] 里保留原值当底稿。
     */
    val healthDrainPerSecond: Double? = null,
    /**
     * 这一行攻击力直接吃品阶的不分行附加攻击力（目前只有脆心死神大炮的「物理伤害」行）。
     *
     * 脆心死神大炮没有攻击路线、不出「增幅攻击力」列，品阶三段的附加攻击力由
     * [CardFusion.singleAttackAt] 按开关与档位现算，再按攻击力公式吃真爱结晶与战旗马
     * 全能增幅（[fusionAttackFinal]），最终值加在星级表这一行的每一格上
     * （buildColumns 的 fusionAttackBonus）。
     */
    val fusionAttack: Boolean = false,
    /**
     * 这一行在展示时还要叠加哪一段品阶附加（纯加值，不走攻击力公式）。
     *
     * 目前只有麻辣负离子面包用得上：星级表的「链接攻击力」行叠灵魂融合的链接附加攻击力
     * （[FusionEffect.SoulLinkAttack]）；品阶表的「电流攻击力」行同样标上
     * [FusionEffect.SoulCurrentAttack]，选中的档位在表格里直接加在原始值上，
     * 不乘任何倍率、不吃战旗马增幅（[buildColumns] 的 fusionRowBonus）。
     */
    val fusionBonus: FusionEffect? = null,
    /**
     * 这一行是品阶表里按完整攻击力公式现算的攻击力行（目前只有火炉菠萝面包的「攻击力 / 灵魂融合」行）。
     *
     * 这一行的原始数值就是品阶附加攻击力，直接进攻击力公式的品阶附加项（基础攻击力为 0），
     * 再按 `DefenseCard.attackRoutes` 吃食神谱 / 结晶 / 图鉴 / 金卡援护与拐卡倍率、反弹、全能增幅；
     * 每一档品阶各用自己的原始值现算，结果直接替代格子里原本的原始数值
     * （[buildColumns] 的 fusionTierAttack）。
     */
    val fusionTierAttack: Boolean = false,
    /**
     * 数值的展示单位，默认跟随 [kind]。
     *
     * 「准备时间」归入 [StatKind.Other] 不吃冷却减免，但数值以秒计，单独标 [StatUnit.Seconds]，
     * 展示时在值后补「秒」；承载卡「承受时长」以分钟计（[StatBlock.unit] 写「单位为分钟」），
     * 保持 [StatUnit.Plain]。
     */
    val valueUnit: StatUnit = kind.unit,
) {
    init {
        require(values.isNotEmpty()) { "「$label」至少要有 1 格数据" }
    }

    /** 按等级下标取这一格；星级表的下标即 [StarLevel.index]，品阶表从 0（品阶 I）开始。 */
    fun valueAt(index: Int): StatValue = values[index]
}

/**
 * 数据块：一个 SmallTitle 下的整张表。
 *
 * [title] 就是表头标题（如「增幅倍率(不转、二转)」「体力」）。
 * 能量喵这种一卡多类别的卡会有多个 Block：平射倍率、投手倍率、体力，
 * 前两个用 [amplifierCategory] 标明这条倍率属于哪个增幅类别。
 */
internal class StatBlock(
    val title: String,
    val kind: StatKind,
    val rows: List<StatRow>,
    /**
     * 仅增幅类 Block 需要：倍率落在哪个增幅类别上（反弹块填 [AmplifierCategory.Rebound]）。
     *
     * 类别有时只写到「子弹类增幅」这一层（如坩埚蛇），推不出具体类别，
     * 这时留 null：该块照常展示，但不进攻击力计算。
     */
    val amplifierCategory: AmplifierCategory? = null,
    /**
     * 表头的第三行：单位说明（承载卡的「承受时长」写「单位为分钟」）。
     *
     * 为空时表头照旧一两行；非空时整张表加高到三行，PAD 布局拼成
     * 「承受时长（不转·岩浆/海底，单位为分钟）」一行。
     */
    val unit: String = "",
)

/** 星级表构造辅助：只写有值的格子，剩余自动补 [StatValue.Missing]。 */
internal fun stars(vararg values: Double?): List<StatValue> {
    val filled = values.map { if (it == null) StatValue.Missing else StatValue.Num(it) }
    require(filled.size <= StarLevel.Count) { "星级数据最多 ${StarLevel.Count} 格，实际 ${filled.size} 格" }
    return filled + List(StarLevel.Count - filled.size) { StatValue.Missing }
}

/** 星级表构造辅助：整行都是非数值文案（用于彩蛋卡）。 */
internal fun texts(vararg values: String): List<StatValue> {
    val filled = values.map { if (it.isEmpty()) StatValue.Missing else StatValue.Text(it) }
    require(filled.size <= StarLevel.Count) { "星级数据最多 ${StarLevel.Count} 格，实际 ${filled.size} 格" }
    return filled + List(StarLevel.Count - filled.size) { StatValue.Missing }
}

/**
 * 技能表构造辅助：Lv0 ~ Lv8 共 9 格，允许只写前几格，剩余补 [StatValue.Missing]。
 *
 * 与 [stars] 的区别只在长度：星级表固定 19 格，技能表固定 [CardSkill.LevelCount] 格。
 */
internal fun skillValues(vararg values: Double?): List<StatValue> {
    val filled = values.map { if (it == null) StatValue.Missing else StatValue.Num(it) }
    require(filled.size <= CardSkill.LevelCount) {
        "技能数据最多 ${CardSkill.LevelCount} 格，实际 ${filled.size} 格"
    }
    return filled + List(CardSkill.LevelCount - filled.size) { StatValue.Missing }
}
