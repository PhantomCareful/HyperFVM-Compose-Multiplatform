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
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicInteger

/**
 * 荣誉殿堂的数据层：把五个平台所有区服的榜单 XML 拉下来，合并成一个总榜。
 * 图鉴榜（[HonorRankKind.Handbook]）是例外：4399 只给一份全服汇总文件，直接抓取即可。
 *
 * 数据量最大的是 4399：区服号持续增长（2026 年末已经到 835 服），单榜约 45 KB，
 * 八百多个区服全量约 40 MB；按合服表折叠后只剩几十份。因此：
 * - 4399 的区服上限不等同于固定值：缓存里没有时用「翻倍找上界 + 二分」探测，
 *   探测结果记在 meta 里，下一次抓取直接拿它当起点；
 * - 拉取走 24 路并发，界面显示已完成的区服数；
 * - 合服的区服（如 4399 的 2~6 服）数据互通，按人工维护的合服表（[HonorMergedServers]）
 *   每组只抓代表区服，否则总榜里同一个人会重复上榜；
 * - 合并结果连同文件一起落盘（[HonorRankCache]），刷新与否按换榜时间判定。
 *
 * 刷新时机是时间驱动的：榜单每天 08:00 换榜（[HonorRankRefreshHour]），上次成功刷新
 * 落在最近一个 08:00 之后就认为本期数据已在手，进页零请求；过了 08:00 或手动点刷新才
 * 全量重抓。08:00 之前仍算前一天那一期——用「最近一个 08:00」而不是「今天 08:00」，
 * 否则零点到八点之间「本期」永远是个未来时间点，每次进页都会重抓。
 * 不发 HEAD 探测文件版本——12 次串行请求换不来比日历更准的判断，
 * 一次抖动还会把整轮判成「已变化」，触发几十秒的误判重抓。
 *
 * 任何一个抓取目标失败（网络抖动或该服没有这一榜）都只是跳过并计数，
 * 只有全部目标都失败时才把整次加载判为失败。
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

    /** 加载进度：先探测 4399 区服范围，再逐个拉取抓取目标。 */
    data class Progress(
        /** true 表示正在探测 4399 的区服上限。 */
        val probing: Boolean,
        val finished: Int = 0,
        val total: Int = 0,
    )

    /** 六个榜单的刷新进度：正在处理第 [index] 个（0 起）[kind]，共 [total] 个。 */
    data class BatchProgress(
        val index: Int,
        val total: Int,
        val kind: HonorRankKind,
        /** 该榜内部的抓取进度；探测阶段为 null。 */
        val progress: Progress? = null,
    )

    /** 一次批量刷新的结果。 */
    data class RefreshResult(
        /** 最近一次有榜单抓取成功的时间（epoch 秒）；0 表示从未成功过。 */
        val updatedAtEpochSecond: Long,
        /** 这次真的重新抓取了的榜单。 */
        val updatedKinds: List<HonorRankKind>,
        /** 这次没有拿到数据的榜单（有旧数据的会继续沿用）。 */
        val failedKinds: List<HonorRankKind>,
    )

    private val memoryLock = Any()

    /**
     * 本次进程里已经加载好的榜单。
     *
     * 六个榜单都在主界面启动时后台预取，常驻内存才能让进入榜单页时立刻有结果；
     * 单榜约几 MB，六份合计十几 MB，比每次进页读盘（一两百毫秒）划算。
     */
    private val memoryBoards = HashMap<HonorRankKind, HonorRankBoard>()

    /** 每个榜单一把锁：同一榜同时只允许一个加载 / 抓取，不同榜互不阻塞。 */
    private val kindLocks: Map<HonorRankKind, Mutex> =
        HonorRankKind.entries.associateWith { Mutex() }

    /** 内存里已加载的榜单；没有返回 null。 */
    fun cachedBoard(kind: HonorRankKind): HonorRankBoard? = synchronized(memoryLock) { memoryBoards[kind] }

    /** 4399 上一轮探测到的区服上限，给筛选弹层显示范围提示。 */
    fun knownMaxServer4399(env: AppEnv): Int? = HonorRankCache.readMeta(env)?.maxServer4399

    /** 最近一次有榜单抓取成功的时间（epoch 秒）；0 表示从未成功过。 */
    fun lastUpdatedAt(env: AppEnv): Long = HonorRankCache.readMeta(env)?.updatedAtEpochSecond ?: 0L

    /** 内存或磁盘上的榜单：后台预取过就直接命中内存，跨进程后首次进入读盘。 */
    private fun cachedOnDisk(env: AppEnv, kind: HonorRankKind): HonorRankBoard? {
        synchronized(memoryLock) { memoryBoards[kind] }?.let { return it }
        return HonorRankCache.read(env, kind)?.also { synchronized(memoryLock) { memoryBoards[kind] = it } }
    }

    /**
     * 取一个榜单的完整数据，不主动联网刷新（刷新由后台协调器 [HonorRankRefresher] 统一完成）。
     *
     * 内存或磁盘里有就直接返回；没有才在 [kindLocks] 里等该榜的抓取（首装 / 后台刷新中）。
     * [force] 为 true 时跳过两级缓存，重新探测并抓取（失败页的重试）。
     * 抓取失败抛 [IOException]，调用方保留已有的旧数据并提示。
     */
    suspend fun load(
        env: AppEnv,
        kind: HonorRankKind,
        force: Boolean = false,
        onProgress: (Progress) -> Unit,
    ): HonorRankBoard = withContext(Dispatchers.IO) {
        if (!force) cachedOnDisk(env, kind)?.let { return@withContext it }
        kindLocks.getValue(kind).withLock {
            if (!force) cachedOnDisk(env, kind)?.let { return@withLock it }
            fetchBoard(env, kind, currentHonorRankPeriod()) { progress ->
                reportProgress(onProgress, progress)
            }
        }
    }

    /**
     * 一次性刷新六个榜单：本期（最近一个 08:00 后）还没成功刷过，或有榜没有缓存时才联网，
     * 否则直接返回，一个请求都不发。
     *
     * 主界面启动（打开 App 进入仪表盘）就自动调用一次，回到前台 / 回到主界面以及仪表盘
     * 下拉刷新时再核对：等用户点进单个榜单时数据已经在手里，页面不用再等几十个区服。
     * 按榜顺序处理（单榜内部已有 24 路并发），不同榜各持一把锁，用户点进已经抓完的榜可以立即拿到结果。
     * [force] 为 true 时无视时间判定全量重抓（手动刷新按钮）。
     * 单个榜失败不会中断其它榜：有旧数据的继续用旧数据，没抓到的记进 [RefreshResult.failedKinds]。
     */
    suspend fun refreshAll(
        env: AppEnv,
        force: Boolean = false,
        onProgress: (BatchProgress) -> Unit,
    ): RefreshResult = withContext(Dispatchers.IO) {
        val kinds = HonorRankKind.entries
        val updated = mutableListOf<HonorRankKind>()
        val failed = mutableListOf<HonorRankKind>()
        // 先把磁盘里的旧榜单全部装回内存：刷新期间点进任意榜单都能先看到上次的结果，
        // 不会因为还没轮到这个榜而卡在加载圈上。
        kinds.forEach { cachedOnDisk(env, it) }
        // 时间驱动：本期刷过就不再联网，只补上还缺缓存的榜（抓失败的下次核对或进三级页会补）。
        val refreshedThisPeriod = isFreshThisPeriod(env)
        val targets = if (force) kinds else kinds.filter { !refreshedThisPeriod || cachedOnDisk(env, it) == null }
        if (targets.isEmpty()) {
            return@withContext RefreshResult(
                updatedAtEpochSecond = lastUpdatedAt(env),
                updatedKinds = emptyList(),
                failedKinds = emptyList(),
            )
        }
        targets.forEachIndexed { index, kind ->
            reportBatch(onProgress, BatchProgress(index = index, total = targets.size, kind = kind))
            try {
                // 和单榜加载共用一把锁：用户点进正在刷新的榜时不会重复抓一份。
                kindLocks.getValue(kind).withLock {
                    val current = cachedOnDisk(env, kind)
                    // 等锁期间可能已被单榜加载抓过（进页刷新与三级页重试会撞车）。
                    if (!force && current != null && refreshedThisPeriod) return@withLock
                    fetchBoard(env, kind, currentHonorRankPeriod()) { progress ->
                        reportBatch(
                            onProgress,
                            BatchProgress(index = index, total = targets.size, kind = kind, progress = progress),
                        )
                    }
                    updated += kind
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 保留旧数据；下次核对或进入三级页再试。
                failed += kind
            }
        }
        RefreshResult(
            updatedAtEpochSecond = lastUpdatedAt(env),
            updatedKinds = updated,
            failedKinds = failed,
        )
    }

    /**
     * 上次成功刷新是否已落在本期之内：本期从最近一个 08:00 开始（08:00 之前仍算前一天
     * 那一期），是则本期数据已经在手，进页不必联网。
     * 只读 meta 小文件，主线程可直接调（二级页用它决定首帧状态）。
     */
    fun isFreshThisPeriod(env: AppEnv): Boolean = lastUpdatedAt(env) >= currentPeriodEpoch()

    /** 本期换榜时间点（epoch 秒，本地时区）：今天的 08:00；08:00 之前仍算前一天那一期，取昨天 08:00。 */
    private fun currentPeriodEpoch(): Long {
        val now = LocalDateTime.now()
        val date = if (now.hour < HonorRankRefreshHour) now.toLocalDate().minusDays(1) else now.toLocalDate()
        return date.atTime(HonorRankRefreshHour, 0).atZone(ZoneId.systemDefault()).toEpochSecond()
    }

    /** 真正联网的那一段：探测上限 → 按合服表折叠抓取 → 合并排序 → 落盘。 */
    private suspend fun fetchBoard(
        env: AppEnv,
        kind: HonorRankKind,
        period: String,
        onProgress: suspend (Progress) -> Unit,
    ): HonorRankBoard {
        // 图鉴榜这类单文件榜没有平台与区服维度：不探测、不读合服表，直接抓一份。
        kind.directUrl?.let { return fetchGlobalBoard(env, kind, period, it, onProgress) }
        reportProgress(onProgress, Progress(probing = true))
        val maxServer4399 = probeMaxServer4399(env, kind)
        // 上限探测结果先落盘（筛选弹层在数据加载前也要显示范围）；刷新时间沿用旧值，抓取成功才推进。
        HonorRankCache.writeMeta(
            env,
            HonorRankCache.Meta(
                periodKey = period,
                maxServer4399 = maxServer4399,
                updatedAtEpochSecond = lastUpdatedAt(env),
            ),
        )

        // 合服表：同组的区服数据互通，只抓代表区服，其余成员直接沿用这一份。
        val mergedGroups = HonorMergedServers.load(env)
        val targets = buildTargets(maxServer4399, mergedGroups)
        reportProgress(onProgress, Progress(probing = false, finished = 0, total = targets.size))

        val semaphore = Semaphore(Concurrency)
        val finished = AtomicInteger(0)
        val results = coroutineScope {
            targets.map { target ->
                async {
                    semaphore.withPermit {
                        val entries = try {
                            fetchServerWithRetry(kind, target.platform, target.server)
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
                        val mergedServers = target.mergedServers
                        when {
                            entries == null -> null
                            // 合服组抓的是代表区服，补上整组成员供标签与区服筛选用。
                            mergedServers == null -> entries
                            else -> entries.map { it.copy(mergedServers = mergedServers) }
                        }
                    }
                }
            }.awaitAll()
        }

        val failedServers = results.count { it == null }
        val entries = results.filterNotNull().flatten()
        if (entries.isEmpty()) throw IOException("所有区服都没有返回数据，请检查网络后重试")

        // 总榜按数值降序；同值时按平台、区服、原排名稳定排列，两次加载的顺序不会抖。
        val sorted = entries.sortedWith(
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
            mergedServerGroups = mergedGroups,
        )
        HonorRankCache.write(env, board)
        // 数据落盘成功后才推进「更新于」：失败的那次不能让用户以为拿到的是新数据。
        HonorRankCache.writeMeta(
            env,
            HonorRankCache.Meta(
                periodKey = period,
                maxServer4399 = maxServer4399,
                updatedAtEpochSecond = System.currentTimeMillis() / 1000L,
            ),
        )
        synchronized(memoryLock) { memoryBoards[kind] = board }
        return board
    }

    /**
     * 图鉴榜这类「全服单文件」榜：一份 XML 里混着各平台各区的玩家，
     * 自带 `plat` / `serverID` 属性；按它们归好平台与区服后按收集点降序重排名次。
     *
     * 合服组的成员在榜单里可能报的是组内任意一个号码：统一折算到代表区服，
     * 并把整组存进 [HonorRankBoard.mergedServerGroups]，标签与缓存都能还原整组范围。
     */
    private suspend fun fetchGlobalBoard(
        env: AppEnv,
        kind: HonorRankKind,
        period: String,
        url: String,
        onProgress: suspend (Progress) -> Unit,
    ): HonorRankBoard {
        reportProgress(onProgress, Progress(probing = false, finished = 0, total = 1))
        val parsed = try {
            parseEntries(kind, fetchTextWithRetry(url)) { item ->
                val platform = handbookPlatform(item.getAttribute("plat")) ?: return@parseEntries null
                val server = item.getAttribute("serverID").toIntOrNull()?.takeIf { it > 0 }
                    ?: return@parseEntries null
                platform to server
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IOException("榜单加载失败，请稍后重试", e)
        }
        if (parsed.isEmpty()) throw IOException("榜单没有返回数据，请稍后重试")

        // 同组区服的数据互通：标签上统一显示整组范围，与其它榜的筛选口径一致。
        val mergedGroups = HonorMergedServers.load(env)
        val entries = parsed.map { entry ->
            val group = mergedGroups.firstOrNull {
                it.platform == entry.platform && entry.server in it.servers
            }
            if (group != null) entry.copy(server = group.servers.first(), mergedServers = group.servers) else entry
        }
        val sorted = entries.sortedWith(
            compareByDescending<HonorRankEntry> { it.value }
                .thenBy { it.platform.ordinal }
                .thenBy { it.server }
                .thenBy { it.serverRank },
        )
        // 区服上限探测与本榜无关：沿用 meta 里的旧值，筛选弹层在其它榜上仍要显示。
        val maxServer4399 = HonorRankCache.readMeta(env)?.maxServer4399 ?: 0
        val board = HonorRankBoard(
            kind = kind,
            periodKey = period,
            maxServer4399 = maxServer4399,
            failedServers = 0,
            entries = sorted.mapIndexed { index, entry -> entry.copy(rank = index + 1) },
            mergedServerGroups = mergedGroups,
        )
        HonorRankCache.write(env, board)
        HonorRankCache.writeMeta(
            env,
            HonorRankCache.Meta(
                periodKey = period,
                maxServer4399 = maxServer4399,
                updatedAtEpochSecond = System.currentTimeMillis() / 1000L,
            ),
        )
        synchronized(memoryLock) { memoryBoards[kind] = board }
        reportProgress(onProgress, Progress(probing = false, finished = 1, total = 1))
        return board
    }

    /**
     * 图鉴榜的 `plat` 属性 → 平台。
     *
     * 取值来自游戏 TDRankUI 的 `getPlat`（`a_2439.as`）：3 = 4399、4 = QQ空间、
     * 5 = 3366、6 = 7K7K、11 = QQ游戏大厅；其余（如默认的 joyyou）本应用没有
     * 对应数据源，返回 null，该条目跳过。
     */
    private fun handbookPlatform(plat: String): HonorPlatform? = when (plat.trim()) {
        "3" -> HonorPlatform.Hl4399
        "4" -> HonorPlatform.QQZone
        "5" -> HonorPlatform.T3366
        "6" -> HonorPlatform.K7K7
        "11" -> HonorPlatform.QQGame
        else -> null
    }

    /**
     * 抓取目标：合服组只取代表区服（组里最小的号码），成员之间数据互通，抓一份就够；
     * 其余区服各抓一份。
     *
     * 代表区服超过平台上限的组整组跳过；组内号码都比代表大，本来也不会抓。
     */
    private fun buildTargets(maxServer4399: Int, groups: List<MergedServerGroup>): List<FetchTarget> {
        val targets = ArrayList<FetchTarget>()
        HonorPlatform.entries.forEach { platform ->
            val max = platform.fixedMaxServer ?: maxServer4399
            val merged = HashSet<Int>()
            groups.filter { it.platform == platform && it.servers.first() <= max }.forEach { group ->
                merged += group.servers
                targets += FetchTarget(platform = platform, server = group.servers.first(), mergedServers = group.servers)
            }
            for (server in 1..max) {
                if (server !in merged) targets += FetchTarget(platform = platform, server = server, mergedServers = null)
            }
        }
        return targets
    }

    /** 一个抓取目标：独立区服，或一个合服组的代表区服。 */
    private class FetchTarget(
        val platform: HonorPlatform,
        val server: Int,
        /** 合服组的全部成员（含代表区服自己）；独立区服为 null。 */
        val mergedServers: List<Int>?,
    )

    /**
     * 探测 4399 的最大区服号。
     *
     * 区服号是连续编号，所以先翻倍找到一个「不存在」的上界，再在区间里二分。
     * 上一轮探测到的上限拿来当起点：新区服只会往上加，起点仍然有效。
     */
    private fun probeMaxServer4399(env: AppEnv, kind: HonorRankKind): Int {
        fun urlOf(server: Int) = "${HonorPlatform.Hl4399.baseUrl}$server/${kind.xmlFileName}"
        fun exists(server: Int) = serverExists(urlOf(server))

        if (!exists(1)) throw IOException("4399 区服 1 没有返回数据，请稍后重试")
        var low = 1
        // 没有探测记录时按 0 处理；0 不满足 > low，直接跳过这条捷径。
        val cachedMax = HonorRankCache.readMeta(env)?.maxServer4399 ?: 0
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
        return parseEntries(kind, fetchTextWithRetry(url)) { platform to server }
    }

    /** 抓一份榜单文件；网络错误再试一次，404（文件不存在）直接放弃。 */
    private fun fetchTextWithRetry(url: String): String {
        var lastError: Exception? = null
        repeat(2) {
            try {
                return fetchText(url)
            } catch (e: ServerFileMissingException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IOException("榜单加载失败")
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
     * 解析一份榜单 XML。
     *
     * 普通榜的 `item` 直接挂在根节点下；公会榜的 `item` 分别在 `<point>` / `<score>` 块里。
     * 名字字段也不一样：普通榜取 `role_name`（附注是所属公会），公会榜取 `name`
     * （附注是会长 `role_name`）。
     *
     * 条目归属哪个平台与区服由 [locate] 决定：区服榜整个文件都属于同一个（平台, 区服），
     * 图鉴榜则逐条读 `plat` / `serverID`；返回 null 的条目直接跳过。
     */
    private fun parseEntries(
        kind: HonorRankKind,
        xml: String,
        locate: (Element) -> Pair<HonorPlatform, Int>?,
    ): List<HonorRankEntry> {
        val document = XmlDom.parse(xml) ?: return emptyList()
        val block = kind.blockTag?.let { tag -> document.getElementsByTagName(tag).item(0) as? Element }
        val items = blockItems(document, block)
        val result = ArrayList<HonorRankEntry>(items.length)
        for (index in 0 until items.length) {
            val item = items.item(index) as? Element ?: continue
            val (platform, server) = locate(item) ?: continue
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

    private suspend fun reportProgress(onProgress: suspend (Progress) -> Unit, progress: Progress) {
        withContext(Dispatchers.Main) { onProgress(progress) }
    }

    private suspend fun reportBatch(onProgress: (BatchProgress) -> Unit, progress: BatchProgress) {
        withContext(Dispatchers.Main) { onProgress(progress) }
    }

    /** 该区服没有这一份榜单文件（通常是新服数据还没生成）。 */
    private class ServerFileMissingException(url: String) : IOException("文件不存在：$url")
}
