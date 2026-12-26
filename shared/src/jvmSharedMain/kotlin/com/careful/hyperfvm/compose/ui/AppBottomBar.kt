package com.careful.hyperfvm.compose.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.liquid.IosLiquidGlassNavigationBar
import com.careful.hyperfvm.compose.data.settings.AppSettings
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isBouncyGlassBar
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.settings.isLiquidGlassBar
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarDefaults
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDefaults
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.edgeStroke
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 悬浮导航栏「玻璃」样式使用的圆角，比默认胶囊更圆润。 */
private val GlassBarCornerRadius = 32.dp

/** 柔光玻璃底栏的左右边距：胶囊不贴屏幕边。 */
private val GlassBottomBarSidePadding = 24.dp

/**
 * 收窄档的每项宽度：详情页只有「基本资料 / 各种数据 / 外观&子弹」这类少项底栏，铺满整行会让图标
 * 隔着半个屏幕，所以项数不超过 [CompactBarMaxItemCount] 时按这个宽度估个总宽，胶囊居中摆放。
 */
private val CompactBarItemWidth = 88.dp

/** 超出这个项数（主界面四项）照旧铺满整行。 */
private const val CompactBarMaxItemCount = 3

/** 液态玻璃胶囊的高度：与 [IosLiquidGlassNavigationBar] 里 `height(64.dp)` 一致。 */
private val LiquidGlassBarHeight = 64.dp

/** 轻透磨砂悬浮栏的高度：与 miuix `FloatingNavigationBar` 的 `defaultMinSize(minHeight = 52.dp)` 一致。 */
private val FloatingBarHeight = 52.dp

/**
 * 液态玻璃底栏的翻页按钮图标尺寸。底栏自身图标是 22dp（见 [IosLiquidGlassNavigationBar]），
 * 但液态玻璃胶囊是各档里最高的（64dp），22dp 放进翻页按钮里显小，这里单独取 28dp。
 */
private val LiquidGlassFlipIconSize = 28.dp

/** 收窄后的底栏总宽（含两侧外边距）；项数够多时返回 null，表示铺满整行。 */
private fun compactBarWidth(itemCount: Int): Dp? =
    if (itemCount <= CompactBarMaxItemCount) {
        CompactBarItemWidth * itemCount + GlassBottomBarSidePadding * 2
    } else {
        null
    }

/**
 * 当前设置下悬浮底栏胶囊的视觉高度；贴底底栏返回 null。
 *
 * 与 [AppBottomBar] 内部的样式判定同一口径，取的是胶囊本体的高度（不含底部安全区），
 * 正常字号与项数下与各组件默认值一致。翻页按钮按这个高度定直径，
 * 与底栏放同一行时上下边缘能对齐。
 */
internal fun floatingBottomBarHeight(settings: AppSettings): Dp? {
    val floating = settings.isGlassStyle || settings.useFloatingNavigationBar
    return when {
        settings.isGlassStyle && !settings.isLiquidGlassBar -> GlassNavigationBarDefaults.Height
        floating && settings.isLiquidGlassBar -> LiquidGlassBarHeight
        floating -> FloatingBarHeight
        else -> null
    }
}

/**
 * 当前设置下翻页按钮的图标尺寸，口径与各底栏样式挂钩：柔光玻璃 25dp
 * （[GlassNavigationBarDefaults.IconSize]）、液态玻璃 28dp、轻透磨砂悬浮栏 28dp
 * （[FloatingNavigationBarDefaults.IconSize]）、贴底导航栏 26dp
 * （[NavigationBarDefaults.IconSize]）。液态玻璃底栏最高、底栏图标反而最小（22dp），
 * 翻页按钮不照搬，单独取 28dp。
 */
internal fun bottomBarIconSize(settings: AppSettings): Dp {
    val floating = settings.isGlassStyle || settings.useFloatingNavigationBar
    return when {
        settings.isGlassStyle && !settings.isLiquidGlassBar -> GlassNavigationBarDefaults.IconSize
        floating && settings.isLiquidGlassBar -> LiquidGlassFlipIconSize
        floating -> FloatingNavigationBarDefaults.IconSize
        else -> NavigationBarDefaults.IconSize
    }
}

/**
 * 底栏的一项：主界面的一级导航与防御卡详情页的版块切换共用同一套定义。
 *
 * [icon] 是基础 24dp 图标，给轻透磨砂的导航栏；[glassIcon] 取 28dp 的 Glass 图标集，
 * 给柔光玻璃的底栏——玻璃组件按 28dp 画布设计，塞 24dp 图标会显小。
 * [badge] 是图标右上角的角标内容，主界面「防御卡」用它显示已有详情页的卡片数量；
 * 二级页面底栏不挂角标，保持默认的 null 即可。
 */
