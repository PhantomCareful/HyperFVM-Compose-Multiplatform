package com.careful.hyperfvm.compose.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.Density
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Android 侧的离屏渲染：把 [ComposeView] 不可见地挂进当前页面完成组合与测量，
 * 再手工 `measure(EXACTLY × UNSPECIFIED)` 量出内容完整高度，直接 `draw` 到一张 Bitmap 上。
 */
@Composable
actual fun rememberComposableImageRenderer(): ComposableImageRenderer {
    val context = LocalContext.current
    return remember(context) { AndroidComposableImageRenderer(context) }
}

private class AndroidComposableImageRenderer(context: Context) : ComposableImageRenderer {

    /** 挂载离屏 ComposeView 需要真正的窗口宿主，LocalContext 常被主题包装过。 */
    private val hostContext: Context = context
    private val activity: Activity? = context.findActivity()

    override suspend fun render(
        widthPx: Int,
        density: Float,
        outputPath: String,
        content: @Composable () -> Unit,
    ): Boolean {
        val host = activity
        if (host == null) {
            Log.w(LogTag, "render aborted: cannot find Activity from context $hostContext")
            return false
        }
        return withContext(Dispatchers.Main) {
            val root = host.findViewById<ViewGroup>(android.R.id.content)
            if (root == null) {
                Log.w(LogTag, "render aborted: android.R.id.content not found")
                return@withContext false
            }
            val composeView = ComposeView(host).apply {
                // 不可见视图仍参与组合、测量与布局，只是不会被窗口画出来：
                // 避免导出时用户看到一闪而过的整张长图，最后手工 draw 到自己的位图即可。
                visibility = View.INVISIBLE
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            }
            val composed = CompletableDeferred<Unit>()
            var bitmap: Bitmap? = null
            try {
                composeView.setContent {
                    CompositionLocalProvider(LocalDensity provides Density(density, 1f)) {
                        content()
                    }
                    // 首次组合落地后放行：之后才能安全地测量与绘制。
                    SideEffect { composed.complete(Unit) }
                }
                root.addView(
                    composeView,
                    ViewGroup.LayoutParams(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT),
                )
                // 组合依赖 attach 之后的消息循环，必须挂起让出主线程；超时按导出失败处理。
                if (withTimeoutOrNull(ComposeTimeoutMillis) { composed.await() } == null) {
                    Log.w(LogTag, "render aborted: composition timed out after ${ComposeTimeoutMillis}ms")
                    return@withContext false
                }
                composeView.measure(
                    View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                )
                val measuredWidth = composeView.measuredWidth.coerceAtLeast(1)
                val measuredHeight = composeView.measuredHeight.coerceAtLeast(1)
                composeView.layout(0, 0, measuredWidth, measuredHeight)
                val target = Bitmap.createBitmap(measuredWidth, measuredHeight, Bitmap.Config.ARGB_8888)
                bitmap = target
                composeView.draw(Canvas(target))
                val written = withContext(Dispatchers.IO) {
                    runCatching {
                        File(outputPath).apply { parentFile?.mkdirs() }.outputStream().use { out ->
                            target.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                    }.getOrElse {
                        Log.w(LogTag, "render aborted: write PNG failed: $outputPath", it)
                        false
                    }
                }
                written
            } catch (t: Throwable) {
                Log.w(LogTag, "render failed", t)
                false
            } finally {
                (composeView.parent as? ViewGroup)?.removeView(composeView)
                composeView.disposeComposition()
                bitmap?.recycle()
            }
        }
    }

    private companion object {
        const val LogTag = "CardExport"

        /** 等首次组合的上限：正常是毫秒级，超时说明组合没能起来。 */
        const val ComposeTimeoutMillis = 5_000L
    }
}

/** 从可能被包装的 Context 里取出 Activity（LocalContext 常见是 ContextThemeWrapper）。 */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
