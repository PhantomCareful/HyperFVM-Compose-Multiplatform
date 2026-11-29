package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.atomic.AtomicInteger

/**
 * 荣誉殿堂的数据层：把三个平台所有区服的榜单 XML 拉下来，合并成一个总榜。
 *
 * 数据量最大的是 4399：区服号持续增长（2026 年末已经到 835 服），单榜约 45 KB，
 * 全量约 40 MB。因此：
 * - 4399 的区服上限不等同于固定值：缓存里没有时用「翻倍找上界 + 二分」探测，
 *   与榜单一样按每天 08:00 的周期记录，同一周期内只探测一次；
 * - 拉取走 24 路并发，界面显示已完成的区服数；
 * - 合服的区服（如 4399 的 2~6 服）共用一份榜单，识别后只保留代表区服的一份，
 *   否则总榜里同一个人会重复上榜（见 [dedupeMergedServers]）；
 * - 合并结果按周期落盘（[HonorRankCache]），同一天再次进入直接读缓存。
 *
 * 任何一个区服失败（网络抖动或该服没有这一榜）都只是跳过并计数，
 * 只有全部区服都失败时才把整次加载判为失败。
 */
object HonorRankRepository {

    /** 同一时刻最多并发的区服请求数。 */
    private const val Concurrency = 24

    /** 每完成这么多个区服就回调一次进度，避免界面每秒重组几十次。 */
    private const val ProgressStep = 8

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 20_000

    /** 探测用的短超时：只是一次 HEAD，不该等太久。 */
    private const val ProbeTimeoutMs = 8_000

    /**
     * 打开一个 HTTP 连接。
     *
     * JDK 20 起 `URL(String)` 构造函数已弃用：统一走 URI 校验后再转 URL。
     */
    private fun openHttp(url: String): HttpURLConnection = URI.create(url).toURL().openConnection() as HttpURLConnection

    /** 探测上限的兜底：区服号不可能涨到这个数，防止翻倍死循环。 */
    private const val MaxServerCeiling = 16_384

    /** CDN 对浏览器之外的请求偶尔会拦，带一个常规 UA 最稳。 */
    private const val UserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"

    /** 加载进度：先探测 4399 区服范围，再逐个拉取。 */
    data class Progress(
        /** true 表示正在探测 4399 的区服上限。 */
        val probing: Boolean,
        val finished: Int = 0,
        val total: Int = 0,
    )

    private val memoryLock = Any()

    /**
     * 最近一次加载完成的榜单。
     *
     * 只留一份：单榜最多几万条（十几个 MB），五个榜单都常驻没有意义；
     * 其余的靠磁盘缓存恢复，读一次一两百毫秒。
     */
    private var memoryBoard: HonorRankBoard? = null

    /** 同一时刻只允许一个加载在跑：快速重进页面时第二次直接拿第一次的结果。 */
    private val loadMutex = Mutex()

    /** 内存里这一期的榜单；没有或已换期返回 null。界面初始状态用它，避免闪一下加载圈。 */
    fun cachedBoard(kind: HonorRankKind): HonorRankBoard? = synchronized(memoryLock) {
        memoryBoard?.takeIf { it.kind == kind && it.periodKey == currentHonorRankPeriod() }
    }

    /** 4399 上一轮探测到的区服上限（同周期有效），给筛选弹层显示范围提示。 */
    fun knownMaxServer4399(env: AppEnv): Int? =
        HonorRankCache.readMeta(env)?.takeIf { it.periodKey == currentHonorRankPeriod() }?.maxServer4399

    /**
     * 取一个榜单的完整数据：内存 → 磁盘 → 网络。
     *
     * [force] 为 true 时跳过两级缓存（下拉刷新 / 顶栏刷新按钮），重新探测并抓取；
     * 抓取失败抛 [IOException]，调用方保留已有的旧数据并提示。
     */
    suspend fun load(
        env: AppEnv,
        kind: HonorRankKind,
        force: Boolean = false,
        onProgress: (Progress) -> Unit,
    ): HonorRankBoard {
        if (!force) cachedBoard(kind)?.let { return it }
        return loadMutex.withLock {
            if (!force) cachedBoard(kind)?.let { return@withLock it }
            withContext(Dispatchers.IO) {
                val period = currentHonorRankPeriod()
                if (!force) {
                    // 跨进程后的首次进入：磁盘里这一期有就直接读回，不再联网。
                    HonorRankCache.read(env, kind, period)?.let { disk ->
                        synchronized(memoryLock) { memoryBoard = disk }
                        return@withContext disk
                    }
                }
                fetchBoard(env, kind, period, onProgress)
            }
        }
    }

