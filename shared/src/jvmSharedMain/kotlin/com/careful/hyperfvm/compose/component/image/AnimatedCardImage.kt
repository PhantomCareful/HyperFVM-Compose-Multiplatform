package com.careful.hyperfvm.compose.component.image

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.cardanim.CardAnimPoster
import com.careful.hyperfvm.compose.data.cardanim.CardAnimState
import com.careful.hyperfvm.compose.data.cardanim.CardAnimation
import com.careful.hyperfvm.compose.data.cardanim.CardAnimations
import com.careful.hyperfvm.compose.data.cardanim.FrameBox
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.rememberAppInForeground
import kotlin.math.min
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator

/** 帧时钟的帧率下限 / 上限，避免异常数据把播放循环拖垮。 */
private const val MinPlaybackFps = 1f
private const val MaxPlaybackFps = 60f

/** 播放时预取的后续帧数（每次切帧触发一次预取）。 */
private const val PrefetchWindow = 4

/**
 * 所有播放器共用的播放时间原点。
 *
 * 同一帧率的动画按同一时间轴算帧号，会在同一时刻切帧：多个播放器的唤醒与绘制
 * 可以被系统合并到同一个时间片里，而不是各自错峰唤醒。
 */
private val PlaybackEpochNanos = System.nanoTime()

/**
 * 防御卡形态大图 / 武器外显动态图。
 *
 * 数据与后台渲染由 [CardAnimations] 负责，本组件只做三件事：
 * - 加载中在图片原位置居中显示 [CircularProgressIndicator] 占位；
 * - 就绪后按 SWF 帧率循环播放，每帧按归一化位置贴到所有帧共用的公共画布上，
 *   公共画布按 Fit 居中铺进可用区域；
 * - 下载 / 渲染失败时回退到 [PackImage] 显示的静态大图；[staticImageId] 为 null（武器动态图
 *   没有对应的静态图）时保持空白占位。
 *
 * 帧解码全部在后台线程完成，加载与解码期间不阻塞界面，页面转场不受影响。
 *
 * [blendMode] 为 [BlendMode.Plus] 时按加色混合到卡片底色上，对应游戏里添加了
 * `blendMode = BlendMode.ADD` 的特效（如诸神之盾光球层，SWF 里的黑色占位底在加色下透明）。
 *
 * [gameAssets] 为 true 时静态回退改走 [GameCardImage]（官方 CDN 的游戏大图），不依赖
 * App 数据包，用于「本期新卡」这类必须第一时间看到内容的场景。
 */
@Composable
internal fun AnimatedCardImage(
    formId: String,
    staticImageId: String? = null,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    blendMode: BlendMode = BlendMode.SrcOver,
    gameAssets: Boolean = false,
) {
    val env = LocalAppEnv.current
    val packVersion by PackImages.version.collectAsState()
    val stateFlow = remember(formId) { CardAnimations.stateFlow(formId) }
    val state by stateFlow.collectAsState()
    LaunchedEffect(env, formId, packVersion) {
        CardAnimations.ensure(env, formId)
    }
    when (val current = state) {
        CardAnimState.Loading -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = null,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        is CardAnimState.Ready -> {
            AnimatedFramePlayer(
                animation = current.animation,
                staticImageId = staticImageId,
                contentDescription = contentDescription,
                modifier = modifier,
                blendMode = blendMode,
                gameAssets = gameAssets,
            )
        }
        CardAnimState.Unavailable -> {
            StaticAnimFallback(
                staticImageId = staticImageId,
                contentDescription = contentDescription,
                modifier = modifier,
                gameAssets = gameAssets,
            )
        }
    }
}

/**
 * 动图不可用时的回退：有静态图就用 [gameAssets] 对应的图片源
 * （[GameCardImage] 或数据包的 [PackImage]），没有（武器动态图）时保持空白占位。
 */
@Composable
private fun StaticAnimFallback(
    staticImageId: String?,
    contentDescription: String?,
    modifier: Modifier,
    gameAssets: Boolean = false,
) {
    if (staticImageId != null) {
        if (gameAssets) {
            GameCardImage(
                id = staticImageId,
                modifier = modifier,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
            )
        } else {
            PackImage(
                id = staticImageId,
                modifier = modifier,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
            )
        }
    } else {
        Box(modifier = modifier)
    }
}

/**
 * 动图的静态海报帧（导出长图用）：与 [AnimatedCardImage] 同一套 Fit 口径，
 * 把 [CardAnimPoster.frameBox] 那一帧贴回公共画布，画面与播放到该帧时一致；
 * [poster] 为 null（动图不可用或渲染失败）时回退静态图 / 空白占位。
 */
@Composable
internal fun AnimatedCardPoster(
    poster: CardAnimPoster?,
    staticImageId: String? = null,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    blendMode: BlendMode = BlendMode.SrcOver,
) {
    if (poster == null) {
        StaticAnimFallback(
            staticImageId = staticImageId,
            contentDescription = contentDescription,
            modifier = modifier,
        )
        return
    }
    Canvas(modifier = modifier) {
        drawAnimationFrame(
            animation = poster.animation,
            frameBox = poster.frameBox,
            bitmap = poster.bitmap,
            blendMode = blendMode,
        )
    }
}

/** 当前画面上显示的一帧；[bitmap] 为 null 表示该帧是空帧（整帧透明）。 */
private class FrameDisplay(
    val animation: CardAnimation,
    val index: Int,
    val bitmap: ImageBitmap?,
)

