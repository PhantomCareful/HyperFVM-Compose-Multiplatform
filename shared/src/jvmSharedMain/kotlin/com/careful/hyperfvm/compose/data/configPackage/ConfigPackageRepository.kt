package com.careful.hyperfvm.compose.data.configPackage

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.zip.ZipInputStream
import kotlin.random.Random

/**
 * 游戏配置包 `config.data` 的统一下载与缓存层。
 *
 * 假期特惠、累计充值、年活动、仪表盘的双爆 / 施肥 / 甜蜜岛等配置都能在官方加密包
 * `config.data` 里找到（`rechargeActivity.xml`、`pay_award.xml`、`new_year.xml`、
 * `animals_card.xml`、`activity.xml`、`newtask.xml`、`sweetisland.xml`、`active_egg.xml`、
 * `card_desc.xml`、`market_item.xml` 等；`dog_card.xml` 与荣誉殿堂的榜单不在包内）。各功能统一读这一份包，
 * 不再各自下载各自的明文 XML：一次 HEAD 探测就能判断整包换没换，一次下载同时带回
 * 多份配置，界面上的「更新于 …」也都以包时间为准。
 *
 * 取数顺序：
 * 1. 内存缓存（[cached]）；
 * 2. 磁盘缓存（`cache/config_package.zip`，[CacheMaxAgeMs] 内视为新鲜，不再联网）；
 * 3. 在线拉取：下载 → 解密 → 解 zip 校验 → 写盘；任何一步失败就回退旧缓存。
 *
 * 主动刷新走 [refresh]：先 HEAD 探测 `Last-Modified` / `Content-Length`，与基线相同
 * 就直接算「没变」；变了才下载，并用原始包的 SHA-256 兜底确认。配置每周四维护时
 * 才更新，这条快路径覆盖一周里的绝大多数刷新。多个功能同时刷新时用 [Mutex] 串行化，
 * 后到的一方直接看到前一方拉好的结果。
 */
object ConfigPackageRepository {

    /** 配置包地址：CDN 会把 `?随机数` 当作不同的资源，正好用来绕开缓存。 */
    private const val ConfigUrl = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/config/config.data"

    /** 解密后 zip 的磁盘缓存文件名，放在 `env.cacheDir` 下。 */
    private const val CacheName = "config_package.zip"

    /** 刷新基线与包时间：`Last-Modified`、原始包 SHA-256 与换算好的秒级时间。 */
    private const val MetaName = "config_package.meta"

    /** 磁盘缓存的保鲜期：配置一周换一次，3 小时内重复打开不必再下 1.6 MB。 */
    private const val CacheMaxAgeMs = 3 * 60 * 60 * 1000L

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private const val FailureMessage = "获取游戏配置失败，请检查网络后重试"

    /** 串行化 load / refresh：多个功能同时进页或点刷新时只下载一次。 */
    private val mutex = Mutex()

    private val _state = MutableStateFlow<ConfigPackageState?>(null)

    /** 当前内存里的包状态，供未来主界面等处订阅。 */
    val state: StateFlow<ConfigPackageState?> = _state.asStateFlow()

    fun cached(): ConfigPackageState.Ready? = _state.value as? ConfigPackageState.Ready

    /**
     * 只取内存 / 磁盘缓存里的包，不联网：启动阶段用它给同步判断提供包时间。
     *
     * 磁盘上有旧缓存也返回（[ConfigPackageState.Ready.stale] 保持原样），
     * 是否联网刷新交给 [load] / [refresh]。
     */
    fun peek(env: AppEnv): ConfigPackageState.Ready? {
        cached()?.let { return it }
        val disk = readDisk(env) ?: return null
        // 只填空：并发的 load 可能已经放进了下载好的新包，不能把旧盘覆盖回去。
        _state.compareAndSet(null, disk)
        return cached() ?: disk
    }

    /**
     * 首次取数：内存 → 新鲜磁盘缓存 → 在线拉取 → 旧磁盘缓存。
     *
     * 只有连磁盘缓存都没有时才返回 [ConfigPackageState.Failed]。
     */
    suspend fun load(env: AppEnv): ConfigPackageState = withContext(Dispatchers.IO) {
        cached()?.let { return@withContext it }
        mutex.withLock {
            cached()?.let { return@withLock it }
            val disk = readDisk(env)
            if (disk != null && !disk.stale) {
                _state.value = disk
                return@withLock disk
            }
            val online = fetch(env)
            when {
                online != null -> {
                    _state.value = online
                    online
                }

                disk != null -> {
                    _state.value = disk
                    disk
                }

                else -> ConfigPackageState.Failed(FailureMessage)
            }
        }
    }

