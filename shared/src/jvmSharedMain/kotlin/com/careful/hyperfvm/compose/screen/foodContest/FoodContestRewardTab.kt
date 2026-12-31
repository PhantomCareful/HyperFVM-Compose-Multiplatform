package com.careful.hyperfvm.compose.screen.foodContest

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.data.foodContest.FoodContestConfig
import com.careful.hyperfvm.compose.data.foodContest.FoodContestLevel
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.starBadgeLevel
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeRewardCard
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardAspectRatio
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardNaturalWidth
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollHorizontal

/** 内容区左右边距：与页面其它版块一致。 */
internal val FoodContestSidePadding = 12.dp

/** 单元格之间的横向 / 纵向缝隙，与防御卡数据表的格子节奏一致。 */
private val CellGap = 8.dp

/** 概览卡圆角：与仪表盘弹层的时间卡同规格。 */
private val SummaryCardCornerRadius = 20.dp

/** 概览卡之间的间距，与弹层时间卡一致。 */
private val SummaryCardGap = 10.dp

/** 表头行高、数据行高：与防御卡数据表同一套口径。 */
private val HeaderRowHeight = 40.dp
private val ValueRowHeight = 46.dp

/** 宽屏转置表的行头列宽度：放得下「晋级花费」四个字。 */
private val RowHeaderWidth = 96.dp

/** 没有数据的格子统一画这一横。 */
private const val MissingText = "—"

/** 格子缩字的下限：title4（18sp）封顶，放不下时逐级缩到 12sp。 */
private val MinCellFontSize = 12.sp

/** 手机竖屏表格的四列表头；宽屏转置后等级变成列头，「等级」只写左上角。 */
private val PortraitHeaders = listOf("等级", "大厨奖", "食神奖", "晋级花费")

/**
 * 「奖励」子页：上方两张概览卡，下方是逐级的奖励与晋级花费表。
 *
 * 数据全部来自 [FoodContestConfig]：激活价格取 `<cookerGodPrice price>`，
 * 晋级最高花费取 `<buyExp>` 各项 price 之和，等级表按大厨奖 / 食神奖的档位自动编号。
 *
 * 排布与防御卡数据页的表格一致：手机竖屏是纵向表——等级做首列、大厨奖 / 食神奖 /
 * 晋级花费各占一列，因为固定四部分数据，四列直接平分整行；手机横屏、平板与桌面
 * 整表转置，等级横排成列头、三项数据各占一行，行头列固定在最左侧，超出部分横向滑动。
 *
 * 道具格用常规 [AppCard] 配色的 [RechargeRewardCard]（`emphasized = false`）：
 * 这里的奖励都是绑定道具，但不画红卡，奖励表只做数据陈列；
 * 带等级的道具（[RechargeItem.level] 大于 0）在图标左上角叠星级角标。
 */
@Composable
internal fun FoodContestRewardTab(
    config: FoodContestConfig,
    itemsById: Map<String, ItemEntry>,
    padding: PaddingValues,
    onItemClick: (RechargeItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val portrait = !useRowDirectionTable()
        // 手机竖屏四列平分整行：格子宽度决定道具卡与文本格的行高。
        val cellWidth = (maxWidth - FoodContestSidePadding * 2 - CellGap * 3) / 4
        val rewardRowHeight = cellWidth / RewardCardAspectRatio
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                // 顶栏到首张卡留 12dp：柔光玻璃的模糊带会越过 Tab 条底边约 10dp 再渐隐，
                // 贴得太近概览卡顶部会被模糊。
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item(key = "summary") { FoodContestSummary(config) }
            item(key = "levels-title") {
                LineSectionTitle(
                    text = "等级奖励",
                    horizontalPadding = FoodContestSidePadding,
                )
            }
            if (portrait) {
                item(key = "levels-header") {
                    PortraitHeaderRow(cellWidth = cellWidth)
                }
                items(items = config.levels, key = { "level/${it.level}" }) { level ->
                    PortraitLevelRow(
                        level = level,
                        cellWidth = cellWidth,
                        rowHeight = rewardRowHeight,
                        itemsById = itemsById,
                        onItemClick = onItemClick,
                    )
                }
            } else {
                item(key = "levels-wide") {
                    TransposedTable(
                        levels = config.levels,
                        itemsById = itemsById,
                        onItemClick = onItemClick,
                    )
                }
            }
        }
    }
}

/**
 * 顶部的两张概览卡：激活食神奖与晋级最高花费。
 *
 * 布局照仪表盘弹层的时间卡：body2 标签在上、title3 加粗数值在下；
 * 行内用 [IntrinsicSize.Min] 对齐高度，两张卡总是一样高。
 * 值缺失时画「—」，不会出现一张空卡。
 */