    /** 真正联网的那一段：探测上限 → 并发抓取全部区服 → 合并排序 → 落盘。 */
    private suspend fun fetchBoard(
        env: AppEnv,
        kind: HonorRankKind,
        period: String,
        onProgress: (Progress) -> Unit,
    ): HonorRankBoard {
        reportProgress(onProgress, Progress(probing = true))
        val maxServer4399 = probeMaxServer4399(env, kind, period)
        HonorRankCache.writeMeta(env, HonorRankCache.Meta(periodKey = period, maxServer4399 = maxServer4399))

        val targets = buildList {
            HonorPlatform.entries.forEach { platform ->
                val max = platform.fixedMaxServer ?: maxServer4399
                for (server in 1..max) add(platform to server)
            }
        }
        reportProgress(onProgress, Progress(probing = false, finished = 0, total = targets.size))

        val semaphore = Semaphore(Concurrency)
        val finished = AtomicInteger(0)
        val results = coroutineScope {
            targets.map { (platform, server) ->
                async {
                    semaphore.withPermit {
                        val entries = try {
                            fetchServerWithRetry(kind, platform, server)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            null
                        }
                        val done = finished.incrementAndGet()
                        if (done == targets.size || done % ProgressStep == 0) {
                            reportProgress(
                                onProgress,
                                Progress(probing = false, finished = done, total = targets.size),
                            )
                        }
                        entries?.let { FetchedServer(platform = platform, server = server, entries = it) }
                    }
                }
            }.awaitAll()
        }

        val failedServers = results.count { it == null }
        // 合服识别：同一平台下内容完全相同的区服只留一份，避免总榜里同一个人重复上榜。
        val deduped = dedupeMergedServers(results.filterNotNull())
        if (deduped.entries.isEmpty()) throw IOException("所有区服都没有返回数据，请检查网络后重试")

        // 总榜按数值降序；同值时按平台、区服、原排名稳定排列，两次加载的顺序不会抖。
        val sorted = deduped.entries.sortedWith(
            compareByDescending<HonorRankEntry> { it.value }
                .thenBy { it.platform.ordinal }
                .thenBy { it.server }
                .thenBy { it.serverRank },
        )
        val board = HonorRankBoard(
            kind = kind,
            periodKey = period,
            maxServer4399 = maxServer4399,
            failedServers = failedServers,
            entries = sorted.mapIndexed { index, entry -> entry.copy(rank = index + 1) },
            mergedServerGroups = deduped.mergedGroups,
        )
        HonorRankCache.write(env, board)
        synchronized(memoryLock) { memoryBoard = board }
        return board
    }

    /**
     * 合服去重。
     *
     * 合服的区服共用同一份榜单，抓回来的内容完全一样（如 4399 的 2~6 服、129~192 服）。
     * 这里按解析后的榜单内容识别：同平台下逐条字段都相同的区服并成一组，只保留组里
     * 最小的区服作为代表，其余成员不再上榜；分组留在 board 上，标签与区服筛选接着用。
     */
    private fun dedupeMergedServers(fetched: List<FetchedServer>): DedupeResult {
        val kept = ArrayList<HonorRankEntry>()
        val groups = mutableListOf<MergedServerGroup>()
        HonorPlatform.entries.forEach { platform ->
            // 空榜单（该服这一榜还没生成）不参与识别，免得一群空服互相「合并」。
            val boards = fetched.filter { it.platform == platform && it.entries.isNotEmpty() }
            // 先按签名分桶再逐条比对：签名相同只是候选，防止哈希碰撞把两份不同的榜单并掉。
            for (bucket in boards.groupBy { rankingSignature(it.entries) }.values) {
                val pending = bucket.sortedBy { it.server }.toMutableList()
                while (pending.isNotEmpty()) {
                    val head = pending.removeAt(0)
                    val members = mutableListOf(head)
                    val iterator = pending.iterator()
                    while (iterator.hasNext()) {
                        val candidate = iterator.next()
                        if (sameRanking(head.entries, candidate.entries)) {
                            members += candidate
                            iterator.remove()
                        }
                    }
                    val servers = members.map { it.server }.sorted()
                    if (servers.size > 1) {
                        groups += MergedServerGroup(platform = platform, servers = servers)
                        kept += head.entries.map { it.copy(mergedServers = servers) }
                    } else {
                        kept += head.entries
                    }
                }
            }
        }
        return DedupeResult(entries = kept, mergedGroups = groups)
    }

