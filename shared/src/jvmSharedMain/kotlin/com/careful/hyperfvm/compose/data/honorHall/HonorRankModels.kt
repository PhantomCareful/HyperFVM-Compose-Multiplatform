package com.careful.hyperfvm.compose.data.honorHall

import java.time.LocalDateTime

/**
 * 排行榜每天 08:00 更新：当天 08:00 到次日 08:00 之间是同一份数据，
 * 中途退出再重进不必重新抓取。
 *
 * 08:00 之前仍算前一天那一期——那时服务器还没换榜，缓存继续有效。
 *
 * 刷新时机由 [HonorRankRepository] 按这个时间点判定：上次成功刷新落在最近一个 08:00
 * （本期起点）之后就沿用缓存，过了 08:00 才重新抓整份。
 */
const val HonorRankRefreshHour = 8

/**
 * 当前数据所属的更新周期，取周期起始日期（`yyyy-MM-dd`）。
 *
 * 08:00 之前仍算前一天那一期——那时服务器还没换榜，缓存继续有效。
 */
fun currentHonorRankPeriod(now: LocalDateTime = LocalDateTime.now()): String {
    val date = if (now.hour < HonorRankRefreshHour) now.toLocalDate().minusDays(1) else now.toLocalDate()
    return date.toString()
}

/**
 * 荣誉殿堂的六个排行榜。
 *
 * 前三个来自各自独立的 XML（根节点分别是 `point_rank` / `consume` / `experiencepoint_rank`）；
 * 公会点榜与功勋榜共用 `sum_consortia_rank.xml`，数据分别在 `<point>` 与 `<score>` 两个块里；
 * 图鉴榜是 4399 的一份全服汇总榜（`handbook_rank.xml`）：条目自带 `plat` / `serverID`，
 * 按它们归到各平台区服，但页面不提供平台区服筛选。
 *
 * 字段在各 XML 里并不统一（富豪榜的排名叫 `consume_rank`、经验榜的数值叫 `point`），
 * 这里把差异收进枚举参数，解析代码只写一份。
 */
enum class HonorRankKind(
    /** 路由与缓存文件用的稳定标识；改名会让已有缓存失效。 */
    val id: String,
    val title: String,
    /** 榜单 XML 文件名，拼在「平台根地址 / 区服号 /」后面。 */
    val xmlFileName: String,
    /** 搜索对象：普通榜是角色名，公会榜是公会名。 */
    val searchLabel: String,
    /** summary 里数值行的名字。 */
    val valueLabel: String,
    /** 数值字段的属性名。 */
    val valueAttr: String,
    /** 排名字段的属性名：富豪榜是 `consume_rank`，其余都是 `rank`。 */
    val rankAttr: String,
    /** 数据所在的子块名；null 表示 `item` 直接挂在根节点下。 */
    val blockTag: String? = null,
    /**
     * 整份榜单的完整地址：图鉴榜只有一份全服大总榜，抓取时直接走这里，
     * 不再拼「平台根地址 / 区服号 / 文件名」。
     */
    val directUrl: String? = null,
) {
    Experience(
        id = "experience",
        title = "经验榜",
        xmlFileName = "sum_point_rank.xml",
        searchLabel = "角色名",
        valueLabel = "经验值",
        valueAttr = "point",
        rankAttr = "rank",
    ),
    Wealth(
        id = "wealth",
        title = "富豪榜",
        xmlFileName = "sum_consume_rank.xml",
        searchLabel = "角色名",
        valueLabel = "消费点券",
        valueAttr = "consume_coin",
        rankAttr = "consume_rank",
    ),
    Arena(
        id = "arena",
        title = "竞技经验榜",
        xmlFileName = "sum_experiencepoint_rank.xml",
        searchLabel = "角色名",
        valueLabel = "竞技经验",
        valueAttr = "experiencepoint",
        rankAttr = "rank",
    ),
    ConsortiaPoint(
        id = "consortiaPoint",
        title = "公会点榜",
        xmlFileName = "sum_consortia_rank.xml",
        searchLabel = "公会名",
        valueLabel = "公会点",
        valueAttr = "point",
        rankAttr = "rank",
        blockTag = "point",
    ),
    ConsortiaScore(
        id = "consortiaScore",
        title = "功勋榜",
        xmlFileName = "sum_consortia_rank.xml",
        searchLabel = "公会名",
        valueLabel = "功勋",
        valueAttr = "score",
        rankAttr = "rank",
        blockTag = "score",
    ),
    Handbook(
        id = "handbook",
        title = "图鉴榜",
        xmlFileName = "handbook_rank.xml",
        searchLabel = "角色名",
        valueLabel = "总收集点",
        valueAttr = "collectPt",
        rankAttr = "rank",
        directUrl = "https://q.ms.huanlecdn.com/4399/cdn.123u.com/rank/handbook/handbook_rank.xml",
    ),
    ;

    /** 公会榜的条目主体是公会，其余榜是角色。 */
    val isConsortia: Boolean get() = blockTag != null

    /**
     * 图鉴榜这类整份榜单只有一个文件：条目虽然带平台区服，但抓取时无法按区服拆分，
     * 页面也不提供平台区服筛选。
     */
    val isGlobal: Boolean get() = directUrl != null

    companion object {
        fun fromId(id: String): HonorRankKind? = entries.firstOrNull { it.id == id }
    }
}

