package com.careful.hyperfvm.compose.screen.newYear

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.newYear.PopularityRewards
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeTier
import com.careful.hyperfvm.compose.data.rechargeActivity.starBadgeLevel
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.screen.ThemeStyleFadeMillis
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeRewardCard
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardNaturalWidth
import com.careful.hyperfvm.compose.screen.holidayDeals.itemDisplayName
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.naturalRowWidth
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 网格间距，同时也是卡片与页面左右边缘的距离，与累充页一致。 */
internal val NewYearSpacing = 12.dp

/** TabRow 左右留白，与食神谱合集、兑换清单一致。 */
private val TabSideInset = 12.dp

/** TabRow 上下留白，与食神谱合集、兑换清单一致。 */
private val TabRowVerticalPadding = 6.dp

/** 分节标题上下的呼吸位：比默认的 8dp 稍大，与网格间距合起来形成版块分隔。 */
private val SectionTitleVerticalPadding = 10.dp

/**
 * 年活动的一节：标题（「声望达到10」「累计消费1000点券」）+ 这一档的全部道具。
 *
 * 两个页面的数据形状不同（声望按 `exp` 分档、百万消费按 `needConsume` 分档），
 * 折成同一种分节后共用一套列表。
 */
internal data class NewYearSection(
    val key: String,
    val title: String,
    val items: List<RechargeItem>,
)

/** 每档一个分节：标题写「声望达到[exp]」，与结算界面的说法一致。 */
internal fun popularitySections(rewards: PopularityRewards): List<NewYearSection> =
    rewards.tiers.map { tier ->
        NewYearSection(
            key = "level/${tier.level}",
            title = "声望达到${tier.exp}",
            items = tier.items,
        )
    }

/**
 * 日氪的分节：每档标题写「累计充值N点券」，与游戏里档位的说法一致。
 *
 * 日氪页与仪表盘弹层铺的是同一份 `<daily_pay>` 档位表，分节写法也收在这里，
 * 两处共用这一份写法。
 */
internal fun dailyPaySections(tiers: List<RechargeTier>): List<NewYearSection> =
    tiers.map { tier ->
        NewYearSection(
            key = "dailyPay/${tier.posId}",
            title = "累计充值${tier.rechargePoint}点券",
            items = tier.items,
        )
    }

/**
 * 一档分节：标题 + 这一档的全部道具卡。
 *
 * 宽屏把标题横线收进道具块、整块居中；窄屏每行把道具一次排完不换行。
 * 声望奖励页、百万消费页、日氪页与仪表盘的美食悬赏弹层共用这一份渲染；
 * 带等级的道具（宝石、套装等）在图标左上角叠星级角标，与周氪、累计充值同一套。
 *
 * [usableWidth] 是宽屏居中块的可用宽度（内容区宽减两侧留白），窄屏不用；
 * [sheetBackground] 为 true 时道具卡改用弹层卡底色（美食悬赏弹层用），页面不传；
 * [modifier] 由调用方补左右边距：页面用 [NewYearSpacing]，弹层内容区自带内边距就不补。
 */
