package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 融合卡专属的品阶数据。
 *
 * 品阶从 I 到 XVIII：原始数据里 I~XVI 对应前 16 级，XVII / XVIII 对应 M / U——
 * 这两个等级还没有卡片开放，也全是空值，所以每列只存前 16 级。
 * 「附加倍率总和」是初级 + 灵魂相加的结果，
 * 不单独存储，界面上按当前开关与品阶现算；葡萄味软糖的「木盘总附加 / 棉花总附加」同理。
 *
 * 每张融合卡的品阶表都由若干 [FusionSeries] 组成：行数、大标题与数值单位各卡不同
 * （刺梨烧烤盘是附加倍率与深度寒气，雪芭煮蛋器是定身概率 / 定身时间 / 毒气伤害 / 附加攻击力，
 * 葡萄味软糖是泡泡时间与深度融合 / 灵魂融合两段体力附加，仙人球海星刺身是初级 / 灵魂附加攻击力
 * 与深度溅射伤害）。
 * 其中带 [FusionEffect] 的几行参与「售后服务」里的计算：初级 / 灵魂附加倍率按开关与滑杆
 * 选出这一档后相加，加在星级数据的增幅倍率表上；灵魂融合的附加攻击力进攻击力公式的
 * 「品阶附加攻击力」；初级 / 深度 / 灵魂三段按行附加攻击力（热狗耗油双菇对地 / 对空、
 * 机枪咖啡杯与仙人球海星刺身只有一行攻击力、子母三线酒架只有深度融合一段）加在对应行的
 * 基础攻击力上，不分行合计见 [singleAttackAt]（脆心死神大炮没有攻击路线，把合计按攻击力公式
 * 算在星级表的「物理伤害」行上，吃真爱结晶与战旗马全能增幅，见 [StatRow.fusionAttack]）；
 * 火炉菠萝面包只有灵魂段的不分行附加攻击力，星级表不单列攻击力行，该行原始值直接按完整
 * 攻击力公式作用在品阶表的「攻击力 / 灵魂融合」行上（[FusionSeries.fusionTierAttack] /
 * [StatRow.fusionTierAttack]），没有品阶开关与滑杆，售后服务与导出图都不出品阶小节
 * （[hasServiceItems] 为 false，品阶攻击力行在品阶表里常驻现算）；
 * 灵魂融合的链接 / 电流附加攻击力（[FusionEffect.SoulLinkAttack] / [FusionEffect.SoulCurrentAttack]）
 * 同样按开关与滑杆选档，但不进攻击力公式，直接作为纯加值叠在星级表「链接攻击力」与
 * 品阶表「电流攻击力」行上（[StatRow.fusionBonus]，麻辣负离子面包）；深度融合 / 灵魂融合的附加体力
 * 按 [FusionHealthKind] 加在星级表的体力列上；
 * 其余行（深度寒气、定身、毒气伤害、泡泡时间、溅射伤害、爆炸伤害 / 爆炸周期）只展示，
 * 不参与任何运算。
 *
 * [tips] 是品阶小节下方的提示文案（脆心死神大炮用它说明附加攻击力的口径），
 * 展示在售后服务「品阶」的品阶卡下面，导出图同样打印。
 */
