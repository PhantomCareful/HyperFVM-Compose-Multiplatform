package com.careful.hyperfvm.compose.data.dashboard

import com.careful.hyperfvm.compose.data.rechargeActivity.HappyHolidayExchangeTab
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 游戏配置源，读取活动、施肥任务、新年活动与甜蜜岛等配置。
 *
 * 同一份字段现在既算卡片状态，也拼出点击卡片后的详情弹层：
 * 双爆时段、活动起止时间、抢红包与甜蜜岛的开放场次。
 *
 * 报文统一来自官方配置包 `config.data`（`activity.xml` / `newtask.xml` /
 * `NewActivityConfigXml.xml` / `new_year.xml` / `sweetisland.xml` / `birthdayActivity.xml`），由
 * `ConfigPackageRepository` 一次下载，与内容直达各页共用；缺条目时返回空 Map，
 * 由 [DashboardRepository] 决定是否整体判失败。
 */
internal object DashboardGameSources {

    /** 场次时间戳按北京时间解释：数据源就是照这个时区生成的，不随设备时区变化。 */
    private val BeiJing: ZoneId = ZoneId.of("GMT+8")

    /** 场次时段只显示时分，日期单独成段（场次卡的标题与摘要分工）。 */
    private val SessionClockFormatter = DateTimeFormatter.ofPattern("HH:mm")

    /** 弹层里场次卡下方的提示。 */
    private const val CalendarNote = "长按场次可添加到系统日历"

    /** 双爆最多预告三段，再多弹层就太长了。 */
    private const val MaxDoubleSegments = 3

    /** 双爆的两种形式：限时与全天（00:00-23:59）。 */
    private enum class DoubleKind { Timed, Full }

