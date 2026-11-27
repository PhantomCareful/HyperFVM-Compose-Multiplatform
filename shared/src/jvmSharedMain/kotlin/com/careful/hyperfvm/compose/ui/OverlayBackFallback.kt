package com.careful.hyperfvm.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * 当前导航栈的深度探针，由 NavDisplay 宿主的组合环境提供（见 HyperFVMApp 的 MainFrame）。
 *
 * 弹层在登记返回兜底时记下打开那一刻的深度：被压栈的二级页盖住（栈变深）时不接管返回，
 * 等二级页退回来、深度复原后才重新接管。独立根页（如链接中转页）宿主为 null，不参与兜底。
 */
internal val LocalBackStackDepth = staticCompositionLocalOf<(() -> Int)?> { null }

/** 弹层在返回兜底表里的登记项。 */
internal class OverlayBackEntry(
    /** 关闭回调，就是弹层的 onDismissRequest。 */
    val close: () -> Unit,
    /** 此刻是否真的挡在当前栈顶页面上（弹层开着、所属页还在栈顶）。 */
    val isActive: () -> Boolean,
)

/**
 * 弹层返回兜底表。
 *
 * miuix 0.9.5-rc01 的返回作用域跟着「转场动画上的栈顶」走：二级页 pop 提交后、返回动画
 * 还没播完的窗口里，被回到的那一页 entry 的子分发器尚未启用，挂在它上面的
 * NavigationBackHandler（底部弹层内部就是用它接返回的）收不到返回；同时 NavDisplay
 * 自己的处理器也因栈里只剩根页而禁用。连续快速按两次返回，第二次就落到系统，直接把
 * Activity 关掉——弹层还开着，App 却退出了。
 *
 * 这里在根级补一个兜底处理器（见 [RootOverlayBackHandler]）：只要表里有挡在栈顶页面上的
 * 弹层，返回就先用来关它。稳态下 entry 子分发器里的弹层处理器优先，兜底只在上面那个
 * 转场窗口里真正上场。
 */
internal object OverlayBackFallback {

    private val entries = mutableStateListOf<OverlayBackEntry>()

    /**
     * 是否有弹层能接住这一次返回。
     *
     * 在组合里读取会订阅每个登记项的状态与返回栈深度：弹层开合、栈深变化都会让根级
     * 处理器重新求值。
     */
    val hasActive: Boolean
        get() = entries.any { it.isActive() }

    fun register(entry: OverlayBackEntry) {
        entries.add(entry)
    }

    fun unregister(entry: OverlayBackEntry) {
        entries.remove(entry)
    }

    /** 关掉最近登记（层级最高）的活动弹层。 */
    fun dismissTopmost() {
        entries.lastOrNull { it.isActive() }?.close()
    }
}

/**
 * 把弹层登记到返回兜底表上：[show] 打开期间、且所属页面还在栈顶时生效。
 *
 * 关闭时随 [DisposableEffect] 注销，重新打开会重新排到表尾，嵌套弹层的关闭顺序因此与
 * 打开顺序一致；被二级页盖住时 isActive 转为 false（见 [LocalBackStackDepth]），
 * 不抢二级页自己的返回。
 */
@Composable
internal fun OverlayBackFallbackEffect(show: Boolean, onDismissRequest: () -> Unit) {
    val depthOf = LocalBackStackDepth.current ?: return
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    DisposableEffect(show, depthOf) {
        if (!show) return@DisposableEffect onDispose {}
        val ownerDepth = depthOf()
        val entry = OverlayBackEntry(
            close = { currentDismiss() },
            isActive = { depthOf() == ownerDepth },
        )
        OverlayBackFallback.register(entry)
        onDispose { OverlayBackFallback.unregister(entry) }
    }
}

/**
 * 根级的弹层返回兜底处理器。
 *
 * 必须排在 NavDisplay 之前组合：两者注册在同一个 Activity 级返回分发器上，后注册的优先
 * ——稳态下 NavDisplay（栈里还有二级页时）或它 entry 子分发器里的弹层处理器先接住返回，
 * 这里只在两者都禁用的转场窗口里兜底。
 */
@Composable
internal fun RootOverlayBackHandler() {
    val state = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = state,
        isBackEnabled = OverlayBackFallback.hasActive,
        onBackCompleted = { OverlayBackFallback.dismissTopmost() },
    )
}