internal class CardFusion(
    /** 品阶表的各行数据，顺序即页面上的展示顺序。 */
    private val series: List<FusionSeries>,
    /** 品阶小节下方的提示文案；null 表示品阶小节不挂提示卡。 */
    val tips: String? = null,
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
        require(series.all { it.bonusEffect == null || it.bonusEffect in effects }) {
            "承接品阶附加的行必须先有对应的计算段：${series.filter { it.bonusEffect != null && it.bonusEffect !in effects }.map { it.title }}"
        }
        require(series.all { row ->
            !row.fusionTierAttack ||
                (row.kind == StatKind.Attack && row.values.all { it is StatValue.Num })
        }) {
            "按攻击力公式现算的品阶行必须是数值型攻击力行：${series.filter { it.fusionTierAttack }.map { it.title }}"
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
                rows = rows.map {
                    StatRow(
                        label = it.label,
                        kind = it.kind,
                        values = it.values,
                        fusionBonus = it.bonusEffect,
                        fusionTierAttack = it.fusionTierAttack,
                    )
                },
            )
        }

    /**
     * 品阶数据在「售后服务」里有没有可调的开关 / 滑杆项：决定售后服务与导出图要不要出品阶小节。
     *
     * 火炉菠萝面包的品阶只有「攻击力 / 灵魂融合」一行按完整攻击力公式直接作用在品阶表上
     * （[FusionSeries.fusionTierAttack]），没有档位开关或滑杆可调，售后服务里整段不出品阶；
     * 其余融合卡都至少有一段按开关 / 滑杆调档的附加，照常出品阶卡。
     */
    val hasServiceItems: Boolean get() = series.any { it.effect != null && !it.fusionTierAttack }

    /**
     * 品阶表里有没有按完整攻击力公式现算的行（[FusionSeries.fusionTierAttack]，火炉菠萝面包的
     * 「攻击力 / 灵魂融合」）：这类卡即使没有攻击路线，攻击力也会吃到总攻击力上的全部增幅
     * （如副武器增伤宝石，见 [DefenseCard.affectsWeaponGemCalculation]）。
     */
    val usesAttackFormula: Boolean get() = series.any { it.fusionTierAttack }

    private val primaryAmplify: List<Double>? = series.numbersOf(FusionEffect.PrimaryAmplify)
    private val primaryGroundAttack: List<Double>? = series.numbersOf(FusionEffect.PrimaryGroundAttack)
    private val primaryAirAttack: List<Double>? = series.numbersOf(FusionEffect.PrimaryAirAttack)
    private val deepGroundAttack: List<Double>? = series.numbersOf(FusionEffect.DeepGroundAttack)
    private val primarySingleAttack: List<Double>? = series.numbersOf(FusionEffect.PrimarySingleAttack)
    private val deepSingleAttack: List<Double>? = series.numbersOf(FusionEffect.DeepSingleAttack)
    private val soulSingleAttack: List<Double>? = series.numbersOf(FusionEffect.SoulSingleAttack)
    private val soulAmplify: List<Double>? = series.numbersOf(FusionEffect.SoulAmplify)
    private val soulAttack: List<Double>? = series.numbersOf(FusionEffect.SoulAttack)
    private val soulAirAttack: List<Double>? = series.numbersOf(FusionEffect.SoulAirAttack)
    private val soulLinkAttack: List<Double>? = series.numbersOf(FusionEffect.SoulLinkAttack)
    private val soulCurrentAttack: List<Double>? = series.numbersOf(FusionEffect.SoulCurrentAttack)
    private val deepPlateHealth: List<Double>? = series.numbersOf(FusionEffect.DeepPlateHealth)
    private val deepCottonHealth: List<Double>? = series.numbersOf(FusionEffect.DeepCottonHealth)
    private val soulPlateHealth: List<Double>? = series.numbersOf(FusionEffect.SoulPlateHealth)
    private val soulCottonHealth: List<Double>? = series.numbersOf(FusionEffect.SoulCottonHealth)

    /** 品阶表里有没有初级 / 灵魂附加倍率：决定「售后服务」里出哪几个开关。 */
    val hasPrimaryAmplify: Boolean get() = primaryAmplify != null
    val hasSoulAmplify: Boolean get() = soulAmplify != null
    val hasSoulAttack: Boolean get() = soulAttack != null

    /** 品阶表里有没有初级融合的按行附加攻击力：决定第一段开关的标题。 */
    val hasPrimaryAttack: Boolean
        get() = primaryGroundAttack != null || primaryAirAttack != null || primarySingleAttack != null

    /** 品阶表里有没有深度融合的按行附加攻击力：第一段按深度融合形态算时标题改叫深度融合。 */
    val hasDeepAttack: Boolean get() = deepGroundAttack != null || deepSingleAttack != null

    /** 品阶表里有没有灵魂融合的不分行附加攻击力（机枪咖啡杯 / 仙人球海星刺身）：决定灵魂开关要不要出。 */
    val hasSoulSingleAttack: Boolean get() = soulSingleAttack != null

    /** 品阶表里有没有灵魂融合的按行附加攻击力：决定灵魂开关要不要出。 */
    val hasSoulAirAttack: Boolean get() = soulAirAttack != null

    /** 品阶表里有没有灵魂融合按行纯加值的附加攻击力（链接 / 电流，麻辣负离子面包）：决定灵魂开关与标题。 */
    val hasSoulRowAttack: Boolean get() = soulLinkAttack != null || soulCurrentAttack != null

    /** 品阶表里有没有深度融合 / 灵魂融合的体力附加（两路任一路有就算有）。 */
    val hasDeepHealth: Boolean get() = deepPlateHealth != null || deepCottonHealth != null
    val hasSoulHealth: Boolean get() = soulPlateHealth != null || soulCottonHealth != null

    /** 品阶表里有附加体力的那几路体力：状态行按它逐路列附加量。 */
    val healthKinds: Set<FusionHealthKind> = buildSet {
        if (deepPlateHealth != null || soulPlateHealth != null) add(FusionHealthKind.Plate)
        if (deepCottonHealth != null || soulCottonHealth != null) add(FusionHealthKind.Cotton)
    }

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

    /**
     * 当前选择下按行附加攻击力（攻击力行标签 → 附加量）：只列这张卡真的有的那几行。
     *
     * 热狗耗油双菇的三段附加在这里汇总，每段跟着自己的开关叠加：
     * 初级开关给对地 / 对空两行加初级附加；深度开关再给对地行加深度附加
     * （两段相加就是「对地附加总和」）；灵魂开关再给对空行加灵魂附加
     * （两段相加就是「对空附加总和」，灵魂融合建立在深度融合之上，
     * 所以灵魂开关只在深度开关打开后才出）。没开对应段、或这一行没有附加栏时
     * 不出现在结果里。附加量加在对应行的基础攻击力上，与灵魂附加攻击力同一套口径——
     * 同样在食神谱 / 结晶 / 图鉴的乘法之前生效（[AttackInputs.tierBonusRows]）。
     *
     * 机枪咖啡杯、仙人球海星刺身与子母三线酒架只有一行攻击力，各段不分行：统一挂在「攻击力」行上，
     * 相加就是「三个附加总和 / 两个附加总和」（界面不再单列那几栏）。
     *
     * 有三段或初级段的卡由初级开关当闸门（深度、灵魂开关都建立在初级之上）；
     * 只有深度融合附加攻击力的卡（子母三线酒架）没有初级开关，直接由深度开关当闸门。
     * 火炉菠萝面包的「攻击力 / 灵魂融合」行不进这里：它直接在品阶表里按完整攻击力公式现算
     * （[FusionSeries.fusionTierAttack]），没有品阶开关。
     */
    fun primaryAttackAt(selection: FusionSelection): Map<String, Double> {
        val gateOpen = when {
            primaryGroundAttack != null || primaryAirAttack != null || primarySingleAttack != null ->
                selection.primaryEnabled
            deepGroundAttack != null || deepSingleAttack != null ->
                selection.deepEnabled
            else -> selection.soulEnabled
        }
        if (!gateOpen) return emptyMap()
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return buildMap {
            if (primaryGroundAttack != null || deepGroundAttack != null) {
                val ground = (primaryGroundAttack?.getOrNull(index) ?: 0.0) +
                    (if (selection.deepEnabled) deepGroundAttack?.getOrNull(index) ?: 0.0 else 0.0)
                put(GroundAttackRowLabel, ground)
            }
            if (primaryAirAttack != null) {
                val air = primaryAirAttack[index] +
                    if (selection.deepEnabled && selection.soulEnabled) {
                        soulAirAttack?.getOrNull(index) ?: 0.0
                    } else {
                        0.0
                    }
                put(AirAttackRowLabel, air)
            }
            // 不分行的三段（机枪咖啡杯 / 仙人球海星刺身）：唯一攻击力行直接用「攻击力」标签，各段按开关相加。
            if (primarySingleAttack != null || deepSingleAttack != null || soulSingleAttack != null) {
                put(SingleAttackRowLabel, singleAttackAt(selection))
            }
        }
    }

    /**
     * 当前选择下不分行（单行攻击力）的品阶附加攻击力合计：没开对应段、或品阶表里没有这一栏时是 0。
     *
     * 与 [primaryAttackAt] 同一套口径：三段按开关相加（初级 + 深度 + 灵魂），
     * 由初级开关当闸门（没有初级段的卡由深度开关当闸门）。
     * 火炉菠萝面包的「攻击力 / 灵魂融合」行直接在品阶表里现算，不走这里。
     * 单行攻击力的融合卡经由 [primaryAttackAt] 挂在「攻击力」行上；脆心死神大炮的
     * 「物理伤害」行不走攻击路线、没有「增幅攻击力」列，直接把合计按攻击力公式
     * （含真爱结晶、战旗马全能增幅）算在星级表这一行上（[StatRow.fusionAttack]）。
     */
    fun singleAttackAt(selection: FusionSelection): Double {
        val gateOpen = when {
            primaryGroundAttack != null || primaryAirAttack != null || primarySingleAttack != null ->
                selection.primaryEnabled
            deepGroundAttack != null || deepSingleAttack != null ->
                selection.deepEnabled
            else -> selection.soulEnabled
        }
        if (!gateOpen) return 0.0
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return (primarySingleAttack?.getOrNull(index) ?: 0.0) +
            (if (selection.deepEnabled) deepSingleAttack?.getOrNull(index) ?: 0.0 else 0.0) +
            (if (selection.soulEnabled) soulSingleAttack?.getOrNull(index) ?: 0.0 else 0.0)
    }

    /**
     * 当前选择下灵魂融合按行纯加值的附加攻击力（行标签 → 数值）：只列这张卡真的有的那几行。
     *
     * 麻辣负离子面包的两条灵魂附加分别挂到星级表的「链接攻击力」与品阶表的「电流攻击力」上，
     * 由 [rowAttackBonusAt] 经 [StatRow.fusionBonus] 叠进对应格；状态行按这张表逐行报数。
     */
    fun soulRowAttackAt(selection: FusionSelection): Map<String, Double> {
        if (!selection.soulEnabled) return emptyMap()
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return buildMap {
            soulLinkAttack?.let { put(LinkAttackRowLabel, it[index]) }
            soulCurrentAttack?.let { put(CurrentAttackRowLabel, it[index]) }
        }
    }

    /**
     * 当前选择下某一段灵魂融合按行附加攻击力（纯加值）：没开灵魂融合、或这一行没有对应附加时是 0。
     *
     * 与 [attackAt] / [singleAttackAt] 不同，这一段不进攻击力公式（不乘食神谱 / 结晶 / 图鉴，
     * 也不吃战旗马全能增幅），只直接加在星级表「链接攻击力」与品阶表「电流攻击力」的格子上
     * （[StatRow.fusionBonus]）。
     */
    fun rowAttackBonusAt(selection: FusionSelection, effect: FusionEffect): Double {
        if (!selection.soulEnabled) return 0.0
        val values = when (effect) {
            FusionEffect.SoulLinkAttack -> soulLinkAttack
            FusionEffect.SoulCurrentAttack -> soulCurrentAttack
            else -> return 0.0
        } ?: return 0.0
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return values[index]
    }

    /**
     * 当前选择下某一路体力的品阶附加（实际数值）：没开对应开关、或品阶表里没有这一栏时是 0。
     *
     * 深度融合那一段由 [FusionSelection.primaryEnabled] 管，灵魂融合那一段由
     * [FusionSelection.soulEnabled] 管（灵魂开关要求先开深度融合，所以两段会一起加起来）。
     * 棉花类的「万」单位在品阶数据里就是实际数值，这里不做单位换算。
     */
    fun healthAt(selection: FusionSelection, kind: FusionHealthKind): Double {
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        val deep = when (kind) {
            FusionHealthKind.Plate -> deepPlateHealth
            FusionHealthKind.Cotton -> deepCottonHealth
        }
        val soul = when (kind) {
            FusionHealthKind.Plate -> soulPlateHealth
            FusionHealthKind.Cotton -> soulCottonHealth
        }
        var total = 0.0
        if (selection.primaryEnabled) total += deep?.getOrNull(index) ?: 0.0
        if (selection.soulEnabled) total += soul?.getOrNull(index) ?: 0.0
        return total
    }
}

