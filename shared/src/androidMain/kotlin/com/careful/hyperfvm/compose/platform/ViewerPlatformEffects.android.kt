package com.careful.hyperfvm.compose.platform

import android.content.Context
import android.content.ContextWrapper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
actual fun ViewerBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

/** 进入查看器前窗口的图标明暗配置，退出时原样恢复。 */
private class ViewerSystemBarsSnapshot {
    var lightStatusBars: Boolean? = null
    var lightNavigationBars: Boolean? = null
}

@Composable
actual fun ViewerSystemBarsEffect(hideStatusBarContent: Boolean) {
    val view = LocalView.current
    val snapshot = remember(view) { ViewerSystemBarsSnapshot() }

    DisposableEffect(view) {
        val controller = view.findWindowController()
        snapshot.lightStatusBars = controller?.isAppearanceLightStatusBars
        snapshot.lightNavigationBars = controller?.isAppearanceLightNavigationBars
        // 查看器是黑底，系统栏图标切浅色；状态栏内容隐藏期间如果被用户从顶部下滑
        // 唤出，浅色图标也看得清。退出卸载时恢复成进入前的明暗配置。
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.let {
                // 兜底恢复状态栏：甩出等不经过关闭动画的退出路径会直接卸载，
                // 不能把状态栏留在隐藏态。
                it.show(WindowInsetsCompat.Type.statusBars())
                snapshot.lightStatusBars?.let { light -> it.isAppearanceLightStatusBars = light }
                snapshot.lightNavigationBars?.let { light -> it.isAppearanceLightNavigationBars = light }
            }
        }
    }

    LaunchedEffect(view, hideStatusBarContent) {
        val controller = view.findWindowController() ?: return@LaunchedEffect
        if (hideStatusBarContent) {
            // 只隐藏状态栏内容，不设置 BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE（那会在
            // 用户下滑唤出后自动再次隐藏）。状态栏的 insets 占位由窗口层固定为真实
            // 高度（见 MainActivity.installStableSystemBarInsets），布局不会跟着收缩。
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            // 开始关闭转场即恢复状态栏显示。
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }
}

/** 拿到承载当前视图的 Activity 窗口对应的系统栏控制器。 */
internal fun View.findWindowController(): WindowInsetsControllerCompat? =
    context.findHostActivity()?.window?.let { WindowInsetsControllerCompat(it, this) }

/**
 * 一路往上找 ContextWrapper，拿到真正承载窗口的 Activity。
 *
 * 包内已有多个文件级的私有 `findActivity()`，跨文件共用的这个不能重名。
 */
internal fun Context.findHostActivity(): ComponentActivity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        current = current.baseContext
    }
    return null
}
