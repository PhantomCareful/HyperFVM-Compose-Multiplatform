package com.careful.hyperfvm.compose.screen.announcement

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.data.announcement.AnnouncementCovers
import com.careful.hyperfvm.compose.data.announcement.OfficialEntry
import com.careful.hyperfvm.compose.data.announcement.OfficialFeed
import com.careful.hyperfvm.compose.data.announcement.OfficialOpus
import com.careful.hyperfvm.compose.data.announcement.OfficialRepository
import com.careful.hyperfvm.compose.data.announcement.OfficialVideo
import com.careful.hyperfvm.compose.data.announcement.OfficialVideoOrder
import com.careful.hyperfvm.compose.data.announcement.VideoWebBaseUrl
import com.careful.hyperfvm.compose.data.announcement.formatOfficialCount
import com.careful.hyperfvm.compose.data.bilibili.BiliAccount
import com.careful.hyperfvm.compose.data.bilibili.BiliLoginApi
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppPullToRefresh
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.FilterCrossfade
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.rememberLazyListStates
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** 双页签的标题：图文动态走 opus 阅读页，投稿视频进 App 内视频播放页。 */
private val OfficialTabs = listOf("图文动态", "投稿视频")

/** 列表里的发布时间：带上时分秒，精确到秒。 */
private val EntryDateFormat = SimpleDateFormat("yyyy年M月d日 HH:mm:ss", Locale.CHINA).apply {
    timeZone = TimeZone.getTimeZone("Asia/Shanghai")
}

/**
 * 卡片几何：图文动态与投稿视频同款卡片，封面都在文字下方、占满卡片宽度，按 16:9 裁切。
 */
private val CoverCornerRadius = 10.dp
private const val OpusCoverAspectRatio = 16f / 9f

/** 宽屏上的列表栏最大宽度：收窄居中，与公告正文页的「文档栏」同一个观感。 */
private val OfficialMaxWidth = 720.dp

/** TabRow 在顶栏 bottomContent 里的上下留白，与食神谱目录页保持一致。 */
private val TabRowVerticalPadding = 6.dp

/** 搜索框上下的留白，与兑换清单、防御卡合集等页面的搜索框一致。 */
private val SearchFieldVerticalPadding = 6.dp

/** 投稿视频排序菜单：索引 0 按发布时间（最新在前，默认），索引 1 按播放量（最多播放）。 */
private val VideoSortOptions = listOf("按时间（最新在前）", "按播放量")

/**
 * 未登录时的登录引导：官方动态与投稿视频接口已不再支持免登录获取（直接回 HTTP 412），
 * 两个子页在未登录时都只展示这张提示卡，引导用户点右上角的账号按钮登录。
 */
private const val OfficialLoginTips =
    "查看哔哩哔哩图文动态与投稿视频需要先登录账号，请您点击右上角的按钮登录您的哔哩哔哩账号。"

/** 登录过期时的警示：接口不再回退到免登录获取，过期后只能重新登录。 */
private const val OfficialLoginExpiredTip =
    "登录已过期，当前无法获取图文动态与投稿视频。请点击右上角的按钮重新登录。"

/** 底部自动加载连续拿到空页时的上限：到顶后改为手动点「加载更多」，避免无休止地翻页。 */
private const val MaxAutoEmptyRounds = 2

/**
 * 刷新刷出新内容时的整列表过渡：先淡出旧列表、再淡入带新内容的列表。
 * 两段合计 500ms，与筛选切换的 [FilterCrossfade] 时长一致。
 */
private const val OfficialListSwapOutMillis = 200
private const val OfficialListSwapInMillis = 300

/** 下拉刷新的四段文案：图文动态与投稿视频各用一套，说明正在刷新的内容。 */
private val OfficialDynamicRefreshTexts = listOf("下拉刷新动态", "松开立即刷新", "正在刷新", "刷新完成")
private val OfficialVideoRefreshTexts = listOf("下拉刷新视频", "松开立即刷新", "正在刷新", "刷新完成")

/** 列表页的三种状态：加载中、已拿到、失败（可重试）。 */
private sealed interface OfficialListUiState {
    data object Loading : OfficialListUiState
    data class Ready(val entries: List<OfficialEntry>, val hasMore: Boolean) : OfficialListUiState
    data class Failed(val message: String) : OfficialListUiState
}

/**
 * 一个列表的分页状态：缓存上屏、静默刷新、下拉刷新与加载更多都在这里。
 *
 * 普通列表与搜索态各建一组（图文动态、两种排序的投稿视频各一份），切换时互不影响；
 * `loadedLogin` 记住这份数据是在什么登录态下拿到的，登录 / 退出后重新进入需要刷新。
 */
