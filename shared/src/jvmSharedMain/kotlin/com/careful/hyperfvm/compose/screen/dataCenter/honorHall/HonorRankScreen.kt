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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import com.careful.hyperfvm.compose.component.card.WarningCard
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
import com.careful.hyperfvm.compose.data.honorHall.HonorRankBoard
import com.careful.hyperfvm.compose.data.honorHall.HonorRankEntry
import com.careful.hyperfvm.compose.data.honorHall.HonorRankFilterSelection
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankPreferences
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.honorHall.honorServerOptions
import com.careful.hyperfvm.compose.data.honorHall.representativeServer
import com.careful.hyperfvm.compose.data.honorHall.serverRangeLabel
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.FilterCrossfade
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Filter
import top.yukonga.miuix.kmp.icon.glass.Filter as GlassFilter

/** 每次最多展示的条数；滑到接近底部再追加一页。 */
private const val PageSize = 100

/** 距列表底部还剩几条时开始追加，与道具查询弹层同款。 */
private const val LoadMoreThreshold = 3

/** 追加前等回弹动画飞完：追加太快会让列表在回弹过程中「跳」一下。 */
private const val LoadMoreDelayMillis = 350L

/** 已有数据时本次加载失败的轻提示；加载成功不打扰。 */
private const val RefreshFailedTips = "刷新失败，当前为上次加载的数据"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "榜单加载失败，请检查网络后重试。"

/**
 * 单个榜单页：数据由「内容直达」二级页进入时统一预取（按 08:00 换榜周期判定，
 * 本期还没刷过就沿用缓存，过了 08:00 才重新抓全部平台区服）。这里进入时直接读预取结果：
 * 内存里有就立即渲染，没有（首次或预取还没轮到这个榜）才等本榜抓完。
 * 平台 / 区服筛选与搜索都是即时生效的本地计算，不重新联网。
 *
 * 默认不选平台，展示大总榜（五个平台的全部区服一起排）；右上角的筛选按钮打开
 * [HonorRankFilterSheet]，选中平台后直接列出该平台的区服候选：不勾选区服看该平台
 * 总榜，从候选卡片里选一个区服（合服组按组折叠成一项）看该组的原始排名，再点一次
 * 已选区服取消勾选回到平台总榜；再点一次已选平台取消选择，回到大总榜。
 *
 * 图鉴榜只有 4399 的一份全服汇总榜，无法按区服拆分抓取：筛选弹层只保留平台单选，
 * 不列出区服候选；列表按榜单名次展示，条目仍按 XML 的 plat / serverID 带上
 * 平台区服标签，搜索照常可用。
 *
 * 平台 / 区服选择按榜单分别存在本地，六个榜单各记一套；抓取时仍然是全部平台区服。
 *
 * 列表每次最多 100 条，滑到接近底部自动追加；第一名（当前视图的第一）
 * 用 Important 强调色。页面不提供手动刷新：刷新与版本核对都在二级页，
 * 这里只在失败页提供一次跳过缓存的重新抓取。
 */
