package com.careful.hyperfvm.compose.data.dashboard

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * 仪表盘卡片的编号。
 *
 * 枚举顺序是卡片自上而下的默认顺序，
 * 首次进入时按这个顺序展示；用户拖动排序后以本地保存的顺序为准。
 * [title] 是卡片标题文案。
 *
 * 顶部两张入口卡（温馨礼包、更新公告）固定成一组，见
 * [DashboardSlot.GiftPair]，其余卡片各占一行。App 公告（`global_notification`）不单独成卡；
 * 声望翻倍也不单独成卡，它的状态并进了美食悬赏的副标题。
 *
 * [LuckyEgg] 首次出现时排在列表末尾；
 * 它与其它卡一样参与拖动排序与卡片管理。
 */
enum class DashboardCardId(val title: String) {
    MonthEnd("月末提醒"),
    SweetGift("温馨礼包"),
    UpdateNotice("官方动态"),
    DoubleExplosion("双爆信息"),
    DailyCheckIn("每日签到"),
    Fertilization("施肥活动"),
    BirthdayActivity("福利打卡"),
    Bounty("美食悬赏"),
    LuckyMoney("抢红包"),
    ThreeIslands("三岛福利"),
    FoodContest("美食大赛"),
    CampTask("营地任务"),
    CrossServerTeamUp("助人为乐"),
    HappyHoliday("欢乐假期"),
    WorldBoss("巅峰对决"),
    AnimalActivity("走马观花"),
    SweetIsland("甜蜜岛"),
    TransferDiscount("二转打折"),
    CryStoneDiscount("结晶强化打折"),
    DailyRecharge("日氪"),
    MillionConsumption("百万消费"),
    LuckyEgg("欢乐扭蛋"),
}

/**
 * 固定展示、不能单独隐藏的卡片。
 *
 * 这两张卡由卡片组件按固定顺序画在同一行里；它们纯粹是入口，
 * 不需要数据源与开关，所以不占枚举。
 */
val DashboardCardId.isPairedWithGift: Boolean
    get() = this == DashboardCardId.SweetGift || this == DashboardCardId.UpdateNotice

/**
 * 仪表盘上的一组卡片。
 *
 * 绝大多数卡独占一行；顶部两张入口卡固定成一组，作为整体参与排序，
 * 所以在顺序、拖动和卡片管理里都只算一项。
 */
sealed interface DashboardSlot {

    /** 独占一行的普通卡片。 */
    data class Single(val id: DashboardCardId) : DashboardSlot

    /** 顶部两张入口卡（温馨礼包 / 更新公告）：固定显示，不参与显隐。 */
    data object GiftPair : DashboardSlot

    companion object {

        /** 存进 SharedPreferences 的标记，普通卡直接存枚举名。 */
        const val PairToken = "giftPair"

        /** 默认顺序：按枚举顺序排，顶部这几张固定的卡归到同一个 [GiftPair]。 */
        val defaults: List<DashboardSlot> = DashboardCardId.entries
            .map(::of)
            .distinct()

        fun of(id: DashboardCardId): DashboardSlot =
            if (id.isPairedWithGift) GiftPair else Single(id)

        /** 读取时兼容 `SweetGift` / `UpdateNotice` 两个旧键，统一归成 [GiftPair]。 */
        fun fromToken(token: String): DashboardSlot? {
            if (token == PairToken) return GiftPair
            val id = DashboardCardId.entries.firstOrNull { it.name == token } ?: return null
            return of(id)
        }
    }
}

/** 存盘用的字符串：固定的那一组用固定标记，其余用卡片枚举名。 */
val DashboardSlot.token: String
    get() = when (this) {
        DashboardSlot.GiftPair -> DashboardSlot.PairToken
        is DashboardSlot.Single -> id.name
    }

/** 固定的那一组永远显示；普通卡看它有没有被关掉。 */
fun DashboardSlot.isVisible(hidden: Set<DashboardCardId>): Boolean = when (this) {
    DashboardSlot.GiftPair -> true
    is DashboardSlot.Single -> id !in hidden
}

/** 卡片状态文案里的固定值。 */
object DashboardStatus {
    /** 首屏数据还没回来时的占位文案「请等待...」。 */
    const val Pending = "请等待…"

    /** 数据源返回缺失或格式对不上时的兜底。 */
    const val Failed = "获取失败"

