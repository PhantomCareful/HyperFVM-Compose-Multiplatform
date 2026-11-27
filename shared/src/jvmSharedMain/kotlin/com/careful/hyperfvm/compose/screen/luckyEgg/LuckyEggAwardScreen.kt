package com.careful.hyperfvm.compose.screen.luckyEgg

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.itemQuery.BagEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggAward
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIconDropdownMenu
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.glass.ListView as GlassListView
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 内容与页面左右边缘的距离，也是卡片之间的竖向间距。 */
private val ContentSpacing = 12.dp
private val CardGap = 8.dp

/** 卡片圆角，与项目其它内容卡一致。 */
private val CardCornerRadius = 20.dp

/** 道具图尺寸：BasicComponent 一行的高度里放得下，也不至于比标题还大。 */
private val AwardIconSize = 48.dp

/**
 * 分节标题的内边距：列表已有 12dp 左右边距，再加 16dp 正好是
 * `SmallTitle` 默认的 28dp 起笔位置。
 */
private val SectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/**
 * 一档累计奖励解析后的内容。
 *
 * [gift] 是礼包在道具表里的条目，[rows] 是它的固定内容；礼包缺失或解析不出内容时
 * [rows] 为空，界面回退成展示礼包本身。
 */
private data class AwardSection(
    val award: LuckyEggAward,
    val gift: ItemEntry?,
    val rows: List<BagEntry>,
) {
    /** 这一节在 LazyColumn 里占的条目数：1 个标题 + 至少 1 张卡。 */
    val itemCount: Int get() = 1 + rows.size.coerceAtLeast(1)
}

/**
 * 欢乐扭蛋的累计好礼页：按 `<awards>` 的档位展示每档礼包的实际内容。
 *
 * 活动配置只给了礼包 id，这里先用 [ItemQueryRepository] 读 card_desc.xml，
 * 按 id 找到礼包道具，再把描述里拆出的固定内容（[ItemEntry.bag]）逐条展示：
 * 每档一个 `SmallTitle`（配置里的 `des`，如「累计扭蛋10次」），每条内容一张
 * 卡片，标题是「道具名称×数量」、摘要是道具描述，右侧是道具图。
 *
 * 礼包在道具表里查不到、或描述解析不出内容时，回退成展示礼包本身，
 * 至少让每一档都有东西可看，不出现空版块。
 *
 * 数据强依赖数据包：包内没有 `active_egg.xml` 时整页落到空态，提示先更新数据包；
 * 礼包明细同时依赖同一版的 card_desc.xml，两者由同一次数据包更新一起换新。
 *
 * 右上角的目录按钮按档位跳转，手法与数据图合集页一致。
 */
@Composable
fun LuckyEggAwardScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    // 活动配置：仪表盘刷新时已解析过，进程回收后才回数据包里再读一份。
    var state by remember { mutableStateOf(LuckyEggRepository.cached()) }
    // card_desc.xml 解析出的道具表，按图片 id 建索引：礼包内容行的 itemId 直接查它。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    var loadFinished by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (state == null) state = LuckyEggRepository.load(env)
        // 道具表读取失败只影响礼包明细：回退成展示礼包本身，不阻断页面。
        val items = runCatching { ItemQueryRepository.ensureLoaded(env) }.getOrDefault(emptyList())
        itemsById = withContext(Dispatchers.Default) { items.associateBy { it.id } }
        loadFinished = true
    }
    // 只有 Ready 才有可展示的档位；Missing（包内没有文件或解析失败）走空态提示更新数据包。
    val activity = (state as? LuckyEggState.Ready)?.activity

    // ==================== 档位解析 ====================

    val sections = remember(activity, itemsById) {
        activity?.awards.orEmpty().map { award ->
            val gift = itemsById[award.giftId]
            AwardSection(
                award = award,
                gift = gift,
                rows = gift?.bag?.entries.orEmpty(),
            )
        }
    }

    // ==================== 目录菜单 ====================

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior()
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )
    // 每档标题在列表里的下标：按上面「标题 + 至少一张卡」的条目数累计。
    val sectionStarts = remember(sections) {
        var index = 0
        sections.map { section -> index.also { index += section.itemCount } }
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
                            text = section.award.title,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.Confirm)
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
        title = "累计好礼",
        subtitle = "累计扭蛋达到指定次数即可领取",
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
            listState.animateScrollToItem(target, -topInset)
            jumpTarget = -1
        }

        when {
            !loadFinished -> LoadingState(padding)
            activity == null -> EmptyState(padding, MissingConfigHint)
            sections.isEmpty() -> EmptyState(padding, EmptyAwardsHint)
            else -> AwardList(
                sections = sections,
                itemsById = itemsById,
                listState = listState,
                padding = padding,
            )
        }
    }
}

