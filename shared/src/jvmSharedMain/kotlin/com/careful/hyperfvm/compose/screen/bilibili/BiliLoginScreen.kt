package com.careful.hyperfvm.compose.screen.bilibili

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.bilibili.GeetestDialog
import com.careful.hyperfvm.compose.component.bilibili.QrCodeImage
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.warningCardContentColor
import com.careful.hyperfvm.compose.data.bilibili.BiliAccount
import com.careful.hyperfvm.compose.data.bilibili.BiliAvatar
import com.careful.hyperfvm.compose.data.bilibili.BiliDialPrefix
import com.careful.hyperfvm.compose.data.bilibili.BiliDialPrefixes
import com.careful.hyperfvm.compose.data.bilibili.BiliLoginApi
import com.careful.hyperfvm.compose.data.bilibili.BiliSmsLoginApi
import com.careful.hyperfvm.compose.data.bilibili.GeetestChallenge
import com.careful.hyperfvm.compose.data.bilibili.GeetestProof
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.sheetTextFieldColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.ArrowRight
import top.yukonga.miuix.kmp.icon.basic.Close
import top.yukonga.miuix.kmp.icon.extended.ContactsCircle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 二维码框的边长：232dp 在手机上刚好一屏放得下，也远大于扫码识别需要的下限。 */
private val QrBoxSize = 232.dp

/** 二维码会话的轮询间隔。接口本身限制 2 秒一次，再快没有意义。 */
private const val PollIntervalMillis = 2_000L

/** 二维码里那块白底的圆角；扫码时要保持纯白，不跟随主题。 */
private val QrCornerRadius = 16.dp

/** 白底上的提示文字与转圈只能用固定深色：不随深浅色主题变，任何主题下都看得清。 */
private val QrInk = Color(0xFF1A1A1A)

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
    "使用哔哩哔哩客户端的「扫一扫」进行登录。登录信息只保存在本地，HyperFVM不会收集您的个人隐私。"

private const val LoggedInTips =
    "登录信息只保存在本地，HyperFVM不会收集您的个人隐私。您可以随时点击上方的「退出登录」清除本地登录信息。"

/** 登录方式页签：扫码走网页接口，短信走 App 签名接口（参考 PiliPlus）。 */
private val LoginTabs = listOf("扫码登录", "短信登录")

/** 短信登录页签下方的提示：说明手机号只用于官方发码与登录，本地不留存。 */
private const val SmsTips =
    "手机号仅用于哔哩哔哩官方发送验证码与登录接口。登录信息只保存在本地，HyperFVM不会收集您的个人隐私。"

/** 发码成功后的冷却秒数：与 App 端「60 秒后可重发」一致。 */
private const val SmsCooldownSeconds = 60

/** 验证码有效期（5 分钟）：超时后提交会被服务端拒绝，本地先拦一道。 */
private const val SmsCodeValidMillis = 5 * 60 * 1000L

/** 手机号与验证码输入框只放行数字：键盘类型挡掉大半，这里再挡一遍粘贴进来的字符。 */
private val PhoneDigitsOnly = InputTransformation {
    if (asCharSequence().any { !it.isDigit() }) revertAllChanges()
}

/** TabRow 在顶栏 bottomContent 里的上下留白，与官方动态页保持一致。 */
private val TabRowVerticalPadding = 6.dp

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
 * 哔哩哔哩账号页：扫码 / 短信验证码登录、查看当前账号、退出登录。
 *
 * 登录本身不是目的——公告合集与正文都是免登录接口，未登录时被 -352 / -509
 * 风控拦下的概率很高。带上账号 Cookie 后同样的请求能稳定很多，这个页面就是
 * 给用户一个补这份 Cookie 的入口。
 *
 * 未登录时顶栏下方是「扫码登录 / 短信登录」两个页签，可以点页签切换，也可以左右滑动切换：
 * 扫码页签下进页面就申请一张二维码，之后每 2 秒问一次结果；短信页签走 App 端的发码与登录接口（[BiliSmsLoginApi]），
 * 服务端风控要求时弹出极验验证。任一方式登录成功后 [BiliAccount] 里的登录态变化
 * 会让本页直接切到账号卡片，不需要手动刷新。已登录时进页面先静默校验一次 Cookie，
 * 过期（接口回 -101）就清掉并提示重新登录。
 */
