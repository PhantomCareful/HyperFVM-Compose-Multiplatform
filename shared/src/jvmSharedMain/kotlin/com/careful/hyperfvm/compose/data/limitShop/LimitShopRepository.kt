package com.careful.hyperfvm.compose.data.limitShop

import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 商城抢购的数据源：官方配置包 `config.data` 里的 `limit_shop.xml`。
 *
 * 配置按日期段组织：一条 `<limitshop startday endday>` 是一期货架，
 * 里面 `<countlimit>` 是限量抢购（带 `count` 限量数量）、`<timelimit>` 是限时抢购；
 * 每条记录的 `price` 是点券价格、`isbind` 表示是否绑定。配置里有很多日期段，
 * 游戏里同一时间只开一期，页面按「今天」挑出正在进行的那个段
 * （见 [LimitShopConfig.activeSegment]）。
 *
 * 解析结果按来源标记落盘（[LimitShopCache]）：包没换时下次启动读盘命中，
 * 不再重新解析；换包后的第一次真解析登记到 [DataIndexBuilding]，
 * 与道具表、合集共用仪表盘顶部的「正在构建数据索引」卡。
 * 启动预热与主界面刷新都会调 [warmUp]。
 */
object LimitShopRepository {

    /** 配置文件名（config.data 包内条目名）。 */
    private const val FileName = "limit_shop.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "limitShop"

    /** 配置里的日期写法：`20261204`。 */
    private val DayFormatter: DateTimeFormatter = DateTimeFormatter.BASIC_ISO_DATE

    /** 上一次读取的结果：页面与预热共用一份，来源变了重新读。 */
    @Volatile
    private var cache: LimitShopState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val mutex = Mutex()

    fun cached(): LimitShopState? = cache

    /**
     * 读并解析商城抢购配置，结果同时写进 [cache]。
     *
     * 包不可用、读取失败或格式对不上都归到 [LimitShopState.Missing]：
     * 界面只区分「有配置」与「暂无配置」，失败时给重试入口。
     */
    suspend fun load(env: AppEnv): LimitShopState = withContext(Dispatchers.IO) {
        val packageState = ConfigPackageRepository.load(env)
        if (packageState !is ConfigPackageState.Ready) {
            return@withContext LimitShopState.Missing.also {
                cache = it
                cacheStamp = null
            }
        }
        GameConfigSource.stamp(packageState, FileName)?.let { stamp ->
            cache?.let { if (cacheStamp == stamp) return@withContext it }
        }
        resolve(env, packageState)
    }

    /**
     * 启动预热：按已就绪的包把配置解析好，进页面直接读内存。
     *
     * 数据包就绪后的后台准备与主界面刷新都会带上这一步；只读手里的包，不联网。
     * 读盘命中（来源没换、磁盘缓存还能用）不算重建，不登记任务、不弹进度卡。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) {
        withContext(Dispatchers.IO) {
            GameConfigSource.stamp(packageState, FileName)?.let { stamp ->
                cache?.let { if (cacheStamp == stamp) return@withContext }
            }
            resolve(env, packageState)
        }
    }

    /**
     * 用一份已就绪的包解析：内存 / 读盘命中直接返回，真解析才登记重建任务。
     *
     * 磁盘缓存按来源标记校验（[LimitShopCache]）；只有解析成功才落盘，
     * 失败（格式对不上）按来源标记缓存到内存，换包后才会重读。
     */
    private suspend fun resolve(env: AppEnv, packageState: ConfigPackageState.Ready): LimitShopState =
        mutex.withLock {
            val stamp = GameConfigSource.stamp(packageState, FileName)
                ?: return@withLock LimitShopState.Missing.also {
                    cache = it
                    cacheStamp = null
                }
            cache?.let { if (cacheStamp == stamp) return@withLock it }
            LimitShopCache.read(env, stamp)?.let { config ->
                return@withLock LimitShopState.Ready(config).also {
                    cache = it
                    cacheStamp = stamp
                }
            }
            val body = GameConfigSource.read(packageState, FileName)?.body
                ?: return@withLock LimitShopState.Missing
            val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(body.length))
            val state = try {
                IndexParse.run { parse(body) }?.let { config ->
                    LimitShopCache.write(env, stamp, config)
                    LimitShopState.Ready(config)
                } ?: LimitShopState.Missing
            } finally {
                build.finish()
            }
            cache = state
            cacheStamp = stamp
            state
        }

    /**
     * 解析整份配置；一个可用的日期段都没有时返回 null，由调用方按「暂无配置」处理。
     *
     * 日期不是合法的 `yyyyMMdd` 的段、段内一件商品都没有的段都跳过：
     * 这两种情况在页面上都无从展示。
     */
    internal fun parse(body: String): LimitShopConfig? {
        val document = XmlDom.parse(body.removePrefix("\uFEFF")) ?: return null
        val segments = XmlDom.elements(document, "limitshop").mapNotNull(::segmentOf)
        if (segments.isEmpty()) return null
        return LimitShopConfig(segments)
    }

    /** 解析一个日期段：起止日期 + 两个分页各自的条目。 */
    private fun segmentOf(element: Element): LimitShopSegment? {
        val start = dayOf(XmlDom.attr(element, "startday")) ?: return null
        val end = dayOf(XmlDom.attr(element, "endday")) ?: return null
        val countItems = element.childElements("countlimit").mapNotNull(::itemOf)
        val timeItems = element.childElements("timelimit").mapNotNull(::itemOf)
        if (countItems.isEmpty() && timeItems.isEmpty()) return null
        return LimitShopSegment(start = start, end = end, countItems = countItems, timeItems = timeItems)
    }

    /**
     * 解析一条商品：缺 id / 名称 / 价格的跳过——没有价格或不知道是什么的道具在页面上没有意义。
     *
     * `isbind` 的 1 / 0 表示已绑定 / 未绑定；`count` 只有限量抢购有。
     */
    private fun itemOf(element: Element): LimitShopItem? {
        val itemId = XmlDom.itemIdOf(XmlDom.attr(element, "itemid")) ?: return null
        val name = XmlDom.attr(element, "name")?.trim()?.takeIf { it.isNotEmpty() }
            ?: return null
        val price = XmlDom.attr(element, "price")?.toIntOrNull()?.takeIf { it > 0 }
            ?: return null
        return LimitShopItem(
            itemId = itemId,
            name = name,
            price = price,
            bound = XmlDom.attr(element, "isbind") == "1",
            count = XmlDom.attr(element, "count")?.toIntOrNull()?.takeIf { it > 0 },
        )
    }

    /** 配置日期（`20261204`）转成日期；不是 8 位数字时返回 null。 */
    private fun dayOf(raw: String?): LocalDate? {
        val text = raw?.trim().orEmpty()
        if (text.length != 8 || text.any { !it.isDigit() }) return null
        return runCatching { LocalDate.parse(text, DayFormatter) }.getOrNull()
    }

    /** 按标签名取直接子元素，顺序与配置一致。 */
    private fun Element.childElements(tag: String): List<Element> {
        val nodes = childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
    }
}
