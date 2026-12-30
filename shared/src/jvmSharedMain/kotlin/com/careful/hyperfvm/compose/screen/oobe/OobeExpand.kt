package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import top.yukonga.miuix.kmp.nav.runtime.NavProgrammaticEasing

/** 一镜到底展开的时长与曲线，与 miuix 导航程序化 push 同一口径（500ms + 弹簧烘焙 easing）。 */
private const val OobeExpandDurationMillis = 500

/** 取不到源矩形时退回的居中起始缩放，与 NavTransitions.Expansion 的 initialScale 一致。 */
private const val OobeExpandFallbackScale = 0.85f

/** 展开起始圆角兜底（fd 源半径优先），与 NavTransitions.Expansion 的 cornerRadius 一致。 */
private val OobeExpandCornerRadius = 28.dp

/** 一镜到底展开的一帧几何（本地像素坐标），算法移植自 miuix-nav 的 navExpandFrame。 */
internal data class OobeExpandFrame(
    val progress: Float,
    val bounds: Rect,
    val scale: Float,
    val cornerRadius: Float,
    val hasSource: Boolean,
)

/**
 * 展开进度重映射：首尾各留一段平直区，中间用五次曲线平滑衔接，
 * 让展开在起点与终点都能精确停在源矩形 / 整屏，不露缝也不跳变。
 */
private fun oobeExpandProgress(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    val distance = min(p, 1f - p)
    val rest = 0.005f
    val approach = 0.08f
    if (distance >= approach) return p
    if (distance <= rest) return if (p < 0.5f) 0f else 1f
    val t = (distance - rest) / (approach - rest)
    val slope = (approach - rest) / approach
    val eased = approach * t * t * t * (
        10f - 4f * slope + t * (-15f + 7f * slope + t * (6f - 3f * slope))
        )
    return if (p < 0.5f) eased else 1f - eased
}

