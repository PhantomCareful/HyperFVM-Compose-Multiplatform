package com.careful.hyperfvm.compose.data.cardanim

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
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.careful.hyperfvm.compose.platform.AndroidAppEnv
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.AppLaunchTarget

/**
 * 批量生成动态图的前台服务。
 *
 * 生成本身由共享层的 [CardAnimGenerateEngine] 完成，这里只做 Android 特有的事：
 * 前台服务保活与通知栏实时进度（Android 16+ 走 Live Update 的进度模板）。
 * 桌面端不需要这一层，直接把 [LocalCardAnimGenerateRunner] 装上即可。
 *
 * 与数据图下载不同，这里没有暂停 / 取消：生成过程不可中断，完成后由 App 内的弹窗
 * 展示结果，通知栏上的进度通知随之整条撤下。
 */
class CardAnimGenerateService : Service() {

    companion object {
        const val ActionStart = "com.careful.hyperfvm.compose.data.cardanim.action.START"
        const val ExtraFormIds = "extra_form_ids"

        /** 进度通知的 id。 */
        const val NotificationId = 0x1002

        /** 进度渠道：高重要性才有资格成为 Live Update，但要静音——进度刷新频率太高。 */
        private const val ProgressChannelId = "card_anim_generate_progress"

        /**
         * promoted ongoing（Live Update）请求的 extras 键。
         *
         * 同名字段 36.1 才加入，直接引用会触发 NewApi lint；键值是公开契约字符串，
         * 编译期内联、系统只读，Android 16.0 起即生效。
         */
        private const val ExtraRequestPromotedOngoing = "android.requestPromotedOngoing"

        /** 把生成请求转成一次前台服务启动。 */
        fun start(context: Context, formIds: List<String>) {
            val intent = Intent(context, CardAnimGenerateService::class.java).apply {
                action = ActionStart
                putStringArrayListExtra(ExtraFormIds, ArrayList(formIds))
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }

    private lateinit var appEnv: AndroidAppEnv

    @Volatile
    private var engine: CardAnimGenerateEngine? = null

    override fun onCreate() {
        super.onCreate()
        appEnv = AndroidAppEnv(applicationContext)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ActionStart -> handleStart(intent)
            else -> if (engine?.isActive != true) stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        engine?.shutdown()
        super.onDestroy()
    }

    // ==================== 任务生命周期 ====================

    private fun handleStart(intent: Intent) {
        // 已有任务在跑时忽略重复启动（防止连点重复生成）。
        if (engine?.isActive == true) return

        val formIds = intent.getStringArrayListExtra(ExtraFormIds)
            ?.filter { it.isNotBlank() }
            .orEmpty()

        if (formIds.isEmpty()) {
            // startForegroundService 的请求必须用 startForeground 兜底，否则系统会报错。
            ServiceCompat.startForeground(
                this,
                NotificationId,
                idleNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
            removeForegroundNotification()
            stopSelf()
            return
        }

        openFrontForeground(formIds.size)

        val engine = CardAnimGenerateEngine(
            env = appEnv,
            onProgress = { state -> if (state.isActive) updateNotification(progressNotification(state)) },
            onFinished = ::handleFinished,
        )
        this.engine = engine
        engine.start(formIds)
    }

    /** 引擎跑完（含被取消）时收尾：结果由 App 内的弹窗展示，进度通知一律撤掉。 */
    private fun handleFinished(state: CardAnimGenerateState) {
        removeForegroundNotification()
        engine = null
        stopSelf()
    }

    // ==================== 通知 ====================

    private fun idleNotification(): Notification =
        baseNotification()
            .setContentTitle("准备生成动态图")
            .setContentText("正在启动生成任务")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

    private fun progressNotification(state: CardAnimGenerateState): Notification {
        val percent = state.percent.coerceIn(0, 100)
        // 百分比写进标题：Live Update 的状态栏胶囊直接展示标题里最显眼的那段文本。
        val builder = baseNotification()
            .setContentTitle("正在生成动态图 $percent%")
            .setContentText("已完成 ${state.completed} / ${state.total}")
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

    /**
     * 构建基础 Builder。
     *
     * 用 framework 的 [Notification.Builder] 而不是 NotificationCompat：Live Update 需要的
     * `ProgressStyle` 与 `setShortCriticalText` 都只存在于 framework 侧。
     * 点按后回到 App 主界面。
     */
    private fun baseNotification(): Notification.Builder =
        Notification.Builder(this, ProgressChannelId)
            .setCategory(Notification.CATEGORY_PROGRESS)
            // 启动目标由 :app 注入；尚未注入时与旧行为一致（不挂点击事件）。
            .also { builder -> openAppIntent()?.let(builder::setContentIntent) }
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)

    /**
     * 通知点击入口：只回到 App，不带任何跳转参数。
     *
     * 直接指向 Activity：Android 12+ 的 trampoline 政策禁止经 broadcast/service 中转 startActivity。
     * `CLEAR_TOP | SINGLE_TOP` 配合 Manifest 里的 singleTop 复用栈内已有的 MainActivity。
     *
     * requestCode 必须与数据图下载通知的 0 区分开：PendingIntent 判等不看 extras，
     * 同 requestCode 会彼此覆盖掉对方的 Intent。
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
            NotificationChannel(ProgressChannelId, "动态图生成进度", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "批量生成动态图时的实时进度"
                setSound(null, null)
                setShowBadge(false)
            },
        )
    }

    private fun openFrontForeground(total: Int) {
        ServiceCompat.startForeground(
            this,
            NotificationId,
            progressNotification(
                CardAnimGenerateState(phase = CardAnimGenerateState.Phase.Running, total = total),
            ),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
    }

    /** 摘掉前台关联并移除通知。 */
    private fun removeForegroundNotification() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }
}

/** Android 侧的执行者：把请求转给 [CardAnimGenerateService]。 */
class ServiceCardAnimGenerateRunner(private val context: Context) : CardAnimGenerateRunner {

    override fun start(env: AppEnv, formIds: List<String>) {
        CardAnimGenerateService.start(context, formIds)
    }
}
