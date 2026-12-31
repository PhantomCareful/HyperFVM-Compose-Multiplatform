package com.careful.hyperfvm.compose.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.cardanim.CardAnimGenerateController
import com.careful.hyperfvm.compose.data.cardanim.CardAnimGenerateState
import com.careful.hyperfvm.compose.data.cardanim.CardAnimations
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.settings.CardFormImageMode
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.LocalUpdateSettings
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.platform.rememberBiometricGate
import com.careful.hyperfvm.compose.platform.rememberNotificationPermissionRequester
import com.careful.hyperfvm.compose.platform.supportsPredictiveBackToggle
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.nav.transition.NavTransitionCorners
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import top.yukonga.miuix.kmp.preference.ArrowPreference
import com.careful.hyperfvm.compose.ui.AppDropdownPreference
import com.careful.hyperfvm.compose.ui.sheetTextFieldColors
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val PagerGestureOptions = listOf("默认", "跨轴拦截")
/** 下标与 [com.careful.hyperfvm.compose.data.settings.CloseAction] 对应。 */
private val CloseActionOptions = listOf("最小化至托盘", "直接退出")
/** 下标与 [com.careful.hyperfvm.compose.data.settings.CardFormImageMode] 对应。 */
private val CardFormImageModeOptions = listOf("静态图", "动态图")
/** 下标与 [com.careful.hyperfvm.compose.data.settings.CardFormCanvasMode] 对应。 */
private val CardFormCanvasModeOptions = listOf("固定尺寸", "自适应")
/** 下标与 [com.careful.hyperfvm.compose.data.settings.CardCatalogOrderMode] 对应。 */
private val CardCatalogOrderModeOptions = listOf("按拼音顺序", "按数据表类别顺序")
/** 下标与 [com.careful.hyperfvm.compose.data.settings.CardServiceSheetHeightMode] 对应。 */
private val CardServiceSheetHeightModeOptions = listOf("半屏显示", "全屏显示")

/** 缩放输入的过滤：只放行纯数字，留空是合法中间态；粘贴进来的其它字符整段回退。 */
internal val ScaleDigitsOnly = InputTransformation {
    if (asCharSequence().any { !it.isDigit() }) revertAllChanges()
}

/** 转场样式名称，下标与 [com.careful.hyperfvm.compose.data.settings.AppSettings.navTransitionStyle] 对应。 */
internal val NavTransitionStyleNames = listOf("默认", "安卓原生", "一镜到底")

/**
 * 设置页。主题相关项收在二级页 [com.careful.hyperfvm.compose.screen.settings.ThemeSettingsScreen]，
 * 这里只留入口与展示类设置（转场、缩放）。
 */
