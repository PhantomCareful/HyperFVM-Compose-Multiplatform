package com.careful.hyperfvm.compose.screen.tools.decomposeCalculator

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 分段选择器与顶栏左右边缘的留白，与年活动 / 资源计算器一致。 */
private val TabSideInset = 12.dp

/** 分段选择器在顶栏 bottomContent 里的上下留白。 */
private val TabRowVerticalPadding = 6.dp

/**
 * 分解兑换计算器的分段选择器：挂在 `ScreenScaffold` 的 `bottomContent` 槽位，
 * 属于顶栏的一部分，跟着顶栏一起处于模糊区域内。
 *
 * 目录页（星座卡 / 生肖卡 / 至尊金卡）与计算界面（分解 / 兑换）共用这一份实现，
 * 主题风格切换时跟顶栏一起淡入淡出。
 */
@Composable
internal fun CalculatorTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = LocalAppSettings.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TabSideInset, vertical = TabRowVerticalPadding),
    ) {
        Crossfade(
            targetState = settings.isGlassStyle,
            animationSpec = tween(ThemeStyleFadeMillis),
            label = "decomposeCalculatorTabRowStyle",
        ) { glassStyle ->
            if (glassStyle) {
                // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏（GlassTabRow 读顶栏上下文）。
                GlassTabRow(
                    tabs = tabs,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdrop = LocalBlurBackdrop.current,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在它自己的子组合里，
                // 在调用点（NavDisplay 的 entry）读到的是默认值 null。
                val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface，与顶栏一致。
                val colors = TabRowDefaults.tabRowColors(
                    backgroundColor = if (blurAvailable) Color.Transparent else MiuixTheme.colorScheme.surface,
                )
                TabRow(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = onSelect,
                    colors = colors,
                )
            }
        }
    }
}
