package com.careful.hyperfvm.compose.component.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.careful.hyperfvm.compose.data.dashboard.DashboardCardId
import com.careful.hyperfvm.compose.data.dashboard.DashboardEntry
import com.careful.hyperfvm.compose.data.dashboard.DashboardStatus
import com.careful.hyperfvm.compose.data.dashboard.DashboardStyle
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState

/** 数据包里没有活动配置时卡片右侧的提示：整卡也就这一个可执行的信息。 */
private const val MissingStatusText = "请更新数据包"

/**
 * 仪表盘上的欢乐扭蛋卡。
 *
 * 与其它卡完全同构：外观复用 [DashboardStatusCard]（同圆角、同内边距、同字号），
 * 在队列里就是一张普通卡片——长按可拖动排序，也能在「卡片管理」里关掉。
 *
 * 右侧状态与其它卡同一套写法：
 * - 首屏还没读到（[state] 为 null）：「请等待…」；
 * - [LuckyEggState.Missing]：「请更新数据包」；
 * - [LuckyEggState.Ready]：未开始「未开始」/ 进行中「第几天/总天数」/ 已结束「暂无」。
 *
 * 进行中的「X/Y」由 [DashboardEntry] 直接解析出进度，背景条因此和每日签到、
 * 双爆那些卡走同一条绘制路径；结束后写「暂无」自然不铺进度。
 * 点击行为由调用方决定：有配置进活动弹层，缺配置提示更新。
 */
@Composable
internal fun LuckyEggCard(
    state: LuckyEggState?,
    progressReveal: Animatable<Float, AnimationVector1D>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusText = when (state) {
        null -> DashboardStatus.Pending
        is LuckyEggState.Missing -> MissingStatusText
        is LuckyEggState.Ready -> state.activity.times.statusText()
    }
    DashboardStatusCard(
        title = DashboardCardId.LuckyEgg.title,
        entry = DashboardEntry(status = statusText, style = DashboardStyle.Neutral),
        progressReveal = progressReveal,
        modifier = modifier,
        onClick = onClick,
    )
}