@Composable
fun SettingsScreen(outerPadding: PaddingValues) {
    val settings = LocalAppSettings.current
    val update = LocalUpdateSettings.current
    val navigator = LocalNavigator.current
    // 验证能力两端都有（Android 是指纹 / 锁屏密码，Windows 是 Hello）；
    // 桌面端探测是异步的，拿到能力之前安全分组先不画。
    val biometricGate = rememberBiometricGate()
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val cacheScope = rememberCoroutineScope()
    // 弹窗状态提到列表外面，才能保证列表项被回收时弹窗不被一起销毁。
    var showScaleDialog by remember { mutableStateOf(false) }
    var animCacheBytes by remember { mutableStateOf<Long?>(null) }
    var showClearAnimCacheDialog by remember { mutableStateOf(false) }
    var showGenerateAllConfirm by remember { mutableStateOf(false) }
    val requestNotificationPermission = rememberNotificationPermissionRequester()
    val generateState by CardAnimGenerateController.state.collectAsState()
    // 结果清空（点「好的」）后 AppDialog 还要播退场动画：保留最后一次非空闲快照，退场时内容不闪回生成中。
    var lastGenerateState by remember { mutableStateOf(CardAnimGenerateState()) }
    if (generateState.phase != CardAnimGenerateState.Phase.Idle) lastGenerateState = generateState
    val generateVisible = generateState.phase != CardAnimGenerateState.Phase.Idle
    LaunchedEffect(env) {
        animCacheBytes = CardAnimations.cacheSizeBytes(env)
    }
    LaunchedEffect(generateState.phase) {
        if (generateState.phase == CardAnimGenerateState.Phase.Done) {
            animCacheBytes = generateState.cacheBytes
        }
    }
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    // 模糊带与按钮浮起按列表真实位置现算：宽屏没有大标题、带由「内容压住顶栏」
    // 开关驱动，必须绕开 miuix 在回滚手势结束时清零的 contentOffset。
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )

    ScreenScaffold(
        title = "设置",
        outerPadding = outerPadding,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
    ) { padding ->
        LazyColumn(
            // 铺满内容区：少数机型上列表不足一屏时，空白处的手势也要能进列表。
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = padding,
        ) {
            // 窗口行为是桌面端专属：Android 没有「点关闭按钮」这个动作。
            if (isDesktopPlatform) {
                item(key = "closeAction") {
                    AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(top = 12.dp, bottom = 12.dp)) {
                        AppDropdownPreference(
                            title = "关闭软件时",
                            summary = "点窗口右上角关闭按钮时的行为",
                            items = CloseActionOptions,
                            selectedIndex = settings.closeAction,
                            onSelectedIndexChange = { index -> update { it.copy(closeAction = index) } },
                        )
                    }
                }
            }

            // 授权检查（通知/安装/受支持链接/剪贴板）是 Android 专属，桌面端没有这些系统入口。
            if (!isDesktopPlatform) {
                item(key = "permission") {
                    AppCard(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .padding(top = 12.dp, bottom = 12.dp)
                            // AppCard 用 miuix 默认的 16dp 圆角，源也跟着用 16dp。
                            .navExpansionSource(Route.Permission, cornerRadius = CardDefaults.CornerRadius),
                    ) {
                        ArrowPreference(
                            title = "授权检查",
                            summary = "授予必要的权限以使用App的完整功能",
                            onClick = { navigator.push(Route.Permission) },
                        )
                    }
                }
            }

            item(key = "appearance") {
                SmallTitle("主题")
                // 只有第一行「主题设置」会跳转，其余两行是就地设置项：一镜到底的源挂在行本身，
                // 不把整张卡当锚点。首行的上两角与卡片圆角一致，下两角是与下行拼接的直边。
                AppCard(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                ) {
                    ArrowPreference(
                        title = "主题设置",
                        // 静态描述，不跟当前配色联动：入口只说明里面有什么。
                        summary = "主题配色、主题风格、底栏样式等",
                        modifier = Modifier.navExpansionSource(
                            route = Route.ThemeSettings,
                            cornerRadius = CardDefaults.CornerRadius,
                            corners = NavTransitionCorners(
                                CardDefaults.CornerRadius,
                                CardDefaults.CornerRadius,
                                0.dp,
                                0.dp,
                            ),
                            containerColor = MiuixTheme.colorScheme.surfaceContainer,
                        ),
                        onClick = { navigator.push(Route.ThemeSettings) },
                    )
                    AppDropdownPreference(
                        title = "转场样式",
                        summary = "页面切换时的动画",
                        items = NavTransitionStyleNames,
                        selectedIndex = settings.navTransitionStyle,
                        onSelectedIndexChange = { index -> update { it.copy(navTransitionStyle = index) } },
                    )
                    // 拖动期间只改本地状态，松手才落盘：密度一变整棵树都要重新解析 dp，
                    // 每移动一像素就重组一次会明显掉帧。
                    var scaleValue by remember(settings.uiScale) { mutableFloatStateOf(settings.uiScale) }
                    SliderPreference(
                        title = "界面缩放",
                        summary = "调整全局显示比例",
                        value = scaleValue,
                        onValueChange = { scaleValue = it },
                        onValueChangeFinished = { update { it.copy(uiScale = scaleValue) } },
                        valueText = "${(scaleValue * 100).roundToInt()}%",
                        valueRange = 0.8f..1.1f,
                        showKeyPoints = true,
                        keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                        magnetThreshold = 0.01f,
                        hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                        // 行末尾出现箭头，点击后弹出精确输入框。
                        onClick = { showScaleDialog = true },
                        holdDownState = showScaleDialog,
                    )
                }
            }

            // 交互分组是触屏专属：桌面端没有触感反馈，翻页手势也用不到这几项，整块隐藏。
            if (!isDesktopPlatform) {
                item(key = "interaction") {
                    SmallTitle("交互")
                    AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        SwitchPreference(
                            title = "滑动到底振动",
                            summary = "列表滑到两端时给一次触感反馈",
                            checked = settings.scrollEndHaptic,
                            onCheckedChange = { enabled -> update { it.copy(scrollEndHaptic = enabled) } },
                        )
                        SwitchPreference(
                            title = "允许横滑返回",
                            summary = "可以通过横向滑动返回上一个界面",
                            checked = settings.slideBackEnabled,
                            onCheckedChange = { enabled -> update { it.copy(slideBackEnabled = enabled) } },
                        )
                        // 预见式返回要 Android 14+ 才能运行时开关：更早的系统没有这个特性，整项隐藏。
                        if (supportsPredictiveBackToggle) {
                            SwitchPreference(
                                title = "预见式返回动画",
                                summary = "界面转场将和返回手势同时进行，部分设备可能会出现转场动画异常的情况，请按需启用",
                                checked = settings.predictiveBack,
                                onCheckedChange = { enabled -> update { it.copy(predictiveBack = enabled) } },
                            )
                        }
                        SwitchPreference(
                            title = "允许左右滑动切换页面",
                            summary = "在主界面和带有分类标签的界面可以通过左右滑动来切换页面",
                            checked = settings.pageUserScroll,
                            onCheckedChange = { enabled -> update { it.copy(pageUserScroll = enabled) } },
                        )
                        AnimatedVisibility(visible = settings.pageUserScroll) {
                            AppDropdownPreference(
                                title = "切换手势模式",
                                summary = "左右滑动切换页面的接管方式",
                                items = PagerGestureOptions,
                                selectedIndex = settings.pagerInterceptionMode,
                                onSelectedIndexChange = { index -> update { it.copy(pagerInterceptionMode = index) } },
                            )
                        }
                    }
                }
            }

            item(key = "cardDatabase") {
                SmallTitle("防御卡全能数据库")
                // 目录排序偏好、翻页功能与售后服务显示高度同为目录 / 布局类偏好，与下面只影响卡片大图的设置分开放。
                AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                    AppDropdownPreference(
                        title = "目录排序偏好",
                        items = CardCatalogOrderModeOptions,
                        selectedIndex = settings.cardCatalogOrderMode,
                        onSelectedIndexChange = { index -> update { it.copy(cardCatalogOrderMode = index) } },
                    )
                    SwitchPreference(
                        title = "启用翻页功能",
                        summary = "在底栏区域添加两个按钮用于快捷浏览上/下一张防御卡的数据详情页",
                        checked = settings.cardPagingEnabled,
                        onCheckedChange = { enabled -> update { it.copy(cardPagingEnabled = enabled) } },
                    )
                    AppDropdownPreference(
                        title = "售后服务显示高度",
                        items = CardServiceSheetHeightModeOptions,
                        selectedIndex = settings.cardServiceSheetHeightMode,
                        onSelectedIndexChange = { index -> update { it.copy(cardServiceSheetHeightMode = index) } },
                    )
                }
                AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                    AppDropdownPreference(
                        title = "防御卡形象展示偏好",
                        items = CardFormImageModeOptions,
                        selectedIndex = settings.cardFormImageMode,
                        onSelectedIndexChange = { index -> update { it.copy(cardFormImageMode = index) } },
                    )
                    // 仅动态图才有画布尺寸可选：静态图固定是 200×175。
                    AnimatedVisibility(visible = settings.cardFormImageMode == CardFormImageMode.Animated) {
                        AppDropdownPreference(
                            title = "画布尺寸偏好",
                            items = CardFormCanvasModeOptions,
                            selectedIndex = settings.cardFormCanvasMode,
                            onSelectedIndexChange = { index -> update { it.copy(cardFormCanvasMode = index) } },
                        )
                    }
                    ArrowPreference(
                        title = "立即生成全部动态图",
                        summary = "默认为查看某张卡片时才加载对应的动态图，加载会消耗网络流量且需要等待。立即生成全部动态图可以提前加载好全部资源，提高使用体验，但会占用大量存储空间",
                        onClick = { showGenerateAllConfirm = true },
                    )
                    ArrowPreference(
                        title = "清理动态图缓存",
                        summary = when (val bytes = animCacheBytes) {
                            null -> "正在统计占用"
                            0L -> "暂无缓存"
                            else -> "当前占用 ${formatCacheSize(bytes)}"
                        },
                        onClick = { showClearAnimCacheDialog = true },
                    )
                }
            }

            // 安全分组放在最底部：它只管温馨礼包这一处，不是全局行为。
            // Android 恒显示（不可用时就地说明原因）；桌面端只有 Hello 真的可用时才出现。
            if (!isDesktopPlatform || biometricGate.available) {
                item(key = "security") {
                    SmallTitle("安全")
                    AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        SwitchPreference(
                            title = "保护锁",
                            // 两端的验证手段叫法不同（Android 是指纹或锁屏密码，
                            // Windows 是 Hello），让实现自己报名字，界面不按平台分支。
                            summary = if (biometricGate.available) {
                                "管理温馨礼包链接时将通过${biometricGate.credentialName}验证您的身份"
                            } else {
                                "当前设备不支持，请先在系统设置里配置${biometricGate.credentialName}"
                            },
                            checked = settings.contentBiometricAuth,
                            enabled = biometricGate.available,
                            // 开与关都要先验身份：关掉保护锁本身就是一次降低安全性的操作。
                            // 取消或验证失败时不动设置，开关也就停在原位。
                            onCheckedChange = { enabled ->
                                biometricGate.request(
                                    title = "保护锁",
                                    subtitle = if (enabled) {
                                        "验证您的身份以开启保护锁"
                                    } else {
                                        "验证您的身份以关闭保护锁"
                                    },
                                ) { passed ->
                                    if (passed) update { it.copy(contentBiometricAuth = enabled) }
                                }
                            },
                        )
                    }
                }
            }

            item(key = "about") {
                AppCard(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        // AppCard 用 miuix 默认的 16dp 圆角，源也跟着用 16dp。
                        .navExpansionSource(Route.About, cornerRadius = CardDefaults.CornerRadius),
                ) {
                    ArrowPreference(
                        title = "关于HyperFVM",
                        onClick = { navigator.push(Route.About) },
                    )
                }
            }

            item(key = "bottomSpacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        ScaleDialog(
            show = showScaleDialog,
            currentScale = settings.uiScale,
            onScaleChange = { value -> update { it.copy(uiScale = value) } },
            onDismissRequest = { showScaleDialog = false },
        )

        GenerateAllConfirmDialog(
            show = showGenerateAllConfirm,
            onDismissRequest = { showGenerateAllConfirm = false },
            onConfirm = {
                showGenerateAllConfirm = false
                // 桌面端是空实现，不会弹任何东西。
                requestNotificationPermission()
                cacheScope.launch {
                    val formIds = withContext(Dispatchers.Default) {
                        CardLibrary.cards.flatMap { it.forms }.map { it.image }.distinct()
                    }
                    CardAnimGenerateController.start(env, formIds)
                }
            },
        )

        GenerateAllProgressDialog(
            show = generateVisible,
            state = lastGenerateState,
            onAcknowledge = { CardAnimGenerateController.clearResult() },
        )

        ClearAnimCacheDialog(
            show = showClearAnimCacheDialog,
            onDismissRequest = { showClearAnimCacheDialog = false },
            onConfirm = {
                showClearAnimCacheDialog = false
                cacheScope.launch {
                    CardAnimations.clearCache(env)
                    animCacheBytes = 0L
                    toaster.show("缓存清理完毕")
                }
            },
        )
    }
}

