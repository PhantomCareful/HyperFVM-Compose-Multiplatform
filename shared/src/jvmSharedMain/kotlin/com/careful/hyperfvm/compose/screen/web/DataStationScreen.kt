package com.careful.hyperfvm.compose.screen.web

import androidx.compose.runtime.Composable
import com.careful.hyperfvm.compose.data.web.DataStationHomeUrl

/**
 * 美食数据站：从仪表盘右上角的站点图标进入，整页内嵌 [DataStationHomeUrl]。
 *
 * 页面主体是通用的内置网页浏览页 [InAppBrowserScreen]（见同包文件）：这里只固定
 * 首页地址与退出确认文案；网页历史后退、底栏操作、顶栏动态取色与退出确认都相同。
 * 桌面端没有可用的 WebView，该路由不可达：站点图标直接交给系统浏览器。
 */
@Composable
fun DataStationScreen(onBack: () -> Unit) {
    InAppBrowserScreen(
        initialUrl = DataStationHomeUrl,
        exitConfirmSummary = "是否退出美食数据站？",
        onBack = onBack,
    )
}
