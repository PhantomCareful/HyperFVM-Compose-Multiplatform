package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.TipsCardOuterPadding
import com.careful.hyperfvm.compose.component.card.regularCardColors
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 软件介绍第一张卡：App 的定位。Compose 版没有《使用说明》页，去掉 Java 版的引用句。 */
private const val OobeIntroductionTips1 =
    "HyperFVM是为网页游戏《美食大战老鼠》制作的数据工具箱，查活动、查防御卡数据、看数据图，它都不在话下。"

/** 软件介绍第二张卡：免费无广声明（与 Java 版一致）。 */
private const val OobeIntroductionTips2 =
    "为了保障您的使用体验，本软件永久免费，纯净无广。如果您是从任意渠道购买来的，请联系卖家退款。"

@Composable
internal fun OobeIntroductionScreen(onBack: () -> Unit, onNext: () -> Unit) {
    OobePageScaffold(title = "软件介绍", onBack = onBack, onNext = onNext) {
        item(key = "intro1") {
            // 第一张卡用 title 样式（headline1 Medium）：与普通提示卡区分开，作为介绍页的主文案。
            val colors = regularCardColors()
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(TipsCardOuterPadding),
                pressFeedbackType = PressFeedbackType.Sink,
                showIndication = true,
                onClick = {},
                cornerRadius = 20.dp,
                colors = colors,
            ) {
                Text(
                    text = OobeIntroductionTips1,
                    modifier = Modifier.padding(16.dp),
                    color = colors.contentColor,
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        item(key = "intro2") {
            TipsCard(tips = OobeIntroductionTips2)
        }
    }
}
