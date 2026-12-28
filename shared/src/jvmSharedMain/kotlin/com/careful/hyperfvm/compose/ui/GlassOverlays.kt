package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.warningCardContentColor
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 对话框取样用的页面背板。
 *
 * 对话框会被抬到应用最外层 Scaffold 的 popupHost 里，盖住顶栏与底栏，所以优先用
 * [LocalOverlayBackdrop]（含页面与所有栏）；没有页面提供整窗层时（如图片查看器、
 * 链接中转页这类独立根）退回内容区层。
 *
 * 模糊关闭或设备不支持着色器时返回 null，玻璃面板会退化为不透明实色。
 */
@Composable
internal fun overlayBackdrop(): Backdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    return LocalOverlayBackdrop.current ?: LocalBlurBackdrop.current
}

/**
 * 菜单 / 下拉面板取样用的内容区层。
 *
 * 它们挂在应用根宿主（[GlassMenuHost]）上，面板本身落在页面取样层之外，采样不会录到自己。
 * 这里沿用内容区层（[LocalBlurBackdrop]）：菜单主体盖在页面内容上，背板取自面板所属页；
 * 即使面板延伸到顶栏 / 底栏区域，也仍按页面内容区背板模糊。
 */
@Composable
internal fun menuBackdrop(): Backdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    return LocalBlurBackdrop.current
}

/**
 * 渲染在本页 Scaffold 里的弹层取样用的内容区层。
 *
 * 这种弹层挂在页面自己的 popupHost 上，与页面共用一个 Scaffold：整窗层
 * （[LocalOverlayBackdrop]）包住了整个 Scaffold（含弹层宿主），弹层若采整窗层就会
 * 把自己也录进去，RenderThread 递归到栈溢出；内容区层只包内容，弹层在页面 popupHost
 * 里、位于它之外，采样安全。代价是采不到顶栏与底栏——半屏弹层贴着屏幕下半，影响很小。
 */
@Composable
private fun pageSheetBackdrop(): Backdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    return LocalBlurBackdrop.current
}

/**
 * 当前组合是否位于弹层 / 对话框的面板里，由 [AppBottomSheet] / [AppDialog] 提供。
 *
 * 轻透磨砂的面板底色是 background，静态色板下与常规 Card 的 surfaceContainer 完全相同
 * （浅色都是纯白、深色都是 #242424），面板里的内容卡会糊进去看不出边界。
 * 组件（如 `TipsCard`）据此自动换用 [sheetCardColor]，不必每个调用点自己判断。
 */
val LocalInOverlayPanel = staticCompositionLocalOf { false }

/**
 * 全站统一的底部弹层：柔光玻璃下换成 OS4 Glass 面板，轻透磨砂下保持原生
 * [OverlayBottomSheet]。
 *
 * 参数取两个实现共有的交集，调用方换名字即可。
 *
 * 弹层默认渲染在当前 Screen 自己的 Scaffold 里：遮罩只盖本页，从本页再跳详情页时
 * 弹层随本页一起被新页面盖住（不会浮在它之上），退回来又原样在，接着操作即可。
 * 一级主页例外：底部导航栏在页面 Scaffold 之外，弹层挂本页会被底栏压住，
 * 读到 [LocalMainTabPage] 时改挂最外层 Scaffold。
 *
 * 一级主页若把弹层声明在页面 ScreenScaffold 之外（如仪表盘），最近的 Scaffold 是 MainPager
 * 那一层：那里画在底栏之上、又在导航栈里，可以用 `LocalMainTabPage provides false` 临时
 * 关掉「改挂最外层」，弹层就随主界面一起被压栈页盖住（取样层由 MainPager 提供）。
 *
 * @param startAction 标题行左侧的动作（例如全选按钮）。为 null 时该位置留空。
 * @param endAction 标题行右侧的动作（例如确认按钮）。为 null 时该位置留空。
 * @param enableNestedScroll 内容区滚到尽头后是否把剩余的向下滑动转给弹层（继续下滑即关闭）。
 *   内容很长的弹层传 false，避免滑列表时误把弹层拖下去；拖顶部手柄和返回手势仍可关闭。
 * @param maxHeightFraction 弹层整体高度的上限，按窗口高度的比例计（0f~1f）。null 表示不另加限制，
 *   沿用库自己的「窗口高 - 顶部安全区」。库没有接高度参数，这里在内容外面包一层限高：
 *   拖拽手柄与标题行占的固定高度已扣掉，内容在这个高度内自己滚动。
 * @param renderInRootScaffold 弹层挂到哪层 Scaffold 的 popupHost 上。默认 false（当前页的
 *   Scaffold）；一级主页（[LocalMainTabPage]，底栏在页面 Scaffold 之外）与不在任何页面
 *   Scaffold 里的独立根会自动挂最外层，盖住顶栏与底栏。强制 false 可让一级主页把弹层
 *   挂到更近的外层 Scaffold（见上文）。
 * @param insideMargin 面板内容区的内部留白，默认与库一致（左右 24dp）。需要内容贴到面板
 *   左右缘的弹层（如横向滑动的卡片行）传 `DpSize(0.dp, 0.dp)`，由内容自己补边距。
 */
