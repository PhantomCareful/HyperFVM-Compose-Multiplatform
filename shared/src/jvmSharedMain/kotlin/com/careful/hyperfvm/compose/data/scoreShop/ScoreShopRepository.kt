package com.careful.hyperfvm.compose.data.scoreShop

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

/**
 * 积分商城的数据源：官方配置包 `config.data` 里的 `scoreshop.xml`。
 *
 * 游戏客户端把这扇窗挂在 `TDScoreShopUI` 这个 SWF 上（反编译代码在
 * `tool/scripts_TDScoreShopUI`）：`<mysteryshop>` 是神秘商人、`<blackshop>` 是黑市商人，
 * 每条 `<item>` 带 `group`（第几组）、`num`（所需积分）、`discount`（折扣率）、
 * `isBind`（是否绑定）与 `time`（有效期秒数，-1 为永久）。
 *
 * 两个商人都按组售卖、每周四 11:00 轮换：游戏里当前组由服务器报文
 * `CResponseScoreShopInfo` 下发，配置里没有「本周是第几组」的字段，所以客户端按
 * [ScoreShopRotation] 的锚点推算；组数取配置里的最大组号，配置以后补到更多组会自动跟上。
 *
 * 解析结果按来源标记落盘（[ScoreShopCache]）：包没换时下次启动读盘命中，
 * 不再重新解析；换包后的第一次真解析登记到 [DataIndexBuilding]，
 * 与道具表、合集共用仪表盘顶部的「正在构建数据索引」卡。
 * 启动预热与主界面刷新都会调 [warmUp]。
 */
object ScoreShopRepository {

    /** 配置文件名（config.data 包内条目名）：游戏里挂在 `TDScoreShopUI` 这个 SWF 上。 */
    private const val FileName = "scoreshop.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "scoreShop"

    /** 上一次读取的结果：页面与预热共用一份，来源变了重新读。 */
    @Volatile
    private var cache: ScoreShopState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val mutex = Mutex()

    fun cached(): ScoreShopState? = cache

    /**
     * 读并解析积分商城配置，结果同时写进 [cache]。
     *
     * 包不可用、读取失败或格式对不上都归到 [ScoreShopState.Missing]：
     * 界面只区分「有配置」与「暂无配置」，失败时给重试入口。
     */
    suspend fun load(env: AppEnv): ScoreShopState = withContext(Dispatchers.IO) {
        val packageState = ConfigPackageRepository.load(env)
        if (packageState !is ConfigPackageState.Ready) {
            return@withContext ScoreShopState.Missing.also {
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
     * 磁盘缓存按来源标记校验（[ScoreShopCache]）；只有解析成功才落盘，
     * 失败（格式对不上）按来源标记缓存到内存，换包后才会重读。
     */
    private suspend fun resolve(env: AppEnv, packageState: ConfigPackageState.Ready): ScoreShopState =
        mutex.withLock {
            val stamp = GameConfigSource.stamp(packageState, FileName)
                ?: return@withLock ScoreShopState.Missing.also {
                    cache = it
                    cacheStamp = null
                }
            cache?.let { if (cacheStamp == stamp) return@withLock it }
            ScoreShopCache.read(env, stamp)?.let { config ->
                return@withLock ScoreShopState.Ready(config).also {
                    cache = it
                    cacheStamp = stamp
                }
            }
            val body = GameConfigSource.read(packageState, FileName)?.body
                ?: return@withLock ScoreShopState.Missing
            val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(body.length))
            val state = try {
                IndexParse.run { parse(body) }?.let { config ->
                    ScoreShopCache.write(env, stamp, config)
                    ScoreShopState.Ready(config)
                } ?: ScoreShopState.Missing
            } finally {
                build.finish()
            }
            cache = state
            cacheStamp = stamp
            state
        }

    /** `<br>` 在 CDATA 里是字面文本，先换成换行；自闭合与大小写都可能有。 */
    private val BreakRegex = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)

    /** 除换行外的其余网页标签（如 `<font color=...>`），只保留里面的文字。 */
    private val HtmlTagRegex = Regex("</?[a-zA-Z][^<>]*>")

    /** 行内连续空白压成一个空格。 */
    private val WhitespaceRegex = Regex("\\s+")

    /**
     * 解析整份配置；两个商人都没有条目时返回 null，由调用方按「暂无配置」处理。
     *
     * 说明文案与商品表各自兜底：说明缺失时页面只显示轮换信息。
     */
    internal fun parse(body: String): ScoreShopConfig? {
        val document = XmlDom.parse(body.removePrefix("\uFEFF")) ?: return null
        val mystery = parseShop(document, "mysteryshop")
        val black = parseShop(document, "blackshop")
        if (mystery.isEmpty() && black.isEmpty()) return null
        return ScoreShopConfig(
            description = parseDescription(document),
            mysteryGroups = mystery,
            blackGroups = black,
        )
    }

    /** 说明：`<describe>` 里每行一条，`<br>` 转换行后去标签、压空白。 */
    private fun parseDescription(document: Document): String {
        val describe = XmlDom.elements(document, "describe").firstOrNull() ?: return ""
        return BreakRegex.replace(describe.textContent.orEmpty(), "\n")
            .let { HtmlTagRegex.replace(it, "") }
            .lines()
            .map { it.replace(WhitespaceRegex, " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    /**
     * 解析一个商人：全部 `<item>` 按 `group` 分桶，下标 group - 1。
     *
     * 缺 id / 名称 / 价格 / 组号的条目直接跳过——没有价格或不知道分组的商品
     * 在页面上没有意义。组内按折扣从低到高排（与游戏列表的 `cmpfunc` 一致，
     * `sortedBy` 是稳定排序，同折扣保持配置里的顺序）。
     */
    private fun parseShop(document: Document, tag: String): List<List<ScoreShopItem>> {
        val shop = XmlDom.elements(document, tag).firstOrNull() ?: return emptyList()
        val items = shop.childElements("item").mapNotNull { element ->
            val itemId = itemIdOf(XmlDom.attr(element, "id")) ?: return@mapNotNull null
            val name = XmlDom.attr(element, "name")?.trim()?.takeIf { it.isNotEmpty() }
                ?: return@mapNotNull null
            val price = XmlDom.attr(element, "num")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            val group = XmlDom.attr(element, "group")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            // 折扣率 1~10：配置异常时按原价处理，不把商品丢掉。
            val discount = XmlDom.attr(element, "discount")?.toIntOrNull()?.coerceIn(1, 10) ?: 10
            ScoreShopItem(
                itemId = itemId,
                name = name,
                price = price,
                discount = discount,
                group = group,
                bound = XmlDom.attr(element, "isBind") == "1",
            )
        }
        val groupCount = items.maxOfOrNull { it.group } ?: return emptyList()
        return List(groupCount) { index ->
            items.filter { it.group == index + 1 }.sortedBy { it.discount }
        }
    }

    /** 配置里的 id（`0x14e00230`）统一成数据包与图床用的 `x14e00230`。 */
    private fun itemIdOf(raw: String?): String? {
        val id = raw?.trim()?.lowercase() ?: return null
        if (id.isEmpty()) return null
        if (id.startsWith('x')) return id
        val hex = id.removePrefix("0x")
        return if (hex.isEmpty()) null else "x$hex"
    }

    /** 按标签名取直接子元素，顺序与配置一致。 */
    private fun Element.childElements(tag: String): List<Element> {
        val nodes = childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
    }
}
