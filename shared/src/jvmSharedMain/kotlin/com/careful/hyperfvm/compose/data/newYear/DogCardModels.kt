package com.careful.hyperfvm.compose.data.newYear

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeTimeText

/**
 * 「幸运转转 / 豪华转转」的整份配置，来自游戏配置 `dog_card.xml`。
 *
 * 两页共用这一份文件：
 * - `<choujiang>`：幸运转转，只取 id 2~4 的奖池（常规奖池与两级保底），`<discount>` 是限时折扣；
 * - `<super_choujiang>`：豪华转转，只有一个奖池，每条带直接兑换的幸运星数；
 * - `<rules>`：两页的规则说明，`<normal>` 给幸运转转、`<advanc>` 给豪华转转。
 *
 * [fetchedAtEpochSecond] 是这份配置取到的时间（在线拉取是本次时间，读磁盘缓存是
 * 缓存文件的修改时间）；[updatedAtEpochSecond] 是配置在服务器上的更新时间
 * （响应的 `Last-Modified`，读缓存时从同目录的元信息文件还原）。
 *
 * [itemNames] 是配置里自带的道具名（道具 id → 名称）：新道具可能还没进数据包，
 * 界面上拿它兜底，免得卡片上只写着 `x13b8d730` 这样的 id。
 */
@Immutable
data class DogCardConfig(
    val luckyPools: List<LuckyDrawPool>,
    val luxuryEntries: List<LuxuryDrawEntry>,
    val luckyRules: List<String> = emptyList(),
    val luxuryRules: List<String> = emptyList(),
    val discount: LuckyDrawDiscount? = null,
    val itemNames: Map<String, String> = emptyMap(),
    val fetchedAtEpochSecond: Long = 0L,
    val updatedAtEpochSecond: Long = 0L,
)

/**
 * 幸运转转的一个奖池，对应 `<choujiang>` 里的一个 `<pool>`。
 *
 * [id] 1 是转盘上循环滚动的那几格（界面上不展示），2~4 才是三个小节；
 * [needConsume] 是保底累计的点券，常规奖池为 0，界面标题写「小保底（35000点券）」。
 */
@Immutable
data class LuckyDrawPool(
    val id: Int,
    val needConsume: Int,
    val items: List<RechargeItem>,
)

/**
 * 豪华转转的一条兑换项，对应 `<super_choujiang><pool>` 下的 `<item>`。
 *
 * [cost] 是直接兑换需要的幸运星数量（游戏里也可以花幸运星随机抽，这里只展示兑换价）。
 */
@Immutable
data class LuxuryDrawEntry(
    val item: RechargeItem,
    val cost: Int,
)

/**
 * 幸运转转的限时折扣，对应 `<choujiang>` 里的 `<discount>`。
 *
 * [value] 是折数（8 = 8 折）；只有当前时间落在 [startEpochSecond]~[endEpochSecond]
 * 之间才需要在页首提示，判定见 [isActive]。
 */
@Immutable
data class LuckyDrawDiscount(
    val value: Int,
    val startEpochSecond: Long,
    val endEpochSecond: Long,
)

/** 当前时间是否落在折扣期内；时间缺失（0）时一律不算。 */
fun LuckyDrawDiscount.isActive(nowEpochSecond: Long = System.currentTimeMillis() / 1000L): Boolean =
    startEpochSecond > 0L && endEpochSecond >= startEpochSecond && nowEpochSecond in startEpochSecond..endEpochSecond

/** 折扣期内的提示文案：「抽奖8折活动已开启，活动时间：…至…」。 */
val LuckyDrawDiscount.tipsText: String
    get() = "抽奖${value}折活动已开启，活动时间：" +
        "${rechargeTimeText(startEpochSecond)}至${rechargeTimeText(endEpochSecond)}"

/** 规则说明缺失时的兜底文案，与其它活动页的口径一致。 */
private const val DefaultRulesText = "活动规则以游戏内为准"

/** 幸运转转页首的规则卡正文：`<normal>` 下的 `<row>` 一行一条。 */
val DogCardConfig.luckyRulesText: String
    get() = luckyRules.joinToString("\n").ifEmpty { DefaultRulesText }

/** 豪华转转页首的规则卡正文：`<advanc>` 下的 `<row>` 一行一条。 */
val DogCardConfig.luxuryRulesText: String
    get() = luxuryRules.joinToString("\n").ifEmpty { DefaultRulesText }

/** 一次取数的结果：拿到可展示的配置，或者连缓存都没有。 */
sealed interface DogCardState {

    data class Ready(val config: DogCardConfig) : DogCardState

    data class Failed(val message: String) : DogCardState
}