    /**
     * 主动刷新：先探版本，确认换包才下载正文。
     *
     * 没变时也把 [ConfigPackageState.Ready.stale] 清掉：本次确实确认过服务器上的
     * 配置与手里一致。失败时内存里那份不改，只在返回值里带上旧数据。
     */
    suspend fun refresh(env: AppEnv): ConfigPackageRefreshResult = withContext(Dispatchers.IO) {
        mutex.withLock {
            val current = cached() ?: readDisk(env)?.also { _state.value = it }
            val meta = readMeta(env)
            if (current != null && meta?.lastModified != null) {
                val probe = probe()
                if (probe != null && probe.matches(meta)) {
                    val fresh = current.copy(stale = false)
                    _state.value = fresh
                    return@withLock ConfigPackageRefreshResult.Unchanged(fresh)
                }
            }
            when (val outcome = download(if (current != null) meta?.lastModified else null)) {
                DownloadOutcome.NotModified -> {
                    val ready = current ?: return@withLock ConfigPackageRefreshResult.Failed(null)
                    val fresh = ready.copy(stale = false)
                    _state.value = fresh
                    ConfigPackageRefreshResult.Unchanged(fresh)
                }

                is DownloadOutcome.Fetched -> {
                    val digest = sha256(outcome.body)
                    if (current != null && meta != null && meta.sha256 == digest) {
                        // 包一模一样：可能只是服务器重传导致 Last-Modified 变了，基线跟着更新，
                        // 包内容与各功能的解析结果都保持原样。
                        val updatedAt = parseHttpDateSeconds(outcome.lastModified)
                            ?: current.updatedAtEpochSecond
                        writeMeta(
                            env,
                            PackageMeta(outcome.lastModified, digest, updatedAt, outcome.body.size.toLong()),
                        )
                        val fresh = current.copy(updatedAtEpochSecond = updatedAt, stale = false)
                        _state.value = fresh
                        ConfigPackageRefreshResult.Unchanged(fresh)
                    } else {
                        val ready = complete(env, outcome.body, outcome.lastModified, digest)
                        if (ready != null) {
                            _state.value = ready
                            ConfigPackageRefreshResult.Updated(ready)
                        } else {
                            // 包变了但解密 / 解压失败：内存与磁盘都保持旧数据，基线也不推进。
                            ConfigPackageRefreshResult.Failed(current)
                        }
                    }
                }

                DownloadOutcome.Failed -> ConfigPackageRefreshResult.Failed(current)
            }
        }
    }

    /** 取包里的一个 XML 条目；条目不存在或状态不是 Ready 时返回 null。 */
    fun entry(state: ConfigPackageState?, name: String): String? =
        (state as? ConfigPackageState.Ready)?.packageData?.readEntry(name)

    /** 无条件下载 → 解密 → 解包校验 → 写缓存；任何一步失败返回 null。 */
    private fun fetch(env: AppEnv): ConfigPackageState.Ready? {
        val outcome = download(null)
        return when (outcome) {
            is DownloadOutcome.Fetched -> complete(env, outcome.body, outcome.lastModified, sha256(outcome.body))
            else -> null
        }
    }

    /** 解密 → 解包 → 校验 → 写盘，一次做完；任何一步失败返回 null（不写盘、不推进基线）。 */
    private fun complete(
        env: AppEnv,
        packageBytes: ByteArray,
        lastModified: String?,
        digest: String,
    ): ConfigPackageState.Ready? {
        val plain = ConfigPackageCipher.decrypt(packageBytes) ?: return null
        if (!isUsableZip(plain)) return null
        val fetchedAt = System.currentTimeMillis() / 1000L
        val updatedAt = parseHttpDateSeconds(lastModified) ?: fetchedAt
        writeDisk(
            env,
            plain,
            PackageMeta(lastModified, digest, updatedAt, packageBytes.size.toLong()),
        )
        return ConfigPackageState.Ready(
            packageData = ConfigPackage(plain),
            fetchedAtEpochSecond = fetchedAt,
            updatedAtEpochSecond = updatedAt,
            stale = false,
        )
    }

