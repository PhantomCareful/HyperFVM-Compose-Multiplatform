package com.careful.hyperfvm.compose.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollHorizontal
import kotlin.math.roundToInt

/** [AppScrollableTabRow] 的默认尺寸。 */
object AppScrollableTabRowDefaults {

    /** TabRow 在顶栏 bottomContent 里的上下留白，与兑换清单一致。 */
    val VerticalPadding = 6.dp

    /**
     * Tab 条左右留白：写在滚动内容内侧，跟着内容一起滑走。
     * 静止时 Tab 与屏幕边保持 12dp；滑到最左 / 最右时留白滑出视口，
     * Tab 直接贴屏幕边缘，而不是在屏幕内先被容器裁出一道硬边。
     */
    val SideInset = 12.dp
}

/**
 * 轻透磨砂 TabRow 的 Tab 间距：miuix 的默认值就是 9dp，这里显式传一遍，
 * 行宽估算才能与它对齐。
 */
private val FrostedTabGap = 9.dp

/**
 * 玻璃胶囊的阴影会探出 Tab 本体，横向滚动的容器会把超出部分裁掉。
 * 给滚动内容上下留这么多空白，阴影就落在可绘制范围内。
 */
private val GlassShadowBleed = 12.dp

/**
 * 顶栏下方的横向 Tab 条：Tab 多到一屏放不下时整条横滑，翻页时选中项自动滚到中间。
 *
 * 两种材质共用同一套横向滚动容器：左右留白写在滚动内容内侧，跟着内容一起滑走，
 * 滑到两端时 Tab 直接贴到屏幕边缘，而不是被容器在屏幕内先裁出一条硬边。
 * 主题风格切换时两者一起淡入淡出，不要瞬间换形。
 *
 * 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏；[GlassTabRow] 内部是 Row + weight、
 * 自己不会滚，装不下时整条交给外层容器滚。
 * 轻透磨砂：miuix 的 [TabRow] 没有 contentPadding，装不下时只能把它定宽成内容宽、
 * 让它自己的 LazyRow 无路可滚，同样交给外层容器——留白才能跟着内容滑走。
 * 定宽必须按 miuix 内部的整数像素口径复算（见 [miuixTabWidthPx]）：它把每个 Tab 的宽
 * 和间距都取整到整数像素，按 dp 估出的行宽会差出几个像素，内部 LazyRow 残留一小段
 * 可滚动范围后会把横向拖动截走——整条滑不动，留白也就永远滑不出屏幕。
 *
 * @param minTabWidth 单个 Tab 的最小宽度：放不下时整条变成可横向滚动的行。
 */
