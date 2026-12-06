package com.careful.hyperfvm.compose.data.vip

import androidx.compose.runtime.Immutable

/**
 * 一次成长值估算的结果：当前所处等级与升到后续每一级所需的签到天数。
 *
 * 全部由 [VipGrowthEstimator] 从 [VipLevel] 现算，不进磁盘缓存：
 * 输入值每次都不一样，算一次只有几百次整数运算，没必要落盘。
 */
@Immutable
data class VipGrowthPlan(
    /** 当前等级；输入值不足 VIP1 的要求时为 null（还不是 VIP）。 */
    val currentLevel: Int?,
    /** 后续可升级的等级，按等级升序；已经到顶时为空。 */
    val targets: List<VipGrowthTarget>,
)

/**
 * 一个升级目标：等级 + 从输入值开始纯靠签到所需的天数。
 *
 * [days] 为 null 表示这一级（或它之前的等级）配置里缺每日成长值，算不出天数，
 * 页面显示「—」而不是编一个数。
 */
@Immutable
data class VipGrowthTarget(val level: Int, val days: Int?)

/**
 * VIP 成长值估算：给一个游戏内成长值，算出当前等级与升到后续每一级要签到多少天。
 *
 * 每一级有自己的「每日成长值」：签到按当前等级的速率累积，跨过下一级的门槛后
 * 速率随之提高。所以不能拿当前等级的速率一路除到终点——这里按等级分段累加：
 * 每一段先用当前速率一次算完整天，再进入下一段。
 *
 * 不足 VIP1 时按第一级的速率算：配置里没有更低等级的数值可用，这是唯一能拿到的参考。
 */
object VipGrowthEstimator {

    /** 估算 [growth] 对应的当前等级与全部后续目标；配置为空时返回空计划。 */
    fun plan(levels: List<VipLevel>, growth: Long): VipGrowthPlan {
        val ordered = levels.sortedBy { it.level }
        if (ordered.isEmpty()) return VipGrowthPlan(currentLevel = null, targets = emptyList())
        val current = ordered.lastOrNull { it.requiredGrowth <= growth }
        val targets = ordered
            .filter { it.requiredGrowth > growth }
            .map { level -> VipGrowthTarget(level.level, daysToReach(ordered, growth, level.requiredGrowth)) }
        return VipGrowthPlan(currentLevel = current?.level, targets = targets)
    }

    /** 从 [from] 成长值开始，按当前等级的每日成长值累积到 [target]，返回所需天数。 */
    private fun daysToReach(levels: List<VipLevel>, from: Long, target: Long): Int? {
        var growth = from
        var days = 0
        while (growth < target) {
            val rate = dailyGrowthAt(levels, growth) ?: return null
            // 当前等级到下一级门槛（或目标本身）之间的这一段，按当前速率一次算完。
            // 门槛取配置里的下一个 requiredGrowth，rate 在跨过它之前都不会变。
            val segmentEnd = levels.firstOrNull { it.requiredGrowth > growth }
                ?.requiredGrowth
                ?.coerceAtMost(target)
                ?: target
            val stepDays = (segmentEnd - growth + rate - 1) / rate
            days += stepDays.toInt()
            // 溢出部分（最后一天签到超出目标）保留，继续计入下一段，才是真实的成长值进度。
            growth += stepDays * rate
        }
        return days
    }

    /**
     * 当前等级（成长值落在这个区间）的每日成长值。
     *
     * 不足 VIP1 时用第一级的速率；当前等级缺每日成长值时退回配置里第一个有效值，
     * 尽量给出一个可参考的天数，而不是整段留空。
     */
    private fun dailyGrowthAt(levels: List<VipLevel>, growth: Long): Long? {
        val current = levels.lastOrNull { it.requiredGrowth <= growth } ?: levels.first()
        return current.dailyGrowth?.toLong()?.takeIf { it > 0 }
            ?: levels.firstNotNullOfOrNull { it.dailyGrowth?.toLong()?.takeIf { daily -> daily > 0 } }
    }
}
