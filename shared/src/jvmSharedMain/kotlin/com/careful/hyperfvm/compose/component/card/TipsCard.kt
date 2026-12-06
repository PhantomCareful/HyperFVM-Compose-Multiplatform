package com.careful.hyperfvm.compose.component.card

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** [TipsCard] 的默认外边距：左右 12dp、底部 12dp，即页面里卡片之间的标准间距。 */
val TipsCardOuterPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp)

/** 页面顶部的 tips 卡：一行说明文字，配色与文字走 [tipsCardColors]（Mishka 式弱化提示）。
 *
 * 卡片本身不跳转，只保留 Sink 按压反馈，与 Java 版的统一手感一致；
 * 外链统一走各页面顶栏的入口（如概率公示合集的「官方公示合集」弹层）。
 * [outerPadding] 按调用方的版心调整：已经自带内容边距的容器（如瀑布流）传
 * `PaddingValues(0.dp)` 即可，避免双重缩进。
 * [colors] 默认是 [tipsCardColors]；个别页面需要别的语义色（如查黑「没有记录」用状态卡绿）
 * 时传入自定义 [CardColors]，正文色跟随 `contentColor`。
 * 落在 [com.careful.hyperfvm.compose.ui.AppBottomSheet] / [com.careful.hyperfvm.compose.ui.AppDialog]
 * 的面板里时，底色自动换成 `sheetCardColor()`，不会和与常规 Card 同色的面板糊成一片。
 */
@Composable
fun TipsCard(
    tips: String,
    modifier: Modifier = Modifier,
    outerPadding: PaddingValues = TipsCardOuterPadding,
    colors: CardColors? = null,
) {
    val cardColors = colors ?: tipsCardColors()
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(outerPadding),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // showIndication = true，同时要给一个 onClick 事件，才能让 Card 显示点击时的视觉反馈效果
        onClick = {},
        cornerRadius = 20.dp,
        colors = cardColors,
    ) {
        Text(
            text = tips,
            modifier = Modifier.padding(16.dp),
            color = cardColors.contentColor,
            fontSize = 13.sp,
        )
    }
}
