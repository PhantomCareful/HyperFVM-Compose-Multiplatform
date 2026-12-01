package com.careful.hyperfvm.compose.screen.luckyEgg

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggSection
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggShowItem
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.isTabletLayout
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.glass.ListView as GlassListView
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 网格的列间距，同时也是内容与页面左右边缘的距离。 */
private val GridSpacing = 12.dp

/** 奖品卡统一圆角：比大卡片小一档，密排时不显得笨重。 */
private val RewardCardCornerRadius = 16.dp

/** 奖品图与卡片边缘的距离：方格里留一圈呼吸位，图片不会顶到圆角。 */
private val RewardCardInsideMargin = 10.dp

/**
 * 分节标题的内边距：网格本身已有 12dp 内容边距，再加 16dp 正好与
 * `SmallTitle` 默认的 28dp 起笔对齐，和项目其它页面一致。
 */
private val SectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 手机竖屏每行 4 个。 */
private const val PortraitColumns = 4

/** 手机横屏与 PAD 竖屏每行 8 个。 */
private const val WideColumns = 8

/** PAD 横屏每行 10 个。 */
private const val TabletLandscapeColumns = 10

/**
 * 活动配置里 `<type id="1">` 是武器宝石：这一区的道具图取 0x24 高清版。
 * 同 id 的 0x14 图分辨率偏低，放进大网格里发虚；0x24 版实测体积约为两倍。
 */
private const val WeaponGemTypeId = 1

/**
 * 欢乐扭蛋的奖励清单页：按活动配置 `<ShowList>` 的分组展示全部奖品。
 *
 * 数据强依赖数据包：包内没有 `active_egg.xml` 时整页落到空态，提示先更新数据包。
 *
 * 每张卡是一张道具图，长按以 PlainTooltip 显示道具名称；卡片宽度按列数均分，
 * 高度与宽度相等（`aspectRatio(1f)`），所以任何一屏里所有卡都严格同尺寸。
 *
 * 列数：手机竖屏 4；手机横屏与 PAD 竖屏 8；PAD 横屏 10。
 * 右上角的目录按钮按版块标题跳转，手法与数据图合集页一致
 * （程序化滚动前先同步顶栏，落点再减掉顶栏高度）。
 * 武器宝石（配置 type 1）的道具图取 0x24 高清版，其余版块按默认取图顺序。
 */
@Composable
fun LuckyEggRewardListScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    // 先用仪表盘刷新时留下的解析结果渲染；进程被回收过才回数据包里再读一份。
    var state by remember { mutableStateOf(LuckyEggRepository.cached()) }
    var loadFinished by remember { mutableStateOf(state != null) }
    LaunchedEffect(Unit) {
        if (state == null) state = LuckyEggRepository.load(env)
        loadFinished = true
    }
    // 只有 Ready 才有可展示的奖品；Missing（包内没有文件或解析失败）走空态提示更新数据包。
    val activity = (state as? LuckyEggState.Ready)?.activity

    val windowSize = LocalWindowInfo.current.containerSize
    val isTablet = isTabletLayout()
    val landscape = windowSize.width > windowSize.height
    val columns = when {
        isTablet && landscape -> TabletLandscapeColumns
        isTablet || landscape -> WideColumns
        else -> PortraitColumns
    }

    // ==================== 目录菜单 ====================

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val gridState = rememberLazyGridState()
    val scrollBehavior = MiuixScrollBehavior()
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { gridState.topItemPosition() },
    )
    val sections = activity?.sections.orEmpty()
    // 每个版块标题在网格里的条目下标：每节占「1 个标题 + 全部奖品」条，与下面的声明顺序一致。
    val sectionStarts = remember(sections) {
        var index = 0
        sections.map { section -> index.also { index += 1 + section.items.size } }
    }
    var jumpTarget by remember { mutableIntStateOf(-1) }
    val indexMenu = remember(sections, sectionStarts) {
        if (sections.isEmpty()) {
            emptyList()
        } else {
            listOf(
                DropdownEntry(
                    items = sections.mapIndexed { index, section ->
                        DropdownItem(
                            text = section.title,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                // 程序化滚动不派发 nested scroll，先把顶栏同步到折叠态。
                                topBarSync.syncCollapsed()
                                jumpTarget = sectionStarts[index]
                            },
                        )
                    },
                ),
            )
        }
    }

    ScreenScaffold(
        title = "奖励清单",
        subtitle = "长按卡片查看道具名称",
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
        actions = {
            AppIconDropdownMenu(entries = indexMenu, enabled = sections.isNotEmpty()) {
                AppTopBarIcon(
                    base = MiuixIcons.ListView,
                    glass = MiuixIcons.Glass.GlassListView,
                    contentDescription = "目录",
                )
            }
        },
    ) { padding ->
        // 目录跳转的落点要减去顶栏高度：直接滚到 y=0 会被顶栏盖住。
        LaunchedEffect(jumpTarget) {
            val target = jumpTarget
            if (target < 0) return@LaunchedEffect
            val topInset = with(density) { padding.calculateTopPadding().roundToPx() }
            gridState.animateScrollToItem(target, -topInset)
            jumpTarget = -1
        }

        val current = activity
        when {
            current == null && !loadFinished -> LoadingState(padding)
            current == null -> EmptyState(padding, MissingConfigHint)
            current.sections.isEmpty() -> EmptyState(padding, EmptySectionsHint)
            else -> RewardGrid(
                sections = current.sections,
                columns = columns,
                gridState = gridState,
                padding = padding,
            )
        }
    }
}

