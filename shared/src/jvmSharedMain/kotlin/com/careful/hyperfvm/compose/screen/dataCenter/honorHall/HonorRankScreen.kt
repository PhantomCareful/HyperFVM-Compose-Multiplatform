package com.careful.hyperfvm.compose.screen.dataCenter.honorHall

import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.careful.hyperfvm.compose.component.card.ErrataCard
import com.careful.hyperfvm.compose.component.honorHall.HonorRankAllLoadedRow
import com.careful.hyperfvm.compose.component.honorHall.HonorRankCard
import com.careful.hyperfvm.compose.component.honorHall.HonorRankFailed
import com.careful.hyperfvm.compose.component.honorHall.HonorRankFilterSheet
import com.careful.hyperfvm.compose.component.honorHall.HonorRankHint
import com.careful.hyperfvm.compose.component.honorHall.HonorRankLoadMoreRow
import com.careful.hyperfvm.compose.component.honorHall.HonorRankLoading
import com.careful.hyperfvm.compose.component.honorHall.HonorRankSearchBar
import com.careful.hyperfvm.compose.component.honorHall.honorRankMaxServer
import com.careful.hyperfvm.compose.data.honorHall.HonorPlatform
import com.careful.hyperfvm.compose.data.honorHall.HonorRankFilterSelection
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankPreferences
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.honorHall.representativeServer
import com.careful.hyperfvm.compose.data.honorHall.serverRangeLabel
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Filter
import top.yukonga.miuix.kmp.icon.glass.Filter as GlassFilter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 每次最多展示的条数；滑到接近底部再追加一页。 */
private const val PageSize = 100

/** 距列表底部还剩几条时开始追加，与道具查询弹层同款。 */
private const val LoadMoreThreshold = 3

/** 追加前等回弹动画飞完：追加太快会让列表在回弹过程中「跳」一下。 */
private const val LoadMoreDelayMillis = 350L

/** 已有数据时后台刷新失败的轻提示；刷新成功不打扰。 */
private const val RefreshFailedTips = "刷新失败，当前为上次加载的数据"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "榜单加载失败，请检查网络后重试。"

/**
 * 单个榜单页：先加载三个平台全部区服的数据并合并成总榜，再按平台 / 区服筛选展示。
 *
 * 默认不选平台，展示大总榜（三个平台的全部区服一起排）；右上角的筛选按钮打开
 * [HonorRankFilterSheet]，选中平台后出现区服开关：关闭看该平台总榜，开启并输入
 * 区服号码则看该服的原始排名；再点一次已选平台取消选择，回到大总榜。
 * 筛选与搜索都是即时生效的本地计算，不重新联网。
 *
 * 平台 / 区服选择按榜单分别存在本地，五个榜单各记一套；抓取时仍然是全部平台区服。
 *
 * 列表每次最多 100 条，滑到接近底部自动追加；第一名（当前视图的第一）
 * 用 Important 强调色。
 *
 * 数据按「每天 08:00 换榜」的周期缓存在内存与磁盘：当天内再次进入不再抓取，
 * 只有下拉刷新 / 顶栏刷新才强制重新拉取。
 */
