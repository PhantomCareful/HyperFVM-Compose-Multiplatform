package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ScrollBehavior

/**
 * 按钮浮起的重叠阈值：首项滚出这么多像素就认为内容压住了顶栏。
 *
 * 0.9.5-beta03 起模糊带不再按距离渐入：可折叠顶栏跟 `collapsedFraction`，固定小标题
 * 走 100ms 的 `GlassMotion.headerBandFade()` 过渡（旧的 `ProgressiveBlurRampDistance`
 * 已在 0.9.5-rc05 删除，顶栏里也从未使用）。
 * 这里只保留按钮浮起所需的那点提前量，对齐 demo 用 `canScrollBackward` 的判定时机。
 */
private val GlassRampDistance = 48.dp

/**
 * 列表首项位置：内容压在顶栏下面的程度只能从它推算。
 *
 * @param index 首个可见条目的下标；大于 0 说明已经滚过至少一整个条目，内容必然压在顶栏下。
 * @param offsetPx 首条目已滚出视口的像素，只在 [index] 为 0 时用于渐变。
 */
@Immutable
data class TopItemPosition(val index: Int, val offsetPx: Int)

/** [LazyListState] 的首项位置。 */
fun LazyListState.topItemPosition(): TopItemPosition =
    TopItemPosition(firstVisibleItemIndex, firstVisibleItemScrollOffset)

/** [LazyStaggeredGridState] 的首项位置。 */
fun LazyStaggeredGridState.topItemPosition(): TopItemPosition =
    TopItemPosition(firstVisibleItemIndex, firstVisibleItemScrollOffset)

/** [LazyGridState] 的首项位置（奖励清单这类固定列数的网格）。 */
fun LazyGridState.topItemPosition(): TopItemPosition =
    TopItemPosition(firstVisibleItemIndex, firstVisibleItemScrollOffset)

/**
 * 内容压在顶栏下的距离（px ≥ 0）。首项下标大于 0 说明已滚过至少一整个条目，
 * 内容必然压在顶栏下，封顶在渐变距离上；下标为 0 时按首条目滚出的像素渐变。
 */
private fun TopItemPosition.overlapPx(rampDistancePx: Float): Float = if (index > 0) {
    rampDistancePx
} else {
    minOf(offsetPx.toFloat(), rampDistancePx).coerceAtLeast(0f)
}

/**
 * 程序化滚动的顶栏同步器，配合 [rememberTopBarScrollSync] 使用。
 *
 * `LazyListState` / `LazyGridState` / `LazyStaggeredGridState` 的 `animateScrollToItem`
 * 内部走的是 `DefaultScrollableState`（`nestedScrollDispatcher` 为 null），**不派发
 * nested scroll**，所以 miuix 顶栏的两套状态都不会更新：
 * - `heightOffset`：大标题折叠、顶栏高度；
 * - `contentOffset`：柔光玻璃的按钮浮起与材质
 *   （miuix 内部按 `visualContentOffset = contentOffset + overscrollOffset` 判定）。
 *   0.9.5-beta03 起顶栏的模糊带改由 `collapsedFraction` 驱动，不再接受外部注入的
 *   `visualContentOffset` 参数。
 *
 * 索引条 / 目录跳转这类程序化滚动，要在滚动前调用 [syncCollapsed]，按下瞬间就把顶栏
 * 同步到位；回顶按钮在滚动期间逐帧调 [syncToTopItem]、筛选排序重置用 [syncExpanded]。
 * [rememberTopBarScrollSync] 还会常驻按列表真实位置校正两套状态，覆盖恢复位置、
 * 单次手势结束之后等其它路径。
 *
 * 校正毕竟是「先被写脏、下一帧才修」：miuix 在手势与 fling 里会自己改写 `contentOffset`，
 * 而修正发生在下一帧的 trampoline，脏值会被真实绘制一帧。页面把本对象传给
 * `ScreenScaffold(contentScroll = ...)`，按钮浮起就会改读 [isContentScrolled]——
 * 组合阶段直接按列表位置现算，彻底没有这个窗口；模糊带的折叠进度则靠
 * `heightOffset` 校正与 miuix 的 `collapsedFraction` 保证。
 */
