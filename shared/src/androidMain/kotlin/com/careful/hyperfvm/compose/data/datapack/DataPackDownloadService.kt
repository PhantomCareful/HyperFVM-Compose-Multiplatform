package com.careful.hyperfvm.compose.data.datapack

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.AppLaunchTarget
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * 数据包下载 / 安装的前台服务。
 *
 * 下载与解压本身由共享层的 [DataPackRepository] 完成，这里只做 Android 特有的事：
 * 前台服务保活（退到后台不被冻结、不被系统掐断连接）与通知栏实时进度。状态完全镜像
 * [DataPackRepository.state]：下载中显示百分比进度，解压安装时显示「数据准备中」；
 * 一旦离开这两个阶段（成功、失败、取消）立刻撤掉通知并停掉服务，不把结果留在
 * 通知栏等用户自己划掉。
 *
 * 与数据图下载不同，这里没有暂停 / 取消按钮：下载中断会自动重试并断点续传。
 * 桌面端不需要这一层，保持 [NoOpDataPackForegroundRunner] 即可。
 */
class DataPackDownloadService : Service() {

    companion object {
        const val ActionStart = "com.careful.hyperfvm.compose.data.datapack.action.START"

        /** 进度通知的 id；0x1001 数据图、0x1002 动态图、0x1003 自更新安装包，这里接着往后排。 */
        const val NotificationId = 0x1004

        /** 进度渠道：高重要性才有资格成为 Live Update，但要静音——进度刷新频率太高。 */
        private const val ProgressChannelId = "datapack_download_progress"

        /**
         * promoted ongoing（Live Update）请求的 extras 键。
         *
         * 同名字段 36.1 才加入，直接引用会触发 NewApi lint；键值是公开契约字符串，
         * 编译期内联、系统只读，Android 16.0 起即生效。
         */
        private const val ExtraRequestPromotedOngoing = "android.requestPromotedOngoing"

        /** 通知栏进度刷新节流：下载进度每 64 KB 报一次，没必要通知栏跟着每个块都刷。 */
        private const val NotifyIntervalMs = 300L

        /** 把启动请求转成一次前台服务启动。 */
        fun start(context: Context) {
            val intent = Intent(context, DataPackDownloadService::class.java).setAction(ActionStart)
            ContextCompat.startForegroundService(context, intent)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var observeJob: Job? = null

    private var lastNotifyAt = 0L

    private var lastNotifiedDownloading = false

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ActionStart) {
            startObserving()
        } else if (observeJob?.isActive != true) {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        observeJob?.cancel()
        scope.cancel()
        // 服务无论因何结束都不把进度通知留在通知栏。
        removeForegroundNotification()
        super.onDestroy()
    }

    // ==================== 任务生命周期 ====================

    private fun startObserving() {
        // startForegroundService 的请求必须在 5 秒内 startForeground：先用当前状态兜底。
        val current = DataPackRepository.state.value
        ServiceCompat.startForeground(
            this,
            NotificationId,
            notificationFor(current),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        if (!current.isRunning) {
            // 服务还没起来下载就已经结束（极短失败 / 已完成）：直接收掉，不留通知。
            removeForegroundNotification()
            stopSelf()
            return
        }
        lastNotifyAt = 0L
        lastNotifiedDownloading = false
        if (observeJob?.isActive == true) return
        observeJob = scope.launch {
            DataPackRepository.state.collect(::onState)
        }
    }

    /** 状态流镜像：下载 / 安装期间刷新通知，离开这两个阶段立刻撤通知并结束服务。 */
    private fun onState(state: DataPackState) {
        if (!state.isRunning) {
            // 成功（Ready）、失败（Error）、取消（Missing / Ready）都立刻撤掉通知并结束服务，
            // 不把结果留在通知栏等用户自己划掉。
            removeForegroundNotification()
            stopSelf()
            return
        }
        val now = SystemClock.elapsedRealtime()
        val downloading = state is DataPackState.Downloading
        // 同一阶段内按 300 ms 节流；切到「数据准备中」立即刷新。
        if (downloading && lastNotifiedDownloading && now - lastNotifyAt < NotifyIntervalMs) return
        lastNotifyAt = now
        lastNotifiedDownloading = downloading
        updateNotification(notificationFor(state))
    }

    // ==================== 通知 ====================

    private fun notificationFor(state: DataPackState): Notification = when (state) {
        is DataPackState.Downloading -> downloadingNotification(state)
        DataPackState.Preparing -> preparingNotification()
        else -> launchNotification()
    }

    private fun downloadingNotification(state: DataPackState.Downloading): Notification {
        val total = state.total
        val hasTotal = total > 0L
        val percent = if (hasTotal) ((state.received * 100L) / total).coerceIn(0L, 100L).toInt() else 0
        // 百分比写进标题：Live Update 的状态栏胶囊直接展示标题里最显眼的那段文本。
        val title = if (hasTotal) "正在下载数据包 $percent%" else "正在下载数据包"
        val text = if (hasTotal) {
            "已下载 ${formatBytes(state.received)} / ${formatBytes(total)}"
        } else {
            "已下载 ${formatBytes(state.received)}"
        }
        val builder = baseNotification()
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (!hasTotal) {
            builder.setProgress(0, 0, true)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            // Android 16+ 的 Live Update：ProgressStyle 进度模板 + promoted ongoing。
            // 下载结束（成功或失败）由 onState 整条撤下，不依赖用户手动滑动。
            builder
                .setStyle(
                    Notification.ProgressStyle()
                        .setStyledByProgress(true)
                        .setProgressSegments(listOf(Notification.ProgressStyle.Segment(100)))
                        .setProgress(percent),
                )
                .addExtras(promotedOngoingExtras())
                .setShortCriticalText("$percent%")
        } else {
            // 31-35 没有 Live Update，退回经典进度条。
            builder.setProgress(100, percent, false)
        }
        return builder.build()
    }

    private fun preparingNotification(): Notification =
        baseNotification()
            .setContentTitle("数据准备中")
            .setContentText("正在解压并安装数据包")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(0, 0, true)
            .build()

    /** 服务刚启动、当前状态还没读到下载态时的占位通知。 */
    private fun launchNotification(): Notification =
        baseNotification()
            .setContentTitle("正在下载数据包")
            .setContentText("正在启动下载任务")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(0, 0, true)
            .build()

    /**
     * 构建基础 Builder。
     *
     * 用 framework 的 [Notification.Builder] 而不是 NotificationCompat：Live Update 需要的
     * `ProgressStyle` 与 `setShortCriticalText` 都只存在于 framework 侧。
     * 点按后回到 App（数据包下载页 / OOBE 数据包步骤）。
     */
    private fun baseNotification(): Notification.Builder =
        Notification.Builder(this, ProgressChannelId)
            .setCategory(Notification.CATEGORY_PROGRESS)
            // 启动目标由 :app 注入；尚未注入时不挂点击事件。
            .also { builder -> openAppIntent()?.let(builder::setContentIntent) }
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)

    /**
     * 通知点击入口：只回到 App，不带跳转参数。
     *
     * 直接指向 Activity：Android 12+ 的 trampoline 政策禁止经 broadcast/service 中转 startActivity。
     * `CLEAR_TOP | SINGLE_TOP` 配合 Manifest 里的 singleTop 复用栈内已有的 MainActivity。
     * requestCode 用 [NotificationId]：PendingIntent 判等不看 extras，必须与数据图（0）、
     * 动态图生成（0x1002）区分开，避免彼此覆盖。
     */
    private fun openAppIntent(): PendingIntent? {
        val activityClass = AppLaunchTarget.activityClass ?: return null
        val intent = Intent(this, activityClass).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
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

    /** 进度要静音（刷新频率高），高重要性只为拿到 Live Update 的资格。 */
    private fun ensureChannel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(ProgressChannelId, "数据包下载进度", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "下载与安装数据包时的实时进度"
                setSound(null, null)
                setShowBadge(false)
            },
        )
    }

