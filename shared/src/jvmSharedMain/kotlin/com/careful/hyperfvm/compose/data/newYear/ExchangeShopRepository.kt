package com.careful.hyperfvm.compose.data.newYear

import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRefreshResult
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.w3c.dom.Element

/**
 * 「幸运转转兑换商店」的数据源：游戏配置里的 `animals_card.xml`。
 *
 * 游戏客户端把这份配置挂在 `TDExchangeShopUI` 这个 SWF 上（反编译代码见
 * `ExchangeShopConfig.as` 的 `a_2040`），文件本身在官方加密包 `config.data` 里：
 * `<exchange>` 是兑换项、`<decompose>` 是分解所得、`<call>` 是召唤链。
 *
 * 与 [NewYearRepository] 同一套做法：走 [ConfigPackageRepository] 的共享包，
 * 内存（未过期）→ 配置包（新鲜缓存 / 在线 / 旧缓存）→ 按包时间校验的磁盘缓存
 * （[ExchangeShopCache]）；只有连包都拿不到且手里没有旧数据时才返回失败。
 * 刷新由内容直达的年活动大卡触发，与其它功能共享一次 HEAD 探测。
 * 换包后的第一次真解析登记到 [DataIndexBuilding]，与道具表、合集共用仪表盘的进度卡。
 */
object ExchangeShopRepository {

    /** 配置包里的目标条目。 */
    private const val EntryName = "animals_card.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "exchangeShop"

    /** 与包层的保鲜期一致：超过这个时间的旧数据不主动拿来当新鲜结果。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val FailureMessage = "获取兑换商店配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<ExchangeShopState.Ready?>(null)

    /** 当前手里的配置：主界面刷新与商店页共读这一份。 */
    val state: StateFlow<ExchangeShopState.Ready?> = _state.asStateFlow()

    fun cached(): ExchangeShopState.Ready? = _state.value

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val resolveMutex = Mutex()

    /** 首次取数：内存（未过期）→ 配置包。 */
    suspend fun load(env: AppEnv): ExchangeShopState = withContext(Dispatchers.IO) {
        val memory = _state.value
        if (memory != null && !memory.expired()) return@withContext memory
        when (val packageState = ConfigPackageRepository.load(env)) {
            is ConfigPackageState.Ready -> resolve(env, packageState)?.also { _state.value = it }
                ?: memory
                ?: ExchangeShopState.Failed(FailureMessage)

            is ConfigPackageState.Failed -> memory ?: ExchangeShopState.Failed(packageState.message)
        }
    }

    /** 主动刷新：与其它功能共享一次包探测；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): ExchangeShopState = withContext(Dispatchers.IO) {
        when (val result = ConfigPackageRepository.refresh(env)) {
            is ConfigPackageRefreshResult.Unchanged -> {
                val base = _state.value ?: resolve(env, result.state)
                    ?: return@withContext ExchangeShopState.Failed(FailureMessage)
                val fresh = base.copy(
                    config = base.config.copy(updatedAtEpochSecond = result.state.updatedAtEpochSecond),
                )
                _state.value = fresh
                fresh
            }

            is ConfigPackageRefreshResult.Updated -> {
                val ready = resolve(env, result.state)
                if (ready != null) {
                    _state.value = ready
                    ready
                } else {
                    _state.value ?: ExchangeShopState.Failed(FailureMessage)
                }
            }

            is ConfigPackageRefreshResult.Failed ->
                _state.value ?: ExchangeShopState.Failed(FailureMessage)
        }
    }

    /**
     * 主界面刷新带回的配置包：手里解析过这份配置时跟着换新。
     *
     * 内容直达目录不设自己的刷新按钮，包的下载与换包判断统一交给主界面；
     * 这里只按已下好的包重新解析，不发网络请求。还没解析过时直接跳过，
     * 等页面自己 [load]；解析失败时保留手里的旧数据。
     */
    suspend fun syncPackage(
        env: AppEnv,
        packageState: ConfigPackageState.Ready,
    ) = withContext(Dispatchers.IO) {
        val current = _state.value ?: return@withContext
        if (current.config.updatedAtEpochSecond == packageState.updatedAtEpochSecond) return@withContext
        val ready = resolve(env, packageState) ?: return@withContext
        _state.value = ready
    }