/**
 * 品阶表里的一行：大标题、行标签、逐级数值，以及它在「售后服务」里参与哪一段计算。
 *
 * [title] 是表格的大标题（「定身概率」「附加攻击力」）；[label] 是行标签，与大标题相同时
 * 表头只写大标题，只写融合形态（「初级融合」）或形态加一行（「初级融合·对地」）时，
 * 表格把它当小标题写在大标题下面——品阶表「定身概率 · 初级融合」
 * 「附加攻击力 · 初级融合·对地」的两行表头就来自这里。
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
    /**
     * 这一行本身还要承接哪一段品阶附加的纯加值（只展示叠加，不走攻击力公式）；null 表示不承接。
     *
     * 目前只有麻辣负离子面包的「电流攻击力」行用得上：承接 [FusionEffect.SoulCurrentAttack]，
     * 选中的档位直接加在这一行的原始值上。
     */
    val bonusEffect: FusionEffect? = null,
    /**
     * 这一行在品阶表里按完整攻击力公式现算显示（[StatRow.fusionTierAttack]）。
     *
     * 目前只有火炉菠萝面包的灵魂融合攻击力行使用：原始品阶值就是品阶附加攻击力，
     * 逐档按完整攻击力公式算出最终值直接替代原始数值（吃食神谱 / 结晶 / 图鉴 / 金卡援护
     * 与平射 / 反弹 / 全能增幅）；这类卡没有品阶开关，品阶表始终现算，默认 false 只展示原始数值。
     */
    val fusionTierAttack: Boolean = false,
)

