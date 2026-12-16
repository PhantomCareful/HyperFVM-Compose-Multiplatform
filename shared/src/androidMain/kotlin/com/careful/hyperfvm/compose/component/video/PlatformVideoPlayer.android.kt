package com.careful.hyperfvm.compose.component.video

import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.PlayerView
import top.yukonga.miuix.kmp.basic.Icon

/**
 * Android 侧的视频播放：Media3 MediaController + PlayerView。
 *
 * 播放器本体放在 [BiliVideoPlaybackService] 里由 MediaSessionService 托管，媒体通知与
 * 锁屏控制由系统接管；界面侧每次连上服务拿一个 MediaController，下发的 MediaItem 带着
 * 标题 / UP 主 / 封面（给媒体通知用），DASH 音轨地址放进 extras 由服务里的媒体源工厂
 * 合成 [androidx.media3.exoplayer.source.MergingMediaSource]。
 *
 * [url] / [audioUrl] 变化（切 P、切画质）时复用同一个控制器，只替换 MediaItem，播放器不重建；
 * 离开播放页时释放控制器并停掉播放服务，不留在后台继续占着解码器。
 *
 * 全屏用一个铺满整窗的 Dialog 展示同一路播放：进入时隐藏系统栏并锁到横屏，退出或按返回
 * 时恢复；全屏期间窗口内的 PlayerView 解绑，避免两份视图同时抢同一路画面输出。
 */
@OptIn(UnstableApi::class)
@Composable
actual fun PlatformVideoPlayer(
    url: String,
    modifier: Modifier,
    audioUrl: String?,
    autoPlay: Boolean,
    title: String,
    artist: String,
    artworkUrl: String?,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var fullscreen by remember { mutableStateOf(false) }
    // 窗口内的 PlayerView：退出全屏后要把控制器重新绑回它，画面输出才会恢复。
    val inlinePlayerView = remember { mutableStateOf<PlayerView?>(null) }

    // 控制器连到播放服务是异步的：连接完成后再赋予界面；离开页面时释放并停服务。
    DisposableEffect(context) {
        val token = SessionToken(context, ComponentName(context, BiliVideoPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            { runCatching { future.get() }.getOrNull()?.let { controller = it } },
            ContextCompat.getMainExecutor(context),
        )
        onDispose {
            controller = null
            MediaController.releaseFuture(future)
            context.stopService(Intent(context, BiliVideoPlaybackService::class.java))
        }
    }

    // 播放地址 / 标题变化时替换媒体项；音轨地址放进 extras，由服务里的媒体源工厂合成 DASH 音视频。
    LaunchedEffect(controller, url, audioUrl, autoPlay, title, artist, artworkUrl) {
        val current = controller ?: return@LaunchedEffect
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .apply { if (!artworkUrl.isNullOrBlank()) setArtworkUri(Uri.parse(artworkUrl)) }
            .setExtras(
                Bundle().apply {
                    if (audioUrl != null) putString(BiliVideoPlaybackService.ExtraAudioUrl, audioUrl)
                },
            )
            .build()
        current.setMediaItem(MediaItem.Builder().setUri(url).setMediaMetadata(metadata).build())
        current.prepare()
        current.playWhenReady = autoPlay
    }

    // 全屏期间窗口内的 PlayerView 解绑，画面交给 Dialog 里的 PlayerView；退出全屏时 Dialog
    // 连同它自己的 Surface 一起销毁，这里把控制器重新绑回窗口内视图。用 LaunchedEffect 等
    // 退出全屏这一帧的 Dialog 节点先摘掉再绑定，避免两个视图在同一帧争抢画面输出。
    LaunchedEffect(fullscreen, controller, inlinePlayerView.value) {
        inlinePlayerView.value?.player = if (fullscreen) null else controller
    }

    // 全屏期间把 Activity 锁到横屏；退出时恢复原方向（Manifest 里配了 configChanges，旋转不重建）。
    DisposableEffect(fullscreen) {
        val activity = if (fullscreen) view.context.findActivity() else null
        if (activity == null) {
            onDispose {}
        } else {
            val previousOrientation = activity.requestedOrientation
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            onDispose {
                activity.requestedOrientation = previousOrientation
            }
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx -> createPlayerView(ctx).also { inlinePlayerView.value = it } },
            // 全屏期间这条 PlayerView 解绑，避免两个视图同时抢同一路播放器的画面输出。
            update = { playerView -> playerView.player = if (fullscreen) null else controller },
            onRelease = { playerView ->
                playerView.player = null
                inlinePlayerView.value = null
            },
        )
        if (controller != null) {
            VideoCornerButton(
                icon = FullscreenIcon,
                contentDescription = "全屏播放",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                onClick = { fullscreen = true },
            )
        }
        if (fullscreen) {
            FullscreenPlayerDialog(
                controller = controller,
                onExit = { fullscreen = false },
            )
        }
    }
}

