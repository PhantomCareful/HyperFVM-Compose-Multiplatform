package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 下拉刷新容器：触摸平台走 miuix 的 [PullToRefresh]，桌面端直接放行内容。
 *
 * 桌面端没有下拉手势，刷新入口是脚手架顶栏右侧的刷新按钮（见 ScreenScaffold 的 onRefresh）。
 * 如果这时仍套着 PullToRefresh，按钮一按 isRefreshing 就会被拉高，指示器展开、
 * 整页内容跟着往下顶——一次点击却闪出一整套下拉刷新的视觉。桌面端干脆不挂这层，
 * 刷新过程只体现在顶栏按钮自己的细环上。
 *
 * 桌面端放行内容后，顶栏的 nested scroll 连接要还给脚手架：调用方传
 * `attachScrollBehavior = isDesktopPlatform`，否则滚轮滚动列表时顶栏不再折叠。
 * 触摸平台仍由 PullToRefresh 统一编排顶栏（先展开大标题，剩余下拉量才驱动刷新）。
 *
 * [contentPadding] 要和内容自己的顶部留白一致（miuix demo 把同一份 padding 同时传给
 * PullToRefresh 与列表）：miuix 把指示器画在这段 padding 的上缘，指示器正好落进列表
 * 顶部的留白里；只传顶栏高度会让圆环紧贴顶栏底边，被顶栏的模糊带盖掉一截。
 */
@Composable
fun AppPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    topAppBarScrollBehavior: ScrollBehavior? = null,
    refreshTexts: List<String>,
    content: @Composable () -> Unit,
) {
    if (isDesktopPlatform) {
        // 桌面端不组合 PullToRefresh：指示器、下拉手势与内容下顶一并省掉。
        Box(modifier = modifier) {
            content()
        }
        return
    }
    PullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        contentPadding = contentPadding,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
        // 默认颜色是固定的灰、文案是英文，统一换成主题色与各页自己的中文文案。
        color = MiuixTheme.colorScheme.onBackgroundVariant,
        refreshTexts = refreshTexts,
        content = content,
    )
}
