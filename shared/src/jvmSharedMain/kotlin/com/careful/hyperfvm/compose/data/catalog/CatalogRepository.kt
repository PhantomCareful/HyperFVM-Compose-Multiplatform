package com.careful.hyperfvm.compose.data.catalog

import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** 合集页的加载状态。 */
sealed interface CatalogLoadState {

    /**
     * 首次加载中。[total] 为 0 表示还在下载、解析条目文件（进度未知）；
     * 大于 0 时表示正在下载预览图，[done]/[total] 用于环形进度。
     */
    data class Loading(val done: Int = 0, val total: Int = 0) : CatalogLoadState

    /** 资源就位，可以展示瀑布流。 */
    data class Ready(val items: List<CatalogItem>) : CatalogLoadState

    /** 加载失败（多为断网）：界面给错误与重试入口，不闪退。 */
    data class Error(val message: String) : CatalogLoadState
}

/** 一次「更新」的结果：完成时带上男女条目各新增了多少。 */
sealed interface CatalogUpdateResult {
    data class Done(val maleAdded: Int, val femaleAdded: Int) : CatalogUpdateResult
    data class Failed(val message: String) : CatalogUpdateResult
}

/**
 * 套装 / 翅膀 / 成就徽章 / 项链戒指合集的本地数据仓储。
 *
 * 条目数据来自官方配置文件 card_desc 与 market_item，只读游戏配置包 `config.data`
 * （见 [GameConfigSource]，App 数据包已不再携带这两份 XML）；
 * 预览图按道具 id 从道具 CDN 下载；条目与图片都缓存到 `filesDir/catalog`，
 * 之后进页面直接读本地。配置包更新后条目缓存的来源标记对不上，下一次进页面自动重建。
 *
 * 状态按 [CatalogKind] 分开存：四套合集共用同一份条目文件，但图片与就位判断各自独立，
 * 第一次进哪个页面就先下哪个页面的资源。
 *
 * 断网、超时、HTTP 错误、解析异常全部收敛成 [CatalogLoadState.Error] 或
 * [CatalogUpdateResult.Failed]，界面不会因为网络问题闪退。
 */
object CatalogRepository {

    private const val ImageUrlBase = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/images"

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    /** 条目来源：官方道具表与续费表，两个文件总是一起更新。 */
    private const val CardDescFileName = "card_desc.xml"
    private const val MarketItemFileName = "market_item.xml"

    /** 图片下载并发：8 路能把一般带宽跑满，也不会让几百张小图同时抢 IO。 */
    private const val ImageConcurrency = 8

    /** 图片下载共用的调度器：合集整批下载与单张按需下载都受同一个并发上限约束。 */
    private val ImageDispatcher = Dispatchers.IO.limitedParallelism(ImageConcurrency)

    /** 单张按需下载的去重表：同一张图只下一次（概率公示页可能多处引用同一张图）。 */
    private val pendingImageJobs = ConcurrentHashMap<String, Deferred<Unit>>()

    /** 卡面取图的任务键前缀：与合集取图分开去重（套装 14d 两档落盘路径不同，不能共用一个任务）。 */
    private const val CardImageJobPrefix = "card:"

    private val imageScope = CoroutineScope(SupervisorJob() + ImageDispatcher)

    /** 续费档的固定展示顺序。 */
    private val RenewalOrder = listOf("7天", "30天", "永久")

    /** market_item 的 i_expiry_date → 展示名；只收录用户要的三档。 */
    private val DurationLabels = mapOf("604800" to "7天", "2592000" to "30天", "-1" to "永久")

    /** market_item 的 i_comm_currency_type → 货币名。 */
    private val CurrencyLabels = mapOf("1" to "点券", "3" to "功勋")

    /** 源数据里重名、需要按 id 升序编 1/2/3 后缀的款式。 */
    private val VariantNames = setOf("魔影圣衣", "天神之影")

    /** 已知坏条目：图片 404 / 重复变体，目录里剔除。 */
    private val KnownBrokenIds = setOf("0x14d03f10", "0x14d03f20")

    /**
     * 项链戒指合集的类目展示顺序：饰品 → 戒指 → 周年纪念指环 → 特殊纪念品。
     * 源数据里戒指的 id 段不按等级递增（3 级在 1 级前面），只按 id 排会乱序。
     */
    private val NecklaceRingCategoryRanks = listOf(
        "饰品",
        "戒指",
        "纪念指环",
        "老玩家纪念",
        "美食节纪念",
        "15周年活动",
        "16周年活动",
    )

    /**
     * 条目缓存的 JSON 结构版本：字段有增减、或解析规则变化时加一，
     * 读到版本不符的旧缓存重新解析重建（如 sex=通用的漏标男款修复）。
     */
    private const val CatalogCacheVersion = 2

    /**
     * 取图策略版本：合集 / 试衣间缩略图里 0x14 道具统一先取 0x24 高清；套装（14d）的合集卡面
     * 是 142:184 竖图，0x24 档是更糊的 70×70 方图，退回 0x14 低清（翅膀 14b 的 0x24 是与
     * 小百科一致的 70×70 方图，照常走高清）。道具卡面另算（见 [prefersHighResInCard]），
     * 卡面图按需补下，不影响合集就绪标记。
     *
     * 拼进就绪标记：已装好的合集带着旧标记算「就绪」，策略版本一变标记对不上，
     * 下次启动会重新走一遍补图，把还没有的图补下来。
     */
    private const val ImagePolicyVersion = 4

    /** 条目解析的进度分段：道具表 0 → [MarketParseStart]，续费表到 [BuildStart]，逐个合成合集到 1。 */
    private const val MarketParseStart = 0.5f
    private const val BuildStart = 0.86f

    /** 进度更新间隔：每扫过这么多条推一次，不逐条写状态。 */
    private const val ParseProgressInterval = 500

    /** 重建台账里的任务 key 前缀：单个合集加载或更新时一个任务（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskPrefix = "catalog:"

    /** 四个合集一起首次准备时共用一次解析，台账里只登记一条汇总任务。 */
    private const val IndexBuildTaskAllKey = "catalog:all"

    /** 解析循环每隔多少条让出一次调度权，保证取消（换包 / 退出）能及时生效。 */
    private const val ParseYieldInterval = 1_000