@Stable
class TopBarScrollSync internal constructor(
    private val scrollBehavior: ScrollBehavior,
    private val rampDistancePx: Float,
    private val topItem: () -> TopItemPosition,
) {
    /** 顶栏同步为「已折叠 + 内容压在下方」，供程序化滚动到下方分节前调用。 */
    fun syncCollapsed() {
        val state = scrollBehavior.state
        // heightOffset 的 setter 会钳到 [heightOffsetLimit, 0]，与 nested scroll 的折叠语义一致。
        state.heightOffset = state.heightOffsetLimit
        // contentOffset 只为让 state 侧保持自洽；视觉读 [visualOffsetPx]，不读这里。
        state.contentOffset = -rampDistancePx
    }

    /**
     * 顶栏同步为「已展开」，供瞬时回到顶部的程序化滚动
     * （筛选、排序这类会重置列表位置的操作）前调用。模糊带不用管：
     * 它按列表真实位置现算，回到顶部自然收掉。
     */
    fun syncExpanded() {
        scrollBehavior.state.heightOffset = 0f
    }

    /**
     * 把折叠量对齐到列表真实位置，供程序化回顶在滚动期间逐帧调用。
     *
     * 手势回顶由 nested scroll 自己维护 `heightOffset`；程序化滚动不派发 nested scroll，
     * 由这里代劳：首项还没露出时保持完全折叠，露出后按它滚出视口的像素逐步展开，
     * 到顶时恰好完全展开。顶栏展开与列表回顶同一进度，模糊带才不会在列表还没到顶时
     * 提前收掉、从顶栏下露出一段未模糊的内容。
     */
    fun syncToTopItem() {
        val state = scrollBehavior.state
        val limit = state.heightOffsetLimit
        // 宽屏顶栏没有可折叠的大标题（limit = 0）；个别时序下 limit 未就绪也不强改。
        if (!limit.isFinite() || limit >= 0f) return
        val top = topItem()
        val target = if (top.index > 0) limit else (-top.offsetPx.toFloat()).coerceIn(limit, 0f)
        if (state.heightOffset != target) state.heightOffset = target
    }

    /**
     * 组合阶段可读的内容位移（px ≤ 0）：按钮浮起与材质判定的依据。
     *
     * 0.9.5-beta03 起 [GlassTopAppBar] 移除了 `visualContentOffset` 参数，模糊带改由
     * `collapsedFraction` 驱动；这里仍按列表真实位置现算，供 [isContentScrolled]
     * 绕开 miuix 在 fling 中途改写 `contentOffset` 的时序窗口。
     */
    fun visualOffsetPx(): Float {
        val overlap = topItem().overlapPx(rampDistancePx)
        // 弹性回弹把内容推进顶栏（overscrollOffset < 0）时也要点亮模糊带；
        // 顶边下拉为正，那是展开顶栏，不该算成内容重叠。
        return minOf(-overlap, minOf(scrollBehavior.state.overscrollOffset, 0f))
    }

    /**
     * 是否有内容压在顶栏下：按钮浮起与材质动画的依据，组合阶段读。
     * 阈值取 -1px 而非 0：亚像素位移或回弹边缘不应误触发。
     */
    fun isContentScrolled(): Boolean = visualOffsetPx() < -1f
}

/**
 * 记住一个 [TopBarScrollSync]，并常驻把顶栏状态校正到列表的真实位置。
 *
 * 校正分两半：`heightOffset` 只在「顶栏完全没跟上」（还停在展开态）时补一刀，
 * 手势折叠的中间值一律不碰；`contentOffset` 则始终跟着首项位置重写，让 miuix
 * 的内部判定看到真实的滚动量。宽屏顶栏固定成小标题、没有可折叠的大标题，
 * 只补后一半。
 *
 * 视觉不依赖这份校正：页面把返回的同步器传给 `ScreenScaffold(contentScroll = ...)`，
 * 按钮浮起读 [TopBarScrollSync.isContentScrolled]；模糊带的折叠进度由
 * `heightOffset` 校正与 miuix 的 `collapsedFraction` 共同保证。
 *
 * @param scrollBehavior 顶栏滚动状态，必须与 `ScreenScaffold` 用的是同一个实例。
 * @param topItem 列表首项位置，传 `listState.topItemPosition()`。模糊带强度与折叠兜底
 *   都按它推算，始终跟着真实滚动位置，而不是跟着某一次手势的累积量。
 * @param expandedBarHeight 展开态顶栏高度（含 `bottomContent`）。只在 miuix 的
 *   `heightOffsetLimit` 个别时序下停在 0、怎么都折叠不了时兜底；默认 0 表示不兜底。
 */
