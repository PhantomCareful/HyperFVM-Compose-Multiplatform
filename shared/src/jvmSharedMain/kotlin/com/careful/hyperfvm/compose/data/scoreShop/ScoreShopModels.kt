package com.careful.hyperfvm.compose.data.scoreShop

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 与项目其它时间口径一致：游戏里每周四 11:00 的轮换按北京时间。 */
private val BeijingZone: ZoneId = ZoneId.of("GMT+8")

/** 「下次轮换」的展示格式：精确到分钟就够，秒对不上也不影响判断。 */
private val RotationFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

/**
 * 积分商城的一件商品：配置 `scoreshop.xml` 里 `<mysteryshop>` / `<blackshop>` 的一条 `<item>`。
 *
 * 配置注释写明：`num` 是所需积分、`discount` 是折扣率（1 = 1 折、10 = 原价）。
 * 游戏真正扣的积分是 `num * discount / 10` 取整（见反编译的 `ScoreSale.as`），
 * 所以界面按 [actualPrice] 展示，打折时再附上原价。
 */
@Immutable
data class ScoreShopItem(
    /** 道具 id，`0x…` 已统一成图床 / 数据包用的 `x…` 写法。 */
    val itemId: String,
    /** 配置里的道具名，自带「(30天)」这类有效期后缀，与游戏里一致。 */
    val name: String,
    /** 配置里的原价积分（`num`）。 */
    val price: Int,
    /** 折扣率：1~10，1 = 1 折、10 = 原价。 */
    val discount: Int,
    /** 第几组（1 起），每周四 11:00 轮换。 */
    val group: Int,
    /** 是否绑定：神秘商人全绑定、黑市商人全不绑定，仍按配置里的 `isBind` 读。 */
    val bound: Boolean,
) {

    /** 实付积分：与游戏一致，按 `num * discount / 10` 取整。 */
    val actualPrice: Int get() = price * discount / 10

    /** 是否打折：1~9 才在界面上写折扣，10 是原价。 */
    val discounted: Boolean get() = discount in 1..9
}

/**
 * 整份积分商城配置：说明文案 + 两个商人各自按组分桶的商品表。
 *
 * [mysteryGroups] / [blackGroups] 的下标是「组号 - 1」，组内按折扣从低到高排
 * （与游戏列表的排序一致）；[groupCount] 取两个商人的最大组数，
 * 配置补到第 7 组时轮换会自动跟上，不写死 7。
 */
@Immutable
data class ScoreShopConfig(
    /** `<describe>` 的说明文案，已按行拆好（`<br>` 转换行）。 */
    val description: String,
    /** 神秘商人（`<mysteryshop>`）按组分桶。 */
    val mysteryGroups: List<List<ScoreShopItem>>,
    /** 黑市商人（`<blackshop>`）按组分桶。 */
    val blackGroups: List<List<ScoreShopItem>>,
) {

    /** 轮换的组数：当前包是 6 组，取配置里的最大组号。 */
    val groupCount: Int get() = maxOf(mysteryGroups.size, blackGroups.size)

    /** 神秘商人第 [group] 组的商品；组号或数据越界时为空。 */
    fun mysteryGroup(group: Int): List<ScoreShopItem> = mysteryGroups.getOrNull(group - 1).orEmpty()

    /** 黑市商人第 [group] 组的商品；组号或数据越界时为空。 */
    fun blackGroup(group: Int): List<ScoreShopItem> = blackGroups.getOrNull(group - 1).orEmpty()
}

/** 积分商城页的数据状态：只有「有配置」与「暂无配置」两档。 */
sealed interface ScoreShopState {

    /** 配置已就绪。 */
    data class Ready(val config: ScoreShopConfig) : ScoreShopState

    /** 包里没有这份配置，或读包失败：界面提示「暂无配置」并给重试入口。 */
    data object Missing : ScoreShopState
}

/**
 * 一周的售卖周期：某个周四 11:00 到下一个周四 10:59，加上这一周在售的组号。
 *
 * 组号按配置组数循环，不同周可能落在同一组；时间点与组号合在一起才说清
 * 「哪一周卖什么」，顶栏 summary 与周次菜单都按它展示。
 */
@Immutable
data class ScoreShopPeriod(
    /** 这一周开始时刻（周四 11:00 北京时间）的 epoch 秒。 */
    val startEpochSecond: Long,
    /** 这一周在售的组号（1 起）；配置组数非正时为 0。 */
    val group: Int,
) {

    /** 这一周开始的时刻。 */
    val start: Instant get() = Instant.ofEpochSecond(startEpochSecond)
}

/**
 * 积分商城的轮换推算：每周四 11:00（北京时间）换到下一组。
 *
 * 游戏客户端不自己算组号：当前组由服务器报文 `CResponseScoreShopInfo` 的
 * `m_iMysteryGroup` / `m_iBlackGroup` 下发（见反编译的 `TDScoreShopUI.as`），
 * 配置与服务端都没有「哪一周是第几组」的说明。这里按锚点推算：
 * 2026-12-03（周四）11:00 在售第 1 组——当天正是最近一次包更新
 * （config.data 的 Last-Modified 为 12/3 11:45），之后每 7 天一组、按配置组数循环，
 * 因此可以推出后续任意一周的售卖内容。
 *
 * 组数取配置的最大组号（当前两个商人都只有 6 组）而不是写死 7：
 * 写死 7 会让第 7 周两个商城都空一周，配置补到第 7 组后这里会自动跟上。
 */
object ScoreShopRotation {

    /** 一轮 7 天。 */
    private const val PeriodSeconds = 7L * 24L * 60L * 60L

    /** 锚点：2026-12-03 11:00 北京时间 = 第 1 组。 */
    private val AnchorEpochSecond: Long =
        LocalDateTime.of(2026, 12, 3, 11, 0).atZone(BeijingZone).toEpochSecond()

    /** [now] 所在的周序号：0 = 锚点那一周，可为负。 */
    fun currentIndex(now: Instant): Long =
        Math.floorDiv(now.epochSecond - AnchorEpochSecond, PeriodSeconds)

    /** 第 [index] 周的在售周期；组号按 [groupCount] 循环，[groupCount] 非正时组号为 0。 */
    fun periodAt(index: Long, groupCount: Int): ScoreShopPeriod =
        ScoreShopPeriod(
            startEpochSecond = AnchorEpochSecond + index * PeriodSeconds,
            group = if (groupCount <= 0) {
                0
            } else {
                Math.floorMod(index, groupCount.toLong()).toInt() + 1
            },
        )

    /** 从 [now] 所在这一周起、连续 [count] 周（含当前周）的售卖周期。 */
    fun periods(now: Instant, groupCount: Int, count: Int): List<ScoreShopPeriod> {
        if (groupCount <= 0 || count <= 0) return emptyList()
        val first = currentIndex(now)
        return List(count) { offset -> periodAt(first + offset, groupCount) }
    }

    /** 轮换时刻的展示文案（北京时间，精确到分钟）。 */
    fun format(instant: Instant): String = instant.atZone(BeijingZone).format(RotationFormatter)
}
