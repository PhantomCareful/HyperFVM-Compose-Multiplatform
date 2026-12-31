package com.careful.hyperfvm.compose.data.rechargeActivity

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 一期充值活动，对应 rechargeActivity.xml 里的一个 `<HolidayRechargeActivity>`（累计充值）
 * 或 `<HoliSingleRechargeActivity>`（单笔充值）节点。
 *
 * 配置里同时存着历史上各期：每期有独立的起止时间、活动说明与档位表，界面按服务器时间
 * 挑出「当前这一期」展示（见 [RechargeActivityRepository]）。
 *
 * [id] 是配置里的期号；[startEpochSecond] / [endEpochSecond] 是秒级时间戳，
 * 与游戏一致按北京时间解释；[description] 是配置里原样的活动说明，界面按
 * [descriptionText] 分段换行展示。
 */
@Immutable
data class RechargeActivity(
    val id: Int,
    val startEpochSecond: Long,
    val endEpochSecond: Long,
    val tiers: List<RechargeTier>,
    val description: String? = null,
)

/**
 * 一份配置里的全部内容。
 *
 * [weekly] 是累计充值（游戏内叫「周氪」）：达到金额领取前几档全部奖励；
 * [single] 是单笔充值（「单笔特惠」）：单笔达到金额领取该档对应的奖励；
 * [dailyPay] 是日氪：今天该用的一期（节日期间是活动期，其余日子是 0/0 默认期）；
 * [exchanges] 是兑换清单：只留 type 1~4 且当前在有效期内的条目；[exchangeTabAnchors]
 * 是各兑换分页的目录锚点（带 `exchangeTab` 的条目），不按有效期过滤。
 * 两套活动档期各自独立，仓库按当前时间分别挑出本期；配置里没有单笔那套时 [single] 为 null。
 *
 * [itemNames] 是名称补丁：活动配置与道具表都在同一份 config.data 包里，仓库把道具表里
 * 活动引用到的那些 id 的名称抽出来，卡片上直接用；道具表索引还没加载完、
 * 或数据包缺对应图标时，名称也不至于只能显示 id。
 *
 * [fetchedAtEpochSecond] 是这份配置取到的时间（秒级）：在线拉到时是本次时间，
 * 读磁盘缓存时是缓存文件的修改时间。
 *
 * [updatedAtEpochSecond] 是配置包在服务器上的更新时间，取自响应的 `Last-Modified`。
 * 每周四维护后才会变，主界面刷新时拿它与手里的结果比对，换包了才重新解析；
 * 服务器没给这个头时退化为 [fetchedAtEpochSecond]。
 */
@Immutable
data class RechargeConfig(
    val weekly: RechargeActivity,
    val single: RechargeActivity?,
    /** 日氪：今天该用的一期（节日期或 0/0 默认期），见 [DailyPayActivity]。 */
    val dailyPay: DailyPayActivity? = null,
    val exchanges: List<ExchangeEntry> = emptyList(),
    /**
     * 各兑换分页的目录锚点：配置里带 `exchangeTab` 的那几条（每页一条），不按有效期过滤。
     *
     * [exchanges] 只留当前有效的条目：活动结束后该期兑换整批过期，若只看它连分页锚点都找不到。
     * 仪表盘欢乐假期弹层优先按锚点认本期货币（锚点就是该页第一条兑换，消耗的正是本期货币）；
     * 官方下掉整期兑换（连锚点一起删）后，弹层改看奖励道具描述认货币，见 DashboardDetailSheet。
     */
    val exchangeTabAnchors: List<ExchangeEntry> = emptyList(),
    val itemNames: Map<String, String> = emptyMap(),
    val fetchedAtEpochSecond: Long = 0L,
    val updatedAtEpochSecond: Long = 0L,
)

/**
 * 一期「日氪」（每日充值），对应 `rechargeActivity.xml` 里的一个 `<daily_pay>`。
 *
 * 日氪是常驻玩法：`startday` / `endday` 都是 0 的那期就是平常日的默认档位，
 * 节日期间换成奖励更好的新一期；游戏按「今天落在哪期就用哪期，都不匹配就回默认期」挑。
 *
 * [startDay] / [endDay] 是配置里的 `yyyyMMdd` 整数；默认期没有起止时间，
 * [startDate] / [endDate] 为 null。档位表与周氪同构，配置里每档叫 `<step>`。
 */
@Immutable
data class DailyPayActivity(
    val id: Int,
    val startDay: Int,
    val endDay: Int,
    val tiers: List<RechargeTier>,
) {
    /** 常驻的默认期：没有起止日期，每天都按这套档位领。 */
    val isDefault: Boolean
        get() = startDay == 0 && endDay == 0

    val startDate: LocalDate?
        get() = dailyPayDate(startDay)

    val endDate: LocalDate?
        get() = dailyPayDate(endDay)
}

/** `yyyyMMdd` → 日期；0 或非法值返回 null。 */
fun dailyPayDate(day: Int): LocalDate? {
    if (day <= 0) return null
    return try {
        LocalDate.parse(day.toString(), DailyPayDayFormatter)
    } catch (_: Exception) {
        null
    }
}

