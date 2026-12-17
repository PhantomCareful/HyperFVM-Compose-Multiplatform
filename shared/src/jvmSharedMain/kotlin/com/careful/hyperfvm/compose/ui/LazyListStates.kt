package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * 一组「每页一个」的 [LazyListState]：预先按 [count] 建好，随页面一起进 saveable 槽位。
 *
 * 不要用裸 `remember { List(count) { LazyListState() } }`：miuix-nav 给每条 entry 都包了
 * `SaveableStateProvider`，页面被压到第二层后组合会从展示集里淘汰（深度裁剪），
 * 普通 `remember` 跟着丢，一路返回就会滚回顶部；`rememberSaveable` 的状态留在 entry 的
 * saveable 槽位里，返回时原样恢复。分页的 `rememberPagerState` 同理（本身即 saveable）。
 *
 * 保存每个列表的 (firstVisibleItemIndex, firstVisibleItemScrollOffset)。恢复时若分组数量
 * 与保存时不一致（数据版本更新），多出的格子补新的空状态，缺的格子直接丢弃。
 *
 * @param count 分组数量，与调用处 Pager 的页数、`listStates[page]` 的下标范围一致。
 * @param resetKey 变化时整组重建（例如搜索结果换词后从头开始）；页面被压走再返回时，
 *   相同 resetKey 仍能从保存槽位恢复位置。
 */
@Composable
fun rememberLazyListStates(count: Int, resetKey: Any? = Unit): List<LazyListState> {
    val saver = remember(count) {
        listSaver<List<LazyListState>, Int>(
            save = { states ->
                states.flatMap { listOf(it.firstVisibleItemIndex, it.firstVisibleItemScrollOffset) }
            },
            restore = { saved ->
                val restored = saved.chunked(2).mapNotNull { pair ->
                    if (pair.size == 2) LazyListState(pair[0], pair[1]) else null
                }
                List(count) { index -> restored.getOrNull(index) ?: LazyListState() }
            },
        )
    }
    return rememberSaveable(resetKey, saver = saver) { List(count) { LazyListState() } }
}

/**
 * 一组「每页一个」的 [LazyGridState]，与 [rememberLazyListStates] 同一套保管方式，
 * 供分页网格（如兑换清单）使用。
 *
 * @param count 分组数量，与调用处 Pager 的页数、`gridStates[page]` 的下标范围一致。
 */
@Composable
fun rememberLazyGridStates(count: Int): List<LazyGridState> {
    val saver = remember(count) {
        listSaver<List<LazyGridState>, Int>(
            save = { states ->
                states.flatMap { listOf(it.firstVisibleItemIndex, it.firstVisibleItemScrollOffset) }
            },
            restore = { saved ->
                val restored = saved.chunked(2).mapNotNull { pair ->
                    if (pair.size == 2) LazyGridState(pair[0], pair[1]) else null
                }
                List(count) { index -> restored.getOrNull(index) ?: LazyGridState() }
            },
        )
    }
    return rememberSaveable(saver = saver) { List(count) { LazyGridState() } }
}