    private val HpRegex = Regex("""\+\s*(\d+)""")
    private val ItemTagRegex = Regex("""<item\b[^>]*>""")
    private val AttrRegex = Regex("(\\w+)=\"([^\"]*)\"")
    private val MarketBlockRegex = Regex("""<item\b.*?</item>""", RegexOption.DOT_MATCHES_ALL)
    private val ElementTagRegex = Regex("""<element\b[^>]*>""")

    /** 每个合集的加载状态；进程内共享，页面重建不丢。 */
    private val states = ConcurrentHashMap<CatalogKind, MutableStateFlow<CatalogLoadState>>()

    /** 每个合集当前 Ready 的条目对应的来源标记：配置包换新后据此重建。 */
    private val stamps = ConcurrentHashMap<CatalogKind, String>()

    /** 每个合集的串行锁：进页面自动加载与手动更新不能同时跑。 */
    private val mutexes = ConcurrentHashMap<CatalogKind, Mutex>()

    /** 条目读取与解析的串行锁：四类合集共享一次解析，同一时刻只解析一份。 */
    private val fetchMutex = Mutex()

    fun state(kind: CatalogKind): StateFlow<CatalogLoadState> = flowOf(kind).asStateFlow()

    private fun flowOf(kind: CatalogKind): MutableStateFlow<CatalogLoadState> =
        states.computeIfAbsent(kind) { MutableStateFlow(CatalogLoadState.Loading()) }

    private fun mutexOf(kind: CatalogKind): Mutex =
        mutexes.computeIfAbsent(kind) { Mutex() }

    /**
     * 合集页 / 试衣间缩略图的预览图落盘路径。
     *
     * 0x14 开头的道具（武器宝石 / 徽章 / 饰品吊坠项链 / 翅膀 / 各种皮肤等）在 CDN 上几乎都有
     * 0x24 高清版，统一落 `…/images/hd/`；套装（14d）在合集里的卡面是 142:184 竖图，0x24 档是
     * 70×70 小尺寸方图，清晰度与比例都不如 0x14 原图，继续用 0x14 落 `…/images/`；
     * 其余道具没有高清档，也落 `…/images/`。道具卡图标走卡面策略，落盘路径见 [itemImageFile]。
     */
    fun imageFile(env: AppEnv, id: String): File =
        File(if (isCollectionHighResId(id)) highResImageDir(env) else imageDir(env), "$id.png")

    /**
     * 道具卡图标（[com.careful.hyperfvm.compose.component.image.ItemIcon] /
     * [com.careful.hyperfvm.compose.component.image.RemoteItemImage]）的落盘路径。
     *
     * 卡面优先 0x24 高清的道具（含套装 14d、翅膀 14b、试衣间饰品 142~147 与肤色 14800 等）
     * 与合集共用 `…/images/hd/`；卡面优先 0x14 原图的宝石（见 [prefersOriginalInCard]）落
     * `…/images/`，套装 14d 在合集里用的 0x14 也落 `…/images/`：与卡面落 `hd/` 的 0x24 分开放，
     * 同一个 id 的两档互不顶替。其它前缀没有高清档，落 `…/images/`。
     */
    fun itemImageFile(env: AppEnv, id: String): File =
        File(if (prefersHighResInCard(id)) highResImageDir(env) else imageDir(env), "$id.png")

    /**
     * 道具是否有 0x24 高清档：0x14 开头的道具才有一套 0x24 图（含套装 14d、翅膀 14b、
     * 试衣间饰品 142~147 与肤色 14800 等）；其它前缀（功能道具、卡牌等）没有。
     */
    private fun hasHighResVariant(id: String): Boolean {
        val key = id.lowercase()
        return key.startsWith("x14") && key.length > 3
    }

    /**
     * 道具卡面是否优先 0x24 高清：0x14 道具默认都走高清，宝石（[prefersOriginalInCard]）除外。
     *
     * 数据包里附带的 0x14 图分辨率偏低（武器 70×70、宝石与结晶仅 44×44，高清档多为 70×70）：
     * 卡面优先高清的道具即便包内有图也跳过包内图，改按图床高清取图；
     * 高清没到位时仍可拿包内图兜底。
     */
    fun prefersHighResInCard(id: String): Boolean {
        val key = id.lowercase()
        return hasHighResVariant(key) && !prefersOriginalInCard(key)
    }

    /**
     * 卡面是否优先取 0x14 原图（`/1/4/` 分支）而不是 0x24 高清档：宝石（`0x148…`，含海神宝石）。
     * 0x24 的宝石图外圈有一圈留白，放进小卡里显得偏小；卡面改先取 0x14，缺图（404）时再退 0x24。
     * 肤色 `0x14800…` 不是宝石，照常走 0x24。
     */
    private fun prefersOriginalInCard(id: String): Boolean {
        val key = id.lowercase()
        return key.startsWith("x148") && !key.startsWith("x14800")
    }

    /**
     * 合集 / 试衣间缩略图是否走 0x24 高清：套装（14d）例外——合集里的套装卡面是 142:184
     * 竖图，0x24 档是 70×70 小尺寸方图，继续取 0x14 原图。道具卡面另按 [prefersHighResInCard] 取。
     */
    private fun isCollectionHighResId(id: String): Boolean {
        val key = id.lowercase()
        return hasHighResVariant(key) && !key.startsWith("x14d")
    }

    private fun imageDir(env: AppEnv): File = File(env.filesDir, "catalog/images")

    /**
     * 0x24 高清图的独立缓存目录。
     *
     * 与普通图分开放：同一个 id 历史上可能按低清 0x14 落过盘，两者不互相顶替，
     * 高清请求才不会因为「文件已存在」被误判为已下载。
     */
    private fun highResImageDir(env: AppEnv): File = File(imageDir(env), "hd")

    /**
     * 合集页 / 试衣间缩略图按需确保一张图落盘（概率公示页的服装 / 翅膀奖品也走这里）。
     *
     * 本地已有就直接返回；下载失败不抛异常——界面按没有图标展示，不弹错误。
     * 0x14 开头的道具先取 0x24 高清版（套装除外），缺图时再回退 0x14；
     * 候选顺序由 [imageIdCandidates] 给出，逐个试到成功为止。
     */
    suspend fun ensureImage(env: AppEnv, id: String) = ensureImageFile(
        jobKey = id,
        target = imageFile(env, id),
        candidates = imageIdCandidates(id),
    )

