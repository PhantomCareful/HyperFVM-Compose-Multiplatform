package com.careful.hyperfvm.compose.screen.announcement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.bilibili.BiliSessionExpiredTip
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.component.video.PlatformVideoPlayer
import com.careful.hyperfvm.compose.data.announcement.DefaultPlayQuality
import com.careful.hyperfvm.compose.data.announcement.OfficialPlayInfo
import com.careful.hyperfvm.compose.data.announcement.OfficialRepository
import com.careful.hyperfvm.compose.data.announcement.OfficialVideoDetail
import com.careful.hyperfvm.compose.data.announcement.VideoWebBaseUrl
import com.careful.hyperfvm.compose.data.announcement.formatOfficialCount
import com.careful.hyperfvm.compose.data.announcement.qualityLabel
import com.careful.hyperfvm.compose.data.bilibili.BiliAccount
import com.careful.hyperfvm.compose.data.bilibili.BiliLoginApi
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import com.careful.hyperfvm.compose.ui.isTabletLandscape
import kotlinx.coroutines.CancellationException
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ContactsCircle
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** 视频详情页的三种状态：加载中、已拿到、失败（可重试或去浏览器看）。 */
private sealed interface VideoDetailUiState {
    data object Loading : VideoDetailUiState
    data class Ready(val detail: OfficialVideoDetail) : VideoDetailUiState
    data class Failed(val message: String) : VideoDetailUiState
}

/** 播放地址的状态：取地址中、可播、失败。 */
private sealed interface VideoPlayUiState {
    data object Loading : VideoPlayUiState
    data class Ready(val info: OfficialPlayInfo) : VideoPlayUiState
    data class Failed(val message: String) : VideoPlayUiState
}

/** 未登录时的提示：说明画质限制与风控，引导去登录。 */
private const val VideoTips =
    "当前为免登录获取视频播放地址，未登录时最高只能看 720P，频繁请求也可能触发风控。如需更高画质，您可以点击右上角的按钮登录您的哔哩哔哩账号。"

private val VideoDateTimeFormat = SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.CHINA).apply {
    timeZone = TimeZone.getTimeZone("Asia/Shanghai")
}

/** 播放区固定按 16:9 显示。 */
private const val PlayerAspectRatio = 16f / 9f

/**
 * 投稿视频播放页：Android 端用 Media3 在 App 内直接播放，桌面端兜底交给浏览器。
 *
 * 顶栏固定用无高级材质的轻透磨砂（与美食数据站同一套写法：标题留空、返回与账号 / 浏览器按钮
 * 都在顶栏上）。窄屏时 16:9 播放区紧贴顶栏下缘固定不动，下方提示卡、视频信息与选集自己滚动，
 * 不会再带着播放区一起动；宽屏（[isTabletLandscape]，平板横屏 / 桌面宽窗）改为双列：左列
 * 16:9 播放区在左半屏内垂直居中，右列放提示卡、视频信息与选集并独立滚动。进入后先拉视频详情
 * （标题、UP 主、统计、分 P），再按当前分 P 与画质请求播放地址；播放地址拿到后交给
 * [PlatformVideoPlayer]，Android 端在其上提供全屏与媒体通知。取地址失败（风控、充电专属、
 * 分段视频）时播放区也给出重试与跳转浏览器两个出口。
 */