    /** 榜单内容的签名：把可能相同的区服快速分到同一桶，桶内再逐条比对。 */
    private fun rankingSignature(entries: List<HonorRankEntry>): Long {
        var hash = entries.size.toLong()
        for (entry in entries) {
            hash = hash * 31 + entry.serverRank
            hash = hash * 31 + entry.value
            hash = hash * 31 + entry.guildLevel
            hash = hash * 31 + entry.name.hashCode()
            hash = hash * 31 + entry.unionName.hashCode()
        }
        return hash
    }

    /** 两份榜单是否逐条一致；不比较平台与区服号，合服的区服只在号码上不同。 */
    private fun sameRanking(a: List<HonorRankEntry>, b: List<HonorRankEntry>): Boolean {
        if (a.size != b.size) return false
        for (index in a.indices) {
            val x = a[index]
            val y = b[index]
            if (x.serverRank != y.serverRank || x.value != y.value || x.guildLevel != y.guildLevel ||
                x.name != y.name || x.unionName != y.unionName
            ) {
                return false
            }
        }
        return true
    }

    /** 抓取成功的一个区服：区服号要留到合服识别用。 */
    private class FetchedServer(
        val platform: HonorPlatform,
        val server: Int,
        val entries: List<HonorRankEntry>,
    )

    /** 合服去重的结果：只保留代表区服的数据，附带分组信息。 */
    private class DedupeResult(
        val entries: List<HonorRankEntry>,
        val mergedGroups: List<MergedServerGroup>,
    )

    /**
     * 探测 4399 的最大区服号。
     *
     * 区服号是连续编号，所以先翻倍找到一个「不存在」的上界，再在区间里二分。
     * 同周期已有的探测结果会拿来当起点：新区服只会往上加，起点仍然有效。
     */
    private fun probeMaxServer4399(env: AppEnv, kind: HonorRankKind, period: String): Int {
        fun urlOf(server: Int) = "${HonorPlatform.Hl4399.baseUrl}$server/${kind.xmlFileName}"
        fun exists(server: Int) = serverExists(urlOf(server))

        if (!exists(1)) throw IOException("4399 区服 1 没有返回数据，请稍后重试")
        var low = 1
        // 没有同周期记录时按 0 处理；0 不满足 > low，直接跳过这条捷径。
        val cachedMax = HonorRankCache.readMeta(env)?.takeIf { it.periodKey == period }?.maxServer4399 ?: 0
        if (cachedMax > low) {
            if (exists(cachedMax)) {
                low = cachedMax
            } else {
                // 缓存值反而失效了（换榜后区服回退等极少数情况）：在 1..cachedMax 里二分。
                var high = cachedMax
                while (high - low > 1) {
                    val mid = low + (high - low) / 2
                    if (exists(mid)) low = mid else high = mid
                }
                return low
            }
        }
        var high = low
        while (high < MaxServerCeiling) {
            val next = (high * 2).coerceAtMost(MaxServerCeiling)
            if (exists(next)) {
                low = next
                high = next
            } else {
                high = next
                break
            }
        }
        while (high - low > 1) {
            val mid = low + (high - low) / 2
            if (exists(mid)) low = mid else high = mid
        }
        return low
    }

