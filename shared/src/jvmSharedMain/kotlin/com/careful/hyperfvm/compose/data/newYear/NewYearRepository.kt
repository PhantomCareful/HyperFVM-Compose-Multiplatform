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
 * 「X年活动」的数据源：游戏配置里的 `new_year.xml`。
 *
 * 这份 XML 在官方加密包 `config.data` 里，与假期特惠、累计充值共用
 * [ConfigPackageRepository] 的一次下载与同一条刷新基线，不再单独请求明文链接，
 * 界面上的「更新于 …」也统一显示包时间。整份文件里有六块，这里只取两块：
 * - `<Popularity>`：年度声望奖励，档位在 `<YearAward>` 下；
 * - `<limit_reward>`：限时送礼（百万消费），`<award>` 是三个大档位、
 *   每个 `<step>` 是一小档。
 *
 * 取数顺序：内存（未过期）→ 配置包（新鲜缓存 / 在线 / 旧缓存）→ 按包时间校验的
 * 磁盘缓存（[NewYearCache]）；包没换时下次启动直接读回解析结果。只有连包都
 * 拿不到且手里没有旧数据时才返回失败。配置换新由主界面刷新带动（[syncPackage]），
 * 这里只按已下好的包重新解析；[refresh] 只留给三级页的进程重建兜底。
 * 换包后的第一次真解析登记到 [DataIndexBuilding]，与道具表、合集共用仪表盘的进度卡。
 */
object NewYearRepository {

    /** 配置包里的目标条目。 */
    private const val EntryName = "new_year.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "newYear"

    /**
     * 与包层的保鲜期一致：超过这个时间的旧数据不主动拿来当新鲜结果。
     *
     * 限时送礼换波（约两周一次）与声望换年都在维护后由主界面刷新兜住，
     * 这里只防止来回进出二级页时反复解析。
     */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val FailureMessage = "获取年活动配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<NewYearState.Ready?>(null)

    /** 当前手里的配置：主界面刷新与两个二级页都读这一份，换新时一起更新。 */
    val state: StateFlow<NewYearState.Ready?> = _state.asStateFlow()

    fun cached(): NewYearState.Ready? = _state.value

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val resolveMutex = Mutex()

    /** 首次取数：内存（未过期）→ 配置包。 */
    suspend fun load(env: AppEnv): NewYearState = withContext(Dispatchers.IO) {
        val memory = _state.value
        if (memory != null && !memory.expired()) return@withContext memory
        when (val packageState = ConfigPackageRepository.load(env)) {
            is ConfigPackageState.Ready -> resolve(env, packageState)?.also { _state.value = it }
                ?: memory
                ?: NewYearState.Failed(FailureMessage)

            is ConfigPackageState.Failed -> memory ?: NewYearState.Failed(packageState.message)
        }
    }

