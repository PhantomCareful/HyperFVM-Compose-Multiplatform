package com.careful.hyperfvm.compose.component.vip

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardContentColor
import com.careful.hyperfvm.compose.data.vip.VipGrowthEstimator
import com.careful.hyperfvm.compose.data.vip.VipGrowthPlan
import com.careful.hyperfvm.compose.data.vip.VipGrowthTarget
import com.careful.hyperfvm.compose.data.vip.VipLevel
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.sheetCardColor
import com.careful.hyperfvm.compose.ui.sheetTextFieldColors
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 弹层内卡片之间的标准间距，与道具查询弹层一致。 */
private val GrowthCardGap = 10.dp

/**
 * 算出结果时列表高度变化的弹簧：从一张提示卡长到一屏结果，弹层跟着一起长高，
 * 而不是瞬间撑开；规格与道具查询弹层一致。
 */
private val ResultResizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)

/**
 * 计算按钮的内边距：上下跟 TextField 的默认 insideMargin 对齐（各 16dp），
 * 两边字体同为 17sp，按钮与输入框严格等高（同道具查询弹层）。
 */
private val CalculateButtonInsideMargin = PaddingValues(horizontal = 16.dp, vertical = 16.dp)

/** 未计算时的说明：讲清输入的是什么、点了才算。 */
private const val GrowthHint =
    "输入你在游戏内的当前成长值，点击「计算」即可查看纯靠每日签到升到后续每一级所需的时间。"

/** 估算结果顶部卡片的固定说明。 */
private const val GrowthSummary = "以下为纯靠签到升级到后续等级的时间"

/**
 * VIP 成长值计算弹层：顶部输入框 + 计算按钮固定不动，下方滚动展示估算结果。
 *
 * 输入的是游戏内的当前成长值（整数）；只有输入能解析成非负整数时才允许点「计算」。
 * 结果第一张卡报当前等级，其后每一级一张卡：左侧等级、右侧纯靠签到所需时间。
 *
 * 估算走 [VipGrowthEstimator]：按当前等级的每日成长值分段累积，跨级后速率随之提高，
 * 不是拿一个速率一路除到终点。计算本身只有几百次整数运算，点按钮时直接算完，
 * 不占后台线程。
 *
 * 所有卡片都走 Sink 按压 + 触摸反馈，与弹层里其它卡片一致。
 */
@Composable
fun VipGrowthSheet(
    show: Boolean,
    levels: List<VipLevel>,
    onDismissRequest: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val inputState = remember { TextFieldState() }
    var plan by remember { mutableStateOf<VipGrowthPlan?>(null) }

    // 能把输入解析成非负整数才可点计算；键盘本身只输数字，这里再兜一层粘贴。
    val growth = inputState.text.toString().trim().toLongOrNull()?.takeIf { it >= 0 }

    fun submit() {
        // 点击时直接读输入框：计算按钮的可用态与真正参与计算的值始终是同一份。
        val value = inputState.text.toString().trim().toLongOrNull()?.takeIf { it >= 0 } ?: return
        focusManager.clearFocus()
        // 先在旧内容上滚回顶部，再把结果换掉：新结果直接出现在顶部，
        // 不会先接在旧的滚动位置显示一帧再跳回去。
        scope.launch { listState.scrollToItem(0) }
        plan = VipGrowthEstimator.plan(levels, value)
    }

    AppBottomSheet(
        show = show,
        title = "VIP成长值计算",
        onDismissRequest = onDismissRequest,
        // 结果列表可能比屏幕高，滚到尽头后继续下滑不把弹层拖下去；拖手柄与返回仍可关闭。
        enableNestedScroll = false,
        onDismissFinished = {
            // 弹层彻底收起后才清空：收起动画期间内容还得在。
            inputState.setTextAndPlaceCursorAtEnd("")
            plan = null
        },
    ) {
        val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(modifier = Modifier.fillMaxWidth()) {
            // 输入行固定在弹层顶部，只有下面的结果列表滚动；
            // 列表 weight(fill = false) 在内容不足一屏时贴合内容高度，弹层不会被撑满全屏。
            GrowthInputRow(
                inputState = inputState,
                enabled = growth != null,
                onSubmit = { submit() },
            )
            Spacer(modifier = Modifier.size(GrowthCardGap))
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    // 算出结果时列表从一张提示卡长到一屏结果：高度变化走弹簧，弹层跟着一起
                    // 长高。clipToBounds 必须写在 animateContentSize 之前（更外层）：动画
                    // 期间新内容被裁在动画后的高度里，像从弹层底部「长」出来。
                    .clipToBounds()
                    .animateContentSize(animationSpec = ResultResizeSpec),
                contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
                verticalArrangement = Arrangement.spacedBy(GrowthCardGap),
            ) {
                val currentPlan = plan
                if (currentPlan == null) {
                    item(key = "hint") {
                        TipsCard(tips = GrowthHint, outerPadding = PaddingValues(0.dp))
                    }
                } else {
                    item(key = "current") { CurrentLevelCard(plan = currentPlan) }
                    if (currentPlan.targets.isEmpty()) {
                        item(key = "max") {
                            TipsCard(
                                tips = maxLevelHint(currentPlan),
                                outerPadding = PaddingValues(0.dp),
                            )
                        }
                    } else {
                        items(items = currentPlan.targets, key = { target -> target.level }) { target ->
                            GrowthTargetCard(target = target)
                        }
                    }
                }
            }
        }
    }
}