@Composable
private fun FoodContestSummary(config: FoodContestConfig) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = FoodContestSidePadding,
                end = FoodContestSidePadding,
                bottom = 4.dp,
            )
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(SummaryCardGap),
    ) {
        FoodContestSummaryCard(
            label = "激活食神奖",
            value = config.activePrice?.let { "${it}点券" } ?: MissingText,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        FoodContestSummaryCard(
            label = "晋级最高花费",
            value = "${config.upgradeTotalPrice}点券",
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

/** 一张概览卡：body2 标签 + title3 加粗数值，只有按压反馈、没有点击动作。 */
@Composable
private fun FoodContestSummaryCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = SummaryCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Column {
            Text(
                text = label,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
        }
    }
}

/** 手机竖屏的表头：四列平分，与下方各行的格子同宽对齐。 */
@Composable
private fun PortraitHeaderRow(cellWidth: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FoodContestSidePadding)
            .padding(bottom = CellGap),
        horizontalArrangement = Arrangement.spacedBy(CellGap),
    ) {
        PortraitHeaders.forEach { title ->
            HeaderText(text = title, modifier = Modifier.width(cellWidth))
        }
    }
}

/** 手机竖屏的一行：等级 / 大厨奖 / 食神奖 / 晋级花费。 */
@Composable
private fun PortraitLevelRow(
    level: FoodContestLevel,
    cellWidth: Dp,
    rowHeight: Dp,
    itemsById: Map<String, ItemEntry>,
    onItemClick: (RechargeItem) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FoodContestSidePadding)
            .padding(bottom = CellGap),
        horizontalArrangement = Arrangement.spacedBy(CellGap),
    ) {
        ValueCell(
            text = level.level.toString(),
            modifier = Modifier.width(cellWidth),
            height = rowHeight,
        )
        AwardCell(
            item = level.cookerAward,
            modifier = Modifier.width(cellWidth),
            height = rowHeight,
            itemsById = itemsById,
            onItemClick = onItemClick,
        )
        AwardCell(
            item = level.cookerGodAward,
            modifier = Modifier.width(cellWidth),
            height = rowHeight,
            itemsById = itemsById,
            onItemClick = onItemClick,
        )
        ValueCell(
            text = level.upgradePrice?.toString() ?: MissingText,
            modifier = Modifier.width(cellWidth),
            height = rowHeight,
        )
    }
}

/**
 * 宽屏（手机横屏 / 平板 / 桌面）的转置表：等级横排成列头，三项数据各占一行。
 *
 * 行头列固定在最左侧不动，数据列向右排开、超出屏幕时横向滑动，手感与防御卡数据表
 * 一致：回弹挂在外层 Box，内层自己滚，末尾留一段边距。
 * 等级已经是列头，行头里不再重复一行「等级」，左上角格写「等级」作总标题。
 *
 * 宽屏下所有格子统一成同一尺寸：列宽取道具卡的自然宽度，行高取道具卡按 0.85 高宽比
 * 换算出的高度，等级格、花费格与行头格也跟着拉满这一高度，整表是一张等尺寸的网格。
 */
