package com.careful.hyperfvm.compose.component.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.dashboard.DashboardTimeLine
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggState
import com.careful.hyperfvm.compose.data.luckyEgg.luckyEggTimeText
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 弹层内容卡的圆角，与其它详情弹层一致。 */
private val SheetCardCornerRadius = 20.dp

/**
 * 说明卡与日期卡之间的间距，也是说明卡到按钮区、三个入口按钮之间的间距：
 * 与日期卡的卡间距（10dp）保持一致。
 */
private val SheetCardBottomPadding = 10.dp

/**
 * 欢乐扭蛋的活动弹层：四个日期卡 → 活动说明 → 三个入口按钮。
 *
 * 只对 [LuckyEggState.Ready] 渲染；数据包没有配置（[LuckyEggState.Missing]）或首屏还没
 * 读到时整块不渲染——调用方在那种情况下把点击接到「请更新数据包」的提示上，
 * 不存在「点得开但里面是空弹层」的路径。
 *
 * 按钮跳转由调用方接到导航宿主上：奖励清单与累计好礼是二级页，概率公示跳数据包里
 * 已有的那一页。弹层不主动收起——返回时还停在原处，方便接着看别的入口。
 */
@Composable
internal fun LuckyEggSheet(
    state: LuckyEggState?,
    show: Boolean,
    onDismissRequest: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenAwards: () -> Unit,
    onOpenOdds: () -> Unit,
) {
    val activity = (state as? LuckyEggState.Ready)?.activity ?: return
    val times = activity.times
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    AppBottomSheet(
        show = show,
        title = "欢乐扭蛋",
        onDismissRequest = onDismissRequest,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
        ) {
            // 四个日期两两一行：开始 / 结束一行，充值计算开始 / 结束一行。
            item(key = "times") {
                DashboardTimeGrid(
                    times = listOf(
                        DashboardTimeLine("开始时间", luckyEggTimeText(times.startEpochSecond)),
                        DashboardTimeLine("结束时间", luckyEggTimeText(times.endEpochSecond)),
                        DashboardTimeLine("充值计算开始", luckyEggTimeText(times.rechargeStartEpochSecond)),
                        DashboardTimeLine("充值计算结束", luckyEggTimeText(times.rechargeEndEpochSecond)),
                    ),
                )
            }
            item(key = "rules-title") { SheetSectionTitle("活动说明") }
            item(key = "rules") { LuckyEggRulesCard(rules = activity.rules) }
            item(key = "actions") {
                // 说明卡自带 10dp 底边距，这里不再补上边距，两者之间就是卡间距。
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SheetCardBottomPadding),
                ) {
                    AppDialogButton(
                        text = "奖励清单",
                        onClick = onOpenRewards,
                        modifier = Modifier.fillMaxWidth(),
                        role = AppDialogButtonRole.Primary,
                    )
                    AppDialogButton(
                        text = "累计好礼",
                        onClick = onOpenAwards,
                        modifier = Modifier.fillMaxWidth(),
                        role = AppDialogButtonRole.Primary,
                    )
                    AppDialogButton(
                        text = "概率公示",
                        onClick = onOpenOdds,
                        modifier = Modifier.fillMaxWidth(),
                        role = AppDialogButtonRole.Primary,
                    )
                }
            }
        }
    }
}

/**
 * 活动说明卡：`<rules>` 各行文案已按换行拼好，去掉了 `<font>` 这类网页标签。
 *
 * 说明可能有五六行，整段展示、不限行数；字号跟设置项的摘要（summary）一致，
 * 用 body2，颜色仍取卡片内容色（title 那一档），不再淡成变体色。
 * 卡片只做按压反馈，没有点击动作。
 */
@Composable
private fun LuckyEggRulesCard(rules: String) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Text(
            text = rules.ifBlank { "暂无活动说明" },
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
        )
    }
}