private val DailyPayDayFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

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
 * 档位或兑换奖励里的一件道具，对应充值档位的 `<element>` 与兑换的 `<award><item>`。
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
 * 一条兑换项，对应 `<HolidayExchange>` 下的一个 `<exchange>`。
 *
 * [type] 1 节日兑换 / 2 限时兑换 / 3 长期兑换 / 4 其他兑换（5~10 不对用户展示，解析时就丢掉）；
 * [tab] 是配置里的 `exchangeTab`，整份配置只有 11 条目录锚点带这个属性，对应 [ExchangeTabTitles]；
 * [count] 是可兑换次数；[costs] 是 `<need>` 里的货币与道具（保持配置顺序），
 * [award] 是 `<award>` 里那唯一一件奖励。
 */
@Immutable
data class ExchangeEntry(
    val id: Int,
    val startEpochSecond: Long,
    val endEpochSecond: Long,
    val type: Int,
    val tab: Int?,
    val count: Int,
    val costs: List<ExchangeCost>,
    val award: RechargeItem,
)

/** 兑换需要付出的东西：货币或道具，界面上一律画成一张小卡。 */
@Immutable
sealed interface ExchangeCost {

    /** 道具 id，`x` + 十六进制，与 [RechargeItem.itemId] 同构。 */
    val itemId: String

    /**
     * 货币消耗，对应 `<point>`。
     *
     * [type] 1 点券 / 2 金币 / 3 礼券 / 4 威望币 / 5 魅力币；[itemId] 是货币自己的
     * 道具 id（直接拿来显示图标）；[value] 是数量。
     */
    @Immutable
    data class Point(val type: Int, override val itemId: String, val value: Int) : ExchangeCost

    /** 道具消耗，对应 `<need>` 里的 `<item>`；[bound] 只管要不要显示绑定角标。 */
    @Immutable
    data class Item(override val itemId: String, val num: Int, val bound: Boolean) : ExchangeCost
}

/** 兑换清单的四个 Tab 标题，下标 0 对应配置里的 type 1。 */
val ExchangeTypeTitles = listOf("节日兑换", "限时兑换", "长期兑换", "其他兑换")

/** 「限时兑换」的 type 值：美食大赛的券兑换都挂在这一档下（见 [ExchangeTypeTitles]）。 */
const val LimitedExchangeType = 2

/** 「欢乐假期」的 `exchangeTab` 分页号：仪表盘弹层优先按这条目录锚点认本期货币（粉红钱罐罐）。 */
const val HappyHolidayExchangeTab = 3

/** `exchangeTab` 的值 → 子版块名（取自配置注释，实际只出现 1~11）。 */
val ExchangeTabTitles: Map<Int, String> = mapOf(
    1 to "每日累充",
    2 to "美食悬赏",
    3 to "欢乐假期",
    4 to "三岛福利",
    5 to "金卡礼券",
    6 to "返场生肖",
    7 to "食神谱",
    8 to "背包兑换",
    9 to "结晶祝福",
    10 to "四叶草",
    11 to "新手累充",
)

/**
 * 美食大赛的兑换券：食神券、厨师券，以及历史上各种「XX美味券」（自助餐、时光机…）。
 *
 * 美味券的名字每轮都可能换，所以按「美味券」结尾判断，不写死道具 id。
 */
fun isFoodContestTicket(name: String): Boolean =
    name == "食神券" || name == "厨师券" || name.endsWith("美味券")

/**
 * 美食大赛弹层里的兑换清单：限时兑换里需要 [isFoodContestTicket] 那些券的条目。
 *
 * 大赛无缝接下一轮时，新旧两轮的兑换会同时出现在清单里：只留结束时间最晚的那一轮，
 * 老一轮整批隐藏。券名从配置包的道具表取（[RechargeConfig.itemNames]），
 * 取不到名字的条目当不是券处理。
 */
fun foodContestExchanges(
    exchanges: List<ExchangeEntry>,
    nameOf: (String) -> String?,
): List<ExchangeEntry> {
    val matched = exchanges.filter { entry ->
        entry.type == LimitedExchangeType && entry.costs.any { cost ->
            nameOf(cost.itemId)?.let(::isFoodContestTicket) == true
        }
    }
    val latestEnd = matched.maxOfOrNull { it.endEpochSecond } ?: return emptyList()
    return matched.filter { it.endEpochSecond == latestEnd }
}

/** 套餐 / 技能书箱奖励的名字后缀：去掉后就是卡片名（可能比目录主名短）。 */
private val PackageSuffixes = listOf("二转套餐", "一转套餐", "转职套餐", "技能书箱")

/**
 * 美食大赛的返场卡片名单：从本轮兑换的奖励里推卡片主名，按兑换顺序去重。
 *
 * 奖励的写法每张卡不一样：有的卡片本体直接能换（道具 id 就是卡图 id），有的只能换
 * 一转 / 二转套餐或技能书箱（名字带后缀）——这些都算返场。宝箱、券之类的奖励
 * 推不出卡片，自然被筛掉。[nameOf] 与 [foodContestExchanges] 用同一份名称来源。
 */
