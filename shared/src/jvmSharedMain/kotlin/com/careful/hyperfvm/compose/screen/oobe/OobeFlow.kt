package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.careful.hyperfvm.compose.data.datapack.DataPackRepository
import com.careful.hyperfvm.compose.data.datapack.DataPackState
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.supportsExpansionTransition
import com.careful.hyperfvm.compose.screen.datapack.DataPackSetupScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** OOBE 的展示步骤：欢迎 → 介绍 →（权限，仅 Android）→ 主题 → 数据包（一切就绪也在这一页）。 */
private enum class OobeStep { Welcome, Introduction, Permission, Theme, DataPack }

/** 一次「一镜到底」展开：从 [source]（按钮在根坐标里的矩形）展开到 [targetIndex] 步骤。 */
private data class OobeExpandSpec(val targetIndex: Int, val source: Rect)

/** 一次反向「一镜到底」收缩：从 [fromIndex] 整页收回到 [source]（欢迎页圆钮的矩形）。 */
private data class OobeCollapseSpec(val fromIndex: Int, val source: Rect)

/**
 * 首次启动引导（OOBE）流程。
 *
 * 顺序：欢迎 → 软件介绍 →（权限，仅 Android）→ 主题 → 数据包。最后一页直接复用
 * [DataPackSetupScreen]，不再另做结束页：终态「一切就绪~」与按钮「开启新世界」都留在该页上，
 * 点按钮带上按钮矩形回调 [onFinished]，由宿主按全局转场样式把主界面接上来。
 *
 * 数据包页按启动时的预检结果（[packDecision]）分流：
 * - 完全首次进入（本地没装包）：引导完成后走「初次见面 → 下载数据包 → 数据准备中 → 一切就绪」；
 * - 旧版本升级且云端有新包：与完全首次进入完全一致（`forceFirstDownload` 按初次见面呈现）；
 * - 旧版本升级且本地已是最新：不再跳过，直接停在仓库 Ready 态，即「一切就绪」一屏。
 *
 * 步骤下标用 [rememberSaveable] 保存：旋转、字号等配置变更重建后停在原步骤；
 * [welcomeIntroPlayed] 记录欢迎页入场动画是否播过，返回欢迎页时直接显示终态。
 * 欢迎页点圆钮后用 [OobeExpandReveal] 从按钮矩形一镜到底展开介绍页（展开结束才推进
 * [index]）；介绍页返回欢迎页时反向收缩回圆钮（覆盖层收缩结束再露底下的欢迎页终态，
 * 底下那层 AnimatedContent 不播滑动）；其余页面从右滑入、旧页面轻微左移淡出，返回时反向。
 */
