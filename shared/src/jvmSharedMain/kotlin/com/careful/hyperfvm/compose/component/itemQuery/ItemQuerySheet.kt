package com.careful.hyperfvm.compose.component.itemQuery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.sheetTextFieldColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 每次展示的结果条数；加载更多按这个步长追加。 */
private const val ResultPageSize = 10

/** 卡片入场动画时长：结果不能瞬间硬切出来。 */
private const val CardEnterDurationMillis = 220

/** 相邻两张卡片的入场动画错开间隔，同一页内依次淡入。 */
private const val CardEnterStaggerMillis = 25

/**
 * 出结果时列表高度变化的弹簧：从一张提示卡长到一屏结果，弹层跟着一起长高，
 * 而不是瞬间撑开；规格与仪表盘详情弹层、数据图合集的摘要展开一致。
 */
private val ResultResizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)

/** 距列表底部还剩几条时开始追加，与 miuix Overscroll + Load More 示例同款。 */
private const val LoadMoreThreshold = 3

/** 追加前等回弹动画飞完：追加太快会让列表在回弹过程中「跳」一下。 */
private const val LoadMoreDelayMillis = 350L

/** 弹层内卡片之间的标准间距，与其它弹层一致。 */
private val SheetCardGap = 10.dp

/**
 * 查询按钮的内边距：上下跟 TextField 的默认 insideMargin 对齐（各 16dp）。
 *
 * 两边字体同为 17sp，内容高度一样，按钮就能和输入框严格等高，
 * 而且随字体缩放一起变高，不靠固定 dp 也不靠量尺寸。
 */
private val SearchButtonInsideMargin = PaddingValues(horizontal = 16.dp, vertical = 16.dp)

/**
 * 弹层内分节小标题的内边距，取 miuix 官方 BottomSheet 示例的写法
 * （比卡片左缘再缩进 16dp、上下各 8dp），而不是贴着卡片边缘。
 */
private val SheetSectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/**
 * 道具查询弹层：顶部输入框 + 查询按钮固定不动，点击查询后才在 card_desc.xml 里检索，
 * 结果在下方滚动，每次最多 10 条，滑到接近底部再自动追加下一页。
 *
 * 检索与加载更多分开：输入过程中不触发任何检索，只有点「查询」或键盘搜索键才提交；
 * 加载更多沿用 miuix 官方 Overscroll + Load More 的做法——overScroll 走默认的
 * MiuixOverscrollEffect，由 [snapshotFlow] 监听「离底部不足几条」，等回弹飞完再追加，
 * 期间在列表尾部显示进度行。
 */