@Composable
fun AppBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    enableNestedScroll: Boolean = true,
    maxHeightFraction: Float? = null,
    renderInRootScaffold: Boolean = false,
    insideMargin: DpSize = BottomSheetDefaults.insideMargin,
    content: @Composable () -> Unit,
) {
    // 隐藏状态下不组合任何内容：miuix 的弹层只在首次 show=true 时播入场动画，
    // 一直藏着就把整个弹层及其列表/图片一起冷初始化，白白拖慢页面首次进入。
    // 展示过之后保持挂载到退出动画结束（miuix 只在退场播完时回调 onDismissFinished）。
    var mounted by remember { mutableStateOf(show) }
    if (show) mounted = true
    if (!mounted) return
    val handleDismissFinished: () -> Unit = {
        mounted = false
        onDismissFinished?.invoke()
    }
    // 连续快速返回时 miuix 的转场窗口会让弹层自己的返回处理器暂时失效，这里登记一份
    // 根级兜底（见 OverlayBackFallback），第二次返回照样能关掉弹层。
    OverlayBackFallbackEffect(show = show, onDismissRequest = onDismissRequest)
    val settings = LocalAppSettings.current
    // 一级主页的底栏在本页 Scaffold 之外（MainPager 那一层）：弹层挂本页会被底栏压住，
    // 读到 LocalMainTabPage 时改挂最外层 Scaffold，弹层才能盖住顶栏与底栏。
    val hostInRootScaffold = renderInRootScaffold || LocalMainTabPage.current
    // 挂本页 Scaffold 的弹层不能采整窗层：它自己就在整窗层的录制范围内；
    // 挂最外层时弹层在录制层之外，改采整窗层才能连栏一起当背板。
    val backdrop = if (hostInRootScaffold) overlayBackdrop() else pageSheetBackdrop()
    val sheetContent: @Composable () -> Unit = if (maxHeightFraction == null) {
        content
    } else {
        {
            val windowHeight = LocalWindowInfo.current.containerDpSize.height
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        max = (windowHeight * maxHeightFraction - BottomSheetChromeHeight)
                            .coerceAtLeast(BottomSheetMinContentHeight),
                    ),
            ) {
                content()
            }
        }
    }
    // 面板底色与常规 Card 同为 background / surfaceContainer：标记一下“在面板里”，
    // 面板内的 TipsCard 等内容会换成 sheetCardColor，不会和面板糊成一色。
    val panelContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalInOverlayPanel provides true) { sheetContent() }
    }
    if (settings.isGlassStyle) {
        GlassBottomSheet(
            onDismissRequest = onDismissRequest,
            show = show,
            backdrop = backdrop,
            title = title,
            startAction = startAction,
            endAction = endAction,
            onDismissFinished = handleDismissFinished,
            enableNestedScroll = enableNestedScroll,
            renderInRootScaffold = hostInRootScaffold,
            // 默认的覆盖式标题栏会在滚动时加渐进模糊头部，弹层内容都是普通
            // Column/LazyColumn，需要保持占位标题栏视觉，因此关掉。
            progressiveBlur = false,
            insideMargin = insideMargin,
            content = { panelContent() },
        )
        return
    }
    OverlayBottomSheet(
        show = show,
        title = title,
        startAction = startAction,
        endAction = endAction,
        onDismissRequest = onDismissRequest,
        onDismissFinished = handleDismissFinished,
        enableNestedScroll = enableNestedScroll,
        renderInRootScaffold = hostInRootScaffold,
        insideMargin = insideMargin,
        content = panelContent,
    )
}

/** 弹层里拖拽手柄（24dp）与标题行（约 40dp）占掉的固定高度。 */
private val BottomSheetChromeHeight = 64.dp

/** 限高算出的内容区下限：窗口再矮（如分屏）也至少留这么多。 */
private val BottomSheetMinContentHeight = 96.dp

/**
 * 全站统一的对话框：柔光玻璃下换成 OS4 Glass 面板，轻透磨砂下保持原生 [OverlayDialog]。
 *
 * 参数取两个实现共有的交集，调用方换名字即可。
 */