/**
 * 榜单所在的平台。
 *
 * 各平台的前置链接不同；4399 持续开新区服，区服上限不固定（[fixedMaxServer] 为 null，
 * 每次换榜周期探测一次），其余平台的区服是固定编号——QQ游戏大厅与 7K7K 的上限按
 * 2026-12 的实际规模写死，开新服后要同步改这里并重新扫描合服表。
 */
enum class HonorPlatform(
    val id: String,
    val title: String,
    /** 区服号前的公共前缀，末尾带 `/`。 */
    val baseUrl: String,
    /** 区服号上限；null 表示需要动态探测（4399）。 */
    val fixedMaxServer: Int?,
) {
    Hl4399(
        id = "hl4399",
        title = "4399",
        baseUrl = "https://q.ms.huanlecdn.com/4399/cdn.123u.com/rank/",
        fixedMaxServer = null,
    ),
    QQZone(
        id = "qqZone",
        title = "QQ空间",
        baseUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/rank/",
        fixedMaxServer = 26,
    ),
    T3366(
        id = "t3366",
        title = "3366",
        baseUrl = "https://cdn-qq-ms.123u.com/cdn.3366.123u.com/rank/",
        fixedMaxServer = 6,
    ),
    QQGame(
        id = "qqGame",
        title = "QQ游戏大厅",
        baseUrl = "https://td-qqgame-ms.123u.com/rank/",
        fixedMaxServer = 8,
    ),
    K7K7(
        id = "7k7k",
        title = "7K7K",
        baseUrl = "https://q.ms.huanlecdn.com/7k7k/cdn.123u.com/rank/",
        fixedMaxServer = 21,
    ),
    ;

    companion object {
        fun fromId(id: String): HonorPlatform? = entries.firstOrNull { it.id == id }
    }
}

/**
 * 一条上榜记录。
 *
 * [name] 是条目的主体（普通榜为角色名、公会榜为公会名），[unionName] 是附注
 * （普通榜为所属公会、公会榜为会长名）；两个视图共用这一份数据：
 * 总榜按 [rank] 排，具体区服按 [serverRank] 排。
 *
 * 合服的区服共用一份榜单：[server] 是组里的代表区服（最小的号码），只保留这一份
 * 数据，[mergedServers] 记着整组区服用于展示和筛选。
 */
data class HonorRankEntry(
    val platform: HonorPlatform,
    val server: Int,
    /** 该区服榜单里的原始排名。 */
    val serverRank: Int,
    /** 全部平台合并后的总榜名次，从 1 开始；区服视图不展示它。 */
    val rank: Int,
    /** 排序与展示用的数值：经验 / 消费点券 / 竞技经验 / 公会点 / 功勋。 */
    val value: Long,
    /** 角色名（公会榜为公会名）。 */
    val name: String,
    /** 所属公会名称（公会榜为会长名）。 */
    val unionName: String,
    /** 公会等级，只有公会榜有；0 表示不适用。 */
    val guildLevel: Int = 0,
    /** 合服时整组的区服号（升序，含代表区服自己）；没合服为 null。 */
    val mergedServers: List<Int>? = null,
)

/**
 * 合服分组：这些区服共用同一份榜单数据（如 4399 的 2~6 服、129~192 服）。
 *
 * [servers] 升序排列，第一个是榜单里保留数据的代表区服；其余成员只在标签与筛选里出现。
 */
data class MergedServerGroup(
    val platform: HonorPlatform,
    val servers: List<Int>,
)

/** 一个榜单在某个更新周期内的完整数据：全部平台的所有区服合并后的总榜。 */
data class HonorRankBoard(
    val kind: HonorRankKind,
    /** 数据所属的更新周期，格式见 [currentHonorRankPeriod]；仅作记录，不参与刷新判定。 */
    val periodKey: String,
    /** 4399 平台探测到的最大区服号。 */
    val maxServer4399: Int,
    /** 拉取失败（网络异常或该服没有这一榜）的区服数；0 表示全部成功。 */
    val failedServers: Int,
    /** 已按总榜名次排好；区服视图从里面按平台过滤后再排。 */
    val entries: List<HonorRankEntry>,
    /** 合服分组：同一平台下共用一份榜单的区服；没有合服时为空。 */
    val mergedServerGroups: List<MergedServerGroup> = emptyList(),
    /**
     * 旧版本按文件响应头记录的版本串；刷新改由换榜时间判定后不再写入，恒为 null。
     * 字段与缓存格式保留，避免老缓存整份作废。
     */
    val version: String? = null,
)

