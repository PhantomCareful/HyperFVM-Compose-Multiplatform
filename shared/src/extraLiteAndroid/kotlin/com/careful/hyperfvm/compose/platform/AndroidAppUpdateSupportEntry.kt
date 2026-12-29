package com.careful.hyperfvm.compose.platform

import android.app.NotificationManager
import android.content.ClipData
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.net.toUri
import com.careful.hyperfvm.compose.data.update.AppUpdateDownloadService
import com.careful.hyperfvm.compose.data.update.AppUpdateRepository
import com.careful.hyperfvm.compose.navigation.Route
import java.io.File
import java.io.OutputStream

/** 「点通知打开 App 更新页」的 Intent extra 键，更新下载服务与通知路由共用。 */
internal const val ExtraOpenAppUpdate = "com.careful.hyperfvm.compose.extra.OPEN_APP_UPDATE"

/** 应用更新安装包在系统「下载」目录下的落点（与导出文件同一个 HyperFVM 子目录）。 */
private val UpdateApkRelativeDir = "${Environment.DIRECTORY_DOWNLOADS}/HyperFVM"

/** 旧版本存放更新安装包的应用私有目录名（filesDir 下）。 */
private const val OldUpdateDirName = "app_update"

/** 系统安装器认识的安装包 MIME 类型。 */
private const val ApkMimeType = "application/vnd.android.package-archive"

/**
 * 通用版（hyperfvm.extraFeature=false）的 Android 自更新实现。
 *
 * 与 src/extraFullAndroid 里的同名文件二选一编译（见 shared/build.gradle.kts）：
 * 更新下载服务、安装包落盘与通知入口随本文件一起只进通用版安装包。
 */
internal val AndroidAppUpdateSupportEntry: AndroidAppUpdateSupport? = object : AndroidAppUpdateSupport {

    override fun canRequestPackageInstalls(context: Context): Boolean = runCatching {
        context.packageManager.canRequestPackageInstalls()
    }.getOrDefault(false)

    override fun openInstallPermissionSettings(context: Context): Boolean = runCatching {
        val packageUri = "package:${context.packageName}".toUri()
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageUri)
        val target = if (intent.resolveActivity(context.packageManager) != null) {
            intent
        } else {
            // 部分精简 ROM 没有这个页面，退到应用详情页让用户自己找。
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri)
        }
        context.startActivity(target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    override fun openUpdateApkSink(context: Context, fileName: String): UpdateApkSink? {
        val resolver = context.contentResolver
        // 旧版本把安装包下在私有目录里，升级后顺手清掉，避免占空间。
        runCatching { File(context.filesDir, OldUpdateDirName).deleteRecursively() }
        // 先删掉同名条目（含上次残留的 pending）：MediaStore 遇到同名会自动改名成「(1)」，
        // 直接 insert 会在下载目录里留下多份同版本安装包。
        runCatching {
            resolver.delete(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} LIKE ?",
                arrayOf(fileName, "$UpdateApkRelativeDir/%"),
            )
        }
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, ApkMimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, UpdateApkRelativeDir)
            // 两段式写入：写完前标记为 pending，文件管理器里看不到半成品。
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = runCatching {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        }.getOrNull() ?: return null
        return object : UpdateApkSink {
            override val displayPath: String = "$UpdateApkRelativeDir/$fileName"

            override fun openOutput(): OutputStream =
                resolver.openOutputStream(uri) ?: error("openOutputStream returned null")

            override fun commit(): String {
                val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                val updated = runCatching { resolver.update(uri, done, null, null) }.getOrDefault(0)
                if (updated <= 0) error("安装包提交失败")
                return uri.toString()
            }

            override fun abort() {
                runCatching { resolver.delete(uri, null, null) }
            }
        }
    }

    override fun findUpdateApk(context: Context, fileName: String): String? = runCatching {
        val resolver = context.contentResolver
        resolver.query(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Downloads._ID),
            "${MediaStore.Downloads.DISPLAY_NAME} = ? AND " +
                "${MediaStore.Downloads.RELATIVE_PATH} LIKE ? AND " +
                "${MediaStore.Downloads.IS_PENDING} = 0",
            arrayOf(fileName, "$UpdateApkRelativeDir/%"),
            "${MediaStore.Downloads.DATE_MODIFIED} DESC",
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val handle = ContentUris.withAppendedId(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    cursor.getLong(0),
                ).toString()
                if (isUpdateApkAvailable(context, handle)) return@use handle
            }
            null
        }
    }.getOrNull()

    override fun isUpdateApkAvailable(context: Context, handle: String): Boolean = runCatching {
        context.contentResolver.openFileDescriptor(handle.toUri(), "r")?.use { descriptor ->
            descriptor.statSize > 0L
        } ?: false
    }.getOrDefault(false)

    override fun installUpdateApk(context: Context, handle: String): Boolean = runCatching {
        val uri = handle.toUri()
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, ApkMimeType)
            clipData = ClipData.newRawUri("apk", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.isSuccess

    override fun startDownloadService(context: Context) {
        // 后台启动限制等异常吞掉即可：下载本身由仓储驱动，没有通知也能跑完。
        runCatching { AppUpdateDownloadService.start(context) }
    }

    override fun dismissNotification(context: Context) {
        context.getSystemService(NotificationManager::class.java)
            ?.cancel(AppUpdateDownloadService.NotificationId)
    }

    override fun routeForNotificationIntent(intent: Intent?, env: AppEnv): Route? {
        if (intent?.getBooleanExtra(ExtraOpenAppUpdate, false) != true) return null
        // 下载还在跑时不能撤进度通知，否则前台服务就没法继续更新它。
        if (!AppUpdateRepository.downloadState.value.isActive) {
            env.dismissAppUpdateNotification()
        }
        // 更新页是二级页，主框架直接入栈；从通知进来时仓储内存里可能没有版本信息，
        // 页面自己会兜底拉一次。
        return Route.AppUpdate
    }
}
