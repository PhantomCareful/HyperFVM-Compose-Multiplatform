package com.careful.hyperfvm.compose.data.newYear

import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * 「X年活动」的数据源：游戏配置里的 `new_year.xml`。
 *
 * 与累计充值同一套做法：这份配置是一个独立 XML，可以直接按文件名请求，
 * 不必绕道下载并解密配置包。整份文件里有六块，这里只取两块：
 * - `<Popularity>`：年度声望奖励，档位在 `<YearAward>` 下；
 * - `<limit_reward>`：限时送礼（百万消费），`<award>` 是三个大档位、
 *   每个 `<step>` 是一小档。
 *
 * 取数顺序：内存 → 新鲜磁盘缓存（`cache/new_year.xml`，[CacheMaxAgeMs] 内视为
 * 新鲜）→ 在线拉取 → 旧磁盘缓存；只有连缓存都没有时才返回失败。
 * 目录页的刷新按钮走 [refresh]，无条件下载一次（文件不到 50 KB，不必先探版本）。
 */
object NewYearRepository {

    /** 配置地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/new_year.xml"

    /** 磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "new_year.xml"

    /** 与缓存配套的元信息文件：记下服务端给的更新时间，重启后摘要才能还原它。 */
    private const val MetaName = "new_year.xml.meta"

    /**
     * 磁盘缓存的保鲜期：3 小时内重复打开不必再联网。
     *
     * 限时送礼换波（约两周一次）与声望换年都在维护后由目录页的刷新按钮兜住，
     * 这里只防止来回进出二级页时反复下载。
     */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取年活动配置失败，请检查网络后重试"

    private val _state = MutableStateFlow<NewYearState.Ready?>(null)

    /** 当前手里的配置：目录页与两个二级页都读这一份，刷新成功后一起换新。 */
    val state: StateFlow<NewYearState.Ready?> = _state.asStateFlow()

    fun cached(): NewYearState.Ready? = _state.value

    /**
     * 首次取数：内存（未过期）→ 新鲜磁盘缓存 → 在线拉取 → 旧磁盘缓存。
     *
     * 只有连磁盘缓存都没有时才返回 [NewYearState.Failed]。
     */
    suspend fun load(env: AppEnv): NewYearState = withContext(Dispatchers.IO) {
        val memory = _state.value
        if (memory != null && !memory.expired()) return@withContext memory
        val disk = readDisk(env)
        if (disk != null && !disk.expired()) {
            _state.value = disk
            return@withContext disk
        }
        val online = fetch(env)
        when {
            online != null -> {
                _state.value = online
                online
            }

            // 联网失败：手里那份旧数据继续用，只是不再新鲜。
            memory != null -> memory
            disk != null -> {
                _state.value = disk
                disk
            }

            else -> NewYearState.Failed(FailureMessage)
        }
    }

    /** 主动刷新：无条件下载并解析；失败时回退手里的旧数据。 */
    suspend fun refresh(env: AppEnv): NewYearState = withContext(Dispatchers.IO) {
        val online = fetch(env)
        if (online != null) {
            _state.value = online
            online
        } else {
            _state.value ?: readDisk(env)?.also { _state.value = it } ?: NewYearState.Failed(FailureMessage)
        }
    }

    /** 缓存是否过了保鲜期；[NewYearState.Ready.config] 的时间戳是秒级。 */
    private fun NewYearState.Ready.expired(now: Long = System.currentTimeMillis() / 1000L): Boolean =
        now - config.fetchedAtEpochSecond >= CacheMaxAgeMs / 1000L

