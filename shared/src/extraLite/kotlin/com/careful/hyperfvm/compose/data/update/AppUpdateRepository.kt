package com.careful.hyperfvm.compose.data.update

import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.UpdateApkSink
import com.careful.hyperfvm.compose.platform.formatAppVersion
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/**
 * 云端发布的最新 App 版本信息，来自仓库 `Update/hyperfvm_app_update.json`。
 *
 * 更新日志里的图片相对路径同样以 `Update/` 为基准，见
 * [AppUpdateRepository.resolveUpdateImageUrl]。
 */
data class AppUpdateInfo(
    /** 版本名，不含前导 `v`，如 `1.0.0`。 */
    val versionName: String,
    /** 版本号（递增整数），如 `2027010101`。 */
    val versionCode: Long,
    /**
     * 更新日志（Markdown），按 `## ` 小节拆成不同 Card 展示。
     *
     * JSON 里 `LatestUpdateLog` 支持三种写法：
     * 1. http(s) 链接：指向仓库里的文本文件（如 `Update/update_log.txt`），下载后作为更新日志；
     * 2. 字符串数组：每个元素一行，用换行拼接；
     * 3. 普通字符串：换行用 `\n`。
     */
    val updateLog: String,
    /** 安装包直链，点「立即下载」时使用。 */
    val updateUrl: String,
    /** 网盘分享链接，点「网盘下载」时交给外部浏览器。 */
    val netdiskUrl: String,
) {
    /** 顶栏副标题 / 关于页展示的完整版本号，如 `v1.0.0(2027010101) | Release`。 */
    val displayVersion: String get() = formatAppVersion(versionName, versionCode)
}

/**
 * App 自更新的下载状态，界面按钮据此切换文案与点击行为。
 */
sealed interface AppUpdateDownloadState {

    /** 还没开始下载，按钮显示「立即下载」。 */
    data object Idle : AppUpdateDownloadState

    /** 已发起请求、还没拿到响应头，按钮显示「正在获取」且不可点。 */
    data object Fetching : AppUpdateDownloadState

    /** 正在接收安装包，[percent] 为 0..100，按钮显示「已下载X%」且不可点。 */
    data class Downloading(val percent: Int) : AppUpdateDownloadState

    /**
     * 安装包已下载到用户下载目录（Android 落公共 `Download/HyperFVM`），按钮显示「点击安装」。
     *
     * [handle] 是后续校验与调起系统安装器用的句柄（Android 是 MediaStore 的 content:// Uri）。
     */
    data class Downloaded(val handle: String) : AppUpdateDownloadState

    /** 下载失败，[log] 是给用户截图反馈的失败日志，按钮显示「下载失败」。 */
    data class Failed(val log: String) : AppUpdateDownloadState

    /** 下载任务是否还在进行（获取中 / 接收中）；前台服务与点通知撤通知都按它判断。 */
    val isActive: Boolean get() = this is Fetching || this is Downloading
}

/**
 * App 自更新仓储：检查新版本、下载安装包并记录失败日志。
 *
 * 版本信息来自仓库 `Update` 目录下的 JSON 文件（字段：`LatestVersionName`、
 * `LatestVersionCode`、`LatestUpdateLog`、`LatestUpdateUrl`、`NetdiskUrl`）；
 * `LatestUpdateLog` 可以直接放更新日志文本，也可以放单独存放的更新日志文件链接
 * （如 `Update/update_log.txt`，写多行不需要转义）；更新日志里的图片也放在同一个
 * `Update` 目录下。
 *
 * Android 端安装包经 [AppEnv.openUpdateApkSink] 下载到公共 `Download/HyperFVM`
 * （MediaStore），方便用户在文件管理器里自行管理；下载过程由
 * [AppEnv.startAppUpdateDownloadService] 拉起的前台服务挂 Live Update 实时进度通知。
 * 下载走进程级协程：离开更新页、切到其它页面都不打断下载；页面重新进入时
 * 通过 [syncDownloaded] 发现公共下载目录里已有目标版本的完整安装包就恢复成「点击安装」。
 * 这段仅 Android 用（Windows 走浏览器下载，直接落到系统下载文件夹，见 AppUpdateScreen）。
 * 两端检查更新共用同一套流程，只是版本 JSON 按平台分开存放：
 * Android 读 `hyperfvm_app_android_update.json`，Windows 读 `hyperfvm_app_windows_update.json`。
 */
object AppUpdateRepository {

