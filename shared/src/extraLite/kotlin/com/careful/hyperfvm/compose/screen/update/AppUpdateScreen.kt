package com.careful.hyperfvm.compose.screen.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.dialog.UrlConfirmDialog
import com.careful.hyperfvm.compose.component.dialog.UrlTarget
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.data.cardDetail.toNoteSections
import com.careful.hyperfvm.compose.data.update.AppUpdateDownloadState
import com.careful.hyperfvm.compose.data.update.AppUpdateRepository
import com.careful.hyperfvm.compose.data.update.UpdateImages
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.Toaster
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.platform.rememberNotificationPermissionRequester
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.cardDetail.NoteSectionCard
import com.careful.hyperfvm.compose.shared.*
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.MarkdownRemoteImage
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 更新日志卡片左右边距与卡片间距：与全站列表版心保持一致。
 * 宽屏瀑布流沿用同一组数值作内容区左右边距、列间距与行间距。
 */
private val UpdateCardHorizontalPadding = 12.dp
private val UpdateCardGap = 10.dp

/** 日志详情弹层内容卡片圆角：与页面里的卡片同款。 */
private val LogCardCornerRadius = 20.dp

/** 日志正文的字号与行高：比正文小一号，等宽字体按行铺开更像控制台输出。 */
private val LogFontSize = 12.sp
private val LogLineHeight = 18.sp

/**
 * App 更新页：从仪表盘的更新提示卡进入。
 *
 * - 顶栏标题「发现新版本」，副标题是完整版本号 `vA.B.C(版本号) | Release / Beta`；
 * - 更新日志按 `## ` 小节拆成独立卡片（与防御卡详情页的小贴士同一套排版），
 *   支持强调字、可跳转链接与远程图片（相对路径以仓库 `Update/` 目录为基准）；
 *   手机竖屏单列，宽屏（手机横屏、PAD、桌面）排成两列瀑布流，各小节按卡片高度
 *   自然错落（只有一个版块时退回单列，免得另一半空着）；
 * - 底部悬浮三按钮：立即下载 / 网盘下载（主操作样式）+ 进入群聊讨论（普通样式）。
 * - Android：立即下载由 [AppUpdateRepository] 在进程内下载安装包，保存到公共下载目录
 *   `Download/HyperFVM`（用户可在文件管理器里自行管理），下载过程由前台服务接入
 *   Live Update 实时通知；按钮随状态切换正在获取 / 已下载X%（状态机与失败日志由仓储
 *   持有，离开页面再回来不丢），授予安装权限后由系统安装器接管；失败点「下载失败」
 *   弹出日志详情弹层。
 * - Windows：立即下载与网盘下载一样直接交给默认浏览器打开链接（浏览器接管下载
 *   并落到系统下载文件夹），不经过应用内下载状态机。
 */