private class OfficialPane(
    private val loadCached: suspend () -> OfficialFeed<OfficialEntry>?,
    private val loadFresh: suspend () -> OfficialFeed<OfficialEntry>,
    private val loadMore: suspend () -> OfficialFeed<OfficialEntry>,
) {
    var state by mutableStateOf<OfficialListUiState>(OfficialListUiState.Loading)
        private set

    var refreshing by mutableStateOf(false)
        private set

    var loadingMore by mutableStateOf(false)
        private set

    var loadMoreError by mutableStateOf<String?>(null)
        private set

    /**
     * 刷新拿到与当前上屏不同的内容（例如顶部多了新动态）时 +1：
     * 界面据此把整列表先淡出再淡入，新条目不会直接插到旧列表上方。
     * 内容相同（仅 hasMore 等元数据变化）或加载更多追加条目时不递增。
     */
    var swapSequence by mutableIntStateOf(0)
        private set

    /** 每完成一次加载更多就 +1：作为底部加载行的 LaunchedEffect 键，驱动连续翻页。 */
    var loadMoreRound by mutableIntStateOf(0)
        private set

    /** 连续拿到空页的轮数：到上限后底部加载行改回手动按钮。 */
    var consecutiveEmpty by mutableIntStateOf(0)
        private set

    var loadedLogin: Boolean? = null
        private set

    fun invalidate() {
        loadedLogin = null
    }

    /**
     * 首次进入 / 静默刷新 / 下拉刷新。
     *
     * `userRefresh` 为 true 时（下拉刷新、桌面刷新按钮）失败弹提示；
     * 为 false 时先拿缓存上屏再后台刷新，后台刷新失败不打断已上屏的旧内容。
     */
    suspend fun load(userRefresh: Boolean, onRefreshError: (String) -> Unit) {
        loadedLogin = BiliAccount.isLoggedIn
        if (userRefresh) refreshing = true
        loadMoreError = null
        try {
            if (!userRefresh) {
                val cached = loadCached()
                if (cached != null) {
                    state = OfficialListUiState.Ready(cached.entries, cached.hasMore)
                } else if (state !is OfficialListUiState.Ready) {
                    state = OfficialListUiState.Loading
                }
            } else if (state !is OfficialListUiState.Ready) {
                state = OfficialListUiState.Loading
            }
            val fresh = loadFresh()
            val previous = state as? OfficialListUiState.Ready
            if (previous != null && previous.entries != fresh.entries) {
                // 刷出与当前上屏不一样的内容：通知界面先淡出旧列表，再换上新内容淡入。
                swapSequence += 1
            }
            state = OfficialListUiState.Ready(fresh.entries, fresh.hasMore)
            consecutiveEmpty = 0
            loadMoreRound = 0
        } catch (e: CancellationException) {
            // 效果被取消（切页签 / 离开页面）：清掉登录态标记，下次进来还能重新加载。
            loadedLogin = null
            throw e
        } catch (e: Exception) {
            if (state is OfficialListUiState.Ready) {
                if (userRefresh) onRefreshError(e.message ?: "刷新失败")
            } else {
                state = OfficialListUiState.Failed(e.message ?: "官方动态加载失败。")
            }
        } finally {
            if (userRefresh) refreshing = false
        }
    }

    /** 加载下一页：只有已上屏且还有更多时才动手，失败在底部加载行里显示重试。 */
    suspend fun loadNext() {
        val current = state as? OfficialListUiState.Ready ?: return
        if (refreshing || loadingMore || !current.hasMore) return
        loadingMore = true
        loadMoreError = null
        try {
            val feed = loadMore()
            val grew = feed.entries.size > current.entries.size
            state = OfficialListUiState.Ready(feed.entries, feed.hasMore)
            consecutiveEmpty = if (grew) 0 else consecutiveEmpty + 1
            loadMoreRound += 1
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            loadMoreError = e.message ?: "加载更多失败。"
        } finally {
            loadingMore = false
        }
    }
}

/**
 * 搜索态的三份列表分页状态：图文动态、视频按时间、视频按播放量各一份。
 * 搜索词一变整组重建，从第 1 页重新请求空间搜索接口。
 */
private class OfficialSearchPanes(
    val dynamics: OfficialPane,
    val timeVideos: OfficialPane,
    val playVideos: OfficialPane,
)

/**
 * 官方动态页：直接抓取官方账号「美食大战老鼠官方」的图文动态与投稿视频。
 *
 * 顶栏下方用 TabRow 分「图文动态 / 投稿视频」两页签，页面间也可以左右滑动
 * （[HorizontalPager]）：图文点开进 Opus 阅读页（复用公告正文解析），视频在 Android 进
 * App 内播放页、在桌面端交给浏览器打开。两个页签固定先显示最新内容，各自先上屏本地
 * 缓存再静默刷新，滑到底部自动翻下一页；不做年份筛选。投稿视频可由顶栏菜单在
 * 「按时间（最新在前）」与「按播放量」之间切换，图文动态固定按最新在前。
 *
 * TabRow 下方常驻搜索框：提交后按当前页签调用空间搜索接口（图文动态走 `feed/space/search`，
 * 投稿视频走 `arc/search` 的 keyword 参数，与 PiliPlus 的空间内搜索同一套接口），
 * 在账号发表的全部动态 / 视频里按关键词查找，而不是只搜已加载的列表；搜索词跨页签保留，
 * 清空输入或点取消恢复默认列表。
 *
 * 接口已不再支持免登录获取（直接回 HTTP 412）：未登录时两个页签都只展示一张引导登录的
 * TipsCard，不发任何列表请求，登录后才恢复缓存上屏 + 静默刷新与分页。
 */