    /** `Update/` 目录的主域名 raw 地址：版本 JSON 与更新日志图片都以它为基准。 */
    const val UpdateBaseUrl =
        "https://raw.giteeusercontent.com/phantom-careful/hyper-fvm-updater/raw/main/Update/"

    /** 同一仓库的备用 raw 域名：主域名被 CDN 拦截时退到这里。 */
    private const val UpdateBaseUrlFallback =
        "https://gitee.com/phantom-careful/hyper-fvm-updater/raw/main/Update/"

    /** 各平台的版本信息文件名：Android 与 Windows 的安装包、下载链接完全不同，各自一份 JSON。 */
    private const val AndroidUpdateJsonName = "hyperfvm_app_android_update.json"
    private const val WindowsUpdateJsonName = "hyperfvm_app_windows_update.json"

    /** 当前平台的版本信息 JSON 地址。 */
    private val UpdateJsonUrl = UpdateBaseUrl + updateJsonName()

    /** 当前平台的版本信息 JSON 的备用地址。 */
    private val UpdateJsonUrlFallback = UpdateBaseUrlFallback + updateJsonName()

    private fun updateJsonName(): String =
        if (isDesktopPlatform) WindowsUpdateJsonName else AndroidUpdateJsonName

    private const val ConnectTimeoutMs = 15_000
    private const val ReadTimeoutMs = 60_000
    private const val DownloadReadTimeoutMs = 30_000

    private val _info = MutableStateFlow<AppUpdateInfo?>(null)

    /** 云端最新版本信息；没有新版本、尚未检查或检查失败时为 null。 */
    val info: StateFlow<AppUpdateInfo?> = _info.asStateFlow()

    private val _downloadState = MutableStateFlow<AppUpdateDownloadState>(AppUpdateDownloadState.Idle)

    /** 当前下载状态。 */
    val downloadState: StateFlow<AppUpdateDownloadState> = _downloadState.asStateFlow()

    /** 下载与检查都放在进程级作用域：离开页面不打断下载。 */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val mutex = Mutex()

    /** 当前这一轮下载；还在跑时重复点「立即下载」只跑一次。 */
    @Volatile
    private var downloadJob: Job? = null

    /** 目标版本安装包在用户下载目录里的文件名。 */
    private fun apkFileName(versionCode: Long): String = "HyperFVM-$versionCode.apk"