class AppBottomBarItem(
    val label: String,
    val icon: ImageVector,
    val glassIcon: ImageVector,
    val badge: (@Composable () -> Unit)? = null,
)

/**
 * 导航项的数字角标：primaryContainer 实心底 + onPrimaryContainer 文字，
 * 角标比 primary 浅一点，不沿用 [Badge] 默认的 error 红。
 */
@Composable
internal fun AppNavBadge(count: Int) {
    if (count <= 0) return
    Badge(
        containerColor = MiuixTheme.colorScheme.primaryContainer,
        contentColor = MiuixTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(text = count.toString())
    }
}

/**
 * 底栏的四种实现，切换时整体淡入淡出。
 *
 * 柔光玻璃的「默认」是 OS4 玻璃胶囊；「液态玻璃」两档与轻透磨砂共用同一套实现，
 * 磨砂路线下则按悬浮开关落「高光描边」胶囊或贴底导航栏。
 */
private enum class AppBottomBarKind { GlassCapsule, LiquidGlass, Floating, Flat }

/**
 * 跟随主题设置的底栏：主界面一级导航与二级页面（如防御卡数据详情页）共用。
 *
 * [selectedIndex] 的选中态跟着 Pager 的 `targetPage` 走，[onSelect] 由调用方决定
 * 是程序化翻页还是别的切换方式。四种样式都不需要调用方处理底部安全区——
 * miuix 的 Scaffold 把 bottomBar 的高度（含安全区）算进内容区底部留白。
 *
 * 项数较少（不超过 [CompactBarMaxItemCount] 项）时胶囊样式按内容收窄、居中摆放
 * （见 [compactBarWidth]），不会铺满整行。
 */
@Composable
fun AppBottomBar(
    items: List<AppBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
) {
    val settings = LocalAppSettings.current
    // 柔光玻璃固定使用悬浮底栏（设置页那行开关只展示状态），不看
    // useFloatingNavigationBar；选择结果只决定胶囊用哪套外观。
    val floating = settings.isGlassStyle || settings.useFloatingNavigationBar
    val kind = when {
        settings.isGlassStyle && !settings.isLiquidGlassBar -> AppBottomBarKind.GlassCapsule
        floating && settings.isLiquidGlassBar -> AppBottomBarKind.LiquidGlass
        floating -> AppBottomBarKind.Floating
        else -> AppBottomBarKind.Flat
    }
    // 切换样式时底栏整体淡入淡出。这里不能用 Crossfade：各档的胶囊高度不同（玻璃 54dp，
    // 磨砂浮动 52dp、液态玻璃 64dp，再叠上各自的底部安全区），而 Crossfade 的过渡容器取两档中较大的
    // 尺寸、子项默认顶部对齐——矮的那档先被顶在上方，淡出结束瞬间容器收缩，看起来就是「先偏高、
    // 再猛然掉下去一截」。
    //
    // AnimatedContent 把子项统一贴底对齐：底栏在整个过渡里始终贴着屏幕底部不动，只有容器的
    // 顶部边界随尺寸动画平滑升降（表现为内容区底部留白渐变），配合 clip = false 不让高的那档被裁切。
    // 项数少时底栏比屏幕窄，而 Scaffold 的 bottomBar 槽位左对齐摆放，这里包一层负责居中。
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        AnimatedContent(
            targetState = kind,
            transitionSpec = {
                (fadeIn(tween(ThemeStyleFadeMillis)) togetherWith fadeOut(tween(ThemeStyleFadeMillis)))
                    .using(SizeTransform(clip = false) { _, _ -> tween(ThemeStyleFadeMillis) })
            },
            contentAlignment = Alignment.BottomCenter,
            label = "appBottomBarStyle",
        ) { barKind ->
            when (barKind) {
                AppBottomBarKind.GlassCapsule -> GlassCapsuleBottomBar(items, selectedIndex, onSelect, backdrop)
                AppBottomBarKind.LiquidGlass -> LiquidGlassBottomBar(items, selectedIndex, onSelect, backdrop)
                AppBottomBarKind.Floating -> FloatingBottomBar(items, selectedIndex, onSelect, backdrop)
                AppBottomBarKind.Flat -> FlatBottomBar(items, selectedIndex, onSelect, backdrop)
            }
        }
    }
}

