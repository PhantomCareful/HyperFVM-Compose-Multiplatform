package com.careful.hyperfvm.compose.screen.dataCenter.weaponGem

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.weaponGem.WeaponGem
import com.careful.hyperfvm.compose.data.weaponGem.WeaponGemData
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.rememberLazyListStates
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** TabRow 在顶栏 bottomContent 里的上下留白，与食神谱目录页的取值一致。 */
private val TabRowVerticalPadding = 6.dp

/** 卡片文字与右侧武器图之间的间距（BasicComponent 的 start/center/end 间距）。 */
private val CardActionSpacing = 8.dp

/**
 * 武器宝石全能数据库目录页：
 * 按主武器 / 副武器 / 超级武器分成三页，顶栏下方用 TabRow 横向切换，页面间可左右滑动。
 * 武器数量不多，不设计搜索。
 *
 * 每把武器一张入口卡，排版参照防御卡全能数据库的入口卡：左侧武器名与游戏内描述，
 * 右侧放武器图（按图片自身像素尺寸展示，像素数当 dp 用）。数据与图片随数据包分发，
 * 详情页暂未实现，点击只保留按压反馈。
 *
 * TabRow 挂在 `ScreenScaffold` 的 `bottomContent` 槽位——与食神谱目录页一样，
 * 属于顶栏的一部分：跟着大标题一起折叠，并处于顶栏的模糊区域内。
 */
@Composable
fun WeaponGemIndexScreen(onBack: () -> Unit) {
    val settings = LocalAppSettings.current
    val pagerState = rememberPagerState(pageCount = { WeaponGemData.sections.size })
    val scope = rememberCoroutineScope()
    // 每个分组各存各的滚动位置：切 Tab 再切回来仍停在原处。
    val listStates = rememberLazyListStates(WeaponGemData.sections.size)

    ScreenScaffold(
        title = "武器宝石",
        // 带 TabRow 的页面统一固定小标题：顶栏下方常驻分段选择器，大标题再折一次会让内容跳一截。
        compactTitle = true,
        // 三页各自滚动，切页后顶栏状态追不上内容位置：模糊索性常驻。
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomContent = {
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = TabRowVerticalPadding),
            ) {
                val tabs = WeaponGemData.sections.map { it.title }
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                val onTabSelected: (Int) -> Unit = { index ->
                    scope.launch { pagerState.springAnimateToPage(index) }
                }
                // 主题风格切换时 TabRow 跟顶栏一起淡入淡出，不要瞬间换形。
                Crossfade(
                    targetState = settings.isGlassStyle,
                    animationSpec = tween(ThemeStyleFadeMillis),
                    label = "weaponGemTabRowStyle",
                ) { glassStyle ->
                    if (glassStyle) {
                        // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏。
                        GlassTabRow(
                            tabs = tabs,
                            selectedIndex = pagerState.targetPage,
                            onSelect = onTabSelected,
                            backdrop = LocalBlurBackdrop.current,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        // 取样层必须在这里读，不能在函数开头读：`LocalBlurBackdrop` 由 ScreenScaffold
                        // 提供在它自己的子组合里，本 composable 读到的是默认值 null。
                        val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                        // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface。
                        val colors = TabRowDefaults.tabRowColors(
                            backgroundColor = if (blurAvailable) {
                                Color.Transparent
                            } else {
                                MiuixTheme.colorScheme.surface
                            },
                        )
                        // 选中态跟 targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会途经中间页。
                        TabRow(
                            tabs = tabs,
                            selectedTabIndex = pagerState.targetPage,
                            onTabSelected = onTabSelected,
                            colors = colors,
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                // 与主界面一致：只有设置里打开「左右滑动切换页面」才允许手势翻页。
                userScrollEnabled = settings.pageUserScroll,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = PagerNavigationSpringSpec,
                ),
                key = { it },
            ) { page ->
                val section = WeaponGemData.sections[page]
                LazyColumn(
                    state = listStates[page],
                    // 铺满内容区：即使内容不满一屏，空白处的手势也能进列表，顶栏折叠与回弹才会响应。
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = padding.calculateTopPadding() + 12.dp,
                        // 底部留 150dp，滚到列表末尾时内容不会贴死在屏幕最下面。
                        bottom = padding.calculateBottomPadding() + 150.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = section.weapons,
                        key = { it.image },
                    ) { weapon ->
                        WeaponGemCardRow(weapon = weapon)
                    }
                }
            }
        }
    }
}

/**
 * 一把武器的入口卡：排版参照防御卡全能数据库的入口卡（AppCard + headline1 Medium 标题
 * + body2 摘要 + 右侧图片）。
 *
 * 左侧 headline1 Medium 武器名 + body2 摘要（游戏内描述），右侧是武器图，
 * 文字区与图片之间 8dp 间距。武器图按图片自身像素尺寸排版（像素数当 dp 用，
 * 与合集预览图同一口径）：位图加载完由 [PackImage] 报回真实尺寸，拿到之前不占位，
 * 数据包里缺图的武器也就自然留空。
 *
 * @param onClick 点击动作；目前详情页未实现，默认只为按压反馈保留空实现。
 */
@Composable
private fun WeaponGemCardRow(
    weapon: WeaponGem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    var imageSize by remember(weapon.image) { mutableStateOf(IntSize.Zero) }
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        insideMargin = BasicComponentDefaults.InsideMargin,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = weapon.name,
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (weapon.description.isNotEmpty()) {
                    Text(
                        text = weapon.description,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (imageSize != IntSize.Zero) {
                Spacer(modifier = Modifier.width(CardActionSpacing))
            }
            PackImage(
                id = weapon.image,
                modifier = Modifier.size(width = imageSize.width.dp, height = imageSize.height.dp),
                contentScale = ContentScale.Fit,
                onIntrinsicSize = { imageSize = it },
            )
        }
    }
}