/** 累计奖励列表：每档一个分节标题，下面是礼包内容的卡片。 */
@Composable
private fun AwardList(
    sections: List<AwardSection>,
    itemsById: Map<String, ItemEntry>,
    listState: LazyListState,
    padding: PaddingValues,
) {
    LazyColumn(
        state = listState,
        // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = ContentSpacing,
            end = ContentSpacing,
            top = padding.calculateTopPadding() + ContentSpacing,
            bottom = padding.calculateBottomPadding() + 32.dp,
        ),
        // 竖向间距由卡片自己的下边距提供，不用 Arrangement：否则标题与下方卡片之间会
        // 叠成「SmallTitle 的 8dp + 卡片间距」，不符合 miuix 的分节标题规范。
    ) {
        sections.forEach { section ->
            val award = section.award
            item(key = "award/${award.posId}") {
                SmallTitle(text = award.title, insideMargin = SectionTitleMargin)
            }
            if (section.rows.isEmpty()) {
                // 礼包内容解析不出来：展示礼包本身，档位不至于空着。
                item(key = "award/${award.posId}/gift") {
                    GiftFallbackCard(
                        award = award,
                        gift = section.gift,
                        modifier = Modifier.padding(bottom = CardGap),
                    )
                }
            } else {
                section.rows.forEachIndexed { index, entry ->
                    item(key = "award/${award.posId}/$index") {
                        AwardItemCard(
                            entry = entry,
                            itemsById = itemsById,
                            modifier = Modifier.padding(bottom = CardGap),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 礼包内的一条道具：Card + BasicComponent。
 *
 * 标题是「道具名称×数量」，摘要是道具表里的描述（礼包描述拆出来的行没有描述），
 * 右侧放道具图；武器类取高清图，与道具查询页同一套策略。
 */
@Composable
private fun AwardItemCard(
    entry: BagEntry,
    itemsById: Map<String, ItemEntry>,
    modifier: Modifier = Modifier,
) {
    val description = entry.itemId?.let { itemsById[it]?.description }
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        BasicComponent(
            title = entry.quantity?.let { "${entry.name}×$it" } ?: entry.name,
            summary = description,
            endActions = {
                ItemIcon(
                    id = entry.itemId,
                    modifier = Modifier.size(AwardIconSize),
                    contentDescription = entry.name,
                    preferHighRes = entry.isWeapon,
                )
            },
        )
    }
}

/**
 * 礼包本身：内容解析失败时的兜底卡。
 *
 * [ItemEntry] 都查不到时只剩配置里的礼包 id，标题回退成「礼包 xxxxxxxx」，
 * 图片仍按 id 去图床取，能显示就不空着。
 */
@Composable
private fun GiftFallbackCard(
    award: LuckyEggAward,
    gift: ItemEntry?,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        BasicComponent(
            title = gift?.name ?: "礼包 ${award.giftId}",
            summary = gift?.description ?: "暂无礼包内容信息",
            endActions = {
                ItemIcon(
                    id = award.giftId,
                    modifier = Modifier.size(AwardIconSize),
                    contentDescription = gift?.name ?: award.title,
                )
            },
        )
    }
}

// ==================== 加载 / 空状态 ====================

/** 活动配置或道具表还没解析完：居中转圈，不提前画空列表。 */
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

/** 配置在但没有任何累计奖励档位：多半是旧包的残缺配置，同样指向更新数据包。 */
private const val EmptyAwardsHint = "这份数据包的欢乐扭蛋累计奖励为空，请更新数据包后再试"

/** 活动配置读不到，或配置里没有任何档位：给一句可执行的说明。 */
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