@Composable
fun BilibiliVideoScreen(
    bvid: String,
    onBack: () -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val navigator = LocalNavigator.current
    val videoPageUrl = remember(bvid) { "$VideoWebBaseUrl/$bvid" }

    var reloadToken by remember { mutableIntStateOf(0) }
    var state by remember(bvid) { mutableStateOf<VideoDetailUiState>(VideoDetailUiState.Loading) }
    var selectedCid by remember(bvid) { mutableStateOf<Long?>(null) }
    var selectedQuality by remember(bvid) { mutableStateOf<Int?>(null) }
    var playState by remember(bvid) { mutableStateOf<VideoPlayUiState>(VideoPlayUiState.Loading) }
    var playReloadToken by remember { mutableIntStateOf(0) }

    // 登录态随时可能在别处失效：进页面静默校验一次，失效就回退到免登录并在顶部亮 WarningCard。
    LaunchedEffect(Unit) {
        if (BiliAccount.isLoggedIn &&
            BiliLoginApi.checkSession() == BiliLoginApi.SessionState.Expired
        ) {
            BiliAccount.markExpired()
        }
    }

    LaunchedEffect(reloadToken, bvid, BiliAccount.isLoggedIn) {
        val refresh = reloadToken > 0
        if (state !is VideoDetailUiState.Ready) state = VideoDetailUiState.Loading
        try {
            val detail = OfficialRepository.loadVideoDetail(env, bvid, refresh = refresh)
            state = VideoDetailUiState.Ready(detail)
            // 登录态变化 / 刷新后旧的分 P 可能不在列表里了，回退到默认第一 P。
            selectedCid = selectedCid?.takeIf { cid -> detail.pages.any { it.cid == cid } } ?: detail.cid
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (state is VideoDetailUiState.Ready) {
                toaster.show(e.message ?: "刷新失败")
            } else {
                state = VideoDetailUiState.Failed(e.message ?: "视频详情加载失败。")
            }
        }
    }

    val detail = (state as? VideoDetailUiState.Ready)?.detail

    // 详情就绪 / 切 P / 切画质 / 点重试 / 登录态变化时重新取播放地址。
    LaunchedEffect(detail?.bvid, selectedCid, selectedQuality, playReloadToken, BiliAccount.isLoggedIn) {
        val currentDetail = detail ?: return@LaunchedEffect
        val cid = selectedCid ?: return@LaunchedEffect
        playState = VideoPlayUiState.Loading
        try {
            val info = OfficialRepository.loadPlayInfo(
                bvid = currentDetail.bvid,
                cid = cid,
                qn = selectedQuality ?: DefaultPlayQuality,
            )
            playState = VideoPlayUiState.Ready(info)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            playState = VideoPlayUiState.Failed(e.message ?: "播放地址获取失败。")
        }
    }

    ScreenScaffold(
        title = "",
        // 二级页没有外层 Pager 的底栏，底部安全区交给内容里的列表自己避让。
        outerPadding = PaddingValues(0.dp),
        // 与美食数据站一致：固定小标题 + 轻透磨砂（不随主题换成玻璃顶栏），
        // 关闭模糊取样层——视频播放器是原生视图，每帧录进离屏图层既耗性能又可能闪烁。
        compactTitle = true,
        forceFrostedTopBar = true,
        disableBlurBackdrop = true,
        onBack = onBack,
        actions = {
            IconButton(
                onClick = { navigator.push(Route.BiliLogin) },
                modifier = Modifier.navExpansionSource(Route.BiliLogin, cornerRadius = 18.dp),
            ) {
                Icon(
                    imageVector = MiuixIcons.ContactsCircle,
                    contentDescription = if (BiliAccount.isLoggedIn) {
                        "已登录哔哩哔哩账号"
                    } else {
                        "登录哔哩哔哩账号"
                    },
                )
            }
            IconButton(onClick = { openUrl(env, toaster, videoPageUrl) }) {
                Icon(
                    imageVector = MiuixIcons.Link,
                    contentDescription = "在浏览器中打开",
                )
            }
        },
    ) { padding ->
        // 只让出顶栏（含状态栏）：顶部紧贴顶栏下缘，导航栏安全区由下方详情列表自己避让。
        val topInset = padding.calculateTopPadding()
        val onReloadPlay = { playReloadToken += 1 }
        val onRetry = { reloadToken += 1 }
        val onOpenWeb = { openUrl(env, toaster, videoPageUrl) }
        val onSelectQuality = { qn: Int -> selectedQuality = qn }
        val onSelectPart = { cid: Long -> selectedCid = cid }

        if (isTabletLandscape()) {
            // 宽屏（平板横屏 / 桌面宽窗）：左视频、右简介双列，各占一半宽度。
            // 16:9 播放区只在左列内按比例铺开并垂直居中，不再按整屏宽度撑满一屏；
            // 右侧提示卡、视频信息与选集放进自己的滚动列表，与播放区互不影响。
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topInset),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    VideoPlayerArea(
                        modifier = Modifier.aspectRatio(PlayerAspectRatio),
                        state = state,
                        playState = playState,
                        onReloadPlay = onReloadPlay,
                        onOpenWeb = onOpenWeb,
                    )
                }
                VideoDetailBody(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    state = state,
                    playState = playState,
                    selectedCid = selectedCid,
                    selectedQuality = selectedQuality,
                    onRetry = onRetry,
                    onOpenWeb = onOpenWeb,
                    onSelectQuality = onSelectQuality,
                    onSelectPart = onSelectPart,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topInset),
            ) {
                // 16:9 播放区固定在顶栏正下方，不随下方简介滚动。
                VideoPlayerArea(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(PlayerAspectRatio),
                    state = state,
                    playState = playState,
                    onReloadPlay = onReloadPlay,
                    onOpenWeb = onOpenWeb,
                )
                VideoDetailBody(
                    modifier = Modifier.weight(1f),
                    state = state,
                    playState = playState,
                    selectedCid = selectedCid,
                    selectedQuality = selectedQuality,
                    onRetry = onRetry,
                    onOpenWeb = onOpenWeb,
                    onSelectQuality = onSelectQuality,
                    onSelectPart = onSelectPart,
                )
            }
        }
    }
}

