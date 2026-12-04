package com.careful.hyperfvm.compose.data.newYear

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeTimeText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 「X年活动」的整份配置：年度声望奖励与限时送礼（百万消费），都来自 `new_year.xml`。
 *
 * 两块各管一页，某个块在配置里缺失时只把那一块留成 null，不影响另一页——
 * 与充值配置里「单笔那套整段缺失」的处理一致。
 *
 * [fetchedAtEpochSecond] 是这份配置取到的时间（在线拉取是本次时间，读磁盘缓存是
 * 缓存文件的修改时间）；[updatedAtEpochSecond] 是配置在服务器上的更新时间
 * （响应的 `Last-Modified`，读缓存时从同目录的元信息文件还原），主界面刷新时拿它
 * 与手里的结果比对，换包了才重新解析。没有元信息的旧缓存会被当成过期，下次加载重新拉一次。
 */
@Immutable
data class NewYearConfig(
    val popularity: PopularityRewards?,
    val limitedGift: LimitedGift?,
    val fetchedAtEpochSecond: Long = 0L,
    val updatedAtEpochSecond: Long = 0L,
)

/**
 * 年度声望奖励，对应配置里的 `<Popularity>`：一年内累计声望达到 `exp` 领取该档全部道具。
 *
 * [tiers] 已按档位序号升序排好；[deadlineText] 是 `receiveTimeDes` 去掉 HTML 标签后的原文
 * （「声望获得截止至…，奖励领取截止至…」），配置没写时由界面用
 * [startEpochSecond] / [claimEndEpochSecond] 拼出时间范围兜底。
 */
@Immutable
data class PopularityRewards(
    val tiers: List<PopularityTier>,
    val startEpochSecond: Long = 0L,
    val claimEndEpochSecond: Long = 0L,
    val deadlineText: String? = null,
)

/**
 * 一档声望奖励，对应 `<YearAward>` 下的一个 `<level>`。
 *
 * [level] 是档位序号（当前 1~18），[exp] 是这一档需要的累计声望，界面标题写
 * 「声望达到[exp]」。
 */
@Immutable
data class PopularityTier(
    val level: Int,
    val exp: Int,
    val items: List<RechargeItem>,
)

/**
 * 限时送礼（游戏内叫百万消费），对应配置里的 `<limit_reward>`。
 *
 * 三个大档位把累计消费切成 100 万 / 200 万 / 300 万三段，每段 16 个小档；
 * [description] 是配置里的 `reddes`（哪些消费能计入）。
 */
@Immutable
data class LimitedGift(
    val waves: List<LimitedGiftWave>,
    val startEpochSecond: Long = 0L,
    val endEpochSecond: Long = 0L,
    val description: String? = null,
)

/** 一个大档位（一波），[id] 对应配置里 `<award id="1">` 的 1~3。 */
@Immutable
data class LimitedGiftWave(
    val id: Int,
    val tiers: List<LimitedGiftTier>,
)

/**
 * 一个小档位，对应 `<step>`：累计消费 [needConsume] 点券领取 [items]。
 *
 * 界面标题写「累计消费[needConsume]点券」，与配置原值一致，不折算成「万」。
 */
@Immutable
data class LimitedGiftTier(
    val id: Int,
    val needConsume: Int,
    val items: List<RechargeItem>,
)

/** 一次取数的结果：拿到可展示的配置，或者连缓存都没有。 */
sealed interface NewYearState {

    data class Ready(val config: NewYearConfig) : NewYearState

    data class Failed(val message: String) : NewYearState
}

/**
 * 声望页顶部的说明文案：配置里的截止时间优先，没写时退回活动时间范围。
 *
 * 截止时间两侧的「声望获得」与「奖励领取」两个节点是活动最关键的规则，
 * 因此原文照搬，只把富文本标签去掉（见 [NewYearRepository] 的解析）。
 */
val PopularityRewards.tipsText: String
    get() = deadlineText?.takeIf { it.isNotBlank() }
        ?: if (startEpochSecond > 0L && claimEndEpochSecond > 0L) {
            "本期活动时间：${rechargeTimeText(startEpochSecond)}至${rechargeTimeText(claimEndEpochSecond)}"
        } else {
            "本期活动时间以游戏内为准"
        }

/** 日期展示按北京时间，与游戏内一致；百万消费页首的时间卡只要到天。 */
private val BeiJing: ZoneId = ZoneId.of("GMT+8")
private val GiftDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

/**
 * 活动开始 / 结束日期（`yyyy-MM-dd`）：百万消费页首的时间卡用，样式沿用仪表盘的时间概览卡。
 *
 * 直接取配置里的 `startTime` / `endTime`，按北京时间取日期。
 */
val LimitedGift.startDateText: String?
    get() = epochDateText(startEpochSecond)

val LimitedGift.endDateText: String?
    get() = epochDateText(endEpochSecond)

private fun epochDateText(epochSecond: Long): String? =
    if (epochSecond > 0L) {
        Instant.ofEpochSecond(epochSecond).atZone(BeiJing).format(GiftDateFormatter)
    } else {
        null
    }

/**
 * 限时送礼页顶部的说明文案：只讲计入消费的方式。
 *
 * 活动起止时间在页首单独成卡，不再在这里重复。
 */
val LimitedGift.tipsText: String
    get() = description?.takeIf { it.isNotBlank() } ?: "本期活动时间以游戏内为准"
