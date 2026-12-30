package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/** 开场光圈与遮罩总时长：与 Java 版 GlowController 的播放时长一致（1.5 秒）。 */
internal const val OobeGlowDurationMillis = 1500
internal const val OobeGlowDurationSeconds = 1.5f

/** 2π（Float 精度），与 glow.glsl 的调色板同一口径。 */
private const val OobeGlowTwoPi = 6.2831855f

/** 圆环与遮罩径向渐变的采样段数：24 段足以让环带与柔边肉眼无差。 */
private const val OobeGlowRingStops = 24
private const val OobeGlowMaskStops = 24

/** 圆环厚度的归一化值，对应 glow.glsl 的 uCircleThickness。 */
private const val OobeGlowRingThickness = 0.4f

/** 遮罩厚度与延迟，对应 glow.glsl 的 uMaskThickness / uMaskDelay。 */
private const val OobeGlowMaskThickness = 0.3f
private const val OobeGlowMaskDelay = 0.3f

private fun oobeGlowEaseOutQuad(x: Float): Float = 1f - (1f - x) * (1f - x)

/** glow.glsl 的 getColor：三通道相移余弦调色板，p 已含 0.25 偏移。 */
private fun oobeGlowColor(p: Float): Color = Color(
    red = 0.5f + 0.5f * cos(OobeGlowTwoPi * (p + 0f)),
    green = 0.5f + 0.5f * cos(OobeGlowTwoPi * (p + 0.1f)),
    blue = 0.5f + 0.5f * cos(OobeGlowTwoPi * (p + 0.2f)),
    alpha = 1f,
)

/**
 * OOBE 开屏的流光入场遮罩：复刻 Java 版 glow.glsl 的开场光圈与圆形遮罩部分
 * （uShowCircle 段的全部参数：0.9 倍速、1.4 缓动、0.4 厚度、Screen + 0.04 Add 混色）。
 *
 * 效果：一开始整屏是纯黑遮罩（对应 shader 里 mix(vec3(0.0), ..., mask) 的纯黑底），
 * 随后从品牌 logo 中心向外打开一个圆形孔洞（easeOutQuad + smoothstep 柔边），
 * 跟随水波纹逐步淡入底下的 Foreground Blur 背景；同时一圈彩虹色光环从中心向外扩散，
 * 环带颜色与强度曲线与 shader 一致。
 * [time] 为已播放秒数（0..[OobeGlowDurationSeconds]），[centerInRoot] 给出圆心在根坐标的
 * 位置（品牌图标列的中心），超出时长后本层直接不绘制。
 */
@Composable
internal fun OobeGlowOverlay(
    time: () -> Float,
    centerInRoot: () -> Offset,
    modifier: Modifier = Modifier,
) {
    var originInRoot by remember { mutableStateOf(Offset.Zero) }
    val maskColor = Color.Black
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { originInRoot = it.positionInRoot() },
    ) {
        val t = time()
        if (t >= OobeGlowDurationSeconds) return@Canvas
        val width = size.width
        val height = size.height
        val maxDimension = max(width, height)
        if (maxDimension <= 0f) return@Canvas
        val reference = centerInRoot()
        val centerY = if (reference == Offset.Zero) height / 2f else reference.y - originInRoot.y
        val center = Offset(width / 2f, centerY)

        // 圆环：animatedTime = t * uCircleSpeed(0.9)，仅在 1.0 之前出现。
        val ringTime = t * 0.9f
        if (ringTime <= 1f) {
            // clamp(animatedTime / (1.4 - animatedTime * 0.4), 0, 1)
            val animated = (ringTime / (1.4f - ringTime * 0.4f)).coerceIn(0f, 1f)
            val outerPx = animated * maxDimension
            if (outerPx > 0.5f) {
                // 归一化 dist = s * animated；g = map(dist, outer, inner, 0, 1)，
                // 环带强度 parabola(g, 3) = (4g(1-g))^3，首尾归零。
                val screenStops = Array(OobeGlowRingStops + 1) { index ->
                    val s = index.toFloat() / OobeGlowRingStops
                    val g = (animated * (1f - s) / OobeGlowRingThickness).coerceIn(0f, 1f)
                    val v = 4f * g * (1f - g)
                    val intensity = v * v * v
                    s to oobeGlowColor(g + 0.25f).copy(alpha = intensity)
                }
                drawCircle(
                    brush = Brush.radialGradient(*screenStops, center = center, radius = outerPx),
                    radius = outerPx,
                    center = center,
                    blendMode = BlendMode.Screen,
                )
                // uCircleAddBlend：在 Screen 之上再叠一层 0.04 倍加色。
                val addStops = Array(OobeGlowRingStops + 1) { index ->
                    val s = index.toFloat() / OobeGlowRingStops
                    val g = (animated * (1f - s) / OobeGlowRingThickness).coerceIn(0f, 1f)
                    val v = 4f * g * (1f - g)
                    val intensity = v * v * v
                    s to oobeGlowColor(g + 0.25f).copy(alpha = intensity * 0.04f)
                }
                drawCircle(
                    brush = Brush.radialGradient(*addStops, center = center, radius = outerPx),
                    radius = outerPx,
                    center = center,
                    blendMode = BlendMode.Plus,
                )
            }
        }

        // 圆形遮罩：radius = easeOutQuad(min(t * 0.9 - 0.3, 1))，柔边宽 ±0.3。
        // 孔内透出舞台背景（mask = 1），孔外铺纯黑遮罩（mask = 0），开场整屏黑着随水波纹淡入。
        val raw = t * 0.9f - OobeGlowMaskDelay
        val maskRadius = oobeGlowEaseOutQuad(min(raw, 1f))
        val inner = maskRadius - OobeGlowMaskThickness
        val outerMask = maskRadius + OobeGlowMaskThickness
        if (outerMask <= 0f) {
            drawRect(color = maskColor)
        } else {
            val maskStops = Array(OobeGlowMaskStops + 1) { index ->
                val s = index.toFloat() / OobeGlowMaskStops
                val u = ((s * outerMask - inner) / (OobeGlowMaskThickness * 2f)).coerceIn(0f, 1f)
                val alpha = u * u * (3f - 2f * u)
                s to maskColor.copy(alpha = alpha)
            }
            drawRect(
                brush = Brush.radialGradient(*maskStops, center = center, radius = outerMask * maxDimension),
            )
        }
    }
}
