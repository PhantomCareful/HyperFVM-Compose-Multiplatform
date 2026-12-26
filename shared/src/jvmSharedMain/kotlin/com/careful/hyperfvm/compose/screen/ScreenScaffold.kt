package com.careful.hyperfvm.compose.screen

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.GlassMenuHost
import com.careful.hyperfvm.compose.ui.GlassMenuHostState
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.LocalGlassMenuHost
import com.careful.hyperfvm.compose.ui.LocalOverlayBackdrop
import com.careful.hyperfvm.compose.ui.LocalRailContentInset
import com.careful.hyperfvm.compose.ui.LocalRailTitleAlpha
import com.careful.hyperfvm.compose.ui.TopBarScrollSync
import com.careful.hyperfvm.compose.ui.isWideLayout
import com.careful.hyperfvm.compose.ui.rememberAppBlurBackdrop
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 每个一级页面的通用脚手架：顶栏（带模糊）+ 内容区。
 *
 * [outerPadding] 由外层 Pager 传入，只取它的 bottom（底部导航占用的高度）；
 * 顶栏与状态栏的安全区由内层 Scaffold 自己算。
 *
 * [onBack] 非 null 时顶栏左侧渲染返回按钮（二级页面用）。
 *
 * [navigationIcon] 是返回按钮之外的自定义左上角槽位（如仪表盘的收件箱入口）；
 * 两者都给时返回按钮优先——它承载的是「退出当前页」，不该被别的东西顶掉。
 *
 * [compactTitle] 为 true 时顶栏固定用小标题样式：内容不滚动的页面用，
 * 大标题永远不会折叠成小标题，直接用收起后的形态。
 *
 * [forceFrostedTopBar] 为 true 时顶栏固定用「未开启高级材质」的轻透磨砂形态，
 * 不受主题风格影响：内嵌网页这类需要网页内容自己当导航的页面用它，
 * 避免玻璃顶栏的材质 / 浮起胶囊与网页内容抢视觉。
 *
 * [disableBlurBackdrop] 为 true 时不再给内容区挂模糊取样层，顶栏与弹层退化为
 * 不透明实色。内嵌 WebView 的页面必须传：WebView 是原生视图，被录进离屏图层后
 * 每帧重录会整页闪烁，弹窗（如带 backdrop-filter 的遮罩）也会渲染异常。
 *
 * [topBarColor] / [topBarContentColor] 是轻透磨砂顶栏的动态底色与内容色（内置浏览器
 * 按网页内容取色用）：null 时走主题默认的 surface / onBackground；只作用于轻透磨砂
 * 顶栏，柔光玻璃顶栏不受影响。
 *
 * [persistentTopBarBlur] 为 true 时顶栏模糊带与按钮浮起常驻，不再跟内容滚动走。
 * 带 TabRow 的页面每个 Tab 各有一份独立的滚动位置，顶栏状态却只有一份：
 * 在一个 Tab 滑回顶部会把模糊清掉，切回另一个仍停在半截的 Tab 时模糊不会自己回来。
 * 这类页面索性让模糊一直都在，不随任何一页的滚动状态切换。
 *
 * [scrollBehavior] 默认由脚手架自己创建；需要程序化滚动时（如目录菜单跳转）
 * 可由调用方传入同一实例，手动同步顶栏的折叠状态。
 *
 * [contentScroll] 由 `rememberTopBarScrollSync` 提供：柔光玻璃顶栏的按钮浮起由它
 * 按列表真实位置现算（组合阶段读），不依赖 miuix 在手势与 fling 里改写的
 * `contentOffset`——那条路径是先写脏、下一帧才修正，中间会闪一帧（前进惯性滚动时
 * 尤其明显）。顶栏的模糊带由 `collapsedFraction` 驱动，同步器负责把折叠状态与
 * 列表位置对齐；不传时退回读 `scrollBehavior.state`。
 *
 * [attachScrollBehavior] 为 false 时脚手架不再自己挂顶栏的 nested scroll 连接，
 * 改由内容里的 PullToRefresh 接管：它需要在 post 阶段先展开顶栏、再把剩余的下拉量
 * 交给刷新指示器。两边都挂同一个 behavior 会让折叠速度翻倍。
 * 桌面端内容不套下拉刷新（[com.careful.hyperfvm.compose.ui.AppPullToRefresh] 直接放行内容），
 * 这类页面要传 `isDesktopPlatform`，把连接还给脚手架，鼠标滚轮滚动时顶栏照常折叠。
 *
 * [onRefresh] 与 [refreshing] 只在桌面端生效：miuix 的手势会话只认触摸，鼠标拖不出
 * 下拉刷新，所以桌面端把刷新入口挂到顶栏右侧的按钮上。刷新中按钮换成细环并禁用。
 *
 * [bottomContent] 挂在顶栏标题下方、属于顶栏的一部分：它会跟着大标题一起折叠，
 * 并且同样落在顶栏的模糊层里（搜索框这类需要悬浮感又不失去模糊的控件放这里）。
 * 顶栏高度（含 bottomContent）会算进内容区的 top padding。柔光玻璃下
 * [GlassTopAppBar] 的渐变模糊带按库默认的 bandOverhang 越过 bottomContent 底边再收尾。
 *
 * [bottomBar] 是贴屏幕底部的常驻栏（如详情页的版块切换）：由 Scaffold 摆放，
 * 属于内容区的相反一端，栏高会算进内容区的 bottom padding。存在 bottomBar 时
 * miuix 不再替它处理底部安全区，栏要自己吃：导航类底栏直接用 `AppBottomBar`，
 * 四种样式都自带系统栏避让。
 *
 * [overlay] 是内容区上方的悬浮层，但**不参与越界回弹位移**：overScrollVertical
 * 会用 placeWithLayer 平移内容，需要绝对固定位置的控件（如目录页的字母索引条）
 * 必须放在这里，否则回弹时会被一起拖动。
 *
 * [snackbarHost] 挂在 Scaffold 底部的提示宿主：带 Action 的 Snackbar 走这里，
 * miuix 会把它抬到底栏 / 导航栏安全区之上。
 *
 * [floatingActionButton] 是右下角的悬浮按钮槽位：由 miuix Scaffold 摆放，
 * 自带底边距与导航栏安全区避让，位置不随越界回弹移动。
 */
