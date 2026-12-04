package com.careful.hyperfvm.compose.data.luckyEgg

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 欢乐扭蛋（active_egg.xml）解析后的全部展示数据。
 *
 * 数据源是活动配置本身，进程内只留一份解析结果（见 [LuckyEggRepository]）：
 * 仪表盘的扭蛋卡、活动说明弹层、奖励清单与累计好礼都读同一个对象。
 */
@Immutable
data class LuckyEggActivity(
    val times: LuckyEggTimes,
    /** `<rules>` 聚合后的纯文本，不同行之间用换行分隔。 */
    val rules: String,
    /** `<ShowList>` 按 `<poolTypes>` 分组后的奖品清单，顺序与配置一致。 */
    val sections: List<LuckyEggSection>,
    /** `<awards>` 的累计次数奖励，按 needCost 从小到大。 */
    val awards: List<LuckyEggAward>,
) {
    /** 奖励清单里的奖品总数。 */
    val itemCount: Int get() = sections.sumOf { it.items.size }
}

/**
 * 欢乐扭蛋配置的加载结果。
 *
 * 配置只读游戏配置包 `config.data`（见 [LuckyEggRepository]）：
 * - [Ready]：读到活动配置，仪表盘卡片、活动弹层与二级页都按这份数据渲染；
 * - [Missing]：包里没有这份文件（或解析失败），卡片右侧提示「暂无配置」。
 */
@Immutable
sealed interface LuckyEggState {

    /** 活动配置解析成功。 */
    data class Ready(val activity: LuckyEggActivity) : LuckyEggState

    /** 包里没有 `active_egg.xml`，或内容解析不出来：界面提示「暂无配置」。 */
    data object Missing : LuckyEggState
}

/**
 * 活动的四个关键时间点，直接取自 `<time>` 节点。
 *
 * 时间戳按北京时间解释：配置由官方按 GMT+8 生成，不随设备时区变化，
 * 与仪表盘其它活动的时间展示口径一致。
 */
@Immutable
data class LuckyEggTimes(
    val startEpochSecond: Long,
    val endEpochSecond: Long,
    val rechargeStartEpochSecond: Long,
    val rechargeEndEpochSecond: Long,
) {
    fun isStarted(nowEpochSecond: Long = nowEpochSecond()): Boolean = nowEpochSecond >= startEpochSecond

    fun isEnded(nowEpochSecond: Long = nowEpochSecond()): Boolean = nowEpochSecond >= endEpochSecond

    /** 活动是否正在进行（已开始且未结束）。 */
    fun isOngoing(nowEpochSecond: Long = nowEpochSecond()): Boolean =
        isStarted(nowEpochSecond) && !isEnded(nowEpochSecond)

    /** 活动开始到结束的进度（0..1）：没开始时为 0，结束后停在 1。 */
    fun progress(nowEpochSecond: Long = nowEpochSecond()): Float {
        if (endEpochSecond <= startEpochSecond) return if (isEnded(nowEpochSecond)) 1f else 0f
        val elapsed = (nowEpochSecond - startEpochSecond).toFloat()
        return (elapsed / (endEpochSecond - startEpochSecond).toFloat()).coerceIn(0f, 1f)
    }

    /**
     * 卡片右侧的状态文案，与仪表盘其它卡同一套写法：
     * 未开始「未开始」/ 进行中「第几天/总天数」/ 已结束「暂无」。
     *
     * 进行中用「X/Y」而不是百分比：卡片背景的进度条由 DashboardEntry 从这个
     * 格式直接解析，和每日签到、双爆那些卡走同一条路径。
     *
     * 结束后不写「已结束」而写「暂无」：活动配置可能只是上一轮的，
     * 结束意味着当前没有进行中的活动，等 config.data 下一次更新带新的配置。
     */
    fun statusText(nowEpochSecond: Long = nowEpochSecond()): String {
        if (!isStarted(nowEpochSecond)) return "未开始"
        if (isEnded(nowEpochSecond)) return "暂无"
        val totalDays = (((endEpochSecond - startEpochSecond) + SecondsPerDay - 1) / SecondsPerDay)
            .coerceAtLeast(1L)
        val elapsedDays = ((nowEpochSecond - startEpochSecond) / SecondsPerDay) + 1
        return "${elapsedDays.coerceIn(1L, totalDays)}/$totalDays"
    }
}

/** 奖励清单里的一个奖品：图片 id 已统一成 `x` + 十六进制。 */
@Immutable
data class LuckyEggShowItem(
    val imageId: String,
    val name: String,
)

/** 奖励清单的一个版块（武器宝石 / 防御卡片 / 魅力时装 / 稀有道具）。 */
@Immutable
data class LuckyEggSection(
    val typeId: Int,
    val title: String,
    val items: List<LuckyEggShowItem>,
)

/**
 * 一档累计次数奖励。
 *
 * [title] 是配置里的 `des`（如「累计扭蛋10次」），[giftId] 是礼包道具 id，
 * 礼包的具体内容去 card_desc.xml 里按这个 id 查。
 */
@Immutable
data class LuckyEggAward(
    val posId: Int,
    val needed: Int,
    val title: String,
    val giftId: String,
)

/** 当前时间（秒），抽成函数方便界面按固定时刻测试。 */
internal fun nowEpochSecond(): Long = System.currentTimeMillis() / 1000L

/** 一天包含的秒数，用来把活动时长换算成天数。 */
private const val SecondsPerDay = 86_400L

/** 日期展示统一按北京时间，弹层里的时间卡只到天。 */
private val BeiJing: ZoneId = ZoneId.of("GMT+8")
private val SheetTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

/** 把一个秒级时间戳格式化成弹层日期卡上的文案（只要日期）。 */
fun luckyEggTimeText(epochSecond: Long): String =
    Instant.ofEpochSecond(epochSecond).atZone(BeiJing).format(SheetTimeFormatter)
