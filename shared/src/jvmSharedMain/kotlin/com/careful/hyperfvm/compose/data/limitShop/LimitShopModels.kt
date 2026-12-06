package com.careful.hyperfvm.compose.data.limitShop

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 与项目其它时间口径一致：活动日期按北京时间算「今天」。 */
val LimitShopZone: ZoneId = ZoneId.of("GMT+8")

/** 日期段的展示格式：`2026-12-04`。 */
private val DayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

/**
 * 商城抢购的一件商品：配置 `limit_shop.xml` 里 `<countlimit>` / `<timelimit>` 的一条记录。
 *
 * `price` 是点券价格（与积分商城的积分不是一回事）；`isbind` 表示是否绑定。
 * 限量抢购（`<countlimit>`）另有 `count`（限量数量），限时抢购（`<timelimit>`）没有。
 */
@Immutable
data class LimitShopItem(
    /** 道具 id，`0x…` 已统一成图床 / 数据包用的 `x…` 写法。 */
    val itemId: String,
    /** 配置里的道具名，自带「（男）/（女）」这类性别后缀。 */
    val name: String,
    /** 点券价格。 */
    val price: Int,
    /** 是否绑定：已绑定的商品游戏里不能再交易。 */
    val bound: Boolean,
    /** 限量数量：只有限量抢购有；限时抢购为 null。 */
    val count: Int?,
)

/**
 * 一个日期段的抢购货架：配置里一条 `<limitshop startday endday>`。
 *
 * 配置里有很多日期段，页面只展示「今天」落在 [start]~[end]（含首尾两天）之间的那一段。
 * 游戏里这扇窗顶上有个倒计时，我们不跟它走：起止日期完全由配置的两个字段决定。
 */
@Immutable
data class LimitShopSegment(
    /** 开始日期（从当天 00:00 起）。 */
    val start: LocalDate,
    /** 结束日期（到当天 23:59 止）。 */
    val end: LocalDate,
    /** 限量抢购（`<countlimit>`）的条目。 */
    val countItems: List<LimitShopItem>,
    /** 限时抢购（`<timelimit>`）的条目。 */
    val timeItems: List<LimitShopItem>,
) {

    /** [date] 是否落在本段内（含首尾两天）。 */
    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)

    /** 日期段的展示文案：`2026-12-04 ~ 2026-12-10`。 */
    val rangeText: String get() = "${start.format(DayFormatter)} ~ ${end.format(DayFormatter)}"
}

/** 整份商城抢购配置：按配置顺序排列的全部日期段。 */
@Immutable
data class LimitShopConfig(val segments: List<LimitShopSegment>) {

    /** 包含 [date] 的那一段；多段重叠时取配置里靠前的一段，没有则 null。 */
    fun activeSegment(date: LocalDate): LimitShopSegment? =
        segments.firstOrNull { it.contains(date) }
}

/** 商城抢购页的数据状态：只有「有配置」与「暂无配置」两档。 */
sealed interface LimitShopState {

    /** 配置已就绪（可能当前没有进行中的日期段）。 */
    data class Ready(val config: LimitShopConfig) : LimitShopState

    /** 包里没有这份配置，或读包失败：界面提示并给重试入口。 */
    data object Missing : LimitShopState
}