@Composable
fun OobeFlow(
    onDownload: () -> Unit,
    onFinished: (Rect) -> Unit,
) {
    val env = LocalAppEnv.current
    val steps = remember(env) {
        buildList {
            add(OobeStep.Welcome)
            add(OobeStep.Introduction)
            if (env.capabilities.systemPermissions) add(OobeStep.Permission)
            add(OobeStep.Theme)
            add(OobeStep.DataPack)
        }
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    val safeIndex = index.coerceIn(0, steps.lastIndex)
    // 去重后的布尔流：只在下载 / 准备开始与结束时变化，不跟着进度字节重组整页。
    val packRunning by DataPackRepository.running.collectAsState(initial = false)
    // 仓库是否 Ready 的布尔流：同样先收敛成布尔值再去重，避免下载进度逐块重组流程页。
    val packReadyFlow = remember {
        DataPackRepository.state.map { it is DataPackState.Ready }.distinctUntilChanged()
    }
    val packReady by packReadyFlow.collectAsState(
        initial = DataPackRepository.state.value is DataPackState.Ready,
    )
    var welcomeIntroPlayed by rememberSaveable { mutableStateOf(false) }
    // 数据包是否需要下载：null 预检中，true 需要（没装包或云端有新版本），false 本地已是最新。
    var packDecision by remember(env) { mutableStateOf<Boolean?>(null) }
    // 本次 OOBE 是否已点过下载：升级场景本地旧包一开始就是 Ready，
    // 必须等用户点过下载并重新回到 Ready 才算走到「一切就绪」终态。
    var packDownloadStarted by remember { mutableStateOf(false) }
    // 数据包页是否已到终态「一切就绪」：预检结论是不需要下载时仓库 Ready 即终态；
    // 需要下载时必须点过下载再回到 Ready（刚点下按钮时也先按终态锁住返回，避免误触）。
    val packReadyFinal = packReady && (packDecision == false || packDownloadStarted)
    // 进行中的一镜到底展开；展开期间垫在某一步上，结束后才真正推进 index。
    var expand by remember { mutableStateOf<OobeExpandSpec?>(null) }
    // 进行中的反向一镜到底收缩（介绍页返回欢迎页）；底层 AnimatedContent 已切到欢迎页终态。
    var collapse by remember { mutableStateOf<OobeCollapseSpec?>(null) }
    // 欢迎页圆钮在根坐标里的矩形：介绍页返回时作为反向一镜到底的收缩终点。
    var welcomeRevealRect by remember { mutableStateOf<Rect?>(null) }
    // 一镜到底结束推进 index 时抑制 AnimatedContent 的滑动转场（下一帧复位）。
    var skipAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(env) {
        val installed = withContext(Dispatchers.IO) { DataPackRepository.isInstalled(env) }
        packDecision = if (!installed) {
            true
        } else {
            try {
                withContext(Dispatchers.IO) { DataPackRepository.hasNewVersion(env) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 查不到云端版本时按「本地已最新」处理，不把已装包的用户拖回下载页；
                // 主界面仪表盘仍有数据包更新提示卡可手动更新。
                false
            }
        }
    }

    // 点「立即下载 / 点击重试」时先记下已开始下载，再交给宿主的仓库下载协程。
    val startPackDownload: () -> Unit = {
        packDownloadStarted = true
        onDownload()
    }
    val goNext = {
        if (safeIndex < steps.lastIndex) index = safeIndex + 1
    }
    val goBack = {
        if (safeIndex > 0 && expand == null && collapse == null) {
            val previous = safeIndex - 1
            val rect = welcomeRevealRect
            // 介绍页返回欢迎页：有圆钮矩形且设备支持一镜到底时反向收缩回按钮，
            // 底层 AnimatedContent 无动画切到欢迎页（入场已播过，直接是终态）；否则普通返回。
            if (steps[safeIndex] == OobeStep.Introduction &&
                steps[previous] == OobeStep.Welcome &&
                rect != null && !rect.isEmpty &&
                supportsExpansionTransition
            ) {
                collapse = OobeCollapseSpec(fromIndex = safeIndex, source = rect)
                skipAnimation = true
                index = previous
            } else {
                index = previous
            }
        }
    }
    // 欢迎页圆钮：支持时从按钮矩形做一镜到底展开，否则退回普通前进；记住矩形供反向收缩用。
    val welcomeNext: (Rect) -> Unit = { rect ->
        if (safeIndex < steps.lastIndex && expand == null && collapse == null) {
            if (!rect.isEmpty) welcomeRevealRect = rect
            if (supportsExpansionTransition && !rect.isEmpty) {
                expand = OobeExpandSpec(safeIndex + 1, rect)
            } else {
                index = safeIndex + 1
            }
        }
    }
    // 流程页与两处一镜到底覆盖层共用同一份步骤分发，保证三处内容完全一致。
    val stepContent: @Composable (OobeStep, Boolean, () -> Unit) -> Unit = { step, played, introStarted ->
        OobeStepContent(
            step = step,
            welcomeIntroPlayed = played,
            onIntroStarted = introStarted,
            onWelcomeNext = welcomeNext,
            onBack = goBack,
            onNext = goNext,
            onDownload = startPackDownload,
            onEnter = onFinished,
            packDecision = packDecision,
        )
    }

    // 整个 OOBE 期间截获系统返回：欢迎页不回退（不退出 App）；数据包页在下载 / 准备期间
    // 与「一切就绪」终态也不回退（与更新页同一口径），其余情况返回上一步。
    // 数据包页本身不放返回按钮，只由系统返回沿这套语义回退。
    val navigationEventState = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = navigationEventState,
        isBackEnabled = true,
        onBackCompleted = {
            when (steps[safeIndex]) {
                OobeStep.Welcome -> Unit
                OobeStep.DataPack -> if (!packRunning && !packReadyFinal) goBack()
                else -> goBack()
            }
        },
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = safeIndex,
            transitionSpec = {
                if (skipAnimation) {
                    (EnterTransition.None togetherWith ExitTransition.None).apply { targetContentZIndex = 1f }
                } else {
                    val forward = targetState > initialState
                    if (forward) {
                        (slideInHorizontally(tween(durationMillis = 300, easing = FastOutSlowInEasing)) { it / 4 } +
                            fadeIn(tween(durationMillis = 300, delayMillis = 60))) togetherWith
                            (slideOutHorizontally(tween(durationMillis = 300, easing = FastOutSlowInEasing)) { -it / 8 } +
                                fadeOut(tween(durationMillis = 200)))
                    } else {
                        (slideInHorizontally(tween(durationMillis = 300, easing = FastOutSlowInEasing)) { -it / 4 } +
                            fadeIn(tween(durationMillis = 300, delayMillis = 60))) togetherWith
                            (slideOutHorizontally(tween(durationMillis = 300, easing = FastOutSlowInEasing)) { it / 8 } +
                                fadeOut(tween(durationMillis = 200)))
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            label = "oobeSteps",
        ) { targetIndex ->
            stepContent(steps[targetIndex], welcomeIntroPlayed) { welcomeIntroPlayed = true }
        }
        // 一镜到底展开层：盖在旧页面上从按钮矩形长出目标页；结束后卸掉覆盖层并无动画推进 index。
        expand?.let { spec ->
            OobeExpandReveal(
                source = spec.source,
                containerColor = MiuixTheme.colorScheme.surface,
                onFinished = {
                    skipAnimation = true
                    index = spec.targetIndex
                    expand = null
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                stepContent(steps[spec.targetIndex], true) {}
            }
        }
        // 反向一镜到底收缩层：盖着介绍页副本收回圆钮，底层 AnimatedContent 已无动画切到欢迎页终态。
        collapse?.let { spec ->
            OobeExpandReveal(
                source = spec.source,
                containerColor = MiuixTheme.colorScheme.surface,
                onFinished = { collapse = null },
                modifier = Modifier.fillMaxSize(),
                collapse = true,
            ) {
                stepContent(steps[spec.fromIndex], true) {}
            }
        }
    }
    // 转场跳过标记只用一帧：等 AnimatedContent 完成无动画换页后复位，后续翻页恢复滑动。
    LaunchedEffect(safeIndex) {
        if (skipAnimation) {
            withFrameNanos { }
            skipAnimation = false
        }
    }
}

/** 按步骤分发页面：流程页与一镜到底覆盖层共用同一份分发，保证两处内容完全一致。 */
@Composable
private fun OobeStepContent(
    step: OobeStep,
    welcomeIntroPlayed: Boolean,
    onIntroStarted: () -> Unit,
    onWelcomeNext: (Rect) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onDownload: () -> Unit,
    onEnter: (Rect) -> Unit,
    packDecision: Boolean?,
) {
    when (step) {
        OobeStep.Welcome -> OobeWelcomeScreen(
            playIntro = !welcomeIntroPlayed,
            onIntroStarted = onIntroStarted,
            onNext = onWelcomeNext,
        )
        OobeStep.Introduction -> OobeIntroductionScreen(onBack = onBack, onNext = onNext)
        OobeStep.Permission -> OobePermissionPage(onBack = onBack, onNext = onNext)
        OobeStep.Theme -> OobeThemePage(onBack = onBack, onNext = onNext)
        OobeStep.DataPack -> OobeDataPackPage(
            packDecision = packDecision,
            onDownload = onDownload,
            onEnter = onEnter,
        )
    }
}

/**
 * OOBE 里的数据包页：全部交给 [DataPackSetupScreen]。
 *
 * 页面直接复用数据包更新界面，「初次见面 / 下载数据包 / 数据准备中 / 一切就绪~」
 * 都是它的阶段；终态「一切就绪~」与「开启新世界」按钮也留在本页，点按钮带上按钮矩形
 * 回调 [onEnter]，由宿主按全局转场样式接上主界面。
 *
 * [packDecision] 三态：null 预检中（显示「正在检查」等结果）；true 需要下载
 * （`forceFirstDownload = true`：旧包升级且云端有新包也按「初次见面」呈现，
 * 点下载后走同一条下载 / 准备流程）；false 本地已是最新（按仓库 Ready 直接停在
 * 「一切就绪」）。下载 / 准备期间以及终态都靠系统返回语义拦住，页面上不再放返回按钮。
 */
@Composable
private fun OobeDataPackPage(
    packDecision: Boolean?,
    onDownload: () -> Unit,
    onEnter: (Rect) -> Unit,
) {
    val packState by DataPackRepository.state.collectAsState()
    when (packDecision) {
        null -> DataPackSetupScreen(
            state = DataPackState.Checking,
            onDownload = {},
            onEnter = {},
            modifier = Modifier.fillMaxSize(),
        )
        true -> DataPackSetupScreen(
            state = packState,
            onDownload = onDownload,
            onEnter = onEnter,
            modifier = Modifier.fillMaxSize(),
            forceFirstDownload = true,
        )
        false -> DataPackSetupScreen(
            state = packState,
            onDownload = onDownload,
            onEnter = onEnter,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
