package com.careful.hyperfvm.compose.screen.web

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.ui.AppIcons
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 底栏高度：与 miuix NavigationBar 的项高一致。 */
private val BrowserBottomBarHeight = 56.dp

/** 禁用按钮的图标透明度：与 miuix 导航栏未选中项、玻璃按钮禁用态一致。 */
private const val DisabledActionAlpha = 0.4f

/** 顶部分隔线的透明度：跟随前景色淡化，深浅网页底色上都看得出淡淡一条。 */
private const val DividerAlpha = 0.12f

/**
 * 内置浏览器的底栏：后退、前进、刷新 / 停止加载、电脑模式、用外部浏览器打开五个动作。
 *
 * Miuix 没有纯动作型的底栏组件（NavigationBar 系列带选中态，是导航栏不是工具栏），
 * 这里按 NavigationBar 的视觉结构拼出同款形态：surface 底色 + 顶部 HorizontalDivider +
 * 56dp 行高 + 均分五格的点击小区（内层是 miuix 默认的 40dp 圆形 IconButton，
 * 触摸反馈与顶栏返回按钮一致）。内嵌 WebView 的页面禁用了模糊取样层，
 * 所以底栏也用实色 surface，不铺模糊 / 玻璃材质。
 *
 * 底栏自己避让系统手势条与横向挖孔：底色一直铺到屏幕底边，按钮留在安全区内；
 * Scaffold 会把整条底栏的高度算进内容区的 bottom padding。
 *
 * @param canGoBack 网页历史能否后退；不能时后退按钮置灰禁用。
 * @param canGoForward 网页历史能否前进；不能时前进按钮置灰禁用。
 * @param loading 是否正在加载：true 时显示停止加载（×），false 时显示刷新。
 * @param desktopMode 是否处于电脑模式：开启时电脑图标用主题主色高亮。
 * @param onRefreshOrStop 加载中为停止加载，否则为刷新。
 * @param onToggleDesktopMode 切换电脑 / 手机模式，由页面负责重新加载网页并提示。
 * @param backgroundColor 底栏底色：默认主题 surface，内嵌网页按底部内容取色后传入动态色。
 * @param contentColor 底栏内容色（图标与分隔线）：随 [backgroundColor] 明暗在黑白间切换。
 */
@Composable
fun WebBrowserBottomBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    loading: Boolean,
    desktopMode: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onRefreshOrStop: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onOpenBrowser: () -> Unit,
    backgroundColor: Color = MiuixTheme.colorScheme.surface,
    contentColor: Color = MiuixTheme.colorScheme.onBackground,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
    ) {
        HorizontalDivider(color = contentColor.copy(alpha = DividerAlpha))
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BrowserBottomBarHeight)
                    .windowInsetsPadding(
                        WindowInsets.displayCutout.union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Horizontal),
                    ),
            ) {
                BrowserBarButton(
                    icon = AppIcons.ChevronBackward,
                    contentDescription = "后退",
                    enabled = canGoBack,
                    onClick = onBack,
                )
                BrowserBarButton(
                    icon = AppIcons.ChevronForward,
                    contentDescription = "前进",
                    enabled = canGoForward,
                    onClick = onForward,
                )
                BrowserBarButton(
                    // 符号库没有 Stop 方块图标，停止加载沿用浏览器的 × 习惯（miuix Close1）。
                    icon = if (loading) AppIcons.Close else AppIcons.Refresh,
                    contentDescription = if (loading) "停止加载" else "刷新",
                    enabled = true,
                    onClick = onRefreshOrStop,
                )
                BrowserBarButton(
                    icon = AppIcons.Computer,
                    contentDescription = if (desktopMode) "关闭电脑模式" else "开启电脑模式",
                    enabled = true,
                    onClick = onToggleDesktopMode,
                    // 开启电脑模式时图标用主题主色高亮，关闭时回到默认内容色。
                    tint = if (desktopMode) MiuixTheme.colorScheme.primary else null,
                )
                BrowserBarButton(
                    icon = AppIcons.Link,
                    contentDescription = "用浏览器打开",
                    enabled = true,
                    onClick = onOpenBrowser,
                )
            }
        }
    }
}

@Composable
private fun RowScope.BrowserBarButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    tint: Color? = null,
) {
    // 外层均分五格负责排版；反馈限制在内层 40dp 圆形 IconButton 上，
    // 不能把 weight / fillMaxHeight 直接加给 IconButton，否则 CircleShape 会拉成胶囊。
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.alpha(if (enabled) 1f else DisabledActionAlpha),
                tint = tint ?: LocalContentColor.current,
            )
        }
    }
}