/**
 * 取 [index] 帧交给界面显示：缓存命中立即回调，未命中挂起在后台解码（期间保留上一帧）；
 * [onReady] 收到 null 表示该帧读取 / 解码失败。
 */
private suspend fun loadFrameForDisplay(
    animation: CardAnimation,
    index: Int,
    onReady: (FrameDisplay?) -> Unit,
) {
    if (index !in animation.boxes.indices) return
    if (animation.boxes[index].isEmpty) {
        onReady(FrameDisplay(animation, index, null))
        return
    }
    val cached = CardAnimations.peekFrame(animation, index)
    if (cached != null) {
        onReady(FrameDisplay(animation, index, cached))
        return
    }
    val bitmap = CardAnimations.loadFrame(animation, index)
    onReady(bitmap?.let { FrameDisplay(animation, index, it) })
}

@Composable
private fun AnimatedFramePlayer(
    animation: CardAnimation,
    staticImageId: String?,
    contentDescription: String?,
    modifier: Modifier,
    blendMode: BlendMode,
    gameAssets: Boolean = false,
) {
    val foreground = rememberAppInForeground()
    // 同一时间轴上动画版本更新时保留旧画面，等新版本首帧解码好再替换
    var display by remember(animation.formId) { mutableStateOf<FrameDisplay?>(null) }
    var failed by remember(animation) { mutableStateOf(false) }

    // 帧时钟：按 SWF 帧率定时推进，而不是每 vsync 轮询——每 vsync 一次帧回调会让刷新率与 CPU
    // 长期钉在高频，停留几分钟就明显发热；这里只在该切帧的时刻醒来一次，并在同一协程里取帧、
    // 更新画面，每帧只重组 / 重绘一次。退到后台暂停，回来按共享时间轴直接跳到当前时刻的帧。
    LaunchedEffect(animation, foreground) {
        if (!foreground) return@LaunchedEffect
        val frameCount = animation.frameCount
        if (frameCount <= 0) return@LaunchedEffect
        val fps = animation.frameRate.coerceIn(MinPlaybackFps, MaxPlaybackFps)
        val periodNanos = 1_000_000_000.0 / fps
        var shown = -1
        var showJob: Job? = null
        var prefetchJob: Job? = null
        while (true) {
            val tick = ((System.nanoTime() - PlaybackEpochNanos).coerceAtLeast(0L) / periodNanos).toLong()
            val index = (tick % frameCount).toInt()
            if (index != shown) {
                shown = index
                // 取消上一帧尚未完成的加载与预取：旧帧晚到会盖掉新帧，预取也以最新帧为准
                showJob?.cancel()
                showJob = launch(start = CoroutineStart.UNDISPATCHED) {
                    loadFrameForDisplay(animation, index) { frame ->
                        if (frame != null) {
                            failed = false
                            display = frame
                        } else {
                            val current = display
                            // 新版本首帧就失败时才回退静态图；同一版本个别帧失败保留上一帧继续播
                            if (current == null || current.animation !== animation) {
                                if (current != null) display = null
                                failed = true
                            }
                        }
                    }
                }
                prefetchJob?.cancel()
                prefetchJob = launch {
                    CardAnimations.prefetch(animation, (index + 1) % frameCount, PrefetchWindow)
                }
            }
            val nextAt = PlaybackEpochNanos + ((tick + 1) * periodNanos).toLong()
            val waitMs = ((nextAt - System.nanoTime()) + 999_999L) / 1_000_000L
            delay(waitMs.coerceAtLeast(1L))
        }
    }

    val current = display
    if (current == null) {
        if (failed) {
            StaticAnimFallback(
                staticImageId = staticImageId,
                contentDescription = contentDescription,
                modifier = modifier,
                gameAssets = gameAssets,
            )
        } else {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = null,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        return
    }
    val frameBox = current.animation.boxes.getOrNull(current.index)?.takeIf { !it.isEmpty }
    Canvas(modifier = modifier) {
        val bitmap = current.bitmap ?: return@Canvas
        val box = frameBox ?: return@Canvas
        drawAnimationFrame(
            animation = current.animation,
            frameBox = box,
            bitmap = bitmap,
            blendMode = blendMode,
        )
    }
}

/**
 * 把一帧贴到公共画布上：公共画布按 Fit 居中铺进可用区域，不裁切任何一帧，
 * 也不要求与静态图同尺寸；循环播放与导出图的静态海报帧共用这一套定位。
 */
private fun DrawScope.drawAnimationFrame(
    animation: CardAnimation,
    frameBox: FrameBox,
    bitmap: ImageBitmap,
    blendMode: BlendMode,
) {
    val canvasWidth = size.width
    val canvasHeight = size.height
    val unionWidth = animation.canvasWidth
    val unionHeight = animation.canvasHeight
    if (canvasWidth <= 0f || canvasHeight <= 0f || unionWidth <= 0 || unionHeight <= 0) return
    // 公共画布按 Fit 居中铺进可用区域
    val fit = min(canvasWidth / unionWidth, canvasHeight / unionHeight)
    if (fit <= 0f) return
    val originX = (canvasWidth - unionWidth * fit) * 0.5f
    val originY = (canvasHeight - unionHeight * fit) * 0.5f
    val left = originX + frameBox.left * unionWidth * fit
    val top = originY + frameBox.top * unionHeight * fit
    withTransform({
        translate(left, top)
        scale(fit, fit, pivot = Offset.Zero)
    }) {
        drawImage(
            image = bitmap,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bitmap.width, bitmap.height),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(bitmap.width, bitmap.height),
            blendMode = blendMode,
            filterQuality = FilterQuality.Medium,
        )
    }
}
