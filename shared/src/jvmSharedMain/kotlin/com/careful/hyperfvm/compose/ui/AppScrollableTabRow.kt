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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollHorizontal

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
        // GlassShadowBleed 给它可绘制的范围；轻透磨砂的 Tab 没有阴影，底部按常规 TabRow
        // 页面（食神谱合集等的 vertical 6dp）补 VerticalPadding——顶栏的模糊区
        // 要一直盖到这段留白，TabRow 下沿才不会直接贴住模糊的硬边界。
        val topBleed = if (glassStyle) GlassShadowBleed else 0.dp
        val bottomBleed = if (glassStyle) GlassShadowBleed else AppScrollableTabRowDefaults.VerticalPadding
        // Tab 间距：玻璃胶囊之间 12dp，miuix TabRow 默认 9dp，行宽估算跟着它走。
        val tabGap = if (glassStyle) GlassTabRowDefaults.TabGap else FrostedTabGap
        val sideInset = AppScrollableTabRowDefaults.SideInset
        BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            val rowWidth = maxOf(
                maxWidth - sideInset * 2,
                minTabWidth * tabs.size + tabGap * (tabs.size - 1),
            )
            val scrollState = rememberScrollState()
            val density = LocalDensity.current
            val insetPx = with(density) { sideInset.toPx() }
            val stepPx = with(density) { (minTabWidth + tabGap).toPx() }
            val tabPx = with(density) { minTabWidth.toPx() }
            val viewportPx = with(density) { maxWidth.toPx() }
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
                        // 定宽成内容宽：宽度刚好等于整行 Tab，miuix 内部的 LazyRow 无路可滚，
                        // 横向滑动全部交给外层容器，左右留白才会跟着一起滑走。
                        TabRow(
                            tabs = tabs,
                            selectedTabIndex = selected,
                            onTabSelected = onSelect,
                            modifier = Modifier.width(rowWidth),
                            colors = colors,
                            minWidth = minTabWidth,
                            itemSpacing = tabGap,
                        )
                    }
                }
            }
        }
    }
}