/** 区间内平滑过渡（smoothstep），与 miuix 的 navExpandFraction 一致。 */
private fun oobeExpandFraction(progress: Float, start: Float, end: Float): Float {
    val t = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun oobeExpandLerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

/**
 * 按 miuix 的一镜到底几何算一帧：横向先铺开给圆角让位、纵向按剩余量收敛，
 * 偏移的源矩形会在展开过程中逐步居中；内容整体等比缩放（不拉伸文字）。
 */
internal fun oobeExpandFrame(
    start: Rect,
    hasSource: Boolean,
    width: Float,
    height: Float,
    progress: Float,
    sourceCornerRadius: Float,
    cornerRadius: Float,
    targetCornerRadius: Float,
): OobeExpandFrame {
    val p = oobeExpandProgress(progress)
    val remaining = 1f - p
    val horizontalRemaining = remaining * (1f - p * remaining * remaining)
    val horizontalProgress = 1f - horizontalRemaining
    val horizontalAsymmetry = horizontalRemaining.pow(1f + 2f * oobeExpandFraction(horizontalProgress, 0f, 1f))
    val asymmetry = remaining.pow(1f + 2f * oobeExpandFraction(p, 0f, 1f))
    val horizontalInset = min(start.left, width - start.right)
    val verticalInset = min(start.top, height - start.bottom)
    val bounds = Rect(
        left = horizontalInset * horizontalRemaining + (start.left - horizontalInset) * horizontalAsymmetry,
        top = verticalInset * remaining + (start.top - verticalInset) * asymmetry,
        right = width - horizontalInset * horizontalRemaining - (width - start.right - horizontalInset) * horizontalAsymmetry,
        bottom = height - verticalInset * remaining - (height - start.bottom - verticalInset) * asymmetry,
    )
    val movingRadius = max(max(sourceCornerRadius, cornerRadius), targetCornerRadius)
    return OobeExpandFrame(
        progress = p,
        bounds = bounds,
        scale = max(bounds.width / width, bounds.height / height),
        cornerRadius = oobeExpandLerp(
            oobeExpandLerp(sourceCornerRadius, movingRadius, oobeExpandFraction(p, 0f, 0.5f)),
            targetCornerRadius,
            oobeExpandFraction(p, 0.5f, 1f),
        ),
        hasSource = hasSource,
    )
}

/** 把根坐标里的源矩形换算到宿主本地坐标并求一帧；源无效时退回居中的 0.85 矩形。 */
private fun oobeExpandFrameFor(
    source: Rect?,
    hostOrigin: Offset,
    hostWidth: Float,
    hostHeight: Float,
    progress: Float,
    cornerRadius: Float,
): OobeExpandFrame {
    val viewport = Rect(0f, 0f, hostWidth, hostHeight)
    val localSource = source
        ?.let { Rect(it.left - hostOrigin.x, it.top - hostOrigin.y, it.right - hostOrigin.x, it.bottom - hostOrigin.y) }
        ?.takeIf { it.isFinite && !it.isEmpty }
        ?.intersect(viewport)
        ?.takeUnless { it.isEmpty }
    val start = localSource ?: Rect(
        left = hostWidth * (1f - OobeExpandFallbackScale) / 2f,
        top = hostHeight * (1f - OobeExpandFallbackScale) / 2f,
        right = hostWidth * (1f + OobeExpandFallbackScale) / 2f,
        bottom = hostHeight * (1f + OobeExpandFallbackScale) / 2f,
    )
    val sourceRadius = localSource?.let { min(it.width, it.height) / 2f } ?: cornerRadius
    return oobeExpandFrame(
        start = start,
        hasSource = localSource != null,
        width = hostWidth,
        height = hostHeight,
        progress = progress,
        sourceCornerRadius = sourceRadius,
        cornerRadius = cornerRadius,
        targetCornerRadius = 0f,
    )
}

/**
 * 展开裁剪轮廓：返回 reveal 尺寸的圆角矩形而不是铺满整个节点。
 *
 * graphicsLayer 的 shape 轮廓按节点自身坐标解释，而展开时节点仍是全屏大小、
 * 只靠 scale 把 reveal 区域缩放到目标 bounds，用 RoundedCornerShape 会按整屏轮廓裁，
 * 起点就露不出按钮大小的小圆角窗口。
 */
private class OobeRevealShape(
    private val revealWidth: Float,
    private val revealHeight: Float,
    private val cornerRadius: Float,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        if (revealWidth <= 0f || revealHeight <= 0f) {
            Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        } else {
            Outline.Rounded(
                RoundRect(
                    rect = Rect(0f, 0f, revealWidth, revealHeight),
                    cornerRadius = CornerRadius(cornerRadius),
                ),
            )
        }
}

/**
 * 一镜到底展开层：从 [source]（根坐标里的按钮矩形）长出一块圆角容器并铺满全屏，
 * 内部是 [content]，容器底色 [containerColor] 铺底。
 *
 * 算法按 miuix-nav 的 Expansion 转场逐项移植：外层按 bounds 平移 + 等比缩放 + 圆角裁剪，
 * 内层把内容水平居中进 reveal 区域；[source] 为 null 时直接透传显示 [content]（无动画、
 * 不拦截触摸），用于主界面平时的挂载状态。[source] 不为 null 时播放 500ms 展开动画，
 * 结束后回调 [onFinished]（由调用方卸掉展开状态）；动画期间吞掉全部触摸事件。
 *
 * [collapse] 为 true 时反向播放：从铺满全屏的整页收回到 [source] 的按钮矩形，
 * 供介绍页返回欢迎页时做反向一镜到底（首帧 progress 就是 1，即整页终态）。
 */
@Composable
internal fun OobeExpandReveal(
    source: Rect?,
    containerColor: Color,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    collapse: Boolean = false,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(if (collapse) 1f else 0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    var hostOrigin by remember { mutableStateOf(Offset.Zero) }
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    val cornerRadiusPx = with(LocalDensity.current) { OobeExpandCornerRadius.toPx() }
    val active = source != null

    LaunchedEffect(source, collapse) {
        if (source == null) return@LaunchedEffect
        val start = if (collapse) 1f else 0f
        val end = if (collapse) 0f else 1f
        progress.snapTo(start)
        progress.animateTo(
            targetValue = end,
            animationSpec = tween(durationMillis = OobeExpandDurationMillis, easing = NavProgrammaticEasing),
        )
        currentOnFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                hostOrigin = coordinates.positionInRoot()
                hostSize = coordinates.size
            }
            .then(
                if (active) {
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val hostWidth = hostSize.width.toFloat()
                    val hostHeight = hostSize.height.toFloat()
                    if (!active || hostWidth <= 0f || hostHeight <= 0f) {
                        // 展开尚未拿到宿主尺寸时先隐藏，避免第一帧把整页露出来闪一下；
                        // 收缩的首帧 progress 就是 1（整页终态），不能隐藏。
                        alpha = if (active && !collapse) 0f else 1f
                        clip = false
                        return@graphicsLayer
                    }
                    val frame = oobeExpandFrameFor(
                        source = source,
                        hostOrigin = hostOrigin,
                        hostWidth = hostWidth,
                        hostHeight = hostHeight,
                        progress = progress.value,
                        cornerRadius = cornerRadiusPx,
                    )
                    val revealWidth = frame.bounds.width / frame.scale
                    val revealHeight = frame.bounds.height / frame.scale
                    val revealRadius = min(frame.cornerRadius / frame.scale, min(revealWidth, revealHeight) / 2f)
                    alpha = if (frame.hasSource) {
                        1f
                    } else {
                        oobeExpandFraction(frame.progress, 0f, 0.25f)
                    }
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = frame.bounds.left
                    translationY = frame.bounds.top
                    scaleX = frame.scale
                    scaleY = frame.scale
                    shape = OobeRevealShape(revealWidth, revealHeight, revealRadius)
                    clip = true
                }
                .background(containerColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val hostWidth = hostSize.width.toFloat()
                        val hostHeight = hostSize.height.toFloat()
                        if (!active || hostWidth <= 0f || hostHeight <= 0f) {
                            translationX = 0f
                            return@graphicsLayer
                        }
                        val frame = oobeExpandFrameFor(
                            source = source,
                            hostOrigin = hostOrigin,
                            hostWidth = hostWidth,
                            hostHeight = hostHeight,
                            progress = progress.value,
                            cornerRadius = cornerRadiusPx,
                        )
                        translationX = (frame.bounds.width / frame.scale - size.width) / 2f
                    },
            ) {
                content()
            }
        }
    }
}
