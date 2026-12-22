package com.careful.hyperfvm.compose.screen.foodContest

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.data.foodContest.FoodContestTask
import com.careful.hyperfvm.compose.data.foodContest.FoodContestWeek
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 任务卡片的圆角，与奖励子页的概览卡同规格。 */
private val TaskCardCornerRadius = 20.dp

/** 版块之间的卡片间距，与卡片页列表一致。 */
private val TaskCardGap = 10.dp

/**
 * 「第 N 周」子页：每个任务版块一个 [SmallTitle] + 一张卡。
 *
 * 版块数量随配置走：常见是击杀小怪 / 击杀 BOSS / 战斗挑战 / 趣味挑战 / 挑战任务
 * 五个，以前也出现过四个版块的期数，所以不写死；一个版块里逐条展示任务的
 * `taskstory`（排版见 [FoodContestTaskCard]）。
 *
 * 手机竖屏单列；宽屏（手机横屏、PAD、桌面）排成两列瀑布流：每个版块的标题与卡
 * 整块进同一列，高的版块自然错落，一长条任务列表不再把页面拉得很长。只有配置里
 * 一个版块时退回单列，免得另一半空着。分列口径与奖励表共用 [useRowDirectionTable]。
 *
 * [week] 为空表示配置里没有这一期（或任务文件没读到），给一张提示卡。
 */
@Composable
internal fun FoodContestWeekTab(week: FoodContestWeek?, padding: PaddingValues) {
    val sections = week?.sections.orEmpty()
    if (sections.isEmpty()) {
        FoodContestTaskEmpty(padding = padding, tips = "配置里没有这一周的任务。")
        return
    }
    val contentPadding = PaddingValues(
        // 顶栏到首块留 12dp：柔光玻璃的模糊带会越过 Tab 条底边约 10dp 再渐隐，
        // 贴得太近首个小标题会被模糊。
        top = padding.calculateTopPadding() + 12.dp,
        bottom = padding.calculateBottomPadding() + 24.dp,
    )
    if (!useRowDirectionTable() || sections.size == 1) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            sections.forEachIndexed { index, section ->
                item(key = "section-title/$index") { SmallTitle(section.name) }
                item(key = "section-card/$index") { FoodContestTaskCard(section.tasks) }
            }
        }
    } else {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            sections.forEachIndexed { index, section ->
                // 标题和卡是一个版块：整块作为一条瀑布流项，标题不会被分到隔壁列。
                // 列间不加额外缝隙：卡片自带的左右 12dp 留白已经隔出两列间距。
                item(key = "section/$index") {
                    Column {
                        SmallTitle(section.name)
                        FoodContestTaskCard(section.tasks)
                    }
                }
            }
        }
    }
}

/**
 * 「进阶挑战」子页：进阶任务只有一组（配置里的 level 7），直接一张卡，不再加小标题。
 */
@Composable
internal fun FoodContestAdvancedTab(tasks: List<FoodContestTask>, padding: PaddingValues) {
    if (tasks.isEmpty()) {
        FoodContestTaskEmpty(padding = padding, tips = "配置里没有进阶任务。")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            // 与周任务页一致：避开越出 Tab 条底边约 10dp 的柔光玻璃模糊带。
            top = padding.calculateTopPadding() + 12.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item(key = "advanced-card") { FoodContestTaskCard(tasks) }
    }
}

/**
 * 一组任务一张卡：逐条列 `taskstory`。
 *
 * 字号统一用 title（headline1）字号、Medium 字重，手机竖屏不再降一档。
 * 代价是窄卡里一条长句会从句子中间硬折行，所以手机竖屏把任务文案里的
 * 全角逗号换成换行符：配置里的文案都按「地点，目标」断句，换成换行后
 * 每个分句各占一行，读起来更整齐。横屏、PAD 与桌面的卡片够宽，保持原样。
 * 宽窄判断与奖励表的排版共用 [useRowDirectionTable]。
 *
 * 任务行没有点击动作，空 onClick 只为拿触摸反馈；行高交给 [BasicComponent]
 * 自己的 56dp 最小高度，与卡片页的多行卡同一套排布。taskstory 缺失时退回
 * 任务名，避免出现一行空白。
 */
@Composable
private fun FoodContestTaskCard(tasks: List<FoodContestTask>) {
    val portrait = !useRowDirectionTable()
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FoodContestSidePadding)
            .padding(bottom = TaskCardGap),
        cornerRadius = TaskCardCornerRadius,
    ) {
        tasks.forEach { task ->
            val story = task.story.ifBlank { task.title }
            BasicComponent(
                // 空 onClick 只为拿触摸反馈：任务行没有点击动作。
                onClick = {},
            ) {
                Text(
                    text = if (portrait) story.replace('，', '\n') else story,
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

/** 没有任务数据：一张提示卡，不画空卡。 */
@Composable
private fun FoodContestTaskEmpty(padding: PaddingValues, tips: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding() + 24.dp)
            .padding(horizontal = FoodContestSidePadding),
    ) {
        TipsCard(tips = tips, outerPadding = PaddingValues(0.dp))
    }
}
