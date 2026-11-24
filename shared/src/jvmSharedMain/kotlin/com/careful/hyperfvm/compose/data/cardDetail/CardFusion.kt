package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 融合卡专属的品阶数据（CSV 的 `star_fusion` 那一套表）。
 *
 * 品阶从 I 到 XVIII：`star_fusion_1..16` 对应 I~XVI，`star_fusion_M` / `star_fusion_U`
 * 对应 XVII / XVIII——这两个等级还没有卡片开放，CSV 里也全是空值，所以每列只存前 16 级。
 * CSV 的「附加倍率总和」是初级 + 灵魂相加的结果（Java 版没写计算才手动补的），
 * 不单独迁移，界面上按当前开关与品阶现算。
 *
 * 初级 / 灵魂附加倍率参与「售后服务」里的品阶计算：按开关与滑杆选出这一档后
 * 相加，加在星级数据的增幅倍率表上；深度寒气威力与间隔只展示，不参与任何运算。
 */
internal class CardFusion(
    /** 初级附加倍率，index 0 对应品阶 I。 */
    val primaryAmplify: List<Double>,
    /** 灵魂附加倍率，与 [primaryAmplify] 等长、逐级对照。 */
    val soulAmplify: List<Double>,
    /** 深度寒气威力（只展示）。 */
    val frostPower: List<Double>,
    /** 深度寒气间隔的秒数（只展示）。 */
    val frostInterval: List<Double>,
) {
    init {
        val levels = primaryAmplify.size
        require(soulAmplify.size == levels && frostPower.size == levels && frostInterval.size == levels) {
            "品阶数据必须逐列等长：初级 ${primaryAmplify.size}、灵魂 ${soulAmplify.size}、" +
                "寒气威力 ${frostPower.size}、寒气间隔 ${frostInterval.size}"
        }
    }

    /** 当前可选的最高品阶：滑杆只到 XVI（XVII / XVIII 还没开放）。 */
    val maxLevel: Int get() = primaryAmplify.size

    /** 品阶表：四行数据，品阶 I~XVI 各占一列。 */
    val tiers: List<StatBlock> = listOf(
        StatBlock(
            title = "附加倍率",
            kind = StatKind.Amplify,
            rows = listOf(
                StatRow("初级附加倍率", StatKind.Amplify, primaryAmplify.toStatValues()),
                StatRow("灵魂附加倍率", StatKind.Amplify, soulAmplify.toStatValues()),
            ),
        ),
        StatBlock(
            title = "深度寒气",
            kind = StatKind.Other,
            rows = listOf(
                StatRow("深度寒气威力", StatKind.Other, frostPower.toStatValues()),
                StatRow("深度寒气间隔", StatKind.Cooldown, frostInterval.toStatValues()),
            ),
        ),
    )

    /** 当前选择下实际生效的附加倍率：初级没开是 0，灵魂没开只算初级那一段。 */
    fun amplifyAt(selection: FusionSelection): Double {
        if (!selection.primaryEnabled) return 0.0
        val index = (selection.level - 1).coerceIn(0, maxLevel - 1)
        return primaryAmplify[index] + if (selection.soulEnabled) soulAmplify[index] else 0.0
    }
}

/** 一列数值转成表格格子；品阶数据里没有空值，全部按数字展示。 */
private fun List<Double>.toStatValues(): List<StatValue> = map { StatValue.Num(it) }

/**
 * 「售后服务」品阶小节的开关与滑杆状态。
 *
 * 默认两个开关全关；打开初级融合后灵魂开关与滑杆才出现，滑杆默认停在 I 级。
 * 关掉初级融合时整段收起并回到默认值，再次打开仍从 I 级、只开初级开始。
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