/** 全屏播放弹层：铺满整窗的 Dialog，隐藏系统栏，自带右上角退出按钮（返回键同样退出）。 */
@Composable
private fun FullscreenPlayerDialog(
    controller: MediaController?,
    onExit: () -> Unit,
) {
    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        // Dialog 是独立窗口：系统栏要在它自己的 InsetsController 上隐藏，退出时恢复，
        // 否则隐藏的是 Activity 窗口，盖在 Dialog 下的系统栏还在。
        val dialogView = LocalView.current
        DisposableEffect(dialogView) {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
                ?: dialogView.context.findActivity()?.window
            val insetsController = window?.let { WindowInsetsControllerCompat(it, dialogView) }
            insetsController?.apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            onDispose {
                insetsController?.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx -> createPlayerView(ctx) },
                update = { playerView -> playerView.player = controller },
                // 退出全屏时解开对控制器的监听并释放 Surface，控制器本身继续由外层持有。
                onRelease = { playerView -> playerView.player = null },
            )
            VideoCornerButton(
                icon = ExitFullscreenIcon,
                contentDescription = "退出全屏",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                onClick = onExit,
            )
        }
    }
}

/** 播放区角落的圆形按钮：半透明黑底白图标，在窗口内播放器与全屏上都看得清。 */
@Composable
private fun VideoCornerButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = Color.White,
        )
    }
}

/** 播放器视图：自带进度条与播放 / 暂停，播放时屏幕常亮，缓冲时也保留上一帧画面。 */
@OptIn(UnstableApi::class)
private fun createPlayerView(context: Context): PlayerView =
    PlayerView(context).apply {
        useController = true
        keepScreenOn = true
        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
        setKeepContentOnPlayerReset(true)
    }

/** 一路往上找 ContextWrapper，拿到真正承载窗口的 Activity。 */
private fun Context.findActivity(): ComponentActivity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        current = current.baseContext
    }
    return null
}

/** 进入全屏图标（四角向外，Material fullscreen 路径）。 */
private val FullscreenIcon: ImageVector = ImageVector.Builder(
    name = "Fullscreen",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.White)) {
        moveTo(7f, 14f)
        horizontalLineTo(5f)
        verticalLineTo(19f)
        horizontalLineTo(10f)
        verticalLineTo(17f)
        horizontalLineTo(7f)
        verticalLineTo(14f)
        close()
        moveTo(5f, 10f)
        horizontalLineTo(7f)
        verticalLineTo(7f)
        horizontalLineTo(10f)
        verticalLineTo(5f)
        horizontalLineTo(5f)
        verticalLineTo(10f)
        close()
        moveTo(17f, 17f)
        horizontalLineTo(14f)
        verticalLineTo(19f)
        horizontalLineTo(19f)
        verticalLineTo(14f)
        horizontalLineTo(17f)
        verticalLineTo(17f)
        close()
        moveTo(14f, 5f)
        verticalLineTo(7f)
        horizontalLineTo(17f)
        verticalLineTo(10f)
        horizontalLineTo(19f)
        verticalLineTo(5f)
        horizontalLineTo(14f)
        close()
    }
}.build()

/** 退出全屏图标（四角向内，Material fullscreen_exit 路径）。 */
private val ExitFullscreenIcon: ImageVector = ImageVector.Builder(
    name = "FullscreenExit",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(fill = SolidColor(Color.White)) {
        moveTo(5f, 16f)
        horizontalLineTo(8f)
        verticalLineTo(19f)
        horizontalLineTo(10f)
        verticalLineTo(14f)
        horizontalLineTo(5f)
        verticalLineTo(16f)
        close()
        moveTo(8f, 8f)
        horizontalLineTo(5f)
        verticalLineTo(10f)
        horizontalLineTo(10f)
        verticalLineTo(5f)
        horizontalLineTo(8f)
        verticalLineTo(8f)
        close()
        moveTo(14f, 19f)
        horizontalLineTo(16f)
        verticalLineTo(16f)
        horizontalLineTo(19f)
        verticalLineTo(14f)
        horizontalLineTo(14f)
        verticalLineTo(19f)
        close()
        moveTo(16f, 8f)
        verticalLineTo(5f)
        horizontalLineTo(14f)
        verticalLineTo(10f)
        horizontalLineTo(19f)
        verticalLineTo(8f)
        horizontalLineTo(16f)
        close()
    }
}.build()
