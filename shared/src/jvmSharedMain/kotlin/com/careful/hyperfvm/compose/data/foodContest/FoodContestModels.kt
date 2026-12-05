package com.careful.hyperfvm.compose.data.foodContest

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem

/**
 * 美食大赛的一级档位：等级、大厨奖、食神奖与升到下一级的点券花费。
 *
 * [upgradePrice] 是「从这一级升到下一级」的价格（取 `<buyExp>` 里 curLevel = 本级的
 * 那一条）；最高一级没有下一级，为 null，界面画「—」。
 */
@Immutable
data class FoodContestLevel(
    val level: Int,
    val cookerAward: RechargeItem?,
    val cookerGodAward: RechargeItem?,
    val upgradePrice: Int?,
)

/**
 * 美食大赛的一条任务。
 *
 * [story] 是配置里的 `taskstory`，任务子页逐条展示的就是它；[title] 是任务名
 * （带「第 N 周」后缀，只用来推版块名），[id] 留着排查配置用。
 */
@Immutable
data class FoodContestTask(
    val id: String,
    val title: String,
    val story: String,
)

/**
 * 一周里的一个任务版块（如「击杀小怪」「战斗挑战」）。
 *
 * 版块就是配置里一个 `<classify>`；名字取任务标题去掉「第 N 周」后缀，
 * 这样各周的小标题一致，不会出现「击杀小怪第 3 周」这种带周号的标题。
 */
@Immutable
data class FoodContestSection(
    val name: String,
    val tasks: List<FoodContestTask>,
)

/** 一周的任务：[index] 从 1 开始，按 `<classify startTime>` 升序编号。 */
@Immutable
data class FoodContestWeek(
    val index: Int,
    val sections: List<FoodContestSection>,
)

/**
 * 美食大赛的奖励与晋级配置，读自配置包 `food_contest.xml`。
 *
 * [activePrice] 是激活食神奖需要的点券（`<cookerGodPrice price>`）；
 * [upgradeTotalPrice] 是从 1 级升到满级的总花费，等于 `<buyExp>` 每一项 price 之和；
 * [levels] 按大厨奖与食神奖的档位数自动编号，从 1 开始。
 *
 * [weeks] 与 [advancedTasks] 来自配置包 `newtask.xml` 的 `<FoodContest>`：
 * level 6 按开始时间分成每周的任务，level 7 是进阶任务（合并成一组展示）。
 * 任务文件读不到时两者为空，奖励子页照常可用。
 */
@Immutable
data class FoodContestConfig(
    val activePrice: Int?,
    val upgradeTotalPrice: Int,
    val levels: List<FoodContestLevel>,
    val weeks: List<FoodContestWeek> = emptyList(),
    val advancedTasks: List<FoodContestTask> = emptyList(),
)

/** 配置读取结果：成功时给整份配置，失败时给界面一句可展示的原因。 */
sealed interface FoodContestState {

    data class Ready(val config: FoodContestConfig) : FoodContestState

    data class Failed(val message: String) : FoodContestState
}
