package com.careful.hyperfvm.compose.screen.dataCenter.dataImages

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.image.DataImageDownloadController
import com.careful.hyperfvm.compose.data.image.DataImageDownloadState
import com.careful.hyperfvm.compose.data.image.DataImageRemoteInfo
import com.careful.hyperfvm.compose.data.image.DataImageStore
import com.careful.hyperfvm.compose.data.startup.MainEntryGate
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.Toaster
import com.careful.hyperfvm.compose.platform.rememberNotificationPermissionRequester
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.AppIcons
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 内容直达「数据图合集」大卡要展示的状态，由下载进度、云端清单与本地版本共同决定。
 */
sealed interface DataImageEntryStatus {

    data object Checking : DataImageEntryStatus

    data class Error(val message: String) : DataImageEntryStatus

    /** 一张图都没有：[deleted] 区分「第一次使用」与「主动删除过」。 */
    data class Missing(val deleted: Boolean) : DataImageEntryStatus

    data class Update(val count: Int) : DataImageEntryStatus

    data object UpToDate : DataImageEntryStatus

    data class Downloading(val completed: Int, val total: Int, val percent: Int) : DataImageEntryStatus

    data class Paused(val completed: Int, val total: Int, val percent: Int) : DataImageEntryStatus

    data class Finished(val success: Int, val failed: Int) : DataImageEntryStatus
}

/** 状态机：下载进行中的状态优先；结果态其次（进页检查不清结果态）；其余看云端清单与本地版本。 */
internal fun dataImageEntryStatus(
    download: DataImageDownloadState,
    checking: Boolean,
    remote: List<DataImageRemoteInfo>?,
    remoteError: String?,
    localVersion: Long,
): DataImageEntryStatus = when (download.phase) {
    DataImageDownloadState.Phase.Downloading -> DataImageEntryStatus.Downloading(
        completed = download.completed,
        total = download.total,
        percent = download.percent,
    )

    DataImageDownloadState.Phase.Paused -> DataImageEntryStatus.Paused(
        completed = download.completed,
        total = download.total,
        percent = download.percent,
    )

    DataImageDownloadState.Phase.Success,
    DataImageDownloadState.Phase.Failed,
    -> DataImageEntryStatus.Finished(
        success = download.total - download.failedCount,
        failed = download.failedCount,
    )

    DataImageDownloadState.Phase.Idle -> when {
        checking -> DataImageEntryStatus.Checking
        remoteError != null -> DataImageEntryStatus.Error(remoteError)
        remote == null -> DataImageEntryStatus.Checking
        // 0 = 从没下过；1 = 用户主动删空过。两种都要走全量下载。
        localVersion == DataImageStore.VersionNeverDownloaded -> DataImageEntryStatus.Missing(deleted = false)
        localVersion == DataImageStore.VersionDeleted -> DataImageEntryStatus.Missing(deleted = true)
        else -> {
            val updateCount = remote.count { it.version > localVersion }
            if (updateCount > 0) DataImageEntryStatus.Update(updateCount) else DataImageEntryStatus.UpToDate
        }
    }
}

/** 摘要文案：括号与换行按需求逐字保留，按钮文案只体现在图标上。 */
private val DataImageEntryStatus.summary: String
    get() = when (this) {
        DataImageEntryStatus.Checking -> "正在检查更新，别着急，很快就好"
        is DataImageEntryStatus.Error -> "检查失败：$message"
        is DataImageEntryStatus.Missing -> if (deleted) {
            "删除图片后需要重新下载才能查看哦"
        } else {
            "第一次使用需要先下载图片才能查看哦"
        }
        is DataImageEntryStatus.Update -> "${count}张图片需要更新，点击右侧下载按钮开始更新"
        DataImageEntryStatus.UpToDate -> "已经是最新版本。如有需要，可长按右侧刷新按钮重新下载全部图片"
        is DataImageEntryStatus.Downloading -> "正在下载，已完成（$completed/$total）\n下载过程中请不要杀死App"
        is DataImageEntryStatus.Paused -> "下载已暂停，已完成（$completed/$total）\n点击右侧下载按钮继续下载"
        is DataImageEntryStatus.Finished -> if (failed == 0) {
            "${success}张图片更新成功"
        } else {
            "${success}张图片更新成功，${failed}张图片更新失败\n点击右侧下载按钮可重新下载更新失败的图片"
        }
    }

/**
 * 摘要换行高度过渡的弹簧：沿用 miuix 组件展开惯用的 damping=1.0 / response=0.35。
 * 摘要行数会随状态在 1~3 行之间变化，直接替换文案会让大卡高度瞬间跳变。
 */
private val SummaryResizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)