@Composable
fun ItemQuerySheet(show: Boolean, onDismissRequest: () -> Unit) {
    val env = LocalAppEnv.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val inputState = remember { TextFieldState() }
    var keyword by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<ItemEntry>>(emptyList()) }
    // 整表 id → 条目索引：结果里的礼包小卡靠它找到子道具、点开详情弹层。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    var visibleCount by remember { mutableIntStateOf(ResultPageSize) }
    var searched by remember { mutableStateOf(false) }
    var querying by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    // 已经播过入场动画的卡片 key：滚出屏幕再滚回来不重播，新检索时清空。
    val enteredKeys = remember { mutableSetOf<String>() }

    fun submit() {
        val text = inputState.text.trim().toString()
        if (text.isEmpty() || querying) return
        focusManager.clearFocus()
        scope.launch {
            querying = true
            error = null
            val all = runCatching { ItemQueryRepository.ensureLoaded(env) }
                .getOrElse { e ->
                    error = e.message ?: "读取道具表失败"
                    null
                }
            if (all != null) {
                val found = withContext(Dispatchers.Default) {
                    ItemQueryRepository.search(all, text)
                }
                // 索引与查询结果同步刷新：同一个进程内只建一次，之后是缓存命中。
                // 取索引失败不影响检索结果，只是礼包小卡不再能点。
                val index = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
                // 先在旧列表上滚回顶部，再把内容换掉：新结果直接出现在顶部，
                // 不会先接在旧的滚动位置显示一帧再跳回去。
                listState.scrollToItem(0)
                results = found
                itemsById = index
                keyword = text
                searched = true
                enteredKeys.clear()
                visibleCount = ResultPageSize
            }
            querying = false
        }
    }

    // 接近底部时追加下一页：只在查询结果存在时监听，loadingMore 期间不重复触发。
    LaunchedEffect(listState, searched) {
        if (!searched) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= 0 && lastVisible >= info.totalItemsCount - LoadMoreThreshold
        }
            .distinctUntilChanged()
            .collect { nearEnd ->
                if (nearEnd && !loadingMore && !querying && visibleCount < results.size) {
                    loadingMore = true
                    delay(LoadMoreDelayMillis)
                    visibleCount = (visibleCount + ResultPageSize).coerceAtMost(results.size)
                    loadingMore = false
                }
            }
    }

    AppBottomSheet(
        show = show,
        title = "道具查询",
        onDismissRequest = onDismissRequest,
        // 内容区滚到尽头后继续下滑不把弹层拖下去（长列表很容易误触）；
        // 拖顶部手柄和返回手势仍可关闭。
        enableNestedScroll = false,
        onDismissFinished = {
            // 弹层彻底收起后才清空：收起动画期间内容还得在。
            inputState.setTextAndPlaceCursorAtEnd("")
            keyword = ""
            results = emptyList()
            itemsById = emptyMap()
            searched = false
            querying = false
            loadingMore = false
            error = null
            enteredKeys.clear()
        },
    ) {
        val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        // 每次翻页只把当前窗口内的结果交给列表，避免一次组合一万多条卡片。
        val shown = remember(results, visibleCount) { results.take(visibleCount) }
        Column(modifier = Modifier.fillMaxWidth()) {
            // 输入行固定在弹层顶部，只有下面的结果列表滚动；
            // 列本身不加 weight，列表 weight(fill = false) 在内容不足一屏时贴合内容高度，
            // 弹层不会被撑满全屏。
            SearchRow(
                inputState = inputState,
                onSubmit = { submit() },
            )
            Spacer(modifier = Modifier.size(SheetCardGap))
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    // 出结果时列表从一张提示卡长到一屏结果：高度变化走弹簧，弹层跟着一起
                    // 长高。clipToBounds 必须写在 animateContentSize 之前（更外层）：动画
                    // 期间新内容被裁在动画后的高度里，像从弹层底部「长」出来。
                    .clipToBounds()
                    .animateContentSize(animationSpec = ResultResizeSpec),
                contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
                verticalArrangement = Arrangement.spacedBy(SheetCardGap),
            ) {
                when {
                    // 只有首次查询（还没出过任何结果）才把列表换成进度行。
                    // 已经出过结果时若也换成单行进度，弹层会从接近全屏瞬间塌成一行再弹回，
                    // 观感上像整个 BottomSheet 消失又出现（重复点查询时的闪屏）。
                    querying && !searched -> item(key = "querying") { QueryingRow() }

                    error != null -> item(key = "error") {
                        TipsCard(tips = error.orEmpty(), outerPadding = PaddingValues(0.dp))
                    }

                    !searched -> item(key = "hint") {
                        TipsCard(tips = QueryHint, outerPadding = PaddingValues(0.dp))
                    }

                    results.isEmpty() -> item(key = "empty") {
                        TipsCard(tips = "没有找到包含「$keyword」的道具。", outerPadding = PaddingValues(0.dp))
                    }

                    else -> {
                        item(key = "count") {
                            // 结果条数按 miuix 的分节小标题排（subtitle + 缩进），不贴着卡片边缘；
                            // 重复查询期间旧结果先留着，用这一行提示正在检索，列表高度不变。
                            SmallTitle(
                                text = if (querying) "正在检索…" else "共 ${results.size} 条结果",
                                insideMargin = SheetSectionTitleMargin,
                            )
                        }
                        itemsIndexed(
                            items = shown,
                            key = { index, entry -> "${entry.id}#$index" },
                        ) { index, entry ->
                            ItemQueryCard(
                                entry = entry,
                                index = index,
                                enteredKeys = enteredKeys,
                                itemsById = itemsById,
                            )
                        }
                        if (visibleCount < results.size) {
                            item(key = "loadMore") { LoadMoreRow(loading = loadingMore) }
                        } else if (results.size > ResultPageSize) {
                            item(key = "allLoaded") { AllLoadedRow(count = results.size) }
                        }
                    }
                }
            }
        }
    }
}