/** 品阶数据参与「售后服务」计算的几段：附加倍率、按行 / 不分行的附加攻击力与两路体力附加。 */
internal enum class FusionEffect {
    /** 初级融合附加倍率：叠到星级表的增幅倍率上。 */
    PrimaryAmplify,

    /**
     * 初级融合的对地附加攻击力：加在「对地攻击力」行的基础攻击力上。
     *
     * 与 [SoulAttack] 不同，它在第一段（初级融合）就有，且只作用于对地这一行；
     * 目前只有热狗耗油双菇用到。
     */
    PrimaryGroundAttack,

    /** 初级融合的对空附加攻击力：加在「对空攻击力」行的基础攻击力上（热狗耗油双菇）。 */
    PrimaryAirAttack,

    /**
     * 深度融合的对地附加攻击力：与 [PrimaryGroundAttack] 相加成「对地附加总和」，
     * 第一段开关打开时两段一起加在「对地攻击力」行上（热狗耗油双菇）。
     */
    DeepGroundAttack,

    /** 灵魂融合附加倍率：在初级之上再叠一份。 */
    SoulAmplify,

    /** 灵魂融合附加攻击力：进攻击力公式的「品阶附加攻击力」。 */
    SoulAttack,

    /**
     * 灵魂融合的对空附加攻击力：与 [PrimaryAirAttack] 相加成「对空附加总和」，
     * 灵魂开关打开时一起加在「对空攻击力」行上（热狗耗油双菇）。
     */
    SoulAirAttack,