/** 奖品网格：每个版块前放一个占满整行的分节标题。 */
@Composable
private fun RewardGrid(
    sections: List<LuckyEggSection>,
    columns: Int,
    gridState: LazyGridState,
    padding: PaddingValues,
) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(columns),
        // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = GridSpacing,
            end = GridSpacing,
            top = padding.calculateTopPadding() + GridSpacing,
            bottom = padding.calculateBottomPadding() + 32.dp,
        ),
        // 竖向间距由卡片自己的下边距提供，不用 Arrangement：否则标题与下方卡片之间会
        // 叠成「SmallTitle 的 8dp + 行间距 12dp」，不符合 miuix 的分节标题规范。
        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
    ) {
        sections.forEach { section ->
            item(
                key = "section/${section.typeId}",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                SmallTitle(text = section.title, insideMargin = SectionTitleMargin)
            }
            section.items.forEachIndexed { index, reward ->
                item(key = "reward/${section.typeId}/$index") {
                    RewardCard(
                        reward = reward,
                        // 武器宝石区取 0x24 高清版，大网格里图标不发虚。
                        preferHighRes = section.typeId == WeaponGemTypeId,
                        modifier = Modifier.padding(bottom = GridSpacing),
                    )
                }
            }
        }
    }
}

/**
 * 一张奖品卡：Card 里包一张道具图，长按显示名称。
 *
 * 卡片宽度由网格均分，`aspectRatio(1f)` 让高度跟着宽度走——同一行、跨行、
 * 换列数之后所有卡片仍然一样大。点击没有动作，但 SINK 按压反馈与水波纹都保留。
 *
 * 长按与周氪同款：提示卡只负责显示（[AppTooltipBox]），手势交给卡片自己派发，
 * 振动反馈由 [AppCard] 统一给出。
 */
@Composable
private fun RewardCard(
    reward: LuckyEggShowItem,
    preferHighRes: Boolean,
    modifier: Modifier = Modifier,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    AppTooltipBox(
        text = reward.name,
        state = tooltipState,
    ) {
        AppCard(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            cornerRadius = RewardCardCornerRadius,
            insideMargin = PaddingValues(RewardCardInsideMargin),
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = {},
            onLongPress = { scope.launch { tooltipState.show() } },
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ItemIcon(
                    id = reward.imageId,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = reward.name,
                    contentScale = ContentScale.Fit,
                    preferHighRes = preferHighRes,
                )
            }
        }
    }
}

// ==================== 加载 / 空状态 ====================

/** 还在读本地备份：居中转圈，不提前画空网格。 */
@Composable
private fun LoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        InfiniteProgressIndicator(size = 28.dp)
    }
}

/** 数据包里没有活动配置（或解析失败）：直接告诉用户该做什么。 */
private const val MissingConfigHint = "数据包中没有欢乐扭蛋活动配置，请先更新数据包"

/** 配置在但奖品清单为空：多半是旧包的残缺配置，同样指向更新数据包。 */
private const val EmptySectionsHint = "这份数据包的欢乐扭蛋奖品清单为空，请更新数据包后再试"

/** 配置里没有可用奖品，或数据包没装／没更新：给一句可执行的说明。 */
@Composable
private fun EmptyState(padding: PaddingValues, message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
    }
}
