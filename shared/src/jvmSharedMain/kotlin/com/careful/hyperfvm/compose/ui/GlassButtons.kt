package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 顶栏里的图标按钮：柔光玻璃下换成 OS4 的玻璃胶囊按钮，轻透磨砂下保持原生 [IconButton]。
 *
 * [GlassIconButton] 没有 enabled 参数：禁用时吞掉点击并压暗内容，避免误触。
 * 压暗只套在 content 外层、不挂到 [GlassIconButton] 的 modifier 上：玻璃按钮的阴影
 * 画在节点 bounds 之外，整颗按钮套 alpha 图层会把外扩阴影裁成矩形。
 * 放在 [top.yukonga.miuix.kmp.glass.GlassTopAppBar] 内会自动继承顶栏的材质与滚动胶囊。
 */
@Composable
fun AppTopBarIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (LocalAppSettings.current.isGlassStyle) {
        GlassIconButton(
            onClick = { if (enabled) onClick() },
            modifier = modifier,
            content = {
                Box(
                    modifier = Modifier.alpha(if (enabled) 1f else 0.4f),
                    contentAlignment = Alignment.Center,
                ) {
                    content()
                }
            },
        )
        return
    }
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
}

/**
 * 顶栏图标的风格分派：柔光玻璃下换 28dp 的 Glass 图标集，轻透磨砂下保持基础 24dp 图标。
 *
 * 玻璃顶栏的按钮是 44dp 圆钮、按 28dp 画布设计，塞 24dp 图标会显小；
 * 原生 [IconButton] 反倒吃不下 28dp 的尺寸。
 *
 * @param base 轻透磨砂用的基础 24dp 图标（见 [AppIcons]）。
 * @param glass 柔光玻璃用的 28dp 图标（见 [AppIcons] 的 Glass 前缀项）。
 */
@Composable
fun AppTopBarIcon(
    base: ImageVector,
    glass: ImageVector,
    contentDescription: String?,
) {
    Icon(
        imageVector = if (LocalAppSettings.current.isGlassStyle) glass else base,
        contentDescription = contentDescription,
    )
}

/**
 * 顶栏里的彩色图像：第三方站点图标这类不能取色的图标用它。
 *
 * 尺寸与 [AppTopBarIcon] 同一套规则（柔光玻璃 28dp、轻透磨砂 24dp），
 * 但 [tint] 保持 Unspecified，保留图标本身的颜色。
 */
@Composable
fun AppTopBarImage(
    painter: Painter,
    contentDescription: String?,
) {
    Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = Modifier.size(if (LocalAppSettings.current.isGlassStyle) 28.dp else 24.dp),
        tint = Color.Unspecified,
    )
}

/**
 * 顶栏搜索框展开时右侧的取消动作。
 *
 * 柔光玻璃下是 demo 同款的实色圆钮：44dp 圆底取 surfaceContainerHigh——
 * 与输入框（`InputField` 默认底色）同一种材质，× 图标用正文色。
 * 这里不能用 [GlassIconButton]：它继承顶栏材质，而页面停在顶部时顶栏的材质进度是 0，
 * 按钮整个透明，看起来就像没有背景。
 * 轻透磨砂下保持与 miuix `SearchBar` 一致的文字「取消」。
 * 调用方负责滑出 / 滑回的过渡，这里只提供两种形态本身。
 */
@Composable
fun AppSearchCancelAction(
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalAppSettings.current.isGlassStyle) {
        IconButton(
            onClick = onCancel,
            modifier = modifier
                .size(44.dp)
                .background(MiuixTheme.colorScheme.surfaceContainerHigh, CircleShape),
        ) {
            Icon(
                imageVector = AppIcons.Close,
                contentDescription = "取消",
                modifier = Modifier.size(24.dp),
                tint = MiuixTheme.colorScheme.onSurface,
            )
        }
        return
    }
    Text(
        text = "取消",
        modifier = modifier.clickable(interactionSource = null, indication = null, onClick = onCancel),
        style = MiuixTheme.textStyles.main,
        color = MiuixTheme.colorScheme.primary,
    )
}
