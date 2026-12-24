package com.careful.hyperfvm.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings

/**
 * 当前页面内容区的取样层。顶栏从它取样；关闭模糊或设备不支持 RuntimeShader（Android 13 以下）
 * 时为 null，所有模糊分支自动退化为纯色。
 *
 * 注意：它只能挂在内容区上，使用它的模糊条必须是它的兄弟节点。若模糊条落在它的子树里，
 * 录制中的图层会引用自己，RenderThread 在 prepareTree 时无限递归导致栈溢出闪退。
 */
val LocalBlurBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * 对话框取样用的整窗层：包含页面与所有栏（顶栏、底栏），排除弹层宿主与它自己的 scrim。
 *
 * 与 [LocalBlurBackdrop] 的区别是录制范围：内容区层从顶栏下方开始，玻璃栏采样它时坐标是对的；
 * 但对话框会盖住顶栏与底栏，取样整窗层才能得到完整的底图。
 *
 * 使用方（[GlassDialog] 等）必须渲染在这一层**外面**：它由页面在 Scaffold 外层录制，
 * 而对话框宿主是应用最外层 Scaffold 的 popupHost，两者天然错开。底部弹层默认挂在
 * **本页** Scaffold 的 popupHost 里、落在这层录制范围内，所以改用内容区层（见 AppBottomSheet）；
 * 菜单类面板挂在页面根宿主上，同样改用内容区层更稳妥。
 */
val LocalOverlayBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * 当前页面是否是一级主页（`MainPager` 里的 tab 页）。
 *
 * 一级主页的底部导航栏在页面自己的 Scaffold 之外（属于 MainPager 那层）：弹层若挂在本页
 * Scaffold 的 popupHost 里，会被外层的底栏压住。[AppBottomSheet] 读到 true 时改挂最外层
 * Scaffold，并改采整窗层做背板。
 *
 * 页面若把弹层声明在 ScreenScaffold 之外、希望挂更近的 MainPager Scaffold（那里画在底栏
 * 之上，又随导航页一起被压栈页盖住），可在调用处临时 provide false。
 */
val LocalMainTabPage = staticCompositionLocalOf { false }

@Composable
fun rememberAppBlurBackdrop(): LayerBackdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    val surfaceColor = MiuixTheme.colorScheme.surface
    return rememberLayerBackdrop(backgroundColor = surfaceColor)
}

/**
 * 全屏图片查看器的取样层。
 *
 * 查看器铺在根层、不在任何页面内容里，[LocalBlurBackdrop] 到这里是 null，
 * 长按操作面板的玻璃会退化成不透明实色。这里给查看器自己的画面垫一层：
 * 铺黑底再录「黑底 + 图片 + 页码」，面板取样到的就是查看器此刻的样子。
 *
 * 与 [rememberAppBlurBackdrop] 的唯一区别是垫的是黑底——查看器是黑底场景。
 * 黑底不能走 `backgroundColor`：miuix 会把 `backgroundColor` 先画进录制层再整层上屏，
 * 等于在查看器根层铺不透明黑，转场开始时背景会瞬间变黑、没有淡入；改用只在采样层
 * 生效的 `onDrawUnderlay`，屏幕上的渐变仍由查看器自己的黑色遮罩按进度绘制。
 */
@Composable
fun rememberViewerBackdrop(): LayerBackdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    return rememberLayerBackdrop(
        onDrawUnderlay = { drawRect(Color.Black) },
    )
}

/**
 * 透明窗口（链接中转页）的取样层。
 *
 * 窗口背后是**别的应用**，Compose 采不到它的画面；窗口本身又必须全透明。
 * 所以这里在离屏层里自画一层很淡的渐变当「假背板」：`layerBackdrop` 只把内容
 * 录进离屏层（屏幕绘制走 [androidx.compose.ui.graphics.drawscope.ContentDrawScope.drawContent]，
 * 录制本身不上屏），屏幕仍然透明、不会盖住来源应用，而玻璃面板能采到明暗，
 * 不会退化成不透明实色。
 */
@Composable
fun rememberWindowBackdrop(): LayerBackdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    val surface = MiuixTheme.colorScheme.surface
    // 渐变不是纯色，backgroundColor 只能用 Color；改用只供取样、不上屏的 onDrawUnderlay。
    return rememberLayerBackdrop(
        onDrawUnderlay = {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to surface.copy(alpha = 0.12f),
                ),
            )
        },
    )
}
