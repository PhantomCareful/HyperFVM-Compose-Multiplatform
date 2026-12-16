package com.careful.hyperfvm.compose.screen.announcement

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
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
import com.careful.hyperfvm.compose.ui.AppPullToRefresh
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
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ContactsCircle
import top.yukonga.miuix.kmp.icon.extended.Sort
import top.yukonga.miuix.kmp.icon.extended.Image as ImageIcon
import top.yukonga.miuix.kmp.icon.glass.ContactsCircle as GlassContactsCircle
import top.yukonga.miuix.kmp.icon.glass.Sort as GlassSort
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
 * 图文动态与两种排序的投稿视频各持一份，切换时互不影响；`loadedLogin` 记住这份数据
 * 是在什么登录态下拿到的，登录 / 退出后重新进入需要刷新。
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
 * 官方动态页：直接抓取官方账号「美食大战老鼠官方」的图文动态与投稿视频。
 *
 * 顶栏下方用 TabRow 分「图文动态 / 投稿视频」两页签，页面间也可以左右滑动
 * （[HorizontalPager]）：图文点开进 Opus 阅读页（复用公告正文解析），视频在 Android 进
 * App 内播放页、在桌面端交给浏览器打开。两个页签固定先显示最新内容，各自先上屏本地
 * 缓存再静默刷新，滑到底部自动翻下一页；不做年份筛选。投稿视频可由顶栏菜单在
 * 「按时间（最新在前）」与「按播放量」之间切换，图文动态固定按最新在前。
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
    val scrollBehavior = MiuixScrollBehavior()

    val pagerState = rememberPagerState(pageCount = { OfficialTabs.size })
    // 投稿视频排序：0 按时间（最新在前），1 按播放量。
    var videoSort by rememberSaveable { mutableIntStateOf(0) }
    val videoOrder = if (videoSort == 0) OfficialVideoOrder.PublishTime else OfficialVideoOrder.PlayCount
    // 三份独立滚动位置：0 图文动态，1 视频按时间，2 视频按播放量。
    // 走 saveable，切页签、切排序再压详情页返回也能回到原处。
    val listStates = rememberLazyListStates(3)
    // 顶栏折叠按当前页列表的真实位置现算：横向滑动过程中 currentPage 一变就切到那一页的列表。
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = {
            val state = if (pagerState.currentPage == 0) {
                listStates[0]
            } else {
                listStates[1 + videoSort.coerceIn(VideoSortOptions.indices)]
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

    // 点击 Tab 立即切到目标页（弹簧动画还没开始 currentPage 仍是旧值），
    // 加载、顶栏菜单、桌面刷新都按目标页算。
    val activePage = pagerState.targetPage.coerceIn(OfficialTabs.indices)
    val activePane = if (activePage == 0) dynamicsPane else videosPane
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

    LaunchedEffect(reloadToken, BiliAccount.isLoggedIn, activePage, videoOrder) {
        val pane = if (activePage == 0) dynamicsPane else videosPane
        val userRefresh = reloadToken > 0 && refreshingPane === pane
        if (userRefresh) refreshingPane = null
        // 未登录时接口固定返回 HTTP 412，不再发请求：两个子页都只展示登录引导。
        // 三份列表的登录态标记都清掉，重新登录后一定会重新拉取。
        if (!BiliAccount.isLoggedIn) {
            dynamicsPane.invalidate()
            timeVideosPane.invalidate()
            playVideosPane.invalidate()
            return@LaunchedEffect
        }
        // 已按同一个登录态加载过的列表不重复拉（切回已加载的页签直接展示）。
        if (!userRefresh && pane.loadedLogin == BiliAccount.isLoggedIn) return@LaunchedEffect
        pane.load(userRefresh) { toaster.show(it) }
    }

    // 页签与视频排序的完整参数：任何一项变化都把顶栏展开（新页从顶部开始看），
    // 首次组合跳过，从详情页返回时保留恢复出来的滚动位置。
    val viewKey: Pair<Int, Int> = activePage to (if (activePage == 1) videoSort else 0)
    val lastViewKey = remember { mutableStateOf(viewKey) }
    LaunchedEffect(viewKey) {
        if (lastViewKey.value == viewKey) return@LaunchedEffect
        lastViewKey.value = viewKey
        topBarSync.syncExpanded()
    }

    // 切换排序：列表换一份结果，滚动位置从头开始（与全站筛选 / 排序切换的语义一致）。
    val selectVideoSort: (Int) -> Unit = { sort ->
        val next = sort.coerceIn(VideoSortOptions.indices)
        if (videoSort != next) {
            videoSort = next
            scope.launch { listStates[1 + next].scrollToItem(0) }
        }
    }
    // 投稿视频排序菜单：按时间（最新在前）或按播放量互斥。
    val sortMenuEntries = remember(videoSort) {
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
                    base = MiuixIcons.ContactsCircle,
                    glass = MiuixIcons.Glass.GlassContactsCircle,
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
                        base = MiuixIcons.Sort,
                        glass = MiuixIcons.Glass.GlassSort,
                        contentDescription = "投稿视频排序",
                    )
                }
            }
        },
        bottomContent = {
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
                0 -> OfficialPaneContent(
                    pane = dynamicsPane,
                    listState = listStates[0],
                    padding = padding,
                    loadingLabel = "动态加载中",
                    refreshTexts = OfficialDynamicRefreshTexts,
                    topAppBarScrollBehavior = scrollBehavior,
                    onRefresh = { requestRefresh(dynamicsPane) },
                    onRetry = {
                        // 先清掉 loadedLogin，否则 LaunchedEffect 的守卫会跳过这次重试。
                        dynamicsPane.invalidate()
                        reloadToken += 1
                    },
                )

                else -> OfficialVideosPage(
                    videoSort = videoSort,
                    timePane = timeVideosPane,
                    playPane = playVideosPane,
                    listStates = listStates,
                    padding = padding,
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
 * 图文动态与投稿视频两页共用；每页只渲染自己那份 [OfficialPane]，
 * 切页签不影响另一页的加载与滚动状态。
 */
@Composable
private fun OfficialPaneContent(
    pane: OfficialPane,
    listState: LazyListState,
    padding: PaddingValues,
    loadingLabel: String,
    refreshTexts: List<String>,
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
    // 顶栏到首张卡只留一小段：下拉刷新指示器展开时自带高度，再垫一层会显得空。
    val listTopPadding = padding.calculateTopPadding() + 4.dp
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
                OfficialEntryList(
                    pane = pane,
                    entries = current.entries,
                    listState = listState,
                    sideGutter = sideGutter,
                    listTopPadding = listTopPadding,
                    listBottomPadding = listBottomPadding,
                    showLoadMore = showLoadMore,
                )
            }
        }
    }
}