/** 播放区下方的详情区：加载中留白、失败给重试与浏览器入口、就绪后展示可滚动的简介与选集。 */
@Composable
private fun VideoDetailBody(
    modifier: Modifier = Modifier,
    state: VideoDetailUiState,
    playState: VideoPlayUiState,
    selectedCid: Long?,
    selectedQuality: Int?,
    onRetry: () -> Unit,
    onOpenWeb: () -> Unit,
    onSelectQuality: (Int) -> Unit,
    onSelectPart: (Long) -> Unit,
) {
    when (state) {
        VideoDetailUiState.Loading -> Spacer(modifier)

        is VideoDetailUiState.Failed -> VideoFailed(
            message = state.message,
            onRetry = onRetry,
            onOpenWeb = onOpenWeb,
            modifier = modifier,
        )

        is VideoDetailUiState.Ready -> VideoContent(
            modifier = modifier,
            detail = state.detail,
            playState = playState,
            selectedCid = selectedCid ?: state.detail.cid,
            selectedQuality = selectedQuality,
            onSelectQuality = onSelectQuality,
            onSelectPart = onSelectPart,
        )
    }
}

@Composable
private fun VideoFailed(
    message: String,
    onRetry: () -> Unit,
    onOpenWeb: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        TipsCard(tips = message, outerPadding = PaddingValues(0.dp))
        TextButton(
            text = "重新加载",
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = ButtonDefaults.textButtonColorsPrimary(),
        )
        TextButton(
            text = "在哔哩哔哩中打开",
            onClick = onOpenWeb,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        )
    }
}

