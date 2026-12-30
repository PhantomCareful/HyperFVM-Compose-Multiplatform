package com.careful.hyperfvm.compose.data.totalPay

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
 * 「累计充值」的数据源：游戏配置里的 `pay_award.xml`。
 *
 * 这份 XML 在官方加密包 `config.data` 里，与假期特惠、年活动共用
 * [ConfigPackageRepository] 的一次下载与同一条刷新基线，不再单独请求明文链接；
 * 界面上的「更新于 …」也统一显示包时间。真正要的只有 `<total_pay>` 这一块：
 * 每个 `<award>` 是一档，`amount` 是累计充值多少点券，`<element>` 是奖品
 * （`id` / `count` / `level`，绑定与有效期与累充无关，直接忽略）。
 *
 * 取数顺序：内存（未过期）→ 配置包（新鲜缓存 / 在线 / 旧缓存）→ 按包时间校验的
 * 磁盘缓存（[TotalPayCache]）；包没换时下次启动直接读回解析结果。只有连包都拿不到
 * 且手里没有旧数据时才返回失败。配置换新由主界面刷新带动（[syncPackage]），
 * 这里只按已下好的包重新解析；[refresh] 只留给三级页的进程重建兜底。
 * 换包后的第一次真解析登记到 [DataIndexBuilding]，与道具表、合集共用仪表盘的进度卡。
 */
object TotalPayRepository {

    /** 配置包里的目标条目。 */
    private const val EntryName = "pay_award.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "totalPay"

    /** 与包层的保鲜期一致：超过这个时间的旧数据不主动拿来当新鲜结果。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val FailureMessage = "获取累计充值配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<TotalPayState.Ready?>(null)

    /** 当前手里的配置：页面与主界面刷新都读这一份，换新时一起更新。 */
    val state: StateFlow<TotalPayState.Ready?> = _state.asStateFlow()

    fun cached(): TotalPayState.Ready? = _state.value

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val resolveMutex = Mutex()

    /** 首次取数：内存（未过期）→ 配置包。 */
    suspend fun load(env: AppEnv): TotalPayState = withContext(Dispatchers.IO) {
        val memory = _state.value
        if (memory != null && !memory.expired()) return@withContext memory
        when (val packageState = ConfigPackageRepository.load(env)) {
            is ConfigPackageState.Ready -> resolve(env, packageState)?.also { _state.value = it }
                ?: memory
                ?: TotalPayState.Failed(FailureMessage)

            is ConfigPackageState.Failed -> memory ?: TotalPayState.Failed(packageState.message)
        }
    }

    /** 主动刷新：与其它功能共享一次包探测；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): TotalPayState = withContext(Dispatchers.IO) {
        when (val result = ConfigPackageRepository.refresh(env)) {
            is ConfigPackageRefreshResult.Unchanged -> {
                val base = _state.value ?: resolve(env, result.state)
                    ?: return@withContext TotalPayState.Failed(FailureMessage)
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
                    _state.value ?: TotalPayState.Failed(FailureMessage)
                }
            }

            is ConfigPackageRefreshResult.Failed ->
                _state.value ?: TotalPayState.Failed(FailureMessage)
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
     * 完成前会带上这一步，二级页进来就不转「正在获取配置」的圈。
     * 只读已下好的包，不联网；包里没有这条配置时保留空态，等页面自己 [load]。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) =
        withContext(Dispatchers.IO) {
            if (_state.value != null) return@withContext
            resolve(env, packageState)?.let { _state.value = it }
        }

    /** 缓存是否过了保鲜期；[TotalPayState.Ready.config] 的时间戳是秒级。 */
    private fun TotalPayState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /**
     * 从包里取 `pay_award.xml` 并解析。
     *
     * 先按包时间读磁盘缓存：包没换就只读盘，不解析、也不弹进度卡；真解析才登记
     * [DataIndexBuilding]（权重按正文字符数）。只有成功结果才落盘，失败的下次重试。
     */
    private suspend fun resolve(
        env: AppEnv,
        packageState: ConfigPackageState.Ready,
    ): TotalPayState.Ready? = resolveMutex.withLock {
        val stamp = GameConfigSource.stamp(packageState, EntryName) ?: return@withLock null
        TotalPayCache.read(env, stamp)?.let { tiers -> return@withLock readyOf(tiers, packageState) }
        val xml = ConfigPackageRepository.entry(packageState, EntryName) ?: return@withLock null
        val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(xml.length))
        try {
            val tiers = IndexParse.run { parse(xml) } ?: return@withLock null
            TotalPayCache.write(env, stamp, tiers)
            readyOf(tiers, packageState)
        } finally {
            build.finish()
        }
    }

    /** 把档位表补上包时间后包成界面状态。 */
    private fun readyOf(
        tiers: List<TotalPayTier>,
        packageState: ConfigPackageState.Ready,
    ): TotalPayState.Ready = TotalPayState.Ready(
        TotalPayConfig(
            tiers = tiers,
            fetchedAtEpochSecond = packageState.fetchedAtEpochSecond,
            updatedAtEpochSecond = packageState.updatedAtEpochSecond,
        ),
    )

    /**
     * 解析 `<total_pay>`：只取它的直接子节点 `<award>`，按 `level` 升序。
     *
     * 单档缺 `level` / `amount`，或档位里一个奖品都解析不出来时，只丢那一档，
     * 不连累整份配置；整块缺失或一档都没有时返回 null。
     */
    internal fun parse(xml: String): List<TotalPayTier>? {
        val document = XmlDom.parse(xml.removePrefix("\uFEFF")) ?: return null
        val totalPay = XmlDom.elements(document, "total_pay").firstOrNull() ?: return null
        val tiers = totalPay.childElements("award")
            .mapNotNull(::parseAward)
            .sortedBy { it.level }
        return tiers.takeIf { it.isNotEmpty() }
    }

    private fun parseAward(element: Element): TotalPayTier? {
        val level = XmlDom.attr(element, "level")?.toIntOrNull() ?: return null
        val amount = XmlDom.attr(element, "amount")?.toIntOrNull() ?: return null
        val items = element.childElements("element").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return TotalPayTier(level = level, amount = amount, items = items)
    }

    /**
     * 解析一个 `<element>`：`id` 是道具图片 id，`count` 是数量。
     *
     * 等级在累充配置里的默认值是 1（多数条目直接写 0），只有大于 1 才是真的高等级，
     * 展示时补「（X级）」；这里把 0 / 1 统一归成 0，复用 [RechargeItem] 的
     * `nameSuffix` 口径。`time` 全是 -1、`isBind` 与累充无关，直接忽略。
     */
    private fun parseItem(element: Element): RechargeItem? {
        val itemId = itemIdOf(XmlDom.attr(element, "id")) ?: return null
        val level = XmlDom.attr(element, "level")?.toIntOrNull() ?: 1
        return RechargeItem(
            itemId = itemId,
            level = level.takeIf { it > 1 } ?: 0,
            num = XmlDom.attr(element, "count")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
        )
    }

    /** 配置里的 id（`0x14801010`）统一成数据包与图床用的 `x14801010`。 */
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