    /** 摘掉前台关联并整条移除通知（含通知栏与 Live Update 胶囊）。 */
    private fun removeForegroundNotification() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        // 兜底显式 cancel 一次：部分系统上 promoted ongoing 通知仅靠 stopForeground 撤不干净。
        getSystemService(NotificationManager::class.java).cancel(NotificationId)
    }

    /** 字节数的简短展示：与引导页进度文案同一口径，只保留一位小数，超过 1 GB 换成 GB。 */
    private fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024) {
            String.format(Locale.CHINA, "%.1f GB", mb / 1024)
        } else {
            String.format(Locale.CHINA, "%.1f MB", mb)
        }
    }
}

/** 状态是否处于需要前台服务保活的阶段（下载 / 解压安装）。 */
private val DataPackState.isRunning: Boolean
    get() = this is DataPackState.Downloading || this == DataPackState.Preparing

/** Android 侧的执行者：把请求转给 [DataPackDownloadService]。 */
class ServiceDataPackRunner(private val context: Context) : DataPackForegroundRunner {

    override fun start(env: AppEnv) {
        try {
            DataPackDownloadService.start(context)
        } catch (_: IllegalStateException) {
            // Android 12+ 的后台启动限制等场景：退化成没有前台保活，
            // 下载本身照常进行（断线自动重试 + 断点续传）。
        }
    }
}
