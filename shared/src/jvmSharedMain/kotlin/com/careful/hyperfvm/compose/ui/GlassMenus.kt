package com.careful.hyperfvm.compose.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupAnchor
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.GlassTransformPopup
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication

/**
 * 应用根宿主：柔光玻璃的弹出菜单都渲染在这里。
 *
 * 由应用最外层 Scaffold（HyperFVMApp 的 RootPopupHostLayer）提供并摆放，排在导航内容之后、
 * 根 popupHost 之下，因此：
 * - 菜单的全屏透明遮罩能盖住一级页的底栏与宽屏侧栏，菜单开着时不会误触底栏；
 * - 宿主不在一级页的 HorizontalPager 子树里，在面板内横向拖动不会被 Pager 接走；
 * - 面板落在页面取样层（[LocalBlurBackdrop]）之外，取样页面背板不会录到自己。
 * 没有根宿主的独立舞台（预热、预览等）由 [com.careful.hyperfvm.compose.screen.ScreenScaffold]
 * 在页面内自建兜底宿主；菜单通过 [GlassMenuPanelHosted] 登记到当前宿主。
 */
@Stable
class GlassMenuHostState {
    internal val panels = mutableStateListOf<GlassMenuPanel>()
}

/** 一块登记的玻璃面板；内容由登记方每次重组时刷新。 */
internal class GlassMenuPanel {
    internal var content: (@Composable BoxScope.() -> Unit)? by mutableStateOf(null)
}

val LocalGlassMenuHost = staticCompositionLocalOf<GlassMenuHostState?> { null }

/** 由应用最外层 Scaffold 调用（独立舞台由 ScreenScaffold 兜底调用），把登记的玻璃面板摆到宿主上。 */
@Composable
fun BoxScope.GlassMenuHost(state: GlassMenuHostState) {
    state.panels.forEach { panel -> panel.content?.invoke(this) }
}

/**
 * 把一块玻璃面板登记到当前宿主，返回是否登记成功。
 *
 * 返回 false 表示当前不在 [com.careful.hyperfvm.compose.screen.ScreenScaffold] 或其根宿主范围内
 * （如弹层内部），调用方应退回非玻璃实现——没有宿主时面板会落在取样层内部，
 * 既会被裁切也可能闪退。
 */
@Composable
fun GlassMenuPanelHosted(content: @Composable BoxScope.() -> Unit): Boolean {
    val host = LocalGlassMenuHost.current ?: return false
    val panel = remember { GlassMenuPanel() }
    DisposableEffect(host) {
        host.panels.add(panel)
        onDispose { host.panels.remove(panel) }
    }
    SideEffect { panel.content = content }
    return true
}

/**
 * 顶栏的图标下拉菜单。
 *
 * 柔光玻璃下按钮是 OS4 玻璃圆钮，菜单从它展开（[GlassIconDropdownMenu] 自带展开形变），
 * 轻透磨砂下保持原生 [OverlayIconDropdownMenu]。
 * 参数取两个实现共有的交集，调用方换名字即可。
 *
 * @param wrapItemText 菜单项文字是否允许换行完整显示（不限行数、不省略）。轻透磨砂的
 *   原生列表本身就会换行；柔光玻璃的原生菜单项是单行省略，开启后改用按内容换行的菜单项。
 *   仅用于没有子菜单的菜单。
 */
@Composable
fun AppIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    wrapItemText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val fallback: @Composable () -> Unit = {
        OverlayIconDropdownMenu(
            entries = entries,
            modifier = modifier,
            enabled = enabled,
            collapseOnSelection = collapseOnSelection,
            content = content,
        )
    }
    if (!LocalAppSettings.current.isGlassStyle) {
        fallback()
        return
    }

    val actualEnabled = enabled && entries.any { it.items.isNotEmpty() }
    var show by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    // 菜单挂在应用根宿主上：取登记方所在页面的内容区层作背板，宿主已在取样层之外。
    val backdrop = menuBackdrop()
    val hosted = GlassMenuPanelHosted {
        if (wrapItemText) {
            GlassWrappingIconDropdownMenu(
                show = show,
                onDismissRequest = { show = false },
                anchor = anchor,
                anchorContent = content,
                entries = entries,
                backdrop = backdrop,
                collapseOnSelection = collapseOnSelection,
            )
        } else {
            GlassIconDropdownMenu(
                show = show,
                onDismissRequest = { show = false },
                anchor = anchor,
                anchorContent = content,
                entries = entries,
                backdrop = backdrop,
                collapseOnSelection = collapseOnSelection,
            )
        }
    }
    if (!hosted) {
        fallback()
        return
    }
    // 锚点挂在按钮自己的 modifier 上，并用 floating = true 让面板全程保持不透明、
    // 跟着几何弹簧缩回；面板消失后按钮按残余几何与速度继续弹回（close rebound）。
    GlassIconButton(
        onClick = { if (actualEnabled) show = !show },
        modifier = modifier
            .glassPopupAnchor(
                anchor = anchor,
                cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
                floating = true,
            )
            .alpha(if (actualEnabled) 1f else 0.4f),
    ) {
        Box(modifier = Modifier.glassPopupAnchorContent(anchor)) {
            content()
        }
    }
}