    /**
     * 道具卡图标按需取图：落盘 / 回退逻辑与 [ensureImage] 相同，按卡面策略
     * （[prefersHighResInCard]）选源与目录，落盘路径见 [itemImageFile]：0x14 道具里
     * 套装 / 翅膀 / 试衣间饰品等先试 0x24 高清、缺图再退 0x14；宝石反过来先试 0x14、缺图再退 0x24。
     *
     * 与 [ensureImage] 用不同任务键去重：套装 14d 的卡面落 `hd/`、合集落 `…/images/`，
     * 两档落盘路径不同，不能共用一个下载任务。
     */
    suspend fun ensureItemImage(env: AppEnv, id: String) {
        val key = id.lowercase()
        ensureImageFile(
            jobKey = "$CardImageJobPrefix$key",
            target = itemImageFile(env, key),
            candidates = itemImageIdCandidates(key),
        )
    }

    /** 单张图按需下载的公共实现：本地已有直接返回，按候选顺序逐个试到成功为止。 */
    private suspend fun ensureImageFile(jobKey: String, target: File, candidates: List<String>) {
        if (target.exists()) return
        pendingImageJobs.computeIfAbsent(jobKey) { key ->
            imageScope.async {
                try {
                    for (candidate in candidates) {
                        if (target.exists()) break
                        runCatching { downloadToFile(imageUrl(candidate), target) }
                    }
                } finally {
                    pendingImageJobs.remove(key)
                }
            }
        }.await()
    }

    /**
     * 合集 / 试衣间缩略图的一张图候选 id：0x14 与 0x24 是同一批图的低清 / 高清两套资源。
     *
     * 0x14 开头的道具（武器宝石 / 徽章 / 饰品吊坠项链 / 翅膀 / 各种皮肤等）几乎都有 0x24 高清版，
     * 一律先试高清，缺图（404）时再退 0x14。套装（14d）的 0x24 反而更糊，直接取 0x14。
     * 其它前缀没有 0x24 对应资源，原样返回。道具卡面按 [itemImageIdCandidates] 取。
     */
    private fun imageIdCandidates(id: String): List<String> {
        if (!isCollectionHighResId(id)) return listOf(id)
        val highRes = "x24" + id.substring(3)
        return listOf(highRes, id)
    }

    /**
     * 道具卡面的候选 id：默认先试 0x24 高清、缺图（404）时再退 0x14；
     * 宝石（[prefersOriginalInCard]）反过来先试 0x14 原图、缺图再退 0x24。
     * 其它前缀没有 0x24 对应资源，原样返回。
     */
    private fun itemImageIdCandidates(id: String): List<String> {
        if (!hasHighResVariant(id)) return listOf(id)
        val highRes = "x24" + id.substring(3)
        return if (prefersHighResInCard(id)) listOf(highRes, id) else listOf(id, highRes)
    }

    /**
     * 按道具 id 查套装 / 翅膀的合集条目：积分商城、商城抢购这类售卖服饰的页面
     * 用它复用合集详情弹层（见 [outfitKindOf]）。
     *
     * 优先用内存里已就绪的合集；否则读磁盘缓存（来源标记对不上就不信任）。
     * 这里不触发合集加载：详情弹层不该顺带下载几百张预览图；查不到时调用方
     * 退回通用道具详情即可。
     */
    suspend fun cachedOutfitItem(env: AppEnv, id: String): CatalogItem? {
        val key = id.lowercase()
        val kind = outfitKindOf(key) ?: return null
        val ready = flowOf(kind).value
        val items = if (ready is CatalogLoadState.Ready) {
            ready.items
        } else {
            val stamp = sourceStamp(env) ?: return null
            withContext(Dispatchers.IO) { readCachedItems(env, kind, stamp) } ?: return null
        }
        return items.firstOrNull { it.id == key }
    }

    /**
     * 加载合集：本地缓存完备就直接就绪，否则下载条目与缺的预览图。
     *
     * 数据包装好后由 [DataPackRepository] 经 [ensureAll] 在后台调一次；页面进入时再调
     * 也是兜底：状态已是 Ready 且配置来源没变时直接返回，不会重复下载。
     * 只补缺的图片：上次下载到一半中断时，条目文件已经写盘，重进页面不用重新解析。
     * 条目写盘后就写就绪标记：个别预览图下载失败（404 / 断网）不挡就绪——
     * 否则每次启动都会重新准备合集；缺的图进合集页时会按缺再补。
     */
    suspend fun ensureLoaded(env: AppEnv, kind: CatalogKind) {
        val flow = flowOf(kind)
        // 先算来源标记：配置包没换时只是读一下内存里的包状态，不重解析条目。
        val stamp = sourceStamp(env)
        if (flow.value is CatalogLoadState.Ready && stamps[kind] == stamp) return
        mutexOf(kind).withLock {
            if (flow.value is CatalogLoadState.Ready && stamps[kind] == stamp) return
            try {
                val batch = prepareCatalogs(env, listOf(kind), stamp)
                val item = batch.prepared[kind]
                if (item != null) {
                    applyLoaded(env, kind, item)
                } else {
                    val e = batch.error ?: IllegalStateException("条目数据解析失败，请稍后重试")
                    flow.value = CatalogLoadState.Error(friendlyMessage(e))
                }
            } catch (e: CancellationException) {
                // 页面 / Activity 被销毁：保持当前状态，下次重入时重新补。
                throw e
            } catch (e: Exception) {
                flow.value = CatalogLoadState.Error(friendlyMessage(e))
            }
        }
    }