@Composable
fun OfficialSpaceScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val navigator = LocalNavigator.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val scrollBehavior = MiuixScrollBehavior()

    val pagerState = rememberPagerState(pageCount = { OfficialTabs.size })
    // 投稿视频排序：0 按时间（最新在前），1 按播放量。
    var videoSort by rememberSaveable { mutableIntStateOf(0) }
    val videoOrder = if (videoSort == 0) OfficialVideoOrder.PublishTime else OfficialVideoOrder.PlayCount
    // 输入框文本与「已提交搜索」的关键词分开：敲字时不请求接口，按键盘搜索键才把 query 提交成
    // searchKeyword（清空输入则立即退出搜索）。搜索词图文动态与投稿视频共用、跨页签保留。
    var query by rememberSaveable { mutableStateOf("") }
    var searchKeyword by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }

    fun submitSearch() {
        searchKeyword = query.trim()
        focusManager.clearFocus()
    }

    fun closeSearch() {
        query = ""
        searchKeyword = ""
        searchExpanded = false
        focusManager.clearFocus()
    }

    // 三份独立滚动位置：0 图文动态，1 视频按时间，2 视频按播放量。
    // 走 saveable，切页签、切排序再压详情页返回也能回到原处。
    val listStates = rememberLazyListStates(3)
    // 搜索结果另配三份滚动位置：与普通列表互不串位，搜索词一变整组重置从头开始。
    val searchListStates = rememberLazyListStates(3, resetKey = searchKeyword)
    // 当前生效的滚动状态组：搜索中换成搜索结果那三份。
    val visibleListStates = if (searchKeyword.isEmpty()) listStates else searchListStates
    // 顶栏折叠按当前页列表的真实位置现算：横向滑动过程中 currentPage 一变就切到那一页的列表。
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = {
            val state = if (pagerState.currentPage == 0) {
                visibleListStates[0]
            } else {
                visibleListStates[1 + videoSort.coerceIn(VideoSortOptions.indices)]
            }
            state.topItemPosition()
        },
    )

    val dynamicsPane = remember(env) {
        OfficialPane(
            loadCached = { OfficialRepository.cachedDynamics(env) },
            loadFresh = { OfficialRepository.loadDynamics(env, refresh = true) },
            loadMore = { OfficialRepository.loadMoreDynamics(env) },
        )
    }
    // 两种排序各持一份分页状态：切排序回来不用重拉，淡出中的旧列表也能取到自己那份数据。
    val timeVideosPane = remember(env) {
        OfficialPane(
            loadCached = { OfficialRepository.cachedVideos(env, OfficialVideoOrder.PublishTime) },
            loadFresh = { OfficialRepository.loadVideos(env, OfficialVideoOrder.PublishTime, refresh = true) },
            loadMore = { OfficialRepository.loadMoreVideos(env, OfficialVideoOrder.PublishTime) },
        )
    }
    val playVideosPane = remember(env) {
        OfficialPane(
            loadCached = { OfficialRepository.cachedVideos(env, OfficialVideoOrder.PlayCount) },
            loadFresh = { OfficialRepository.loadVideos(env, OfficialVideoOrder.PlayCount, refresh = true) },
            loadMore = { OfficialRepository.loadMoreVideos(env, OfficialVideoOrder.PlayCount) },
        )
    }
    val videosPane = if (videoOrder == OfficialVideoOrder.PublishTime) timeVideosPane else playVideosPane

    // 搜索态三份列表的分页状态：按服务端关键词搜索账号已发布的全部图文动态 / 投稿视频。
    // 搜索词一变整组重建（三份都从第 1 页重新请求），清空搜索词回到上面那三份普通列表。
    val searchPanes = remember(searchKeyword) {
        if (searchKeyword.isEmpty()) {
            null
        } else {
            OfficialSearchPanes(
                dynamics = OfficialPane(
                    loadCached = { OfficialRepository.cachedDynamicsSearch(searchKeyword) },
                    loadFresh = { OfficialRepository.searchDynamics(searchKeyword) },
                    loadMore = { OfficialRepository.loadMoreDynamicsSearch(searchKeyword) },
                ),
                timeVideos = OfficialPane(
                    loadCached = { OfficialRepository.cachedVideosSearch(OfficialVideoOrder.PublishTime, searchKeyword) },
                    loadFresh = { OfficialRepository.searchVideos(searchKeyword, OfficialVideoOrder.PublishTime) },
                    loadMore = { OfficialRepository.loadMoreVideosSearch(searchKeyword, OfficialVideoOrder.PublishTime) },
                ),
                playVideos = OfficialPane(
                    loadCached = { OfficialRepository.cachedVideosSearch(OfficialVideoOrder.PlayCount, searchKeyword) },
                    loadFresh = { OfficialRepository.searchVideos(searchKeyword, OfficialVideoOrder.PlayCount) },
                    loadMore = { OfficialRepository.loadMoreVideosSearch(searchKeyword, OfficialVideoOrder.PlayCount) },
                ),
            )
        }
    }

    // 点击 Tab 立即切到目标页（弹簧动画还没开始 currentPage 仍是旧值），
    // 加载、顶栏菜单、桌面刷新都按目标页算；搜索中当前生效的是对应排序的搜索列表。
    val activePage = pagerState.targetPage.coerceIn(OfficialTabs.indices)
    val activePane = if (activePage == 0) {
        searchPanes?.dynamics ?: dynamicsPane
    } else {
        searchPanes?.let { if (videoOrder == OfficialVideoOrder.PublishTime) it.timeVideos else it.playVideos } ?: videosPane
    }
    // 正在刷新的是哪份列表：下拉刷新只让那一份转圈，切页签不会把旧列表的转圈带过去。
    var reloadToken by remember { mutableIntStateOf(0) }
    var refreshingPane by remember { mutableStateOf<OfficialPane?>(null) }
    val requestRefresh: (OfficialPane) -> Unit = { pane ->
        refreshingPane = pane
        reloadToken += 1
    }
    // 未登录时没有可刷新的列表（接口已不支持免登录获取），桌面端刷新入口一并收起。
    val refreshAction: (() -> Unit)? = if (BiliAccount.isLoggedIn) {
        { requestRefresh(activePane) }
    } else {
        null
    }

    // 登录态随时可能在别处失效：进页面静默校验一次，失效就清掉登录态并在顶部亮 WarningCard。
    LaunchedEffect(Unit) {
        if (BiliAccount.isLoggedIn &&
            BiliLoginApi.checkSession() == BiliLoginApi.SessionState.Expired
        ) {
            BiliAccount.markExpired()
        }
    }

    LaunchedEffect(reloadToken, BiliAccount.isLoggedIn, activePage, videoOrder, searchKeyword) {
        val pane = activePane
        val userRefresh = reloadToken > 0 && refreshingPane === pane
        if (userRefresh) refreshingPane = null
        // 未登录时接口固定返回 HTTP 412，不再发请求：两个子页都只展示登录引导。
        // 普通列表与搜索列表的登录态标记都清掉，重新登录后一定会重新拉取。
        if (!BiliAccount.isLoggedIn) {
            dynamicsPane.invalidate()
            timeVideosPane.invalidate()
            playVideosPane.invalidate()
            searchPanes?.let {
                it.dynamics.invalidate()
                it.timeVideos.invalidate()
                it.playVideos.invalidate()
            }
            return@LaunchedEffect
        }
        // 已按同一个登录态加载过的列表不重复拉（切回已加载的页签直接展示）。
        if (!userRefresh && pane.loadedLogin == BiliAccount.isLoggedIn) return@LaunchedEffect
        pane.load(userRefresh) { toaster.show(it) }
    }

    // 页签、视频排序与搜索词的完整参数：任何一项变化都把顶栏展开（新页从顶部开始看），
    // 首次组合跳过，从详情页返回时保留恢复出来的滚动位置。
    val viewKey: Triple<Int, Int, String> =
        Triple(activePage, if (activePage == 1) videoSort else 0, searchKeyword)
    val lastViewKey = remember { mutableStateOf(viewKey) }
    LaunchedEffect(viewKey) {
        if (lastViewKey.value == viewKey) return@LaunchedEffect
        lastViewKey.value = viewKey
        topBarSync.syncExpanded()
    }

    // 切换排序：列表换一份结果，滚动位置从头开始（与全站筛选 / 排序切换的语义一致）。
    // 搜索中同样换到对应排序的搜索结果滚动状态（搜索词变化时该组状态已由 resetKey 重置）。
    val selectVideoSort: (Int) -> Unit = { sort ->
        val next = sort.coerceIn(VideoSortOptions.indices)
        if (videoSort != next) {
            videoSort = next
            scope.launch { visibleListStates[1 + next].scrollToItem(0) }
        }
    }
    // 投稿视频排序菜单：按时间（最新在前）或按播放量互斥。
    val sortMenuEntries = remember(videoSort, searchKeyword) {
        listOf(
            DropdownEntry(
                items = VideoSortOptions.mapIndexed { index, label ->
                    DropdownItem(
                        text = label,
                        selected = videoSort == index,
                        onClick = { selectVideoSort(index) },
                    )
                },
            ),
        )
    }

    ScreenScaffold(
        title = "官方动态",
        // 带 TabRow 的页面统一固定小标题：顶栏下方常驻分段选择器，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 两个页签各自滚动，切页签后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
        attachScrollBehavior = isDesktopPlatform,
        onRefresh = refreshAction,
        refreshing = activePane.refreshing,
        actions = {
            // 账号入口：未登录时是「去登录」，登录后可以在这里查看 / 退出账号。
            AppTopBarIconButton(
                onClick = { navigator.push(Route.BiliLogin) },
                modifier = Modifier.navExpansionSource(Route.BiliLogin, cornerRadius = 22.dp),
            ) {
                AppTopBarIcon(
                    base = AppIcons.ContactsCircle,
                    glass = AppIcons.GlassContactsCircle,
                    contentDescription = if (BiliAccount.isLoggedIn) "已登录哔哩哔哩账号" else "登录哔哩哔哩账号",
                )
            }
            // 投稿视频可按时间或播放量排序；图文动态与未登录（只展示登录引导）都不显示排序入口。
            if (activePage == 1 && BiliAccount.isLoggedIn) {
                AppIconDropdownMenu(
                    entries = sortMenuEntries,
                    collapseOnSelection = true,
                ) {
                    AppTopBarIcon(
                        base = AppIcons.Sort,
                        glass = AppIcons.GlassSort,
                        contentDescription = "投稿视频排序",
                    )
                }
            }
        },
        bottomContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = TabRowVerticalPadding),
                ) {
                    Crossfade(
                        targetState = settings.isGlassStyle,
                        animationSpec = tween(ThemeStyleFadeMillis),
                        label = "officialTabRowStyle",
                    ) { glassStyle ->
                        // 选中态跟 targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会
                        // 途经中间页，targetPage 在动画启动时就是终点。
                        val onSelectTab: (Int) -> Unit = { index ->
                            scope.launch { pagerState.springAnimateToPage(index) }
                        }
                        if (glassStyle) {
                            // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏（GlassTabRow 读顶栏上下文）。
                            GlassTabRow(
                                tabs = OfficialTabs,
                                selectedIndex = activePage,
                                onSelect = onSelectTab,
                                backdrop = LocalBlurBackdrop.current,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            // 取样层必须在这里读：LocalBlurBackdrop 由 ScreenScaffold 在自己的子组合里提供。
                            val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                            val colors = TabRowDefaults.tabRowColors(
                                backgroundColor = if (blurAvailable) {
                                    Color.Transparent
                                } else {
                                    MiuixTheme.colorScheme.surface
                                },
                            )
                            TabRow(
                                tabs = OfficialTabs,
                                selectedTabIndex = activePage,
                                onTabSelected = onSelectTab,
                                colors = colors,
                            )
                        }
                    }
                }
                // 搜索框固定在 TabRow 下方（与兑换清单同款）：按键盘搜索键提交后，按当前页签在
                // 账号发表的全部图文动态 / 投稿视频里按关键词搜索；清空输入立即恢复默认列表。
                // 未登录时只展示登录引导、没有可搜索的内容，搜索框一并收起。
                if (BiliAccount.isLoggedIn) {
                    OfficialSearchField(
                        query = query,
                        expanded = searchExpanded,
                        label = if (activePage == 0) "搜索图文动态" else "搜索投稿视频",
                        onQueryChange = { text ->
                            query = text
                            // 清空输入立即退出搜索，回到默认列表。
                            if (text.isBlank()) searchKeyword = ""
                        },
                        onSearch = { submitSearch() },
                        onExpandedChange = { searchExpanded = it },
                        onCancel = { closeSearch() },
                    )
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            // 与主界面一致：只有设置里打开「左右滑动切换页面」才允许手势翻页，
            // Tab 点击走的程序化动画不受影响。
            userScrollEnabled = settings.pageUserScroll,
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                snapAnimationSpec = PagerNavigationSpringSpec,
            ),
            key = { it },
        ) { page ->
            when (page) {
                0 -> {
                    val pane = searchPanes?.dynamics ?: dynamicsPane
                    OfficialPaneContent(
                        pane = pane,
                        listState = visibleListStates[0],
                        padding = padding,
                        loadingLabel = if (searchKeyword.isEmpty()) "动态加载中" else "正在搜索动态",
                        refreshTexts = OfficialDynamicRefreshTexts,
                        keyword = searchKeyword,
                        emptyNoun = "图文动态",
                        topAppBarScrollBehavior = scrollBehavior,
                        onRefresh = { requestRefresh(pane) },
                        onRetry = {
                            // 先清掉 loadedLogin，否则 LaunchedEffect 的守卫会跳过这次重试。
                            pane.invalidate()
                            reloadToken += 1
                        },
                    )
                }

                else -> OfficialVideosPage(
                    videoSort = videoSort,
                    timePane = timeVideosPane,
                    playPane = playVideosPane,
                    searchTimePane = searchPanes?.timeVideos,
                    searchPlayPane = searchPanes?.playVideos,
                    listStates = visibleListStates,
                    padding = padding,
                    keyword = searchKeyword,
                    topAppBarScrollBehavior = scrollBehavior,
                    onRefresh = requestRefresh,
                    onRetry = { pane ->
                        pane.invalidate()
                        reloadToken += 1
                    },
                )
            }
        }
    }
}

