package com.careful.hyperfvm.compose.component.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.careful.hyperfvm.compose.component.card.strongAccentCardAccentColor
import com.careful.hyperfvm.compose.component.card.strongAccentCardAccentOnCardColor
import com.careful.hyperfvm.compose.component.card.strongAccentCardColors
import com.careful.hyperfvm.compose.component.card.strongAccentCardFillColor
import com.careful.hyperfvm.compose.component.card.warningCardColors
import com.careful.hyperfvm.compose.data.dashboard.DashboardStatus
import com.careful.hyperfvm.compose.data.dashboard.DashboardStyle
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 进度背景的浓度：太深会盖住文字，太浅又看不出进度。 */
private const val ProgressAlpha = 0.15f

/** 彩色卡上副标题的透明度：比标题淡一档，又不至于看不清。 */
private const val DetailAlpha = 0.7f

/**
 * 一张状态卡解析完成的五种颜色，卡片只从这里取色，不再自己判断场景。
 *
 * @param card 卡片底色与内容色，也决定水波纹的颜色
 * @param title 标题文字
 * @param detail 副标题文字
 * @param status 右侧状态文字
 * @param progress 进度条的底色
 */
internal data class DashboardCardPalette(
    val card: CardColors,
    val title: Color,
    val detail: Color,
    val status: Color,
    val progress: Color,
)

/**
 * 仪表盘状态卡的全部配色规则，按 [DashboardStyle] 分四支写完，改配色只改这一处。
 *
 * | 外观 | 卡面 | 标题 | 右侧状态 | 进度条 |
 * |---|---|---|---|---|
 * | [DashboardStyle.Neutral] | 白 | 常规标题色 | 有内容用主题色，暂无/请等待用次要字色 | 主题色 × 15% |
 * | [DashboardStyle.Green] | 状态绿 | 内容色 | 有内容用强调绿，暂无/请等待用内容色 × 70% | 内容色 × 15% |
 * | [DashboardStyle.GreenProgress] | 白 | 常规标题色 | 有内容用强调绿，暂无/请等待用次要字色 | 与卡面同亮度档的状态绿 |
 * | [DashboardStyle.Red] | 勘误红 | 勘误红 | 有内容用勘误红，暂无/请等待用勘误红 × 70% | 勘误红 × 15% |
 *
 * 右侧状态只要不是「暂无」或「请等待…」（含「暂无配置」这类无内容状态）就用该套配色的强调色：
 * 白卡主题色、绿卡强调绿、红卡勘误红；无内容状态退回该卡的 summary 副标题色。
 * 状态文案因此和进度条、卡面同属一套配色，换一个说法（「已开启」「即将开始」）
 * 就会跟着变色，卡片自己不用判断。
 *
 * 绿卡的标题与右侧状态同用卡面内容色：Monet + 深色下 tertiaryContainer 本身是亮色，
 * 常规标题色（浅白）压上去会看不清；两者统一成 onTertiaryContainer 后整卡才像一个整体。
 * 白卡仍用常规标题色，绿只出现在底色和右侧那句状态上。
 * 红色卡是例外：它是整卡醒目的提示，标题也跟着染红。
 *
 * GreenProgress（美食悬赏声望翻倍）是白卡，进度底是整卡高的一条色块，
 * 上面压着常规文字，所以它不直接用 tertiaryContainer，而是用 [strongAccentCardFillColor]
 * 与卡面亮度对齐；右侧 X/Y 同理取与卡面对比更强的一支（[strongAccentCardAccentOnCardColor]）。
 *
 * [status] 只用来区分两种状态色：「暂无」开头与 [DashboardStatus.Pending] 算无内容，其余都算有内容。
 */
@Composable
internal fun dashboardCardPalette(style: DashboardStyle, status: String): DashboardCardPalette {
    val scheme = MiuixTheme.colorScheme
    val hasContent = status != DashboardStatus.Pending && !status.startsWith(DashboardStatus.None)
    return when (style) {
        DashboardStyle.Neutral -> {
            val card = CardDefaults.defaultColors()
            DashboardCardPalette(
                card = card,
                title = card.contentColor,
                detail = scheme.onSurfaceContainerVariant,
                status = if (hasContent) scheme.primary else scheme.onSurfaceContainerVariant,
                progress = scheme.primary.copy(alpha = ProgressAlpha),
            )
        }

        DashboardStyle.Green -> {
            // 特别强调Card：仪表盘「全天双爆开启」那张绿卡。
            val card = strongAccentCardColors()
            DashboardCardPalette(
                card = card,
                // 标题与右侧状态同色：深色 Monet 下内容色是 onTertiaryContainer，
                // 跟卡面配套，不会像常规标题色那样在彩色底上发灰。
                title = card.contentColor,
                detail = card.contentColor.copy(alpha = DetailAlpha),
                status = if (hasContent) strongAccentCardAccentColor() else card.contentColor.copy(alpha = DetailAlpha),
                progress = card.contentColor.copy(alpha = ProgressAlpha),
            )
        }

        DashboardStyle.GreenProgress -> {
            // 卡面同白卡，只在进度底与右侧 X/Y 上用绿。
            val card = CardDefaults.defaultColors()
            DashboardCardPalette(
                card = card,
                title = card.contentColor,
                detail = scheme.onSurfaceContainerVariant,
                status = if (hasContent) strongAccentCardAccentOnCardColor() else scheme.onSurfaceContainerVariant,
                // 与卡面同亮度档的状态绿，浅白标题压在进度底上仍然可读。
                progress = strongAccentCardFillColor(),
            )
        }

        DashboardStyle.Red -> {
            val card = warningCardColors()
            DashboardCardPalette(
                card = card,
                title = card.contentColor,
                detail = card.contentColor.copy(alpha = DetailAlpha),
                status = if (hasContent) card.contentColor else card.contentColor.copy(alpha = DetailAlpha),
                progress = card.contentColor.copy(alpha = ProgressAlpha),
            )
        }
    }
}
