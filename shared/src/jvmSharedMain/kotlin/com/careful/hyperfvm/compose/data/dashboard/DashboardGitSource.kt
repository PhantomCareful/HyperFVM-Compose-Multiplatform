package com.careful.hyperfvm.compose.data.dashboard

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Git 配置源，从仪表盘远程 JSON 读取活动配置。
 *
 * [GitUrl] 是一个 JSON 数组，每项形如
 * `{"name": "三岛", "startDate": "2026-01-30", "endDate": "2026-02-05"}`，
 * 带卡表的活动还会多一个 `cardList`（`|` 分隔），世界BOSS 多 `challengeDate` /
 * `settlementDate`，营地任务多 `urlTask`。
 * 日氪与福利打卡不在这份报文里：日氪的时间与档位读包的 `rechargeActivity.xml`，
 * 福利打卡的起止与关闭时间、本期新卡形态读包的 `birthdayActivity.xml`。
 *
 * 同一份字段现在既算卡片状态，也拼出点击卡片后的详情弹层：
 * 起止时间、返场卡片名单、底部按钮。
 */
internal object DashboardGitSource {

    /** 仪表盘活动配置的远程地址。 */
    private const val GitUrl = "https://gitee.com/phantom-careful/hyper-fvm-updater/raw/main/dashboard.m3u"

    /** 整个数据源拿不到时，这些卡统一显示「网络异常」。 */
    private const val NetworkError = "网络异常"

    /** 带卡表的活动统一用这个分组标题。 */
    private const val CardsSection = DashboardCardsSection