@Composable
fun rememberTopBarScrollSync(
    scrollBehavior: ScrollBehavior,
    topItem: () -> TopItemPosition,
    expandedBarHeight: () -> Dp = { 0.dp },
): TopBarScrollSync {
    val density = LocalDensity.current
    // 回调每次重组都是新实例，用 rememberUpdatedState 包一层：同步器与常驻协程都要读到
    // 最新的列表状态，又不能因此重建（重建会重启常驻协程）。
    val currentTopItem = rememberUpdatedState(topItem)
    val rampDistancePx = remember(density) { with(density) { GlassRampDistance.toPx() } }
    val sync = remember(scrollBehavior, rampDistancePx) {
        TopBarScrollSync(scrollBehavior, rampDistancePx) {
            currentTopItem.value()
        }
    }
    val currentExpandedBarHeight = rememberUpdatedState(expandedBarHeight)
    val expandable = !isWideLayout()

    LaunchedEffect(sync, expandable) {
        // contentOffset 也要进 key：miuix 只在手势里累加它，而且回滚手势结束时
        // （`onPostFling` 的 `available.y > 0`）会把它直接清零。跳转后随手一滑
        // 模糊就整块消失，丢的正是这一下——把状态本身当信号，被清掉就按真实位置补回来。
        // lastIndex 用来辨别滚动方向：折叠兜底只认「列表往页面下方走」。
        var lastIndex = -1
        snapshotFlow {
            Triple(
                currentTopItem.value(),
                currentExpandedBarHeight.value(),
                scrollBehavior.state.contentOffset,
            )
        }.collect { (top, expandedHeight, _) ->
            val state = scrollBehavior.state
            val overlap = top.overlapPx(rampDistancePx)
            if (overlap > 0f) {
                // 宽屏顶栏固定成小标题，没有可折叠的大标题，只补模糊带。
                // 首项下标必须在变大：回顶按钮、筛选重置都是下标一路变小的程序化滚动，
                // 大标题的展开动画往往比列表弹簧先收尾，此时若照样兜底，会把它在列表
                // 还停在下方时折回去，回顶后顶栏卡在折叠态。
                if (expandable && top.index > lastIndex && state.heightOffset >= 0f) {
                    if (state.heightOffsetLimit < 0f) {
                        state.heightOffset = state.heightOffsetLimit
                    } else if (expandedHeight > 0.dp) {
                        // miuix 把展开高度记在 heightOffsetLimit 这个普通字段里，
                        // 个别时序下会停在 0，此时 heightOffset 会被 setter 钳死、
                        // 怎么写都折叠不了；先用观察到的展开态顶栏高度兜底。
                        val fallback = -with(density) { expandedHeight.toPx() }
                        state.heightOffsetLimit = fallback
                        state.heightOffset = fallback
                    }
                }
                // state 这一侧保持与真实位置一致：miuix 的内部判定（小标题恢复等）
                // 会读 contentOffset。按钮浮起已改走 [isContentScrolled]，不受这里下一帧才生效的影响。
                if (state.contentOffset != -overlap) state.contentOffset = -overlap
            } else {
                // 回到顶部：模糊带收掉。大标题不在这里展开——手势回顶由 nested scroll
                // 自己处理，回顶按钮走 [syncToTopItem] 逐帧跟随，两者都不需要这份兜底。
                if (state.contentOffset != 0f) state.contentOffset = 0f
            }
            lastIndex = top.index
        }
    }
    return sync
}