@Composable
internal fun AppScrollableTabRow(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    minTabWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val settings = LocalAppSettings.current
    Crossfade(
        targetState = settings.isGlassStyle,
        animationSpec = tween(ThemeStyleFadeMillis),
        label = "scrollableTabRowStyle",
    ) { glassStyle ->
        // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在
        // 它自己的子组合里，调用点那时读到的是默认值 null。
        val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
        // 上下留白：玻璃胶囊的阴影会探出 Tab 本体，滚动容器会裁掉超出部分，上下各留
        // GlassShadowBleed 给它可绘制的范围。顶部这段只是裁剪余量，不能把 Tab 往下垫：
        // 外层已按常规 TabRow 页面留了 VerticalPadding，下面的 layout 会把顶部 bleed
        // 从上报尺寸里扣掉并整体上移，Tab 顶边才与其他页面齐平。轻透磨砂的 Tab 没有阴影，
        // 底部按常规 TabRow 页面（食神谱合集等的 vertical 6dp）补 VerticalPadding——
        // 顶栏的模糊区要一直盖到这段留白，TabRow 下沿才不会直接贴住模糊的硬边界。
        val topBleed = if (glassStyle) GlassShadowBleed else 0.dp
        val bottomBleed = if (glassStyle) GlassShadowBleed else AppScrollableTabRowDefaults.VerticalPadding
        // Tab 间距：玻璃胶囊之间 12dp，miuix TabRow 默认 9dp，行宽估算跟着它走。
        val tabGap = if (glassStyle) GlassTabRowDefaults.TabGap else FrostedTabGap
        val sideInset = AppScrollableTabRowDefaults.SideInset
        BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            val density = LocalDensity.current
            val insetPx = with(density) { sideInset.toPx() }
            val viewportPx = with(density) { maxWidth.toPx() }
            // 磨砂分支的行内几何按 miuix 的整数像素口径复算：它把每个 Tab 的宽和间距都
            // 取整到整数像素，行宽也必须用同一口径拼出来，整行内容才会正好等于行宽，
            // 内部 LazyRow 才无路可滚、不跟外层容器抢横向拖动。
            val frostedGeometry = !glassStyle && tabs.isNotEmpty()
            val frostedGapPx = with(density) { tabGap.roundToPx() }
            val frostedTabPx = if (frostedGeometry) {
                miuixTabWidthPx(
                    tabCount = tabs.size,
                    minWidthPx = with(density) { minTabWidth.toPx() },
                    maxWidthPx = with(density) { TabRowDefaults.TabRowMaxWidth.toPx() },
                    gapPx = with(density) { tabGap.toPx() },
                    availableWidthPx = (viewportPx - insetPx * 2).coerceAtLeast(0f),
                )
            } else {
                0
            }
            val rowWidth: Dp = if (frostedGeometry) {
                with(density) { (frostedTabPx * tabs.size + frostedGapPx * (tabs.size - 1)).toDp() }
            } else {
                maxOf(maxWidth - sideInset * 2, minTabWidth * tabs.size + tabGap * (tabs.size - 1))
            }
            val scrollState = rememberScrollState()
            // 翻页居中用的 Tab 步长：磨砂分支用 miuix 真实使用的整数像素宽，估算才不偏。
            val stepPx = if (frostedGeometry) {
                (frostedTabPx + frostedGapPx).toFloat()
            } else {
                with(density) { (minTabWidth + tabGap).toPx() }
            }
            val tabPx = if (frostedGeometry) {
                frostedTabPx.toFloat()
            } else {
                with(density) { minTabWidth.toPx() }
            }
            val maxScrollPx = with(density) {
                (rowWidth + sideInset * 2 - maxWidth).toPx()
            }.coerceAtLeast(0f)
            // 翻页时把选中 Tab 滚到中间，用户才知道自己滑到了哪一页。
            LaunchedEffect(selected, rowWidth) {
                val target = (insetPx + stepPx * selected -
                    (viewportPx - tabPx) / 2).coerceIn(0f, maxScrollPx)
                scrollState.animateScrollTo(target.toInt())
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        // 玻璃分支顶部的 GlassShadowBleed 只用来扩张滚动容器的裁剪范围，
                        // 不占布局：测量时把这段高度借给容器，上报尺寸再扣掉并整体上移，
                        // Tab 顶边就对齐本组件顶边，与其他 TabRow 页面的 6dp 齐平
                        // （做法同 miuix GlassScrollableTabRow 的 clip 扩张）。
                        val topPx = topBleed.roundToPx()
                        if (topPx == 0) {
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) {
                                placeable.placeRelative(0, 0)
                            }
                        } else {
                            val placeable = measurable.measure(
                                constraints.copy(minHeight = 0).offset(vertical = topPx),
                            )
                            layout(
                                width = placeable.width,
                                height = (placeable.height - topPx).coerceAtLeast(0),
                            ) {
                                placeable.placeRelative(0, -topPx)
                            }
                        }
                    }
                    .overScrollHorizontal(
                        isEnabled = {
                            scrollState.canScrollBackward || scrollState.canScrollForward
                        },
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .desktopHorizontalScroll(scrollState)
                        .horizontalScroll(scrollState, overscrollEffect = null)
                        .padding(
                            start = sideInset,
                            top = topBleed,
                            end = sideInset,
                            bottom = bottomBleed,
                        ),
                ) {
                    if (glassStyle) {
                        GlassTabRow(
                            tabs = tabs,
                            selectedIndex = selected,
                            onSelect = onSelect,
                            backdrop = LocalBlurBackdrop.current,
                            modifier = Modifier.width(rowWidth),
                        )
                    } else {
                        // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface。
                        val colors = TabRowDefaults.tabRowColors(
                            backgroundColor = if (blurAvailable) {
                                Color.Transparent
                            } else {
                                MiuixTheme.colorScheme.surface
                            },
                        )
                        // 定宽成整数像素拼出的内容宽：宽度正好等于整行 Tab，miuix 内部的
                        // LazyRow 无路可滚，横向滑动全部交给外层容器，左右留白才会跟着滑走。
                        TabRow(
                            tabs = tabs,
                            selectedTabIndex = selected,
                            onTabSelected = onSelect,
                            modifier = Modifier.width(rowWidth),
                            colors = colors,
                            minWidth = minTabWidth,
                            // 行宽按这个上限复算，与 miuix 内部保持一致。
                            maxWidth = TabRowDefaults.TabRowMaxWidth,
                            itemSpacing = tabGap,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 复算 miuix [TabRow] 内部的 Tab 宽分配：可用宽度扣掉间距后按 Tab 数均分，再夹在
 * min / max 之间，最后取整到整数像素。
 * 入参全部用像素口径，结果就是 miuix 实际落在每个 Tab 上的宽度；行宽用
 * 「Tab 数 × 该宽 + 间距的整数像素和」拼出来后，miuix 行内内容宽与行宽分毫不差。
 */
private fun miuixTabWidthPx(
    tabCount: Int,
    minWidthPx: Float,
    maxWidthPx: Float,
    gapPx: Float,
    availableWidthPx: Float,
): Int {
    if (tabCount == 0) return minWidthPx.roundToInt()

    val totalSpacing = if (tabCount > 1) (tabCount - 1) * gapPx else 0f
    val contentWidth = availableWidthPx - totalSpacing
    val idealWidth = if (contentWidth <= 0f) minWidthPx else contentWidth / tabCount

    val tabWidth = when {
        contentWidth <= 0f || idealWidth < minWidthPx -> minWidthPx
        idealWidth > maxWidthPx ->
            if (maxWidthPx * tabCount + totalSpacing < availableWidthPx) idealWidth else maxWidthPx
        else -> idealWidth
    }
    return tabWidth.roundToInt()
}