/** 清空动图帧缓存的确认框：删除后需要重新下载生成，先问一句。 */
@Composable
private fun ClearAnimCacheDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    AppDialog(
        show = show,
        title = "清理动态图缓存",
        summary = "将删除全部已缓存的动态图，再次查看时需重新获取生成",
        onDismissRequest = onDismissRequest,
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween) {
            AppDialogButton(
                text = "取消",
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(20.dp))
            AppDialogButton(
                text = "清除",
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                role = AppDialogButtonRole.Primary,
            )
        }
    }
}

/** 立即生成全部动态图的确认框：会暂停使用 App 且占用大量存储空间，先问一句。 */
@Composable
private fun GenerateAllConfirmDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    AppDialog(
        show = show,
        title = "立即生成全部动态图",
        summary = "生成过程中将暂停使用App，设备温度可能会升高。此功能将占用大量存储空间，请按需使用。",
        onDismissRequest = onDismissRequest,
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween) {
            AppDialogButton(
                text = "取消",
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(20.dp))
            AppDialogButton(
                text = "确定",
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                role = AppDialogButtonRole.Primary,
            )
        }
    }
}

/**
 * 批量生成动态图的进度 / 完成弹窗：任务进行期间不可关闭（返回键、点遮罩都无效），
 * 完成后展示全部动态图的总占用空间，点「好的」才能收起。
 */
