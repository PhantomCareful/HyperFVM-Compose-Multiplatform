package com.careful.hyperfvm.compose.platform

import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import android.os.Environment
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.careful.hyperfvm.compose.data.image.DataImageDownloadService
import java.io.File

/**
 * Android 侧的 [KeyValueStore]：直接包一层 SharedPreferences。
 *
 * 读取一律容错：SharedPreferences 的 getXxx 遇到类型不符会抛 ClassCastException
 * （例如有的键历史上存成过 StringSet，而当前按逗号拼接的字符串读），
 * 不清数据就会在读取处崩。所以类型对不上时降级成默认值；[getString] 额外把
 * StringSet 就地拼成逗号分隔的字符串，用户的排序与隐藏记录不会丢，下次写入就整体换成字符串。
 */
class AndroidKeyValueStore(private val prefs: SharedPreferences) : KeyValueStore {

    override fun getInt(key: String, defaultValue: Int): Int =
        runCatching { prefs.getInt(key, defaultValue) }.getOrDefault(defaultValue)

    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    override fun getLong(key: String, defaultValue: Long): Long =
        runCatching { prefs.getLong(key, defaultValue) }.getOrDefault(defaultValue)

    override fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    override fun getFloat(key: String, defaultValue: Float): Float =
        runCatching { prefs.getFloat(key, defaultValue) }.getOrDefault(defaultValue)

    override fun putFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        runCatching { prefs.getBoolean(key, defaultValue) }.getOrDefault(defaultValue)

    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    override fun getString(key: String, defaultValue: String?): String? = try {
        prefs.getString(key, defaultValue)
    } catch (_: ClassCastException) {
        // 历史值是 StringSet：拼成新格式（逗号分隔）交给调用方过滤未知项。
        (prefs.all[key] as? Set<*>)?.filterIsInstance<String>()?.joinToString(",") ?: defaultValue
    }

    override fun putString(key: String, value: String?) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun contains(key: String): Boolean = prefs.contains(key)

    override fun commit() {
        prefs.edit().apply()
    }
}

/**
 * Android 平台环境。
 *
 * 注意：这里持有的是 applicationContext，避免泄漏 Activity。
 */
class AndroidAppEnv(context: Context) : AppEnv {

    private val appContext: Context = context.applicationContext

    override val filesDir get() = appContext.filesDir
    override val cacheDir get() = appContext.cacheDir

    // Android 侧拥有全部系统能力，提示走 Toast。
    override val capabilities = PlatformCapabilities()

    override val platformName: String =
        "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"

    // 取已安装包的元数据，不用在代码里再维护一份版本号。
    private val packageInfo = runCatching {
        @Suppress("DEPRECATION")
        appContext.packageManager.getPackageInfo(appContext.packageName, 0)
    }.getOrNull()

    override val appVersionName: String = packageInfo?.versionName ?: "—"
    override val appVersionCode: Long = packageInfo?.longVersionCode ?: 0L

    override fun prefs(name: String): KeyValueStore =
        AndroidKeyValueStore(appContext.getSharedPreferences(name, Context.MODE_PRIVATE))

    override fun openUrl(url: String): Boolean {
        if (startExternal(url)) return true
        // 只记 scheme：URL 里可能带登录票据等参数，不整条写入日志。
        Log.w(LogTag, "openUrl failed: scheme=${url.substringBefore(':').take(24)}")
        return false
    }

    /**
     * 调起能处理 [url] 的外部组件：普通链接按 ACTION_VIEW 打开（含 wtloginmqq:// 等
     * App scheme）；`intent://` 按 Android 的 Intent 协议解析，与 Chrome 的处理方式一致。
     * 网页内容不可信：清掉显式组件与选择器，只允许可被浏览器唤起的组件。
     */
    private fun startExternal(url: String): Boolean {
        if (url.startsWith(IntentUriPrefix, ignoreCase = true)) {
            return runCatching {
                val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    component = null
                    selector = null
                    // 不沿用网页给的启动标志（可能带 URI 授权标志）；从应用上下文启动只留新任务。
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                appContext.startActivity(intent)
            }.isSuccess
        }
        // 先按浏览器规则带 BROWSABLE；个别精简 ROM 的拨号 / 邮件等组件没有声明
        // 这个 category，再退回不带 category 的普通 ACTION_VIEW 试一次。
        return startView(url, browsable = true) || startView(url, browsable = false)
    }