    /**
     * 把更新日志里的图片地址补全：http(s) 绝对地址原样返回，相对路径拼到 `Update/` 基准上。
     */
    fun resolveUpdateImageUrl(src: String): String {
        val trimmed = src.trim()
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return trimmed
        }
        return UpdateBaseUrl + trimmed.removePrefix("./").trimStart('/')
    }

    /** 主域名地址的备用地址（换到 gitee.com 的 raw 路径）；不是主域名地址时返回 null。 */
    fun fallbackUpdateUrl(url: String): String? {
        if (!url.startsWith(UpdateBaseUrl)) return null
        return UpdateBaseUrlFallback + url.removePrefix(UpdateBaseUrl)
    }

    /**
     * 检查云端是否发布了比本地更新的 App，供仪表盘的更新提示卡使用。
     *
     * 只比版本号：JSON 里的 `LatestVersionCode` 大于本地 versionCode 就记住新版本信息。
     * 网络或解析失败原样抛出，由调用方决定要不要保留上一次的结果。
     *
     * @return 是否有新版本
     */
    suspend fun check(env: AppEnv): Boolean = withContext(Dispatchers.IO) {
        val remote = fetchInfo()
        val newer = remote.versionCode > env.appVersionCode
        _info.value = if (newer) remote else null
        newer
    }

    /**
     * 直接拉取一次版本信息并写入 [info]（进入更新页时的兜底：从通知等入口直接进页、
     * 内存里还没有结果时用）。失败返回 false。
     */
    suspend fun load(env: AppEnv): Boolean = withContext(Dispatchers.IO) {
        val remote = try {
            fetchInfo()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return@withContext false
        }
        _info.value = remote
        true
    }

    /**
     * 进入更新页时同步一次已下载结果：本地已有目标版本的完整安装包，
     * 且当前不在下载中，就把状态恢复成「点击安装」（离开页面再回来不用重下）。
     */
    suspend fun syncDownloaded(env: AppEnv, info: AppUpdateInfo) = withContext(Dispatchers.IO) {
        if (_downloadState.value !is AppUpdateDownloadState.Idle) return@withContext
        val handle = env.findUpdateApk(apkFileName(info.versionCode)) ?: return@withContext
        _downloadState.value = AppUpdateDownloadState.Downloaded(handle)
    }

    /** 安装时发现文件已被清理：退回空闲态，让用户重新下载。 */
    fun resetToIdle() {
        val state = _downloadState.value
        if (state is AppUpdateDownloadState.Downloaded || state is AppUpdateDownloadState.Failed) {
            _downloadState.value = AppUpdateDownloadState.Idle
        }
    }

    /** 开始下载安装包；正在下载或已有完整安装包时忽略。 */
    fun startDownload(env: AppEnv, info: AppUpdateInfo) {
        if (downloadJob?.isActive == true) return
        when (val current = _downloadState.value) {
            AppUpdateDownloadState.Fetching, is AppUpdateDownloadState.Downloading -> return
            is AppUpdateDownloadState.Downloaded -> if (env.isUpdateApkAvailable(current.handle)) return
            else -> Unit
        }
        // 先同步切到「正在获取」，按钮立刻禁用，避免连点重复触发；
        // 再拉起前台服务挂 Live Update 通知，服务会立刻按当前状态发出进度通知。
        _downloadState.value = AppUpdateDownloadState.Fetching
        env.startAppUpdateDownloadService()
        downloadJob = scope.launch {
            mutex.withLock { downloadLocked(env, info) }
        }
    }

    /** 失败后重试：清掉失败态再按正常流程下载一轮。 */
    fun retry(env: AppEnv, info: AppUpdateInfo) {
        if (downloadJob?.isActive == true) return
        when (_downloadState.value) {
            AppUpdateDownloadState.Fetching, is AppUpdateDownloadState.Downloading -> return
            else -> Unit
        }
        _downloadState.value = AppUpdateDownloadState.Idle
        startDownload(env, info)
    }

    // ==================== 版本文件 ====================

    private fun fetchInfo(): AppUpdateInfo {
        var lastError: Exception? = null
        for (url in listOf(UpdateJsonUrl, UpdateJsonUrlFallback)) {
            try {
                val json = JSONObject(downloadText(withCacheBuster(url)))
                val versionName = json.optString("LatestVersionName").trim()
                val versionCode = json.optLong("LatestVersionCode")
                val updateLog = fetchUpdateLog(json)
                val updateUrl = json.optString("LatestUpdateUrl").trim()
                val netdiskUrl = json.optString("NetdiskUrl").trim()
                if (versionName.isEmpty() || versionCode <= 0L) error("版本信息不完整")
                return AppUpdateInfo(
                    versionName = versionName,
                    versionCode = versionCode,
                    updateLog = updateLog,
                    updateUrl = updateUrl,
                    netdiskUrl = netdiskUrl,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("版本信息获取失败")
    }

    /**
     * 读取更新日志：`LatestUpdateLog` 为 http(s) 链接时先下载链接指向的文本
     * （更新日志单独放在仓库 `Update/update_log.txt` 等文件里）；否则保留字符串 / 字符串数组的支持。
     *
     * 数组里每个元素是一行，用换行拼接；数组元素为 null 时按空行处理。
     */
    private fun fetchUpdateLog(json: JSONObject): String {
        val raw = json.opt("LatestUpdateLog")
        if (raw == null || raw == JSONObject.NULL) return ""
        if (raw is String) {
            val trimmed = raw.trim()
            if (isRemoteUrl(trimmed)) return downloadUpdateLog(trimmed)
            return raw
        }
        if (raw !is JSONArray) return raw.toString()
        return buildString {
            for (index in 0 until raw.length()) {
                if (index > 0) append('\n')
                append(raw.optString(index))
            }
        }
    }

    /** 下载独立存放的更新日志文本：主域名失败自动退回 gitee.com 的 raw 地址。 */
    private fun downloadUpdateLog(url: String): String {
        var lastError: Exception? = null
        for (candidate in listOfNotNull(url, fallbackUpdateUrl(url))) {
            try {
                return downloadText(withCacheBuster(candidate))
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("更新日志获取失败")
    }

    private fun isRemoteUrl(text: String): Boolean =
        text.startsWith("http://", ignoreCase = true) || text.startsWith("https://", ignoreCase = true)

    /** raw.giteeusercontent 与 gitee.com/raw 都有 CDN 缓存，版本文件与安装包都带时间戳拿最新。 */
    private fun withCacheBuster(url: String): String {
        val separator = if (url.contains('?')) '&' else '?'
        return "$url${separator}t=${System.currentTimeMillis()}"
    }

    private fun downloadText(url: String): String {
        val connection = open(url, ReadTimeoutMs)
        try {
            if (connection.responseCode !in 200..299) {
                error("版本信息获取失败，请检查网络后重试（HTTP ${connection.responseCode}）")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    // ==================== 下载安装包 ====================

    /**
     * 真正的下载流程：连接 → 读响应头 → 流式写入下载目录 → 提交。
     *
     * 安装包经 [AppEnv.openUpdateApkSink] 边收边写（Android 落公共 `Download/HyperFVM`，
     * 写完提交前文件管理器里看不到半成品）。
     * 任何异常都收敛成 [AppUpdateDownloadState.Failed] 并带上给用户截图的日志，
     * 不向协程外抛；中途失败 / 取消会撤掉半成品，不会留下半个安装包。
     */
    private fun downloadLocked(env: AppEnv, info: AppUpdateInfo) {
        val log = DownloadLog()
        val startedAt = System.currentTimeMillis()
        log.line("开始下载 App 更新")
        log.line("版本：${info.displayVersion}")
        val url = info.updateUrl.trim()
        log.line("下载地址：${url.ifEmpty { "（空）" }}")
        var sink: UpdateApkSink? = null
        var connection: HttpURLConnection? = null
        try {
            if (url.isEmpty()) error("更新信息里没有下载地址")
            val target = env.openUpdateApkSink(apkFileName(info.versionCode))
                ?: error("当前平台不支持应用内下载")
            sink = target
            log.line("保存位置：${target.displayPath}")
            connection = open(withCacheBuster(url), DownloadReadTimeoutMs)
            val code = connection.responseCode
            log.line("HTTP 状态码：$code")
            if (code !in 200..299) error("下载失败（HTTP $code）")
            val total = connection.contentLengthLong.takeIf { it > 0L } ?: 0L
            log.line("文件大小：${if (total > 0L) formatBytes(total) else "未知"}")
            var received = 0L
            var lastPercent = -1
            if (total > 0L) {
                _downloadState.value = AppUpdateDownloadState.Downloading(0)
            }
            connection.inputStream.use { input ->
                target.openOutput().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        received += read
                        if (total > 0L) {
                            val percent = (received * 100 / total).toInt().coerceIn(0, 100)
                            if (percent != lastPercent) {
                                lastPercent = percent
                                _downloadState.value = AppUpdateDownloadState.Downloading(percent)
                            }
                        }
                    }
                }
            }
            if (received <= 0L) error("下载内容为空")
            val handle = target.commit()
            // 提交成功后清掉引用：之后的异常不能再 abort 已经落盘的安装包。
            sink = null
            log.line("下载完成：${formatBytes(received)}，耗时 ${System.currentTimeMillis() - startedAt} ms")
            _downloadState.value = AppUpdateDownloadState.Downloaded(handle)
        } catch (e: CancellationException) {
            sink?.abort()
            throw e
        } catch (e: Exception) {
            sink?.abort()
            log.line("下载失败：${friendlyMessage(e)}")
            log.line("异常：${e.javaClass.name}: ${e.message.orEmpty()}")
            log.line("耗时：${System.currentTimeMillis() - startedAt} ms")
            log.line("堆栈：\n${e.stackTraceToString()}")
            _downloadState.value = AppUpdateDownloadState.Failed(log.toString())
        } finally {
            connection?.disconnect()
        }
    }

    private fun open(url: String, readTimeoutMs: Int): HttpURLConnection =
        (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
            connectTimeout = ConnectTimeoutMs
            readTimeout = readTimeoutMs
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0")
        }

    // ==================== 日志与文案 ====================

    /** 失败日志：每行带时间戳，按发生顺序追加。 */
    private class DownloadLog {
        private val buffer = StringBuilder()

        fun line(text: String) {
            buffer.append('[').append(timeStamp()).append("] ").append(text).append('\n')
        }

        override fun toString(): String = buffer.toString().trimEnd()

        private fun timeStamp(): String =
            SimpleDateFormat("HH:mm:ss", Locale.CHINA).format(Date())
    }

    /** 字节数的简短展示：只保留一位小数，超过 1 GB 时换成 GB。 */
    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024) {
            String.format(Locale.CHINA, "%.1f GB", mb / 1024)
        } else {
            String.format(Locale.CHINA, "%.1f MB", mb)
        }
    }

    private fun friendlyMessage(e: Exception): String = when (e) {
        is UnknownHostException, is ConnectException -> "网络连接失败，请检查网络后重试"
        is SocketTimeoutException -> "网络请求超时，请检查网络后重试"
        else -> e.message?.takeIf { it.isNotBlank() } ?: "App 下载失败，请重试"
    }
}
