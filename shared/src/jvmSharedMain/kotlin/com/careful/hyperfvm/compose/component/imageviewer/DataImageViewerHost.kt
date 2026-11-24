package com.careful.hyperfvm.compose.component.imageviewer

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.Scaffold

/**
 * 应用级的数据图查看器宿主。
 *
 * 数据图合集页把查看器做成页面内的覆盖层就够了——它就盖在自己的瀑布流上。
 * 但仪表盘详情是从底部弹层里点开的：弹层挂在应用最外层 Scaffold 的 popupHost 里，
 * popupHost 又画在所有页面与页面内覆盖层之上。所以查看器不能留在导航宿主内，
 * 要挂在最外层 Scaffold **之外**（见 `HyperFVMApp` 的 `MainFrame`），才能盖住弹层；
 * 一级页面的悬浮底栏、所有二级页也都在它之下。
 *
 * 打开时机由调用方决定：仪表盘会等弹层完全收起后再 [show]，
 * 这样从卡片矩形展开的转场不会被正在滑走的弹层盖住。
 */
object DataImageViewerHost {

    private var current by mutableStateOf<DataImageViewerState?>(null)

    val state: DataImageViewerState?
        get() = current

    fun show(state: DataImageViewerState) {
        current = state
    }

    fun dismiss() {
        current = null
    }
}

/** 渲染 [DataImageViewerHost] 里的查看器；没有在看的图时什么都不画。 */
@Composable
internal fun DataImageViewerHostOverlay() {
    val state = DataImageViewerHost.state
    if (state != null) {
        // 查看器已经挂在最外层 Scaffold 之外，自己带一层透明 Scaffold：
        // 查看器里长按拉起的保存面板（AppBottomSheet）要挂最近的 popupHost 才能渲染。
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            DataImageViewer(state = state, onDismiss = DataImageViewerHost::dismiss)
        }
    }
}
