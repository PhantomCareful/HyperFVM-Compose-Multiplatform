package com.careful.hyperfvm.compose.data.rechargeActivity

import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRefreshResult
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import java.time.Instant
import java.time.ZoneId

/**
 * 「假期特惠」与仪表盘日氪卡的数据源：周氪、单笔特惠、兑换清单三个版块，
 * 外加日氪的 `<daily_pay>` 档位。
 *
 * 游戏的 `rechargeActivity.xml` 没有独立文件（单独请求会被 CDN 403），只能从官方
 * 加密包 `config.data` 里取——这些内容都在同一个 XML 里。包的下载、解密与缓存
 * 统一由 [ConfigPackageRepository] 负责：累计充值、年活动等改读同一份包的功能
 * 共享一次下载与同一条刷新基线，这里的「更新于 …」也以包时间为准。
 *
 * 取数顺序：
 * 1. 内存缓存（同一次运行内只解析一次）；
 * 2. [ConfigPackageRepository.load]：新鲜包缓存 → 在线拉取 → 旧缓存兜底；
 * 3. 按包时间校验的磁盘缓存（[RechargeActivityCache]）：包没换就只读盘；
 * 4. 从包里取出 `rechargeActivity.xml` 解析，`card_desc.xml` 顺手抽活动引用道具的名称。
 *
 * 只有包更新后的第一次真解析登记到 [DataIndexBuilding]，与道具表、合集共用
 * 仪表盘顶部那张「正在构建数据索引」卡；权重按两份正文的字符数折算。
 *
 * 主动刷新走 [refresh]：包的 HEAD 探测与条件下载都在 [ConfigPackageRepository]
 * 里完成；确认没变就只清掉「可能不是最新」的标记，换了包才重新解析。
 *
 * 配置里同时存着历史上各期，[currentPeriod] 按当前时间挑出正在进行的那一期：
 * 两期之间的空档取最近开过的一期，全都还没开始则取最早的一期；兑换清单不按期，
 * 而是逐条按自己的起止时间过滤。
 *
 * 三个版块同源：一次下载同时带回全部内容，任意一页刷新成功，其它页拿到的
 * 也是同一份新数据；[state] 把结果共享给所有正在显示的页面，不必各拉各的。
 */
object RechargeActivityRepository {

    /** 日氪按游戏服务器时间（北京时间）挑期次。 */
    private val BeiJing: ZoneId = ZoneId.of("GMT+8")

    /** 配置包里的目标条目（zip 内为平铺结构）。 */
    private const val EntryName = "rechargeActivity.xml"

    /** 配置包里的道具表：补丁层的数据源，只抽活动引用到的那些名称。 */
    private const val CardDescEntryName = "card_desc.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "rechargeActivity"

    /** 名称扫描的进度上报间隔（扫过的条目数）：5 MB 的表大约报几十次。 */
    private const val ParseProgressInterval = 200

    /** 累计充值（周氪）那套活动的标签名。 */
    private const val WeeklyTag = "HolidayRechargeActivity"

    /**
     * 单笔充值（单笔特惠）那套活动的标签名。
     *
     * 游戏自己把这个标签拼成了 `HoliSingle...`（写错的 Holi），按原样匹配。
     */
    private const val SingleTag = "HoliSingleRechargeActivity"

    /** 兑换清单里每一条的标签名（都在 `<HolidayExchange>` 下面）。 */
    private const val ExchangeTag = "exchange"

    /** 日氪那套活动的标签名：每天按当日累计充值领各档奖励。 */
    private const val DailyPayTag = "daily_pay"

    /** 兑换清单只展示的 type：1 节日 / 2 限时 / 3 长期 / 4 其他。 */
    private val ShownExchangeTypes = 1..4

    private const val FailureMessage = "获取假期特惠配置失败，请检查网络后重试"

    private const val SecondsPerDay = 86_400L