@Composable
private fun VideoContent(
    modifier: Modifier = Modifier,
    detail: OfficialVideoDetail,
    playState: VideoPlayUiState,
    selectedCid: Long,
    selectedQuality: Int?,
    onSelectQuality: (Int) -> Unit,
    onSelectPart: (Long) -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = navigationBarBottom + 24.dp),
    ) {
        // 提示卡不参与内容滚动逻辑：登录正常时不占地方；过期换 WarningCard。
        if (BiliAccount.sessionExpired) {
            item(key = "loginExpired") {
                WarningCard(text = BiliSessionExpiredTip, modifier = Modifier.padding(top = 12.dp))
            }
        } else if (!BiliAccount.isLoggedIn) {
            item(key = "tips") {
                TipsCard(tips = VideoTips, modifier = Modifier.padding(top = 12.dp))
            }
        }
        item(key = "info") {
            VideoInfoCard(
                detail = detail,
                playState = playState,
                selectedQuality = selectedQuality,
                onSelectQuality = onSelectQuality,
            )
        }
        if (detail.pages.size > 1) {
            item(key = "parts") {
                VideoPartsCard(
                    detail = detail,
                    selectedCid = selectedCid,
                    onSelectPart = onSelectPart,
                )
            }
        }
    }
}

/** 黑底播放区：按传入的尺寸承载播放器或状态提示，手机整页与宽屏左列共用。 */
@Composable
private fun VideoPlayerArea(
    modifier: Modifier = Modifier,
    state: VideoDetailUiState,
    playState: VideoPlayUiState,
    onReloadPlay: () -> Unit,
    onOpenWeb: () -> Unit,
) {
    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        VideoPlayerBox(
            state = state,
            playState = playState,
            onReloadPlay = onReloadPlay,
            onOpenWeb = onOpenWeb,
        )
    }
}

/** 播放区内容：详情加载 / 取地址中 / 播放中 / 失败给重试与浏览器入口。 */
@Composable
private fun VideoPlayerBox(
    state: VideoDetailUiState,
    playState: VideoPlayUiState,
    onReloadPlay: () -> Unit,
    onOpenWeb: () -> Unit,
) {
    when (state) {
        VideoDetailUiState.Loading -> VideoPlayerStatus(label = "视频加载中", loading = true)
        is VideoDetailUiState.Failed -> VideoPlayerStatus(label = "视频加载失败")
        is VideoDetailUiState.Ready -> when (val current = playState) {
            VideoPlayUiState.Loading -> VideoPlayerStatus(label = "正在获取播放地址…", loading = true)

            is VideoPlayUiState.Ready -> PlatformVideoPlayer(
                url = current.info.url,
                modifier = Modifier.fillMaxSize(),
                audioUrl = current.info.audioUrl,
                title = state.detail.title,
                artist = state.detail.ownerName,
                artworkUrl = state.detail.coverUrl,
            )

            is VideoPlayUiState.Failed -> Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = current.message,
                    color = Color.White,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    textAlign = TextAlign.Center,
                )
                Row(modifier = Modifier.padding(top = 8.dp)) {
                    TextButton(
                        text = "重试",
                        onClick = onReloadPlay,
                    )
                    TextButton(
                        text = "在哔哩哔哩中打开",
                        onClick = onOpenWeb,
                    )
                }
            }
        }
    }
}

