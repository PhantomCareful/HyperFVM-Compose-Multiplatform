package com.careful.hyperfvm.compose.data.rechargeActivity

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 一期累计充值（游戏里叫「周氪」）活动，对应 rechargeActivity.xml 里的
 * 一个 `<HolidayRechargeActivity>`。
 *
 * 配置里同时存着历史上各期：每期有独立的起止时间与档位表，界面按服务器时间
 * 挑出「当前这一期」展示（见 [RechargeActivityRepository]）。
 *
 * [id] 是配置里的期号；[startEpochSecond] / [endEpochSecond] 是秒级时间戳，
 * 与游戏一致按北京时间解释。
 */
@Immutable
data class RechargeActivity(
    val id: Int,
    val startEpochSecond: Long,
    val endEpochSecond: Long,
    val tiers: List<RechargeTier>,
)

/**
 * 一个充值档位：累计充值达到 [rechargePoint] 即可领取 [items] 里的全部道具。
 *
 * [posId] 是配置里的顺序（1、2、3…），[rechargePoint] 是档位金额（游戏内的充值点数），
 * 界面标题写「[rechargePoint]档」。
 */
@Immutable
data class RechargeTier(
    val posId: Int,
    val rechargePoint: Int,
    val items: List<RechargeItem>,
)

/**
 * 档位里的一件道具，对应 `<element>`。
 *
 * [itemId] 统一成数据包与图床用的 `x` + 十六进制（如 `x13b12630`）；
 * [level] 为 0 表示没有等级概念，否则展示时补「（15级）」；
 * [num] 默认 1，不等于 1 时卡片右下角写「×N」；
 * [days] 是有效期换算出的天数：源数据的 `time` 是秒，-1 表示没有有效期；
 * [bound] 对应 `isBind=1`，卡片左下角标锁；
 * [sex] 保留原值（0 表示不限），本轮界面不用。
 */
@Immutable
data class RechargeItem(
    val itemId: String,
    val level: Int = 0,
    val num: Int = 1,
    val days: Int? = null,
    val bound: Boolean = false,
    val sex: Int = 0,
)

/**
 * 一次取数的结果。
 *
 * [Ready.stale] 为 true 表示这次没能从游戏服务器拿到新配置，展示的是上一次
 * 成功获取的缓存（内存或磁盘）；界面据此提示「数据可能不是最新」。
 */
sealed interface RechargeActivityState {

    data class Ready(
        val activity: RechargeActivity,
        val stale: Boolean = false,
    ) : RechargeActivityState

    data class Failed(val message: String) : RechargeActivityState
}

/** 日期时间统一按北京时间展示，与游戏内一致。 */
private val BeiJing: ZoneId = ZoneId.of("GMT+8")

private val TimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

/** 秒级时间戳 → 「2026-11-26 10:10:00」。 */
fun rechargeTimeText(epochSecond: Long): String =
    Instant.ofEpochSecond(epochSecond).atZone(BeiJing).format(TimeFormatter)

/** 本期活动时间，形如「2026-11-26 10:10:00至2026-12-03 10:00:00」。 */
val RechargeActivity.timeRangeText: String
    get() = "${rechargeTimeText(startEpochSecond)}至${rechargeTimeText(endEpochSecond)}"

/**
 * 长按提示里道具名后面的括号：等级在前、有效天数在后，如「（15级，30天）」。
 *
 * 两项都没有时返回 null，界面上就只显示道具名。
 */
val RechargeItem.nameSuffix: String?
    get() {
        val parts = buildList {
            if (level > 0) add("${level}级")
            days?.let { add("${it}天") }
        }
        return if (parts.isEmpty()) null else "（${parts.joinToString("，")}）"
    }