@Composable
fun ScreenScaffold(
    title: String,
    outerPadding: PaddingValues,
    subtitle: String = "",
    compactTitle: Boolean = false,
    forceFrostedTopBar: Boolean = false,
    disableBlurBackdrop: Boolean = false,
    topBarColor: Color? = null,
    topBarContentColor: Color? = null,
    persistentTopBarBlur: Boolean = false,
    onBack: (() -> Unit)? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    scrollBehavior: ScrollBehavior = MiuixScrollBehavior(),
    contentScroll: TopBarScrollSync? = null,
    attachScrollBehavior: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false,
    bottomContent: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    overlay: @Composable BoxScope.(PaddingValues) -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val settings = LocalAppSettings.current
    // 宽屏玻璃侧栏浮在页面之上：页面铺满整窗，内容与顶栏内容从侧栏右缘开始。
    // inset 只在布局阶段读取，侧栏展开 / 收起的每一帧只重排、不重组。
    val railContentInset = LocalRailContentInset.current
    // 顶栏的模糊取样层只包内容区；顶栏本身留在 topBar 槽里，与它是兄弟关系。
    // 两者一旦变成父子，记录中的图层就会引用自己，RenderThread 栈溢出。
    // 内嵌 WebView 的页面禁用这一层（见 [disableBlurBackdrop]）：原生视图被录进
    // 离屏图层后每帧重录，屏幕上的网页会不停闪烁。
    val backdrop = rememberAppBlurBackdrop().takeIf { !disableBlurBackdrop }
    // 弹层整窗层：包住整块 Scaffold（顶栏、内容、snackbar、FAB）。
    // 玻璃对话框会被抬到应用最外层 Scaffold 的 popupHost 里渲染，位于这一层之外，
    // 所以既能采到顶栏，又不会把弹层自己录进去（取样环会直接栈溢出）；
    // 底部弹层默认挂在本页 Scaffold 里、落在这层的录制范围内，改用内容区层取样。
    // 主 tab 页由 MainPager 在外层统一提供一层含底栏的整窗层，这里不再重复录；
    // 轻透磨砂没有玻璃弹层，也不必多录一层。
    val outerOverlayBackdrop = LocalOverlayBackdrop.current
    val ownOverlayBackdrop = if (!disableBlurBackdrop && outerOverlayBackdrop == null && settings.isGlassStyle) {
        rememberAppBlurBackdrop()
    } else {
        null
    }
    // 柔光玻璃弹出菜单挂在应用根宿主（应用最外层 Scaffold 的 RootPopupHostLayer 提供，
    // 位于 Pager、底栏与侧栏之上，根 popupHost 之下）：菜单的全屏遮罩要盖住整窗，
    // 宿主也不能与 HorizontalPager 同子树，否则在面板里横滑会被 Pager 接走，
    // 面板留屏并跟着锚点变形。这里直接复用根宿主；
    // 只有没有根宿主的独立舞台（预热、预览等）才退回页面内宿主。
    val rootGlassMenuHost = LocalGlassMenuHost.current
    val glassMenuHost = remember(rootGlassMenuHost) {
        rootGlassMenuHost ?: GlassMenuHostState()
    }
    // 回弹位移写给顶栏状态：越界回弹把内容推得碰进顶栏时，模糊带与按钮浮起也要跟着出现，
    // 而 GlassTopAppBar 的弹性材质也读这个字段。
    // 回调必须在组合之间保持同一实例：overScrollVertical 检测到引用变化会先清零点再回放，
    // 每次重组换新 lambda 会让顶栏状态反复抖动。
    val onOverscroll = remember(scrollBehavior) {
        { offset: Float -> scrollBehavior.state.overscrollOffset = offset }
    }

    CompositionLocalProvider(
        LocalBlurBackdrop provides backdrop,
        LocalOverlayBackdrop provides (ownOverlayBackdrop ?: outerOverlayBackdrop),
        LocalGlassMenuHost provides glassMenuHost,
    ) {
        // 玻璃菜单宿主包在 Scaffold **外面**：miuix 的 Scaffold 把 topBar 画在 content
        // 之上，宿主若落在 content 里，面板会被标题、搜索框盖住。这里让面板与整块
        // Scaffold 平级、后绘制，才能浮在顶栏之上。
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (ownOverlayBackdrop != null) {
                            Modifier.layerBackdrop(ownOverlayBackdrop)
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        BlurredTopAppBar(
                            title = title,
                            subtitle = subtitle,
                            compactTitle = compactTitle,
                            forceFrostedTopBar = forceFrostedTopBar,
                            topBarColor = topBarColor,
                            topBarContentColor = topBarContentColor,
                            persistentTopBarBlur = persistentTopBarBlur,
                            scrollBehavior = scrollBehavior,
                            contentScroll = contentScroll,
                            onBack = onBack,
                            leadingIcon = navigationIcon,
                            actions = actions,
                            onRefresh = onRefresh,
                            refreshing = refreshing,
                            bottomContent = bottomContent,
                        )
                    },
                    snackbarHost = snackbarHost,
                    bottomBar = { bottomBar?.invoke() },
                    floatingActionButton = { floatingActionButton?.invoke() },
                ) { innerPadding ->
                    val padding = PaddingValues(
                        top = innerPadding.calculateTopPadding(),
                        // 一级页由外层 Pager 报底栏高度；二级页全屏，自己吃 Scaffold 的底部安全区。
                        bottom = maxOf(
                            innerPadding.calculateBottomPadding(),
                            outerPadding.calculateBottomPadding(),
                        ),
                    )
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                // 取样层放在回弹位移的外层：overScrollVertical 用 placeWithLayer 平移内容，
                                // 记录层要拍到位移后的画面，顶栏采样才不会与内容错位。
                                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                                // 下面三个连接点的顺序：
                                // 震动 → 越界回弹 → 顶栏折叠。
                                // 震动靠 onPostFling 判定边界，必须能收到子级没消费掉的剩余速度。
                                .then(if (settings.scrollEndHaptic) Modifier.scrollEndHaptic(HapticFeedbackType.TextHandleMove) else Modifier)
                                // overScrollVertical 是内容不满一屏时唯一的回弹来源：Compose 的 scrollable 在
                                // canScrollForward/Backward 都为 false 时会跳过 overscrollEffect.applyToScroll，
                                // 但 nested scroll 仍照常派发，普通 NestedScrollConnection 能接住剩余 delta。
                                // 位移同时存进 scrollBehavior.state.overscrollOffset：顶栏要知道内容是否
                                // 被回弹推进了顶栏区域。
                                .overScrollVertical(onOffsetChanged = onOverscroll)
                                .then(
                                    if (attachScrollBehavior) {
                                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            // 宽屏玻璃侧栏不占列：页面铺满整窗，内容从侧栏右缘开始。
                            // 轻透磨砂的侧栏由外层 Pager 给整页让位，这里不再缩。
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (settings.isGlassStyle) {
                                            Modifier.railContentInset(railContentInset)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                content(padding)
                            }
                        }
                        // 回弹位移之外：这里的控件位置绝对固定，不会被 overScrollVertical 拖动。
                        overlay(padding)
                    }
                }
            }
            if (rootGlassMenuHost == null) {
                // 独立舞台的兜底宿主：与内容取样层是兄弟节点，面板取样页面背板不会录到自己。
                GlassMenuHost(glassMenuHost)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlurredTopAppBar(
    title: String,
    subtitle: String,
    compactTitle: Boolean,
    forceFrostedTopBar: Boolean,
    topBarColor: Color?,
    topBarContentColor: Color?,
    persistentTopBarBlur: Boolean,
    scrollBehavior: ScrollBehavior,
    contentScroll: TopBarScrollSync?,
    onBack: (() -> Unit)?,
    leadingIcon: (@Composable () -> Unit)?,
    actions: @Composable RowScope.() -> Unit,
    onRefresh: (() -> Unit)?,
    refreshing: Boolean,
    bottomContent: (@Composable () -> Unit)?,
) {
    val settings = LocalAppSettings.current
    val backdrop = LocalBlurBackdrop.current
    // 宽屏玻璃侧栏收起后，顶栏内容（标题 / 按钮 / bottomContent）跟着让位；
    // band 是布局的兄弟节点，不受它影响，模糊带仍然铺满整窗。
    val railContentInset = LocalRailContentInset.current
    val isWide = isWideLayout()
    // 主题风格决定顶栏形态，不允许混搭：柔光玻璃 = OS4 Glass 渐进模糊顶栏，
    // 轻透磨砂 = 高斯模糊顶栏（模糊关掉时退化为实色）。
    // [forceFrostedTopBar] 让个别页面（内嵌网页）不受主题风格影响，固定用轻透磨砂。
    val glass = !forceFrostedTopBar && settings.isGlassStyle
    // 模糊生效的前提：设置里开着，且取样层可用（RuntimeShader 设备）。
    // 集中成这一个可空值，下面两个分支直接用，不各自拼条件。
    val blurBackdrop = backdrop?.takeIf { settings.enableBlur }

    val navigationIcon: @Composable () -> Unit = {
        if (onBack != null) {
            if (glass) {
                GlassIconButton(onClick = onBack) {
                    Icon(
                        // 玻璃路线用只有折角的 ChevronBackward；带柄的左箭头是
                        // 轻透磨砂那一档的写法，圆钮里会显柄太长。
                        imageVector = AppIcons.GlassChevronBackward,
                        contentDescription = "返回",
                    )
                }
            } else {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = AppIcons.Back,
                        contentDescription = "返回",
                    )
                }
            }
        } else if (leadingIcon != null) {
            leadingIcon()
        }
    }

    // 桌面端补一个刷新入口：miuix 的下拉手势只认触摸，鼠标拖不出刷新。
    // 刷新中换成细环并禁用，避免重复触发。
    val refresh = onRefresh
    val barActions: @Composable RowScope.() -> Unit = {
        actions()
        if (isDesktopPlatform && refresh != null) {
            AppTopBarIconButton(
                onClick = { if (!refreshing) refresh() },
                enabled = !refreshing,
            ) {
                if (refreshing) {
                    // 取和旁边图标同一个内容色，深浅色主题下才不会突然变成一块灰。
                    InfiniteProgressIndicator(color = LocalContentColor.current)
                } else {
                    AppTopBarIcon(
                        base = AppIcons.Refresh,
                        glass = AppIcons.GlassRefresh,
                        contentDescription = "刷新",
                    )
                }
            }
        }
    }
    // 柔光玻璃的按钮是带圆形背板的玻璃圆钮，紧贴会连成一条胶囊；
    // 在相邻两个按钮之间留一小段空隙。
    val spacedActions: @Composable RowScope.() -> Unit = if (glass) {
        {
            Row(
                horizontalArrangement = Arrangement.spacedBy(GlassActionSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                barActions()
            }
        }
    } else {
        barActions
    }

    // 主题风格切换时顶栏整体淡入淡出，不要瞬间换形。
    Crossfade(
        targetState = glass,
        animationSpec = tween(ThemeStyleFadeMillis),
        label = "topBarStyle",
    ) { glassStyle ->
        if (glassStyle) {
            // 柔光玻璃顶栏自带三层：滚动后浮现的渐进模糊带、浮起后向玻璃胶囊过渡的按钮、
            // 以及折叠时标题的模糊过渡。backdrop 为 null（模糊关闭 / 设备不支持 RuntimeShader）
            // 时它自己退到半透明实色渐变带，不需要我们再垫分支。
            //
            // 模糊只交给内建带，不自垫常驻层：内建带紧贴
            // 顶栏底边收尾，未滚动时 alpha = 0，只有真正钻进顶栏的内容才会被模糊。自己再叠
            // 一层比顶栏高出一截的常驻带，会把还没进顶栏的内容顶部一起糊掉——小标题状态下
            // 尤其明显。带本身按两种进度浮现：可折叠时跟 `collapsedFraction` 走，大标题
            // 折到底正好满强度；固定小标题（宽屏 / compactTitle）没有可折叠的高度差，
            // 改由 100ms 的 mask 过渡从 0 拉到 1。
            // 有 contentScroll 时走显式重叠态重载：按钮浮起按列表真实位置现算，
            // 绕开 miuix 在手势 / fling 中改写 contentOffset 的时序窗口——
            // 那条路径会先写脏（如 onPostFling 清零），下一帧才被同步器修正，中间闪一帧。
            // 可折叠顶栏的模糊带由 collapsedFraction 驱动，内容不足一屏时的越界由
            // overscrollOffset 兜底。
            val scrolledState = remember(contentScroll, scrollBehavior) {
                derivedStateOf {
                    contentScroll?.isContentScrolled() ?: (scrollBehavior.state.contentOffset < -1f)
                }
            }
            // 带 TabRow 的页面模糊常驻：各 Tab 各自滚动，一份顶栏状态跟不上切页后的内容位置。
            val isContentScrolled = persistentTopBarBlur || scrolledState.value
            GlassTopAppBar(
                title = title,
                isContentScrolled = isContentScrolled,
                subtitle = subtitle,
                expandable = !(isWide || compactTitle),
                progressiveBlur = true,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                defaultWindowInsetsPadding = !isWide,
                // 宽屏侧栏占住左侧时，标题、按钮与 bottomContent 一起右移；
                // 模糊带本身不跟着缩。
                contentModifier = Modifier.railContentInset(railContentInset),
                // 宽屏玻璃侧栏收起成胶囊后，胶囊就落在顶栏标题的位置上，
                // 标题跟着展开进度淡出（默认 1f，窄屏与二级页不受影响）。
                titleAlpha = LocalRailTitleAlpha.current,
                navigationIcon = navigationIcon,
                actions = spacedActions,
                // 带子高度在库内是「覆盖高度 + bandOverhang」，不传就取库默认的
                // GlassTopAppBarDefaults.BandOverhang（10dp），模糊带越过 bottomContent 底边再渐隐。
                bottomContent = bottomContent ?: {},
            )
        } else {
            FrostedTopAppBar(
                title = title,
                subtitle = subtitle,
                compactTitle = compactTitle,
                isWide = isWide,
                backdrop = blurBackdrop,
                scrollBehavior = scrollBehavior,
                topBarColor = topBarColor,
                topBarContentColor = topBarContentColor,
                navigationIcon = navigationIcon,
                actions = spacedActions,
                bottomContent = bottomContent,
            )
        }
    }
}