@Composable
private fun GenerateAllProgressDialog(
    show: Boolean,
    state: CardAnimGenerateState,
    onAcknowledge: () -> Unit,
) {
    val done = state.phase == CardAnimGenerateState.Phase.Done
    AppDialog(
        show = show,
        title = if (done) "生成完成" else "生成中",
        // 生成过程不允许中途退出：空实现会吃掉返回键与遮罩点击。
        onDismissRequest = {},
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (done) {
                val success = (state.total - state.failedCount).coerceAtLeast(0)
                Text(
                    text = "成功${success}张，失败${state.failedCount}张\n" +
                        "所有动态图共占用${formatGigabytes(state.cacheBytes)}GB存储空间",
                    modifier = Modifier.fillMaxWidth(),
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                AppDialogButton(
                    text = "好的",
                    onClick = onAcknowledge,
                    modifier = Modifier.fillMaxWidth(),
                    role = AppDialogButtonRole.Primary,
                )
            } else {
                val progress = if (state.total > 0) state.completed.toFloat() / state.total else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "已完成：${state.completed}/${state.total}",
                    modifier = Modifier.fillMaxWidth(),
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** 字节数的简短展示：只保留一位小数，超过 1 GB 时换成 GB。 */
private fun formatCacheSize(bytes: Long): String {
    if (bytes <= 0) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024) {
        String.format(Locale.CHINA, "%.1f GB", mb / 1024)
    } else {
        String.format(Locale.CHINA, "%.1f MB", mb)
    }
}

/** 动图缓存总量按 GB 展示（保留两位小数），拼进「共占用XXGB存储空间」。 */
private fun formatGigabytes(bytes: Long): String {
    val gb = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0 * 1024.0)
    return String.format(Locale.CHINA, "%.2f", gb)
}

/**
 * 界面缩放的精确输入框。
 *
 * 滑块只能拖个大概，想调 93% 这种值就靠它；取值范围与滑块保持一致（80% - 110%），
 * 超界取边界值，输入框留空或乱填时回退到当前值。
 */
@Composable
internal fun ScaleDialog(
    show: Boolean,
    currentScale: Float,
    onScaleChange: (Float) -> Unit,
    onDismissRequest: () -> Unit,
) {
    AppDialog(
        show = show,
        title = "界面缩放",
        summary = "80% - 110%",
        onDismissRequest = onDismissRequest,
    ) {
        // 按 show 重置：每次打开都从当前缩放值重新填，不会留下上一次没提交的半截输入。
        val textState = rememberTextFieldState((currentScale * 100).roundToInt().toString())
        LaunchedEffect(show) {
            if (show) textState.setTextAndPlaceCursorAtEnd((currentScale * 100).roundToInt().toString())
        }
        TextField(
            state = textState,
            modifier = Modifier.padding(bottom = 16.dp),
            // 弹层里的输入框与内容卡同一套配色（柔光玻璃下是半透明的玻璃填充）。
            colors = sheetTextFieldColors(),
            lineLimits = TextFieldLineLimits.SingleLine,
            // 只接受纯数字；留空是合法中间态，用户得先把旧值删掉再输。
            inputTransformation = ScaleDigitsOnly,
            trailingIcon = {
                Text(
                    text = "%",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                )
            },
        )
        Row(horizontalArrangement = Arrangement.SpaceBetween) {
            AppDialogButton(
                text = "取消",
                onClick = onDismissRequest,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(20.dp))
            AppDialogButton(
                text = "确定",
                onClick = {
                    val percent = textState.text.toString().toIntOrNull()?.coerceIn(80, 110)
                        ?: (currentScale * 100).roundToInt()
                    onScaleChange(percent / 100f)
                    onDismissRequest()
                },
                modifier = Modifier.weight(1f),
                role = AppDialogButtonRole.Primary,
            )
        }
    }
}