@Composable
fun AppUpdateScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val desktop = isDesktopPlatform
    val requestNotificationPermission = rememberNotificationPermissionRequester()
    val update by AppUpdateRepository.info.collectAsState()
    val downloadState by AppUpdateRepository.downloadState.collectAsState()

    // 懒加载列表会回收滑出视口的小节卡片；本页打开期间已加载的图片常驻内存，
    // 滑回来直接同步出图，不重新解码，卡片高度也不会再抽动。
    DisposableEffect(Unit) {
        UpdateImages.beginSession()
        onDispose { UpdateImages.endSession() }
    }

    var pendingUrl by remember { mutableStateOf<UrlTarget?>(null) }
    var showLogSheet by remember { mutableStateOf(false) }
    // 退出动画期间调用方已把状态置回，日志字符串要先记住，弹层内容才不会在退场时突然空掉。
    var lastFailedLog by remember { mutableStateOf("") }
    var loadFailed by remember { mutableStateOf(false) }

    val failed = downloadState as? AppUpdateDownloadState.Failed
    if (failed != null) lastFailedLog = failed.log

    // 从通知等入口直接进页、内存里还没有版本信息时兜底拉一次。
    LaunchedEffect(Unit) {
        if (AppUpdateRepository.info.value == null) {
            loadFailed = !AppUpdateRepository.load(env)
        }
    }

    // 进页时同步已下载结果：本地已有目标版本的完整安装包就恢复成「点击安装」。
    // Windows 不经过应用内下载，不用同步。
    val currentUpdate = update
    LaunchedEffect(currentUpdate?.versionCode) {
        if (!desktop && currentUpdate != null) {
            AppUpdateRepository.syncDownloaded(env, currentUpdate)
        }
    }

    // 结果通知（完成 / 失败）不跟随下载结束实时撤——那会把刚发的提醒撤掉；
    // 只在进页时结果已经存在的情况下替用户撤下（用户早就看到结果，或是点通知回来的）。
    val finishedOnEntry = remember {
        val state = AppUpdateRepository.downloadState.value
        state is AppUpdateDownloadState.Downloaded || state is AppUpdateDownloadState.Failed
    }
    LaunchedEffect(finishedOnEntry) {
        if (finishedOnEntry) env.dismissAppUpdateNotification()
    }

    val downloading = downloadState is AppUpdateDownloadState.Fetching ||
        downloadState is AppUpdateDownloadState.Downloading
    // Windows 走浏览器下载：按钮始终是「立即下载」，没有进度与安装态。
    val downloadLabel = if (desktop) {
        "立即下载"
    } else {
        when (val state = downloadState) {
            AppUpdateDownloadState.Idle -> "立即下载"
            AppUpdateDownloadState.Fetching -> "正在获取"
            is AppUpdateDownloadState.Downloading -> "已下载${state.percent}%"
            is AppUpdateDownloadState.Downloaded -> "点击安装"
            is AppUpdateDownloadState.Failed -> "下载失败"
        }
    }

    ScreenScaffold(
        title = "发现新版本",
        subtitle = update?.displayVersion.orEmpty(),
        // 二级页没有外层 Pager 的底栏，底部安全区由本页底栏自己避让。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomBar = {
            UpdateBottomBar(
                downloadLabel = downloadLabel,
                // Windows 只要 JSON 里有直链就能点；Android 走下载状态机，下载中禁用。
                downloadEnabled = if (desktop) {
                    currentUpdate != null && currentUpdate.updateUrl.isNotBlank()
                } else {
                    currentUpdate != null && !downloading
                },
                netdiskEnabled = !currentUpdate?.netdiskUrl.isNullOrBlank(),
                onDownloadClick = {
                    val info = currentUpdate ?: return@UpdateBottomBar
                    if (desktop) {
                        // Windows：直接交给默认浏览器下载安装包，安装与清理都由用户自行处理。
                        openUrl(env, toaster, info.updateUrl.trim())
                    } else {
                        when (val state = downloadState) {
                            AppUpdateDownloadState.Idle -> {
                                // 下载过程会发 Live Update 进度通知，先确保通知权限（桌面端空实现）。
                                requestNotificationPermission()
                                AppUpdateRepository.startDownload(env, info)
                            }
                            is AppUpdateDownloadState.Downloaded -> handleInstall(env, toaster, state.handle)
                            is AppUpdateDownloadState.Failed -> showLogSheet = true
                            AppUpdateDownloadState.Fetching, is AppUpdateDownloadState.Downloading -> Unit
                        }
                    }
                },
                onNetdiskClick = {
                    val url = currentUpdate?.netdiskUrl?.trim().orEmpty()
                    if (url.isNotEmpty()) openUrl(env, toaster, url)
                },
                onGroupClick = {
                    pendingUrl = buildQqGroupTarget()
                },
            )
        },
    ) { padding ->
        val info = update
        if (info == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (loadFailed) "获取版本信息失败，请返回重试" else "正在获取版本信息…",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
        } else {
            val sections = remember(info.updateLog) { info.updateLog.toNoteSections() }
            val wide = isWideGridLayout()
            val topPadding = padding.calculateTopPadding() + 12.dp
            val bottomPadding = padding.calculateBottomPadding() + 12.dp
            // 宽屏换成两列瀑布流：各小节卡片高度不一，按内容自然错落，不会把一长串
            // 更新日志拉成一条长龙。手机竖屏与只有一个版块时保持单列。
            if (!wide || sections.size == 1) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
                ) {
                    itemsIndexed(
                        items = sections,
                        key = { index, _ -> "updateSection-$index" },
                    ) { _, section ->
                        NoteSectionCard(
                            section = section,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = UpdateCardHorizontalPadding)
                                .padding(bottom = UpdateCardGap),
                            onLinkClick = { url -> openUrl(env, toaster, url) },
                            imageRenderer = { alt, src ->
                                MarkdownRemoteImage(
                                    alt = alt,
                                    src = src,
                                    urlResolver = AppUpdateRepository::resolveUpdateImageUrl,
                                )
                            },
                        )
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
                    modifier = Modifier.fillMaxSize(),
                    // 左右版心由内容边距给，列间距与行间距同宽；卡片不再自带外边距，宽度由瀑布流控。
                    contentPadding = PaddingValues(
                        start = UpdateCardHorizontalPadding,
                        end = UpdateCardHorizontalPadding,
                        top = topPadding,
                        bottom = bottomPadding,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(UpdateCardGap),
                    verticalItemSpacing = UpdateCardGap,
                ) {
                    itemsIndexed(
                        items = sections,
                        key = { index, _ -> "updateSection-$index" },
                    ) { _, section ->
                        NoteSectionCard(
                            section = section,
                            modifier = Modifier.fillMaxWidth(),
                            onLinkClick = { url -> openUrl(env, toaster, url) },
                            imageRenderer = { alt, src ->
                                MarkdownRemoteImage(
                                    alt = alt,
                                    src = src,
                                    urlResolver = AppUpdateRepository::resolveUpdateImageUrl,
                                )
                            },
                        )
                    }
                }
            }
        }

        // 弹层必须放在 Scaffold 的 content 里：miuix 的弹窗宿主由 Scaffold 提供。
        UpdateLogSheet(
            show = showLogSheet,
            log = lastFailedLog,
            onDismissRequest = { showLogSheet = false },
            onRetry = {
                showLogSheet = false
                currentUpdate?.let { AppUpdateRepository.retry(env, it) }
            },
        )
    }

    UrlConfirmDialog(
        target = pendingUrl,
        onDismiss = { pendingUrl = null },
    )
}

