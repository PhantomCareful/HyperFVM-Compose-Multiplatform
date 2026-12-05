package com.careful.hyperfvm.compose.screen.foodContest

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
 * `taskstory`（字号分两档，见 [FoodContestTaskCard]）。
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        sections.forEachIndexed { index, section ->
            item(key = "section-title/$index") { SmallTitle(section.name) }
            item(key = "section-card/$index") { FoodContestTaskCard(section.tasks) }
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
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item(key = "advanced-card") { FoodContestTaskCard(tasks) }
    }
}

/**
 * 一组任务一张卡：逐条列 `taskstory`。
 *
 * 字号按窗口宽窄分两档：手机竖屏用小一号的 summary（body2）字号、常规字重；
 * 横屏、PAD 与桌面用 title（headline1）字号、Medium 字重，判断口径与奖励表的
 * 排版共用 [useRowDirectionTable]，同一窗口里两个子页不会各算各的。
 *
 * 任务行没有点击动作，空 onClick 只为拿触摸反馈；行高交给 [BasicComponent]
 * 自己的 56dp 最小高度，与卡片页的多行卡同一套排布。taskstory 缺失时退回
 * 任务名，避免出现一行空白。
 */
@Composable
private fun FoodContestTaskCard(tasks: List<FoodContestTask>) {
    val compact = !useRowDirectionTable()
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FoodContestSidePadding)
            .padding(bottom = TaskCardGap),
        cornerRadius = TaskCardCornerRadius,
    ) {
        tasks.forEach { task ->
            BasicComponent(
                // 空 onClick 只为拿触摸反馈：任务行没有点击动作。
                onClick = {},
            ) {
                Text(
                    text = task.story.ifBlank { task.title },
                    fontSize = if (compact) {
                        MiuixTheme.textStyles.body2.fontSize
                    } else {
                        MiuixTheme.textStyles.headline1.fontSize
                    },
                    fontWeight = if (compact) FontWeight.Normal else FontWeight.Medium,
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
