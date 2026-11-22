package com.careful.hyperfvm.compose.screen.cardCatalog

import com.careful.hyperfvm.compose.shared.*

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import com.careful.hyperfvm.compose.component.card.statusCardAccentColor
import com.careful.hyperfvm.compose.component.card.statusCardBackgroundColor
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalogDataVersion
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 概览卡圆角，与目录卡一致。 */
private val OverviewCornerRadius = 20.dp

/** 版本行与「已收录 XX 张卡片」之间的间距，比两行文字的默认行距再松一点。 */
private val OverviewLineGap = 8.dp

/** 水印图标的尺寸。图标直接压在卡片右下角、不参与撑高，卡片高度只看文字区。 */
private val StatusIconSize = 84.dp

/**
 * 文字区到卡片边缘的内边距，与目录里防御卡的 BasicComponent 同一档（16dp）。
 * 卡片本身不留内边距：水印图标要贴住右下角，缩进只能由文字区自己承担。
 */
private val OverviewTextPadding = 16.dp

/**
 * 目录顶部的概览卡：左上「数据库版本：版本号」，下面一行「已收录 XX 张卡片」，
 * 右下角放一张卡片堆叠图标当水印，配色对齐 KernelSU 的运行状态卡。
 *
 * 原先右侧四张分表小卡（普通 / 金 / 融合 / 生肖）已经撤掉，各类型的作用与计数
 * 改由顶栏的筛选菜单承担，概览卡因此占满一行，只保留整卡汇总。
 *
 * 文字区用 [OverviewTextPadding] 缩进（与目录里的防御卡同一档 16dp），水印图标
 * 不参与排版、直接贴住卡片右下角。
 *
 * 名字不带 `CardCatalog` 前缀，避免与数据层的 [CardCatalog] 撞名。
 */
@Composable
internal fun CatalogOverview(modifier: Modifier = Modifier) {
    val colors = statusCardColors()
    // 同 KernelSU：Monet 下图标取主题色 0.8 透明度，静态色板下用固定的状态绿。
    val iconTint = statusCardAccentColor()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = OverviewCornerRadius,
        // 卡片本身不留内边距，水印才能贴住右下角；缩进交给文字区自己的 padding。
        insideMargin = PaddingValues(0.dp),
        colors = colors,
        pressFeedbackType = PressFeedbackType.Tilt,
        showIndication = true,
        // 只有按压反馈，没有跳转动作（同 Java 版概览卡）。
        onClick = {},
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 水印先画、文字后画：窄屏上文字压过来时，水印不会盖住文字。
            // 矢量图四周的透明留白已在 ic_cards.xml 里裁掉，图形轮廓直接顶到卡片边缘。
            Box(modifier = Modifier.matchParentSize()) {
                Icon(
                    painter = painterResource(Res.drawable.ic_cards),
                    contentDescription = null,
                    // 用 requiredSize 而不是 size：matchParentSize 给的是固定约束，
                    // size 会被父级尺寸改写，图标就又变成“跟着内容区缩放”了。
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .requiredSize(StatusIconSize),
                    tint = iconTint,
                )
            }
            Column(modifier = Modifier.padding(OverviewTextPadding)) {
                // 只留一行「数据库版本：版本号」，不再另起一行小标题。
                Text(
                    text = "数据库版本：$CardCatalogDataVersion",
                    style = MiuixTheme.textStyles.title3,
                    fontWeight = FontWeight.Bold,
                    color = colors.contentColor,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(OverviewLineGap))
                // 收录总数是整套卡表的汇总，不随顶栏筛选变化。
                Text(
                    text = "已收录${CardCatalog.cards.size}张卡片",
                    style = MiuixTheme.textStyles.body1,
                    fontWeight = FontWeight.Medium,
                    color = colors.contentColor,
                )
            }
        }
    }
}

/**
 * 概览卡配色：背景与正文色都用共享的状态卡取值（[statusCardBackgroundColor]），
 * 正文色沿用默认的 onSurfaceContainer，深浅色下都与底色成对。
 */
@Composable
private fun statusCardColors(): CardColors = CardDefaults.defaultColors(
    color = statusCardBackgroundColor(),
)
