package com.careful.hyperfvm.compose.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import com.careful.hyperfvm.compose.component.card.errataContentColor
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
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 对话框 / 底部弹层取样用的页面背板。
 *
 * 它们会被抬到应用最外层 Scaffold 的 popupHost 里，盖住顶栏与底栏，所以优先用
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
 * 它们挂在页面根宿主（[GlassMenuHost]）上，与整窗层是兄弟，但整窗层录的是
 * 「页面 + 栏」这块画面，面板自己也在页面里；用内容区层既够用（菜单不会盖住顶栏/底栏），
 * 也不会因为宿主恰好落在某一层录制的子树里而采到自己。
 */
@Composable
internal fun menuBackdrop(): Backdrop? {
    val settings = LocalAppSettings.current
    if (!settings.enableBlur || !isRuntimeShaderSupported()) return null
    return LocalBlurBackdrop.current
}

/**
 * 全站统一的底部弹层：柔光玻璃下换成 OS4 Glass 面板，轻透磨砂下保持原生
 * [OverlayBottomSheet]。
 *
 * 参数取两个实现共有的交集，调用方换名字即可。
 *
 * @param enableNestedScroll 内容区滚到尽头后是否把剩余的向下滑动转给弹层（继续下滑即关闭）。
 *   内容很长的弹层传 false，避免滑列表时误把弹层拖下去；拖顶部手柄和返回手势仍可关闭。
 */
@Composable
fun AppBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    onDismissFinished: (() -> Unit)? = null,
    enableNestedScroll: Boolean = true,
    content: @Composable () -> Unit,
) {
    val settings = LocalAppSettings.current
    if (settings.isGlassStyle) {
        GlassBottomSheet(
            onDismissRequest = onDismissRequest,
            show = show,
            backdrop = overlayBackdrop(),
            title = title,
            onDismissFinished = onDismissFinished,
            enableNestedScroll = enableNestedScroll,
            content = content,
        )
        return
    }
    OverlayBottomSheet(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        enableNestedScroll = enableNestedScroll,
        content = content,
    )
}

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
    val settings = LocalAppSettings.current
    if (settings.isGlassStyle) {
        GlassDialog(
            onDismissRequest = onDismissRequest,
            show = show,
            backdrop = overlayBackdrop(),
            title = title,
            summary = summary,
            onDismissFinished = onDismissFinished,
            content = content,
        )
        return
    }
    OverlayDialog(
        show = show,
        title = title,
        summary = summary,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        content = content,
    )
}

/** 弹层动作按钮的语气：普通 / 主操作 / 破坏性操作。 */
enum class AppDialogButtonRole {
    Normal,
    Primary,
    Destructive,
}

/**
 * 我们自己摆的动作按钮在柔光玻璃下的填充深度。
 *
 * miuix 给 [GlassDialogButton] 的默认 tonal 只有 onBackground 的 6%（浅色 15/255、
 * 深色 36/255）——那是给 demo 那种彩色背板上的弹窗调的一档，叠到我们偏亮的弹层面板上
 * 几乎看不出边界，按钮看着像一段纯文字。这里比默认再深一档（约 12% / 16%，深浅两档
 * 实际的明度差基本一致），仍是 onBackground 的半透明填充，跟着主题走。
 */
private val GlassActionFillAlphaLight = 31f / 255f
private val GlassActionFillAlphaDark = 0.16f

/** [AppDialogButton] 在柔光玻璃下的半透明 tonal 底。 */
@Composable
private fun glassActionFillColor(): Color {
    val scheme = MiuixTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    return scheme.onBackground.copy(
        alpha = if (isDark) GlassActionFillAlphaDark else GlassActionFillAlphaLight,
    )
}

/**
 * 对话框与底部弹层里的动作按钮。
 *
 * 柔光玻璃下换成 OS4 的 [GlassDialogButton]：普通操作是半透明的 tonal 底 + 正文色文字，
 * 主操作是实心主色，破坏性操作是勘误红文字——和原生磨砂下「纯文字按钮」的观感完全不同，
 * 所以不能直接沿用 [TextButton]。轻透磨砂下保持原来的 [TextButton]。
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
        // 主操作保持 miuix 的实心主色；普通 / 破坏性操作用我们自己加深一档的 tonal 底，
        // 叠在弹层面板上才看得出是一颗带半透明背景的按钮。
        val colors = GlassDialogButtonDefaults.buttonColors(glassRole).let { defaults ->
            if (glassRole == GlassDialogButtonRole.Primary) defaults else defaults.copy(color = glassActionFillColor())
        }
        GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            role = glassRole,
            colors = colors,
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
            AppDialogButtonRole.Destructive -> ButtonDefaults.textButtonColors(textColor = errataContentColor())
        },
    )
}

/**
 * 玻璃面板上的半透明填充色，柔光玻璃弹层里的内容卡与输入框共用。
 *
 * 取 onBackground 的极低透明度：浅色 15/255、深色 36/255，与 miuix 0.9.5 给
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
 * 轻透磨砂下仍是内容卡底色 + [labelColor] 占位色，和之前一致。
 */
@Composable
fun sheetTextFieldColors(
    labelColor: Color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
): TextFieldColors = if (LocalAppSettings.current.isGlassStyle) {
    GlassTextFieldDefaults.textFieldColors()
} else {
    TextFieldDefaults.textFieldColors(backgroundColor = sheetCardColor(), labelColor = labelColor)
}
