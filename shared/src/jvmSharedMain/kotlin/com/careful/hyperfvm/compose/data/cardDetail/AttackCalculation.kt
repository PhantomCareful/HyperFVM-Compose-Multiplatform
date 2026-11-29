package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 一条攻击路线：这一路打出去的子弹能吃哪些类别的增幅。
 *
 * 游戏里同一张卡的子弹可能分别往不同方向飞，每一路能吃到的增幅不一样，
 * 所以增幅攻击力要一路一路算。反弹增伤不列在 [categories] 里：反弹回来的子弹
 * 从哪一路打出去都带同一份附伤，每一路都加。
 */
internal class AttackRoute(
    /** 这一路的叫法（「水平」「垂直」）；只有一条路时为空串，表头不写方向。 */
    val label: String,
    /** 这一路能命中的增幅类别。 */
    val categories: Set<AmplifierCategory>,
)

/** 攻击路线的预设，卡数据直接引用。 */
internal object AttackRoutes {

    /**
     * 前后直飞（水管类、星座水管卡，金卡阿瑞斯神使同样走这一路）。
     *
     * 子弹都在水平一条线上，全部吃平射增幅，不拆方向。金卡不是只做援护的辅助卡：
     * 它自己的攻击力照常算，子弹照样吃平射倍率与反弹增伤。
     */
    val ForwardBack: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 三线齐射（管线类/三线类）：中路与上下两条侧路各射一行子弹。
     *
     * 三行子弹都沿正前方直飞，从哪一路打出去都是水平直线，全部吃平射增幅，
     * 所以不拆方向，与 [ForwardBack] 同构；单独列一项是为了让卡数据写明「三线」。
     * 反弹增伤照旧每一路都加（见 [AttackRoute] 的说明）。
     */
    val ThreeLane: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 单向直线（管线类/传统直线类）：子弹只往正前方一条直线飞。
     *
     * 与 [ForwardBack] 同构——子弹全部落在水平线上、只吃平射增幅，不拆方向；
     * 单独列一项是为了让卡数据写明「单向」。
     */
    val StraightLine: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 枪塔（管线类/枪塔类）：前方三行各一发、正后方一发，四发子弹都沿水平线直飞。
     *
     * 正后方那发只是方向相反，仍落在水平线上，与前后直飞的水管同一口径，
     * 四发全部吃平射增幅。三向卡里少数吃五向增幅的（弩箭牛）用 [GunTowerFiveWay]。
     */
    val GunTower: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 枪塔 + 五向（弩箭牛）：四发子弹照旧水平直飞，另外每一发都吃五向增幅。
     *
     * 游戏里三转弗雷本该增幅散弹牛，实装时却填成了弩箭牛的代码（见 [CardTrait] 里的讲故事），
     * 所以五向增幅卡对这张卡的每一发子弹都生效。五向是名单类增幅，按路线类别判定，
     * 这一路同时带上平射与五向。
     */
    val GunTowerFiveWay: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight, AmplifierCategory.FiveWay),
        ),
    )

    /**
     * 三线投掷（投掷类/多线投手·三线投手）：向前方三行分别投出一个投掷物。
     *
     * 投掷物是抛物线，不是直飞子弹，吃的是投掷增幅（子弹类）而不是平射；
     * 溅射伤害同样受投掷增幅加成。不分方向，一路通吃。
     */
    val ThreeLaneThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 追踪投掷（投掷类/多线投手·追踪投手）：投掷物在 3 行（幻影蛇二转 5 行）范围内追踪老鼠。
     *
     * 「追踪」只是索敌方式：这张卡不属于追踪类，追踪增幅的名单不认它；
     * CSV 的拐卡名单也只有「投手增幅卡」，所以这一路吃投掷增幅。
     */
    val TrackingThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 灼烧投掷（投掷类/灼烧投手）：向前方投出会持续燃烧的投掷物。
     *
     * 与 [SingleLineThrow] 一样是抛物线投掷物，吃投掷增幅而不是平射；
     * 单独列一项是为了让「灼烧投手」这一组卡数据写明自己的类别。
     */
    val BurnThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 灼烧投掷 + 追踪增幅（马卡龙烤箱）：投掷物追踪 3 行（二转 5 行）范围内最近的鼠军。
     *
     * 与 [TrackingThrow] 不同：马卡龙烤箱的 CSV 拐卡名单是「精灵龙 / 宴飨女神」，
     * 它真的在追踪增幅的名单里，所以这一路吃追踪增幅（名单类）而不是投掷增幅。
     * 追踪增幅是名单类，按路线类别判定，与子弹类增幅用同一套 [AttackRoute] 结构。
     */
    val TrackingRosterThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 单线投掷（投掷类/单线投手）：向前方一行投出一个投掷物。
     *
     * 与 [StraightLine] 同为单向，但投掷物是抛物线，吃的是投掷增幅（子弹类）而不是平射；
     * 溅射伤害同样受投掷增幅加成，投掷物不会被反弹，不挂反弹槽。
     */
    val SingleLineThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 一行一列（传统直线类里的三向卡）：正前方一行吃平射，横过来的一列不吃。
     *
     * 结果与 [FourDirection] 相同，但语义不同：三向卡只打「一行 + 一列」，
     * 不是四方向卡的一半，所以单独列一项，免得卡数据借用四方向的叫法。
     */
    val RowAndColumn: List<AttackRoute> = listOf(
        AttackRoute(label = "水平", categories = setOf(AmplifierCategory.Straight)),
        AttackRoute(label = "垂直", categories = emptySet()),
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
 * 攻击力表的一列：一列就是一条曲线（某一行攻击力、某一路的增幅攻击力），
 * 19 个星级各一格，缺数据的星级留空串（表里画「—」）。
 *
 * 表头拆成两段：[title] 固定写「增幅攻击力」，[detail] 写限定这一列的范围
 * （「不转·水平」这类形态 + 方向）；既没有形态前缀也没有方向时 [detail] 为空串。
 * 手机竖屏分两行写、列宽只按较长的那一行量，不会被整串长标题撑开；
 * PAD 布局再拼回一行「增幅攻击力（不转·水平）」。
 *
 * [amplified] 表示这一路有没有吃到任何一段增益，决定这一列要不要换强调色：
 * 平射增幅只点亮「水平」那一路，其余方向仍是常规色。
 */
internal class AttackSeries(
    /** 表头第一行：固定是「增幅攻击力」。 */
    val title: String,
    /** 表头第二行：形态与方向（「不转·水平」）；没有限定条件时为空串。 */
    val detail: String,
    val values: List<String>,
    val amplified: Boolean,
)

/**
 * 攻击力计算的全部输入。
 *
 * [bonus] 是食神谱 / 图鉴算出的倍率（体力、冷却也在这里，星级表与技能表各自取用）；
 * [tierBonus] 是融合卡品阶表里的品阶附加攻击力（雪芭煮蛋器灵魂融合的附加攻击力）；
 * [crystal] 与 [goldenSupport] 是售后服务里真爱结晶与金卡援护选出来的两段；
 * [amplifiers] 是拐小节选出来的拐卡数值，按类别索引；[carry] 是国王体内小笼包的总攻击力。
 */
internal class AttackInputs(
    val bonus: CalculationBonus,
    /**
     * 品阶附加攻击力：先加到基础攻击力上，再乘食神谱 / 结晶 / 图鉴；0 表示没开。
     *
     * 只有融合卡才有这一段，取值见 [CardFusion.attackAt]。
     */
    val tierBonus: Double = 0.0,
    /** 真爱结晶的攻击力倍率；1.0 表示没开或没有攻击型结晶。 */
    val crystal: Double = 1.0,
    /** 金卡援护的固定加值；只有金卡有这一项。 */
    val goldenSupport: Double = 0.0,
    val amplifiers: Map<AmplifierCategory, Double> = emptyMap(),
    /**
     * 承载的附加攻击力：被承载卡自己的总攻击力，在增幅攻击力之后整体加上；0 表示没开。
     *
     * 它不参与任何拐的乘算——（三向）小笼包直接放在国王体内，吃不到外面的拐卡增幅。
     */
    val carry: Int = 0,
) {
    /** 内部四段（食神谱 / 结晶 / 图鉴 / 金卡援护）、品阶附加与承载里有没有任何一项生效。 */
    val hasBaseBoost: Boolean
        get() = bonus.cookeryAttack != 1.0 || bonus.collectionAttack != 1.0 ||
            crystal != 1.0 || goldenSupport != 0.0 || tierBonus != 0.0 || carry != 0
}

/** 增幅攻击力列表头的第一行；形态与方向写进第二行，不拼在这一串里。 */
private const val AmplifiedAttackLabel = "增幅攻击力"

/** 没有数据的星级留空串，由表格画成「—」。 */
private const val AttackMissing = ""

/**
 * 「各种数据」里攻击力部分的全部列，直接接在星级表的后面。
 *
 * 每条攻击力行（不转 / 一转 / 二转）按 [DefenseCard.attackRoutes] 逐路算一条
 * 「增幅攻击力」：内部四段倍率（食神谱 / 结晶 / 图鉴 / 金卡援护）走完，再乘这一路的
 * 名单类 / 子弹类增幅、加反弹增伤、叠全能增幅。不单列中间的总攻击力——它不是玩家
 * 真正打出去的数值，留在表里只会多一列噪声。
 *
 * 内部公式的两段（食神谱 / 图鉴）来自 [AttackInputs.bonus]，真爱结晶与金卡援护
 * 分别来自 [AttackInputs.crystal]、[AttackInputs.goldenSupport]，与游戏内两段式公式一致。
 *
 * 表头不拼成一长串：形态与方向放进 [AttackSeries.detail]，由表格决定分两行还是括号一行。
 */
internal fun DefenseCard.attackSeries(inputs: AttackInputs): List<AttackSeries> {
    val rows = blocks.filter { it.kind == StatKind.Attack }.flatMap { it.rows }
    if (rows.isEmpty() || attackRoutes.isEmpty()) return emptyList()
    return buildList {
        rows.forEach { row ->
            // 多条攻击力行时，表头第二行带上形态前缀；只有一行时不带。
            val form = row.label.removeSuffix(StatKind.Attack.label)
            attackRoutes.forEach { route ->
                val outer = inputs.amplifiers.outerFactors(route)
                val values = List(StarLevel.Count) { index ->
                    baseAt(row, index)?.let { attackFinal(it, inputs, outer) }
                }
                add(
                    AttackSeries(
                        title = AmplifiedAttackLabel,
                        // 形态与方向用「·」连起来：两者都有时是「不转·水平」，只有一项时只写这一项。
                        detail = listOfNotNull(
                            form.ifEmpty { null },
                            route.label.ifEmpty { null },
                        ).joinToString("·"),
                        values = values.map { it?.toString() ?: AttackMissing },
                        // 这一路真的吃到增益才换强调色：平射增幅只点亮水平那一路。
                        amplified = inputs.hasBaseBoost || outer.boosted,
                    ),
                )
            }
        }
    }
}

/** 这一行在第 [index] 星的原始攻击力；缺格返回 null。 */
private fun baseAt(row: StatRow, index: Int): Double? =
    (row.values.getOrNull(index) as? StatValue.Num)?.value

/**
 * 增幅攻击力：内部算出总攻击力（基础 + 品阶附加，乘内部三段、加金卡援护），
 * 再乘这一路的名单类 / 子弹类增幅、加反弹增伤、叠全能增幅，最后加上国王承载的小笼包攻击力。
 *
 * 承载加在每一路的最后：子弹往哪个方向打，带的小笼包攻击力都一样，
 * 它也不参与外面的任何乘算。
 */
private fun attackFinal(base: Double, inputs: AttackInputs, outer: OuterFactors): Int = computeAttack(
    AttackFactors(
        base = base,
        tierBonus = inputs.tierBonus,
        cookery = inputs.bonus.cookeryAttack,
        crystal = inputs.crystal,
        collection = inputs.bonus.collectionAttack,
        goldenSupport = inputs.goldenSupport,
        listAmplifier = outer.listAmplifier,
        rebound = outer.rebound,
        bulletAmplifier = outer.bulletAmplifier,
        universal = outer.universal,
    ),
).final + inputs.carry

/** 一条路线的外层倍率。 */
private class OuterFactors(
    val listAmplifier: Double,
    val bulletAmplifier: Double,
    val universal: Double,
    val rebound: Double,
) {
    /** 这一路的名单类 / 子弹类 / 全能 / 反弹里有没有任何一项生效，决定这一列的强调色。 */
    val boosted: Boolean
        get() = listAmplifier != 1.0 || bulletAmplifier != 1.0 || universal != 0.0 || rebound != 0.0
}

/**
 * 把生效的拐折算成这一条路的外层倍率。
 *
 * 落在哪个乘位由 [AmplifierCategory.lane] 决定：名单类相乘、子弹类相乘、全能额外加一份、
 * 反弹是固定加值。路线吃不到的名单类 / 子弹类直接跳过；反弹与全能不看路线，每一路都加。
 */
private fun Map<AmplifierCategory, Double>.outerFactors(route: AttackRoute): OuterFactors {
    var list = 1.0
    var bullet = 1.0
    var universal = 0.0
    var rebound = 0.0
    forEach { (category, value) ->
        when (category.lane) {
            // 反弹是附在子弹上的固定加值，不分方向：反弹回来的子弹从哪一路打出去都带这份附伤。
            AmplifierLane.Rebound -> rebound += value
            AmplifierLane.Roster -> if (category in route.categories) list *= value
            AmplifierLane.Bullet -> if (category in route.categories) bullet *= value
            // 全能增幅的数值就是附加比例（战旗马 0.76 即 +76%），在总攻击力之外再叠一份。
            AmplifierLane.Universal -> universal += value
        }
    }
    return OuterFactors(listAmplifier = list, bulletAmplifier = bullet, universal = universal, rebound = rebound)
}
