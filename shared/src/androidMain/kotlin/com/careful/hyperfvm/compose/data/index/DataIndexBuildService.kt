package com.careful.hyperfvm.compose.data.index

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.careful.hyperfvm.compose.platform.AppLaunchTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * 数据索引构建期间的前台服务。
 *
 * 解析本身由共享层的各仓库在进程级作用域里完成，这里只做 Android 特有的事：
 * 前台服务保活（退到后台不被冻结、不被系统掐断）与一条常驻通知提示正在构建。
 * 通知不展示进度：构建任务分批登记、各自报进度，总进度不好把握，这里只发普通
 * 常驻通知，不用 Live Update 进度模板。
 *
 * 状态完全镜像 [DataIndexBuilding.state]：构建期间一直挂着通知；本轮任务全部结束
 * （状态回到 null）立刻撤掉通知并停掉服务，不把结果留在通知栏等用户自己划掉。
 * 桌面端不需要这一层，保持 [NoOpDataIndexForegroundRunner] 即可。
 */
class DataIndexBuildService : Service() {

    companion object {
        const val ActionStart = "com.careful.hyperfvm.compose.data.index.action.START"

        /** 构建通知的 id；0x1001 数据图、0x1002 动态图、0x1003 自更新安装包、0x1004 数据包下载，这里接着往后排。 */
        const val NotificationId = 0x1005

        /** 普通通知渠道：低重要性，不出声、不弹横幅，只在通知栏安静常驻。 */
        private const val BuildChannelId = "data_index_build"

        /** 把启动请求转成一次前台服务启动。 */
        fun start(context: Context) {
            val intent = Intent(context, DataIndexBuildService::class.java).setAction(ActionStart)
            ContextCompat.startForegroundService(context, intent)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var observeJob: Job? = null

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
        // 服务无论因何结束都不把构建通知留在通知栏。
        removeForegroundNotification()
        super.onDestroy()
    }

    // ==================== 任务生命周期 ====================

    private fun startObserving() {
        // startForegroundService 的请求必须在 5 秒内 startForeground：先用固定通知兜底。
        ServiceCompat.startForeground(
            this,
            NotificationId,
            buildNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        // 服务还没起来构建就已经结束（极短任务 / 刚好收尾）：直接收掉，不留通知。
        if (DataIndexBuilding.state.value == null) {
            removeForegroundNotification()
            stopSelf()
            return
        }
        if (observeJob?.isActive == true) return
        observeJob = scope.launch {
            DataIndexBuilding.state.collect { state ->
                if (state == null) {
                    // 一轮构建结束：撤掉通知并结束服务，不把结果留在通知栏。
                    removeForegroundNotification()
                    stopSelf()
                }
            }
        }
    }

    // ==================== 通知 ====================

    /**
     * 普通常驻通知：只说明正在构建，不带进度条也不用 Live Update 模板。
     *
     * 点按后回到 App（启动目标由 :app 注入；尚未注入时不挂点击事件）。
     */
    private fun buildNotification(): Notification {
        val builder = Notification.Builder(this, BuildChannelId)
            .setContentTitle("正在构建数据索引")
            .setContentText("游戏数据更新后需要重新解析配置，完成后此通知自动消失")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
        openAppIntent()?.let(builder::setContentIntent)
        return builder.build()
    }

    /**
     * 通知点击入口：只回到 App，不带跳转参数。
     *
     * 直接指向 Activity：Android 12+ 的 trampoline 政策禁止经 broadcast/service 中转 startActivity。
     * `CLEAR_TOP | SINGLE_TOP` 配合 Manifest 里的 singleTop 复用栈内已有的 MainActivity。
     * requestCode 用 [NotificationId]：PendingIntent 判等不看 extras，必须与其它通知区分开，
     * 避免彼此覆盖。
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

    /** 普通低重要性渠道：不出声、不弹窗，只在通知栏安静常驻。 */
    private fun ensureChannel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(BuildChannelId, "数据索引构建", NotificationManager.IMPORTANCE_LOW).apply {
                description = "构建数据索引时的后台通知"
                setSound(null, null)
                setShowBadge(false)
            },
        )
    }

    /** 摘掉前台关联并整条移除通知。 */
    private fun removeForegroundNotification() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        // 兜底显式 cancel 一次：个别系统上 stopForeground 撤不干净。
        getSystemService(NotificationManager::class.java).cancel(NotificationId)
    }
}

/** Android 侧的执行者：把构建开始的请求转给 [DataIndexBuildService]。 */
class ServiceDataIndexRunner(private val context: Context) : DataIndexForegroundRunner {

    override fun start() {
        try {
            DataIndexBuildService.start(context)
        } catch (_: IllegalStateException) {
            // Android 12+ 的后台启动限制等场景：退化成没有前台保活，
            // 构建本身照常进行，回到前台后接着解析。
        }
    }
}