    /**
     * 灵魂融合的链接附加攻击力：按当前档位直接加在星级表「链接攻击力」行上
     * （纯加值，不走攻击力公式，也不吃战旗马全能增幅；麻辣负离子面包）。
     */
    SoulLinkAttack,

    /**
     * 灵魂融合的电流附加攻击力：按当前档位直接加在品阶表「电流攻击力」行上
     * （纯加值，只展示；麻辣负离子面包）。
     */
    SoulCurrentAttack,

    /**
     * 初级融合附加攻击力（不分行）：加在唯一攻击力行「攻击力」上（机枪咖啡杯 / 仙人球海星刺身），
     * 脆心死神大炮则按攻击力公式（含真爱结晶与战旗马全能增幅）算在「物理伤害」行上
     * （[StatRow.fusionAttack]）。
     *
     * 与 [PrimaryGroundAttack] 的区别是不分对地 / 对空：单行攻击力的融合卡三段附加
     * 全部挂在同一行上，见 [CardFusion.primaryAttackAt] 与 [CardFusion.singleAttackAt]。
     */
    PrimarySingleAttack,

    /** 深度融合附加攻击力（不分行）：与初级那一段相加成「两个附加总和」（机枪咖啡杯）；子母三线酒架只有这一段；脆心死神大炮同样累加。 */
    DeepSingleAttack,