@Composable
fun HonorRankScreen(kind: HonorRankKind, onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val focusManager = LocalFocusManager.current
    val scrollBehavior = MiuixScrollBehavior()
    // 列表随平台 / 区服筛选换实例（FilterCrossfade 里旧列淡出、新列淡入）：
    // 分页监听与回顶都要跟着「当前筛选那一列」的滚动状态走。
    var activeListState by remember { mutableStateOf(LazyListState()) }

    // 上次的平台 / 区服选择按榜单分别跨启动保存；没存过时 platformId 为 null，即大总榜。
    val preferences = remember(env) { HonorRankPreferences(env) }
    val initialSelection = remember(preferences, kind) { preferences.readSelection(kind) }
    // 平台为 null 表示大总榜：五个平台的全部区服一起排；图鉴榜同样支持选平台，
    // 只是没有区服维度（区分由 rankViewOf 一并忽略）。
    var platformId by rememberSaveable(kind) {
        // 存过但已不认识的平台 id 按大总榜处理，避免旧配置把页面锁进空列表。
        mutableStateOf(initialSelection.platformId?.takeIf { HonorPlatform.fromId(it) != null })
    }
    val platform = platformId?.let { HonorPlatform.fromId(it) }
    // serverInput 为空表示看所选平台总榜；非空看该区服（合服组共用一份）的榜单。
    var serverInput by rememberSaveable(kind) { mutableStateOf(initialSelection.serverInput) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var showFilter by rememberSaveable { mutableStateOf(false) }
    val keyword = query.trim()

    // 选择一变就按榜单落盘：各榜各记一套，下次进入只换视图，数据仍然抓全部平台区服。
    LaunchedEffect(kind, platformId, serverInput) {
        preferences.saveSelection(
            kind,
            HonorRankFilterSelection(
                platformId = platformId,
                serverInput = serverInput,
            ),
        )
    }

    // 数据由二级页预取：内存里有就立即渲染；没有（首次或还没轮到这个榜）才等本榜抓完。
    var board by remember(kind) { mutableStateOf(HonorRankRepository.cachedBoard(kind)) }
    var loading by remember(kind) { mutableStateOf(board == null) }
    var progress by remember(kind) { mutableStateOf<HonorRankRepository.Progress?>(null) }
    var error by remember(kind) { mutableStateOf<String?>(null) }
    var reloadToken by remember(kind) { mutableIntStateOf(0) }
    var forceRefresh by remember(kind) { mutableStateOf(false) }

    // 失败页的「重新加载」不是刷新，但同样要跳过缓存与版本比对，重新抓一份。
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

    // 4399 的区服上限记在 meta 里：数据还没加载完时也能在筛选弹层显示范围。
    val maxServer4399 = remember(board, env) {
        board?.maxServer4399 ?: HonorRankRepository.knownMaxServer4399(env)
    }

    // 当前筛选下的完整视图：平台 / 区服 / 搜索都算完，列表头部文案一并算好。
    val currentView = remember(board, platformId, serverInput, keyword, maxServer4399) {
        board?.let { rankViewOf(it, kind, platform, serverInput, keyword, maxServer4399) }
    }
    // 分页监听常驻，闭包会捕获组合时的列表；用 rememberUpdatedState 保证每次都读最新的一份。
    val latestFilteredEntries by rememberUpdatedState(currentView?.entries.orEmpty())

    var visibleCount by remember { mutableIntStateOf(PageSize) }
    var loadingMore by remember { mutableStateOf(false) }
    // 换平台 / 区服或数据整份换掉时重新分页；搜索变化只重置页码，不动数据。
    LaunchedEffect(board, platformId, serverInput) {
        visibleCount = PageSize
        loadingMore = false
    }

    // 接近底部时追加下一页：只在有数据时监听，追加期间不重复触发。
    LaunchedEffect(activeListState) {
        val state = activeListState
        snapshotFlow {
            val info = state.layoutInfo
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

    // 区服选择必须落在当前平台的有效候选上：旧偏好、或平台区服上限变化后留下的号码
    // 如果在候选里找不到（越界 / 不存在 / 别的平台），就清回平台总榜，避免列表停在
    // 「所选区服无效」的空白态；未选平台与图鉴榜更不该留区服号。
    LaunchedEffect(platformId, serverInput, maxServer4399, currentBoard) {
        if (serverInput.isEmpty()) return@LaunchedEffect
        val target = platform
        if (target == null || kind.isGlobal) {
            serverInput = ""
            return@LaunchedEffect
        }
        // 榜单还没加载完（4399 的区服上限未知）：先保留偏好，等候选可算后再校验。
        val loaded = currentBoard ?: return@LaunchedEffect
        val groups = loaded.mergedServerGroups
        val options = honorServerOptions(target, honorRankMaxServer(target, maxServer4399), groups)
        if (options.isEmpty()) return@LaunchedEffect
        val current = serverInput.toIntOrNull()?.takeIf { it > 0 }
            ?.let { representativeServer(target, it, groups) }
        if (options.none { it.server == current }) {
            serverInput = ""
        }
    }

    ScreenScaffold(
        title = kind.title,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        actions = {
            AppTopBarIconButton(onClick = { showFilter = true }) {
                AppTopBarIcon(
                    base = MiuixIcons.Filter,
                    glass = MiuixIcons.Glass.GlassFilter,
                    // 图鉴榜只能筛平台，文案跟着区分。
                    contentDescription = if (kind.isGlobal) "筛选平台" else "筛选平台区服",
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
            when {
                currentBoard != null -> FilterCrossfade(
                    targetState = platformId to serverInput,
                    modifier = Modifier.fillMaxSize(),
                    label = "honorRankFilter",
                ) { key ->
                    val (keyPlatformId, keyServerInput) = key
                    // 过渡期间旧列还在淡出：条目按它自己那份平台 / 区服算；搜索词不触发过渡，
                    // 两份共用最新值。
                    val view = remember(key, currentBoard, keyword) {
                        rankViewOf(
                            board = currentBoard,
                            kind = kind,
                            platform = keyPlatformId?.let { HonorPlatform.fromId(it) },
                            serverInput = keyServerInput,
                            keyword = keyword,
                            maxServer4399 = maxServer4399,
                        )
                    }
                    // 每份筛选一份自己的滚动状态：过渡期间两份共存，不能共享；
                    // 新结果从顶部开始。
                    val columnState = rememberSaveable(key, saver = LazyListState.Saver) {
                        LazyListState()
                    }
                    // 分页监听与回顶只认当前筛选这一份。
                    SideEffect {
                        if (keyPlatformId == platformId && keyServerInput == serverInput) {
                            activeListState = columnState
                        }
                    }
                    // 同一份列表里换搜索词后回到顶部；换平台或区服时新列本来就从头开始，
                    // 不在这里插一脚（否则会把淡出中的旧列拉回顶部）。
                    LaunchedEffect(keyword) {
                        columnState.scrollToItem(0)
                    }
                    LazyColumn(
                        state = columnState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = padding.calculateTopPadding() + 8.dp,
                            bottom = maxOf(padding.calculateBottomPadding(), imeBottomPadding) + 12.dp,
                        ),
                    ) {
                        item(key = "status") {
                            SmallTitle(text = view.headerText)
                        }
                        if (currentBoard.failedServers > 0) {
                            item(key = "failedServers") {
                                // 部分区服没拿到数据用WarningCard提醒：淡红底 + 亮红字，与全站警示语义一致。
                                WarningCard(
                                    // 合服组只抓代表区服，失败时按 1 个目标计数。
                                    text = "有 ${currentBoard.failedServers} 个区服或合服组本次没有返回数据" +
                                        "（可能是新区服榜单尚未生成），已跳过。",
                                    outerPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 10.dp),
                                )
                            }
                        }
                        when {
                            view.serverInvalid -> item(key = "badServer") {
                                HonorRankHint(
                                    if (view.serverOverRange) "所选区服超出当前区服范围，请在右上角筛选中重新选择"
                                    else "所选区服无效，请在右上角筛选中重新选择",
                                )
                            }

                            view.entries.isEmpty() -> item(key = "empty") {
                                HonorRankHint(
                                    when {
                                        keyword.isNotEmpty() -> "没有找到匹配的${kind.searchLabel}"
                                        // 图鉴榜选到没有玩家上榜的平台（如目前的 3366 / 7K7K）。
                                        kind.isGlobal && view.platform != null -> "该平台暂无玩家上榜"
                                        else -> "暂无榜单数据"
                                    },
                                )
                            }

                            else -> {
                                val shown = view.entries.take(visibleCount)
                                itemsIndexed(
                                    items = shown,
                                    key = { _, entry -> "${entry.platform.id}-${entry.server}-${entry.serverRank}" },
                                ) { _, entry ->
                                    HonorRankCard(
                                        entry = entry,
                                        kind = kind,
                                        // 大总榜 / 平台总榜看视图名次，区服视图看该服的原始排名。
                                        rank = if (view.effectiveServer != null) entry.serverRank else entry.rank,
                                        emphasized = entry === view.titleEntry,
                                        // 搜索时条目平滑增删与换位；换平台 / 区服的整份刷新
                                        // 由外层 FilterCrossfade 负责。
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(horizontal = 12.dp)
                                            .padding(bottom = 10.dp),
                                    )
                                }
                                if (visibleCount < view.entries.size) {
                                    item(key = "loadMore") { HonorRankLoadMoreRow(loading = loadingMore) }
                                } else if (view.entries.size > PageSize) {
                                    item(key = "allLoaded") { HonorRankAllLoadedRow(view.entries.size) }
                                }
                            }
                        }
                    }
                }

                loading -> HonorRankLoading(padding = padding, progress = progress, global = kind.isGlobal)

                else -> HonorRankFailed(
                    padding = padding,
                    message = error.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = retry,
                )
            }

            // 弹层必须放在 Scaffold 的 content 里：miuix 的弹窗宿主由 Scaffold 提供。
            // 图鉴榜只有平台一个维度，弹层里的区服块由 platformOnly 藏起来。
            HonorRankFilterSheet(
                show = showFilter,
                platform = platform,
                serverInput = serverInput,
                maxServer4399 = maxServer4399,
                mergedGroups = currentBoard?.mergedServerGroups.orEmpty(),
                platformOnly = kind.isGlobal,
                onPlatformChange = { next ->
                    platformId = next?.id
                    // 换平台后旧平台的区服号不再适用：清空选区服即落到新平台总榜，
                    // 由用户在新平台的区服候选里再点（不点就看平台总榜）。
                    serverInput = ""
                },
                onServerSelect = { option -> serverInput = option?.server?.toString().orEmpty() },
                onDismissRequest = { showFilter = false },
            )
        }
    }
}

/**
 * 一份榜单视图：筛选与搜索都算完之后的条目，外加列表头部要用的信息。
 *
 * 筛选切换的过渡期间新旧两份结果同时存在，各自按自己那份参数渲染——
 * 所以这些计算必须收在纯函数里，而不是读调用处的可变状态。
 */
private data class RankView(
    /** 当前视图对应的平台；null 是大总榜。 */
    val platform: HonorPlatform?,
    /** 合服折算后的代表区服；区服视图按它过滤。 */
    val effectiveServer: Int?,
    /** 选定的区服超出该平台区服上限。 */
    val serverOverRange: Boolean,
    /** 选了区服但落不到有效区服（越界或号码无效），列表提示重新选择。 */
    val serverInvalid: Boolean,
    /** 搜索过滤后的条目。 */
    val entries: List<HonorRankEntry>,
    /** 强调色的第一名：未搜索过滤的第一条（搜索不影响「谁是第一」的判定）。 */
    val titleEntry: HonorRankEntry?,
    /** 列表头部小标题：「全部平台 · 大总榜 · 共 N 条」这类文案。 */
    val headerText: String,
)

/**
 * 按一套筛选参数算出榜单视图：
 * 大总榜 = 五个平台合并后的全量（已按数值降序）；平台总榜 = 该平台重新编号；
 * 区服视图按该服的原始排名排（合服组共用一份）；keyword 非空只留名字匹配的条目。
 * 区服只在选了平台时才有意义，serverInput 为空即看平台总榜；图鉴榜只有平台一个维度，
 * 区服选择一律忽略。
 */
private fun rankViewOf(
    board: HonorRankBoard,
    kind: HonorRankKind,
    platform: HonorPlatform?,
    serverInput: String,
    keyword: String,
    maxServer4399: Int?,
): RankView {
    // 没选平台时看大总榜，不看区服；图鉴榜无法按区服拆分，残留的区服号也一律忽略。
    val serverFilter = platform != null && !kind.isGlobal
    val maxServer = platform?.let { honorRankMaxServer(it, maxServer4399) }
    val serverNumber = serverInput.toIntOrNull()
    // 值来自候选卡或旧偏好：非空但解析不出来（脏数据）按越界处理；上限未知（4399 尚未探测）时不校验上限。
    val serverOverRange = serverFilter && serverInput.isNotEmpty() &&
        (serverNumber ?: Int.MAX_VALUE) > (maxServer ?: Int.MAX_VALUE)
    // 不选区服（serverInput 为空）看平台总榜；选了但落不到有效区服时列表要给提示。
    val targetServer = if (serverFilter && serverNumber != null && serverNumber > 0 && !serverOverRange) {
        serverNumber
    } else {
        null
    }
    val serverInvalid = serverFilter && serverInput.isNotEmpty() && targetServer == null
    // 合服：选定的区服或旧偏好里的号码可能只是同组的一个成员，统一折算到代表区服再过滤。
    val effectiveServer = if (platform != null && targetServer != null) {
        board.representativeServer(platform, targetServer)
    } else {
        null
    }

    val all = board.entries
    val viewEntries = when {
        effectiveServer != null -> all
            .filter { it.platform == platform && it.server == effectiveServer }
            .sortedBy { it.serverRank }

        platform != null -> all.filter { it.platform == platform }
            .mapIndexed { index, entry ->
                // 合并名次只在多个平台混排时才有意义；平台总榜按本平台从 1 重排，
                // 强调色的第一名才能和「No. 1」对得上。
                if (entry.rank == index + 1) entry else entry.copy(rank = index + 1)
            }

        else -> all
    }
    val filtered = if (keyword.isEmpty()) {
        viewEntries
    } else {
        viewEntries.filter { it.name.contains(keyword, ignoreCase = true) }
    }
    val headerText = if (keyword.isNotEmpty()) {
        "「$keyword」· 共 ${filtered.size} 条"
    } else {
        buildString {
            if (kind.isGlobal) {
                // 图鉴榜只有一份全服汇总榜：不选平台看大总榜，选了就是该平台的上榜名单。
                append(platform?.title ?: "大总榜")
            } else if (platform == null) {
                append("全部平台 · 大总榜")
            } else {
                append(platform.title)
                if (effectiveServer != null && targetServer != null) {
                    // 合服时显示整组范围：选中的可能只是组里的一个成员。
                    append(" · ")
                    append(board.serverRangeLabel(platform, targetServer))
                    append("服")
                } else {
                    append(" · 总榜")
                }
            }
            append(" · 共 ${filtered.size} 条")
        }
    }
    return RankView(
        platform = platform,
        effectiveServer = effectiveServer,
        serverOverRange = serverOverRange,
        serverInvalid = serverInvalid,
        entries = filtered,
        titleEntry = viewEntries.firstOrNull(),
        headerText = headerText,
    )
}