/** 顶部输入行：输入框占满剩余宽度，右侧是查询按钮。 */
@Composable
private fun SearchRow(
    inputState: TextFieldState,
    onSubmit: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 标准 Placeholder & SingleLine 用法：label 作为占位符、单行输入，
        // 内边距与高度都交给 TextFieldDefaults（上下各 16dp），不另外压矮。
        TextField(
            state = inputState,
            modifier = Modifier.weight(1f),
            // 与其它弹层的输入框同款：柔光玻璃下是 miuix 给玻璃弹层准备的半透明配色，
            // 轻透磨砂下是内容卡底色。
            colors = sheetTextFieldColors(),
            label = "输入道具名称",
            useLabelAsPlaceholder = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { onSubmit() },
        )
        Spacer(modifier = Modifier.width(SheetCardGap))
        // 查询中不禁用：禁用的瞬间会刷成灰底灰字，出结果再刷回主色，看起来像在闪；
        // 重复点击由 submit 里的 querying 守卫拦下。
        Button(
            onClick = onSubmit,
            enabled = inputState.text.isNotBlank(),
            insideMargin = SearchButtonInsideMargin,
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(text = "查询", style = MiuixTheme.textStyles.button)
        }
    }
}

/** 查询进行中：解析整表 + 检索都在后台线程，这里只给一行进度。 */
@Composable
private fun QueryingRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InfiniteProgressIndicator(size = 20.dp)
        Text(
            text = "正在检索…",
            modifier = Modifier.padding(start = 8.dp),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
    }
}

/**
 * 结果卡片：首行是名称 / 类型标签 + 右上角道具图，描述与元信息从图片下方整宽铺开。
 *
 * 首次出现时淡入并轻微上移，同一页内按位置依次错开；[enteredKeys] 记录播过动画的卡片，
 * 滚动复用组合或重组时不再重播。
 */
@Composable
private fun ItemQueryCard(
    entry: ItemEntry,
    index: Int,
    enteredKeys: MutableSet<String>,
    itemsById: Map<String, ItemEntry>,
) {
    val itemKey = "${entry.id}#$index"
    val animateEnter = remember(itemKey) { itemKey !in enteredKeys }
    if (!animateEnter) {
        ItemDetailCard(entry = entry, itemsById = itemsById)
        return
    }
    // 先登记再播动画：即使动画中途被滚出屏幕，回来也不再重播。
    LaunchedEffect(itemKey) { enteredKeys += itemKey }
    val enterState = remember(itemKey) {
        MutableTransitionState(initialState = false).apply { targetState = true }
    }
    val delayMillis = (index % ResultPageSize) * CardEnterStaggerMillis
    AnimatedVisibility(
        visibleState = enterState,
        enter = fadeIn(tween(durationMillis = CardEnterDurationMillis, delayMillis = delayMillis)) +
            slideInVertically(
                animationSpec = tween(durationMillis = CardEnterDurationMillis, delayMillis = delayMillis),
            ) { it / 8 },
    ) {
        ItemDetailCard(entry = entry, itemsById = itemsById)
    }
}

/** 列表尾部的加载行：还有下一页时显示，追加完成后由外层换成「已显示全部」。 */
@Composable
private fun LoadMoreRow(loading: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            InfiniteProgressIndicator(size = 20.dp)
            Text(
                text = "正在加载更多…",
                modifier = Modifier.padding(start = 8.dp),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        } else {
            Text(
                text = "上滑加载更多",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
    }
}

/** 全部结果都已展示时的收尾行。 */
@Composable
private fun AllLoadedRow(count: Int) {
    Text(
        text = "已显示全部 $count 条结果",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        textAlign = TextAlign.Center,
        style = MiuixTheme.textStyles.body2,
        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
    )
}

/** 未查询时的说明：明确检索范围与「点了才查」的交互。 */
private const val QueryHint =
    "输入关键词后点击「查询」，将按道具名称检索；结果每次展示 10 条，滑到底部会自动加载更多。"