/**
 * 一份列表的完整内容：未登录引导 / 加载中 / 失败重试 / 已拿到（下拉刷新 + 列表 + 尾部分页加载行）。
 *
 * 图文动态与投稿视频两页共用；[pane] 由调用方按「普通列表 / 搜索结果」选好，
 * 切页签不影响另一页的加载与滚动状态。[keyword] 非空表示当前是服务端搜索结果，
 * 结果为空时用 [emptyNoun] 与关键词拼提示文案。
 */
@Composable
private fun OfficialPaneContent(
    pane: OfficialPane,
    listState: LazyListState,
    padding: PaddingValues,
    loadingLabel: String,
    refreshTexts: List<String>,
    keyword: String,
    emptyNoun: String,
    topAppBarScrollBehavior: ScrollBehavior,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    showLoadMore: Boolean = true,
) {
    // 未登录时接口不支持免登录获取（HTTP 412）：不请求列表，两个子页都只展示登录引导。
    if (!BiliAccount.isLoggedIn) {
        OfficialLoginRequired(padding = padding)
        return
    }
    // 顶栏到首张卡留 12dp：柔光玻璃的模糊带会越过顶栏底边约 10dp 再渐隐，贴得太近
    // 首张卡顶部会被模糊。这份留白同时交给下拉刷新（两处共用同一个值）：miuix 把
    // 指示器画在 contentPadding 的上缘，指示器正好落进这段留白里。
    val listTopPadding = padding.calculateTopPadding() + 12.dp
    val listBottomPadding = padding.calculateBottomPadding() + 24.dp
    when (val current = pane.state) {
        OfficialListUiState.Loading -> OfficialLoading(
            padding = padding,
            label = loadingLabel,
        )

        is OfficialListUiState.Failed -> OfficialFailed(
            padding = padding,
            message = current.message,
            onRetry = onRetry,
        )

        is OfficialListUiState.Ready -> AppPullToRefresh(
            isRefreshing = pane.refreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
            topAppBarScrollBehavior = topAppBarScrollBehavior,
            contentPadding = PaddingValues(top = listTopPadding, bottom = listBottomPadding),
            refreshTexts = refreshTexts,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // 宽屏（平板）把列表收窄居中；手机上两侧不会缩。
                val sideGutter = if (maxWidth > OfficialMaxWidth) (maxWidth - OfficialMaxWidth) / 2 else 0.dp
                // 刷新刷出与当前上屏不同的内容时，整列表先淡出再淡入：淡出完成前继续按旧内容
                // 渲染，淡入时直接就是带新内容的列表，新条目不会突兀地插到旧列表上方。
                // 过渡状态都按 [pane] 归位：搜索词变化或进入 / 退出搜索换到另一份 pane 时
                // 重新初始化，不会把上一份列表残留的淡出进度与旧条目带过来。
                val listAlpha = remember(pane) { Animatable(1f) }
                // 最近一次过渡前展示的条目：淡出期间仍按它渲染。
                var shownEntries by remember(pane) { mutableStateOf(current.entries) }
                // 已处理到哪一次刷新过渡：首次进入与重组时对齐当前值，不重播已完成的过渡。
                var handledSwap by remember(pane) { mutableIntStateOf(pane.swapSequence) }
                SideEffect {
                    // 没有进行中的过渡（含加载更多追加）时展示内容始终跟随最新状态，
                    // 下一次过渡才能从完整的旧列表开始淡出。
                    if (handledSwap == pane.swapSequence) shownEntries = current.entries
                }
                LaunchedEffect(pane, pane.swapSequence) {
                    if (handledSwap == pane.swapSequence) return@LaunchedEffect
                    val sequence = pane.swapSequence
                    listAlpha.animateTo(0f, tween(OfficialListSwapOutMillis))
                    // 淡出完成再换上最新列表，等这一帧按新条目重组落地。
                    val latest = pane.state as? OfficialListUiState.Ready ?: return@LaunchedEffect
                    shownEntries = latest.entries
                    handledSwap = sequence
                    withFrameNanos { }
                    // 新列已挂上新数据，此时才把滚动位置明确放回第 0 项：
                    // requestScrollToItem 会丢掉旧首项 key 的锚定。若在旧列表上先
                    // scrollToItem，LazyList 仍会按旧首项 key 锚定到它在新列表里的
                    // 下标，并把排在前面的新条目垫进顶部留白（表现为新内容压在顶栏
                    // 位置）。等一帧让这次重排应用完，再从顶部淡入新内容。
                    listState.requestScrollToItem(0)
                    withFrameNanos { }
                    listAlpha.animateTo(1f, tween(OfficialListSwapInMillis))
                }
                val swapping = handledSwap != pane.swapSequence
                val shownList = if (swapping) shownEntries else current.entries
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = listAlpha.value },
                ) {
                    // 过渡换数据时按序号重建整列，避免项级 animateItem 继续做位移让位动画。
                    key(handledSwap) {
                        OfficialEntryList(
                            pane = pane,
                            entries = shownList,
                            listState = listState,
                            keyword = keyword,
                            emptyNoun = emptyNoun,
                            sideGutter = sideGutter,
                            listTopPadding = listTopPadding,
                            listBottomPadding = listBottomPadding,
                            // 淡出期间不挂加载行：避免旧列在新数据已就绪时又触发翻页。
                            showLoadMore = showLoadMore && !swapping,
                        )
                    }
                }
            }
        }
    }
}