/**
 * 大卡的状态持有者：云端清单、检查态、待确认的下载 / 删除都是跨列表项的页面级状态。
 *
 * 卡片（[DataImageEntryCard]）在 LazyColumn 里滚动出屏幕会被回收，弹窗如果挂在列表项上
 * 会被一起销毁；所以确认框的开关也收在这里，由页面根部统一渲染（[DataImageEntryDialogs]）。
 */
@Stable
class DataImageEntryState internal constructor(
    private val env: AppEnv,
    private val scope: CoroutineScope,
    private val toaster: Toaster,
    private val requestPermission: () -> Unit,
) {

    /** 云端清单；拉取成功前为 null。 */
    var remote by mutableStateOf<List<DataImageRemoteInfo>?>(null)
        private set

    /** 拉取失败的原因；成功后清空。 */
    var remoteError by mutableStateOf<String?>(null)
        private set

    /** 是否正在拉取云端清单。 */
    var checking by mutableStateOf(true)
        private set

    /** 待二次确认的下载清单；非 null 时弹下载确认框。 */
    var pendingDownload by mutableStateOf<List<DataImageRemoteInfo>?>(null)
        private set

    /** 删除二次确认框是否展示。 */
    var showDeleteConfirm by mutableStateOf(false)
        private set

    private var checkJob: Job? = null

    /** 进页检查：保留上一次的下载结果态，否则「更新完成」会被进页检查吞掉。 */
    fun checkOnEnter() = startCheck()

    /** 用户主动重新检查：先清结果态，卡片才会回到「正在检查更新」。 */
    fun refresh() {
        DataImageDownloadController.clearResult()
        startCheck()
    }

    private fun startCheck() {
        // 同步置位：等协程里再置的话，中间那一帧卡片会先闪回旧结论。
        checking = true
        remoteError = null
        if (checkJob?.isActive == true) return
        checkJob = scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { DataImageStore.fetchRemoteList() } }
            result
                .onSuccess {
                    remote = it
                    remoteError = null
                }
                .onFailure {
                    remote = null
                    remoteError = it.message ?: "内容获取失败，请检查网络后重试"
                }
            checking = false
        }
    }

    /** 第一个按钮的单击：按状态决定下载 / 继续 / 重试 / 重新检查。 */
    fun onActionClick(status: DataImageEntryStatus) {
        when (status) {
            is DataImageEntryStatus.Update,
            is DataImageEntryStatus.Missing,
            -> requestIncrementalDownload()

            is DataImageEntryStatus.Error -> refresh()

            is DataImageEntryStatus.Paused -> DataImageDownloadController.resume()

            is DataImageEntryStatus.Finished -> if (status.failed > 0) {
                retryFailed(status)
            } else {
                refresh()
            }

            DataImageEntryStatus.UpToDate -> refresh()

            DataImageEntryStatus.Checking,
            is DataImageEntryStatus.Downloading,
            -> Unit
        }
    }

    /** 第一个按钮的长按：已有完整数据可用时重新下载全部图片；检查失败则重查。 */
    fun onActionLongClick(status: DataImageEntryStatus): (() -> Unit)? = when (status) {
        is DataImageEntryStatus.Update,
        DataImageEntryStatus.UpToDate,
        is DataImageEntryStatus.Finished,
        -> ({ requestFullDownload() })

        is DataImageEntryStatus.Error -> ({ refresh() })

        else -> null
    }

    /** 删除入口：下载进行中（含暂停）时禁用，避免边写边删。 */
    fun onDeleteClick(active: Boolean) {
        if (!active) showDeleteConfirm = true
    }

    fun dismissDeleteConfirm() {
        showDeleteConfirm = false
    }

    fun confirmDelete() {
        showDeleteConfirm = false
        scope.launch {
            withContext(Dispatchers.IO) { DataImageStore.deleteAll(env) }
            // 结果态清掉，卡片才会回到「点击下载图片资源」。
            DataImageDownloadController.clearResult()
        }
    }

    fun dismissDownloadConfirm() {
        pendingDownload = null
    }

    fun confirmDownload() {
        val list = pendingDownload ?: return
        pendingDownload = null
        startDownload(list)
    }

    private fun startDownload(list: List<DataImageRemoteInfo>) {
        if (list.isEmpty()) return
        // 桌面端是空实现，不会弹任何东西。
        requestPermission()
        // 版本号取云端全量清单的最大值：只有这一批全部成功，服务才会把它落库。
        val newestVersion = remote?.let { DataImageStore.newestVersion(it) } ?: 0L
        DataImageDownloadController.start(env, list, newestVersion)
    }

    /** 单击下载按钮：只下「云端有更新或本地缺失」的那部分。 */
    private fun requestIncrementalDownload() {
        val list = remote
        if (list == null) {
            refresh()
            return
        }
        scope.launch {
            val plan = withContext(Dispatchers.IO) {
                DataImageStore.buildDownloadPlan(env, list, incremental = true)
            }
            if (plan.isEmpty()) {
                toaster.show("图片已经是最新版")
            } else {
                pendingDownload = plan
            }
        }
    }

    /** 长按刷新按钮：整份清单重下。 */
    private fun requestFullDownload() {
        val list = remote
        if (list == null) {
            refresh()
        } else {
            pendingDownload = list
        }
    }

    /** 更新失败后的重试：只挑本批失败的那几张，从当前云端清单里捞回完整条目。 */
    private fun retryFailed(status: DataImageEntryStatus.Finished) {
        val failedNames = DataImageDownloadController.state.value.failedNames
        val plan = remote.orEmpty().filter { it.fileName in failedNames }
        if (plan.isEmpty()) refresh() else pendingDownload = plan
    }
}

