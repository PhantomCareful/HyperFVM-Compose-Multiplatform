package com.careful.hyperfvm.compose.component.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** App 更新提示卡的文案。 */
private const val AppUpdateTitle = "App 有新版本啦"
private const val AppUpdateSummary = "点击更新，获取最新的功能与体验优化"

/**
 * 「App 有新版本」提示卡：点整卡直接进发现新版本页。
 *
 * 只在云端版本号比本地大时出现；样式与数据包更新提示卡共用 [DashboardUpdateCard]。
 * 自更新只随通用版提供（shared/src/extraLite），Consortia 特供版不编译本文件。
 */
@Composable
internal fun DashboardAppUpdateCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardUpdateCard(
        title = AppUpdateTitle,
        summary = AppUpdateSummary,
        onClick = onClick,
        modifier = modifier,
    )
}