/** 播放区里的状态提示：黑底白字，等待类状态带转圈。 */
@Composable
private fun VideoPlayerStatus(
    label: String,
    loading: Boolean = false,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (loading) {
            InfiniteProgressIndicator(color = Color.White)
        }
        Text(
            text = label,
            modifier = if (loading) Modifier.padding(top = 10.dp) else Modifier,
            color = Color.White,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/** 视频信息：标题、UP 主与发布时间、统计、简介与画质选择。 */
@Composable
private fun VideoInfoCard(
    detail: OfficialVideoDetail,
    playState: VideoPlayUiState,
    selectedQuality: Int?,
    onSelectQuality: (Int) -> Unit,
) {
    val readyPlay = (playState as? VideoPlayUiState.Ready)?.info
    // 只有拿到播放地址后才知道当前可选的画质档位。
    val qualities = remember(readyPlay) {
        readyPlay?.let { info ->
            info.acceptQualities.ifEmpty { listOf(info.quality) }.distinct()
        }.orEmpty()
    }
    val currentQuality = readyPlay?.let { info ->
        info.quality.takeIf { it > 0 } ?: selectedQuality ?: qualities.firstOrNull()
    }
    // 窄屏时播放区铺满整行，下面的简介不再用 Card 包裹，直接用全宽文字排版；
    // 文字块各自保留 16dp 左右边距。宽屏双列时整块放进右列，画质胶囊组按列宽单独贴边（见 QualityRow）。
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 12.dp),
    ) {
        Text(
            text = detail.title,
            modifier = Modifier.padding(horizontal = 16.dp),
            fontSize = MiuixTheme.textStyles.title2.fontSize,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onBackground,
        )
        val meta = listOf(
            detail.ownerName,
            formatVideoDateTime(detail.publishedAt),
        ).filter { it.isNotBlank() }
        if (meta.isNotEmpty()) {
            Text(
                text = meta.joinToString(" · "),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
        val stats = listOfNotNull(
            detail.views.takeIf { it > 0 }?.let { "播放 ${formatOfficialCount(it)}" },
            detail.danmaku.takeIf { it > 0 }?.let { "弹幕 ${formatOfficialCount(it)}" },
            detail.likes.takeIf { it > 0 }?.let { "点赞 ${formatOfficialCount(it)}" },
        )
        if (stats.isNotEmpty()) {
            Text(
                text = stats.joinToString("  "),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
        if (detail.description.isNotBlank()) {
            Text(
                text = detail.description,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp),
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                color = MiuixTheme.colorScheme.onBackground,
            )
        }
        if (qualities.isNotEmpty()) {
            Text(
                text = "画质",
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 6.dp),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
            QualityRow(
                qualities = qualities,
                currentQuality = currentQuality,
                onSelectQuality = onSelectQuality,
            )
        }
    }
}

/** 画质档位：横向可滚的胶囊按钮组，选中态用主题色填充；整组铺满屏幕宽度，首尾留白跟着内容滚。 */
@Composable
private fun QualityRow(
    qualities: List<Int>,
    currentQuality: Int?,
    onSelectQuality: (Int) -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // 与增幅卡候选组一致：滚动容器铺到屏幕两侧，16dp 留白写在滚动内侧，
            // 滑到两端时首尾按钮正好与上面的文字对齐，滑动中按钮可以贴到屏幕边缘。
            .desktopHorizontalScroll(scrollState)
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        qualities.forEach { qn ->
            val selected = qn == currentQuality
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.secondaryContainer,
                    )
                    .clickable { onSelectQuality(qn) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = qualityLabel(qn),
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

/** 多 P 视频的选集卡：P 号 + 标题 + 时长，选中态高亮。 */
@Composable
private fun VideoPartsCard(
    detail: OfficialVideoDetail,
    selectedCid: Long,
    onSelectPart: (Long) -> Unit,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "视频选集（共 ${detail.pages.size} P）",
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground,
            )
            detail.pages.forEach { part ->
                val selected = part.cid == selectedCid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.secondaryContainer,
                        )
                        .clickable { onSelectPart(part.cid) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "P${part.page}",
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = part.title,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = if (selected) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatDuration(part.durationSeconds),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = if (selected) {
                            MiuixTheme.colorScheme.onPrimary
                        } else {
                            MiuixTheme.colorScheme.onBackgroundVariant
                        },
                    )
                }
            }
        }
    }
}

/** 发布时间：接口给 epoch 秒，按北京时间展示到分钟。 */
private fun formatVideoDateTime(epochSeconds: Long): String {
    if (epochSeconds <= 0L) return ""
    return VideoDateTimeFormat.format(Date(epochSeconds * 1000L))
}

/** 时长：不足一小时显示 `m:ss`，超过一小时显示 `h:mm:ss`。 */
private fun formatDuration(seconds: Long): String {
    if (seconds <= 0L) return "0:00"
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    } else {
        "$minutes:${secs.toString().padStart(2, '0')}"
    }
}