    /** HEAD 判断某个区服这一榜是否存在；个别 CDN 不支持 HEAD 时退回 GET。 */
    private fun serverExists(url: String): Boolean {
        val connection = openHttp(url)
        try {
            connection.connectTimeout = ProbeTimeoutMs
            connection.readTimeout = ProbeTimeoutMs
            connection.requestMethod = "HEAD"
            connection.setRequestProperty("User-Agent", UserAgent)
            return when (val code = connection.responseCode) {
                in 200..299 -> true
                404, 410 -> false
                405, 501 -> serverExistsByGet(url)
                else -> throw IOException("探测区服范围失败：HTTP $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun serverExistsByGet(url: String): Boolean {
        val connection = openHttp(url)
        try {
            connection.connectTimeout = ProbeTimeoutMs
            connection.readTimeout = ProbeTimeoutMs
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", UserAgent)
            return when (val code = connection.responseCode) {
                in 200..299 -> true
                404, 410 -> false
                else -> throw IOException("探测区服范围失败：HTTP $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    /** 抓一个区服；网络错误再试一次，404（该服没有这一榜）直接放弃。 */
    private fun fetchServerWithRetry(
        kind: HonorRankKind,
        platform: HonorPlatform,
        server: Int,
    ): List<HonorRankEntry> {
        val url = "${platform.baseUrl}$server/${kind.xmlFileName}"
        var lastError: Exception? = null
        repeat(2) {
            try {
                return parseEntries(kind, platform, server, fetchText(url))
            } catch (e: ServerFileMissingException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IOException("区服 $server 加载失败")
    }

    private fun fetchText(url: String): String {
        val connection = openHttp(url)
        try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/xml, text/xml, */*")
            connection.setRequestProperty("User-Agent", UserAgent)
            val code = connection.responseCode
            if (code == 404 || code == 410) throw ServerFileMissingException(url)
            if (code !in 200..299) throw IOException("HTTP $code")
            // XML 声明是 utf-8；Kotlin 的 bufferedReader 默认按 UTF-8 解码。
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * 解析一个区服的榜单 XML。
     *
     * 普通榜的 `item` 直接挂在根节点下；公会榜的 `item` 分别在 `<point>` / `<score>` 块里。
     * 名字字段也不一样：普通榜取 `role_name`（附注是所属公会），公会榜取 `name`
     * （附注是会长 `role_name`）。
     */
    private fun parseEntries(
        kind: HonorRankKind,
        platform: HonorPlatform,
        server: Int,
        xml: String,
    ): List<HonorRankEntry> {
        val document = XmlDom.parse(xml) ?: return emptyList()
        val block = kind.blockTag?.let { tag -> document.getElementsByTagName(tag).item(0) as? Element }
        val items = blockItems(document, block)
        val result = ArrayList<HonorRankEntry>(items.length)
        for (index in 0 until items.length) {
            val item = items.item(index) as? Element ?: continue
            val name = if (kind.isConsortia) {
                item.getAttribute("name")
            } else {
                item.getAttribute("role_name")
            }.trim()
            // 名字是全榜唯一的展示主体，空名字的条目没有意义。
            if (name.isEmpty()) continue
            val unionName = if (kind.isConsortia) {
                item.getAttribute("role_name")
            } else {
                item.getAttribute("union_name")
            }.trim()
            result += HonorRankEntry(
                platform = platform,
                server = server,
                serverRank = item.getAttribute(kind.rankAttr).toIntOrNull() ?: (index + 1),
                rank = 0,
                value = item.getAttribute(kind.valueAttr).toLongOrNull() ?: 0L,
                name = name,
                unionName = unionName,
                guildLevel = if (kind.isConsortia) {
                    item.getAttribute("level").toIntOrNull() ?: 0
                } else {
                    0
                },
            )
        }
        return result
    }

    private fun blockItems(document: Document, block: Element?): NodeList =
        if (block != null) block.getElementsByTagName("item") else document.getElementsByTagName("item")

    private suspend fun reportProgress(onProgress: (Progress) -> Unit, progress: Progress) {
        withContext(Dispatchers.Main) { onProgress(progress) }
    }

    /** 该区服没有这一份榜单文件（通常是新服数据还没生成）。 */
    private class ServerFileMissingException(url: String) : IOException("文件不存在：$url")
}
