package com.careful.hyperfvm.compose.component.video

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.careful.hyperfvm.compose.data.bilibili.BiliHttp
import com.careful.hyperfvm.compose.platform.AppLaunchTarget

/**
 * 官方号投稿视频播放的媒体会话服务。
 *
 * 负责两件 Android 系统级的事：
 * - 用 [MediaSession] 把播放器注册给系统，媒体通知（封面、标题、播放 / 暂停、进度条）
 *   由 [MediaSessionService] 自动发布，锁屏与通知栏都能控制播放；
 * - 播放期间自动提升为前台服务（`foregroundServiceType="mediaPlayback"`），退到后台继续播。
 *
 * 播放器归服务所有：ExoPlayer 的数据源工厂补上 B 站 CDN 需要的 Referer / UA；
 * 媒体源工厂按 MediaItem 的 extras 里的音轨地址合成 [MergingMediaSource]，DASH 音视频
 * 两条流仍一起播。界面侧只通过 MediaController 下发 MediaItem 与控制命令，离开播放页时
 * 释放控制器并停掉服务。
 */
@OptIn(UnstableApi::class)
class BiliVideoPlaybackService : MediaSessionService() {

    companion object {
        /** MediaItem 的 extras 键：DASH 音轨地址；渐进 MP4（音视频合一）时不放进 extras。 */
        const val ExtraAudioUrl = "com.careful.hyperfvm.compose.video.audio_url"

        /** 媒体通知渠道 id：名称在 [ensureNotificationChannel] 里用中文展示。 */
        private const val NotificationChannelId = "bili_video_playback"
    }

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
        // 媒体通知走自定义中文渠道与系统图标；默认渠道名是英文 Playback。
        // 控制器连入时服务会立刻初始化通知管理器并读取这个 provider，必须在会话建好之前设置。
        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(NotificationChannelId)
            .build()
            .apply { setSmallIcon(android.R.drawable.ic_media_play) }
        setMediaNotificationProvider(notificationProvider)
        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(BiliMediaSourceFactory(createDataSourceFactory()))
            // 处理音频焦点：来电 / 其他应用开播时自动暂停，结束后按系统策略恢复。
            .setAudioAttributes(AudioAttributes.DEFAULT, true)
            .build()
        val sessionBuilder = MediaSession.Builder(this, player)
        openAppPendingIntent()?.let(sessionBuilder::setSessionActivity)
        mediaSession = sessionBuilder.build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        // 从最近任务划掉 App 时：没在播（或已经播完）就停服务，避免留下空通知。
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0 ||
            player.playbackState == Player.STATE_ENDED
        ) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.let { session ->
            session.player.release()
            session.release()
        }
        mediaSession = null
        super.onDestroy()
    }

    /** 建一条低重要性的媒体通知渠道（不发提示音、不弹横幅，只在通知栏与媒体卡片静默展示）。 */
    private fun ensureNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(NotificationChannelId) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                NotificationChannelId,
                "视频播放",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "官方动态视频的播放控制与进度"
                setShowBadge(false)
            },
        )
    }

    /** 数据源工厂：B 站 CDN 校验 Referer 与桌面浏览器 UA，缺了直接 403。 */
    private fun createDataSourceFactory(): DataSource.Factory {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(
                mapOf(
                    "Referer" to BiliHttp.Referer,
                    "User-Agent" to BiliHttp.UserAgent,
                ),
            )
            .setAllowCrossProtocolRedirects(true)
        return DefaultDataSource.Factory(this, httpFactory)
    }

    /** 媒体通知的点击入口：回到 App 主界面（沿用启动时注入的 MainActivity 类）。 */
    private fun openAppPendingIntent(): PendingIntent? {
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
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}

/**
 * 按 MediaItem 生成播放源。
 *
 * MediaController 只能传 MediaItem、不能直接传 MediaSource，所以音轨地址放进
 * [MediaItem.mediaMetadata] 的 extras（键是 [BiliVideoPlaybackService.ExtraAudioUrl]），
 * 这里取出后与视频轨合成 [MergingMediaSource]；没有音轨地址时就是单文件渐进 MP4。
 */
@OptIn(UnstableApi::class)
private class BiliMediaSourceFactory(
    dataSourceFactory: DataSource.Factory,
) : MediaSource.Factory {

    private val progressiveFactory = ProgressiveMediaSource.Factory(dataSourceFactory)

    override fun setDrmSessionManagerProvider(
        drmSessionManagerProvider: DrmSessionManagerProvider,
    ): MediaSource.Factory = apply {
        progressiveFactory.setDrmSessionManagerProvider(drmSessionManagerProvider)
    }

    override fun setLoadErrorHandlingPolicy(
        loadErrorHandlingPolicy: LoadErrorHandlingPolicy,
    ): MediaSource.Factory = apply {
        progressiveFactory.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
    }

    override fun getSupportedTypes(): IntArray = progressiveFactory.supportedTypes

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        val videoSource = progressiveFactory.createMediaSource(mediaItem)
        val audioUrl = mediaItem.mediaMetadata.extras
            ?.getString(BiliVideoPlaybackService.ExtraAudioUrl)
            ?.takeIf { it.isNotEmpty() }
            ?: return videoSource
        val audioSource = progressiveFactory.createMediaSource(MediaItem.fromUri(audioUrl))
        return MergingMediaSource(videoSource, audioSource)
    }
}