    /** 解压一遍确认拿到的是合法 zip（至少有一个条目），避免把坏包写进缓存。 */
    private fun isUsableZip(bytes: ByteArray): Boolean = runCatching {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            zip.nextEntry != null
        }
    }.getOrDefault(false)

    /**
     * 只看响应头的版本探测：HEAD 会如实带回 `Last-Modified` 与 `Content-Length`，
     * 用它们判断换没换包。
     *
     * 失败（不支持 HEAD、断网、状态码不对）返回 null，调用方落回完整下载。
     */
    private fun probe(): Probe? = try {
        val connection = URI.create("$ConfigUrl?${Random.nextInt(1, 1_000_000_000)}")
            .toURL()
            .openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = "HEAD"
            connection.setRequestProperty("Accept", "*/*")
            // CDN 只放行普通浏览器的 UA。
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            if (connection.responseCode in 200..299) {
                Probe(
                    lastModified = connection.getHeaderField("Last-Modified"),
                    contentLength = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: -1L,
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

    /**
     * 下载配置包：[ifModifiedSince] 非空时带上条件头，服务器可答 304。
     *
     * URL 仍带随机数破 CDN 缓存——那份缓存把 `max-age` 设成了十年，不带随机数会一直命旧包。
     */
    private fun download(ifModifiedSince: String?): DownloadOutcome = try {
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
            ifModifiedSince?.let { connection.setRequestProperty("If-Modified-Since", it) }
            when {
                connection.responseCode == HttpURLConnection.HTTP_NOT_MODIFIED -> DownloadOutcome.NotModified
                connection.responseCode in 200..299 -> DownloadOutcome.Fetched(
                    body = connection.inputStream.use { it.readBytes() },
                    lastModified = connection.getHeaderField("Last-Modified"),
                )
                else -> DownloadOutcome.Failed
            }
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        DownloadOutcome.Failed
    }

    private fun cacheFile(env: AppEnv): File = File(env.cacheDir, CacheName)

    private fun metaFile(env: AppEnv): File = File(env.cacheDir, MetaName)

    /**
     * 读磁盘缓存；文件缺失、不是合法 zip 都当作没有缓存。
     *
     * 超过 [CacheMaxAgeMs] 仍然可用，只是标记为 stale。包时间取自 meta；
     * 旧版本没有 meta 时退回文件修改时间。
     */
    private fun readDisk(env: AppEnv): ConfigPackageState.Ready? {
        val file = cacheFile(env)
        val bytes = runCatching { file.readBytes() }.getOrNull()
            ?.takeIf { it.isNotEmpty() && isUsableZip(it) }
            ?: return null
        val fetchedAt = file.lastModified() / 1000L
        val fresh = System.currentTimeMillis() - file.lastModified() <= CacheMaxAgeMs
        val meta = readMeta(env)
        return ConfigPackageState.Ready(
            packageData = ConfigPackage(bytes),
            fetchedAtEpochSecond = fetchedAt,
            updatedAtEpochSecond = meta?.updatedAtEpochSecond?.takeIf { it > 0L } ?: fetchedAt,
            stale = !fresh,
        )
    }

    /** 写磁盘缓存：zip 与刷新基线一起写；基线放在最后写。 */
    private fun writeDisk(env: AppEnv, zip: ByteArray, meta: PackageMeta) {
        writeFileAtomically(cacheFile(env), zip)
        writeMeta(env, meta)
    }

    private fun writeMeta(env: AppEnv, meta: PackageMeta) {
        writeFileAtomically(metaFile(env), meta.toText().toByteArray(Charsets.UTF_8))
    }

    /** 读刷新基线：一行一条 `key=value`，缺少哈希就当没有基线。 */
    private fun readMeta(env: AppEnv): PackageMeta? {
        val body = runCatching { metaFile(env).readText() }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: return null
        val values = body.lineSequence().mapNotNull { line ->
            val separator = line.indexOf('=')
            if (separator <= 0) null else line.substring(0, separator) to line.substring(separator + 1)
        }.toMap()
        val digest = values["sha256"]?.takeIf { it.isNotBlank() } ?: return null
        return PackageMeta(
            lastModified = values["lastModified"]?.takeIf { it.isNotBlank() },
            sha256 = digest,
            updatedAtEpochSecond = values["updatedAt"]?.toLongOrNull() ?: 0L,
            contentLength = values["contentLength"]?.toLongOrNull() ?: 0L,
        )
    }

    /** 原子写文件：先写临时文件再改名，写一半被杀掉不会留下半个文件。 */
    private fun writeFileAtomically(target: File, body: ByteArray) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            temp.writeBytes(body)
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
    }

    /** 原始（未解密）包的 SHA-256：用来在下载后判断内容有没有真的变。 */
    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return buildString(digest.size * 2) {
            digest.forEach { append((it.toInt() and 0xFF).toString(16).padStart(2, '0')) }
        }
    }

    /** 响应头 `Last-Modified`（RFC 1123）→ 秒级时间戳；格式不认时返回 null。 */
    private fun parseHttpDateSeconds(value: String?): Long? {
        val text = value?.takeIf { it.isNotBlank() } ?: return null
        return runCatching {
            ZonedDateTime.parse(text, DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond()
        }.getOrNull()
    }

    /** 一次下载的结果：304、拿到正文、或彻底失败。 */
    private sealed interface DownloadOutcome {

        /** 条件请求命中：服务器上的配置与基线一致，正文为空。 */
        data object NotModified : DownloadOutcome

        /** 拿到了完整正文；[lastModified] 是响应头里的版本标记。 */
        class Fetched(val body: ByteArray, val lastModified: String?) : DownloadOutcome

        /** 网络失败或状态码不对。 */
        data object Failed : DownloadOutcome
    }

    /**
     * 刷新基线：上次成功解析的那份包的版本与哈希。
     *
     * [lastModified] 原样保留服务器给的字符串，HEAD 探测与条件请求都拿它比对；
     * [updatedAtEpochSecond] 是它换算出的秒级时间，供界面显示「更新于 …」；
     * [contentLength] 再给它加一道保险：同一秒内重传、时间戳没变时长度也常会变。
     */
    private class PackageMeta(
        val lastModified: String?,
        val sha256: String,
        val updatedAtEpochSecond: Long,
        val contentLength: Long = 0L,
    ) {
        fun toText(): String = buildString {
            append("sha256=").append(sha256).append('\n')
            lastModified?.let { append("lastModified=").append(it).append('\n') }
            append("updatedAt=").append(updatedAtEpochSecond).append('\n')
            if (contentLength > 0L) append("contentLength=").append(contentLength).append('\n')
        }
    }

    /** HEAD 探测到的版本标记：与基线对得上就说明服务器上的包没换。 */
    private class Probe(val lastModified: String?, val contentLength: Long) {

        fun matches(meta: PackageMeta): Boolean {
            if (lastModified == null || lastModified != meta.lastModified) return false
            // 老基线没存长度、或响应头没给长度时，只看时间戳。
            if (meta.contentLength <= 0L || contentLength <= 0L) return true
            return contentLength == meta.contentLength
        }
    }
}

/** 配置包的加载结果。 */
sealed interface ConfigPackageState {

    /** 包已解密可用：[packageData] 按条目名取 XML。 */
    data class Ready(
        internal val packageData: ConfigPackage,
        val fetchedAtEpochSecond: Long,
        /** 包在服务器上的更新时间（`Last-Modified`），界面「更新于 …」统一用它。 */
        val updatedAtEpochSecond: Long,
        /** 超过保鲜期、还没联网核对过的旧缓存。 */
        val stale: Boolean,
    ) : ConfigPackageState

    /** 连旧缓存都没有：等网络恢复后重试。 */
    data class Failed(val message: String) : ConfigPackageState
}

/**
 * 解密后的配置包：zip 字节常驻内存（约 1.6 MB），条目按需读取并缓存。
 *
 * 各功能只取自己关心的 XML（假期特惠、累计充值、年活动等），不必整包解压到内存。
 */
class ConfigPackage(private val bytes: ByteArray) {

    /**
     * 已读过的条目：`null` 也缓存，避免同一份缺失条目反复扫包。
     *
     * 只缓存小条目（≤ [CacheLimit] 字符）：`card_desc.xml` 这类 5 MB 级配置解码成
     * String 要占十倍字节，而它们每次换包才需要重读一次，不值得常驻内存。
     */
    private val entries = HashMap<String, String?>()

    /** 包内条目名（只取文件名部分），[contains] 首次调用时扫一遍。 */
    private var names: Set<String>? = null

    /**
     * 包里有没有这个条目：只扫条目名，不解码正文。
     *
     * 用于判断某份配置在不在包里（[GameConfigSource] 据此判断能不能读到）；
     * 扫描结果缓存，之后是 O(1)。
     */
    @Synchronized
    fun contains(name: String): Boolean {
        names?.let { return name in it }
        val found = HashSet<String>()
        runCatching {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    found += entry.name.substringAfterLast('/')
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        }
        names = found
        return name in found
    }

    /** 按文件名（忽略 zip 内的子目录）读一个 XML 条目，不存在时返回 null。 */
    @Synchronized
    fun readEntry(name: String): String? {
        if (entries.containsKey(name)) return entries[name]
        val text = runCatching {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                var found: String? = null
                while (entry != null) {
                    if (entry.name.substringAfterLast('/') == name) {
                        found = zip.readBytes().toString(Charsets.UTF_8)
                        zip.closeEntry()
                        break
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
                found
            }
        }.getOrNull()
        if (text == null || text.length <= CacheLimit) entries[name] = text
        return text
    }

    private companion object {

        /** 条目缓存的字符数上限：约 1 MB 文本，覆盖除 card_desc 以外的所有条目。 */
        const val CacheLimit = 1_000_000
    }
}

/** 一次刷新的结果：没变、换包了、或失败（可能带回旧数据）。 */
sealed interface ConfigPackageRefreshResult {

    data class Unchanged(val state: ConfigPackageState.Ready) : ConfigPackageRefreshResult

    data class Updated(val state: ConfigPackageState.Ready) : ConfigPackageRefreshResult

    data class Failed(val fallback: ConfigPackageState.Ready?) : ConfigPackageRefreshResult
}