    /** 这张卡当前没有活动；弹层标题会因此加上「（上一轮）」。 */
    const val None = "暂无"
}

/** 「12/21」这类进行中的数字状态，也是唯一会在卡片背景上画进度的状态。 */
private val RatioStatus = Regex("""^(\d+)/(\d+)$""")

/**
 * 卡片的整体外观，把「底色」与「强调色」两个维度归并成四种组合，
 * 具体的取色规则全在 `dashboardCardPalette` 里，数据层只需要选型号。
 *
 * - [Neutral]：普通白底卡，绝大多数卡都是这种；
 * - [Green]：状态绿底卡 —— 全天双爆、今日开启的走马观花与甜蜜岛、可以领奖的每日签到；
 * - [GreenProgress]：白底，只有进度底与 X/Y 用绿 —— 声望翻倍开启的美食悬赏；
 * - [Red]：WarningCard同款的醒目红 —— 今日抢红包（恭喜发财）。
 */
enum class DashboardStyle { Neutral, Green, GreenProgress, Red }

/** 弹层里的一行时间。
 *
 * [label] 是左侧标签（开始时间 / 全天双爆等），[value] 是日期或时间段。
 * [highlight] 只对整行时间卡（[DashboardTimesLayout.Full]）生效：这一行值得强调时
 * 换成绿底卡，文字走版本卡那套配色。
 */
@Immutable
data class DashboardTimeLine(
    val label: String,
    val value: String,
    val highlight: Boolean = false,
)

/**
 * 弹层时间区的排布：
 * - [Grid]：两列概览卡（默认）；
 * - [Full]：每行一张标准卡（双爆：标题在上、摘要在下）；
 * - [Stacked]：每行一张概览卡（福利打卡：沿用概览卡的标签 + 数值内部布局，只占满整行）。
 */
enum class DashboardTimesLayout { Grid, Full, Stacked }

/**
 * 弹层里的一行强化档位（结晶强化打折用）。
 *
 * [label] 是左侧档位（「0到1」），[value] 是右侧的保险金数值；
 * [highlight] 表示这一档正在打折，渲染时换成 Important 强调色。
 */
@Immutable
data class DashboardLevelRow(
    val label: String,
    val value: String,
    val highlight: Boolean = false,
)

/**
 * 弹层里的一场活动（抢红包 / 走马观花 / 甜蜜岛）。
 *
 * [date] 是场次日期（`yyyy-MM-dd`），[time] 是场次时段（`HH:mm - HH:mm`），
 * 场次卡拿它们当标题与摘要；[description] 是额外的场次信息（抢红包的红包金额与个数），
 * 手机上是两行、PAD 上合成一行，其余活动为 null。
 * 起止时间戳留着给「长按添加到系统日历」用，同样按北京时间解释。
 */
@Immutable
data class DashboardSession(
    val beginEpochSecond: Long,
    val endEpochSecond: Long,
    val date: String,
    val time: String,
    val description: String? = null,
)

/** 场次卡片的排布：两列网格（岛类活动）或整行大卡（抢红包）。 */
enum class DashboardSessionLayout { Grid, Full }

/**
 * 弹层底部的按钮：营地任务顺序表这类外链，以及巅峰对决的「赛季规则 / 赛季奖励」
 * （指向 B 站图文动态，点开就在 App 内解析阅读）。
 */
@Immutable
data class DashboardLink(val label: String, val url: String)

/**
 * 弹层底部的站内入口按钮：只放一个跳转，不重复展示内容直达已有的数据。
 *
 * [routeId] 与导航层 `Route.id` 同一套写法（如 `limitedGift`），界面层再映射成路由；
 * 数据层不引用导航包，避免两头耦合。
 */
@Immutable
data class DashboardSheetEntry(val label: String, val routeId: String)

/**
 * 弹层「本期新卡」（福利打卡）的一个形态：形态名 + 形态卡图 id。
 *
 * [image] 是形态小图 id（`x` + 十六进制，如 `x11123040`）；静态大图在界面层拼 `_big`，
 * 图片都按同一 id 直读官方 CDN 游戏素材（数据包还没带的新卡也能第一时间看到），
 * 动态形象由 `CardAnimations` 按同一 id 下载对应的 SWF。
 */
@Immutable
data class DashboardNewCardForm(
    val name: String,
    val image: String,
)