    private fun startView(url: String, browsable: Boolean): Boolean = runCatching {
        Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            if (browsable) addCategory(Intent.CATEGORY_BROWSABLE)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }.let(appContext::startActivity)
    }.isSuccess

    /**
     * `intent://` 里的浏览器降级地址（`S.browser_fallback_url`）。目标应用未安装时
     * 由调用方决定怎么用（内置浏览器在当前 WebView 里加载它），只接受 http(s)。
     */
    override fun fallbackUrlFor(url: String): String? {
        if (!url.startsWith(IntentUriPrefix, ignoreCase = true)) return null
        val fallback = runCatching {
            Intent.parseUri(url, Intent.URI_INTENT_SCHEME).getStringExtra(BrowserFallbackUrlExtra)
        }.getOrNull() ?: return null
        return fallback.takeIf {
            it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
        }
    }

    override fun copyToClipboard(text: String): Boolean = runCatching {
        val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText(null, text))
    }.isSuccess

    override fun readClipboard(): String? = runCatching {
        val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (!manager.hasPrimaryClip()) return null
        val clip = manager.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        clip.getItemAt(0).coerceToText(appContext)?.toString()
    }.getOrNull()

    override fun hasClipboardPermission(): Boolean = isClipboardPermissionGranted(appContext)

    override fun openClipboardPermissionSettings(): Boolean = launchClipboardPermissionSettings(appContext)

    override fun showToast(message: String) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
    }

    override fun log(tag: String, message: String) {
        Log.i(tag, message)
    }

    override fun addToCalendar(title: String, description: String, beginMillis: Long, endMillis: Long): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, title)
            .putExtra(CalendarContract.Events.DESCRIPTION, description)
            // 主流日历（AOSP/Google）通过这两个 extra 读取起止时间，缺省时会落到当前时刻。
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
            // DTSTART/DTEND 保留，兼容按数据列读取的其他日历。
            .putExtra(CalendarContract.Events.DTSTART, beginMillis)
            .putExtra(CalendarContract.Events.DTEND, endMillis)
            .putExtra(CalendarContract.Events.EVENT_TIMEZONE, "Asia/Shanghai")
            // 用的是 applicationContext，必须新建任务栈。
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
    }.isSuccess

    override fun saveImageToGallery(file: File, mimeType: String): Boolean {
        val resolver = appContext.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + File.separator + "HyperFVM",
            )
            // 两段式写入：复制完成前标记为 pending，避免相册里出现半截文件。
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            resolver.openOutputStream(uri)?.use { output ->
                file.inputStream().use { input -> input.copyTo(output) }
            } ?: return false
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } catch (_: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            false
        }
    }

    override fun saveFileToDownloads(file: File, displayName: String): String? {
        if (!file.isFile) return null
        val resolver = appContext.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, displayName)
            put(
                MediaStore.Downloads.MIME_TYPE,
                if (displayName.endsWith(".zip", ignoreCase = true)) "application/zip"
                else "application/octet-stream",
            )
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + File.separator + DownloadsFolderName)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = runCatching {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        }.getOrNull() ?: return null
        return try {
            val output = resolver.openOutputStream(uri) ?: error("openOutputStream returned null")
            output.use { out -> file.inputStream().use { input -> input.copyTo(out) } }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "${Environment.DIRECTORY_DOWNLOADS}/$DownloadsFolderName/$displayName"
        } catch (_: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            null
        }
    }

    override fun shareImage(file: File, mimeType: String): Boolean {
        val uri = try {
            FileProvider.getUriForFile(appContext, "${appContext.packageName}.dataimages", file)
        } catch (_: IllegalArgumentException) {
            return false
        }
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            appContext.startActivity(
                Intent.createChooser(intent, "分享图片").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.isSuccess
    }

    override fun dismissBackgroundNotification() {
        appContext.getSystemService(NotificationManager::class.java)
            ?.cancel(DataImageDownloadService.NotificationId)
    }

    override fun openSupportedLinksSettings(): Boolean = runCatching {
        // 不限定 host：域名验证状态读不到，直接把用户丢到这一页自己确认。
        val intent = Intent(
            Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
            "package:${appContext.packageName}".toUri(),
        )
        val target = if (intent.resolveActivity(appContext.packageManager) != null) {
            intent
        } else {
            // 部分精简 ROM 没有这个页面，退到应用详情页让用户自己找。
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                "package:${appContext.packageName}".toUri(),
            )
        }
        appContext.startActivity(target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    // App 自更新的 Android 实现全部在 extraLiteAndroid（与 extraFullAndroid 同名空入口二选一）：
    // 通用版转发给真实实现，Consortia 特供版入口为 null，统一返回空值 / 什么也不做。
    override fun canRequestPackageInstalls(): Boolean =
        AndroidAppUpdateSupportEntry?.canRequestPackageInstalls(appContext) ?: false

    override fun openInstallPermissionSettings(): Boolean =
        AndroidAppUpdateSupportEntry?.openInstallPermissionSettings(appContext) ?: false

    override fun openUpdateApkSink(fileName: String): UpdateApkSink? =
        AndroidAppUpdateSupportEntry?.openUpdateApkSink(appContext, fileName)

    override fun findUpdateApk(fileName: String): String? =
        AndroidAppUpdateSupportEntry?.findUpdateApk(appContext, fileName)

    override fun isUpdateApkAvailable(handle: String): Boolean =
        AndroidAppUpdateSupportEntry?.isUpdateApkAvailable(appContext, handle) ?: false

    override fun installUpdateApk(handle: String): Boolean =
        AndroidAppUpdateSupportEntry?.installUpdateApk(appContext, handle) ?: false

    override fun startAppUpdateDownloadService() {
        AndroidAppUpdateSupportEntry?.startDownloadService(appContext)
    }

    override fun dismissAppUpdateNotification() {
        AndroidAppUpdateSupportEntry?.dismissNotification(appContext)
    }

    override fun isSystemDark(): Boolean =
        (appContext.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private companion object {
        const val LogTag = "HyperFVM"
        const val IntentUriPrefix = "intent:"

        /** Chrome 约定的 `intent://` 降级地址 extra 名。 */
        const val BrowserFallbackUrlExtra = "browser_fallback_url"

        /** 导出文件在系统「下载」目录下的子目录名。 */
        const val DownloadsFolderName = "HyperFVM"
    }
}
