package com.careful.hyperfvm.compose.data.totalPay

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem

/**
 * 一档累计充值奖励，对应 `pay_award.xml` 里 `<total_pay>` 下的一个 `<award>`。
 *
 * [level] 是档位序号（当前是 1~24），[amount] 是累计充值达到的点券数，
 * [items] 是这一档的全部奖品。奖品复用充值活动的 [RechargeItem]：
 * 累充配置不管绑定与有效期，解析时只留道具 id、等级与数量。
 */
@Immutable
data class TotalPayTier(
    val level: Int,
    val amount: Int,
    val items: List<RechargeItem>,
)

/**
 * 一份累计充值配置：[tiers] 已按档位序号升序排好。
 *
 * [fetchedAtEpochSecond] 是这份配置取到的时间：在线拉取是本次时间，读磁盘缓存是
 * 缓存文件的修改时间，仓库拿它判断缓存过没过期；[updatedAtEpochSecond] 是配置在
 * 服务器上的更新时间（响应的 `Last-Modified`，读缓存时从同目录的元信息文件还原），
 * 主界面刷新时拿它与手里的结果比对，换包了才重新解析。没有元信息的旧缓存会被当成
 * 过期，下次加载重新拉一次。
 */
@Immutable
data class TotalPayConfig(
    val tiers: List<TotalPayTier>,
    val fetchedAtEpochSecond: Long = 0L,
    val updatedAtEpochSecond: Long = 0L,
)

/** 一次取数的结果：拿到可展示的配置，或者连缓存都没有。 */
sealed interface TotalPayState {

    data class Ready(val config: TotalPayConfig) : TotalPayState

    data class Failed(val message: String) : TotalPayState
}