@Composable
fun HonorRankScreen(kind: HonorRankKind, onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val focusManager = LocalFocusManager.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val pullToRefreshState = rememberPullToRefreshState()

    // 上次的平台 / 区服选择按榜单分别跨启动保存；没存过时 platformId 为 null，即大总榜。
    val preferences = remember(env) { HonorRankPreferences(env) }
    val initialSelection = remember(preferences, kind) { preferences.readSelection(kind) }
    // 平台为 null 表示大总榜：三个平台的全部区服一起排。
    var platformId by rememberSaveable(kind) {
        // 存过但已不认识的平台 id 按大总榜处理，避免旧配置把页面锁进空列表。
        mutableStateOf(initialSelection.platformId?.takeIf { HonorPlatform.fromId(it) != null })
    }
    val platform = platformId?.let { HonorPlatform.fromId(it) }
    var serverMode by rememberSaveable(kind) { mutableStateOf(initialSelection.serverMode) }
    var serverInput by rememberSaveable(kind) { mutableStateOf(initialSelection.serverInput) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var showFilter by rememberSaveable { mutableStateOf(false) }
    val keyword = query.trim()

    // 选择一变就按榜单落盘：各榜各记一套，下次进入只换视图，数据仍然抓全部平台区服。
    LaunchedEffect(kind, platformId, serverMode, serverInput) {
        preferences.saveSelection(
            kind,
            HonorRankFilterSelection(
                platformId = platformId,
                serverMode = serverMode,
                serverInput = serverInput,
            ),
        )
    }

    // 内存里同周期的数据先用上，避免闪一下加载圈；其余情况走联网 / 磁盘缓存。
    var board by remember(kind) { mutableStateOf(HonorRankRepository.cachedBoard(kind)) }
    var loading by remember(kind) { mutableStateOf(board == null) }
    var progress by remember(kind) { mutableStateOf<HonorRankRepository.Progress?>(null) }
    var error by remember(kind) { mutableStateOf<String?>(null) }
    var refreshing by remember(kind) { mutableStateOf(false) }
    var reloadToken by remember(kind) { mutableIntStateOf(0) }
    var forceRefresh by remember(kind) { mutableStateOf(false) }

    // 同一份回调喂两处：Android 端管触摸下拉，桌面端管顶栏上的刷新按钮。
    val requestRefresh: () -> Unit = {
        if (!refreshing) {
            refreshing = true
            forceRefresh = true
            reloadToken += 1
        }
    }
    // 失败页的「重新加载」不是下拉刷新，但同样要跳过缓存重新抓。
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            forceRefresh = true
            reloadToken += 1
        }
    }

    LaunchedEffect(reloadToken) {
        error = null
        // 可能已有上次的缓存：刷新失败就保留旧榜单，只轻提示一次，不让页面变成失败态。
        val hasBoard = board != null
        // 还没有任何数据时（首次加载 / 失败后重试）重新显示加载态。
        if (!hasBoard) loading = true
        try {
            board = HonorRankRepository.load(env, kind, force = forceRefresh) { progress = it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (hasBoard) {
                toaster.show(RefreshFailedTips)
            } else {
                error = e.message ?: DefaultErrorTips
            }
        } finally {
            loading = false
            refreshing = false
            forceRefresh = false
            progress = null
        }
    }

    fun closeSearch() {
        searchExpanded = false
        query = ""
        focusManager.clearFocus()
    }

    // 搜索态下返回键先收起搜索，再按一次才离开本页（与查黑名单页一致）。
    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = searchExpanded,
        onBackCompleted = { closeSearch() },
    )

    // 进入搜索态时把大标题平滑收起，给列表腾出高度。
    LaunchedEffect(searchExpanded) {
        if (!searchExpanded) return@LaunchedEffect
        val limit = scrollBehavior.state.heightOffsetLimit
        if (!limit.isFinite() || limit >= 0f) return@LaunchedEffect
        animate(scrollBehavior.state.heightOffset, limit) { value, _ ->
            scrollBehavior.state.heightOffset = value
        }
    }

    val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    // 4399 的区服上限按周期记录在 meta 里：数据还没加载完时也能在筛选弹层显示范围。
    val maxServer4399 = remember(board, env) {
        board?.maxServer4399 ?: HonorRankRepository.knownMaxServer4399(env)
    }
    val maxServer = platform?.let { honorRankMaxServer(it, maxServer4399) }
    val serverNumber = serverInput.toIntOrNull()
    // 只输数字：非空但解析不出来（超长数字）按越界处理；上限未知（4399 尚未探测）时不校验上限。
    val serverOverRange = serverMode && serverInput.isNotEmpty() &&
        (serverNumber ?: Int.MAX_VALUE) > (maxServer ?: Int.MAX_VALUE)
    // 大总榜不看区服选择：只有选了平台，开关与号码才有意义。
    val targetServer = if (
        platform != null && serverMode && serverNumber != null && serverNumber > 0 && !serverOverRange
    ) {
        serverNumber
    } else {
        null
    }
    // 合服：输入的区服号可能只是同组的一个成员，统一折算到代表区服再过滤。
    val effectiveServer = if (platform != null && targetServer != null) {
        board?.representativeServer(platform, targetServer) ?: targetServer
    } else {
        null
    }

    // 当前视图：大总榜 = 三个平台合并后的全量（已按数值降序）；
    // 平台总榜 = 该平台重新编号；区服视图按该服的原始排名排（合服组共用一份）。
    val viewEntries = remember(board, platform, effectiveServer) {
        val all = board?.entries.orEmpty()
        when {
            effectiveServer != null -> all
                .filter { it.platform == platform && it.server == effectiveServer }
                .sortedBy { it.serverRank }

            platform != null -> all.filter { it.platform == platform }
                .mapIndexed { index, entry ->
                    // 合并名次只在三个平台混排时才有意义；平台总榜按本平台从 1 重排，
                    // 强调色的第一名才能和「No. 1」对得上。
                    if (entry.rank == index + 1) entry else entry.copy(rank = index + 1)
                }

            else -> all
        }
    }
    val filteredEntries = remember(viewEntries, keyword) {
        if (keyword.isEmpty()) {
            viewEntries
        } else {
            viewEntries.filter { it.name.contains(keyword, ignoreCase = true) }
        }
    }
    // 强调只认视图里的第一条：搜索过滤不影响「谁是第一」的判定。
    val emphasizedEntry = viewEntries.firstOrNull()
    // 分页监听常驻，闭包会捕获组合时的列表；用 rememberUpdatedState 保证每次都读最新的一份。
    val latestFilteredEntries by rememberUpdatedState(filteredEntries)

    var visibleCount by remember { mutableIntStateOf(PageSize) }
    var loadingMore by remember { mutableStateOf(false) }
    // 换平台 / 区服或数据整份换掉时重新分页；搜索变化只重置页码，不动数据。
    LaunchedEffect(viewEntries) {
        visibleCount = PageSize
        loadingMore = false
    }
    LaunchedEffect(platform, targetServer, keyword) {
        listState.scrollToItem(0)
    }

    // 接近底部时追加下一页：只在有数据时监听，追加期间不重复触发。
    LaunchedEffect(listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible >= 0 && lastVisible >= info.totalItemsCount - LoadMoreThreshold
        }
            .distinctUntilChanged()
            .collect { nearEnd ->
                val total = latestFilteredEntries.size
                if (nearEnd && !loadingMore && visibleCount < total) {
                    loadingMore = true
                    delay(LoadMoreDelayMillis)
                    visibleCount = (visibleCount + PageSize).coerceAtMost(total)
                    loadingMore = false
                }
            }
    }

    val currentBoard = board
    val headerText = if (keyword.isNotEmpty()) {
        "「$keyword」· 共 ${filteredEntries.size} 条"
    } else {
        buildString {
            if (platform == null) {
                append("全部平台 · 大总榜")
            } else {
                append(platform.title)
                if (effectiveServer != null && targetServer != null) {
                    // 合服时显示整组范围：输入的号码只是组里的一个成员。
                    append(" · ")
                    append(board?.serverRangeLabel(platform, targetServer) ?: "$targetServer")
                    append("服")
                } else {
                    append(" · 总榜")
                }
            }
            append(" · 共 ${filteredEntries.size} 条")
        }
    }

    ScreenScaffold(
        title = kind.title,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        // 顶栏的滚动连接交给 PullToRefresh 统一编排（与查黑名单页一致）。
        attachScrollBehavior = false,
        onRefresh = requestRefresh,
        refreshing = refreshing,
        actions = {
            AppTopBarIconButton(onClick = { showFilter = true }) {
                AppTopBarIcon(
                    base = MiuixIcons.Filter,
                    glass = MiuixIcons.Glass.GlassFilter,
                    contentDescription = "筛选平台区服",
                )
            }
        },
        bottomContent = {
            HonorRankSearchBar(
                query = query,
                expanded = searchExpanded,
                label = "搜索${kind.searchLabel}",
                onQueryChange = { query = it },
                onSearch = { focusManager.clearFocus() },
                onExpandedChange = { searchExpanded = it },
                onCancel = { closeSearch() },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefresh(
                isRefreshing = refreshing,
                onRefresh = requestRefresh,
                modifier = Modifier.fillMaxSize(),
                pullToRefreshState = pullToRefreshState,
                topAppBarScrollBehavior = scrollBehavior,
                // 指示器避开折叠顶栏：内容顶部内边距正好就是顶栏（含搜索框）高度。
                contentPadding = PaddingValues(top = padding.calculateTopPadding()),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                refreshTexts = listOf(
                    "下拉刷新榜单",
                    "松开立即刷新",
                    "正在刷新",
                    "刷新完成",
                ),
            ) {
                when {
                    currentBoard != null -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = padding.calculateTopPadding() + 8.dp,
                            bottom = maxOf(padding.calculateBottomPadding(), imeBottomPadding) + 12.dp,
                        ),
                    ) {
                        item(key = "status") {
                            SmallTitle(text = headerText)
                        }
                        if (currentBoard.failedServers > 0) {
                            item(key = "failedServers") {
                                // 部分区服没拿到数据用勘误卡提醒：淡红底 + 亮红字，与全站警示语义一致。
                                ErrataCard(
                                    // 合服组只抓代表区服，失败时按 1 个目标计数。
                                    text = "有 ${currentBoard.failedServers} 个区服或合服组本次没有返回数据" +
                                        "（可能是新区服榜单尚未生成），已跳过。",
                                    outerPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 10.dp),
                                )
                            }
                        }
                        when {
                            platform != null && serverMode && serverInput.isEmpty() -> item(key = "needServer") {
                                HonorRankHint("已开启区服筛选，请在右上角筛选中输入区服号码")
                            }

                            platform != null && serverMode && targetServer == null -> item(key = "badServer") {
                                HonorRankHint(
                                    if (serverOverRange) "区服号码超出范围，请输入有效的区服号码"
                                    else "请输入有效的区服号码",
                                )
                            }

                            filteredEntries.isEmpty() -> item(key = "empty") {
                                HonorRankHint(
                                    if (keyword.isEmpty()) "暂无榜单数据" else "没有找到匹配的${kind.searchLabel}",
                                )
                            }

                            else -> {
                                val shown = filteredEntries.take(visibleCount)
                                itemsIndexed(
                                    items = shown,
                                    key = { _, entry -> "${entry.platform.id}-${entry.server}-${entry.serverRank}" },
                                ) { _, entry ->
                                    HonorRankCard(
                                        entry = entry,
                                        kind = kind,
                                        // 大总榜 / 平台总榜看视图名次，区服视图看该服的原始排名。
                                        rank = if (effectiveServer != null) entry.serverRank else entry.rank,
                                        emphasized = entry === emphasizedEntry,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp)
                                            .padding(bottom = 10.dp),
                                    )
                                }
                                if (visibleCount < filteredEntries.size) {
                                    item(key = "loadMore") { HonorRankLoadMoreRow(loading = loadingMore) }
                                } else if (filteredEntries.size > PageSize) {
                                    item(key = "allLoaded") { HonorRankAllLoadedRow(filteredEntries.size) }
                                }
                            }
                        }
                    }

                    loading -> HonorRankLoading(padding = padding, progress = progress)

                    else -> HonorRankFailed(
                        padding = padding,
                        message = error.orEmpty().ifEmpty { DefaultErrorTips },
                        onRetry = retry,
                    )
                }
            }

            // 弹层必须放在 Scaffold 的 content 里：miuix 的弹窗宿主由 Scaffold 提供。
            HonorRankFilterSheet(
                show = showFilter,
                platform = platform,
                serverMode = serverMode,
                serverInput = serverInput,
                maxServer4399 = maxServer4399,
                onPlatformChange = { platformId = it?.id },
                onServerModeChange = { enabled ->
                    serverMode = enabled
                    // 开启时先给一个合法值，列表立刻切到该区服；之后由用户改。
                    if (enabled && serverInput.isEmpty()) serverInput = "1"
                },
                onServerInputChange = { serverInput = it },
                onDismissRequest = { showFilter = false },
            )
        }
    }
}
