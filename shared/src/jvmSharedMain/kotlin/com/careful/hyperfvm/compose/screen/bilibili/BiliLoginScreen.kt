package com.careful.hyperfvm.compose.screen.bilibili

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.bilibili.QrCodeImage
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.errataContentColor
import com.careful.hyperfvm.compose.data.bilibili.BiliAccount
import com.careful.hyperfvm.compose.data.bilibili.BiliAvatar
import com.careful.hyperfvm.compose.data.bilibili.BiliLoginApi
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ContactsCircle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 二维码框的边长：232dp 在手机上刚好一屏放得下，也远大于扫码识别需要的下限。 */
private val QrBoxSize = 232.dp

/** 二维码会话的轮询间隔。接口本身限制 2 秒一次，再快没有意义。 */
private const val PollIntervalMillis = 2_000L

/** 二维码里那块白底的圆角；扫码时要保持纯白，不跟随主题。 */
private val QrCornerRadius = 16.dp

/** 白底上的文字只能用固定深色：这两种颜色不随深浅色主题变，任何主题下都看得清。 */
private val QrInk = Color(0xFF1A1A1A)
private val QrInkVariant = Color(0xFF7A7A7A)

/** 组件渐显 / 渐隐的时长：与全站其它页面统一成「220 显、160 隐」。 */
private const val RevealMillis = 220
private const val HideMillis = 160

/** 过期 / 失败时二维码的淡出程度：保留轮廓，提示层压在它上面。 */
private const val StaleQrAlpha = 0.15f

/** 白底提示层浮上来时的初始缩放。 */
private const val HintInitialScale = 0.92f

/** 渐显 / 渐隐的通用过渡：本页多处成对使用，统一从这里取。 */
private val FadeEnter: EnterTransition = fadeIn(tween(RevealMillis))
private val FadeExit: ExitTransition = fadeOut(tween(HideMillis))

private const val QrTips =
    "使用哔哩哔哩客户端的「扫一扫」进行登录，登录后即可获得最佳更新公告浏览体验。登录信息只保存在本地，HyperFVM不会收集您的个人隐私。"

private const val LoggedInTips =
    "登录信息只保存在本地，HyperFVM不会收集您的个人隐私。您可以随时点击上方的「退出登录」清除本地登录信息。"

/** 二维码会话的界面状态。 */
private sealed interface QrPhase {
    data object Loading : QrPhase
    data object Waiting : QrPhase
    data object Scanned : QrPhase
    data object Expired : QrPhase
    data object Success : QrPhase
    data class Failed(val message: String) : QrPhase
}

/**
 * 哔哩哔哩账号页：扫码登录、查看当前账号、退出登录。
 *
 * 登录本身不是目的——公告合集与正文都是免登录接口，未登录时被 -352 / -509
 * 风控拦下的概率很高。带上账号 Cookie 后同样的请求能稳定很多，这个页面就是
 * 给用户一个补这份 Cookie 的入口。
 *
 * 未登录时进页面就申请一张二维码，之后每 2 秒问一次结果；扫码确认后
 * [BiliAccount] 里的登录态变化会让本页直接切到账号卡片，不需要手动刷新。
 * 已登录时进页面先静默校验一次 Cookie，过期（接口回 -101）就清掉并提示重新扫码。
 */