/** 列表本体：内容卡片 + 搜索空态 + 尾部加载行（[showLoadMore] 为 false 时不挂加载行；未登录引导在外层处理）。 */
@Composable
private fun OfficialEntryList(
    pane: OfficialPane,
    entries: List<OfficialEntry>,
    listState: LazyListState,
    keyword: String,
    emptyNoun: String,
    sideGutter: Dp,
    listTopPadding: Dp,
    listBottomPadding: Dp,
    showLoadMore: Boolean,
) {
    val scope = rememberCoroutineScope()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = sideGutter,
            end = sideGutter,
            top = listTopPadding,
            bottom = listBottomPadding,
        ),
    ) {
        items(items = entries, key = { it.key }) { entry ->
            OfficialEntryCard(
                entry = entry,
                // 加载更多追加条目时新卡顺势入场；整份替换由外层淡出淡入负责。
                modifier = Modifier.animateItem(),
            )
        }
        if (entries.isEmpty() && keyword.isNotEmpty()) {
            item(key = "empty") {
                OfficialSearchEmpty(keyword = keyword, noun = emptyNoun)
            }
        }
        val hasMore = (pane.state as? OfficialListUiState.Ready)?.hasMore == true
        // 搜索空结果且已没有更多时不再挂尾部行：空态文案已经说明了结果。
        if (showLoadMore && !(entries.isEmpty() && keyword.isNotEmpty() && !hasMore)) {
            item(key = "loadMore") {
                LoadMoreFooter(
                    hasMore = hasMore,
                    // 搜索结果与普通列表一样滑到底自动翻页；连续空页到上限改为手动按钮。
                    autoLoad = pane.consecutiveEmpty < MaxAutoEmptyRounds,
                    loading = pane.loadingMore,
                    error = pane.loadMoreError,
                    loadKey = pane.loadMoreRound,
                    onLoadMore = { scope.launch { pane.loadNext() } },
                )
            }
        }
    }
}