/**
 * 柔光玻璃的菜单壳：与 miuix 的 [GlassIconDropdownMenu] 同一套展开 / 收起节奏，
 * 只把菜单项换成不限行数的 [GlassWrappingPopupItem]。
 */
@Composable
private fun BoxScope.GlassWrappingIconDropdownMenu(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchor: GlassPopupAnchor,
    anchorContent: @Composable () -> Unit,
    entries: List<DropdownEntry>,
    backdrop: Backdrop?,
    collapseOnSelection: Boolean,
) {
    var hasOpened by remember { mutableStateOf(show) }
    if (show) hasOpened = true
    if (!hasOpened) return
    var popupShow by remember { mutableStateOf(false) }
    LaunchedEffect(show) { popupShow = show }
    val groups = remember(entries) { entries.filter { it.items.isNotEmpty() } }
    GlassTransformPopup(
        show = popupShow,
        onDismissRequest = onDismissRequest,
        anchor = anchor,
        backdrop = backdrop,
        anchorContent = anchorContent,
    ) {
        groups.forEachIndexed { groupIndex, entry ->
            entry.items.forEach { item ->
                GlassWrappingPopupItem(
                    text = item.text,
                    summary = item.summary,
                    enabled = entry.enabled && item.enabled,
                    selected = item.selected,
                    onClick = {
                        item.onClick?.invoke()
                        if (collapseOnSelection) onDismissRequest()
                    },
                )
            }
            if (groupIndex < groups.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        horizontal = GlassPopupDefaults.DividerPaddingHorizontal,
                        vertical = GlassPopupDefaults.DividerPaddingVertical,
                    ),
                    thickness = GlassPopupDefaults.DividerThickness,
                )
            }
        }
    }
}

/**
 * 可换行的玻璃菜单项：与 miuix 的 `GlassPopupItem` 同样的按压反馈与内边距，
 * 但文字不限制行数，长分类名也能完整显示，不会出现省略号。
 */
@Composable
private fun GlassWrappingPopupItem(
    text: String,
    summary: String?,
    enabled: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressedColor = GlassPopupDefaults.itemPressedColor()
    val itemIndication = remember(pressedColor) {
        MiuixIndication(
            color = pressedColor.copy(alpha = 1f),
            pressAlpha = pressedColor.alpha,
        )
    }
    val contentColor = MiuixTheme.colorScheme.onSurfaceContainer
    val summaryColor = MiuixTheme.colorScheme.onSurfaceContainerVariant
    val selectedContentColor = MiuixTheme.colorScheme.primary
    val color = when {
        !enabled -> contentColor.copy(alpha = 0.4f)
        selected -> selectedContentColor
        else -> contentColor
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = GlassPopupDefaults.ItemMinHeight)
            .padding(horizontal = GlassPopupDefaults.ItemPressInset)
            .squircleClip(GlassPopupDefaults.ItemPressRadius)
            .selectable(
                selected = selected,
                enabled = enabled,
                interactionSource = interactionSource,
                indication = itemIndication,
            ) { onClick() }
            .padding(
                horizontal = GlassPopupDefaults.ItemPaddingHorizontal - GlassPopupDefaults.ItemPressInset,
                vertical = GlassPopupDefaults.ItemPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = text,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                fontWeight = FontWeight.Medium,
                color = color,
            )
            if (summary != null) {
                Text(
                    text = summary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = summaryColor,
                )
            }
        }
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok, weight = SymbolWeights.Max),
            contentDescription = null,
            modifier = Modifier
                .padding(start = GlassPopupDefaults.ItemIconGap)
                .size(GlassPopupDefaults.ItemTickSize),
            tint = if (selected) selectedContentColor else Color.Transparent,
        )
    }
}