@Composable
private fun TransposedTable(
    levels: List<FoodContestLevel>,
    itemsById: Map<String, ItemEntry>,
    onItemClick: (RechargeItem) -> Unit,
) {
    val columnWidth = RewardCardNaturalWidth
    // 统一格子高度：道具卡的高度由宽高比决定，其余格子跟着用同一高度。
    val cellHeight = columnWidth / RewardCardAspectRatio
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = FoodContestSidePadding)
            .padding(bottom = 16.dp),
    ) {
        val dataWidth = maxWidth - RowHeaderWidth - CellGap
        Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
            // 左侧固定行头：每格与右侧数据格同一尺寸，整表逐行逐列对齐。
            Column(
                modifier = Modifier.width(RowHeaderWidth),
                verticalArrangement = Arrangement.spacedBy(CellGap),
            ) {
                HeaderText(
                    text = "等级",
                    modifier = Modifier.fillMaxWidth(),
                    height = cellHeight,
                )
                HeaderText(
                    text = "大厨奖",
                    modifier = Modifier.fillMaxWidth(),
                    height = cellHeight,
                )
                HeaderText(
                    text = "食神奖",
                    modifier = Modifier.fillMaxWidth(),
                    height = cellHeight,
                )
                HeaderText(
                    text = "晋级花费",
                    modifier = Modifier.fillMaxWidth(),
                    height = cellHeight,
                )
            }
            Box(
                modifier = Modifier
                    .width(dataWidth)
                    .overScrollHorizontal(
                        isEnabled = { scrollState.canScrollBackward || scrollState.canScrollForward },
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .desktopHorizontalScroll(scrollState)
                        .horizontalScroll(scrollState, overscrollEffect = null)
                        .padding(end = FoodContestSidePadding),
                    horizontalArrangement = Arrangement.spacedBy(CellGap),
                ) {
                    levels.forEach { level ->
                        Column(
                            modifier = Modifier.width(columnWidth),
                            verticalArrangement = Arrangement.spacedBy(CellGap),
                        ) {
                            ValueCell(
                                text = level.level.toString(),
                                modifier = Modifier.fillMaxWidth(),
                                height = cellHeight,
                            )
                            AwardCell(
                                item = level.cookerAward,
                                modifier = Modifier.fillMaxWidth(),
                                height = cellHeight,
                                itemsById = itemsById,
                                onItemClick = onItemClick,
                            )
                            AwardCell(
                                item = level.cookerGodAward,
                                modifier = Modifier.fillMaxWidth(),
                                height = cellHeight,
                                itemsById = itemsById,
                                onItemClick = onItemClick,
                            )
                            ValueCell(
                                text = level.upgradePrice?.toString() ?: MissingText,
                                modifier = Modifier.fillMaxWidth(),
                                height = cellHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 一格奖励：有道具时画常规样式的道具卡；缺奖励时退回一张「—」数值格，
 * 等级表不会因为某一侧少配一级就错位。带等级的道具叠星级角标。
 */
@Composable
private fun AwardCell(
    item: RechargeItem?,
    modifier: Modifier,
    height: Dp,
    itemsById: Map<String, ItemEntry>,
    onItemClick: (RechargeItem) -> Unit,
) {
    if (item == null) {
        ValueCell(text = MissingText, modifier = modifier, height = height)
        return
    }
    RechargeRewardCard(
        item = item,
        displayName = displayNameOf(item, itemsById),
        starLevel = item.starBadgeLevel,
        onClick = { onItemClick(item) },
        modifier = modifier,
        // 奖励表只做数据陈列：用常规卡样式，不按绑定与否换红底。
        emphasized = false,
    )
}

/** 道具名：先查道具表，查不到退回道具 id。 */
private fun displayNameOf(item: RechargeItem, itemsById: Map<String, ItemEntry>): String =
    itemsById[item.itemId.lowercase()]?.name ?: item.itemId

/** 裸表头：数据名直接画在页面底色上，不包 Card，与下方格子同宽对齐。 */
@Composable
private fun HeaderText(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = HeaderRowHeight,
) {
    Box(modifier = modifier.height(height), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            fontSize = MiuixTheme.textStyles.title4.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSize = rememberCellAutoSize(
                maxFontSize = MiuixTheme.textStyles.title4.fontSize,
                minFontSize = MinCellFontSize,
            ),
        )
    }
}

/** 一个数值格：单独一张小卡，带 Sink 按压反馈，与防御卡数据表的数值格同规格。 */
@Composable
private fun ValueCell(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = ValueRowHeight,
) {
    val colors = CardDefaults.defaultColors()
    AppCard(
        modifier = modifier.height(height),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 12.dp,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 空 onClick 只为拿按压反馈：格子本身没有跳转目标。
        onClick = {},
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                color = colors.contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = rememberCellAutoSize(),
            )
        }
    }
}

/** 表格里统一的阶梯字号：title4 封顶，格子放不下时逐级缩字。 */
@Composable
private fun rememberCellAutoSize(
    maxFontSize: TextUnit = MiuixTheme.textStyles.title4.fontSize,
    minFontSize: TextUnit = MinCellFontSize,
): TextAutoSize = remember(maxFontSize, minFontSize) {
    TextAutoSize.StepBased(minFontSize = minFontSize, maxFontSize = maxFontSize, stepSize = 0.5.sp)
}

/**
 * 是否按宽屏（非手机竖屏）排：PAD 不分方向都算，手机只有横屏算，手机竖屏不算。
 *
 * 判断口径与防御卡数据表一致；奖励表用它决定表格方向，任务子页用它决定任务字号，
 * 同一个窗口里两个子页不会各算各的。
 */
@Composable
internal fun useRowDirectionTable(): Boolean {
    val density = LocalDensity.current
    val size = LocalWindowInfo.current.containerSize
    return with(density) {
        val width = size.width.toDp()
        val height = size.height.toDp()
        minOf(width, height) >= 600.dp || width > height
    }
}