@Composable
fun BiliLoginScreen(onBack: () -> Unit) {
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    val settings = LocalAppSettings.current

    var reloadToken by remember { mutableIntStateOf(0) }
    // 首次登录态校验走完之前先不申请二维码，免得已登录用户看到一闪而过的码。
    var checked by remember { mutableStateOf(false) }
    var ticket by remember { mutableStateOf<BiliLoginApi.Ticket?>(null) }
    var phase by remember { mutableStateOf<QrPhase>(QrPhase.Loading) }
    var loggingOut by remember { mutableStateOf(false) }
    // 退出登录会清掉本机登录态，按钮只负责弹窗，确认后才真的退出。
    var confirmingLogout by remember { mutableStateOf(false) }

    // 登录方式页签：0 扫码登录，1 短信登录；两个页签之间可以左右滑动切换。
    val pagerState = rememberPagerState(pageCount = { LoginTabs.size })
    // 选中态跟 targetPage 而不是 currentPage：点击页签时弹簧动画刚开始 currentPage 还是旧值，
    // targetPage 在动画启动时就是终点（与官方动态页同一套写法）。
    val activePage = pagerState.targetPage.coerceIn(LoginTabs.indices)
    val phoneState = rememberTextFieldState()
    val codeState = rememberTextFieldState()
    var countryIndex by remember { mutableIntStateOf(0) }
    var showCountryPicker by remember { mutableStateOf(false) }
    // 发码成功后服务端给的会话标识，提交验证码登录要原样带上；为空表示还没发过码。
    var captchaKey by remember { mutableStateOf("") }
    // 发码成功的时间：验证码 5 分钟有效，过期后引导重新获取。
    var smsSentAt by remember { mutableLongStateOf(0L) }
    var cooldown by remember { mutableIntStateOf(0) }
    var sendingCode by remember { mutableStateOf(false) }
    var loggingIn by remember { mutableStateOf(false) }
    // 服务端要求极验时放这里，非空就弹 [GeetestDialog]。
    var captchaChallenge by remember { mutableStateOf<GeetestChallenge?>(null) }

    // 进页面先确认一次登录态：账号在网页或别的设备上退出后，本地 Cookie 可能已经失效。
    LaunchedEffect(Unit) {
        if (BiliAccount.isLoggedIn && BiliLoginApi.checkSession() == BiliLoginApi.SessionState.Expired) {
            // 标记成「刚过期」：回到公告页时顶部会亮WarningCard提醒重新登录。
            BiliAccount.markExpired()
            toaster.show("登录已失效，请重新扫码")
        }
        checked = true
    }

    val loggedIn = BiliAccount.isLoggedIn

    // 未登录且停在扫码页签时才跑二维码会话：登录成功或切到短信页签都会让本效果重启并退出。
    LaunchedEffect(reloadToken, loggedIn, checked, activePage) {
        if (!checked || loggedIn || activePage != 0) return@LaunchedEffect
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

    // 发码成功后的冷却倒计时：每秒减一，减到 0 后「获取验证码」恢复可点。
    LaunchedEffect(cooldown) {
        if (cooldown > 0) {
            delay(1_000L)
            cooldown = (cooldown - 1).coerceAtLeast(0)
        }
    }

    /** 发送短信验证码；[proof] 非空表示刚过完极验后的第二次请求。 */
    fun sendCode(proof: GeetestProof? = null) {
        val tel = phoneState.text.toString().trim()
        if (tel.isEmpty()) {
            toaster.show("手机号不能为空")
            return
        }
        if (sendingCode) return
        sendingCode = true
        scope.launch {
            try {
                val result = BiliSmsLoginApi.sendCode(
                    tel = tel,
                    cid = BiliDialPrefixes[countryIndex].code,
                    proof = proof,
                )
                when (result) {
                    is BiliSmsLoginApi.SendResult.Sent -> {
                        captchaKey = result.captchaKey
                        smsSentAt = System.currentTimeMillis()
                        cooldown = SmsCooldownSeconds
                        toaster.show("发送成功")
                    }
                    is BiliSmsLoginApi.SendResult.NeedsCaptcha -> {
                        if (isDesktopPlatform) {
                            // 桌面端没有系统 WebView，过不了极验：提示改用扫码登录。
                            toaster.show("当前平台无法完成安全验证，请使用扫码登录")
                        } else {
                            captchaChallenge = result.challenge
                        }
                    }
                    is BiliSmsLoginApi.SendResult.Failed -> toaster.show(result.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                toaster.show(e.message ?: "发送验证码失败，请稍后重试")
            } finally {
                sendingCode = false
            }
        }
    }

    /** 用手机号与收到的验证码登录；成功与否都通过 toast 告知。 */
    fun loginBySms() {
        val tel = phoneState.text.toString().trim()
        val code = codeState.text.toString().trim()
        if (tel.isEmpty()) {
            toaster.show("手机号不能为空")
            return
        }
        if (captchaKey.isEmpty()) {
            toaster.show("请先点击获取验证码")
            return
        }
        if (code.isEmpty()) {
            toaster.show("验证码不能为空")
            return
        }
        if (System.currentTimeMillis() - smsSentAt > SmsCodeValidMillis) {
            toaster.show("验证码已过期，请重新获取")
            return
        }
        if (loggingIn) return
        loggingIn = true
        scope.launch {
            try {
                val result = BiliSmsLoginApi.login(
                    tel = tel,
                    cid = BiliDialPrefixes[countryIndex].code,
                    code = code,
                    captchaKey = captchaKey,
                )
                when (result) {
                    BiliSmsLoginApi.LoginResult.Success -> toaster.show("登录成功")
                    is BiliSmsLoginApi.LoginResult.Failed -> toaster.show(result.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                toaster.show(e.message ?: "登录失败，请稍后重试")
            } finally {
                loggingIn = false
            }
        }
    }

    // 未登录时顶栏下方的页签条：跟着顶栏一起折叠并落在模糊层里，登录后整块撤掉。
    val tabBottomContent: (@Composable () -> Unit)? = if (loggedIn) {
        null
    } else {
        {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = TabRowVerticalPadding),
            ) {
                Crossfade(
                    targetState = settings.isGlassStyle,
                    animationSpec = tween(ThemeStyleFadeMillis),
                    label = "loginTabRowStyle",
                ) { glassStyle ->
                    // 点击页签走程序化弹簧动画翻页；选中态跟 targetPage 而不是 currentPage，
                    // 弹簧动画跨页时不会先回到旧位置。
                    val onSelectTab: (Int) -> Unit = { index ->
                        scope.launch { pagerState.springAnimateToPage(index) }
                    }
                    if (glassStyle) {
                        // 柔光玻璃：每个页签一枚玻璃胶囊，材质自动继承顶栏。
                        GlassTabRow(
                            tabs = LoginTabs,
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
                            tabs = LoginTabs,
                            selectedTabIndex = activePage,
                            onTabSelected = onSelectTab,
                            colors = colors,
                        )
                    }
                }
            }
        }
    }

    ScreenScaffold(
        title = "哔哩哔哩账号",
        // 未登录时副标题跟当前页签；登录后只跟登录态，退出中的进度交给按钮自己表达。
        subtitle = if (loggedIn) "已登录" else LoginTabs[activePage],
        // 与官方动态页同款：带页签条的页面固定小标题，模糊常驻。
        compactTitle = true,
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = tabBottomContent,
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

            // 国际冠码选择：只保留中国大陆与港澳台四项，选中后写回手机号输入框的前缀。
            AppDialog(
                show = showCountryPicker,
                title = "选择国际冠码",
                onDismissRequest = { showCountryPicker = false },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    itemsIndexed(BiliDialPrefixes) { index, prefix ->
                        val selected = index == countryIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    countryIndex = index
                                    showCountryPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = prefix.name,
                                modifier = Modifier.weight(1f),
                                color = if (selected) {
                                    MiuixTheme.colorScheme.primary
                                } else {
                                    MiuixTheme.colorScheme.onBackground
                                },
                                fontSize = MiuixTheme.textStyles.body1.fontSize,
                            )
                            Text(
                                text = "+${prefix.code}",
                                color = if (selected) {
                                    MiuixTheme.colorScheme.primary
                                } else {
                                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                                },
                                fontSize = MiuixTheme.textStyles.body1.fontSize,
                            )
                        }
                    }
                }
            }

            // 极验人机验证：发码接口要求验证时弹出，验证通过后带着结果自动重发。
            val challenge = captchaChallenge
            if (challenge != null) {
                GeetestDialog(
                    challenge = challenge,
                    onSuccess = { proof ->
                        captchaChallenge = null
                        toaster.show("验证成功")
                        sendCode(proof)
                    },
                    onFailed = { message ->
                        captchaChallenge = null
                        toaster.show(message)
                    },
                    onDismissRequest = { captchaChallenge = null },
                )
            }
        },
    ) { padding ->
        // 登录前后用淡入淡出交接：扫码 / 短信成功后账号卡淡入，退出登录后表单页淡回。
        AnimatedContent(
            targetState = loggedIn,
            transitionSpec = { FadeEnter togetherWith FadeExit },
            label = "loginContent",
        ) { isLoggedIn ->
            if (isLoggedIn) {
                LoginPageList(padding = padding) {
                    item(key = "account") {
                        AccountCard(
                            userName = BiliAccount.userName,
                            mid = BiliAccount.mid,
                            avatarUrl = BiliAccount.avatar,
                            loggingOut = loggingOut,
                        )
                    }
                    item(key = "logout") {
                        // 「退出登录 / 正在退出…」也做交叉淡化：网络慢时能看到按钮自己在变。
                        AnimatedContent(
                            targetState = loggingOut,
                            transitionSpec = { FadeEnter togetherWith FadeExit },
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
                                colors = ButtonDefaults.buttonColors(contentColor = warningCardContentColor()),
                            ) {
                                Text(
                                    text = if (busy) "正在退出…" else "退出登录",
                                    style = MiuixTheme.textStyles.button,
                                )
                            }
                        }
                    }
                    item(key = "tips") {
                        TipsCard(tips = LoggedInTips)
                    }
                }
            } else {
                // 扫码 / 短信两个子页：点页签走弹簧动画，手指也可以左右滑动切换。
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    // 与全站其它分页一致：设置里关掉「左右滑动切换页面」后只留页签点击，
                    // 程序化翻页不受 userScrollEnabled 影响。
                    userScrollEnabled = settings.pageUserScroll,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        snapAnimationSpec = PagerNavigationSpringSpec,
                    ),
                    key = { it },
                ) { page ->
                    when (page) {
                        // 两个子页的 TipsCard 共用默认外边距（左右 12dp、底部 12dp），
                        // 横滑切换时卡片左右边缘与底边位置不跳；列表底部不再另加留白。
                        0 -> LoginPageList(padding = padding, bottomSpacing = 0.dp) {
                            item(key = "qr") {
                                QrSection(
                                    ticket = ticket,
                                    phase = phase,
                                    onRefresh = { reloadToken += 1 },
                                )
                            }
                            item(key = "tips") {
                                TipsCard(tips = QrTips)
                            }
                        }

                        else -> LoginPageList(padding = padding, bottomSpacing = 0.dp) {
                            item(key = "sms") {
                                SmsSection(
                                    phoneState = phoneState,
                                    codeState = codeState,
                                    country = BiliDialPrefixes[countryIndex],
                                    sendingCode = sendingCode,
                                    cooldown = cooldown,
                                    loggingIn = loggingIn,
                                    onCountryClick = { showCountryPicker = true },
                                    onSendCode = { sendCode() },
                                    onLogin = { loginBySms() },
                                )
                            }
                            item(key = "tips") {
                                TipsCard(tips = SmsTips)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 登录页统一的纵向列表：顶部让出顶栏、底部让出系统导航栏。
 * 已登录的账号页与未登录的两个子页共用，只负责摆放列表项，不关心页面内容。
 * [bottomSpacing] 是系统导航栏安全区之上的额外底部留白：账号页用标准 24dp；
 * 未登录两个子页的底部间距交给 TipsCard 自己的外边距，传 0 即可。
 */
@Composable
private fun LoginPageList(
    padding: PaddingValues,
    bottomSpacing: Dp = 24.dp,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            bottom = padding.calculateBottomPadding() + bottomSpacing,
        ),
        content = content,
    )
}

/**
 * 短信验证码登录表单：手机号（带国际冠码选择）+ 验证码 + 获取验证码 + 登录。
 *
 * 不包卡片、直接放在页面背景上：左右各 12dp，与下方 TipsCard 左右对齐；顶部 20dp。
 * 输入框走弹层输入框同款 [sheetTextFieldColors]，深浅色下都能分出边界。
 * 标题、手机号框、验证码框、登录按钮之间的纵向间距统一 12dp，与下方 TipsCard 等距。
 * 获取验证码按钮与验证码输入框等高，文案变化带来的宽度变化带平滑过渡；
 * 登录按钮与「刷新二维码」同款主色实心。
 */
@Composable
private fun SmsSection(
    phoneState: TextFieldState,
    codeState: TextFieldState,
    country: BiliDialPrefix,
    sendingCode: Boolean,
    cooldown: Int,
    loggingIn: Boolean,
    onCountryClick: () -> Unit,
    onSendCode: () -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 验证码输入框实测高度：获取验证码按钮跟着它等高，字体缩放变化也能对齐。
    var codeFieldHeight by remember { mutableIntStateOf(0) }
    val codeFieldHeightDp = with(LocalDensity.current) { codeFieldHeight.toDp() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 20.dp, bottom = 12.dp),
    ) {
        Text(
            text = "使用手机短信验证码登录",
            modifier = Modifier.fillMaxWidth(),
            color = MiuixTheme.colorScheme.onBackground,
            fontSize = MiuixTheme.textStyles.headline1.fontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        // 以下所有纵向间距统一 12dp：标题 → 手机号框 → 验证码框 → 登录按钮 → TipsCard → 页面底。
        Spacer(modifier = Modifier.size(12.dp))
        TextField(
            state = phoneState,
            modifier = Modifier.fillMaxWidth(),
            colors = sheetTextFieldColors(),
            label = "手机号",
            useLabelAsPlaceholder = true,
            inputTransformation = PhoneDigitsOnly,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            lineLimits = TextFieldLineLimits.SingleLine,
            leadingIcon = {
                // 国际冠码：点击换成别的国家 / 地区，右侧箭头朝下暗示可展开。
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onCountryClick)
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "+${country.code}",
                        color = MiuixTheme.colorScheme.onBackground,
                        fontSize = MiuixTheme.textStyles.body1.fontSize,
                    )
                    Icon(
                        imageVector = MiuixIcons.Basic.ArrowRight,
                        contentDescription = "选择国际冠码",
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .size(16.dp)
                            .rotate(90f),
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            },
            trailingIcon = {
                // 有内容时才显示清空按钮，避免空输入框右侧挂一个没用的叉。
                if (phoneState.text.isNotEmpty()) {
                    Icon(
                        imageVector = MiuixIcons.Basic.Close,
                        contentDescription = "清空手机号",
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(CircleShape)
                            .clickable { phoneState.setTextAndPlaceCursorAtEnd("") }
                            .padding(8.dp)
                            .size(18.dp),
                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            },
        )
        Spacer(modifier = Modifier.size(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                state = codeState,
                modifier = Modifier
                    .weight(1f)
                    .onSizeChanged { codeFieldHeight = it.height },
                colors = sheetTextFieldColors(),
                label = "验证码",
                useLabelAsPlaceholder = true,
                inputTransformation = PhoneDigitsOnly,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            Spacer(modifier = Modifier.size(8.dp))
            TextButton(
                text = when {
                    sendingCode -> "发送中…"
                    cooldown > 0 -> "等待${cooldown}秒"
                    else -> "获取验证码"
                },
                onClick = onSendCode,
                enabled = !sendingCode && cooldown <= 0,
                colors = ButtonDefaults.textButtonColorsPrimary(),
                modifier = Modifier
                    // 高度跟验证码输入框对齐；首帧量到高度之前先按按钮自身高度占位。
                    .then(if (codeFieldHeight > 0) Modifier.height(codeFieldHeightDp) else Modifier)
                    // 文案变化（获取验证码 / 发送中… / 等待N秒）时宽度平滑过渡，高度固定只动宽度。
                    .then(
                        if (codeFieldHeight > 0) {
                            Modifier.animateContentSize(animationSpec = tween(RevealMillis))
                        } else {
                            Modifier
                        },
                    ),
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Button(
            onClick = onLogin,
            enabled = !loggingIn,
            modifier = Modifier.fillMaxWidth(),
            // 与「刷新二维码」同款配色：主色实心底 + onPrimary 文字。
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(
                text = if (loggingIn) "正在登录…" else "登录",
                style = MiuixTheme.textStyles.button,
            )
        }
    }
}

/**
 * 二维码区：白底码块 + 状态文案；过期与失败时提示层浮在淡化的码块上，
 * 刷新入口统一是码块下方的按钮，码本身不接点击。
 *
 * 二维码 / 转圈 / 过期提示三层各自独立进出，切换时交叉淡化：刷新时旧码淡出、
 * 转圈淡入，拿到新码再反着来，中间不会闪成空白。
 *
 * 刷新按钮常驻在码块下方：刷新期间只是禁用而不是隐藏，按钮位置不会跳，
 * 也避免连续点击一次发多张码。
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
        QrCodeBox(ticket = ticket, phase = phase, stale = stale, qrAlpha = qrAlpha)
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
        // 刷新期间禁用而不是隐藏：按钮位置不跳，也避免重复点击再发一张码。
        TextButton(
            text = "刷新二维码",
            onClick = onRefresh,
            enabled = phase != QrPhase.Loading,
            // 与白底码块同宽：二维码和它的刷新入口读作一个整体。
            modifier = Modifier
                .width(QrBoxSize)
                .padding(top = 4.dp),
            colors = ButtonDefaults.textButtonColorsPrimary(),
        )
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
            )
        }
    }
}

/** 白底码块上的提示：只说明当前为什么没有码，刷新统一走下方按钮。 */
@Composable
private fun QrHint(title: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            color = QrInk,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 状态文案：过期时引导点下方常驻的刷新按钮；失败原因直接用异常里带回的文案。 */
private fun statusText(phase: QrPhase): String = when (phase) {
    QrPhase.Loading -> "正在生成二维码"
    QrPhase.Waiting -> "请使用哔哩哔哩手机客户端扫码"
    QrPhase.Scanned -> "已扫码，请在手机上确认登录"
    QrPhase.Expired -> "二维码已过期，点击下方按钮刷新"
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
