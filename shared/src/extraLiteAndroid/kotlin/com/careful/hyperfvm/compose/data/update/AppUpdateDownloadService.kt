package com.careful.hyperfvm.compose.data.update

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.careful.hyperfvm.compose.platform.AndroidAppUpdateSupportEntry
import com.careful.hyperfvm.compose.platform.AppLaunchTarget
import com.careful.hyperfvm.compose.platform.ExtraOpenAppUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * App 自更新下载的前台服务。
 *
 * 下载本身由共享层的 [AppUpdateRepository] 完成，这里只做 Android 特有的事：
 * 前台服务保活（离开更新页不打断下载）与通知栏实时进度（Android 16+ 走 Live Update 的
 * 进度模板），完成 / 失败各发一条结果通知。
 * 服务只镜像 [AppUpdateRepository.downloadState]：状态离开进行中（完成 / 失败 / 空闲）
 * 就收尾并自行停止；桌面端没有这一层，也不需要它。
 */
class AppUpdateDownloadService : Service() {

    companion object {
        const val ActionStart = "com.careful.hyperfvm.compose.data.update.action.START"

        /** 进度与结果共用的通知 id；更新页进页 / 点通知时按它撤下结果通知。 */
        const val NotificationId = 0x1003

        /** 进度渠道：高重要性才有资格成为 Live Update，但要静音——进度刷新频率太高。 */
        private const val ProgressChannelId = "app_update_download_progress"

        /** 结果渠道：高重要性 + 默认提示音，完成 / 失败以悬浮通知弹出。 */
        private const val ResultChannelId = "app_update_download_result"

        /**
         * promoted ongoing（Live Update）请求的 extras 键。
         *
         * 同名字段 36.1 才加入，直接引用会触发 NewApi lint；键值是公开契约字符串，
         * 编译期内联、系统只读，Android 16.0 起即生效。
         */
        private const val ExtraRequestPromotedOngoing = "android.requestPromotedOngoing"

        /** 系统安装器认识的安装包 MIME 类型。 */
        private const val ApkMimeType = "application/vnd.android.package-archive"

        /** 完成通知点击安装的 requestCode，与进度 / 失败通知的 [NotificationId] 区分开。 */
        private const val InstallRequestCode = NotificationId + 1

        /** 把更新下载请求转成一次前台服务启动。 */
        fun start(context: Context) {
            val intent = Intent(context, AppUpdateDownloadService::class.java).setAction(ActionStart)
            ContextCompat.startForegroundService(context, intent)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var observeJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ActionStart) {
            startObserving(startId)
        } else if (!AppUpdateRepository.downloadState.value.isActive) {
            stopForegroundAndSelf(startId)
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        observeJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    // ==================== 状态镜像 ====================

    private fun startObserving(startId: Int) {
        // startForegroundService 的请求必须在 5 秒内 startForeground：先用当前状态兜底。
        // 重复 start（比如失败后重试）重新走一遍即可，同一 id 直接覆盖旧通知。
        ServiceCompat.startForeground(
            this,
            NotificationId,
            notificationFor(AppUpdateRepository.downloadState.value),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        observeJob?.cancel()
        observeJob = scope.launch {
            AppUpdateRepository.downloadState.collect { state -> onState(state, startId) }
        }
    }

    private fun onState(state: AppUpdateDownloadState, startId: Int) {
        when (state) {
            AppUpdateDownloadState.Idle -> stopForegroundAndSelf(startId, removeNotification = true)

            AppUpdateDownloadState.Fetching, is AppUpdateDownloadState.Downloading ->
                updateNotification(notificationFor(state))

            // 完成 / 失败都是终态：结果通知留在通知栏里（DETACH），服务退到后台停止。
            is AppUpdateDownloadState.Downloaded, is AppUpdateDownloadState.Failed -> {
                updateNotification(notificationFor(state))
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
                stopSelf(startId)
            }
        }
    }

    private fun stopForegroundAndSelf(startId: Int, removeNotification: Boolean = false) {
        ServiceCompat.stopForeground(
            this,
            if (removeNotification) ServiceCompat.STOP_FOREGROUND_REMOVE else ServiceCompat.STOP_FOREGROUND_DETACH,
        )
        stopSelf(startId)
    }

    // ==================== 通知 ====================

    private fun notificationFor(state: AppUpdateDownloadState): Notification = when (state) {
        AppUpdateDownloadState.Idle -> idleNotification()
        AppUpdateDownloadState.Fetching -> progressNotification(percent = null)
        is AppUpdateDownloadState.Downloading -> progressNotification(state.percent)
        is AppUpdateDownloadState.Downloaded -> successNotification(state.handle)
        is AppUpdateDownloadState.Failed -> failureNotification()
    }

    private fun idleNotification(): Notification =
        baseNotification(ProgressChannelId, openUpdateIntent())
            .setContentTitle("准备下载新版本")
            .setContentText("正在启动下载任务")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

    /** 进度通知；[percent] 为 null 表示还在等响应头（正在获取）。 */
    private fun progressNotification(percent: Int?): Notification {
        val hasProgress = percent != null
        val clamped = percent?.coerceIn(0, 100) ?: 0
        // 百分比写进标题：Live Update 的状态栏胶囊直接展示标题里最显眼的那段文本。
        val title = if (hasProgress) "正在下载新版本 $clamped%" else "正在获取新版本"
        val text = AppUpdateRepository.info.value?.displayVersion ?: "HyperFVM 安装包"
        val builder = baseNotification(ProgressChannelId, openUpdateIntent())
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            // Android 16+ 的 Live Update：ProgressStyle 进度模板 + promoted ongoing，
            // 以状态栏胶囊 / 锁屏卡片的形式常驻展示进度。
            // progressMax 取所有 Segment 长度之和，这里用单段 100 表示百分比刻度。
            builder
                .setStyle(
                    Notification.ProgressStyle()
                        .setStyledByProgress(true)
                        .setProgressSegments(listOf(Notification.ProgressStyle.Segment(100)))
                        .setProgress(clamped),
                )
                .addExtras(promotedOngoingExtras())
                .setShortCriticalText(if (hasProgress) "$clamped%" else "获取中")
        } else if (hasProgress) {
            // 31-35 没有 Live Update，退回经典进度条。
            builder.setProgress(100, clamped, false)
        } else {
            builder.setProgress(0, 0, true)
        }
        return builder.build()
    }

    /** 完成通知：点击直接拉起系统默认安装器安装刚下载的安装包。 */
    private fun successNotification(handle: String): Notification {
        val text = "已保存到 Download/HyperFVM，点击安装"
        val builder = baseNotification(ResultChannelId, installOrOpenIntent(handle))
            .setContentTitle("新版本下载完成")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setStyle(Notification.BigTextStyle().bigText(text))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            // 完成态同样走 Live Update：promoted 要求 ongoing、不可手动滑除，
            // 由更新页进页 / 点通知时替用户撤下（见 AppUpdateScreen、notificationRouteForIntent）。
            builder
                .addExtras(promotedOngoingExtras())
                .setShortCriticalText("已完成")
                .setOngoing(true)
        } else {
            builder.setOngoing(false).setAutoCancel(true)
        }
        return builder.build()
    }

    private fun failureNotification(): Notification {
        val text = "点击查看失败日志并重试"
        return baseNotification(ResultChannelId, openUpdateIntent())
            .setContentTitle("新版本下载失败")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setOngoing(false)
            .setAutoCancel(true)
            .build()
    }

    /**
     * 构建基础 Builder。
     *
     * 用 framework 的 [Notification.Builder] 而不是 NotificationCompat：Live Update 需要的
     * `ProgressStyle` 与 `setShortCriticalText` 都只存在于 framework 侧。
     */
    private fun baseNotification(channelId: String, contentIntent: PendingIntent?): Notification.Builder =
        Notification.Builder(this, channelId)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .also { builder -> contentIntent?.let(builder::setContentIntent) }
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)