    fun fetch(backup: DashboardBackup): Map<DashboardCardId, DashboardEntry> {
        // 优先走网络；连不上时 backup 会回退到上一次成功拿到的报文，重新解析一遍。
        val body = backup.fetch(GitUrl) ?: return networkError()
        val array = try {
            JSONArray(body)
        } catch (_: Exception) {
            return networkError()
        }
        val result = mutableMapOf<DashboardCardId, DashboardEntry>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            // 单条解析失败不能拖垮整张表：数据源偶尔会漏字段，跳过让它走「获取失败」即可。
            try {
                parseItem(item)?.let { (id, entry) -> result[id] = entry }
            } catch (_: Exception) {
                // 留空，界面按 DashboardStatus.Failed 兜底。
            }
        }
        return result
    }

    /** 按 `name` 分发；返回 null 表示不展示的条目（如 App 通知）。 */
    private fun parseItem(item: JSONObject): Pair<DashboardCardId, DashboardEntry>? =
        when (item.optString("name")) {
            "三岛" -> DashboardCardId.ThreeIslands to cardListRatio(
                id = DashboardCardId.ThreeIslands,
                item = item,
                images = listOf("tiramisu_image_1"),
            )
            "助人为乐" -> DashboardCardId.CrossServerTeamUp to generic(DashboardCardId.CrossServerTeamUp, item)
            "营地任务" -> DashboardCardId.CampTask to campTask(item)
            "世界BOSS" -> DashboardCardId.WorldBoss to worldBoss(item)
            // App 通知及其它不在这里展示的条目。
            else -> null
        }

    /**
     * 通用活动：助人为乐。
     *
     * 结束当天过了 10 点就当活动结束；世界BOSS 不适用这条规则，
     * 所以那张卡单独实现。
     */
    private fun generic(
        id: DashboardCardId,
        item: JSONObject,
        images: List<String> = emptyList(),
    ): DashboardEntry {
        val (today, start, end) = range(item)
        val status = when {
            today.isBefore(start) -> "即将开始"
            today.isAfter(end) -> DashboardStatus.None
            today == end && DashboardDates.hour() >= 10 -> DashboardStatus.None
            else -> "${DashboardDates.daysBetween(start, today)}/${DashboardDates.daysBetween(start, end)}"
        }
        return dashboardEntryWithSheet(
            id = id,
            status = status,
            times = timesOf(start, end),
            images = images,
        )
    }

    /** 营地任务：通用活动加上两个底部入口（顺序表跳浏览器、解谜图直接铺在弹层里）。 */
    private fun campTask(item: JSONObject): DashboardEntry {
        val (today, start, end) = range(item)
        val status = when {
            today.isBefore(start) -> "即将开始"
            today.isAfter(end) -> DashboardStatus.None
            today == end && DashboardDates.hour() >= 10 -> DashboardStatus.None
            else -> "${DashboardDates.daysBetween(start, today)}/${DashboardDates.daysBetween(start, end)}"
        }
        val url = item.optString("urlTask").trim()
        // 链接缺失时不放一个点了报错的按钮。
        val links = if (url.isEmpty()) emptyList() else listOf(DashboardLink("营地任务顺序表", url))
        return dashboardEntryWithSheet(
            id = DashboardCardId.CampTask,
            status = status,
            times = timesOf(start, end),
            images = listOf("tiramisu_image_2"),
            links = links,
        )
    }

    /**
     * 世界BOSS：一个赛季四个阶段（预热 → 挑战 → 结算 → 领奖），
     * 且没有「结束当天 10 点后算结束」这条规则。
     *
     * 预热期一定只有一天；挑战期与结算期都按天数画进度，最后一天是领奖。
     *
     * 弹层底部两个按钮：「赛季规则」「赛季奖励」，各对应一条 B 站
     * 图文动态（云端 `urlRule` / `urlReward`）。链接为空时就不放那个按钮。
     */
    private fun worldBoss(item: JSONObject): DashboardEntry {
        val (today, start, end) = range(item)
        val challenge = parseDate(item, "challengeDate")
        val settlement = parseDate(item, "settlementDate")
        val status = when {
            today.isBefore(start) -> "即将开始"
            today.isAfter(end) -> DashboardStatus.None
            today.isBefore(challenge) -> "预热中"
            today.isBefore(settlement) -> "${DashboardDates.daysBetween(challenge, today)}/" +
                "${DashboardDates.daysBetween(challenge, settlement) - 1}"
            today.isBefore(end) -> "${DashboardDates.daysBetween(settlement, today)}/" +
                "${DashboardDates.daysBetween(settlement, end)}"
            // 赛季最后一天：结算已过，当晚领奖。
            else -> "领奖时间"
        }
        val times = listOf(
            DashboardTimeLine("预热期", start.toString()),
            DashboardTimeLine("挑战开始", challenge.toString()),
            DashboardTimeLine("结算开始", settlement.toString()),
            DashboardTimeLine("领奖日期", end.toString()),
        )
        val links = buildList {
            val rule = item.optString("urlRule").trim()
            if (rule.isNotEmpty()) add(DashboardLink("赛季规则", rule))
            val reward = item.optString("urlReward").trim()
            if (reward.isNotEmpty()) add(DashboardLink("赛季奖励", reward))
        }
        return dashboardEntryWithSheet(
            id = DashboardCardId.WorldBoss,
            status = status,
            times = times,
            links = links,
        )
    }

    /**
     * 三岛：带卡表、进度天数要减 1 的那一类。
     */
    private fun cardListRatio(
        id: DashboardCardId,
        item: JSONObject,
        images: List<String>,
    ): DashboardEntry {
        val (today, start, end) = range(item)
        val length = DashboardDates.daysBetween(start, end) - 1
        val status = when {
            today.isBefore(start) -> "即将开始"
            today.isAfter(end) -> DashboardStatus.None
            today == end && DashboardDates.hour() >= 10 -> DashboardStatus.None
            else -> "${DashboardDates.daysBetween(start, today)}/$length"
        }
        return dashboardEntryWithSheet(
            id = id,
            status = status,
            times = timesOf(start, end),
            sectionTitle = CardsSection,
            cards = cardsOf(item),
            images = images,
        )
    }

    /** 读出今天与活动起止日期；字段缺失或格式不对时抛异常，由 [fetch] 跳过这张卡。 */
    private fun range(item: JSONObject): Triple<LocalDate, LocalDate, LocalDate> = Triple(
        DashboardDates.today(),
        parseDate(item, "startDate"),
        parseDate(item, "endDate"),
    )

    private fun parseDate(item: JSONObject, key: String): LocalDate =
        DashboardDates.parse(item.getString(key)) ?: error("$key 格式不对")

    /** `cardList` 是 `|` 分隔的卡片名，空段直接丢掉。 */
    private fun cardsOf(item: JSONObject): List<String> =
        item.optString("cardList")
            .split("|")
            .map(String::trim)
            .filter(String::isNotEmpty)

    private fun timesOf(start: LocalDate, end: LocalDate): List<DashboardTimeLine> = listOf(
        DashboardTimeLine("开始时间", start.toString()),
        DashboardTimeLine("结束时间", end.toString()),
    )

    private fun networkError(): Map<DashboardCardId, DashboardEntry> = listOf(
        DashboardCardId.CrossServerTeamUp,
        DashboardCardId.ThreeIslands,
        DashboardCardId.CampTask,
        // 网络失败时世界BOSS 也保留并给出同样的提示：卡片显隐已经交给用户自己控制。
        DashboardCardId.WorldBoss,
    ).associateWith { DashboardEntry(NetworkError) }
}