/**
 * 底部悬浮按钮栏：第一行立即下载 / 网盘下载，第二行进入群聊讨论。
 *
 * 不自铺底色（透明悬浮在页面之上），看起来像浮在内容上的按钮组；
 * 只避让系统手势条，让按钮留在安全区内。
 */
@Composable
private fun UpdateBottomBar(
    downloadLabel: String,
    downloadEnabled: Boolean,
    netdiskEnabled: Boolean,
    onDownloadClick: () -> Unit,
    onNetdiskClick: () -> Unit,
    onGroupClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onDownloadClick,
                modifier = Modifier.weight(1f),
                enabled = downloadEnabled,
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                Text(
                    text = downloadLabel,
                    style = MiuixTheme.textStyles.button,
                    maxLines = 1,
                )
            }
            Button(
                onClick = onNetdiskClick,
                modifier = Modifier.weight(1f),
                enabled = netdiskEnabled,
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                Text(
                    text = "网盘下载",
                    style = MiuixTheme.textStyles.button,
                    maxLines = 1,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onGroupClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(),
        ) {
            Text(
                text = "进入群聊讨论",
                style = MiuixTheme.textStyles.button,
                maxLines = 1,
            )
        }
    }
}

/**
 * 下载失败时的日志详情弹层：顶部 TipsCard 提示用户截图反馈，下面是失败日志卡片，
 * 底部给出「重新下载」入口（清掉失败态后重新走一遍下载）。
 */
@Composable
private fun UpdateLogSheet(
    show: Boolean,
    log: String,
    onDismissRequest: () -> Unit,
    onRetry: () -> Unit,
) {
    AppBottomSheet(
        show = show,
        onDismissRequest = onDismissRequest,
        title = "日志详情",
        maxHeightFraction = 0.7f,
    ) {
        // 弹层面板底部不自带留白：补上导航栏安全区，按钮才不会被手势条压住。
        val navigationBarBottom =
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp + navigationBarBottom),
        ) {
            TipsCard(
                tips = "将此界面的日志信息截图反馈给开发者有助于快速解决您的问题。",
                outerPadding = PaddingValues(bottom = 12.dp),
            )
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = LogCardCornerRadius,
                insideMargin = PaddingValues(0.dp),
                colors = CardDefaults.defaultColors(color = sheetCardColor()),
            ) {
                Text(
                    text = log.ifEmpty { "暂无日志信息" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    fontSize = LogFontSize,
                    lineHeight = LogLineHeight,
                    fontFamily = FontFamily.Monospace,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                Text(
                    text = "重新下载",
                    style = MiuixTheme.textStyles.button,
                    maxLines = 1,
                )
            }
        }
    }
}

/** 群聊确认框目标：与关于页「QQ群组」完全一致。 */
private fun buildQqGroupTarget(): UrlTarget = UrlTarget(
    title = "QQ群组",
    subtitle = "HyperFVM聊天小窝",
    url = "https://qm.qq.com/q/bJDJZnBg7C",
    iconRes = Res.drawable.ic_qq,
)

/**
 * 「点击安装」的完整流程：安装包校验 → 安装权限检查 → 调起系统安装器。
 *
 * - 安装包被系统清理掉了（公共下载目录里被用户删了）：退回空闲态并提示重新下载；
 * - 没有「安装未知应用」权限：跳到授权页并提示需要授权；
 * - 权限已有但系统安装器没有接住：提示无法调起。
 */
private fun handleInstall(env: AppEnv, toaster: Toaster, handle: String) {
    if (!env.isUpdateApkAvailable(handle)) {
        AppUpdateRepository.resetToIdle()
        toaster.show("安装包已不存在，请重新下载")
        return
    }
    if (!env.canRequestPackageInstalls()) {
        env.openInstallPermissionSettings()
        toaster.show("需要授予App安装权限才能升级哦")
        return
    }
    if (!env.installUpdateApk(handle)) {
        toaster.show("无法调起系统安装程序")
    }
}