/**
 * 建大卡的状态持有者并接管「进页」副作用：
 * - 进页时若下载结果已存在，替用户撤下 promoted ongoing 的通知（与旧合集页一致，只撤进页快照里的那种）；
 * - 进页拉一次云端清单，成功后才能算出「有多少张图需要更新」。
 *
 * [autoCheck] 为 false 时跳过上述进页副作用（渲染预热用）。
 */
@Composable
fun rememberDataImageEntryState(env: AppEnv, autoCheck: Boolean = true): DataImageEntryState {
    val scope = rememberCoroutineScope()
    val toaster = LocalToaster.current
    val requestPermission = rememberNotificationPermissionRequester()
    val state = remember(env, scope, toaster, requestPermission) {
        DataImageEntryState(env, scope, toaster, requestPermission)
    }

    // 完成态的通知是 promoted ongoing（用户滑不掉），由本页替用户撤下——但只撤「进页面时结果已经存在」的那种：
    // 那说明用户早就知道结果，或者是点通知回来的。
    // 不能跟着 download.phase 走：下载往往就在本页跑，结果一变就把刚发的通知撤了，
    // 「更新完成」的提醒连一帧都看不到。留在通知栏里，等用户下次进来或点通知时再撤。
    val finishedOnEntry = remember(state) {
        val phase = DataImageDownloadController.state.value.phase
        phase == DataImageDownloadState.Phase.Success || phase == DataImageDownloadState.Phase.Failed
    }
    LaunchedEffect(state, autoCheck) {
        if (!autoCheck) return@LaunchedEffect
        MainEntryGate.awaitOpen()
        if (finishedOnEntry) {
            // 桌面端没有通知栏，这一步是空实现。
            env.dismissBackgroundNotification()
        }
        state.checkOnEnter()
    }
    return state
}

/**
 * 「数据图合集」大卡：标题 + 状态摘要 + 两个按钮，下面是各分类的气泡入口。
 *
 * 第一个按钮随状态换成刷新 / 下载 / 转圈 / 进度环；第二个固定是删除，下载进行中禁用。
 * 摘要与按钮的状态机见 [dataImageEntryStatus]。
 */