    /**
     * 完成通知的点击入口：直接拉起系统默认安装器安装刚下载的安装包。
     *
     * - 没有「安装未知应用」权限：退回更新页，由更新页统一引导授权（与页内「点击安装」一致）；
     * - 系统里找不到安装器：同样退回更新页。
     */
    private fun installOrOpenIntent(handle: String): PendingIntent? {
        if (AndroidAppUpdateSupportEntry?.canRequestPackageInstalls(this) != true) return openUpdateIntent()
        val uri = handle.toUri()
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, ApkMimeType)
            clipData = ClipData.newRawUri("apk", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent.resolveActivity(packageManager) == null) return openUpdateIntent()
        return runCatching {
            PendingIntent.getActivity(
                this,
                InstallRequestCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }.getOrNull() ?: openUpdateIntent()
    }

    /**
     * 更新页的通知点击入口（下载中 / 失败 / 无安装权限时回退用）。
     *
     * 直接指向 Activity：Android 12+ 的 trampoline 政策禁止经 broadcast/service 中转 startActivity。
     * `CLEAR_TOP | SINGLE_TOP` 配合 Manifest 里的 singleTop 复用栈内已有的 MainActivity，
     * 由它在 onNewIntent 里翻译成一次导航。
     *
     * requestCode 必须与数据图下载通知的 0、动态图服务的 NotificationId 区分开：
     * PendingIntent 判等不看 extras，同 requestCode 会彼此覆盖掉对方的 Intent。
     */
    private fun openUpdateIntent(): PendingIntent? {
        val activityClass = AppLaunchTarget.activityClass ?: return null
        val intent = Intent(this, activityClass).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
            putExtra(ExtraOpenAppUpdate, true)
        }
        return PendingIntent.getActivity(
            this,
            NotificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    /** promoted ongoing（Live Update）的请求 extras，36.0 设备上即生效。 */
    private fun promotedOngoingExtras(): Bundle =
        Bundle().apply { putBoolean(ExtraRequestPromotedOngoing, true) }

    private fun updateNotification(notification: Notification) {
        getSystemService(NotificationManager::class.java).notify(NotificationId, notification)
    }

    /**
     * 建好进度与结果两个渠道。
     *
     * 进度要静音（刷新频率高）、结果要出声并悬浮弹出，两者重要性诉求不同，只能拆成两个。
     */
    private fun ensureChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(ProgressChannelId, "应用更新下载进度", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "下载新版本安装包时的实时进度"
                setSound(null, null)
                setShowBadge(false)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(ResultChannelId, "应用更新下载结果", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "新版本安装包下载完成与失败的提醒"
                setShowBadge(false)
            },
        )
    }
}