/** 「平台·区服」的展示文案，如 `4399·835服`；合服时显示整组范围，如 `4399·2-6服`。 */
fun HonorRankEntry.serverLabel(): String {
    val servers = mergedServers
    val range = if (servers != null && servers.size > 1) formatServerNumbers(servers) else "$server"
    return "${platform.title}·${range}服"
}

/**
 * 把区服号压缩成展示文案：连续的区段写成 `2-6`，不连续的段用顿号隔开。
 *
 * 合服组目前都是连续编号，这里仍按通用写法处理，将来出现跳号也不会展示错。
 */
fun formatServerNumbers(servers: List<Int>): String {
    if (servers.isEmpty()) return ""
    val sorted = servers.sorted()
    val parts = mutableListOf<String>()
    var start = sorted.first()
    var previous = start
    for (index in 1 until sorted.size) {
        val current = sorted[index]
        if (current == previous + 1) {
            previous = current
            continue
        }
        parts += if (start == previous) "$start" else "$start-$previous"
        start = current
        previous = current
    }
    parts += if (start == previous) "$start" else "$start-$previous"
    return parts.joinToString(separator = "、")
}

/**
 * 把任意区服号折算成榜单里的代表区服号：合服组内的成员都指向组里最小的号码。
 *
 * 区服筛选用：选了 150 服时展示 129-192 那一组的数据。
 */
fun HonorRankBoard.representativeServer(platform: HonorPlatform, server: Int): Int =
    representativeServer(platform, server, mergedServerGroups)

/** 与 [HonorRankBoard.representativeServer] 同一套折算，合服表单独传（筛选弹层还没拿到榜单时用）。 */
fun representativeServer(
    platform: HonorPlatform,
    server: Int,
    mergedGroups: List<MergedServerGroup>,
): Int = mergedGroups
    .firstOrNull { it.platform == platform && server in it.servers }
    ?.servers
    ?.firstOrNull()
    ?: server

/** 该区服所属合服组的整组区服号（升序）；没合服返回 null。 */
fun HonorRankBoard.mergedServersOf(platform: HonorPlatform, server: Int): List<Int>? =
    mergedServerGroups.firstOrNull { it.platform == platform && server in it.servers }?.servers

/** 区服号码的展示文案：合服时是整组范围（如 `129-192`），否则就是号码本身。 */
fun HonorRankBoard.serverRangeLabel(platform: HonorPlatform, server: Int): String =
    mergedServersOf(platform, server)?.let { formatServerNumbers(it) } ?: "$server"

/**
 * 区服筛选的一个候选项：独立区服一项，或共用同一份榜单的一组合服区服一项。
 *
 * [server] 是代表区服号（独立区服就是它自己，合服组是组里最小的号码），
 * 与 [HonorRankBoard.representativeServer] 折算后的值一致；[label] 是卡片上显示的文案，
 * 如 `1`、`2~6`。
 */
data class HonorServerOption(
    val server: Int,
    val label: String,
)

/**
 * 按平台区服上限与合服表列出候选区服：独立区服各占一项，合服组合并成一项
 * （4399 的 2-6 服显示为 `2~6`）。
 *
 * 合服组里超过上限的成员会被截掉，截完不足两服就当独立区服；上限未知
 * （[maxServer] 为 null 或 <= 0，如 4399 还没探测到）返回空列表。
 */
fun honorServerOptions(
    platform: HonorPlatform,
    maxServer: Int?,
    mergedGroups: List<MergedServerGroup>,
): List<HonorServerOption> {
    if (maxServer == null || maxServer <= 0) return emptyList()
    val groups = mergedGroups.filter { it.platform == platform }
    val covered = HashSet<Int>()
    val options = ArrayList<HonorServerOption>()
    for (server in 1..maxServer) {
        if (server in covered) continue
        val group = groups.firstOrNull { server in it.servers }
            ?.servers
            ?.filter { it in 1..maxServer }
            .orEmpty()
        if (group.size > 1) {
            covered += group
            options += HonorServerOption(
                server = group.min(),
                label = formatServerNumbers(group).replace('-', '~'),
            )
        } else {
            options += HonorServerOption(server = server, label = "$server")
        }
    }
    return options
}
