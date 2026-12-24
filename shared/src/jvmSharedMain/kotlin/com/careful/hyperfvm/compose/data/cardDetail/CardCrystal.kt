package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 真爱结晶的加成对象。
 *
 * 攻击型给攻击力乘倍率（1.01~1.5），生产型加火苗产量，增幅卡加增幅倍率；
 * 后两类都是固定加值，不是乘法。
 */
internal enum class CrystalKind(val label: String) {
    Attack("攻击力"),
    Production("火苗产量"),
    Amplify("增幅倍率"),
}

/**
 * 一张防御卡的真爱结晶。
 *
 * 结晶分 0~16 共 17 级，每级一个数值；攻击型存的是倍率（1.01、1.02…1.5），
 * 其余两类存固定加值。结晶只会是五种数值表之一（见 [CrystalValues]），
 * 卡面数据直接引用对应的表，不再逐张抄写。
 *
 * 攻击型结晶直接乘在攻击力公式的结晶一段（游戏里写作
 * 「嵌入真爱谱中，可以加强XX的攻击力」）；
 * 增幅型结晶叠到星级倍率表上，与食神谱、品阶同一套口径。
 *
 * [enabled] 为 false 表示这张结晶固定不参与计算（目前有巧克力大炮与蛋蛋兔：前者游戏内实测
 * 不生效，后者没有攻击力星级表）：
 * 售后服务里的开关固定为禁用态，标题与摘要换成 [switchTitle] / [switchSummary]，
 * 滑杆收起；三个 `*At` 入口也一律按未启用处理，不把旧存档里的开关读成生效。
 */
internal class CardCrystal(
    /** 结晶名，如「火神结晶」。 */
    val name: String,
    /** 数据包里的结晶图 id（道具 id，去掉 0x 前缀），如「x14900104」。 */
    val image: String,
    val kind: CrystalKind,
    /** 0~16 共 17 级的数值；攻击型是倍率，其余是固定加值。 */
    val values: List<Double>,
    /** 这张结晶在游戏内是否生效；false 时售后服务只展示不可用提示，不参与任何计算。 */
    val enabled: Boolean = true,
    /** 售后服务里开关的标题；默认「启用该结晶」，不可用结晶改写为「此结晶不可用」。 */
    val switchTitle: String = "启用该结晶",
    /** 售后服务里开关的摘要；默认「将自动计算出启用后的数据」。 */
    val switchSummary: String = "将自动计算出启用后的数据",
) {
    init {
        require(values.size == LevelCount) { "结晶数据必须正好 $LevelCount 级，实际 ${values.size} 级" }
    }

    /** 售后服务里那行说明：「嵌入真爱谱中，提升增幅倍率」。 */
    val summary: String get() = "嵌入真爱谱中，提升${kind.label}"

    /** 第 [level] 级（0~16）的数值；越界时收口到两端。 */
    fun valueAt(level: Int): Double = values[level.coerceIn(0, values.lastIndex)]

    /** 当前选择下实际生效的增幅倍率加值：结晶不可用、没启用、或不是增幅倍率型结晶时为 0。 */
    fun amplifyBonusAt(selection: CrystalSelection): Double {
        if (!enabled || !selection.enabled || kind != CrystalKind.Amplify) return 0.0
        return valueAt(selection.level)
    }

    /** 当前选择下实际生效的攻击力倍率：结晶不可用、没启用、或不是攻击型结晶时为 1。 */
    fun attackScaleAt(selection: CrystalSelection): Double {
        if (!enabled || !selection.enabled || kind != CrystalKind.Attack) return 1.0
        return valueAt(selection.level)
    }

    /**
     * 当前选择下实际生效的火苗产量加值：结晶不可用、没启用、或不是生产型结晶时为 0。
     *
     * 产火类结晶是直接加固定值（0~16 级 +1~+15），不加百分比，也不参与攻击力公式：
     * 它加在火苗单值上，再乘食谱与产能增幅卡倍率（炎焱兔 / 防萤草灯笼二转，见 [amplifiedProduction]）。
     */
    fun productionBonusAt(selection: CrystalSelection): Double {
        if (!enabled || !selection.enabled || kind != CrystalKind.Production) return 0.0
        return valueAt(selection.level)
    }

    companion object {
        /** 结晶等级数：0 ~ 16。 */
        const val LevelCount = 17
    }
}

/**
 * 「真爱结晶」小节的开关与滑杆状态。
 *
 * 默认关、滑杆停在 0 级；打开后状态行与滑杆才出现，关掉时整段收起并回到默认值。
 */
internal data class CrystalSelection(
    val enabled: Boolean = false,
    /** 滑杆位置：0 对应 0 级，16 对应 16 级。 */
    val level: Int = 0,
)

/**
 * 五套结晶数值表，全部按 0~16 级排列。
 *
 * 游戏里结晶只有这五种数值曲线，卡面数据直接引用即可；新卡有结晶时按类型挑一张表。
 */
internal object CrystalValues {
    /** 攻击型：攻击力 ×1.01 ~ ×1.5（原文 1% ~ 50%）。 */
    val Attack: List<Double> = listOf(
        1.01, 1.02, 1.03, 1.04, 1.05, 1.06, 1.07, 1.08,
        1.10, 1.12, 1.15, 1.18, 1.21, 1.24, 1.29, 1.34,
        1.50,
    )

    /** 生产型：火苗产量固定加成。 */
    val Production: List<Double> = listOf(
        1.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0, 3.0,
        4.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0,
        15.0,
    )

    /** 洛基神使（火神）：增幅倍率固定加值，直接加在最外层，不是乘法。 */
    val Loki: List<Double> = listOf(
        0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.35, 0.40,
        0.55, 0.65, 0.75, 0.90, 1.05, 1.20, 1.35, 1.75,
        2.50,
    )

    /** 欧若拉神使（曙光女神）：增幅倍率固定加值。 */
    val Aurora: List<Double> = listOf(
        0.06, 0.12, 0.18, 0.24, 0.30, 0.36, 0.42, 0.55,
        0.68, 0.81, 0.94, 1.07, 1.20, 1.33, 1.47, 1.60,
        1.92,
    )

    /** 其它增幅卡：增幅倍率固定加值。 */
    val Amplify: List<Double> = listOf(
        0.04, 0.08, 0.12, 0.16, 0.20, 0.25, 0.30, 0.35,
        0.40, 0.50, 0.60, 0.70, 0.80, 0.95, 1.05, 1.20,
        1.50,
    )
}
