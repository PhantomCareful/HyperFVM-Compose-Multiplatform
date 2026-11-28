package com.careful.hyperfvm.compose.screen.dataCenter.cookery

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.cookery.CookeryData
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.navigation.rememberNavExpansionTarget
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.rememberLazyListStates
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** TabRow 在顶栏 bottomContent 里的上下留白，与防御卡目录页搜索框区块的取值一致。 */
private val TabRowVerticalPadding = 6.dp

/**
 * 食神谱合集目录页，对应 Java 版 `CookeryIndexActivity`：
 * 按上等佳肴 / 秘制佳肴 / 极品佳肴分成三页，顶栏下方用 TabRow 横向切换，
 * 页面间也可以左右滑动（[HorizontalPager]）；点卡片进入独立详情页 [Route.CookeryDetail]
 * （不用弹层：miuix 弹层开合期间会盖一层满屏指针拦截层，收起后紧接着的点击会被吞）。
 *
 * 分段选择器挂在 `ScreenScaffold` 的 `bottomContent` 槽位——与防御卡目录页的搜索框一样，
 * 属于顶栏的一部分：跟着大标题一起折叠，并处于顶栏的模糊区域内。
 */
@Composable
fun CookeryIndexScreen(onBack: () -> Unit) {
    val settings = LocalAppSettings.current
    val navigator = LocalNavigator.current
    val pagerState = rememberPagerState(pageCount = { CookeryData.sections.size })
    val scope = rememberCoroutineScope()
    // 每个分组各存各的滚动位置：切 Tab 再切回来仍停在原处；
    // 走 saveable，压详情页再一路回来也不会滚回顶部。
    val listStates = rememberLazyListStates(CookeryData.sections.size)

    ScreenScaffold(
        title = "食神谱合集",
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
                val tabs = CookeryData.sections.map { it.title }
                // 点 Tab 用弹簧动画翻页，左右滑动时选中态也同步。
                val onTabSelected: (Int) -> Unit = { index ->
                    scope.launch { pagerState.springAnimateToPage(index) }
                }
                // 主题风格切换时 TabRow 跟顶栏一起淡入淡出，不要瞬间换形。
                Crossfade(
                    targetState = settings.isGlassStyle,
                    animationSpec = tween(ThemeStyleFadeMillis),
                    label = "cookeryTabRowStyle",
                ) { glassStyle ->
                    if (glassStyle) {
                        // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏（GlassTabRow 读顶栏上下文）。
                        GlassTabRow(
                            tabs = tabs,
                            selectedIndex = pagerState.targetPage,
                            onSelect = onTabSelected,
                            backdrop = LocalBlurBackdrop.current,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        // 取样层必须在这里读，不能在函数开头读：`LocalBlurBackdrop` 由 ScreenScaffold
                        // 提供在它自己的子组合里，而本 composable 的调用点（NavDisplay 的 entry）
                        // 在提供者之外，那时读到的是 staticCompositionLocalOf 的默认值 null。
                        val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                        // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface，
                        // 与顶栏一致。
                        val colors = TabRowDefaults.tabRowColors(
                            backgroundColor = if (blurAvailable) {
                                Color.Transparent
                            } else {
                                MiuixTheme.colorScheme.surface
                            },
                        )
                        // 选中态跟 targetPage 而不是 currentPage：弹簧动画跨页时 currentPage 会
                        // 途经中间页（从第 1 切第 3 会先亮第 2），targetPage 在动画启动时就是终点。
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
                // 与主界面一致：只有设置里打开「左右滑动切换页面」才允许手势翻页，
                // Tab 点击走的程序化动画不受影响。
                userScrollEnabled = settings.pageUserScroll,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = PagerNavigationSpringSpec,
                ),
                key = { it },
            ) { page ->
                val section = CookeryData.sections[page]
                LazyColumn(
                    state = listStates[page],
                    // 铺满内容区：即使内容不满一屏，空白处的手势也能进列表，顶栏折叠与回弹才会响应。
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = padding.calculateTopPadding() + 12.dp,
                        // 底部与 Java 版一致留 150dp，滚到列表末尾时内容不会贴死在屏幕最下面。
                        bottom = padding.calculateBottomPadding() + 150.dp,
                    ),
                ) {
                    itemsIndexed(
                        items = section.cards,
                        key = { cardIndex, _ -> "card-$page-$cardIndex" },
                    ) { _, card ->
                        // 一镜到底的起点绑定这次入栈实际使用的 key：同一食神谱已经在栈里时会换实例号。
                        val target = rememberNavExpansionTarget(Route.CookeryDetail(card.image))
                        AboutContentCard(modifier = Modifier.navExpansionSource(target)) {
                            ArrowPreference(
                                title = card.name,
                                summary = card.description,
                                startAction = {
                                    PackImage(
                                        id = card.image,
                                        modifier = Modifier.padding(end = 12.dp).size(44.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                },
                                onClick = {
                                    navigator.push(target)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
