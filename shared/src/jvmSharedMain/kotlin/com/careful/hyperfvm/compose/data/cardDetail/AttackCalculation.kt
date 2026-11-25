package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 一条攻击路线：这一路打出去的子弹能吃哪些类别的增幅。
 *
 * 游戏里同一张卡的子弹可能分别往不同方向飞，每一路能吃到的增幅不一样，
 * 所以最终攻击力要一路一路算。反弹增伤不列在 [categories] 里：反弹回来的子弹
 * 从哪一路打出去都带同一份附伤，每一路都加。
 */
internal class AttackRoute(
    /** 这一路的叫法（「水平」「垂直」）；只有一条路时为空串，表头不写方向。 */
    val label: String,
    /** 这一路能命中的增幅类别。 */
    val categories: Set<AmplifierCategory>,
)

/** 三种攻击路线的预设，卡数据直接引用。 */
internal object AttackRoutes {

    /**
     * 前后两路（水管类、星座水管卡）。
     *
     * 子弹都在水平一条线上，全部吃平射增幅，不拆方向。
     */
    val ForwardBack: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 四方向（散弹牛）：水平（前后）吃平射，垂直（左右）不吃。
     */
    val FourDirection: List<AttackRoute> = listOf(
        AttackRoute(label = "水平", categories = setOf(AmplifierCategory.Straight)),
        AttackRoute(label = "垂直", categories = emptySet()),
    )

    /**
     * 五向（威风虎）：水平方向同时吃五向与平射，其余方向只吃五向。
     */
    val FiveWay: List<AttackRoute> = listOf(
        AttackRoute(
            label = "水平",
            categories = setOf(AmplifierCategory.FiveWay, AmplifierCategory.Straight),
        ),
        AttackRoute(label = "垂直", categories = setOf(AmplifierCategory.FiveWay)),
    )
}

/**
 * 攻击力表的一列：一列就是一条曲线（某一行攻击力 × 总 / 某一路最终），
 * 19 个星级各一格，缺数据的星级留空串（表里画「—」）。
 */
internal class AttackSeries(val label: String, val values: List<String>)

/** 总攻击力列的表头。 */
private const val TotalAttackLabel = "总攻击力"

/** 最终攻击力列的表头；多路时后面补「（水平）」。 */
private const val FinalAttackLabel = "最终攻击力"

/** 没有数据的星级留空串，由表格画成「—」。 */
private const val AttackMissing = ""

/**
 * 「各种数据」里攻击力计算表的全部列。
 *
 * 每一条攻击力行（不转 / 一转 / 二转）先算「总攻击力」，那是内部公式的结果，
 * 各条路线都一样；再按 [DefenseCard.attackRoutes] 逐路算「最终攻击力」，
 * 每一路换掉自己的名单类 / 子弹类增幅倍率。
 *
 * [bonus] 提供食神谱与图鉴两段攻击力倍率（与星级表用同一份开关状态），
 * [amplifiers] 是「售后服务」里增幅源小节选出来的拐卡数值。
 */
internal fun DefenseCard.attackSeries(
    bonus: CalculationBonus,
    amplifiers: Map<AmplifierCategory, AmplifierValue>,
): List<AttackSeries> {
    val rows = blocks.filter { it.kind == StatKind.Attack }.flatMap { it.rows }
    if (rows.isEmpty() || attackRoutes.isEmpty()) return emptyList()
    return buildList {
        rows.forEach { row ->
            // 多条攻击力行时，列名带上形态前缀（「不转·总攻击力」）；只有一行时不加。
            val prefix = row.label.removeSuffix(StatKind.Attack.label).let {
                if (it.isEmpty()) "" else "$it·"
            }
            val totals = List(StarLevel.Count) { index -> baseAt(row, index)?.let { attackTotal(it, bonus) } }
            add(AttackSeries(prefix + TotalAttackLabel, totals.map { it?.toString() ?: AttackMissing }))
            attackRoutes.forEach { route ->
                val outer = amplifiers.outerFactors(route)
                val finals = List(StarLevel.Count) { index ->
                    baseAt(row, index)?.let { attackFinal(it, bonus, outer) }
                }
                add(
                    AttackSeries(
                        label = prefix + FinalAttackLabel + route.suffix(),
                        values = finals.map { it?.toString() ?: AttackMissing },
                    ),
                )
            }
        }
    }
}

/** 单路卡没有方向后缀；多路时写成「（水平）」。 */
private fun AttackRoute.suffix(): String = if (label.isEmpty()) "" else "（$label）"

/** 这一行在第 [index] 星的原始攻击力；缺格返回 null。 */
private fun baseAt(row: StatRow, index: Int): Double? =
    (row.values.getOrNull(index) as? StatValue.Num)?.value

/** 总攻击力：内部四段倍率算完的结果，各条路线相同。 */
private fun attackTotal(base: Double, bonus: CalculationBonus): Int = computeAttack(
    AttackFactors(
        base = base,
        cookery = bonus.cookeryAttack,
        collection = bonus.collectionAttack,
    ),
).total

/** 最终攻击力：总攻击力再乘这一路的名单类 / 子弹类增幅，加上反弹附伤。 */
private fun attackFinal(base: Double, bonus: CalculationBonus, outer: OuterFactors): Int = computeAttack(
    AttackFactors(
        base = base,
        cookery = bonus.cookeryAttack,
        collection = bonus.collectionAttack,
        listAmplifier = outer.listAmplifier,
        rebound = outer.rebound,
        bulletAmplifier = outer.bulletAmplifier,
        universal = outer.universal,
    ),
).final

/** 一条路线的外层倍率。 */
private class OuterFactors(
    val listAmplifier: Double,
    val bulletAmplifier: Double,
    val universal: Double,
    val rebound: Double,
)

/**
 * 把生效的增幅源折算成这一条路的外层倍率。
 *
 * 落在哪个乘位由 [AmplifierCategory.lane] 决定：名单类相乘、子弹类相乘、全能独立加一份、
 * 反弹是固定加值。路线吃不到的类别直接跳过；反弹不看路线，每一路都加。
 */
private fun Map<AmplifierCategory, AmplifierValue>.outerFactors(route: AttackRoute): OuterFactors {
    var list = 1.0
    var bullet = 1.0
    var universal = 0.0
    var rebound = 0.0
    forEach { (category, amplifier) ->
        when (category.lane) {
            // 反弹是附在子弹上的固定加值，不分方向：反弹回来的子弹从哪一路打出去都带这份附伤。
            AmplifierLane.Rebound -> rebound += amplifier.value
            AmplifierLane.Roster -> if (category in route.categories) list *= amplifier.value
            AmplifierLane.Bullet -> if (category in route.categories) bullet *= amplifier.value
            // 全能增幅的倍率是「在总攻击力之外再加一份」：1.5 倍即额外 50%。
            AmplifierLane.Universal -> if (category in route.categories) universal += amplifier.value - 1.0
        }
    }
    return OuterFactors(listAmplifier = list, bulletAmplifier = bullet, universal = universal, rebound = rebound)
}