/** 服务端搜索没有命中任何内容时的占位。 */
@Composable
private fun OfficialSearchEmpty(keyword: String, noun: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "没有包含「$keyword」的$noun",
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * TabRow 下方的搜索框：输入框 + 展开时从右侧滑出的取消动作，与兑换清单、防御卡合集同款。
 *
 * `expanded` 只决定取消按钮出不出现，不喂给 [InputField]：它拿到 true 会主动 requestFocus，
 * 页面从上层返回时会自己把键盘弹出来。
 */
@Composable
private fun OfficialSearchField(
    query: String,
    expanded: Boolean,
    label: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = SearchBarDefaults.InsideMargin.width,
                    vertical = SearchFieldVerticalPadding,
                ),
        ) {
            InputField(
                query = query,
                onQueryChange = onQueryChange,
                // 键盘搜索键触发提交：由外层把当前输入作为关键词发空间搜索并收起键盘。
                onSearch = { onSearch() },
                expanded = false,
                // 点击输入框获得焦点时由 InputField 回调 true，取消按钮随之滑出。
                onExpandedChange = onExpandedChange,
                label = label,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
            exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
        ) {
            AppSearchCancelAction(
                onCancel = onCancel,
                modifier = Modifier.padding(end = 16.dp),
            )
        }
    }
}