/**
 * 弹层「米苏来信」（福利打卡）的来信：抬头、正文与附件道具。
 *
 * [title] 是 `<content>` 的第一行（抬头），单独成一行；[body] 是其余各行首尾拼成的完整正文
 * （XML 里的行只是按宽度折断，行与行之间直接相连）。[awardId] 是 `<award>` 里附件道具的
 * id（`x` + 十六进制，如 `x13af82e0`），具体内容在渲染时去 `card_desc.xml` 的道具表里取。
 */
@Immutable
data class DashboardMail(
    val title: String,
    val body: String,
    val awardId: String? = null,
)

/**
 * 卡片点击后弹出的详情。
 *
 * 各卡按需填字段：时间概览卡、卡片名单（SmallTitle + 防御卡 Card）、
 * 「米鼠的图」预览卡、场次、底部链接按钮。活动状态不在这里重复展示——卡片上已经有了。
 * [title] 已经算好「（上一轮）」后缀，界面直接拿来当弹层标题。
 */
@Immutable
data class DashboardSheet(
    val title: String,
    /** 这一轮没有活动、弹层里看到的是上一轮安排；弹层顶部补一句说明。 */
    val previousRound: Boolean = false,
    /** 错误色提示卡的文案；为空则不显示。 */
    val errata: String? = null,
    val times: List<DashboardTimeLine> = emptyList(),
    val timesLayout: DashboardTimesLayout = DashboardTimesLayout.Grid,
    /**
     * 时间概览卡正下方的站内入口按钮（美食大赛的「查看奖励与任务清单」）。
     * 与底部 [entry] 分开：这个按钮要紧跟开始 / 结束日期，放在弹层最上面。
     */
    val timesEntry: DashboardSheetEntry? = null,
    val sectionTitle: String? = null,
    val cards: List<String> = emptyList(),
    /**
     * 本期新卡的形态（不转 / 一转 / 二转，福利打卡用）：弹层据此铺形态大图墙与入口卡，
     * 入口卡是否可点由防御卡全能数据库是否收录决定。
     */
    val newCardForms: List<DashboardNewCardForm> = emptyList(),
    /**
     * 米苏来信（福利打卡）：抬头 / 正文与附件道具 id，弹层在「本期新卡」下面铺
     * 「米苏来信」分节；附件道具的资料卡在渲染时从道具表取。
     */
    val mail: DashboardMail? = null,
    /** 强化档位行（结晶强化打折）：每档一张卡，打折的档位换成强调色。 */
    val levels: List<DashboardLevelRow> = emptyList(),
    /** 本地卡片目录版本不够时的提示卡文案。 */
    val tips: String? = null,
    /** 这张卡相关的「米鼠的图」，存数据图基础名（目录或仪表盘专用图），界面直接铺预览卡。 */
    val images: List<String> = emptyList(),
    /**
     * 弹层里直接铺声望奖励档位（美食悬赏用）：米鼠的图就是这张奖励表，不再重复放图。
     * 数据在渲染时从 `NewYearRepository` 取，与内容直达的声望奖励页同源。
     */
    val popularityRewards: Boolean = false,
    /**
     * 弹层里要直接展示资料卡的道具 id（`x` + 十六进制，如施肥的肥料 `x12619690`）。
     * 数据在渲染时从道具表取；需要这些道具的兑换项也从兑换清单里筛出来，
     * 清单本身已按有效期过滤过，筛不到就说明兑换已下线，兑换整块不显示。
     */
    val itemIds: List<String> = emptyList(),
    /**
     * 弹层内容从兑换清单里推（欢乐假期）：本期道具只留兑换货币与奖励里的宝箱，
     * 返场卡片名单也从奖励里消耗货币的那些兑换项里取，不依赖 Git 报文里手写的名单。
     * 施肥这类只有一件道具、兑换清单固定按它筛的卡保持 false。
     */
    val fromExchanges: Boolean = false,
    /**
     * 欢乐假期（[fromExchanges]）对应的兑换分页号（配置里的 `exchangeTab`）：
     * 弹层优先按该分页的目录锚点认本期兑换货币（锚点不随兑换有效期过滤）；
     * 官方把整期兑换连锚点一起下掉后，再退回按奖励道具描述认货币，
     * 避免把奖励里的通用道具（如四叶草）误认成货币。
     */
    val exchangeTab: Int? = null,
    /**
     * 美食大赛：弹层里的兑换清单与返场卡片名单都从兑换清单里推——限时兑换里需要
     * 「食神券」「厨师券」与各种「XX美味券」的条目；名单取这些条目的奖励（卡片本体、
     * 一转 / 二转套餐、技能书箱都算返场）。大赛无缝接下一轮时新旧两轮兑换同时在清单里，
     * 只留结束时间更晚的那一轮。与 [itemIds] 互不依赖：这里按券名筛，不铺本期道具卡。
     */
    val foodContestExchanges: Boolean = false,
    val sessions: List<DashboardSession> = emptyList(),
    val sessionLayout: DashboardSessionLayout = DashboardSessionLayout.Grid,
    val note: String? = null,
    val links: List<DashboardLink> = emptyList(),
    /** 只放入口：为内容直达已有的活动留一个跳转按钮，不再重复时间 / 图片。 */
    val entry: DashboardSheetEntry? = null,
    /**
     * 抢红包专用：今天有场次时点卡片弹这句提示，不打开弹层；
     * 其余情况为 null，点卡片走正常弹层。
     */
    val todayTip: String? = null,
)