    /** 灵魂融合附加攻击力（不分行）：机枪咖啡杯三段相加成「三个附加总和」，仙人球海星刺身与初级两段相加成「两个附加总和」，脆心死神大炮同样累加。 */
    SoulSingleAttack,

    /** 深度融合的木盘体力附加：加在星级表的木盘体力列上。 */
    DeepPlateHealth,

    /** 深度融合的棉花体力附加：加在星级表的棉花体力列上。 */
    DeepCottonHealth,

    /** 灵魂融合的木盘体力附加：与深度融合那一段一起加在木盘体力列上。 */
    SoulPlateHealth,

    /** 灵魂融合的棉花体力附加：与深度融合那一段一起加在棉花体力列上。 */
    SoulCottonHealth,
}

/**
 * 承载类融合卡的两路体力：木盘（直接承载卡片）与棉花（在空中变成棉花糖）。
 *
 * 两路数据都是实际数值（棉花类的「万」已展开），不区分单位。
 */
internal enum class FusionHealthKind(val label: String) {
    /** 木盘类体力：作为盘子承载卡片时的体力。 */
    Plate("木盘"),

    /** 棉花类体力：作为棉花糖承载卡片时的体力。 */
    Cotton("棉花"),
}

/** 品阶表的数字行：逐级数值直接按数字展示。 */
internal fun fusionNumbers(vararg values: Double): List<StatValue> = values.map { StatValue.Num(it) }

/** 品阶表的百分比行：逐级数值写成「5%」这样的文本，表格原样展示。 */
internal fun fusionPercents(vararg values: Double): List<StatValue> =
    values.map { StatValue.Text("${formatStatNumber(it)}%") }

/**
 * 取某一计算段的逐级数值；这张卡的品阶表没有这一栏（或这一行由品阶表按完整公式现算，
 * [FusionSeries.fusionTierAttack]）时为 null。
 *
 * 标了 [FusionSeries.fusionTierAttack] 的行不走「售后服务」的开关 / 滑杆：它的数值直接由
 * 品阶表逐档现算（[CardFusion.hasServiceItems] 也为 false），所以这里把它们滤掉。
 */
private fun List<FusionSeries>.numbersOf(effect: FusionEffect): List<Double>? =
    firstOrNull { it.effect == effect && !it.fusionTierAttack }?.values?.map { (it as StatValue.Num).value }

/** 按行附加攻击力绑定的攻击力行标签，与卡片数据里 [StatRow] 的 label 一致。 */
private const val GroundAttackRowLabel = "对地攻击力"
private const val AirAttackRowLabel = "对空攻击力"

/** 灵魂融合按行纯加值绑定的行标签：星级表「链接攻击力」与品阶表「电流攻击力」。 */
private const val LinkAttackRowLabel = "链接攻击力"
private const val CurrentAttackRowLabel = "电流攻击力"

/** 单行攻击力卡（机枪咖啡杯）的不分行附加挂在这一行上。 */
private const val SingleAttackRowLabel = "攻击力"

/**
 * 「售后服务」品阶小节的开关与滑杆状态。
 *
 * 默认三个开关全关；按融合阶段逐级解锁：初级 → 深度（只有带深度攻击力行的卡才有）→
 * 灵魂。后一级开关只在前一级打开后才出现，关掉前一级会把它后面的开关一起复位。
 * 滑杆默认停在 I 级；没有初级段、但仍有品阶开关的卡（雪芭煮蛋器、麻辣负离子面包）由灵魂开关
 * 直接当闸门，子母三线酒架没有初级段，由深度开关直接当闸门；火炉菠萝面包的品阶没有可调项，
 * 售后服务与导出图不出品阶小节（见 [CardFusion.hasServiceItems]）。
 * 葡萄味软糖的第一段是深度融合（只给体力附加），与刺梨烧烤盘的初级融合同构。
 * 关掉闸门时整段收起并回到默认值，再次打开仍从 I 级开始。
 */
internal data class FusionSelection(
    /** 第一段（初级融合附加倍率 / 初级融合附加攻击力 / 深度融合附加体力）是否启用。 */
    val primaryEnabled: Boolean = false,
    /** 深度融合段的按行附加攻击力是否启用（热狗耗油双菇、机枪咖啡杯与子母三线酒架有）。 */
    val deepEnabled: Boolean = false,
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