/**
 * 轻透磨砂的顶栏：统一走 [TopAppBar]，宽屏 / compactTitle 时用
 * `expandable = false` 固定成小标题；模糊开启时垫一层高斯模糊。
 *
 * 抽成独立 composable 是因为要跟着主题风格淡入淡出：分支里不能再提前 return。
 */
@Composable
private fun FrostedTopAppBar(
    title: String,
    subtitle: String,
    compactTitle: Boolean,
    isWide: Boolean,
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior,
    topBarColor: Color?,
    topBarContentColor: Color?,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    bottomContent: (@Composable () -> Unit)?,
) {
    // 动态内容色要同时覆盖 LocalContentColor：顶栏里的返回 / 动作图标默认取主题的
    // onBackground，底色跟着网页变深 / 变浅后，图标不跟着切会看不清。
    val bar: @Composable (Color) -> Unit = { color ->
        CompositionLocalProvider(
            LocalContentColor provides (topBarContentColor ?: LocalContentColor.current),
        ) {
            // 宽屏 / 固定小标题不用 SmallTopAppBar，改用 TopAppBar(expandable = false)；
            // 标题与按钮位置采用 AdaptiveTopAppBar 的布局。
            TopAppBar(
                title = title,
                subtitle = subtitle,
                color = color,
                titleColor = topBarContentColor ?: MiuixTheme.colorScheme.onSurface,
                expandable = !(isWide || compactTitle),
                scrollBehavior = scrollBehavior,
                defaultWindowInsetsPadding = !isWide,
                navigationIcon = navigationIcon,
                actions = actions,
                bottomContent = bottomContent ?: {},
            )
        }
    }

    val surface = topBarColor ?: MiuixTheme.colorScheme.surface
    if (backdrop == null) {
        bar(surface)
        return
    }

    // 轻透磨砂固定高斯模糊：整条顶栏（含 bottomContent）垫一层 25f 的 textureBlur。
    Box(
        modifier = Modifier.textureBlur(
            backdrop = backdrop,
            shape = RectangleShape,
            blurRadius = 25f,
            colors = BlurDefaults.blurColors(
                blendColors = listOf(BlendColorEntry(color = surface.copy(0.8f))),
            ),
        ),
    ) {
        bar(Color.Transparent)
    }
}