    /**
     * 启动预热：进程里还没解析过时，按已缓存的包先解析好，进页面直接读内存。
     *
     * 数据索引构建（[com.careful.hyperfvm.compose.data.datapack.DataPackRepository]）
     * 完成前会带上这一步，商店页进来就不转「正在获取配置」的圈。
     * 只读已下好的包，不联网；包里没有这条配置时保留空态，等页面自己 [load]。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) =
        withContext(Dispatchers.IO) {
            if (_state.value != null) return@withContext
            resolve(env, packageState)?.let { _state.value = it }
        }

    /** 缓存是否过了保鲜期；[ExchangeShopState.Ready.config] 的时间戳是秒级。 */
    private fun ExchangeShopState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /**
     * 从包里取 `animals_card.xml` 并解析。
     *
     * 先按包时间读磁盘缓存：包没换就只读盘，不解析、也不弹进度卡；真解析才登记
     * [DataIndexBuilding]（权重按正文字符数）。只有成功结果才落盘，失败的下次重试。
     */
    private suspend fun resolve(
        env: AppEnv,
        packageState: ConfigPackageState.Ready,
    ): ExchangeShopState.Ready? = resolveMutex.withLock {
        val stamp = GameConfigSource.stamp(packageState, EntryName) ?: return@withLock null
        ExchangeShopCache.read(env, stamp)?.let { config -> return@withLock readyOf(config, packageState) }
        val xml = ConfigPackageRepository.entry(packageState, EntryName) ?: return@withLock null
        val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(xml.length))
        try {
            val config = IndexParse.run { parse(xml) } ?: return@withLock null
            ExchangeShopCache.write(env, stamp, config)
            readyOf(config, packageState)
        } finally {
            build.finish()
        }
    }

    /** 把配置本体补上包时间后包成界面状态。 */
    private fun readyOf(
        config: ExchangeShopConfig,
        packageState: ConfigPackageState.Ready,
    ): ExchangeShopState.Ready = ExchangeShopState.Ready(
        config.copy(
            fetchedAtEpochSecond = packageState.fetchedAtEpochSecond,
            updatedAtEpochSecond = packageState.updatedAtEpochSecond,
        ),
    )

    /**
     * 解析整份配置：三块各解析各的，一块缺失不影响另外两块；三块都是空表时返回 null。
     */
    internal fun parse(xml: String): ExchangeShopConfig? {
        val document = XmlDom.parse(xml.removePrefix("\uFEFF")) ?: return null
        val exchanges = XmlDom.elements(document, "exchange").firstOrNull()?.let(::parseExchanges).orEmpty()
        val decomposes = XmlDom.elements(document, "decompose").firstOrNull()?.let(::parseDecomposes).orEmpty()
        val callSets = XmlDom.elements(document, "call").firstOrNull()?.let(::parseCallSets).orEmpty()
        if (exchanges.isEmpty() && decomposes.isEmpty() && callSets.isEmpty()) return null
        return ExchangeShopConfig(
            exchanges = exchanges,
            decomposes = decomposes,
            callSets = callSets,
        )
    }

    /**
     * 解析 `<exchange>`：一条一个 `<item>`，`neednum` 是兑换需要的生肖宝珠数量。
     *
     * 配置里这 500 多条全是 `bind="1"`；`time` 大部分是 -1（永久），少数是 30 天。
     * 缺 `itemid` 或 `neednum` 的条目直接跳过——没有价格的兑换项在界面上没有意义。
     */
    private fun parseExchanges(element: Element): List<ShopExchangeEntry> =
        element.childElements("item").mapNotNull { item ->
            val rawId = XmlDom.attr(item, "itemid")
            val itemId = itemIdOf(rawId) ?: return@mapNotNull null
            val needNum = XmlDom.attr(item, "neednum")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            ShopExchangeEntry(
                item = rechargeItemOf(item, itemId),
                needNum = needNum,
                family = familyOf(rawId),
            )
        }

    /**
     * 解析 `<decompose>`：一条一个 `<item>`，`num` 是分解得到的生肖宝珠数量。
     *
     * 与兑换不同，这一堆条目没有 `bind` / `time`：它们本来就是玩家手里的卡。
     */
    private fun parseDecomposes(element: Element): List<ShopDecomposeEntry> =
        element.childElements("item").mapNotNull { item ->
            val rawId = XmlDom.attr(item, "itemid")
            val itemId = itemIdOf(rawId) ?: return@mapNotNull null
            val beads = XmlDom.attr(item, "num")?.toIntOrNull()?.takeIf { it > 0 }
                ?: return@mapNotNull null
            ShopDecomposeEntry(
                item = RechargeItem(itemId = itemId),
                beads = beads,
                family = familyOf(rawId),
            )
        }

    /**
     * 解析 `<call>`：一组一个 `<set>`，组内按编号升序；`<preneed id>` 是前置步骤编号。
     *
     * 组按 `setid` 升序排（也就是游戏里翻页的顺序：1 派派鸡、2 激光汪、3 幻影蛇）。
     */
    private fun parseCallSets(element: Element): List<ShopCallSet> =
        element.childElements("set")
            .mapNotNull { set ->
                val setId = XmlDom.attr(set, "setid")?.toIntOrNull() ?: return@mapNotNull null
                val steps = set.childElements("item").mapNotNull(::parseCallStep).sortedBy { it.id }
                if (steps.isEmpty()) null else ShopCallSet(id = setId, steps = steps)
            }
            .sortedBy { it.id }

    private fun parseCallStep(element: Element): ShopCallStep? {
        val stepId = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val itemId = itemIdOf(XmlDom.attr(element, "itemid")) ?: return null
        val needNum = XmlDom.attr(element, "neednum")?.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val preNeedIds = element.childElements("preneed")
            .mapNotNull { XmlDom.attr(it, "id")?.toIntOrNull() }
        return ShopCallStep(
            id = stepId,
            item = rechargeItemOf(element, itemId),
            needNum = needNum,
            preNeedIds = preNeedIds,
        )
    }

    /**
     * 解析一条道具的公共属性：`time` 是有效期秒数（-1 表示永久，其余换算成天数），
     * `bind=1` 表示绑定。召唤与兑换共用这一份。
     */
    private fun rechargeItemOf(element: Element, itemId: String): RechargeItem {
        val seconds = XmlDom.attr(element, "time")?.toLongOrNull() ?: -1L
        return RechargeItem(
            itemId = itemId,
            days = seconds.takeIf { it > 0L }?.let { (it / 86_400L).toInt() }?.takeIf { it > 0 },
            bound = XmlDom.attr(element, "bind") == "1",
        )
    }

    /**
     * 道具 id 的分类位 → 类别：`0x11…` 卡片、`0x12…` 技能书、`0x13…` 转职凭证。
     *
     * 与游戏反编译代码里的 `(itemid & 0x0F000000) >> 24` 同一个口径。
     */
    private fun familyOf(rawId: String?): ShopItemFamily {
        val hex = rawId?.trim()?.lowercase()?.removePrefix("0x") ?: return ShopItemFamily.Other
        val value = hex.toLongOrNull(radix = 16) ?: return ShopItemFamily.Other
        return ShopItemFamily.ofType(((value and 0x0F000000L) shr 24).toInt())
    }

    /** 配置里的 id（`0x11122620`）统一成数据包与图床用的 `x11122620`。 */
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