@Composable
fun BiliLoginScreen(onBack: () -> Unit) {
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()

    var reloadToken by remember { mutableIntStateOf(0) }
    // 首次登录态校验走完之前先不申请二维码，免得已登录用户看到一闪而过的码。
    var checked by remember { mutableStateOf(false) }
    var ticket by remember { mutableStateOf<BiliLoginApi.Ticket?>(null) }
    var phase by remember { mutableStateOf<QrPhase>(QrPhase.Loading) }
    var loggingOut by remember { mutableStateOf(false) }
    // 退出登录会清掉本机登录态，按钮只负责弹窗，确认后才真的退出。
    var confirmingLogout by remember { mutableStateOf(false) }

    // 进页面先确认一次登录态：账号在网页或别的设备上退出后，本地 Cookie 可能已经失效。
    LaunchedEffect(Unit) {
        if (BiliAccount.isLoggedIn && BiliLoginApi.checkSession() == BiliLoginApi.SessionState.Expired) {
            // 标记成「刚过期」：回到公告页时顶部会亮勘误卡提醒重新登录。
            BiliAccount.markExpired()
            toaster.show("登录已失效，请重新扫码")
        }
        checked = true
    }

    val loggedIn = BiliAccount.isLoggedIn

    // 未登录时才跑二维码会话：登录成功后 loggedIn 变化会让本效果重启并直接退出。
    LaunchedEffect(reloadToken, loggedIn, checked) {
        if (!checked || loggedIn) return@LaunchedEffect
        phase = QrPhase.Loading
        // 旧二维码不置空：刷新时由它自己淡出成转圈，先清掉会闪一块空白。
        val fresh = try {
            BiliLoginApi.generate()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            phase = QrPhase.Failed(e.message ?: "二维码生成失败，请检查网络后重试。")
            return@LaunchedEffect
        }
        ticket = fresh
        phase = QrPhase.Waiting
        while (true) {
            delay(PollIntervalMillis)
            val result = try {
                BiliLoginApi.poll(fresh)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 网络抖动不打断会话，下一轮接着问；断网久了用户也可以手动刷新。
                continue
            }
            when (result) {
                BiliLoginApi.PollResult.Waiting -> Unit
                BiliLoginApi.PollResult.Scanned -> if (phase != QrPhase.Scanned) phase = QrPhase.Scanned
                BiliLoginApi.PollResult.Expired -> {
                    phase = QrPhase.Expired
                    return@LaunchedEffect
                }
                BiliLoginApi.PollResult.Success -> {
                    phase = QrPhase.Success
                    return@LaunchedEffect
                }
                is BiliLoginApi.PollResult.Failed -> {
                    phase = QrPhase.Failed(result.message)
                    return@LaunchedEffect
                }
            }
        }
    }

    ScreenScaffold(
        title = "哔哩哔哩账号",
        // 只跟登录态两态：退出中的进度交给按钮自己表达，顶栏不再多一个第三态，
        // 页面每次切换状态时只跳一次。
        subtitle = if (loggedIn) "已登录" else "扫码登录",
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        overlay = { _ ->
            // 退出后得重新扫码，不可撤销，先弹窗确认一次。
            AppDialog(
                show = confirmingLogout,
                title = "退出登录",
                onDismissRequest = { confirmingLogout = false },
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "退出后将删除本地登录信息，并将回退至免登录方式获取更新公告。如有需要您可以随时重新扫码登录。",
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
                            onClick = { confirmingLogout = false },
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        AppDialogButton(
                            text = "确认退出",
                            onClick = {
                                confirmingLogout = false
                                if (!loggingOut) {
                                    loggingOut = true
                                    scope.launch {
                                        BiliLoginApi.logout()
                                        loggingOut = false
                                        reloadToken += 1
                                        toaster.show("已退出登录")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            // 与温馨礼包「删除账号」同一语气：破坏性操作用勘误红。
                            role = AppDialogButtonRole.Destructive,
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            if (loggedIn) {
                item(key = "account") {
                    AccountCard(
                        userName = BiliAccount.userName,
                        mid = BiliAccount.mid,
                        avatarUrl = BiliAccount.avatar,
                        loggingOut = loggingOut,
                        // 扫码成功 / 退出登录时，账号卡与二维码区靠列表的进出动画交接。
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(RevealMillis),
                            fadeOutSpec = tween(HideMillis),
                        ),
                    )
                }
                item(key = "logout") {
                    // 「退出登录 / 正在退出…」也做交叉淡化：网络慢时能看到按钮自己在变。
                    AnimatedContent(
                        targetState = loggingOut,
                        transitionSpec = { FadeEnter togetherWith FadeExit },
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(RevealMillis),
                            fadeOutSpec = tween(HideMillis),
                        ),
                        label = "logoutButton",
                    ) { busy ->
                        // 与温馨礼包弹层「删除账号」同款配色：次要色实心底 + 勘误红文字。
                        // 退出登录会清掉本机登录态，按破坏性操作着色，不用主色。
                        Button(
                            onClick = { confirmingLogout = true },
                            enabled = !busy,
                            modifier = Modifier
                                .fillMaxWidth()
                                // 左右跟卡片对齐（12dp）；底部留出与其它卡一致的 12dp，
                                // 否则按钮会和下面的 Tips 卡贴在一起。
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            colors = ButtonDefaults.buttonColors(contentColor = errataContentColor()),
                        ) {
                            Text(
                                text = if (busy) "正在退出…" else "退出登录",
                                style = MiuixTheme.textStyles.button,
                            )
                        }
                    }
                }
            } else {
                item(key = "qr") {
                    QrSection(
                        ticket = ticket,
                        phase = phase,
                        onRefresh = { reloadToken += 1 },
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(RevealMillis),
                            fadeOutSpec = tween(HideMillis),
                        ),
                    )
                }
            }
            // 提示卡放在两个分支之外：登录态变化时只换文案，不换 item，整卡不会重新进入。
            item(key = "tips") {
                AnimatedContent(
                    targetState = loggedIn,
                    transitionSpec = { FadeEnter togetherWith FadeExit },
                    label = "tips",
                ) { logged ->
                    TipsCard(tips = if (logged) LoggedInTips else QrTips)
                }
            }
        }
    }
}

/**
 * 二维码区：白底码块 + 状态文案；过期与失败时提示层浮在淡化的码块上，点一下换一张。
 *
 * 二维码 / 转圈 / 过期提示三层各自独立进出，切换时交叉淡化：刷新时旧码淡出、
 * 转圈淡入，拿到新码再反着来，中间不会闪成空白。
 */
@Composable
private fun QrSection(
    ticket: BiliLoginApi.Ticket?,
    phase: QrPhase,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stale = phase == QrPhase.Expired || phase is QrPhase.Failed
    val qrAlpha by animateFloatAsState(
        targetValue = if (stale) StaleQrAlpha else 1f,
        animationSpec = tween(RevealMillis),
        label = "qrAlpha",
    )
    val statusColor by animateColorAsState(
        targetValue = if (phase is QrPhase.Failed) {
            MiuixTheme.colorScheme.onBackground
        } else {
            MiuixTheme.colorScheme.onBackgroundVariant
        },
        animationSpec = tween(RevealMillis),
        label = "statusColor",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QrCodeBox(ticket = ticket, phase = phase, stale = stale, qrAlpha = qrAlpha, onRefresh = onRefresh)
        AnimatedContent(
            targetState = statusText(phase),
            transitionSpec = { FadeEnter togetherWith FadeExit },
            label = "status",
        ) { text ->
            Text(
                text = text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                color = statusColor,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                textAlign = TextAlign.Center,
            )
        }
        AnimatedVisibility(
            visible = phase == QrPhase.Waiting || phase == QrPhase.Scanned,
            enter = FadeEnter + expandVertically(tween(RevealMillis)),
            exit = FadeExit + shrinkVertically(tween(HideMillis)),
        ) {
            TextButton(
                text = "刷新二维码",
                onClick = onRefresh,
                // 与白底码块同宽：二维码和它的刷新入口读作一个整体。
                modifier = Modifier
                    .width(QrBoxSize)
                    .padding(top = 4.dp),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }
}

/**
 * 白底码块：二维码 / 转圈 / 过期提示三层各自进出。
 *
 * 单独成函数而不是直接写在 [QrSection] 的 Column 里：三个 `AnimatedVisibility` 必须在
 * BoxScope 下解析，直接在 Column + Box 嵌套里写会撞上 DSL scope violation。
 */
@Composable
private fun QrCodeBox(
    ticket: BiliLoginApi.Ticket?,
    phase: QrPhase,
    stale: Boolean,
    qrAlpha: Float,
    onRefresh: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(QrBoxSize)
            .clip(RoundedCornerShape(QrCornerRadius))
            // 二维码永远画在白底上：深色主题下直接把码画成浅色模块，很多手机扫不出来。
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = ticket != null && phase != QrPhase.Loading,
            enter = FadeEnter,
            exit = FadeExit,
        ) {
            QrCodeImage(
                content = ticket?.url.orEmpty(),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .alpha(qrAlpha),
            )
        }
        AnimatedVisibility(
            visible = phase == QrPhase.Loading,
            enter = FadeEnter,
            exit = FadeExit,
        ) {
            InfiniteProgressIndicator(color = QrInk)
        }
        AnimatedVisibility(
            visible = stale,
            enter = FadeEnter + scaleIn(tween(RevealMillis), initialScale = HintInitialScale),
            exit = FadeExit + scaleOut(tween(HideMillis), targetScale = HintInitialScale),
        ) {
            QrHint(
                title = if (phase == QrPhase.Expired) "二维码已过期" else "加载失败",
                action = if (phase == QrPhase.Expired) "点击刷新" else "点击重试",
                onClick = onRefresh,
            )
        }
    }
}

/** 白底码块上的两行提示：第一行说怎么了，第二行说点一下会怎样。 */
@Composable
private fun QrHint(title: String, action: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            color = QrInk,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = action,
            modifier = Modifier.padding(top = 4.dp),
            color = QrInkVariant,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/** 状态文案：过期与失败的「怎么办」交给码块上的提示和下方的刷新入口，不在这里重复。 */
private fun statusText(phase: QrPhase): String = when (phase) {
    QrPhase.Loading -> "正在生成二维码"
    QrPhase.Waiting -> "请使用哔哩哔哩手机客户端扫码"
    QrPhase.Scanned -> "已扫码，请在手机上确认登录"
    QrPhase.Expired -> "二维码已过期，点击上方二维码刷新"
    QrPhase.Success -> "登录成功"
    is QrPhase.Failed -> phase.message
}

/** 已登录的账号卡：昵称 + UID，右上角的图标只是给这段关系一个视觉落点。 */
@Composable
private fun AccountCard(
    userName: String,
    mid: String,
    avatarUrl: String,
    loggingOut: Boolean,
    modifier: Modifier = Modifier,
) {
    val env = LocalAppEnv.current
    // 退出中把头像压暗：按钮那行在淡出，头像也跟着换一档透明度。
    val iconAlpha by animateFloatAsState(
        targetValue = if (loggingOut) 0.4f else 1f,
        animationSpec = tween(RevealMillis),
        label = "accountIconAlpha",
    )
    // 先读内存缓存：进页面第一帧就有图，不用等网络。
    var avatarBitmap by remember(avatarUrl) { mutableStateOf(BiliAvatar.cached(avatarUrl)) }
    LaunchedEffect(avatarUrl) {
        if (avatarUrl.isNotEmpty() && avatarBitmap == null) {
            avatarBitmap = BiliAvatar.load(env, avatarUrl)
        }
    }
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        cornerRadius = 20.dp,
        // 与其它可点卡片一致：按下时整卡下沉并亮一层高光，账号卡读起来是个入口而不是静态信息。
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val bitmap = avatarBitmap
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    // 50dp 与关于页 / 数据站的左侧圆形头像同一个尺寸。
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .alpha(iconAlpha),
                    contentScale = ContentScale.Crop,
                )
            } else {
                // 头像没拿到（旧版本登录 / 下载失败）时回退到默认联系人图标。
                Icon(
                    imageVector = MiuixIcons.ContactsCircle,
                    contentDescription = null,
                    modifier = Modifier
                        .size(50.dp)
                        .alpha(iconAlpha),
                    tint = MiuixTheme.colorScheme.primary,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(
                    text = userName.ifBlank { "已登录哔哩哔哩账号" },
                    color = MiuixTheme.colorScheme.onBackground,
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                )
                if (mid.isNotBlank()) {
                    Text(
                        text = "UID $mid",
                        modifier = Modifier.padding(top = 2.dp),
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                    )
                }
            }
        }
    }
}