/** 顶部输入行：成长值输入框占满剩余宽度，右侧是计算按钮。 */
@Composable
private fun GrowthInputRow(
    inputState: TextFieldState,
    enabled: Boolean,
    onSubmit: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            state = inputState,
            modifier = Modifier.weight(1f),
            // 与道具查询弹层同款：柔光玻璃下用玻璃弹层的半透明配色，轻透磨砂下用内容卡底色。
            colors = sheetTextFieldColors(),
            label = "输入当前成长值",
            useLabelAsPlaceholder = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { onSubmit() },
        )
        Spacer(modifier = Modifier.width(GrowthCardGap))
        // 输入为空 / 不是数字时禁用：需求要求输入内容后才能点击计算。
        Button(
            onClick = onSubmit,
            enabled = enabled,
            insideMargin = CalculateButtonInsideMargin,
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(text = "计算", style = MiuixTheme.textStyles.button)
        }
    }
}

/**
 * 结果顶部的当前等级卡：标题报等级，摘要说明下面那组卡的含义。
 *
 * 内边距用常规 Card 的写法交给 [BasicComponent]：四边 16dp、最小高度 56dp，
 * 标题 / 摘要也用它的标准配色（[CardDefaults] 的 InsideMargin 是 0，直接在卡里
 * 裸放 Text 会贴着卡片边缘）。
 */
@Composable
private fun CurrentLevelCard(plan: VipGrowthPlan) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 卡片没有点击目标，但要挂一个空 onClick 才能显示按压反馈。
        onClick = {},
    ) {
        // BasicComponent 自己不吃点击：按压反馈留在整张卡上，它只负责版心与排版。
        BasicComponent(
            title = plan.currentLevel?.let { level -> "您当前的等级：VIP$level" } ?: "您当前还不是VIP",
            summary = GrowthSummary,
        )
    }
}

/**
 * 一个升级目标卡：左侧「升级到VIPX」用 BasicComponent 的常规标题色，
 * 右侧时间放进 endActions，用强调Card 的文字色。
 *
 * 整卡 Sink 按压并保留触摸反馈：与其它卡片同一套手感，虽然这里没有点击目标。
 */
@Composable
private fun GrowthTargetCard(target: VipGrowthTarget) {
    val accentColor = accentCardContentColor()
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        BasicComponent(
            title = "升级到VIP${target.level}",
            endActions = {
                Text(
                    text = target.days?.let(::formatGrowthDays) ?: "—",
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = accentColor,
                )
            },
        )
    }
}

/** 已经到顶时的提示。 */
private fun maxLevelHint(plan: VipGrowthPlan): String = plan.currentLevel?.let { level ->
    "您已经达到当前配置的最高等级 VIP$level，没有更高的等级可以升级。"
} ?: "当前配置里没有可升级的等级。"

/**
 * 天数转「X年Y天」：不足一年只显示天数；整年不追加「0天」；
 * 超过一年按 365 天一年折算，余数保留成天。
 */
internal fun formatGrowthDays(days: Int): String {
    val years = days / 365
    val rest = days % 365
    return when {
        years <= 0 -> "${days}天"
        rest == 0 -> "${years}年"
        else -> "${years}年${rest}天"
    }
}