/** 柔光玻璃路线的「默认」悬浮样式：固定为 OS4 的悬浮胶囊；「液态玻璃」两档走 [LiquidGlassBottomBar]。 */
@Composable
private fun GlassCapsuleBottomBar(
    items: List<AppBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
) {
    val compactWidth = compactBarWidth(items.size)
    GlassNavigationBar(
        items = remember(items) {
            items.map { GlassNavigationItem(icon = it.glassIcon, label = it.label, badge = it.badge) }
        },
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        backdrop = backdrop,
        // 玻璃胶囊不贴边，左右各留 24dp；少项底栏再按内容收窄。
        modifier = if (compactWidth != null) {
            Modifier.width(compactWidth).padding(horizontal = GlassBottomBarSidePadding)
        } else {
            Modifier.fillMaxWidth().padding(horizontal = GlassBottomBarSidePadding)
        },
    )
}

/**
 * 液态玻璃底栏：高级材质开时是玻璃材质，关掉（或设备不支持着色器）时退成滑块。
 * 柔光玻璃与轻透磨砂共用这一套，只是玻璃下高级材质必然开着、backdrop 必然可用。
 */
@Composable
private fun LiquidGlassBottomBar(
    items: List<AppBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
) {
    val settings = LocalAppSettings.current
    val blurActive = settings.enableBlur && backdrop != null
    IosLiquidGlassNavigationBar(
        items = remember(items) { items.map { NavigationItem(label = it.label, icon = it.icon) } },
        selectedIndex = selectedIndex,
        onItemClick = onSelect,
        backdrop = backdrop,
        isBlurActive = blurActive,
        // 只有高级材质真的生效时才有「Q弹」这一档；关掉时一律退回滑块的常规手感。
        bouncy = blurActive && settings.isBouncyGlassBar,
        // 少项底栏时胶囊按内容收窄（组件内部另有 24dp 边距，总宽对得上玻璃胶囊那档）。
        modifier = compactBarWidth(items.size)?.let { Modifier.width(it) } ?: Modifier,
        badge = { index -> items.getOrNull(index)?.badge },
    )
}

/** 轻透磨砂的悬浮底栏：高级材质开是高光描边，关是实色默认栏。 */
@Composable
private fun FloatingBottomBar(
    items: List<AppBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
) {
    val settings = LocalAppSettings.current
    val blurActive = settings.enableBlur && backdrop != null
    // 模糊开启时固定用高光描边：更圆的角、描边高光、底色更透；关闭时退回 miuix 的实色默认栏。
    val cornerRadius = if (blurActive) GlassBarCornerRadius else FloatingToolbarDefaults.CornerRadius
    val shape = RoundedCornerShape(cornerRadius)
    val barColor = if (blurActive) Color.Transparent else MiuixTheme.colorScheme.surfaceContainer
    // 模糊开启时固定用玻璃材质的高光描边。
    val stroke = if (isInDarkTheme()) GlassEdgeStrokes.MiddleDark else GlassEdgeStrokes.MiddleLight

    Box(modifier = Modifier.fillMaxWidth()) {
        FloatingNavigationBar(
            modifier = if (blurActive) {
                Modifier
                    .textureBlur(
                        backdrop = backdrop,
                        shape = shape,
                        blurRadius = 25f,
                        colors = BlurDefaults.blurColors(
                            blendColors = listOf(
                                BlendColorEntry(
                                    color = MiuixTheme.colorScheme.surfaceContainer.copy(0.45f),
                                ),
                            ),
                        ),
                    )
                    .edgeStroke(shape = shape, stroke = stroke)
            } else {
                Modifier
            },
            color = barColor,
            cornerRadius = cornerRadius,
            // 悬浮位置固定居中，不提供菜单。
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items.forEachIndexed { index, item ->
                FloatingNavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    icon = item.icon,
                    label = item.label,
                    badge = item.badge,
                )
            }
        }
    }
}

/** 轻透磨砂的贴底导航栏：高级材质开时走模糊，关时是 surface 实色栏。 */
@Composable
private fun FlatBottomBar(
    items: List<AppBottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
) {
    val settings = LocalAppSettings.current
    // 高级材质开且拿得到取样层才铺模糊，否则退回 surface 实色栏。
    val blurBackdrop = backdrop?.takeIf { settings.enableBlur }
    val barColor = if (blurBackdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface

    NavigationBar(
        modifier = if (blurBackdrop != null) {
            Modifier.textureBlur(
                backdrop = blurBackdrop,
                shape = RectangleShape,
                blurRadius = 25f,
                colors = BlurDefaults.blurColors(
                    blendColors = listOf(
                        BlendColorEntry(color = MiuixTheme.colorScheme.surface.copy(0.8f)),
                    ),
                ),
            )
        } else {
            Modifier
        },
        color = barColor,
        mode = NavigationBarDisplayMode.entries[settings.navigationBarMode],
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = { onSelect(index) },
                icon = item.icon,
                label = item.label,
                badge = item.badge,
            )
        }
    }
}
