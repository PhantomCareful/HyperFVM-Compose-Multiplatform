package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 欢迎页入场动画的两段曲线：前半段软着、后半段回弹收尾。 */
private val OobeSinOut = CubicBezierEasing(0.39f, 0.575f, 0.565f, 1f)
private val OobeCubicOut = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)

/**
 * OOBE 欢迎页：动态色块背景上摆品牌图标与大标题，底部居中是玻璃圆形右箭头按钮。
 *
 * 布局沿用 Java 版的 30/40/20 权重分布：品牌列贴中部区域顶端居中、圆钮贴中部区域底端居中。
 * 首次进入播放入场动画：开场流光从品牌图标中心扩散（[OobeGlowOverlay]），
 * 图标从 0.5 倍弹性放大到 1 倍并淡入，约 1.34 秒后圆钮淡入 + 0.9→1 放大并解除禁用
 * （对齐 Java 版的节奏）。[playIntro] 只在首次进入为 true，离开后再返回直接显示终态；
 * 进入后在内部用 [remember] 固定首帧取值，避免回调刷新状态触发重启而中断动画。
 * 点圆钮会带上按钮矩形回调 [onNext]，由 [OobeFlow] 做一镜到底展开到软件介绍页。
 */
@Composable
internal fun OobeWelcomeScreen(
    playIntro: Boolean,
    onIntroStarted: () -> Unit,
    onNext: (Rect) -> Unit,
) {
    val intro = remember { playIntro }
    val brandScale = remember { Animatable(if (intro) 0.5f else 1f) }
    val brandAlpha = remember { Animatable(if (intro) 0f else 1f) }
    val buttonAlpha = remember { Animatable(if (intro) 0f else 1f) }
    val buttonScale = remember { Animatable(if (intro) 0.9f else 1f) }
    val glowTime = remember { Animatable(if (intro) 0f else OobeGlowDurationSeconds) }
    var buttonReady by remember { mutableStateOf(!intro) }
    var brandCenterInRoot by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(intro) {
        if (!intro) return@LaunchedEffect
        onIntroStarted()
        coroutineScope {
            launch { brandAlpha.animateTo(1f, tween(durationMillis = 60, easing = LinearEasing)) }
            launch {
                brandScale.animateTo(0.95f, tween(durationMillis = 440, easing = OobeSinOut))
                brandScale.animateTo(1f, tween(durationMillis = 700, easing = OobeCubicOut))
            }
            launch {
                glowTime.animateTo(
                    targetValue = OobeGlowDurationSeconds,
                    animationSpec = tween(durationMillis = OobeGlowDurationMillis, easing = LinearEasing),
                )
            }
            launch {
                delay(1340)
                coroutineScope {
                    launch { buttonAlpha.animateTo(1f, tween(durationMillis = 450, easing = OobeCubicOut)) }
                    launch { buttonScale.animateTo(1f, tween(durationMillis = 450, easing = OobeCubicOut)) }
                }
                buttonReady = true
            }
        }
    }

    OobeGlassStage { backdrop, glassColors ->
        // 开场流光在页面最底层（盖在动态色块背景之上、品牌元素之下），只在首启入场时出现。
        if (intro) {
            OobeGlowOverlay(
                time = { glowTime.value },
                centerInRoot = { brandCenterInRoot },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(30f))
            Box(modifier = Modifier.weight(40f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .onGloballyPositioned { brandCenterInRoot = it.boundsInRoot().center }
                        .graphicsLayer {
                            scaleX = brandScale.value
                            scaleY = brandScale.value
                            alpha = brandAlpha.value
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    OobeBrandIcon(backdrop = backdrop, colors = glassColors)
                    Spacer(Modifier.height(20.dp))
                    OobeBrandTitle(backdrop = backdrop, colors = glassColors)
                }
                OobeGlassCircleButton(
                    backdrop = backdrop,
                    onClick = onNext,
                    enabled = buttonReady,
                    contentDescription = "下一步",
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .graphicsLayer {
                            alpha = buttonAlpha.value
                            scaleX = buttonScale.value
                            scaleY = buttonScale.value
                        },
                )
            }
            Spacer(Modifier.weight(20f))
        }
    }
}
