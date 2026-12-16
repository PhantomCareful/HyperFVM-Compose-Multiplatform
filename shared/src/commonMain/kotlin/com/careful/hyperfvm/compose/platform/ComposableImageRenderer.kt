package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/**
 * 把一段组合离屏渲染成完整长图的平台入口。
 *
 * 防御卡详情页「导出为图片」需要把整页内容（不能依赖窗口尺寸、也不能用 LazyColumn）
 * 一次性画到一张 PNG 上：桌面走 Skia 的 `ImageComposeScene`，Android 走离屏 `ComposeView`
 * 绘制。图片高度不固定，由渲染器按内容实际高度测量，卡片篇幅不同长度就不同。
 */
interface ComposableImageRenderer {

    /**
     * 把 [content] 渲染成 PNG 写到 [outputPath]；成功返回 true，失败返回 false。
     *
     * @param widthPx 画布宽度（像素），高度由内容实际测量。
     * @param density 渲染使用的像素密度：导出图固定用它换算 dp / sp，不随窗口缩放与系统字体大小变化。
     * @param outputPath 输出文件路径，父目录不存在时会自动创建。
     * @param content 待渲染的内容。它会被独立组合（与页面主组合隔离），
     * 因此必须自带主题与所有 CompositionLocal，且不能读取窗口尺寸或使用懒加载列表。
     */
    suspend fun render(
        widthPx: Int,
        density: Float,
        outputPath: String,
        content: @Composable () -> Unit,
    ): Boolean
}

/** 当前平台对应的离屏渲染器。 */
@Composable
expect fun rememberComposableImageRenderer(): ComposableImageRenderer