    /**
     * 数据包装好后调用：全部合集一起准备，在后台跑，不等它完成也照样就绪。
     *
     * 四类合集共用同一份 card_desc / market_item：这里只读一遍、在 [IndexParse] 上解析一遍，
     * 再从解析结果派生各自的条目。以前每类各扫两遍大 XML，首次启动光解析就要多花几倍时间。
     * 各集共用同一个图片下载调度器（并发上限仍是 [ImageConcurrency]），不会重复抢 IO。
     * 直接遍历 [CatalogKind]：以后新增合集不用再记得往这里补一行。
     */
    suspend fun ensureAll(env: AppEnv) {
        val stamp = sourceStamp(env)
        val targets = CatalogKind.entries.filter {
            !(flowOf(it).value is CatalogLoadState.Ready && stamps[it] == stamp)
        }
        if (targets.isEmpty()) return
        val batch = try {
            prepareCatalogs(env, targets, stamp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            targets.forEach { kind -> flowOf(kind).value = CatalogLoadState.Error(friendlyMessage(e)) }
            return
        }
        coroutineScope {
            targets.forEach { kind ->
                launch {
                    try {
                        val item = batch.prepared[kind]
                        if (item != null) {
                            finalizeLoaded(env, kind, item)
                        } else {
                            val e = batch.error ?: IllegalStateException("条目数据解析失败，请稍后重试")
                            flowOf(kind).value = CatalogLoadState.Error(friendlyMessage(e))
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        flowOf(kind).value = CatalogLoadState.Error(friendlyMessage(e))
                    }
                }
            }
        }
    }

    /**
     * 合集条目是否已备好（条目缓存 + 就绪标记）。
     *
     * 不再要求全部预览图都落盘：单张图失败不挡就绪，进合集页时按缺补图；
     * 否则一两张 404 会让每次启动都重新准备合集。
     * 数据包刚装上、或上次准备被中断时返回 false，[DataPackRepository] 据此在后台补一次；
     * 不必进合集页才现下载条目。
     * 标记里记的是准备时的配置来源（包时间）与缓存结构版本：
     * 包更新、或条目字段变动导致旧缓存作废后，标记跟着失效，下次启动一并重新准备。
     */
    fun isPrepared(env: AppEnv, kind: CatalogKind): Boolean {
        val ready = readyFile(env, kind)
        if (!cacheFile(env, kind).isFile || !ready.isFile) return false
        val stamp = runCatching { ready.readText().trim() }.getOrNull()
        return stamp == preparedStamp(env)
    }

    /** 新配置包准备后调用：条目与就绪标记一起作废，等下一次准备重建（图片按 id 复用）。 */
    fun invalidate(env: AppEnv) {
        CatalogKind.entries.forEach { kind ->
            cacheFile(env, kind).delete()
            readyFile(env, kind).delete()
        }
        stamps.clear()
    }

    private fun readyFile(env: AppEnv, kind: CatalogKind): File =
        File(env.filesDir, "catalog/${cacheName(kind)}.ready")

    /** 就绪标记的内容：配置来源 + 缓存结构版本 + 取图策略版本；包不可用时永远对不上。 */
    private fun preparedStamp(env: AppEnv): String {
        val cardDesc = GameConfigSource.peekStamp(env, CardDescFileName) ?: return "missing"
        val marketItem = GameConfigSource.peekStamp(env, MarketItemFileName) ?: return "missing"
        return "$cardDesc|$marketItem:$CatalogCacheVersion:$ImagePolicyVersion"
    }

    /** 写就绪标记；写失败只影响下次启动的快速判断，不影响本次展示。 */
    private fun markPrepared(env: AppEnv, kind: CatalogKind) {
        runCatching {
            val file = readyFile(env, kind)
            file.parentFile?.mkdirs()
            file.writeText(preparedStamp(env))
        }
    }

    /** 当前条目来源的标记：包里找不到配置文件时返回 null。 */
    private suspend fun sourceStamp(env: AppEnv): String? {
        val cardDesc = GameConfigSource.stamp(env, CardDescFileName) ?: return null
        val marketItem = GameConfigSource.stamp(env, MarketItemFileName) ?: return null
        return "$cardDesc|$marketItem"
    }

    /**
     * 拉取最新条目文件并与本地对比：新条目按性别计数上报，顺带补齐本地缺的图片。
     *
     * 手动点更新时先主动核对一次配置包（与仪表盘同一套 HEAD 探测），换包才下载；
     * 条目文件拉取 / 解析失败返回 [CatalogUpdateResult.Failed]；单张图片失败不阻断，
     * 对应卡片先显示占位，下次更新会再补。
     */
    suspend fun update(env: AppEnv, kind: CatalogKind): CatalogUpdateResult {
        val flow = flowOf(kind)
        return mutexOf(kind).withLock {
            withContext(Dispatchers.IO) {
                try {
                    // 手动点「更新」就主动核对一次配置包：换包才下载，没换用本地。
                    ConfigPackageRepository.refresh(env)
                    val fetched = fetchMutex.withLock {
                        parseShared(env, listOf(kind))[kind]
                            ?: error("条目数据解析失败，请稍后重试")
                    }

                    val oldIds = when (val current = flow.value) {
                        is CatalogLoadState.Ready -> current.items.map { it.id }.toSet()
                        else -> readCachedItems(env, kind)?.map { it.id }?.toSet() ?: emptySet()
                    }
                    val added = fetched.items.filter { it.id !in oldIds }

                    writeCachedItems(env, kind, fetched.items, fetched.stamp)
                    val missing = fetched.items.filter { !imageFile(env, it.id).exists() }
                    if (missing.isNotEmpty()) downloadImages(env, missing) {}
                    flow.value = CatalogLoadState.Ready(fetched.items)
                    stamps[kind] = fetched.stamp

                    CatalogUpdateResult.Done(
                        maleAdded = added.count { it.sex == CatalogSex.Male },
                        femaleAdded = added.count { it.sex == CatalogSex.Female },
                    )
                } catch (e: Exception) {
                    CatalogUpdateResult.Failed(friendlyMessage(e))
                }
            }
        }
    }

    // ==================== 条目文件 ====================

    /** 一次条目准备的结果：条目列表与它们对应的来源标记。 */
    private class PreparedKind(val items: List<CatalogItem>, val stamp: String)

    /** 一批合集准备完的结果：已备好的条目与解析失败原因（缓存命中的合集不受失败影响）。 */
    private class PreparedBatch(
        val prepared: Map<CatalogKind, PreparedKind>,
        val error: Exception? = null,
    )

    /**
     * 准备一批合集的条目：先按预期来源标记查缓存；没命中的再在解析锁内按最新标记复核，
     * 剩下的共享一次 [parseShared] 解析，解析完先把条目写盘。
     *
     * 解析与补图拆开：调用方拿到结果后各自补图并置就绪，首次进入时四类合集只解析一遍大 XML。
     */
    private suspend fun prepareCatalogs(
        env: AppEnv,
        kinds: List<CatalogKind>,
        expectedStamp: String?,
    ): PreparedBatch = withContext(Dispatchers.IO) {
        val result = HashMap<CatalogKind, PreparedKind>()
        val pending = ArrayList<CatalogKind>()
        for (kind in kinds) {
            val prepared = expectedStamp?.let { stamp ->
                readCachedItems(env, kind, stamp)?.let { PreparedKind(it, stamp) }
            }
            if (prepared != null) {
                result[kind] = prepared
            } else {
                pending += kind
            }
        }
        if (pending.isEmpty()) return@withContext PreparedBatch(result)

        var parseError: Exception? = null
        fetchMutex.withLock {
            // 等锁期间配置包可能已经换新：按最新来源复核一遍缓存，再决定要解析哪些。
            val stamp = sourceStamp(env)
            val missing = ArrayList<CatalogKind>()
            for (kind in pending) {
                val prepared = stamp?.let { current ->
                    readCachedItems(env, kind, current)?.let { PreparedKind(it, current) }
                }
                if (prepared != null) {
                    result[kind] = prepared
                } else {
                    missing += kind
                }
            }
            if (missing.isEmpty()) return@withLock
            for (kind in missing) {
                if (flowOf(kind).value !is CatalogLoadState.Ready) {
                    flowOf(kind).value = CatalogLoadState.Loading()
                }
            }
            try {
                val parsed = parseShared(env, missing)
                // 先把条目写盘再下图：中途被杀掉时下次只需补图，不用重读大文件。
                withContext(Dispatchers.IO) {
                    for ((kind, prepared) in parsed) {
                        writeCachedItems(env, kind, prepared.items, prepared.stamp)
                    }
                }
                result.putAll(parsed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                parseError = e
            }
        }
        PreparedBatch(result, parseError)
    }

    /** 把备好的条目落定到合集状态：锁住该合集、补缺图并置就绪。 */
    private suspend fun finalizeLoaded(env: AppEnv, kind: CatalogKind, prepared: PreparedKind) {
        mutexOf(kind).withLock { applyLoaded(env, kind, prepared) }
    }

    /** 调用方已持有该合集的锁：补缺的预览图后置就绪并写就绪标记。 */
    private suspend fun applyLoaded(env: AppEnv, kind: CatalogKind, prepared: PreparedKind) {
        val flow = flowOf(kind)
        if (flow.value is CatalogLoadState.Ready && stamps[kind] == prepared.stamp) return
        withContext(Dispatchers.IO) {
            val missing = prepared.items.filter { !imageFile(env, it.id).exists() }
            if (missing.isNotEmpty()) {
                downloadImages(env, missing) { done ->
                    flow.value = CatalogLoadState.Loading(done, missing.size)
                }
            }
            flow.value = CatalogLoadState.Ready(prepared.items)
            stamps[kind] = prepared.stamp
            markPrepared(env, kind)
        }
    }

    /**
     * 读 card_desc 与 market_item 并解析，产出这批合集各自的条目列表。
     *
     * 调用方必须已持有 [fetchMutex]：两份大表只读一遍、在 [IndexParse] 上解析一遍，
     * 再按 [kinds] 派生条目。徽章与项链戒指不采集续费档，不需要 market_item 正文，
     * 但仍校验它在包里存在；来源标记也照旧拼上 market_item，包更新时缓存一并失效。
     *
     * 解析两道大表是这个阶段最重的活：登记到重建台账，仪表盘顶部据此弹进度卡。
     * 被取消（Activity 重建 / 换包）时也必须在 finally 里注销，否则卡会一直挂在仪表盘上。
     */
    private suspend fun parseShared(env: AppEnv, kinds: List<CatalogKind>): Map<CatalogKind, PreparedKind> {
        val cardDesc = GameConfigSource.read(env, CardDescFileName)
            ?: error("没有找到 card_desc.xml，请检查网络后重试")
        val needMarket = kinds.any { it == CatalogKind.Clothing || it == CatalogKind.Wing }
        val marketItem = if (needMarket) {
            GameConfigSource.read(env, MarketItemFileName)
                ?: error("没有找到 market_item.xml，请检查网络后重试")
        } else {
            null
        }
        // 不采正文的合集也要校验 market_item 存在，并把它拼进来源标记，包更新时缓存一并失效。
        val marketStamp = marketItem?.stamp
            ?: GameConfigSource.stamp(env, MarketItemFileName)
            ?: error("没有找到 market_item.xml，请检查网络后重试")
        val stamp = "${cardDesc.stamp}|$marketStamp"
        // 一次解析多个合集时只登记一条汇总任务，权重按实际读入的正文总字符数算。
        val taskKey = if (kinds.size == 1) "$IndexBuildTaskPrefix${kinds[0].name}" else IndexBuildTaskAllKey
        val build = DataIndexBuilding.start(
            taskKey,
            DataIndexBuilding.weightOf(cardDesc.body.length + (marketItem?.body?.length ?: 0)),
        )
        try {
            return IndexParse.run {
                val cardEnd = if (marketItem != null) MarketParseStart else BuildStart
                val cardItems = parseCardItems(cardDesc.body) { build.progress(it * cardEnd) }
                build.progress(cardEnd)
                val marketItems = if (marketItem != null) {
                    parseMarketItems(marketItem.body) {
                        build.progress(MarketParseStart + it * (BuildStart - MarketParseStart))
                    }
                } else {
                    emptyMap()
                }
                build.progress(BuildStart)
                val prepared = LinkedHashMap<CatalogKind, PreparedKind>()
                // 派生条目要按 kind 逐份扫全表，每完成一份报一次进度，进度条才跟着动。
                for ((index, kind) in kinds.withIndex()) {
                    val items = buildCatalog(kind, cardItems, marketItems)
                    if (items.isEmpty()) error("条目数据解析失败，请稍后重试")
                    prepared[kind] = PreparedKind(items, stamp)
                    build.progress(BuildStart + (1f - BuildStart) * (index + 1) / kinds.size)
                }
                prepared
            }
        } finally {
            build.finish()
        }
    }

    /** card_desc 的道具表。id 先 trim 再小写：源数据里个别 id 带前导空格（如蟾宫仙子）。 */
    private suspend fun parseCardItems(
        xml: String,
        onProgress: (Float) -> Unit = {},
    ): Map<String, Map<String, String>> {
        val result = HashMap<String, Map<String, String>>()
        val length = xml.length.coerceAtLeast(1)
        var index = 0
        for (match in ItemTagRegex.findAll(xml)) {
            if (index % ParseYieldInterval == 0) yield()
            if (index++ % ParseProgressInterval == 0) {
                onProgress(match.range.last.toFloat() / length)
            }
            val attrs = parseAttrs(match.value)
            val id = attrs["id"]?.trim()?.lowercase() ?: continue
            result[id] = attrs
        }
        onProgress(1f)
        return result
    }

    /** market_item 的道具表：key 同 [parseCardItems]，value 是全部续费档位。 */
    private suspend fun parseMarketItems(
        xml: String,
        onProgress: (Float) -> Unit = {},
    ): Map<String, List<Map<String, String>>> {
        val result = HashMap<String, List<Map<String, String>>>()
        val length = xml.length.coerceAtLeast(1)
        var index = 0
        for (match in MarketBlockRegex.findAll(xml)) {
            if (index % ParseYieldInterval == 0) yield()
            if (index++ % ParseProgressInterval == 0) {
                onProgress(match.range.last.toFloat() / length)
            }
            val block = match.value
            val head = parseAttrs(block.substringBefore('>') + ">")
            val id = head["i_id"]?.trim()?.lowercase() ?: continue
            result[id] = ElementTagRegex.findAll(block)
                .map { parseAttrs(it.value) }
                .toList()
        }
        onProgress(1f)
        return result
    }

    private fun parseAttrs(tag: String): Map<String, String> =
        AttrRegex.findAll(tag).associate { it.groupValues[1] to it.groupValues[2] }

    /**
     * 把两张道具表合成条目列表。
     *
     * 套装 / 翅膀的筛选口径：男女款、排除功能道具、
     * 按 id 前缀区分合集；服装只要体力大于 20 的套装，翅膀全部收录。
     * 成就徽章按 type 字段筛，见 [buildBadgeItems]；项链戒指按 0x140 段筛，
     * 见 [buildNecklaceRingItems]。
     */
    private fun buildCatalog(
        kind: CatalogKind,
        cardItems: Map<String, Map<String, String>>,
        marketItems: Map<String, List<Map<String, String>>>,
    ): List<CatalogItem> = when (kind) {
        CatalogKind.Badge -> buildBadgeItems(cardItems).sortedBy { it.id }
        CatalogKind.NecklaceRing -> buildNecklaceRingItems(kind, cardItems)
        else -> buildOutfitItems(kind, cardItems, marketItems)
    }

    /**
     * 套装 / 翅膀：按 id 前缀区分，男女款都要，服装只要体力大于 20 的套装。
     *
     * sex 写成「通用」的是源数据漏标的男款（女款另有同名条目）：先记下来，
     * 扫完按名字对照——同名存在女款才收成男款，否则维持不收。
     * 全表 sex=通用 的三件（孟兰鬼衣、天师道袍、迁跃飞行器）都是这个情况；
     * 前两件在 0x146 段，不属于任何分性别合集，实际只有翅膀合集的迁跃飞行器用得上。
     */
    private fun buildOutfitItems(
        kind: CatalogKind,
        cardItems: Map<String, Map<String, String>>,
        marketItems: Map<String, List<Map<String, String>>>,
    ): List<CatalogItem> {
        val prefix = "0x${kind.idPrefix}"
        val items = mutableListOf<CatalogItem>()
        val universal = mutableListOf<Pair<String, Map<String, String>>>()
        for ((rawId, attrs) in cardItems) {
            val id = rawId.lowercase()
            if (!id.startsWith(prefix) || id in KnownBrokenIds) continue
            if (attrs["type"] == "功能道具") continue
            val sex = when (attrs["sex"]) {
                "男" -> CatalogSex.Male
                "女" -> CatalogSex.Female
                "通用" -> {
                    universal += id to attrs
                    continue
                }
                else -> continue
            }
            outfitItemOf(kind, id, attrs, marketItems, sex)?.let(items::add)
        }
        val femaleNames = items.filter { it.sex == CatalogSex.Female }.map { it.name }.toHashSet()
        for ((id, attrs) in universal) {
            if (attrs["name"].orEmpty() !in femaleNames) continue
            outfitItemOf(kind, id, attrs, marketItems, CatalogSex.Male)?.let(items::add)
        }
        items.sortBy { it.id }
        return applyVariantSuffix(items)
    }

    /** 一条套装 / 翅膀条目；[CatalogKind.Clothing] 只要体力大于 20 的套装。 */
    private fun outfitItemOf(
        kind: CatalogKind,
        id: String,
        attrs: Map<String, String>,
        marketItems: Map<String, List<Map<String, String>>>,
        sex: CatalogSex,
    ): CatalogItem? {
        val hp = HpRegex.find(attrs["hp"].orEmpty())?.groupValues?.get(1)?.toIntOrNull() ?: 0
        if (kind == CatalogKind.Clothing && hp <= 20) return null
        return CatalogItem(
            id = "x" + id.removePrefix("0x"),
            name = attrs["name"].orEmpty(),
            sex = sex,
            hp = hp,
            description = attrs["desc"]?.trim()?.takeIf { it.isNotEmpty() },
            renewals = buildRenewals(marketItems[id]),
        )
    }

    /**
     * 成就徽章：type 字段含「徽章」且不是爱情徽章。
     *
     * 不能用 id 前缀筛：成就徽章与爱情徽章都在 0x14c 段。爱情徽章是玩家自定义名字的
     * 结婚纪念道具（148 个），名称杂乱且高度重复，不进目录。
     *
     * 徽章图只在 0x24 高清档上架（44×44 小图标），id 直接写成 x24…，
     * 下载管线不用再走 x14 → x24 的候选回退。
     *
     * 徽章发到玩家手里都是永久有效，market_item 里的续费档只是占位，不采集。
     */
    private fun buildBadgeItems(
        cardItems: Map<String, Map<String, String>>,
    ): List<CatalogItem> {
        val items = mutableListOf<CatalogItem>()
        for ((rawId, attrs) in cardItems) {
            val id = rawId.lowercase()
            if (id in KnownBrokenIds) continue
            val type = attrs["type"].orEmpty()
            if (!type.contains("徽章") || type.contains("爱情徽章")) continue
            items += CatalogItem(
                id = "x24" + id.removePrefix("0x14"),
                name = attrs["name"].orEmpty(),
                sex = null,
                hp = 0,
                description = null,
                renewals = emptyList(),
                category = type.substringBefore('|').trim().takeIf { it.isNotEmpty() },
                level = type.substringAfter('|', "").trim().takeIf { it.isNotEmpty() },
                effects = parseBadgeEffects(attrs["desc"]),
            )
        }
        return items
    }

    /**
     * 项链戒指：0x140 段里 type 非空的道具——饰品、戒指、纪念指环与周年纪念品，
     * 共 35 件。段里另有 4 件 type 为空的旧款情侣对戒 / 钻戒（男女各一），已停用，
     * 不进合集。
     *
     * 这批图只有 0x24 高清档是齐的（0x14 档缺 1~4 级饰品与守护者之心），
     * 与徽章一样把 id 直接写成 x24…，下载管线不用走低清回退。
     *
     * desc 有两种：多数是「属性_编号_数值」竖线编码，按徽章同一套规则解析成加成；
     * 纪念指环则是「十四周年，事事如意」这类纯文本，原样放进 [CatalogItem.description]。
     * 与徽章一样都是永久有效，不采集续费档。
     *
     * 展示顺序按类目 → 等级 → id：[NecklaceRingCategoryRanks] 里没收录的类目排在末尾。
     */
    private fun buildNecklaceRingItems(
        kind: CatalogKind,
        cardItems: Map<String, Map<String, String>>,
    ): List<CatalogItem> {
        val prefix = "0x${kind.idPrefix}"
        val items = mutableListOf<CatalogItem>()
        for ((rawId, attrs) in cardItems) {
            val id = rawId.lowercase()
            if (!id.startsWith(prefix) || id in KnownBrokenIds) continue
            val type = attrs["type"].orEmpty()
            if (type.isBlank()) continue
            val rawDesc = attrs["desc"]?.trim().orEmpty()
            val effects = parseBadgeEffects(rawDesc)
            items += CatalogItem(
                id = "x24" + id.removePrefix("0x14"),
                name = attrs["name"].orEmpty(),
                sex = null,
                hp = 0,
                description = rawDesc.takeIf { effects.isEmpty() && it.isNotEmpty() },
                renewals = emptyList(),
                category = type.substringBefore('|').trim().takeIf { it.isNotEmpty() },
                level = type.substringAfter('|', "").trim().takeIf { it.isNotEmpty() },
                effects = effects,
            )
        }
        val categoryRank = NecklaceRingCategoryRanks.withIndex().associate { it.value to it.index }
        return items.sortedWith(
            compareBy<CatalogItem>(
                { categoryRank[it.category] ?: NecklaceRingCategoryRanks.size },
                { it.level?.takeWhile { ch -> ch.isDigit() }?.toIntOrNull() ?: Int.MAX_VALUE },
                { it.id },
            ),
        )
    }

    /**
     * 徽章的 desc 是「属性_编号_数值」的竖线编码，如「体力_2_20|通关经验值_3_15」：
     * 中段是属性编号、没有展示意义，末段才是数值。体力为绝对值（+20），
     * 其余属性为百分比加成（+15%）。解析成逐行展示的加成列表，源数据为空的条目返回空表。
     * 项链戒指的 desc 共用同一套编码，解析规则与徽章一致。
     */
    private fun parseBadgeEffects(desc: String?): List<CatalogEffect> =
        desc.orEmpty().split('|').mapNotNull { entry ->
            val segments = entry.split('_')
            if (segments.size < 3) return@mapNotNull null
            val label = segments[0].trim()
            val value = segments[2].trim()
            if (label.isEmpty() || value.isEmpty()) return@mapNotNull null
            val percent = if (label == "体力" || label == "體力") "" else "%"
            CatalogEffect(label = label, value = "+$value$percent")
        }

    /** 三档续费按「7天 / 30天 / 永久」排序；源数据里查不到的档位跳过。 */
    private fun buildRenewals(elements: List<Map<String, String>>?): List<CatalogRenewal> {
        if (elements.isNullOrEmpty()) return emptyList()
        val byLabel = LinkedHashMap<String, String>()
        for (element in elements) {
            val label = DurationLabels[element["i_expiry_date"]] ?: continue
            if (label in byLabel) continue
            val currency = CurrencyLabels[element["i_comm_currency_type"]] ?: "点券"
            val price = element["i_comm_price"] ?: "0"
            byLabel[label] = "$price$currency"
        }
        return RenewalOrder.mapNotNull { label ->
            byLabel[label]?.let { CatalogRenewal(duration = label, price = it) }
        }
    }

    /** 重名款式按 id 升序编 1/2/3 后缀，界面上才能分清是哪一套变体。 */
    private fun applyVariantSuffix(items: List<CatalogItem>): List<CatalogItem> {
        val groups = items.filter { it.name in VariantNames }.groupBy { it.sex to it.name }
        if (groups.isEmpty()) return items
        val renamed = HashMap<String, String>()
        for ((_, group) in groups) {
            group.sortedBy { it.id }.forEachIndexed { index, item ->
                renamed[item.id] = "${item.name}${index + 1}"
            }
        }
        return items.map { item -> renamed[item.id]?.let { item.copy(name = it) } ?: item }
    }

    // ==================== 网络与图片 ====================

    /** 预览图的 CDN 地址：图片路径按道具 id 每两位分一层，如 images/1/4/0x14d00120.png。 */
    private fun imageUrl(id: String): String {
        val rid = id.removePrefix("x")
        require(rid.length >= 2) { "非法的道具 id：$id" }
        return "$ImageUrlBase/${rid[0]}/${rid[1]}/0x$rid.png"
    }

    /**
     * 并发下载一批预览图，返回失败张数。已存在的文件直接跳过。
     *
     * 单张图同样按 [imageIdCandidates] 的候选顺序取（0x14 道具先高清），
     * 且落到 [imageFile] 给出的目录（合集 / 试衣间缩略图策略）；单张失败只计一次，不抛异常：
     * 缺图的卡片先显示占位，下次更新会再补。
     */
    private suspend fun downloadImages(
        env: AppEnv,
        items: List<CatalogItem>,
        onProgress: (Int) -> Unit,
    ): Int = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext 0
        imageDir(env).mkdirs()
        val done = AtomicInteger(0)
        val failed = AtomicInteger(0)
        coroutineScope {
            items.forEach { item ->
                launch(ImageDispatcher) {
                    val target = imageFile(env, item.id)
                    if (!target.exists()) {
                        var saved = false
                        for (candidate in imageIdCandidates(item.id)) {
                            if (saved) break
                            saved = runCatching { downloadToFile(imageUrl(candidate), target) }.isSuccess
                        }
                        if (!saved) failed.incrementAndGet()
                    }
                    onProgress(done.incrementAndGet())
                }
            }
        }
        failed.get()
    }

    /** 下载单个文件：先写 .part 再改名，中途被杀掉不会留下半张图。 */
    private fun downloadToFile(url: String, target: File) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "${target.name}.part")
        val connection = (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
            connectTimeout = ConnectTimeoutMs
            readTimeout = ReadTimeoutMs
            setRequestProperty("User-Agent", "Mozilla/5.0")
        }
        try {
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
            connection.inputStream.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
            }
        } finally {
            connection.disconnect()
            if (temp.exists()) temp.delete()
        }
    }

    // ==================== 本地缓存 ====================

    private fun cacheName(kind: CatalogKind): String = when (kind) {
        CatalogKind.Clothing -> "clothing"
        CatalogKind.Wing -> "wing"
        CatalogKind.Badge -> "badge"
        CatalogKind.NecklaceRing -> "necklaceRing"
    }

    /** 条目列表落盘为 JSON：首次解析成功后写一次，之后进页面直接读。 */
    private fun cacheFile(env: AppEnv, kind: CatalogKind): File =
        File(env.filesDir, "catalog/${cacheName(kind)}.json")

    /**
     * 读条目缓存；[stamp] 非空时还要求来源一致。
     *
     * 更新页只需要旧 id 列表来算新增，传 null 跳过来源校验，免得换包后把全部条目算成新增。
     */
    private fun readCachedItems(env: AppEnv, kind: CatalogKind, stamp: String? = null): List<CatalogItem>? {
        val file = cacheFile(env, kind)
        if (!file.exists()) return null
        return runCatching<List<CatalogItem>?> {
            val root = JSONObject(file.readText())
            // 缓存字段可能不够（如徽章的 effects），当作没有，重新解析重建。
            if (root.optInt("version") != CatalogCacheVersion) return@runCatching null
            // 来源换了（配置包更新 / 数据包更新）：条目可能已经增删，整份重建。
            if (stamp != null && root.optString("stamp") != stamp) return@runCatching null
            val array = root.getJSONArray("items")
            buildList<CatalogItem>(array.length()) {
                for (index in 0 until array.length()) {
                    val json = array.getJSONObject(index)
                    val renewals = json.optJSONArray("renewals")?.let { renewalsJson ->
                        buildList(renewalsJson.length()) {
                            for (renewalIndex in 0 until renewalsJson.length()) {
                                val renewal = renewalsJson.getJSONObject(renewalIndex)
                                add(
                                    CatalogRenewal(
                                        duration = renewal.getString("duration"),
                                        price = renewal.getString("price"),
                                    ),
                                )
                            }
                        }
                    } ?: emptyList()
                    val effects = json.optJSONArray("effects")?.let { effectsJson ->
                        buildList(effectsJson.length()) {
                            for (effectIndex in 0 until effectsJson.length()) {
                                val effect = effectsJson.getJSONObject(effectIndex)
                                add(
                                    CatalogEffect(
                                        label = effect.getString("label"),
                                        value = effect.getString("value"),
                                    ),
                                )
                            }
                        }
                    } ?: emptyList()
                    add(
                        CatalogItem(
                            id = json.getString("id"),
                            name = json.getString("name"),
                            sex = when (json.optString("sex")) {
                                "Female" -> CatalogSex.Female
                                "Male" -> CatalogSex.Male
                                else -> null
                            },
                            hp = json.optInt("hp"),
                            description = json.optString("description").takeIf { it.isNotEmpty() },
                            renewals = renewals,
                            category = json.optString("category").takeIf { it.isNotEmpty() },
                            level = json.optString("level").takeIf { it.isNotEmpty() },
                            effects = effects,
                        ),
                    )
                }
            }
        }.getOrNull()
    }

    private fun writeCachedItems(env: AppEnv, kind: CatalogKind, items: List<CatalogItem>, stamp: String) {
        val file = cacheFile(env, kind)
        file.parentFile?.mkdirs()
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("sex", item.sex?.name ?: "")
                    .put("hp", item.hp)
                    .put("description", item.description ?: "")
                    .put("category", item.category ?: "")
                    .put("level", item.level ?: "")
                    .put(
                        "effects",
                        JSONArray().apply {
                            item.effects.forEach { effect ->
                                put(JSONObject().put("label", effect.label).put("value", effect.value))
                            }
                        },
                    )
                    .put(
                        "renewals",
                        JSONArray().apply {
                            item.renewals.forEach { renewal ->
                                put(
                                    JSONObject()
                                        .put("duration", renewal.duration)
                                        .put("price", renewal.price),
                                )
                            }
                        },
                    ),
            )
        }
        val text = JSONObject()
            .put("version", CatalogCacheVersion)
            .put("stamp", stamp)
            .put("items", array)
            .toString()
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeText(text)
        if (!temp.renameTo(file)) {
            temp.copyTo(file, overwrite = true)
            temp.delete()
        }
    }

    // ==================== 错误文案 ====================

    private fun friendlyMessage(e: Exception): String = when (e) {
        is UnknownHostException, is ConnectException -> "网络连接失败，请检查网络后重试"
        is SocketTimeoutException -> "网络请求超时，请检查网络后重试"
        else -> e.message?.takeIf { it.isNotBlank() } ?: "内容获取失败，请检查网络后重试"
    }
}