/**
 * 投稿视频页：在「按时间（最新在前）」与「按播放量」两份排序结果之间淡入淡出。
 *
 * 两份结果各自持有分页状态与滚动位置（[listStates] 的 1 / 2 号槽位），
 * 过渡期间旧排序淡出、旧列不挂加载行，避免两个列表同时触发翻页。
 * 搜索中 [searchTimePane] / [searchPlayPane] 不为空，两份排序改渲染各自的搜索结果。
 */
@Composable
private fun OfficialVideosPage(
    videoSort: Int,
    timePane: OfficialPane,
    playPane: OfficialPane,
    searchTimePane: OfficialPane?,
    searchPlayPane: OfficialPane?,
    listStates: List<LazyListState>,
    padding: PaddingValues,
    keyword: String,
    topAppBarScrollBehavior: ScrollBehavior,
    onRefresh: (OfficialPane) -> Unit,
    onRetry: (OfficialPane) -> Unit,
) {
    FilterCrossfade(
        targetState = videoSort,
        modifier = Modifier.fillMaxSize(),
        label = "officialVideoSort",
    ) { key ->
        val sort = key.coerceIn(VideoSortOptions.indices)
        val pane = if (sort == 0) searchTimePane ?: timePane else searchPlayPane ?: playPane
        OfficialPaneContent(
            pane = pane,
            listState = listStates[1 + sort],
            padding = padding,
            loadingLabel = if (keyword.isEmpty()) "视频加载中" else "正在搜索视频",
            refreshTexts = OfficialVideoRefreshTexts,
            keyword = keyword,
            emptyNoun = "投稿视频",
            topAppBarScrollBehavior = topAppBarScrollBehavior,
            onRefresh = { onRefresh(pane) },
            onRetry = { onRetry(pane) },
            // 旧排序淡出期间不再挂加载行，避免两个列表同时触发翻页。
            showLoadMore = key == videoSort,
        )
    }
}

@Composable
private fun OfficialLoading(
    padding: PaddingValues,
    label: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        InfiniteProgressIndicator()
        Text(
            text = label,
            modifier = Modifier.padding(top = 12.dp),
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/**
 * 未登录时的页面主体：一张引导登录的提示卡（登录过期时换成 WarningCard）。
 * 不渲染列表也不发请求——官方动态与投稿视频接口已不支持免登录获取。
 */
@Composable
private fun OfficialLoginRequired(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding())
            .padding(horizontal = 12.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        // 登录过期用 WarningCard 提醒重新登录，从未登录则用 TipsCard 引导登录。
        if (BiliAccount.sessionExpired) {
            WarningCard(
                text = OfficialLoginExpiredTip,
                outerPadding = PaddingValues(0.dp),
            )
        } else {
            TipsCard(
                tips = OfficialLoginTips,
                outerPadding = PaddingValues(0.dp),
            )
        }
    }
}

/** 列表加载失败：提示失败原因，给一个「重新加载」按钮。 */
@Composable
private fun OfficialFailed(
    padding: PaddingValues,
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding())
            .padding(horizontal = 12.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        TipsCard(tips = message, outerPadding = PaddingValues(0.dp))
        TextButton(
            text = "重新加载",
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = ButtonDefaults.textButtonColorsPrimary(),
        )
    }
}

/** 一条官方内容的卡片：图文动态与投稿视频共用同一套带封面的版式，按类型分发数据。 */
@Composable
private fun OfficialEntryCard(
    entry: OfficialEntry,
    modifier: Modifier = Modifier,
) {
    when (entry) {
        is OfficialOpus -> OfficialOpusCard(entry = entry, modifier = modifier)
        is OfficialVideo -> OfficialVideoCard(entry = entry, modifier = modifier)
    }
}

/**
 * 图文动态卡：参考 PiliPlus 的样式，文字在上、封面在下。
 *
 * 标题与正文合成一段，最多 5 行、超出省略；有的动态没有标题（或没有正文）就只显示有的那段。
 * 封面可没有（纯文字动态），没有时不留占位图。
 */