@Composable
internal fun NewYearSectionBlock(
    section: NewYearSection,
    itemsById: Map<String, ItemEntry>,
    wide: Boolean,
    usableWidth: Dp,
    emphasized: Boolean,
    onItemClick: (RechargeItem) -> Unit,
    modifier: Modifier = Modifier,
    sheetBackground: Boolean = false,
) {
    // 标题与道具之间的呼吸位在这里自己补。
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
    ) {
        if (wide) {
            // 标题与道具共用同一块宽：横线延伸到道具卡就停，整块在页内居中。
            val blockWidth = naturalRowWidth(
                count = section.items.size,
                cardWidth = RewardCardNaturalWidth,
                spacing = NewYearSpacing,
                availableWidth = usableWidth,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LineSectionTitle(
                    text = section.title,
                    modifier = Modifier.width(blockWidth),
                    verticalPadding = SectionTitleVerticalPadding,
                )
                // FlowRow 不固定宽度、由父列居中：取整误差不会把最后一张挤到下一行。
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        space = NewYearSpacing,
                        alignment = Alignment.CenterHorizontally,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
                ) {
                    section.items.forEach { item ->
                        RechargeRewardCard(
                            item = item,
                            displayName = itemDisplayName(item, itemsById, emptyMap()),
                            starLevel = item.starBadgeLevel,
                            emphasized = emphasized,
                            sheetBackground = sheetBackground,
                            onClick = { onItemClick(item) },
                            modifier = Modifier.width(RewardCardNaturalWidth),
                        )
                    }
                }
            }
        } else {
            LineSectionTitle(
                text = section.title,
                verticalPadding = SectionTitleVerticalPadding,
            )
            // 这一档有几件就排几件，一行排完不换行；百万消费的档位有 5、6 件也照排。
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(NewYearSpacing),
            ) {
                section.items.forEach { item ->
                    // weight 得挂在 Row 的直接子节点上：卡片自己包了一层工具提示，
                    // weight 打在卡片上不会被 Row 识别，卡片会按整行宽铺开。
                    Box(modifier = Modifier.weight(1f)) {
                        RechargeRewardCard(
                            item = item,
                            displayName = itemDisplayName(item, itemsById, emptyMap()),
                            starLevel = item.starBadgeLevel,
                            emphasized = emphasized,
                            sheetBackground = sheetBackground,
                            onClick = { onItemClick(item) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 年活动的奖励清单：说明区作为首项，之后每档一块（分节标题 + 一行道具卡）。
 *
 * 道具卡的排法与累充、假期特惠一致：手机竖屏每行把这一档的道具一次排完
 * （百万消费里 5 件、6 件的档位也不换行），卡片等宽铺满内容区；手机横屏、
 * 平板与桌面按道具图的原始尺寸 [RewardCardNaturalWidth] 排成居中的换行块，
 * 档位标题的横线也收在块内。
 *
 * [header] 是列表首项的说明区（理性消费提醒、活动起止时间、计入方式与绑定配色说明），
 * 跟着列表一起滚；[footer] 是列表尾项的入口（如日氪页的兑换清单按钮），同样跟着滚；
 * 左右留白由这里补，调用方不用再包一层。
 *
 * [emphasized] 决定道具卡是否按绑定与否上色：百万消费两种道具都有，传 true；
 * 声望奖励全是绑定道具，传 false 统一用常规 Card 底色。
 */
@Composable
internal fun NewYearRewardList(
    sections: List<NewYearSection>,
    itemsById: Map<String, ItemEntry>,
    listState: LazyListState,
    padding: PaddingValues,
    wide: Boolean,
    emphasized: Boolean,
    onItemClick: (RechargeItem) -> Unit,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 居中块的可用宽度：标题与道具共用一个上限，超出一行时卡片自动换行。
        val usableWidth = (maxWidth - NewYearSpacing * 2).coerceAtLeast(RewardCardNaturalWidth)
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + NewYearSpacing,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(NewYearSpacing),
        ) {
            if (header != null) {
                item(key = "header") {
                    Box(modifier = Modifier.padding(horizontal = NewYearSpacing)) {
                        header()
                    }
                }
            }
            sections.forEach { section ->
                item(key = "section/${section.key}") {
                    NewYearSectionBlock(
                        section = section,
                        itemsById = itemsById,
                        wide = wide,
                        usableWidth = usableWidth,
                        emphasized = emphasized,
                        onItemClick = onItemClick,
                        // 窄屏板块自带 12dp 页边；宽屏的居中块按整页宽算，不缩边。
                        modifier = if (wide) Modifier else Modifier.padding(horizontal = NewYearSpacing),
                    )
                }
            }
            if (footer != null) {
                item(key = "footer") {
                    Box(modifier = Modifier.padding(horizontal = NewYearSpacing)) {
                        footer()
                    }
                }
            }
        }
    }
}

/**
 * 道具详情弹层：与假期特惠、累计充值同一套，收起动画期间内容还得在，
 * 所以关闭分成「请求关闭」与「收尾清空」两步（由调用方持有这两个状态）。
 */
@Composable
internal fun NewYearDetailSheet(
    show: Boolean,
    item: RechargeItem?,
    itemsById: Map<String, ItemEntry>,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
) {
    AppBottomSheet(
        show = show,
        title = "道具详情",
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
    ) {
        val navigationBarBottom =
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp + navigationBarBottom),
        ) {
            val entry = item?.let { itemsById[it.itemId.lowercase()] }
            if (entry != null) {
                ItemDetailCard(entry = entry, itemsById = itemsById)
            } else {
                // 配置里有、道具表里没有：多半是游戏配置比活动配置旧。
                TipsCard(
                    tips = "道具表里没有找到这件道具（${item?.itemId.orEmpty()}），" +
                        "可能是游戏配置还没有更新。",
                    outerPadding = PaddingValues(0.dp),
                )
            }
        }
    }
}

/**
 * 年活动二级页的分段选择器：挂在 `ScreenScaffold` 的 `bottomContent` 槽位，
 * 与食神谱合集、兑换清单同一套写法——属于顶栏的一部分，跟着顶栏一起折叠、
 * 处于顶栏的模糊区域内。
 *
 * 百万消费（三档）、幸运转转（幸运转转 / 豪华转转）与兑换商店（兑换 / 分解 / 召唤）
 * 结构相同，所以收成这一份共享实现；主题风格切换时跟顶栏一起淡入淡出。
 */
@Composable
internal fun NewYearTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val settings = LocalAppSettings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TabSideInset, vertical = TabRowVerticalPadding),
    ) {
        Crossfade(
            targetState = settings.isGlassStyle,
            animationSpec = tween(ThemeStyleFadeMillis),
            label = "newYearTabRowStyle",
        ) { glassStyle ->
            if (glassStyle) {
                // 柔光玻璃：每个 Tab 一枚玻璃胶囊，材质自动继承顶栏（GlassTabRow 读顶栏上下文）。
                GlassTabRow(
                    tabs = tabs,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdrop = LocalBlurBackdrop.current,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                // 取样层必须在这里读：`LocalBlurBackdrop` 由 ScreenScaffold 提供在它自己的子组合里。
                val blurAvailable = if (settings.enableBlur) LocalBlurBackdrop.current != null else false
                // 模糊开启时轨道用透明底：透出顶栏的磨砂层；关掉模糊时退回实色 surface。
                val colors = TabRowDefaults.tabRowColors(
                    backgroundColor = if (blurAvailable) {
                        Color.Transparent
                    } else {
                        MiuixTheme.colorScheme.surface
                    },
                )
                TabRow(
                    tabs = tabs,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = onSelect,
                    colors = colors,
                )
            }
        }
    }
}

/** 第一次取配置：居中转圈，不提前画空列表。 */
@Composable
internal fun NewYearLoadingState(padding: PaddingValues, message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Text(
                text = message,
                modifier = Modifier.padding(top = 12.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
        }
    }
}