@Composable
fun DataImageEntryCard(
    modifier: Modifier = Modifier,
    state: DataImageEntryState,
    bubbles: @Composable () -> Unit,
) {
    val env = LocalAppEnv.current
    val revision by DataImageStore.revision.collectAsState()
    val download by DataImageDownloadController.state.collectAsState()
    val localVersion = remember(revision) { DataImageStore.localVersion(env) }
    val status = dataImageEntryStatus(
        download = download,
        checking = state.checking,
        remote = state.remote,
        remoteError = state.remoteError,
        localVersion = localVersion,
    )
    val active = status is DataImageEntryStatus.Downloading || status is DataImageEntryStatus.Paused

    AboutContentCard(modifier = modifier) {
        // 不用 BasicComponent 的字符串参数版本：标题与摘要两段文字直接堆叠，摘要从一行
        // 变两行时整张大卡会瞬间长高。内容版里自己给摘要包一层「高度弹簧 + 裁切」，
        // 容器高度平滑过渡，溢出部分在动画期间被裁掉，不会压到下面的气泡上。
        BasicComponent(
            endActions = {
                DataImageActionButton(
                    status = status,
                    onClick = { state.onActionClick(status) },
                    onLongClick = state.onActionLongClick(status),
                )
                IconButton(
                    onClick = { state.onDeleteClick(active) },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .alpha(if (active) 0.4f else 1f),
                    enabled = !active,
                ) {
                    Icon(
                        imageVector = AppIcons.Delete,
                        contentDescription = "删除所有图片",
                        tint = MiuixTheme.colorScheme.onBackgroundVariant,
                    )
                }
            },
        ) {
            Text(
                text = "数据图合集",
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground,
            )
            Text(
                text = status.summary,
                // clipToBounds 必须写在 animateContentSize 之前（更外层）：裁剪区域取动画后的
                // 布局高度，展开时第二行像从卡片里「长」出来；反过来裁的是完整高度，
                // 动画期间文字会溢出到下方内容上。
                modifier = Modifier
                    .clipToBounds()
                    .animateContentSize(animationSpec = SummaryResizeSpec),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }
        bubbles()
    }
}

/**
 * 第一个按钮：检查中转圈、下载中显示进度环，其余状态是带长按的图标按钮。
 *
 * miuix 的 [IconButton] 没有长按回调，长按语义（重新下载全部）只能自己搭一个：
 * 40dp 圆形触区 + Sink 以外的系统默认按压反馈，视觉与旁边的删除按钮一致。
 */
@Composable
private fun DataImageActionButton(
    status: DataImageEntryStatus,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    when (status) {
        DataImageEntryStatus.Checking -> CircleSlot {
            InfiniteProgressIndicator(color = MiuixTheme.colorScheme.onBackgroundVariant)
        }

        is DataImageEntryStatus.Downloading -> CircleSlot {
            CircularProgressIndicator(
                progress = status.percent / 100f,
                strokeWidth = 3.dp,
                size = 24.dp,
            )
        }

        else -> LongPressIconButton(
            icon = status.actionIcon,
            contentDescription = status.actionDescription,
            onClick = onClick,
            onLongClick = onLongClick,
        )
    }
}

/** 固定 40dp 的圆形容器：与 miuix [IconButton] 的最小触区一致，转圈 / 进度环居中不引发布局跳动。 */
@Composable
private fun CircleSlot(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** 图标按状态取：刷新 / 下载 / 失败重试都落在刷新或下载两个图标上。 */
private val DataImageEntryStatus.actionIcon: ImageVector
    get() = when (this) {
        is DataImageEntryStatus.Update,
        is DataImageEntryStatus.Missing,
        is DataImageEntryStatus.Paused,
        -> AppIcons.Download

        is DataImageEntryStatus.Finished -> if (failed > 0) AppIcons.Download else AppIcons.Refresh

        else -> AppIcons.Refresh
    }

private val DataImageEntryStatus.actionDescription: String
    get() = when (this) {
        is DataImageEntryStatus.Update,
        is DataImageEntryStatus.Missing,
        is DataImageEntryStatus.Paused,
        -> "下载"

        is DataImageEntryStatus.Finished -> if (failed > 0) "重试失败的图片" else "重新检查"

        else -> "刷新"
    }

/** 自建的长按图标按钮：与 miuix [IconButton] 同尺寸、同圆角、同默认按压反馈。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LongPressIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .clip(CircleShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

/**
 * 大卡的两个二次确认框：必须由页面根部渲染，列表项被回收时弹窗不能跟着消失。
 *
 * 文案与旧数据图合集页一致：删除提示删除后需要重新下载，下载提示注意流量。
 */
@Composable
fun DataImageEntryDialogs(state: DataImageEntryState) {
    ConfirmDialog(
        show = state.pendingDownload != null,
        content = "将开始下载图片资源，请注意网络流量消耗。",
        confirmText = "开始下载",
        onDismiss = state::dismissDownloadConfirm,
        onConfirm = state::confirmDownload,
    )
    ConfirmDialog(
        show = state.showDeleteConfirm,
        content = "将删除所有本地图片。删除后，您需要重新下载才能查看。",
        confirmText = "开始删除",
        onDismiss = state::dismissDeleteConfirm,
        onConfirm = state::confirmDelete,
        confirmRole = AppDialogButtonRole.Destructive,
    )
}

/**
 * 「二次确认」弹窗。
 *
 * 「二次确认」弹窗，只保留标题、正文和两个按钮。
 *
 * @param confirmRole 确认按钮的语气：默认主操作；删除这类破坏性操作用
 *   [AppDialogButtonRole.Destructive]（勘误红），与删除按钮同款 error 样式。
 */
@Composable
private fun ConfirmDialog(
    show: Boolean,
    content: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmRole: AppDialogButtonRole = AppDialogButtonRole.Primary,
) {
    AppDialog(
        show = show,
        title = "二次确认",
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = content,
                modifier = Modifier.fillMaxWidth(),
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                textAlign = TextAlign.Center,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AppDialogButton(
                    text = "咱手滑了",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(20.dp))
                AppDialogButton(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    role = confirmRole,
                )
            }
        }
    }
}