/**
 * 弹层里的兑换清单要不要解一遍配置包：本期道具（[DashboardSheet.itemIds]）与
 * 美食大赛的按券筛选（[DashboardSheet.foodContestExchanges]）都要读兑换清单。
 */
val DashboardSheet.needsExchanges: Boolean
    get() = itemIds.isNotEmpty() || foodContestExchanges

/**
 * 一张仪表盘卡片的展示数据。
 *
 * [status] 是卡片右侧那句简要文案（「暂无」「即将开始」「12/21」等）；
 * [detail] 是标题下方的补充说明（目前只有美食悬赏用它显示声望翻倍状态）；
 * [title] 用于覆盖枚举里的固定标题：双爆要换成「限时双爆 / 全天双爆」。
 *
 * [sheet] 是点击后弹出的详情；[routeId] 非空时改为点卡片直接进那一页、不开弹层；
 * [error] 表示这一轮取数失败：温馨礼包的领取出错时卡片把右下角图标换成失败态。
 *
 * 卡片不会因为「暂时没有活动」而消失：这种情况状态写 [DashboardStatus.None]，
 * 右侧照样显示「暂无」，卡片位置保持不动。
 */
@Immutable
data class DashboardEntry(
    val status: String,
    val detail: String = "",
    val title: String? = null,
    val style: DashboardStyle = DashboardStyle.Neutral,
    val sheet: DashboardSheet? = null,
    /**
     * 点卡片直接进某一页时给出路由 id，此时不开 [sheet]（百万消费直接进内容直达那一页）；
     * 写法与 [DashboardSheetEntry.routeId] 一致，界面层再映射成路由。
     */
    val routeId: String? = null,
    val error: Boolean = false,
) {
    /** 0..1 的进度；非「X/Y」状态返回 null，卡片不画进度背景。 */
    val progress: Float?
        get() {
            val match = RatioStatus.matchEntire(status) ?: return null
            val total = match.groupValues[2].toFloatOrNull() ?: return null
            if (total <= 0f) return null
            return (match.groupValues[1].toFloat() / total).coerceIn(0f, 1f)
        }
}

/**
 * 一轮刷新的结果：卡片数据，以及这一轮有没有回退到本地备份。
 *
 * [simulated] 为 true 表示这一轮有来源回退过：Git 源用的是上一次成功拿到的原始报文
 * 重新解析，或配置包连不上、只能拿超过保鲜期的旧缓存。仪表盘顶部据此显示一张
 * 「数据可能不准确」的警示卡，提示用户尽快重新刷新。
 *
 * [luckyEgg] 是欢乐扭蛋活动配置的读取结果：它不属于卡片表，单独挂在快照上——
 * 仪表盘队列里的欢乐扭蛋卡与活动说明弹层都读这一份，二级页再去
 * [com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository] 取缓存。
 * 配置只读 config.data 包；包里没有时是 [LuckyEggState.Missing]，
 * 卡片右侧提示「暂无配置」。
 */
@Immutable
data class DashboardSnapshot(
    val entries: Map<DashboardCardId, DashboardEntry>,
    val simulated: Boolean = false,
    val luckyEgg: LuckyEggState? = null,
)

/** 「没有的时候也展示」时，弹层顶部说明看到的是上一轮。 */
internal const val DashboardPreviousRoundHint = "活动已结束，以下是上一轮的安排"