    /**
     * 补丁层从 `card_desc.xml` 抽名称用的正则。
     *
     * 用正则逐条扫而不是 DOM：那张表 5 MB、一万五千多条，整棵 DOM 在手机上太占内存，
     * 与道具查询解析数据包时的口径一致。
     */
    private val CardDescItemRegex = Regex("<item\\s[^>]*/>")
    private val IdAttrRegex = Regex("\\bid=\"([^\"]*)\"")
    private val NameAttrRegex = Regex("\\bname=\"([^\"]*)\"")

    /** 正则扫出的属性值不会自动解实体（如 `3星卡包&lt;美味岛&gt;`）。 */
    private val EntityRegex = Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]*);")

    private val NamedEntities = mapOf(
        "lt" to "<",
        "gt" to ">",
        "amp" to "&",
        "quot" to "\"",
        "apos" to "'",
    )

    /**
     * 上一次取到的结果，三个版块共用一份。
     *
     * 一次下载就同时带回全部内容，所以任一页刷新成功都会推到这里；正在显示的
     * 其它页通过 [state] 跟着换数据，不会出现一页新一页旧。
     */
    private val _state = MutableStateFlow<RechargeActivityState.Ready?>(null)

    val state: StateFlow<RechargeActivityState.Ready?> = _state.asStateFlow()

    fun cached(): RechargeActivityState.Ready? = _state.value

    /** 完整解析的单飞锁：启动预热与页面 / 仪表盘刷新并发要同一份配置时，只解一次。 */
    private val resolveMutex = Mutex()

    /** [dailyPay] 的轻量结果：按包时间缓存，[_state] 还没解析完时首屏也不必重复解。 */
    @Volatile
    private var dailyPayCache: Pair<Long, DailyPayActivity>? = null

    /**
     * 首次取数：内存 → 配置包（新鲜缓存 / 在线 / 旧缓存）。
     *
     * 包都拿不到或解析失败时返回 [RechargeActivityState.Failed]。
     */
    suspend fun load(env: AppEnv): RechargeActivityState = withContext(Dispatchers.IO) {
        _state.value?.let { return@withContext it }
        when (val packageState = ConfigPackageRepository.load(env)) {
            is ConfigPackageState.Ready -> resolveShared(env, packageState)
                ?: RechargeActivityState.Failed(FailureMessage)

            is ConfigPackageState.Failed -> RechargeActivityState.Failed(packageState.message)
        }
    }

    /**
     * 主动刷新：包层负责 HEAD 探测与条件下载，确认换包后才重新解析。
     *
     * 没变时把「可能不是最新」的标记清掉，包时间跟着基线走；失败时内存里那份不改，
     * 只在返回值里带上旧数据。
     */
    suspend fun refresh(env: AppEnv): RechargeRefreshResult = withContext(Dispatchers.IO) {
        when (val result = ConfigPackageRepository.refresh(env)) {
            is ConfigPackageRefreshResult.Unchanged -> {
                val base = _state.value ?: resolveShared(env, result.state)
                    ?: return@withContext RechargeRefreshResult.Failed(null)
                val fresh = base.copy(
                    config = base.config.copy(updatedAtEpochSecond = result.state.updatedAtEpochSecond),
                    stale = false,
                )
                _state.value = fresh
                RechargeRefreshResult.Unchanged(fresh)
            }

            is ConfigPackageRefreshResult.Updated -> {
                val ready = resolveShared(env, result.state)
                if (ready != null) {
                    _state.value = ready
                    RechargeRefreshResult.Updated(ready)
                } else {
                    // 包变了但解析失败：内存里那份不改，界面继续显示旧数据。
                    RechargeRefreshResult.Failed(_state.value)
                }
            }

            is ConfigPackageRefreshResult.Failed -> RechargeRefreshResult.Failed(_state.value)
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
        if (current.config.updatedAtEpochSecond == packageState.updatedAtEpochSecond) {
            // 同一份包：只把「可能是旧缓存」的标记清掉。
            if (current.stale) _state.value = current.copy(stale = false)
            return@withContext
        }
        val ready = resolveShared(env, packageState) ?: return@withContext
        _state.value = ready
    }

    /**
     * 启动预热：进程里还没解析过时，按已缓存的包先解析好，进页面直接读内存。
     *
     * 数据索引构建（[com.careful.hyperfvm.compose.data.datapack.DataPackRepository]）
     * 完成前会带上这一步，三个版块从二级页进来就不转「正在获取配置」的圈。
     * 只读已下好的包，不联网；包里没有这条配置时保留空态，等页面自己 [load]。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready): Unit =
        withContext(Dispatchers.IO) {
            if (_state.value != null) return@withContext
            resolveShared(env, packageState)
        }

    /**
     * 日氪：今天该用哪一期，以及这一期的档位表。
     *
     * 与假期特惠共用同一份 `rechargeActivity.xml`：内存里已有同版本的解析结果就直接取。
     * 还没解析过时不走完整 [resolve]——那样要顺带扫 5 MB 的 `card_desc.xml` 名称补丁，
     * 启动首屏等不起；这里只解 `daily_pay` 段，也不写回 [_state]，
     * 免得内容直达页拿到缺名称的缓存。结果按包时间缓一份，后面刷新直接命中。
     */
    suspend fun dailyPay(packageState: ConfigPackageState.Ready): DailyPayActivity? =
        withContext(Dispatchers.IO) {
            val cached = _state.value
            if (cached != null && cached.config.updatedAtEpochSecond == packageState.updatedAtEpochSecond) {
                return@withContext cached.config.dailyPay
            }
            val quick = dailyPayCache
            if (quick != null && quick.first == packageState.updatedAtEpochSecond) {
                return@withContext quick.second
            }
            val xml = ConfigPackageRepository.entry(packageState, EntryName) ?: return@withContext null
            val activity = parseDailyPayOnly(xml)
            // 只缓存成功结果：失败时下次刷新再试。
            if (activity != null) dailyPayCache = packageState.updatedAtEpochSecond to activity
            activity
        }

    /**
     * 失败页「重新加载」用：与 [refresh] 同一套探测，但把结果折回 [RechargeActivityState]。
     *
     * 手里什么都没有又拉不到时返回 [RechargeActivityState.Failed]，页面照常显示失败态。
     */
    suspend fun reload(env: AppEnv): RechargeActivityState = when (val result = refresh(env)) {
        is RechargeRefreshResult.Unchanged -> result.state
        is RechargeRefreshResult.Updated -> result.state
        is RechargeRefreshResult.Failed -> result.fallback ?: RechargeActivityState.Failed(FailureMessage)
    }

    /**
     * 串行化的完整解析：同一份包只解一次，结果写回 [_state]。
     *
     * 启动预热与页面 / 仪表盘刷新并发时要这份配置时，后到的直接复用前一份结果，
     * 不再重复扫 5 MB 的 `card_desc.xml`，也不重复解包。
     */
    private suspend fun resolveShared(
        env: AppEnv,
        packageState: ConfigPackageState.Ready,
    ): RechargeActivityState.Ready? = resolveMutex.withLock {
        val cached = _state.value
        if (cached != null && cached.config.updatedAtEpochSecond == packageState.updatedAtEpochSecond) {
            cached
        } else {
            resolve(env, packageState)?.also { _state.value = it }
        }
    }

    /** 只解析 `daily_pay` 段：仪表盘日氪卡要的档期，不碰 5 MB 的名称补丁表。 */
    private fun parseDailyPayOnly(xml: String): DailyPayActivity? {
        val document = XmlDom.parse(xml) ?: return null
        val periods = XmlDom.elements(document, DailyPayTag).mapNotNull(::parseDailyPay)
        return currentDailyPay(periods)
    }

    /**
     * 从包里取活动表并解析；`card_desc.xml` 顺手补上活动引用道具的名称。
     *
     * 先按来源标记读磁盘缓存：包没换就只做一次读盘 + 重新挑期（[pick] 依赖当前时间），
     * 不再解整份 XML，也不登记重建任务。真解析才登记 [DataIndexBuilding]：权重按两份
     * 正文的字符数，进度按「活动表 → 名称扫描」两段折算；只有成功结果才落盘。
     */
    private suspend fun resolve(
        env: AppEnv,
        packageState: ConfigPackageState.Ready,
    ): RechargeActivityState.Ready? {
        val stamp = packageStampOf(packageState) ?: return null
        RechargeActivityCache.read(env, stamp)?.let { entry ->
            val config = pick(entry.parsed) ?: return null
            return readyOf(config.copy(itemNames = entry.itemNames), packageState)
        }
        val xml = ConfigPackageRepository.entry(packageState, EntryName) ?: return null
        val cardDesc = ConfigPackageRepository.entry(packageState, CardDescEntryName)
        val total = xml.length + (cardDesc?.length ?: 0)
        val build = DataIndexBuilding.start(
            IndexBuildTaskKey,
            DataIndexBuilding.weightOf(total),
        )
        return try {
            IndexParse.run {
                val parsed = parse(xml) ?: return@run null
                // 活动表占的解析量按字符数折算，剩下的都归 5 MB 的名称扫描。
                val parsedShare = if (cardDesc.isNullOrEmpty()) 1f else xml.length.toFloat() / total
                build.progress(parsedShare)
                val config = pick(parsed) ?: return@run null
                val itemNames = parseItemNames(cardDesc, collectItemIds(parsed)) { fraction ->
                    build.progress(parsedShare + (1f - parsedShare) * fraction)
                }
                RechargeActivityCache.write(env, stamp, RechargeActivityCache.Entry(parsed, itemNames))
                readyOf(config.copy(itemNames = itemNames), packageState)
            }
        } finally {
            build.finish()
        }
    }

    /** 把挑好的配置补上包时间与「可能是旧缓存」的标记。 */
    private fun readyOf(
        config: RechargeConfig,
        packageState: ConfigPackageState.Ready,
    ): RechargeActivityState.Ready = RechargeActivityState.Ready(
        config = config.copy(
            fetchedAtEpochSecond = packageState.fetchedAtEpochSecond,
            updatedAtEpochSecond = packageState.updatedAtEpochSecond,
        ),
        stale = packageState.stale,
    )

    /** 组合来源标记：活动表固定有，名称补丁表可选（包里没有就退化成 `no-names`）。 */
    private fun packageStampOf(packageState: ConfigPackageState.Ready): String? {
        val activity = GameConfigSource.stamp(packageState, EntryName) ?: return null
        val names = GameConfigSource.stamp(packageState, CardDescEntryName) ?: "no-names"
        return "$activity|$names"
    }

    /**
     * 解析两套活动与兑换清单的全部条目；一份都解不出来时返回 null。
     *
     * 单期里个别档位或道具缺字段只丢那一项，不连累整期；
     * 兑换清单里 type 5~10 的条目（甜蜜岛 / 暗金商店等）不对用户展示，这里就丢掉。
     */
    internal fun parse(xml: String): ParsedActivities? {
        val document = XmlDom.parse(xml) ?: return null
        val weekly = XmlDom.elements(document, WeeklyTag)
            .mapNotNull(::parsePeriod)
        val single = XmlDom.elements(document, SingleTag)
            .mapNotNull(::parsePeriod)
        val exchanges = XmlDom.elements(document, ExchangeTag)
            .mapNotNull(::parseExchange)
            .filter { it.type in ShownExchangeTypes }
        val dailyPay = XmlDom.elements(document, DailyPayTag)
            .mapNotNull(::parseDailyPay)
        return ParsedActivities(weekly = weekly, single = single, exchanges = exchanges, dailyPay = dailyPay)
            .takeIf {
                weekly.isNotEmpty() || single.isNotEmpty() ||
                    exchanges.isNotEmpty() || dailyPay.isNotEmpty()
            }
    }

    /**
     * 从全部历史里挑出本页要展示的内容。
     *
     * 周氪那套一期都没有时算配置不可用（返回 null）；单笔那套允许缺失，对应页面会提示。
     * 兑换清单在解析时已经按 type 筛过，这里再按各自的起止时间过滤一遍——
     * 磁盘缓存每次读都会重新走这里，过期条目的剔除不依赖联网。分页目录锚点不按时间过滤，
     * 兑换过期后仍能按它们认本期货币（见 [RechargeConfig.exchangeTabAnchors]）；若官方把整期
     * 兑换连锚点一起删掉，仪表盘弹层会退回按奖励道具描述认货币。
     */
    private fun pick(
        parsed: ParsedActivities,
        now: Long = System.currentTimeMillis() / 1000L,
    ): RechargeConfig? {
        val weekly = currentPeriod(parsed.weekly, now) ?: return null
        return RechargeConfig(
            weekly = weekly,
            single = currentPeriod(parsed.single, now),
            dailyPay = currentDailyPay(parsed.dailyPay, now),
            exchanges = parsed.exchanges.filter { now in it.startEpochSecond..it.endEpochSecond },
            exchangeTabAnchors = parsed.exchanges.filter { it.tab != null },
        )
    }

    private fun parsePeriod(element: Element): RechargeActivity? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val start = XmlDom.attr(element, "startTime")?.toLongOrNull() ?: return null
        val end = XmlDom.attr(element, "endTime")?.toLongOrNull() ?: return null
        val tiers = element.childElements("item").mapNotNull(::parseTier)
        if (tiers.isEmpty()) return null
        return RechargeActivity(
            id = id,
            startEpochSecond = start,
            endEpochSecond = end,
            tiers = tiers,
            // 属性名是游戏自己拼错的 acticityDesc，按原样取；
            // 里面用 `|` 分句，逐句换行在 [RechargeActivity.descriptionText] 里做。
            description = XmlDom.attr(element, "acticityDesc")?.trim()?.takeIf { it.isNotEmpty() },
        )
    }

    private fun parseTier(element: Element): RechargeTier? {
        val point = XmlDom.attr(element, "rechargePoint")?.toIntOrNull() ?: return null
        val items = element.childElements("element").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return RechargeTier(
            posId = XmlDom.attr(element, "posID")?.toIntOrNull() ?: 0,
            rechargePoint = point,
            items = items,
        )
    }

    /**
     * 解析一个 `<daily_pay>`：`startday` / `endday` 是 `yyyyMMdd` 整数，
     * 档位在 `<step>` 里，道具是 `<step>` 的直接 `<item>` 子元素（与周氪的 `<element>` 不同）。
     */
    private fun parseDailyPay(element: Element): DailyPayActivity? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val startDay = XmlDom.attr(element, "startday")?.toIntOrNull() ?: return null
        val endDay = XmlDom.attr(element, "endday")?.toIntOrNull() ?: return null
        val tiers = element.childElements("step").mapNotNull(::parseDailyPayTier)
        if (tiers.isEmpty()) return null
        return DailyPayActivity(id = id, startDay = startDay, endDay = endDay, tiers = tiers)
    }

    private fun parseDailyPayTier(element: Element): RechargeTier? {
        val point = XmlDom.attr(element, "rechargePoint")?.toIntOrNull() ?: return null
        val items = element.childElements("item").mapNotNull(::parseItem)
        if (items.isEmpty()) return null
        return RechargeTier(
            posId = XmlDom.attr(element, "posID")?.toIntOrNull() ?: 0,
            rechargePoint = point,
            items = items,
        )
    }

    /** 解析一个 `<exchange>`：need 里至少得有一项消耗，award 里那唯一一件拿不到就整条丢掉。 */
    private fun parseExchange(element: Element): ExchangeEntry? {
        val id = XmlDom.attr(element, "id")?.toIntOrNull() ?: return null
        val start = XmlDom.attr(element, "startTime")?.toLongOrNull() ?: return null
        val end = XmlDom.attr(element, "endTime")?.toLongOrNull() ?: return null
        val type = XmlDom.attr(element, "type")?.toIntOrNull() ?: return null
        val award = element.childElements("award")
            .firstOrNull()
            ?.childElements("item")
            ?.firstOrNull()
            ?.let(::parseItem)
            ?: return null
        val costs = element.childElements("need").flatMap(::parseCosts)
        if (costs.isEmpty()) return null
        return ExchangeEntry(
            id = id,
            startEpochSecond = start,
            endEpochSecond = end,
            type = type,
            // 整份配置只有 11 条目录锚点带这个属性，其余条目为 null。
            tab = XmlDom.attr(element, "exchangeTab")?.toIntOrNull(),
            count = XmlDom.attr(element, "count")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            costs = costs,
            award = award,
        )
    }

    /**
     * 解析一个 `<need>`：`<item>` 与 `<point>` 可以混排，按配置顺序收集，
     * 界面上的「A+B=C」才和游戏内一致。
     */
    private fun parseCosts(need: Element): List<ExchangeCost> {
        val nodes = need.childNodes
        return (0 until nodes.length).mapNotNull { index ->
            val child = nodes.item(index) as? Element ?: return@mapNotNull null
            when (child.tagName) {
                "item" -> parseNeedItem(child)
                "point" -> parsePoint(child)
                else -> null
            }
        }
    }

    /** 货币消耗：`type` 决定币种，`itemID` 直接拿来显示图标，`value` 是数量。 */
    private fun parsePoint(element: Element): ExchangeCost.Point? {
        val type = XmlDom.attr(element, "type")?.toIntOrNull() ?: return null
        val itemId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return null
        val value = XmlDom.attr(element, "value")?.toIntOrNull() ?: return null
        return ExchangeCost.Point(type = type, itemId = itemId, value = value)
    }

    /** 道具消耗：没有等级与有效期，数量默认 1。 */
    private fun parseNeedItem(element: Element): ExchangeCost.Item? {
        val itemId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return null
        return ExchangeCost.Item(
            itemId = itemId,
            num = XmlDom.attr(element, "num")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            bound = XmlDom.attr(element, "isBind") == "1",
        )
    }

    private fun parseItem(element: Element): RechargeItem? {
        val itemId = itemIdOf(XmlDom.attr(element, "itemID")) ?: return null
        // time 是有效期（秒），-1 表示没有；向上取整成天数，2592000 → 30 天。
        val seconds = XmlDom.attr(element, "time")?.toLongOrNull() ?: -1L
        return RechargeItem(
            itemId = itemId,
            level = XmlDom.attr(element, "level")?.toIntOrNull() ?: 0,
            num = XmlDom.attr(element, "num")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
            days = if (seconds < 0) null else ((seconds + SecondsPerDay - 1) / SecondsPerDay).toInt(),
            bound = XmlDom.attr(element, "isBind") == "1",
            sex = XmlDom.attr(element, "sex")?.toIntOrNull() ?: 0,
        )
    }

    /** 配置里的 itemID（`0x13b12630`）统一成数据包与图床用的 `x13b12630`。 */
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

    /**
     * 挑出当前这一期：取开始时间不晚于现在的最晚一期；一期都没开始时取最早的一期。
     */
    private fun currentPeriod(
        periods: List<RechargeActivity>,
        now: Long = System.currentTimeMillis() / 1000L,
    ): RechargeActivity? {
        val started = periods.filter { it.startEpochSecond <= now }
        return started.maxByOrNull { it.startEpochSecond } ?: periods.minByOrNull { it.startEpochSecond }
    }

    /**
     * 挑出今天该用的日氪期次：日期落在哪期就用哪期，都不匹配就用 `0/0` 的默认期。
     *
     * 日期按北京时间算（游戏服务器时间），与配置里 `yyyyMMdd` 的写法一致。
     */
    private fun currentDailyPay(
        periods: List<DailyPayActivity>,
        now: Long = System.currentTimeMillis() / 1000L,
    ): DailyPayActivity? {
        if (periods.isEmpty()) return null
        val today = Instant.ofEpochSecond(now).atZone(BeiJing).toLocalDate()
        val key = today.year * 10000 + today.monthValue * 100 + today.dayOfMonth
        val current = periods.firstOrNull { activity ->
            !activity.isDefault && activity.startDay <= key && key <= activity.endDay
        }
        return current ?: periods.firstOrNull { it.isDefault }
    }

    /**
     * 解析结果里引用到的全部道具 id：两套活动的全部历史期、日氪各档、兑换的需求与奖励。
     *
     * 按全量而不是本期收集：缓存会跨天 / 跨期复用，名称补丁一次扫够，
     * 之后 [pick] 挑到哪一期都不缺名字。
     */
    private fun collectItemIds(parsed: ParsedActivities): Set<String> = buildSet {
        fun addTiers(tiers: List<RechargeTier>) {
            tiers.forEach { tier -> tier.items.forEach { add(it.itemId) } }
        }
        parsed.weekly.forEach { addTiers(it.tiers) }
        parsed.single.forEach { addTiers(it.tiers) }
        parsed.dailyPay.forEach { addTiers(it.tiers) }
        parsed.exchanges.forEach { entry ->
            entry.costs.forEach { add(it.itemId) }
            add(entry.award.itemId)
        }
    }

    /**
     * 从配置包的 `card_desc.xml` 里抽出活动引用道具的名称。
     *
     * 名单在一万五千多条里只占一小撮，所以扫一遍全表、只留命中的那几条；
     * 命中后就地取 name，不建结构、不在内存里留整表。每扫 [ParseProgressInterval]
     * 条按字符偏移报一次进度：这张表五 MB，是这一步最耗时的地方。
     */
    private fun parseItemNames(
        xml: String?,
        ids: Set<String>,
        onProgress: (Float) -> Unit = {},
    ): Map<String, String> {
        if (xml.isNullOrEmpty() || ids.isEmpty()) return emptyMap()
        val result = HashMap<String, String>(ids.size * 2)
        var scanned = 0
        for (tag in CardDescItemRegex.findAll(xml)) {
            if (++scanned % ParseProgressInterval == 0) {
                onProgress(tag.range.first.toFloat() / xml.length)
            }
            val text = tag.value
            val id = IdAttrRegex.find(text)?.groupValues?.get(1)?.let(::itemIdOf) ?: continue
            if (id !in ids) continue
            val name = NameAttrRegex.find(text)?.groupValues?.get(1)
                ?.let(::decodeXmlEntities)?.trim()?.takeIf { it.isNotEmpty() }
                ?: continue
            result[id] = name
        }
        onProgress(1f)
        return result
    }

    /** 正则在属性值里拿到的实体原样保留，这里把 `&lt;` / `&#10;` 这类还原。 */
    private fun decodeXmlEntities(text: String): String {
        if ('&' !in text) return text
        return EntityRegex.replace(text) { match ->
            val body = match.groupValues[1]
            when {
                body.startsWith("#x") -> body.drop(2).toIntOrNull(16)?.toChar()?.toString() ?: match.value
                body.startsWith("#") -> body.drop(1).toIntOrNull()?.toChar()?.toString() ?: match.value
                else -> NamedEntities[body] ?: match.value
            }
        }
    }
}

/**
 * 解析结果：两套活动的全部历史期与全部兑换条目，还没按时间挑本期。
 *
 * 只在 [RechargeActivityRepository] 内部流转：解析一次，两套各挑各的，
 * 兑换清单再按有效期过滤。
 */
internal data class ParsedActivities(
    val weekly: List<RechargeActivity>,
    val single: List<RechargeActivity>,
    val exchanges: List<ExchangeEntry> = emptyList(),
    val dailyPay: List<DailyPayActivity> = emptyList(),
)