fun foodContestCardNames(
    exchanges: List<ExchangeEntry>,
    nameOf: (String) -> String?,
): List<String> = exchanges.mapNotNull { entry -> awardCardName(entry.award, nameOf) }.distinct()

/** 奖励 → 卡片主名：卡片本体按卡图 id 反查；套餐 / 技能书箱去掉后缀后按名字找卡。 */
private fun awardCardName(award: RechargeItem, nameOf: (String) -> String?): String? {
    // 卡片本体的奖励道具 id 就是卡图 id，直接反查出整张卡。
    CardCatalog.cardOf(award.itemId)?.let { return it.primaryName }
    val name = nameOf(award.itemId) ?: return null
    val suffix = PackageSuffixes.firstOrNull(name::endsWith) ?: return null
    val base = name.removeSuffix(suffix).trim()
    if (base.isEmpty()) return null
    // 先按形态名精确对；对不上再按主名后缀找——「水果塔」「时光机」「计时器」这类
    // 套餐名比目录里的主名短（美味水果塔 / 13周年时光机 / 美味计时器）。
    return CardCatalog.cardNamed(base)?.primaryName
        ?: CardCatalog.cards.firstOrNull { it.primaryName.endsWith(base) }?.primaryName
}

/**
 * 一次取数的结果。
 *
 * [Ready.stale] 为 true 表示这次没能从游戏服务器拿到新配置，展示的是上一次
 * 成功获取的缓存（内存或磁盘）；界面据此提示「数据可能不是最新」。
 */
sealed interface RechargeActivityState {

    data class Ready(
        val config: RechargeConfig,
        val stale: Boolean = false,
    ) : RechargeActivityState

    data class Failed(val message: String) : RechargeActivityState
}

/**
 * 一次主动刷新的结果。
 *
 * 与 [RechargeActivityState] 的区别在「没变」这一档：HEAD 探测到 `Last-Modified`
 * 与上次相同、条件请求返回 304、或下载回来的包哈希与上次相同，都说明服务器上的配置
 * 与手里这份一致，此时不必解密解析，也不该把界面提示成「刷新成功」或「刷新失败」。
 */
sealed interface RechargeRefreshResult {

    /** 服务器上的配置与手里这份相同；[state] 就是可以继续展示的那份数据。 */
    data class Unchanged(val state: RechargeActivityState.Ready) : RechargeRefreshResult

    /** 拿到了新配置并解析成功。 */
    data class Updated(val state: RechargeActivityState.Ready) : RechargeRefreshResult

    /** 没拿到配置（网络或解析失败），[fallback] 是手里原有的数据，可能为 null。 */
    data class Failed(val fallback: RechargeActivityState.Ready?) : RechargeRefreshResult
}

/** 日期时间统一按北京时间展示，与游戏内一致。 */
private val BeiJing: ZoneId = ZoneId.of("GMT+8")

private val TimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

private val MinuteFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

/** 秒级时间戳 → 「2026-11-26 10:10:00」。 */
fun rechargeTimeText(epochSecond: Long): String =
    Instant.ofEpochSecond(epochSecond).atZone(BeiJing).format(TimeFormatter)

/** 秒级时间戳 → 「2026-12-31 10:00」。兑换截止时间用它：日期不够精确，秒又太长。 */
fun rechargeDateTimeText(epochSecond: Long): String =
    Instant.ofEpochSecond(epochSecond).atZone(BeiJing).format(MinuteFormatter)

/** 本期活动时间，形如「2026-11-26 10:10:00至2026-12-03 10:00:00」。 */
val RechargeActivity.timeRangeText: String
    get() = "${rechargeTimeText(startEpochSecond)}至${rechargeTimeText(endEpochSecond)}"

/**
 * 活动说明的成品文案，直接取配置里的 `acticityDesc`。
 *
 * 配置把几句话用 `|` 串在一起（如「……逾期将无法领取|本期活动时间：……」），这里一段一行拼好，
 * 交给 Text 自然换行；配置里用的是英文逗号，展示前统一换成中文逗号；
 * 空段直接丢掉，整段缺失时返回 null，界面再回退到 [timeRangeText]。
 */
val RechargeActivity.descriptionText: String?
    get() {
        val lines = description
            ?.split('|')
            ?.map { it.trim().replace(',', '，') }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        return lines.takeIf { it.isNotEmpty() }?.joinToString("\n")
    }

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

/**
 * 道具卡星级角标用的等级：0 表示没有等级概念，不叠角标（返回 null）。
 *
 * 1 级起由数据包 `star_image_1..16` 出图；显式标注的 0 星只出现在礼包候选行
 * （见 `BagEntry.starLevel`），奖励配置里的 0 表示没有等级概念，不叠角标。
 */
val RechargeItem.starBadgeLevel: Int?
    get() = level.takeIf { it > 0 }