    /** 下载 → 解析 → 写盘；任何一步失败返回 null（不写盘，旧缓存原样保留）。 */
    private fun fetch(env: AppEnv): NewYearState.Ready? {
        val downloaded = download() ?: return null
        val parsed = parse(downloaded.body) ?: return null
        val fetchedAt = System.currentTimeMillis() / 1000L
        val updatedAt = parseHttpDateSeconds(downloaded.lastModified) ?: fetchedAt
        if (!writeFileAtomically(cacheFile(env), downloaded.body)) return null
        // 服务端更新时间另存一份：缓存文件的修改时间只表示「什么时候取到」，
        // 重启后靠它才能还原「更新于 …」，而不是拿本机时间冒充服务器时间。
        writeMeta(env, updatedAt)
        return NewYearState.Ready(
            parsed.copy(
                fetchedAtEpochSecond = fetchedAt,
                updatedAtEpochSecond = updatedAt,
            ),
        )
    }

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
            timeText = XmlDom.attr(element, "stime")?.takeIf { it.isNotBlank() },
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

    private fun cacheFile(env: AppEnv): File = File(env.cacheDir, CacheName)

    private fun metaFile(env: AppEnv): File = File(env.cacheDir, MetaName)

    /** 读磁盘缓存；文件缺失或解析不出任何一块都当作没有缓存。 */
    private fun readDisk(env: AppEnv): NewYearState.Ready? {
        val file = cacheFile(env)
        val body = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
        val config = parse(body) ?: return null
        // 缓存文件的修改时间就是上次成功拉取并写盘的时刻。
        val fetchedAt = file.lastModified() / 1000L
        val updatedAt = readMeta(env)
        return NewYearState.Ready(
            config.copy(
                // 没有元信息的旧缓存不知道服务端更新时间，当作不新鲜，
                // 让下一次加载顺手补上；联网失败时它仍然能兜底展示。
                fetchedAtEpochSecond = if (updatedAt != null) fetchedAt else 0L,
                updatedAtEpochSecond = updatedAt ?: fetchedAt,
            ),
        )
    }

    /** 记下配置在服务器上的更新时间；写失败不影响正文缓存，读回时退回写盘时间。 */
    private fun writeMeta(env: AppEnv, updatedAtEpochSecond: Long) {
        writeFileAtomically(metaFile(env), "updatedAt=$updatedAtEpochSecond\n")
    }

    /** 读回服务端的更新时间（秒）；文件缺失或内容不认时返回 null。 */
    private fun readMeta(env: AppEnv): Long? {
        val body = runCatching { metaFile(env).readText() }.getOrNull() ?: return null
        return body.lineSequence()
            .firstOrNull { it.startsWith("updatedAt=") }
            ?.substringAfter('=')
            ?.toLongOrNull()
            ?.takeIf { it > 0L }
    }

    /** 原子写文件：先写临时文件再改名，写一半被杀掉不会留下半个文件。 */
    private fun writeFileAtomically(target: File, body: String): Boolean {
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            temp.writeText(body)
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
        return written
    }

    /**
     * 下载配置正文。URL 带随机数破 CDN 缓存——那份缓存把 `max-age` 设成了十年，
     * 不带随机数会一直命旧配置。
     */
    private fun download(): Downloaded? = try {
        val connection = URI.create("$ConfigUrl?${Random.nextInt(1, 1_000_000_000)}")
            .toURL()
            .openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "*/*")
            // CDN 只放行普通浏览器的 UA。
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            if (connection.responseCode in 200..299) {
                Downloaded(
                    body = connection.inputStream.use { it.readBytes() }.toString(Charsets.UTF_8),
                    lastModified = connection.getHeaderField("Last-Modified"),
                )
            } else {
                null
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }

    /** 一次下载的结果：正文与响应头里的版本标记。 */
    private class Downloaded(val body: String, val lastModified: String?)

    /** 响应头 `Last-Modified`（RFC 1123）→ 秒级时间戳；格式不认时返回 null。 */
    private fun parseHttpDateSeconds(value: String?): Long? {
        val text = value?.takeIf { it.isNotBlank() } ?: return null
        return runCatching {
            ZonedDateTime.parse(text, DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond()
        }.getOrNull()
    }
}

/** 配置提示里的行内标签（`<font …>` 一类），只用于把富文本还原成纯文本。 */
private val InlineTagRegex = Regex("<[^>]*>")