/** 带卡表的活动统一用这个分组标题（三岛、美食大赛…）。 */
internal const val DashboardCardsSection = "返场卡片名单"

/**
 * 状态 + 详情一起拼成卡片数据。
 *
 * 状态为 [DashboardStatus.None] 时弹层标题补上「（上一轮）」：这一轮没有活动，
 * 弹层里的时间、名单与按钮都是上一轮留下的。
 */
internal fun dashboardEntryWithSheet(
    id: DashboardCardId,
    status: String,
    title: String? = null,
    detail: String = "",
    style: DashboardStyle = DashboardStyle.Neutral,
    times: List<DashboardTimeLine> = emptyList(),
    timesLayout: DashboardTimesLayout = DashboardTimesLayout.Grid,
    timesEntry: DashboardSheetEntry? = null,
    sectionTitle: String? = null,
    cards: List<String> = emptyList(),
    newCardForms: List<DashboardNewCardForm> = emptyList(),
    mail: DashboardMail? = null,
    levels: List<DashboardLevelRow> = emptyList(),
    tips: String? = null,
    images: List<String> = emptyList(),
    popularityRewards: Boolean = false,
    itemIds: List<String> = emptyList(),
    fromExchanges: Boolean = false,
    exchangeTab: Int? = null,
    foodContestExchanges: Boolean = false,
    sessions: List<DashboardSession> = emptyList(),
    sessionLayout: DashboardSessionLayout = DashboardSessionLayout.Grid,
    note: String? = null,
    links: List<DashboardLink> = emptyList(),
    entry: DashboardSheetEntry? = null,
    todayTip: String? = null,
    errata: String? = null,
    /**
     * 状态为「暂无」时，弹层标题是否补「（上一轮）」并在顶部说明看到的是上一轮。
     * 结晶强化打折这类没有轮次概念的卡传 false：没有活动时弹层里仍是本期的完整档位表。
     */
    previousRoundOnNone: Boolean = true,
): DashboardEntry = DashboardEntry(
    status = status,
    detail = detail,
    title = title,
    style = style,
    sheet = DashboardSheet(
        title = if (previousRoundOnNone && status == DashboardStatus.None) {
            "${id.title}（上一轮）"
        } else {
            id.title
        },
        previousRound = previousRoundOnNone && status == DashboardStatus.None,
        errata = errata,
        times = times,
        timesLayout = timesLayout,
        timesEntry = timesEntry,
        sectionTitle = sectionTitle,
        cards = cards,
        newCardForms = newCardForms,
        mail = mail,
        levels = levels,
        tips = tips,
        images = images,
        popularityRewards = popularityRewards,
        itemIds = itemIds,
        fromExchanges = fromExchanges,
        exchangeTab = exchangeTab,
        foodContestExchanges = foodContestExchanges,
        sessions = sessions,
        sessionLayout = sessionLayout,
        note = note,
        links = links,
        entry = entry,
        todayTip = todayTip,
    ),
)

/** 今天是不是当月最后一天：月末提醒卡只在今天出现。 */
fun isMonthEnd(): Boolean {
    val today = LocalDate.now()
    return today.dayOfMonth == today.lengthOfMonth()
}

/**
 * 仪表盘用到的日期计算。
 *
 * 全部按设备本地时区的自然日计算；只有 sweetisland / new_year 的场次时间戳
 * 因为数据源按北京时间生成，才单独走 GMT+8（见 [DashboardGameSources]）。
 */
internal object DashboardDates {

    /** `yyyy-M-d`：既能读补零的 "2026-11-05"，也能读游戏配置里不补零的 "2026-11-5"。 */
    private val Formatter = DateTimeFormatter.ofPattern("yyyy-M-d")

    fun today(): LocalDate = LocalDate.now()

    fun todayText(): String = today().toString()

    /** 当前小时（0-23）。活动结束当天的 10 点截断要用它。 */
    fun hour(): Int = LocalTime.now().hour

    /** 含首尾的天数差，同一天返回 1。 */
    fun daysBetween(start: LocalDate, end: LocalDate): Int =
        (ChronoUnit.DAYS.between(start, end) + 1).toInt()

    /** 解析失败返回 null，交给调用方走「获取失败」兜底。 */
    fun parse(text: String?): LocalDate? {
        if (text.isNullOrBlank()) return null
        return try {
            LocalDate.parse(text.trim(), Formatter)
        } catch (_: Exception) {
            null
        }
    }
}