@Composable
fun AppDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    summary: String? = null,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    // 与 AppBottomSheet 同一套懒组合：没打开过就不组合，退出动画结束后再撤下。
    var mounted by remember { mutableStateOf(show) }
    if (show) mounted = true
    if (!mounted) return
    val handleDismissFinished: () -> Unit = {
        mounted = false
        onDismissFinished?.invoke()
    }
    // 与 AppBottomSheet 同一套返回兜底，见 OverlayBackFallback。
    OverlayBackFallbackEffect(show = show, onDismissRequest = onDismissRequest)
    val settings = LocalAppSettings.current
    // 对话框面板同样是 background 底色：标记“在面板里”，内容卡自动适配。
    val panelContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalInOverlayPanel provides true) { content() }
    }
    if (settings.isGlassStyle) {
        GlassDialog(
            onDismissRequest = onDismissRequest,
            show = show,
            backdrop = overlayBackdrop(),
            title = title,
            summary = summary,
            onDismissFinished = handleDismissFinished,
            content = { panelContent() },
        )
        return
    }
    OverlayDialog(
        show = show,
        title = title,
        summary = summary,
        onDismissRequest = onDismissRequest,
        onDismissFinished = handleDismissFinished,
        content = panelContent,
    )
}

/** 弹层动作按钮的语气：普通 / 主操作 / 破坏性操作。 */
enum class AppDialogButtonRole {
    Normal,
    Primary,
    Destructive,
}

/**
 * 对话框与底部弹层里的动作按钮。
 *
 * 柔光玻璃下换成 OS4 的 [GlassDialogButton]：普通 / 破坏性操作用 miuix 的默认半透明
 * tonal 底（onBackground 浅色 15/255、深色 36/255），主操作是实心主色，破坏性操作是
 * 勘误红文字。
 *
 * 轻透磨砂下用 [TextButton]。
 */
@Composable
fun AppDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: AppDialogButtonRole = AppDialogButtonRole.Normal,
) {
    if (LocalAppSettings.current.isGlassStyle) {
        val glassRole = when (role) {
            AppDialogButtonRole.Normal -> GlassDialogButtonRole.Normal
            AppDialogButtonRole.Primary -> GlassDialogButtonRole.Primary
            AppDialogButtonRole.Destructive -> GlassDialogButtonRole.Destructive
        }
        // 不覆盖 colors，普通 / 破坏性操作直接用 miuix 的默认半透明 tonal。
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            role = glassRole,
        ) {
            Text(
                text = text,
                style = MiuixTheme.textStyles.button,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        return
    }
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = when (role) {
            AppDialogButtonRole.Normal -> ButtonDefaults.textButtonColors()
            AppDialogButtonRole.Primary -> ButtonDefaults.textButtonColorsPrimary()
            AppDialogButtonRole.Destructive -> ButtonDefaults.textButtonColors(textColor = warningCardContentColor())
        },
    )
}

/**
 * 玻璃面板上的半透明填充色，柔光玻璃弹层里的内容卡与输入框共用。
 *
 * 取 onBackground 的极低透明度：浅色 15/255、深色 36/255，与 miuix 给
 * GlassDialog / GlassBottomSheet 准备的 [GlassTextFieldDefaults] 默认底色同一套算法，
 * 叠在玻璃面板上仍是半透明的，深浅色都跟着主题走。
 */
@Composable
fun glassFillColor(): Color {
    val scheme = MiuixTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    return scheme.onBackground.copy(alpha = if (isDark) 36f / 255f else 15f / 255f)
}

/**
 * 弹层内容卡的底色。
 *
 * 轻透磨砂的弹层面板与 Card 默认的 surface 同色，用 secondaryContainer 才能分辨卡片边界；
 * 柔光玻璃下换成 [glassFillColor] 的半透明填充——不透明的 surfaceContainer（纯白 / 纯黑）
 * 叠在玻璃面板上会把面板压成一块实色板，发闷。
 *
 * 弹层面板内的组件由 [LocalInOverlayPanel] 自动切到这一档（如 `TipsCard`）。
 */
@Composable
fun sheetCardColor(): Color = if (LocalAppSettings.current.isGlassStyle) {
    glassFillColor()
} else {
    MiuixTheme.colorScheme.secondaryContainer
}

/**
 * 弹层输入框的配色。
 *
 * 柔光玻璃下直接取 [GlassTextFieldDefaults.textFieldColors]：miuix 给 GlassDialog /
 * GlassBottomSheet 里的输入框准备的就是这套半透明底色与占位色，和弹层里的内容卡同一族。
 * 轻透磨砂下是内容卡底色 + [labelColor] 占位色。
 */
@Composable
fun sheetTextFieldColors(
    labelColor: Color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
): TextFieldColors = if (LocalAppSettings.current.isGlassStyle) {
    GlassTextFieldDefaults.textFieldColors()
} else {
    TextFieldDefaults.textFieldColors(backgroundColor = sheetCardColor(), labelColor = labelColor)
}