    /** 主动刷新：与其它功能共享一次包探测；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): NewYearState = withContext(Dispatchers.IO) {
        when (val result = ConfigPackageRepository.refresh(env)) {
            is ConfigPackageRefreshResult.Unchanged -> {
                val base = _state.value ?: resolve(env, result.state)
                    ?: return@withContext NewYearState.Failed(FailureMessage)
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
                    _state.value ?: NewYearState.Failed(FailureMessage)
                }
            }

            is ConfigPackageRefreshResult.Failed ->
                _state.value ?: NewYearState.Failed(FailureMessage)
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
     * 完成前会带上这一步，年活动的几个页面进来就不转「正在获取配置」的圈。
     * 只读已下好的包，不联网；包里没有这条配置时保留空态，等页面自己 [load]。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) =
        withContext(Dispatchers.IO) {
            if (_state.value != null) return@withContext
            resolve(env, packageState)?.let { _state.value = it }
        }

    /** 缓存是否过了保鲜期；[NewYearState.Ready.config] 的时间戳是秒级。 */
    private fun NewYearState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /**
     * 从包里取 `new_year.xml` 并解析。
     *
     * 先按包时间读磁盘缓存：包没换就只读盘，不解析、也不弹进度卡；真解析才登记
     * [DataIndexBuilding]（权重按正文字符数）。只有成功结果才落盘，失败的下次重试。
     */
    private suspend fun resolve(
        env: AppEnv,
        packageState: ConfigPackageState.Ready,
    ): NewYearState.Ready? = resolveMutex.withLock {
        val stamp = GameConfigSource.stamp(packageState, EntryName) ?: return@withLock null
        NewYearCache.read(env, stamp)?.let { config -> return@withLock readyOf(config, packageState) }
        val xml = ConfigPackageRepository.entry(packageState, EntryName) ?: return@withLock null
        val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(xml.length))
        try {
            val config = IndexParse.run { parse(xml) } ?: return@withLock null
            NewYearCache.write(env, stamp, config)
            readyOf(config, packageState)
        } finally {
            build.finish()
        }
    }

    /** 把配置本体补上包时间后包成界面状态。 */
    private fun readyOf(
        config: NewYearConfig,
        packageState: ConfigPackageState.Ready,
    ): NewYearState.Ready = NewYearState.Ready(
        config.copy(
            fetchedAtEpochSecond = packageState.fetchedAtEpochSecond,
            updatedAtEpochSecond = packageState.updatedAtEpochSecond,
        ),
    )

    /**
     * 解析整份配置：两块各解析各的，一块缺失不影响另一块；两块都解析不出来时返回 null。
     */
    internal fun parse(xml: String): NewYearConfig? {
        val document = XmlDom.parse(xml.removePrefix("\uFEFF")) ?: return null
        val popularity = XmlDom.elements(document, "Popularity").firstOrNull()?.let(::parsePopularity)
        val limitedGift = XmlDom.elements(document, "limit_reward").firstOrNull()?.let(::parseLimitedGift)
        if (popularity == null && limitedGift == null) return null
        return NewYearConfig(popularity = popularity, limitedGift = limitedGift)
    }

    /**
     * 解析 `<Popularity>`：档位在 `<YearAward>` 的 `<level>` 下，按档位序号升序。
     *
     * 单档缺 `id` / `exp`，或一个道具都解析不出来时只丢那一档；整块缺 `<YearAward>`
     * 或一档都没有时返回 null。截止时间在 `<award>` 上，提示文案在 `<receiveTimeDes>` 里。
     */
    private fun parsePopularity(element: Element): PopularityRewards? {
        val yearAward = element.childElements("YearAward").firstOrNull() ?: return null
        val tiers = yearAward.childElements("level")
            .mapNotNull(::parsePopularityTier)
            .sortedBy { it.level }
        if (tiers.isEmpty()) return null
        val award = element.childElements("award").firstOrNull()
        return PopularityRewards(
            tiers = tiers,
            startEpochSecond = award?.let { XmlDom.attr(it, "startTime")?.toLongOrNull() } ?: 0L,
            claimEndEpochSecond = award?.let { XmlDom.attr(it, "endTime")?.toLongOrNull() } ?: 0L,
            deadlineText = element.childElements("receiveTimeDes")
                .firstOrNull()
                ?.textContent
                ?.let(::plainText),
        )
    }

    private fun parsePopularityTier(element: Element): PopularityTier? {
        val level = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val exp = XmlDom.attr(element, "exp")?.toIntOrNull() ?: return null
        val items = element.childElements("item").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return PopularityTier(level = level, exp = exp, items = items)
    }

    /**
     * 解析 `<limit_reward>`：`<award>` 是三个大档位，里面的 `<step>` 是小档位。
     *
     * 大档位按 `id` 升序（也就是 100W / 200W / 300W 的顺序）；单个 `<step>` 缺
     * `needConsume` 或没有道具时只丢那一档。
     */
    private fun parseLimitedGift(element: Element): LimitedGift? {
        val waves = element.childElements("award")
            .mapNotNull(::parseWave)
            .sortedBy { it.id }
        if (waves.isEmpty()) return null
        return LimitedGift(
            waves = waves,
            startEpochSecond = XmlDom.attr(element, "startTime")?.toLongOrNull() ?: 0L,
            endEpochSecond = XmlDom.attr(element, "endTime")?.toLongOrNull() ?: 0L,
            description = XmlDom.attr(element, "reddes")?.takeIf { it.isNotBlank() },
        )
    }

    private fun parseWave(element: Element): LimitedGiftWave? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val tiers = element.childElements("step").mapNotNull(::parseLimitedGiftTier)
        if (tiers.isEmpty()) return null
        return LimitedGiftWave(id = id, tiers = tiers)
    }

    private fun parseLimitedGiftTier(element: Element): LimitedGiftTier? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val needConsume = XmlDom.attr(element, "needConsume")?.toIntOrNull() ?: return null
        val items = element.childElements("item").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return LimitedGiftTier(id = id, needConsume = needConsume, items = items)
    }

    /**
     * 解析一个 `<item>`：`itemid` 是道具图片 id，`num` 是数量。
     *
     * 两块的道具形状一致（`itemid` / `level` / `num` / `time` / `isBind` / `sex`）：
     * `time` 是有效期秒数，-1 表示永久，其余换算成天数交给长按提示；
     * `isBind=1` 用来区分卡片配色（限时送礼两种都有，声望全是绑定）；
     * `sex` 是男款 / 女款（1 / 2），0 表示不限，本轮原样保留、界面不筛。
     */
    private fun parseItem(element: Element): RechargeItem? {
        val itemId = itemIdOf(XmlDom.attr(element, "itemid")) ?: return null
        val seconds = XmlDom.attr(element, "time")?.toLongOrNull() ?: -1L
        return RechargeItem(
            itemId = itemId,
            level = XmlDom.attr(element, "level")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            num = XmlDom.attr(element, "num")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            days = seconds.takeIf { it > 0L }
                ?.let { (it / 86_400L).toInt() }
                ?.takeIf { it > 0 },
            bound = XmlDom.attr(element, "isBind") == "1",
            sex = XmlDom.attr(element, "sex")?.toIntOrNull() ?: 0,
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

    /**
     * 富文本提示 → 纯文本：去掉 `<font …>` 之类的标签，半角逗号统一成中文逗号。
     *
     * 声望的截止时间提示在配置里用 `<font color='#FF0000'>` 标了时间点，
     * 界面只关心文字本身。
     */
    private fun plainText(raw: String?): String? {
        val text = raw?.replace(InlineTagRegex, "")?.trim() ?: return null
        return text.replace(',', '，').takeIf { it.isNotEmpty() }
    }

    /** 按标签名取直接子元素，顺序与配置一致。 */
    private fun Element.childElements(tag: String): List<Element> {
        val nodes = childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
    }
}

/** 配置提示里的行内标签（`<font …>` 一类），只用于把富文本还原成纯文本。 */
private val InlineTagRegex = Regex("<[^>]*>")