/**
 * 主题风格切换时的淡入淡出时长。
 *
 * 顶栏、底栏、侧栏与顶栏下方的 TabRow 共用同一节奏：同一帧里换材质，整页才像一起过渡。
 */
internal const val ThemeStyleFadeMillis = 220

/** 柔光玻璃顶栏里相邻两个图标按钮的间距。 */
private val GlassActionSpacing = 8.dp

/**
 * 把内容整体右移并缩窄 [inset]，页面本身保持整窗大小。
 *
 * 宽屏玻璃侧栏浮在页面之上，只有内容与顶栏内容让位：背景、取样层与顶栏模糊带都铺满
 * 整窗，模糊带左侧才不会截出一条竖线。宽度在布局阶段读，侧栏折叠的每一帧只重排、
 * 不重组。
 */
private fun Modifier.railContentInset(inset: () -> Dp): Modifier = layout { measurable, constraints ->
    val left = inset().roundToPx().coerceIn(0, constraints.maxWidth)
    val placeable = measurable.measure(
        constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth - left),
    )
    // 宽度保持整窗：顶栏的模糊带按前景宽度铺开，缩窄会把带截短。
    // 高度跟子节点走：顶栏只占自己的高度，用 maxHeight 会把顶栏撑成整屏，
    // Scaffold 的 top padding 跟着变成整屏，内容会被整个推到屏幕底部。
    layout(constraints.maxWidth, placeable.height.coerceAtLeast(constraints.minHeight)) {
        placeable.place(left, 0)
    }
}

/**
 * 空界面占位内容。等各页面接入真实内容后逐个替换。
 */
@Composable
fun PlaceholderContent(
    padding: PaddingValues,
    icon: ImageVector,
    title: String,
    description: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MiuixTheme.colorScheme.onBackgroundVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MiuixTheme.textStyles.title2,
            color = MiuixTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
    }
}