/** 列表本体：内容卡片 + 尾部加载行（[showLoadMore] 为 false 时不挂加载行；未登录引导在外层处理）。 */
@Composable
private fun OfficialEntryList(
    pane: OfficialPane,
    entries: List<OfficialEntry>,
    listState: LazyListState,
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
                // 加载更多追加条目时新卡顺势入场；整份替换由外层 FilterCrossfade 负责。
                modifier = Modifier.animateItem(),
            )
        }
        if (showLoadMore) {
            item(key = "loadMore") {
                LoadMoreFooter(
                    hasMore = (pane.state as? OfficialListUiState.Ready)?.hasMore == true,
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

/**
 * 投稿视频页：在「按时间（最新在前）」与「按播放量」两份排序结果之间淡入淡出。
 *
 * 两份结果各自持有分页状态与滚动位置（[listStates] 的 1 / 2 号槽位），
 * 过渡期间旧排序淡出、旧列不挂加载行，避免两个列表同时触发翻页。
 */
@Composable
private fun OfficialVideosPage(
    videoSort: Int,
    timePane: OfficialPane,
    playPane: OfficialPane,
    listStates: List<LazyListState>,
    padding: PaddingValues,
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
        val pane = if (sort == 0) timePane else playPane
        OfficialPaneContent(
            pane = pane,
            listState = listStates[1 + sort],
            padding = padding,
            loadingLabel = "视频加载中",
            refreshTexts = OfficialVideoRefreshTexts,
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
                imageVector = MiuixIcons.ImageIcon,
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