    /**
     * 双爆信息：仪表盘卡照旧——标题换成「限时双爆 / 全天双爆」，右侧写「持续到…，共 XX 天」，
     * 全天双爆整张卡转绿（见 [DashboardStyle.Green]）。
     *
     * 活动表每天都有一条双爆条目，只是类型在「限时 / 全天」之间切，
     * 所以从今天往后找连续同类型的那一段：段尾就是「持续到」，
     * 从今天到段尾的天数（含今天）就是「共 XX 天」。
     *
     * 弹层里从今天起至多给三个双爆时段，每个时段一整行的「标题 + 摘要」卡：
     * 标题是全/限时，摘要是整段的「开始日期 至 结束日期，共 XX 天」；
     * 全天双爆且整段超过 2 天的那一行转绿底（文字用版本卡配色）。
     * 今天完全不在双爆段里（多是跨年时数据提供方还没更新次年配置）就写「暂无」。
     */
    fun doubleExplosion(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val activities = parseActivities(body)
            val today = DashboardDates.today()
            val segments = doubleSegments(activities, today)
            val current = segments.firstOrNull { !it.start.isAfter(today) && !it.end.isBefore(today) }
            val entry = when {
                segments.isEmpty() -> DashboardEntry(DashboardStatus.None)
                current != null -> dashboardEntryWithSheet(
                    id = DashboardCardId.DoubleExplosion,
                    status = "持续到${current.end}，共${DashboardDates.daysBetween(today, current.end)}天",
                    title = current.title,
                    style = if (current.kind == DoubleKind.Full) DashboardStyle.Green else DashboardStyle.Neutral,
                    times = segments.map { it.timeLine },
                    timesLayout = DashboardTimesLayout.Full,
                )
                // 今天不是双爆、后面还有预告：卡片还是「即将开始」。
                else -> dashboardEntryWithSheet(
                    id = DashboardCardId.DoubleExplosion,
                    status = "即将开始",
                    title = segments.first().title,
                    times = segments.map { it.timeLine },
                    timesLayout = DashboardTimesLayout.Full,
                )
            }
            mapOf(DashboardCardId.DoubleExplosion to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /** 一段连续的双爆。[title] 是全/限时，[timeLine] 是弹层里那一行的时间卡。 */
    private data class DoubleSegment(val kind: DoubleKind, val start: LocalDate, val end: LocalDate) {
        val title: String get() = if (kind == DoubleKind.Full) "全天双爆" else "限时双爆"

        /** 整段天数（含首尾）。 */
        val days: Int get() = DashboardDates.daysBetween(start, end)

        /** 弹层里的整行时间卡：全天双爆且整段超过 2 天才转绿。 */
        val timeLine: DashboardTimeLine
            get() = DashboardTimeLine(
                label = title,
                value = when (start) {
                    end -> "$start，共1天"
                    else -> "$start 至 $end，共${days}天"
                },
                highlight = kind == DoubleKind.Full && days > 2,
            )
    }

    /**
     * 从今天起最多取 [MaxDoubleSegments] 段连续双爆。
     *
     * 今天落在某段中间时先把段首向前补全，弹层里给的是完整时段；
     * 今天不是双爆时从之后第一个双爆日开始。日期断档（配置里缺那天）同样算作段结束。
     */
    private fun doubleSegments(activities: Map<LocalDate, String>, today: LocalDate): List<DoubleSegment> {
        var cursor = if (doubleKind(activities[today]) != null) {
            var start = today
            // 只往前补到同类型的相邻日期：跨到上一段就停，段与段之间不会粘在一起。
            while (doubleKind(activities[start.minusDays(1)]) == doubleKind(activities[start])) {
                start = start.minusDays(1)
            }
            start
        } else {
            activities.keys
                .filter { it.isAfter(today) && doubleKind(activities[it]) != null }
                .minOrNull() ?: return emptyList()
        }
        val segments = mutableListOf<DoubleSegment>()
        while (segments.size < MaxDoubleSegments) {
            val kind = doubleKind(activities[cursor]) ?: break
            var end = cursor
            // 只往后连：往前连会把已经过去的同类型日子也算进去。
            while (doubleKind(activities[end.plusDays(1)]) == kind) end = end.plusDays(1)
            segments += DoubleSegment(kind, cursor, end)
            cursor = generateSequence(end.plusDays(1)) { it.plusDays(1) }
                .firstOrNull { activities[it] == null || doubleKind(activities[it]) != null } ?: break
        }
        return segments
    }

    /** 当天内容是双爆就返回它的形式；不是双爆或没有配置返回 null。 */
    private fun doubleKind(content: String?): DoubleKind? {
        // 只看按 <br> 分开的第二段。
        val second = content?.split("<br>")?.getOrNull(1)?.trim().orEmpty()
        if (!second.contains("双爆")) return null
        return if (second.contains("00:00-23:59开启双倍双爆")) DoubleKind.Full else DoubleKind.Timed
    }

    /** 施肥任务 `<task id="39">` 的整段；`.*?` 需要跨行匹配。 */
    private val FertilizationTask = Regex(
        """<task id="39".*?</task>""",
        RegexOption.DOT_MATCHES_ALL,
    )

    /**
     * 施肥任务奖励里带起止时间的道具：任务本身不带时间，起止时间写在奖励的 item 上。
     * `itemid` 是本期的肥料道具（如 `0x12619690`），它的有效期就是这一期活动的期数；
     * 同一任务里还有一件不带时间的常驻奖励，这里只要带 `startTime` 的那条。
     */
    private val FertilizationItem = Regex(
        """<item itemid="(0x[0-9a-fA-F]+)"[^>]*startTime="(\d+)"[^>]*endTime="(\d+)"[^>]*/?>""",
    )

    /**
     * 施肥活动：任务 id=39 奖励道具的起止时间戳，进度固定按 21 天算。
     *
     * 本期肥料道具的 id 随弹层一起带走：弹层里展示它的资料卡，
     * 并从兑换清单里筛出需要它的兑换项，不必让用户自己去整份清单里找。
     */
    fun fertilization(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val task = FertilizationTask.find(body)?.value ?: return emptyMap()
            val item = FertilizationItem.find(task) ?: return emptyMap()
            val start = timestampToDate(item.groupValues[2]) ?: return emptyMap()
            val end = timestampToDate(item.groupValues[3]) ?: return emptyMap()
            val today = DashboardDates.today()
            val status = when {
                today.isBefore(start) -> "即将开始"
                today.isAfter(end) -> DashboardStatus.None
                else -> "${DashboardDates.daysBetween(start, today)}/21"
            }
            val entry = dashboardEntryWithSheet(
                id = DashboardCardId.Fertilization,
                status = status,
                times = timesOf(start, end),
                itemIds = listOf("x" + item.groupValues[1].removePrefix("0x").lowercase()),
            )
            mapOf(DashboardCardId.Fertilization to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /** 福利打卡 `<element startTm endTm awardTm>` 的三个时间属性。 */
    private const val BirthdayStartAttr = "startTm"
    private const val BirthdayEndAttr = "endTm"
    private const val BirthdayAwardAttr = "awardTm"

    /** 福利打卡弹层的三个时间卡：秒级时间戳按北京时间显示到秒。 */
    private val BirthdayTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    /**
     * 福利打卡：活动起止与关闭时间、本期新卡形态、米苏来信都直接读配置包的
     * `birthdayActivity.xml`，不依赖 Git 报文。
     *
     * `<element startTm endTm awardTm>` 是秒级时间戳：开始到结束是活动期，结束到关闭是领奖期，
     * 关闭后写「暂无」。三个时间按北京时间显示到秒，弹层里每行一张概览卡。
     * `<animations>` 下的 `<animation id name swfName>` 按 id 升序对应不转 / 一转 / 二转，
     * `swfName`（`0x…`，十六进制字母常大写）统一成小写的静态卡图 id（`x…`）随弹层带走，
     * 弹层直接铺形态静态 / 动态大图。
     * `<mail>` 的 `<content>` 与 `<award>` 解析成米苏来信：抬头 / 正文与附件道具 id。
     */
    fun birthdayActivity(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val document = XmlDom.parse(body) ?: return emptyMap()
            val period = XmlDom.elements(document, "element").firstOrNull { element ->
                XmlDom.attr(element, BirthdayStartAttr) != null &&
                    XmlDom.attr(element, BirthdayEndAttr) != null &&
                    XmlDom.attr(element, BirthdayAwardAttr) != null
            } ?: return emptyMap()
            val start = XmlDom.attr(period, BirthdayStartAttr)?.trim()?.toLongOrNull() ?: return emptyMap()
            val end = XmlDom.attr(period, BirthdayEndAttr)?.trim()?.toLongOrNull() ?: return emptyMap()
            val award = XmlDom.attr(period, BirthdayAwardAttr)?.trim()?.toLongOrNull() ?: return emptyMap()
            if (start <= 0L || end < start) return emptyMap()
            val entry = dashboardEntryWithSheet(
                id = DashboardCardId.BirthdayActivity,
                status = birthdayStatus(start, end, award),
                times = listOf(
                    DashboardTimeLine("开始时间", birthdayDateTime(start)),
                    DashboardTimeLine("结束时间", birthdayDateTime(end)),
                    DashboardTimeLine("活动关闭", birthdayDateTime(award)),
                ),
                timesLayout = DashboardTimesLayout.Stacked,
                newCardForms = parseBirthdayForms(document),
                mail = parseBirthdayMail(period),
            )
            mapOf(DashboardCardId.BirthdayActivity to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /** 福利打卡状态：按秒级时间戳判断，结束到关闭之间是领奖期。 */
    private fun birthdayStatus(start: Long, end: Long, award: Long): String {
        val now = Instant.now().epochSecond
        return when {
            now < start -> "即将开始"
            now < end -> {
                val startDate = beijingDate(start)
                val endDate = beijingDate(end)
                val today = LocalDate.now(BeiJing)
                val length = DashboardDates.daysBetween(startDate, endDate)
                "${DashboardDates.daysBetween(startDate, today).coerceAtMost(length)}/$length"
            }
            now < award -> "领奖期"
            else -> DashboardStatus.None
        }
    }

    /**
     * 本期新卡的形态：`<animations>` 下的 `<animation id name swfName>` 按 id 升序，
     * 统一成小写的卡图 id（`0x1112304E` → `x1112304e`）：
     * SWF 名里的十六进制字母常是大写，而静态图路径（数据包与官方 CDN）都要求小写；
     * 动态形象由 `CardAnimations` 自己按需转回大写。
     */
    private fun parseBirthdayForms(document: Document): List<DashboardNewCardForm> {
        val animations = XmlDom.elements(document, "animations").flatMap { container ->
            val nodes = container.getElementsByTagName("animation")
            (0 until nodes.length).mapNotNull { index -> nodes.item(index) as? Element }
        }
        return animations.mapNotNull { tag ->
            val id = XmlDom.attr(tag, "id")?.trim()?.toIntOrNull() ?: return@mapNotNull null
            val name = XmlDom.attr(tag, "name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            val image = XmlDom.itemIdOf(XmlDom.attr(tag, "swfName"))?.lowercase() ?: return@mapNotNull null
            Triple(id, name, image)
        }
            .distinctBy { it.first }
            .sortedBy { it.first }
            .map { (_, name, image) -> DashboardNewCardForm(name = name, image = image) }
    }

    /** 来信行内的网页标签（如 `<font color=...>`）：只保留里面的文字。 */
    private val MailHtmlTagRegex = Regex("</?[a-zA-Z][^<>]*>")

    /** 行内连续空白（含换行与制表符）压成一个空格。 */
    private val MailWhitespaceRegex = Regex("\\s+")

    /**
     * 米苏来信：`<mail>` 下 `<content>` 的来信正文与 `<award>` 的附件道具。
     *
     * `<content>` 的第一行是抬头（「亲爱的小勇士：」），单独成一行；其余各行只是按宽度
     * 折断的正文，首尾直接拼成一段完整的字符串。`<award>` 里第一件道具的 `itemID`
     * 统一成 `x` + 十六进制（`0x13af82e0` → `x13af82e0`），弹层拿它去道具表查资料卡；
     * 没有附件时 [DashboardMail.awardId] 为 null，弹层不再铺道具卡。
     */
    private fun parseBirthdayMail(period: Element): DashboardMail? {
        val mail = period.descendants("mail").firstOrNull() ?: return null
        val content = mail.descendants("content").firstOrNull() ?: return null
        val rows = content.descendants("row")
            .map { row ->
                MailHtmlTagRegex.replace(row.textContent.orEmpty(), "")
                    .replace(MailWhitespaceRegex, " ")
                    .trim()
            }
            .filter { it.isNotEmpty() }
        if (rows.isEmpty()) return null
        val awardId = mail.descendants("award")
            .flatMap { it.descendants("item") }
            .firstNotNullOfOrNull { XmlDom.itemIdOf(XmlDom.attr(it, "itemID")) }
        return DashboardMail(
            title = rows.first(),
            body = rows.drop(1).joinToString(""),
            awardId = awardId,
        )
    }

    /** 当前元素下所有指定标签的后代，按文档顺序。 */
    private fun Element.descendants(tag: String): List<Element> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
    }

    /** 秒级时间戳 → 北京时间的 `yyyy-MM-dd HH:mm:ss`。 */
    private fun birthdayDateTime(epochSeconds: Long): String =
        beijingDateTime(epochSeconds).format(BirthdayTimeFormatter)

    /**
     * 欢乐假期的入口与奖励都写在 `NewActivityConfigXml.xml` 里：
     * `icon_list` 的 `menuActivityEntrance` 带活动起止，`long_award` 里
     * `desc="欢乐假期"` 的那条奖励（SWF 按 `index == 68` 认）带本期道具。
     */
    private val HappyHolidayIcon = Regex("""<icon\b[^>]*name="menuActivityEntrance"[^>]*/?>""")

    /** 入口图标的 `time`：`2026/11/05 10:00:00-2026/12/03 23:59:59`。 */
    private val HappyHolidayTime = Regex("""\btime="([^"]*)""")

    /** `long_award` 里欢乐假期这条奖励的整段标签。 */
    private val HappyHolidayAward = Regex("""<award\b[^>]*desc="欢乐假期"[^>]*/?>""")

    /** 奖励的 `award_id`：第一个是奖励本身，后面每三个一组（道具 id、数量、有效期）。 */
    private val AwardId = Regex("""\baward_id="([^"]*)""")

    /**
     * 欢乐假期：活动时间读入口图标，本期道具读 68 号奖励，不依赖 Git 报文。
     *
     * 奖励的道具（兑换货币、宝箱、四叶草）随弹层一起带走，弹层再按欢乐假期的
     * 兑换分页锚点（[HappyHolidayExchangeTab]）认本期货币，整期兑换被官方下掉后改看
     * 道具描述；筛兑换项并从兑换奖励里推返场卡片名单。这里只负责把候选 id 交出去。
     */
    fun happyHoliday(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val icon = HappyHolidayIcon.find(body)?.value ?: return emptyMap()
            val time = HappyHolidayTime.find(icon)?.groupValues?.get(1) ?: return emptyMap()
            val start = slashDate(time.substringBefore('-')) ?: return emptyMap()
            val end = slashDate(time.substringAfter('-', "")) ?: return emptyMap()
            val award = HappyHolidayAward.find(body)?.value ?: return emptyMap()
            val awardId = AwardId.find(award)?.groupValues?.get(1) ?: return emptyMap()
            // 与 SWF 的 initAwards 一致：第一个 token 是奖励本身，后面每三个一组才是道具。
            val itemIds = awardId.split(',')
                .drop(1)
                .chunked(3)
                .mapNotNull { group ->
                    group.firstOrNull()?.trim()
                        ?.takeIf { it.startsWith("0x", ignoreCase = true) }
                        ?.let { "x" + it.removePrefix("0x").removePrefix("0X").lowercase() }
                }
            val today = DashboardDates.today()
            val status = when {
                today.isBefore(start) -> "即将开始"
                today.isAfter(end) -> DashboardStatus.None
                else -> "${DashboardDates.daysBetween(start, today)}/${DashboardDates.daysBetween(start, end)}"
            }
            val entry = dashboardEntryWithSheet(
                id = DashboardCardId.HappyHoliday,
                status = status,
                times = timesOf(start, end),
                sectionTitle = "返场卡片名单",
                itemIds = itemIds,
                fromExchanges = true,
                exchangeTab = HappyHolidayExchangeTab,
            )
            mapOf(DashboardCardId.HappyHoliday to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /** 美食大赛入口图标的 `name`；`time` 写法与欢乐假期同一种（见 [HappyHolidayTime]）。 */
    private val FoodContestIcon = Regex("""<icon\b[^>]*name="menuMeiShiMatchdBtn"[^>]*/?>""")

    /**
     * 美食大赛：起止时间与欢乐假期一样读 `NewActivityConfigXml.xml` 的入口图标
     * （`menuMeiShiMatchdBtn`），不依赖 Git 报文。
     *
     * 配置里可能同时留着上一轮与这一轮的入口（`icon_list` 与 `icon_list_qqgame` 两块也
     * 各写一份）：今天落在哪一段就用哪段，都不在就取最近开始的那段（已结束的写「暂无」）。
     *
     * 返场卡片名单不在这里推：弹层拿到兑换清单后，从本轮兑换（限时兑换里需要食神券 /
     * 厨师券 / 各种美味券的条目）的奖励里推——卡片本体、一转 / 二转套餐、技能书箱都算返场。
     */
    fun foodContest(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val ranges = FoodContestIcon.findAll(body).mapNotNull { icon ->
                val time = HappyHolidayTime.find(icon.value)?.groupValues?.get(1)
                    ?: return@mapNotNull null
                val start = slashDate(time.substringBefore('-')) ?: return@mapNotNull null
                val end = slashDate(time.substringAfter('-', "")) ?: return@mapNotNull null
                start to end
            }.distinct().toList()
            if (ranges.isEmpty()) return emptyMap()
            val today = DashboardDates.today()
            val range = ranges.firstOrNull { !today.isBefore(it.first) && !today.isAfter(it.second) }
                ?: ranges.filter { !today.isBefore(it.first) }.maxByOrNull { it.first }
                ?: ranges.minByOrNull { it.first }
                ?: return emptyMap()
            val entry = dashboardEntryWithSheet(
                id = DashboardCardId.FoodContest,
                status = cardListStatus(range.first, range.second),
                times = timesOf(range.first, range.second),
                // 奖励与任务清单是二级页：入口紧跟开始 / 结束日期卡，不从底部再放一个。
                timesEntry = DashboardSheetEntry("查看奖励与任务清单", "foodContest"),
                sectionTitle = DashboardCardsSection,
                foodContestExchanges = true,
            )
            mapOf(DashboardCardId.FoodContest to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /**
     * 带卡表活动的卡片状态：进度天数要减 1，结束当天过了 10 点就算结束。
     */
    private fun cardListStatus(start: LocalDate, end: LocalDate): String {
        val today = DashboardDates.today()
        return when {
            today.isBefore(start) -> "即将开始"
            today.isAfter(end) -> DashboardStatus.None
            today == end && DashboardDates.hour() >= 10 -> DashboardStatus.None
            else -> "${DashboardDates.daysBetween(start, today)}/${DashboardDates.daysBetween(start, end) - 1}"
        }
    }

    /**
     * 二转打折 / 结晶强化打折的报文：一份是二转卡表 `compose.xml`（`<Translate>`），
     * 另一份是结晶强化的 `crystone.xml`（`<crystone_upgrade>`）。两项都只按保额 / 保费判断，
     * 不依赖 Git 报文里的活动起止时间。
     */
    private val TranslateTag = Regex("""<Translate\b[^>]*>""")
    private val InsuranceAttr = Regex("""\binsurance="([^"]*)""")
    private val TranslateDescAttr = Regex("""\bdesc="([^"]*)""")

    /** 二转保险金的正常值都在区间外（500 / 5000 / 7500），落在开区间内就是打折。 */
    private const val DiscountInsuranceMin = 500
    private const val DiscountInsuranceMax = 5000

    /**
     * 服务端 `compose.xml` 里 `<Translate desc>` 与防御卡目录对不上的名字：统一换成目录里
     * 同 id 的名字，名单才能对上目录。两类别名：
     * - 服务端笔误：「负离子雷电面包」「热量反弹补丁」「宗布神·后裔」；
     * - 二转形态写法：「风车龙二转」「五谷丰登二转」（目录里就是对应的第三个形态名，
     *   格林机枪同理，目录名不带「小」）。
     * 以后再有类似错误就往这里加。
     */
    private val TranslateNameCorrections = mapOf(
        "负离子雷电面包" to "负离子面包",
        "格林机枪小笼包" to "格林机枪笼包",
        "热量反弹补丁" to "热量反弹布丁",
        "风车龙二转" to "迅猛风车龙",
        "宗布神·后裔" to "宗布神·后羿",
        "五谷丰登二转" to "杂粮大丰收",
    )

    /**
     * 二转打折：读 `compose.xml` 全部 `<Translate>`，保险金落在
     * ([DiscountInsuranceMin], [DiscountInsuranceMax]) 开区间内的就是本期打折的返场卡。
     *
     * 当前固定打三折（500 → 1500），但这里按区间筛而不是认 1500：以后折扣力度变了，
     * 只要保险金仍落在正常值之间就照样能认出来。名单顺序沿用配置顺序，名字按
     * [TranslateNameCorrections] 换成目录里的名字；一个都没有时卡片写「暂无」，点卡片不弹层。
     */
    fun transferDiscount(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val discounted = TranslateTag.findAll(body).mapNotNull { tag ->
                val insurance = InsuranceAttr.find(tag.value)
                    ?.groupValues?.get(1)?.trim()?.toIntOrNull()
                    ?: return@mapNotNull null
                if (insurance <= DiscountInsuranceMin || insurance >= DiscountInsuranceMax) {
                    return@mapNotNull null
                }
                val rawName = TranslateDescAttr.find(tag.value)
                    ?.groupValues?.get(1)?.trim().orEmpty()
                insurance to (TranslateNameCorrections[rawName] ?: rawName)
            }.toList()
            val names = discounted.map { it.second }.filter { it.isNotEmpty() }.distinct()
            if (names.isEmpty()) {
                return mapOf(DashboardCardId.TransferDiscount to DashboardEntry(DashboardStatus.None))
            }
            val insurances = discounted.map { it.first }.distinct().sorted()
            val entry = dashboardEntryWithSheet(
                id = DashboardCardId.TransferDiscount,
                status = "${names.size}张",
                tips = "以下卡片二转保险金为${insurances.joinToString("、")}点券",
                // 标题就在 TipsCard 里，名单上方不单独放一行「返场卡片名单」。
                cards = names,
            )
            mapOf(DashboardCardId.TransferDiscount to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /** 一档结晶强化的保额：`<crystone_upgrade>` 的 orig_level 与 safemoney。 */
    private val CryStoneUpgradeTag = Regex("""<crystone_upgrade\b[^>]*>""")
    private val OrigLevelAttr = Regex("""\borig_level="([^"]*)""")
    private val SafeMoneyAttr = Regex("""\bsafemoney="([^"]*)""")

    /**
     * 未打折时 16 档的保险金，下标即 orig_level。
     * 配置里的值和这里对不上就说明这一档在打折（当前 10-15 档为半价）。
     */
    private val NormalSafeMoney = listOf(
        0, 10, 25, 50, 75, 450, 1000, 1500, 2000, 2500,
        5500, 9000, 10000, 11500, 12500, 20000,
    )

    /**
     * 结晶强化打折：读 `crystone.xml` 全部 `<crystone_upgrade>`，逐档对照正常保险金表，
     * 数值不一致就是这一档在打折。
     *
     * 弹层里每档一行卡（「0到1」+ 保险金），从高档到低档倒序排（先显示 15到16），
     * 打折的档位换成 Important 强调色；没有一档打折时状态写「暂无」，弹层里仍铺完整
     * 档位表，方便直接查正常价格——它没有「上一轮」的概念，标题不加后缀。
     */
    fun cryStoneDiscount(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        return try {
            val rows = CryStoneUpgradeTag.findAll(body).mapNotNull { tag ->
                val level = OrigLevelAttr.find(tag.value)
                    ?.groupValues?.get(1)?.trim()?.toIntOrNull()
                    ?: return@mapNotNull null
                val money = SafeMoneyAttr.find(tag.value)
                    ?.groupValues?.get(1)?.trim()?.toIntOrNull()
                    ?: return@mapNotNull null
                val normal = NormalSafeMoney.getOrNull(level) ?: return@mapNotNull null
                Triple(level, money, money != normal)
            }.sortedByDescending { it.first }.toList()
            if (rows.isEmpty()) return emptyMap()
            val discounted = rows.count { it.third }
            val entry = dashboardEntryWithSheet(
                id = DashboardCardId.CryStoneDiscount,
                // 只要有档位在打折就写「已开启」，具体哪几档在弹层里突出显示。
                status = if (discounted > 0) "已开启" else DashboardStatus.None,
                levels = rows.map { (level, money, highlight) ->
                    DashboardLevelRow(
                        label = "${level}到${level + 1}",
                        value = "$money",
                        highlight = highlight,
                    )
                },
                tips = if (discounted > 0) {
                    "参与打折的档位已突出显示"
                } else {
                    "当前暂无打折活动"
                },
                previousRoundOnNone = false,
            )
            mapOf(DashboardCardId.CryStoneDiscount to entry)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /**
     * 美食悬赏 / 百万消费 / 抢红包：三张卡共用一个 `new_year.xml`。
     *
     * 声望翻倍不单独成卡，它的状态挂在美食悬赏的副标题上，开启时整张卡转绿底。
     * 各卡各自 try 一次，某一段格式变了不影响另外两张。
     */
    fun newYear(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        val result = mutableMapOf<DashboardCardId, DashboardEntry>()
        val bountyDouble = runCatching { bountyDouble(body) }.getOrNull()
        result.putIfPresent(DashboardCardId.Bounty, runCatching { bounty(body, bountyDouble) }.getOrNull())
        result.putIfPresent(DashboardCardId.MillionConsumption, runCatching { millionConsumption(body) }.getOrNull())
        result.putIfPresent(DashboardCardId.LuckyMoney, runCatching { luckyMoney(body) }.getOrNull())
        return result
    }

    /** 甜蜜岛 / 走马观花：共用 `sweetisland.xml`，也是各自 try 一次。 */
    fun sweetIsland(body: String?): Map<DashboardCardId, DashboardEntry> {
        if (body == null) return emptyMap()
        val result = mutableMapOf<DashboardCardId, DashboardEntry>()
        result.putIfPresent(
            DashboardCardId.SweetIsland,
            runCatching { sessionStatus(DashboardCardId.SweetIsland, body, SystemOpenBlock, firstMapOnly = false) }
                .getOrNull(),
        )
        result.putIfPresent(
            DashboardCardId.AnimalActivity,
            runCatching { sessionStatus(DashboardCardId.AnimalActivity, body, TjbzOpenBlock, firstMapOnly = true) }
                .getOrNull(),
        )
        return result
    }

    // ---- 双爆信息 ----

    /** `activity` 节点的 `time` 是日期、`content` 里用 `<br>` 分段。 */
    private fun parseActivities(body: String): Map<LocalDate, String> {
        val document = XmlDom.parse(body) ?: return emptyMap()
        val result = mutableMapOf<LocalDate, String>()
        XmlDom.elements(document, "activity").forEach { element ->
            val date = DashboardDates.parse(XmlDom.attr(element, "time"))
            val content = XmlDom.attr(element, "content")
            if (date != null && !content.isNullOrBlank()) result[date] = content
        }
        return result
    }

    // ---- 声望翻倍 ----

    /**
     * `dayMax` 超过 220 就是开了翻倍。这一段不单独成卡：
     * [text] 作为美食悬赏的副标题，[enabled] 决定它的卡面要不要转绿。
     */
    private data class DoubleSummary(val enabled: Boolean, val text: String)

    private fun bountyDouble(body: String): DoubleSummary? {
        val dayMax = body.substringAfter("dayMax=\"", "")
            .substringBefore("\"", "")
            .toIntOrNull() ?: return null
        val enabled = dayMax > 220
        return DoubleSummary(
            enabled = enabled,
            text = "声望翻倍${if (enabled) "已开启" else "未开启"}，单日上限 $dayMax",
        )
    }

    // ---- 美食悬赏 / 百万消费 ----

    private val BountyTime = Regex("""活动时间:\s*(\d{1,2})月(\d{1,2})日-(\d{1,2})月(\d{1,2})日10:00""")

    /**
     * 百万消费的日期后面紧跟着活动说明，用这段说明把它和美食悬赏区分开。
     * 只保留开头的「以下方式消费点券可领取豪礼：」，后面那串奖励清单改起来太勤。
     */
    private val MillionConsumptionTime = Regex(
        """(\d{1,2})月(\d{1,2})日-(\d{1,2})月(\d{1,2})日10:00"\s*reddes="以下方式消费点券可领取豪礼：""",
    )

    private fun bounty(body: String, double: DoubleSummary?): DashboardEntry? {
        val match = BountyTime.find(body) ?: return null
        val range = resolveMonths(match) ?: return null
        return rangeEntry(
            id = DashboardCardId.Bounty,
            start = range.first,
            end = range.second,
            detail = double?.text.orEmpty(),
            // 翻倍只在活动进行中才有意义：卡面仍是白卡，只把进度底与 X/Y 换成绿色；
            // 进度底的取色在界面层按卡面亮度校准（SPEC_2025 深色下 tertiaryContainer 是亮色）。
            activeStyle = if (double?.enabled == true) DashboardStyle.GreenProgress else DashboardStyle.Neutral,
            // 弹层里直接铺声望奖励档位：米鼠的图就是这张奖励表，不再重复放图。
            popularityRewards = true,
        )
    }

    /**
     * 百万消费：只留卡片状态与进度，点卡片直接进内容直达的百万消费页。
     *
     * 「适度游戏，理性消费」与开始 / 结束时间都在那一页，这里只把路由交给 [DashboardEntry.routeId]。
     */
    private fun millionConsumption(body: String): DashboardEntry? {
        val match = MillionConsumptionTime.find(body) ?: return null
        val range = resolveMonths(match) ?: return null
        return DashboardEntry(
            status = rangeStatus(range.first, range.second),
            routeId = "limitedGift",
        )
    }

    /**
     * 配置里的日期只有「X月X日」，需要按当前月份补年份。
     * 跨年活动（开始月大于结束月）分两种情况：
     * 现在是开始月 → 结束在明年；现在是结束月 → 开始在去年；都不是就判失败。
     */
    private fun resolveMonths(match: MatchResult): Pair<LocalDate, LocalDate>? {
        val startMonth = match.groupValues[1].toInt()
        val startDay = match.groupValues[2].toInt()
        val endMonth = match.groupValues[3].toInt()
        val endDay = match.groupValues[4].toInt()
        val today = DashboardDates.today()
        val years = when {
            startMonth > endMonth -> when (today.monthValue) {
                startMonth -> today.year to today.year + 1
                endMonth -> today.year - 1 to today.year
                else -> return null
            }
            else -> today.year to today.year
        }
        return try {
            LocalDate.of(years.first, startMonth, startDay) to
                LocalDate.of(years.second, endMonth, endDay)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 悬赏卡：进度天数要减 1，没有结束当天 10 点的截断。
     *
     * 时间与弹层都由这里产出；[popularityRewards] 为 true 时弹层里不再放米鼠的图，
     * 改为直接铺内容直达的声望奖励档位。
     */
    private fun rangeEntry(
        id: DashboardCardId,
        start: LocalDate,
        end: LocalDate,
        detail: String = "",
        activeStyle: DashboardStyle = DashboardStyle.Neutral,
        popularityRewards: Boolean = false,
    ): DashboardEntry {
        val today = DashboardDates.today()
        val active = !today.isBefore(start) && !today.isAfter(end)
        return dashboardEntryWithSheet(
            id = id,
            status = rangeStatus(start, end),
            detail = detail,
            style = if (active) activeStyle else DashboardStyle.Neutral,
            times = timesOf(start, end),
            popularityRewards = popularityRewards,
        )
    }

    /**
     * 悬赏这类起止活动的进行中状态：进度天数没有结束当天 10 点的截断。
     * 百万消费的卡片状态也用它：详情在内容直达页，卡片上的进度照旧显示。
     */
    private fun rangeStatus(start: LocalDate, end: LocalDate): String {
        val today = DashboardDates.today()
        return when {
            today.isBefore(start) -> "即将开始"
            today.isAfter(end) -> DashboardStatus.None
            else -> {
                val length = DashboardDates.daysBetween(start, end) - 1
                "${DashboardDates.daysBetween(start, today)}/$length"
            }
        }
    }

    // ---- 抢红包 ----

    private val LuckyMoneyBlock = Regex("""<LuckyMoney\b[^>]*>[\s\S]*?</LuckyMoney>""")
    private val LiTag = Regex("""<li\b[^>]*>""")
    private val BeginTimeAttr = Regex("""beginTime\s*=\s*"([^"]*)"""")
    private val EndTimeAttr = Regex("""endTime\s*=\s*"([^"]*)"""")
    private val TotalAttr = Regex("""total\s*=\s*"([^"]*)"""")
    private val UserNumAttr = Regex("""userNum\s*=\s*"([^"]*)"""")
    private val MinGetAttr = Regex("""minGet\s*=\s*"([^"]*)"""")
    private val MaxGetAttr = Regex("""maxGet\s*=\s*"([^"]*)"""")

    /**
     * 今天有场次就是「今日开启」（WarningCard同款的醒目红），点卡片先弹提示、
     * 说明今天的场次时段；今天没有则显示下一场的日期，未来一场都没有就写「暂无」。
     *
     * 场次卡为整行大卡，除日期时段外还带红包总金额、个数与单个金额区间。
     */
    private fun luckyMoney(body: String): DashboardEntry? {
        val block = LuckyMoneyBlock.find(body)?.value ?: return null
        val sessions = parseLuckyMoneySessions(block) ?: return null
        val now = Instant.now().epochSecond
        val today = LocalDate.now(BeiJing)
        // 今天有场次（哪怕已经结束）就仍算「今日开启」，提示取还在进行或还没开始的那一场。
        val todaySessions = sessions.filter { beijingDate(it.begin) == today }
        val todaySession = todaySessions.firstOrNull { it.end > now } ?: todaySessions.firstOrNull()
        val upcoming = sessions.filter { it.end > now }.map(::sessionOf)
        if (todaySession != null) {
            val tip = "今日${beijingClock(todaySession.begin)}到${beijingClock(todaySession.end)}期间有抢红包活动，" +
                "不同服务器开启时刻不同，请进入游戏查看具体开始时刻"
            return dashboardEntryWithSheet(
                id = DashboardCardId.LuckyMoney,
                status = "今日开启",
                style = DashboardStyle.Red,
                sessions = upcoming,
                sessionLayout = DashboardSessionLayout.Full,
                note = CalendarNote,
                todayTip = tip,
            )
        }
        val next = sessions.firstOrNull { it.begin > now } ?: return DashboardEntry(DashboardStatus.None)
        return dashboardEntryWithSheet(
            id = DashboardCardId.LuckyMoney,
            status = beijingDate(next.begin).toString(),
            sessions = upcoming,
            sessionLayout = DashboardSessionLayout.Full,
            note = CalendarNote,
        )
    }

    // ---- 甜蜜岛 / 走马观花 ----

    private val SystemOpenBlock = Regex("""<systemOpen\b[^>]*>[\s\S]*?</systemOpen>""")
    private val TjbzOpenBlock = Regex("""<tjbz_Open\b[^>]*>[\s\S]*?</tjbz_Open>""")
    private val MapBlock = Regex("""<map\b[^>]*>[\s\S]*?</map>""")
    private val OpenTag = Regex("""<open\b[^>]*>""")
    private val StartTimeAttr = Regex("""startTime\s*=\s*"([^"]*)"""")

    /**
     * 两个活动共用一套状态判断：今天那场还没结束就是「今日开启」（状态卡绿底），
     * 否则显示接下来最近的开启日期，一场都不剩就写「暂无」。
     * 走马观花只看 `tjbz_Open` 里第一个 `map`。
     */
    private fun sessionStatus(
        id: DashboardCardId,
        body: String,
        blockPattern: Regex,
        firstMapOnly: Boolean,
    ): DashboardEntry? {
        val block = blockPattern.find(body)?.value ?: return null
        val scope = if (firstMapOnly) MapBlock.find(block)?.value ?: return null else block
        val sessions = parseSessions(scope, OpenTag, StartTimeAttr, EndTimeAttr) ?: return null
        val now = Instant.now().epochSecond
        val today = LocalDate.now(BeiJing)
        val upcoming = sessions.filter { it.second > now }.map(::sessionOf)
        // 今天还有没结束的场次（正在进行的、或今天稍后开放的）就算「今日开启」。
        val activeToday = sessions.any {
            it.second > now && (it.first <= now || beijingDate(it.first) == today)
        }
        return when {
            activeToday -> dashboardEntryWithSheet(
                id = id,
                status = "今日开启",
                style = DashboardStyle.Green,
                sessions = upcoming,
                note = CalendarNote,
            )
            // 今天没开、以后也没有场次：卡片留着，右侧写「暂无」。
            upcoming.isEmpty() -> DashboardEntry(DashboardStatus.None)
            else -> {
                // 全部场次里排在今天之后的第一场；跨零点的场次把日期往后再推一格。
                val next = sessions.firstOrNull { it.first > now && beijingDate(it.first) != today }
                    ?: sessions.firstOrNull { it.first > now }
                    ?: return null
                dashboardEntryWithSheet(
                    id = id,
                    status = beijingDate(next.first).toString(),
                    sessions = upcoming,
                    note = CalendarNote,
                )
            }
        }
    }

    // ---- 公共工具 ----

    /** 秒级时间戳列表（已按开始时间升序）→ 起止对；一条都解析不出来返回 null。 */
    private fun parseSessions(
        scope: String,
        tagPattern: Regex,
        beginPattern: Regex,
        endPattern: Regex,
    ): List<Pair<Long, Long>>? {
        val sessions = tagPattern.findAll(scope).mapNotNull { tag ->
            val begin = attribute(tag.value, beginPattern)?.toLongOrNull() ?: return@mapNotNull null
            val end = attribute(tag.value, endPattern)?.toLongOrNull() ?: return@mapNotNull null
            if (begin <= 0L || end < begin) return@mapNotNull null
            begin to end
        }.sortedBy { it.first }.toList()
        return sessions.takeIf { it.isNotEmpty() }
    }

    /** 抢红包的一场：除起止时间戳外还带红包总金额、个数与单个金额区间（单位 D）。 */
    private data class LuckyMoneySession(
        val begin: Long,
        val end: Long,
        val total: Int,
        val userNum: Int,
        val minGet: Int,
        val maxGet: Int,
    )

    /** 抢红包场次：起止时间与四个红包字段都齐全才算一场，按开始时间升序。 */
    private fun parseLuckyMoneySessions(scope: String): List<LuckyMoneySession>? {
        val sessions = LiTag.findAll(scope).mapNotNull { tag ->
            val begin = attribute(tag.value, BeginTimeAttr)?.toLongOrNull() ?: return@mapNotNull null
            val end = attribute(tag.value, EndTimeAttr)?.toLongOrNull() ?: return@mapNotNull null
            val total = attribute(tag.value, TotalAttr)?.toIntOrNull() ?: return@mapNotNull null
            val userNum = attribute(tag.value, UserNumAttr)?.toIntOrNull() ?: return@mapNotNull null
            val minGet = attribute(tag.value, MinGetAttr)?.toIntOrNull() ?: return@mapNotNull null
            val maxGet = attribute(tag.value, MaxGetAttr)?.toIntOrNull() ?: return@mapNotNull null
            if (begin <= 0L || end < begin) return@mapNotNull null
            LuckyMoneySession(begin, end, total, userNum, minGet, maxGet)
        }.sortedBy { it.begin }.toList()
        return sessions.takeIf { it.isNotEmpty() }
    }

    /**
     * 场次卡的数据：日期与时段分开存，界面拿日期当标题、时段当摘要。
     * 抢红包额外带上红包信息；手机双行、PAD 单行由界面层决定。
     */
    private fun sessionOf(range: Pair<Long, Long>): DashboardSession = DashboardSession(
        beginEpochSecond = range.first,
        endEpochSecond = range.second,
        date = beijingDate(range.first).toString(),
        time = "${beijingClock(range.first)} - ${beijingClock(range.second)}",
    )

    private fun sessionOf(session: LuckyMoneySession): DashboardSession = DashboardSession(
        beginEpochSecond = session.begin,
        endEpochSecond = session.end,
        date = beijingDate(session.begin).toString(),
        time = "${beijingClock(session.begin)} - ${beijingClock(session.end)}",
        description = "共${session.total}D，${session.userNum}个红包\n" +
            "每个红包最少${session.minGet}D，最多${session.maxGet}D",
    )

    private fun attribute(tag: String, pattern: Regex): String? =
        pattern.find(tag)?.groupValues?.get(1)?.trim()

    private fun beijingDateTime(epochSeconds: Long) =
        Instant.ofEpochSecond(epochSeconds).atZone(BeiJing)

    /** 场次时段：只取 `HH:mm`，日期由 [beijingDate] 单独给。 */
    private fun beijingClock(epochSeconds: Long): String =
        beijingDateTime(epochSeconds).format(SessionClockFormatter)

    private fun beijingDate(epochSeconds: Long): LocalDate =
        Instant.ofEpochSecond(epochSeconds).atZone(BeiJing).toLocalDate()

    private fun timesOf(start: LocalDate, end: LocalDate): List<DashboardTimeLine> = listOf(
        DashboardTimeLine("开始时间", start.toString()),
        DashboardTimeLine("结束时间", end.toString()),
    )

    /** 秒级时间戳 → 设备本地时区的自然日。 */
    private fun timestampToDate(text: String): LocalDate? =
        text.toLongOrNull()?.let {
            Instant.ofEpochSecond(it).atZone(ZoneId.systemDefault()).toLocalDate()
        }

    /** 入口图标的日期写法：`2026/11/05 10:00:00` → 日期，格式对不上返回 null。 */
    private fun slashDate(text: String): LocalDate? =
        DashboardDates.parse(text.trim().substringBefore(' ').replace('/', '-'))

    private fun MutableMap<DashboardCardId, DashboardEntry>.putIfPresent(
        id: DashboardCardId,
        entry: DashboardEntry?,
    ) {
        if (entry != null) this[id] = entry
    }
}