@Composable
private fun OfficialOpusCard(
    entry: OfficialOpus,
    modifier: Modifier = Modifier,
) {
    val navigator = LocalNavigator.current
    val targetRoute = Route.BilibiliOpus(
        opusId = entry.opusId,
        title = entry.title.ifBlank { "图文动态" },
    )
    val cardText = rememberCardText(entry.title, entry.summary)
    val date = entryDate(entry)
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
            .navExpansionSource(targetRoute),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navigator.push(targetRoute) }
                .padding(16.dp),
        ) {
            if (cardText != null) {
                Text(
                    text = cardText,
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    color = MiuixTheme.colorScheme.onBackground,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (entry.coverUrl.isNotEmpty()) {
                if (cardText != null) Spacer(Modifier.height(10.dp))
                OfficialCover(
                    url = entry.coverUrl,
                    badge = "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(OpusCoverAspectRatio),
                    cornerRadius = 12.dp,
                )
            }
            if (date.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = date,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

/** 卡片文字段：标题加粗、摘要常规，合成一段一起折行；两者都为空时返回 null。 */
@Composable
private fun rememberCardText(title: String, summary: String): AnnotatedString? {
    val cleanTitle = title.trim()
    val cleanSummary = summary.trim()
    if (cleanTitle.isEmpty() && cleanSummary.isEmpty()) return null
    val titleSize = MiuixTheme.textStyles.headline1.fontSize
    val bodySize = MiuixTheme.textStyles.body1.fontSize
    return remember(cleanTitle, cleanSummary, titleSize, bodySize) {
        buildAnnotatedString {
            if (cleanTitle.isNotEmpty()) {
                withStyle(SpanStyle(fontSize = titleSize, fontWeight = FontWeight.Bold)) {
                    append(cleanTitle)
                }
            }
            if (cleanSummary.isNotEmpty()) {
                if (cleanTitle.isNotEmpty()) append("\n")
                withStyle(SpanStyle(fontSize = bodySize)) {
                    append(cleanSummary)
                }
            }
        }
    }
}

/**
 * 投稿视频卡：与图文动态卡同一版式——标题与简介在上，16:9 封面在下（右下角叠时长），
 * 底部一行日期与播放量。
 *
 * 简介为空时只显示标题；封面缺失时不留占位图。桌面端不做内嵌播放，点击直接用浏览器
 * 打开 B 站视频页，也不挂转场源。
 */
@Composable
private fun OfficialVideoCard(
    entry: OfficialVideo,
    modifier: Modifier = Modifier,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val navigator = LocalNavigator.current
    val targetRoute: Route = Route.BilibiliVideo(
        bvid = entry.bvid,
        title = entry.title.ifBlank { "视频" },
    )
    // 桌面端不做内嵌播放：点击直接用浏览器打开 B 站视频页，也不挂转场源。
    val desktopBrowserUrl: String? = if (isDesktopPlatform) "$VideoWebBaseUrl/${entry.bvid}" else null
    val cardText = rememberCardText(entry.title, entry.summary)
    val meta = listOf(
        entryDate(entry),
        entry.views.takeIf { it > 0 }?.let { "${formatOfficialCount(it)}播放" }.orEmpty(),
    ).filter { it.isNotBlank() }.joinToString(" · ")
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
            .then(if (desktopBrowserUrl != null) Modifier else Modifier.navExpansionSource(targetRoute)),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (desktopBrowserUrl != null) {
                        openUrl(env, toaster, desktopBrowserUrl)
                    } else {
                        navigator.push(targetRoute)
                    }
                }
                .padding(16.dp),
        ) {
            if (cardText != null) {
                Text(
                    text = cardText,
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    color = MiuixTheme.colorScheme.onBackground,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (entry.coverUrl.isNotEmpty()) {
                if (cardText != null) Spacer(Modifier.height(10.dp))
                OfficialCover(
                    url = entry.coverUrl,
                    badge = entry.badge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(OpusCoverAspectRatio),
                    cornerRadius = 12.dp,
                )
            }
            if (meta.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = meta,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

/**
 * 封面缩略图：裁进圆角块，图片到位前显示占位图标；视频在右下角叠时长角标。
 * 尺寸与圆角由调用方通过 [modifier] / [cornerRadius] 决定（两张卡都按 16:9 铺满卡片宽度）。
 * 封面复用 [AnnouncementCovers] 的磁盘缓存与内存 LRU，不重复下载。
 */
@Composable
private fun OfficialCover(
    url: String,
    badge: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CoverCornerRadius,
) {
    val env = LocalAppEnv.current
    var bitmap by remember(url) { mutableStateOf(AnnouncementCovers.cached(url)) }
    LaunchedEffect(url) {
        if (bitmap == null && url.isNotEmpty()) bitmap = AnnouncementCovers.load(env, url)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MiuixTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val image: ImageBitmap? = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                imageVector = AppIcons.Image,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
        if (badge.isNotEmpty()) {
            Text(
                text = badge,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                color = Color.White,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}

/**
 * 列表尾部的分页加载行：只有还有下一页时才显示。
 *
 * 自动模式下滑到这里就会触发加载；连续空页到上限、或者上一次失败时，改为按钮让用户手动点。
 */
@Composable
private fun LoadMoreFooter(
    hasMore: Boolean,
    autoLoad: Boolean,
    loading: Boolean,
    error: String?,
    loadKey: Any,
    onLoadMore: () -> Unit,
) {
    if (!hasMore) {
        if (error != null) return
        Text(
            text = "没有更多了",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            textAlign = TextAlign.Center,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
        return
    }
    LaunchedEffect(loadKey, autoLoad) {
        if (autoLoad && error == null && !loading) onLoadMore()
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            error != null -> TextButton(
                text = "加载失败，点击重试",
                onClick = onLoadMore,
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )

            loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                InfiniteProgressIndicator(size = 16.dp)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "加载中…",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }

            !autoLoad -> TextButton(
                text = "加载更多",
                onClick = onLoadMore,
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )

            else -> Spacer(Modifier.size(24.dp))
        }
    }
}

/** 卡片上的日期行：没时间时留空。 */
private fun entryDate(entry: OfficialEntry): String {
    if (entry.publishedAt <= 0L) return ""
    return EntryDateFormat.format(Date(entry.publishedAt * 1000L))
}
