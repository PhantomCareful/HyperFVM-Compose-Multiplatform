package com.careful.hyperfvm.compose.component.card

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.careful.hyperfvm.compose.ui.LocalInOverlayPanel
import com.careful.hyperfvm.compose.ui.sheetCardColor
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_SYSTEM
import com.careful.hyperfvm.compose.ui.theme.LocalColorMode
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 全站卡片配色规范，共 12 种样式。后续交流说「用 XXCard 样式」，指的就是这里的一支；
 * 新增配色先往这张表里加一行，再写对应的颜色函数，不要在调用点就地拼 [CardDefaults.defaultColors]。
 *
 * | 样式 | 底色 | 内容色（文字/水波纹） | 典型用途 |
 * |---|---|---|---|
 * | TipsCard | 常规 Card 底（surfaceContainer；弹层内自动换 sheetCardColor） | onSurfaceVariantSummary | 页面顶部的轻量提示 |
 * | WarningCard | 淡粉 / 深色暗红（#F8E2E2 / #310808） | 亮红 #F72727 | 勘误警告、错误提示 |
 * | 特别StatusCard | 动态 secondaryContainerVariant / 静态状态绿（#DFFAE4 / #1A3825） | 动态 onSecondaryContainerVariant / 静态 onSurfaceContainer | 运行状态卡（温馨礼包、数据库版本） |
 * | 待定StatusCard | 固定暖黄（#FFF8E1 / #3A3420） | 警告黄（#FFB300 / #F9A825） | 加载中的状态卡（温馨礼包「请等待…」） |
 * | 常规StatusCard | 同常规 Card | 同常规 Card | 仪表盘官方动态入口卡 |
 * | 强调Card | 动态 secondaryContainerVariant / 静态 tertiaryContainer | 动态 onSecondaryContainerVariant / 静态 onTertiaryContainer | 选中态、突出强调的卡片（四叶草选择） |
 * | 特别强调Card | 动态 tertiaryContainer / 静态状态绿 | 动态 onTertiaryContainer / 静态 onSurfaceContainer | 活动进行中的绿卡（全天双爆开启） |
 * | 气泡 | tertiaryContainer | onTertiaryContainer | 小圆角底色标签（人话解释标题） |
 * | 常规Card | surfaceContainer | onSurfaceContainer | miuix 标准卡片 |
 * | 内嵌Card | surfaceContainerHigh | onSurfaceContainer | 常规 Card 内部需要拉出边界的按钮 / 小块（试衣间概览卡的普通按钮） |
 * | 常规强调Card | 常规 Card 只换强调Card 底 | 常规 onSurfaceContainer | 需要强调底色但文字保持常规的卡片 |
 * | 主按钮Card | primary（禁用 disabledPrimaryButton） | onPrimary（禁用 disabledOnPrimaryButton） | miuix 标准主按钮配色的卡片按钮（试衣间「保存到衣橱」） |
 *
 * 「常规」变体（[regularAccentCardColors]）只换底色，文字仍用常规内容色，
 * 与强调Card 的配套内容色区分开。特别强调Card 没有常规变体：Monet + 深色下
 * tertiaryContainer 不一定压得住常规内容色，必须用 [strongAccentCardContentColor]
 * 这套配套内容色；要把这抹绿铺到常规卡面里（进度底、强调字），则用
 * [strongAccentCardFillColor] / [strongAccentCardAccentOnCardColor]，它们的亮度按卡面校准。
 *
 * 例外的容器适配色：弹层里的内容卡用 [com.careful.hyperfvm.compose.ui.sheetCardColor]，
 * 它跟着弹层面板（轻透磨砂 / 柔光玻璃）走，不属于上面 12 种语义样式。
 * TipsCard 落在弹层 / 对话框面板里时也自动切到这一档（见 [LocalInOverlayPanel]）。
 *
 * 静态 = miuix 自带的非 Monet 色板（[MiuixTheme.isDynamicColor] 为 false）。
 */

/** 是否为 Monet 动态取色（系统取色）。强调Card 的两支配色按它分叉。 */
private val isMonet: Boolean
    @Composable get() = LocalColorMode.current in COLOR_MODE_MONET_SYSTEM..COLOR_MODE_MONET_DARK

// ---- 1. TipsCard ----

/**
 * TipsCard：页面顶部的轻量提示卡，对齐 Mishka 设置页
 * 「此页设置修改后需要重启代理服务生效」那张卡。
 *
 * 底就是常规 Card（surfaceContainer），正文用次要文字色 onSurfaceVariantSummary，
 * 提示卡不抢内容卡的视觉。文字字号 13sp 由 `TipsCard` 组件负责，配色只取这一处。
 *
 * 落在弹层 / 对话框里时，面板底色与常规 Card 恰好相同（静态色板下背景与
 * surfaceContainer 同色），底色自动换成 [sheetCardColor]，卡片边界不会糊进面板。
 */
@Composable
fun tipsCardColors(): CardColors = CardDefaults.defaultColors(
    color = if (LocalInOverlayPanel.current) {
        sheetCardColor()
    } else {
        MiuixTheme.colorScheme.surfaceContainer
    },
    contentColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
)

// ---- 2. WarningCard ----

private val WarningCardContainerLight = Color(0xFFF8E2E2)
private val WarningCardContainerDark = Color(0xFF310808)
private val WarningCardContent = Color(0xFFF72727)

/**
 * WarningCard：勘误警告等需要醒目红提示的场景，名字来自它第一次使用的「勘误警告」卡。
 *
 * 淡粉底（深色下暗红底）+ 亮红文字。
 * miuix Android 色板里这两个值与 Compose 按主题推导的 errorContainer 不同，
 * 这里直接使用固定值，保证配色稳定。
 */
@Composable
fun warningCardColors(): CardColors = CardDefaults.defaultColors(
    color = warningCardBackgroundColor(),
    contentColor = WarningCardContent,
)

/**
 * WarningCard 的底色，单独暴露给需要警告底色但自定义内容色的场景
 * （如商城抢购「已绑定」气泡沿用 [warningCardContentColor] 的红字）。
 */
@Composable
fun warningCardBackgroundColor(): Color =
    if (isInDarkTheme()) WarningCardContainerDark else WarningCardContainerLight

/**
 * WarningCard 的强调红，单独给需要「警告」语义的地方复用（如弹层里的「删除账号」按钮）。
 *
 * 与 [warningCardColors] 的 contentColor 是同一个值，取色处只有这一份。
 */
fun warningCardContentColor(): Color = WarningCardContent

// ---- 3. 特别StatusCard ----

/** miuix 状态卡的固定绿色。 */
val StatusCardIconGreen = Color(0xFF36D167)

private val StatusCardBackgroundLight = Color(0xFFDFFAE4)
private val StatusCardBackgroundDark = Color(0xFF1A3825)

/**
 * 特别StatusCard：运行状态卡。
 *
 * 版式：大标题 + 下方说明，右下角一枚压出边界的大对勾，Tilt 按压倾斜。
 * 项目里温馨礼包卡、防御卡全能数据库的数据库版本卡用它。
 * Monet 下内容色取 onSecondaryContainerVariant，与底色成对；静态色板下沿用默认的 onSurfaceContainer。
 */
@Composable
fun statusCardColors(): CardColors = CardDefaults.defaultColors(
    color = statusCardBackgroundColor(),
    contentColor = statusCardContentColor(),
)

/**
 * 特别StatusCard 的底色：Monet 动态取色下取 secondaryContainerVariant
 * （secondary 调色板，彩色且与 on 色高对比；rc06 的 secondaryContainer 映射到中性灰，
 * Monet 下不再使用），miuix 静态色板下用状态卡绿（浅色 #DFFAE4 / 深色 #1A3825）。
 */
@Composable
fun statusCardBackgroundColor(): Color = when {
    MiuixTheme.isDynamicColor -> MiuixTheme.colorScheme.secondaryContainerVariant
    isInDarkTheme() -> StatusCardBackgroundDark
    else -> StatusCardBackgroundLight
}

/**
 * 特别StatusCard 的内容色（标题、正文），与 [statusCardBackgroundColor] 成对：
 * Monet 下取 onSecondaryContainerVariant，miuix 静态色板下用 onSurfaceContainer。
 */
@Composable
fun statusCardContentColor(): Color = if (MiuixTheme.isDynamicColor) {
    MiuixTheme.colorScheme.onSecondaryContainerVariant
} else {
    MiuixTheme.colorScheme.onSurfaceContainer
}

/**
 * 特别StatusCard 的强调色（图标、强调文字），与 [statusCardBackgroundColor] 成对：
 * Monet 下取 onSecondaryContainerVariant（同 Mishka 状态卡的图文色），
 * miuix 静态色板下用固定的状态绿。
 */
@Composable
fun statusCardAccentColor(): Color = if (MiuixTheme.isDynamicColor) {
    MiuixTheme.colorScheme.onSecondaryContainerVariant
} else {
    StatusCardIconGreen
}

// ---- 3b. 待定StatusCard ----

/** 待定状态卡的暖黄底：浅色奶油黄 / 深色暗琥珀，固定值不随 Monet 走（对齐 Mishka 的 Pending 状态）。 */
private val PendingStatusCardBackgroundLight = Color(0xFFFFF8E1)
private val PendingStatusCardBackgroundDark = Color(0xFF3A3420)

/** 待定状态卡的警告黄：浅色亮琥珀 / 深色柔和琥珀，与底色成对（同 Mishka 的 warning）。 */
private val PendingStatusCardContentLight = Color(0xFFFFB300)
private val PendingStatusCardContentDark = Color(0xFFF9A825)

/**
 * 待定StatusCard：加载中 / 切换中的状态卡（温馨礼包「请等待…」）。
 *
 * 固定暖黄底 + 警告黄图文，不随 Monet 变化；左下摘要仍用 onSurfaceVariantSummary，
 * 保证浅底上「请等待…」可读。底色与内容色对齐 Mishka 状态卡的 Pending 分支。
 */
@Composable
fun pendingStatusCardColors(): CardColors = CardDefaults.defaultColors(
    color = pendingStatusCardBackgroundColor(),
    contentColor = pendingStatusCardContentColor(),
)

/** 待定StatusCard 的底色：浅色 #FFF8E1 / 深色 #3A3420。 */
@Composable
fun pendingStatusCardBackgroundColor(): Color =
    if (isInDarkTheme()) PendingStatusCardBackgroundDark else PendingStatusCardBackgroundLight

/** 待定StatusCard 的内容色（标题、图标）：浅色 #FFB300 / 深色 #F9A825。 */
@Composable
fun pendingStatusCardContentColor(): Color =
    if (isInDarkTheme()) PendingStatusCardContentDark else PendingStatusCardContentLight

// ---- 4. 常规StatusCard ----

/**
 * 常规StatusCard：仪表盘官方动态入口卡。
 *
 * 配色与 [regularCardColors] 完全相同，差别只在版式：StatusCard 版式是
 * 左上标题、左下摘要、右下角一枚水印大图标（见仪表盘的 `DashboardEntryCard`）。
 * 单定义一个函数是为了让「常规StatusCard 样式」在调用点一眼可读。
 */
@Composable
fun regularStatusCardColors(): CardColors = regularCardColors()

// ---- 5. 强调Card ----

/**
 * 强调Card：强卡成功率计算器「选择四叶草」弹层里选中项那种卡。
 *
 * Monet 动态取色下用 secondaryContainerVariant 系（彩色底 + 高对比 on 色，同 Mishka 状态卡），
 * miuix 静态色板下用 tertiaryContainer 系，都取各自的 on* 配套色。用于选中态、需要突出强调的卡片。
 */
@Composable
fun accentCardColors(): CardColors = CardDefaults.defaultColors(
    color = accentCardBackgroundColor(),
    contentColor = accentCardContentColor(),
)

/** 强调Card 的底色，单独暴露给需要「强调底色 + 自定义文字色」的版式。 */
@Composable
fun accentCardBackgroundColor(): Color = if (isMonet) {
    MiuixTheme.colorScheme.secondaryContainerVariant
} else {
    MiuixTheme.colorScheme.tertiaryContainer
}

/** 强调Card 的配套内容色，与 [accentCardBackgroundColor] 成对。 */
@Composable
fun accentCardContentColor(): Color = if (isMonet) {
    MiuixTheme.colorScheme.onSecondaryContainerVariant
} else {
    MiuixTheme.colorScheme.onTertiaryContainer
}

// ---- 6. 特别强调Card ----

/**
 * 特别强调Card：仪表盘「全天双爆开启」那张绿卡。
 *
 * 非 Monet 下与特别StatusCard 同一份固定状态绿；Monet 下改用 tertiaryContainer，
 * 与特别StatusCard 用的 secondaryContainerVariant 区分开：两种绿同屏时不会糊成一片。
 */
@Composable
fun strongAccentCardColors(): CardColors = CardDefaults.defaultColors(
    color = strongAccentCardBackgroundColor(),
    contentColor = strongAccentCardContentColor(),
)

/** 特别强调Card 的底色；也要铺到常规卡面里时（如绿卡进度底）用 [strongAccentCardFillColor]。 */
@Composable
fun strongAccentCardBackgroundColor(): Color = when {
    MiuixTheme.isDynamicColor -> MiuixTheme.colorScheme.tertiaryContainer
    isInDarkTheme() -> StatusCardBackgroundDark
    else -> StatusCardBackgroundLight
}

/**
 * 特别强调Card 的内容色，作为 [top.yukonga.miuix.kmp.basic.Card] 的 `contentColor` 使用：
 * 决定水波纹的颜色。标题和状态文字各自在调用点显式指定，不跟它走。
 */
@Composable
fun strongAccentCardContentColor(): Color = if (MiuixTheme.isDynamicColor) {
    MiuixTheme.colorScheme.onTertiaryContainer
} else {
    MiuixTheme.colorScheme.onSurfaceContainer
}

/**
 * 特别强调Card 的强调色：同特别StatusCard 圆圈对勾那根绿。
 *
 * 用于「今日开启 / 可以领奖 / 持续到…」这类绿卡状态文字，以及声望翻倍开启时
 * 美食悬赏的 X/Y。Monet 下改用 onTertiaryContainer，跟着动态色板走。
 */
@Composable
fun strongAccentCardAccentColor(): Color = if (MiuixTheme.isDynamicColor) {
    MiuixTheme.colorScheme.onTertiaryContainer
} else {
    StatusCardIconGreen
}

/** 进度底允许比卡面亮出的亮度差；超过就向卡面压回。 */
private const val FillLuminanceGap = 0.1f

/** 压回卡面时的混合比例：留三成绿意，其余贴回卡面。 */
private const val FillTowardFace = 0.7f

/**
 * 特别强调绿铺在常规卡面里用的填充色：美食悬赏开启声望翻倍时，卡片背景里那条进度底。
 *
 * 进度底是整卡高度的一条色块，上面又压着卡片的常规文字，所以它得和卡面同一亮度档：
 * 静态色板直接用固定的状态绿（浅色 #DFFAE4 / 深色 #1A3825），本来就同档；
 * Monet 的 tertiaryContainer 在 SPEC_2025 里是 tone≈93 的亮色，深色主题下和卡面
 * 差得太远，浅白文字压上去看不清——亮度明显高于卡面时按比例向卡面压回。
 * 2021 的深容器与浅色主题的亮容器和卡面同档，无需调整。
 */
@Composable
fun strongAccentCardFillColor(): Color {
    if (!MiuixTheme.isDynamicColor) {
        return if (isInDarkTheme()) StatusCardBackgroundDark else StatusCardBackgroundLight
    }
    val container = MiuixTheme.colorScheme.tertiaryContainer
    val face = MiuixTheme.colorScheme.surfaceContainer
    return if (isInDarkTheme() && container.luminance() > face.luminance() + FillLuminanceGap) {
        lerp(container, face, FillTowardFace)
    } else {
        container
    }
}

/**
 * 特别强调绿在常规卡面上的强调字色（美食悬赏的 X/Y、活动状态文字）。
 *
 * tertiaryContainer 与 onTertiaryContainer 哪个跟卡面对比强就用哪个：
 * SPEC_2021 是深容器 + 亮 on 色，SPEC_2025 反过来是亮容器 + 深 on 色，
 * 深浅主题下自动对准，不用再按规格分叉。
 */
@Composable
fun strongAccentCardAccentOnCardColor(): Color {
    if (!MiuixTheme.isDynamicColor) return StatusCardIconGreen
    val face = MiuixTheme.colorScheme.surfaceContainer
    val container = MiuixTheme.colorScheme.tertiaryContainer
    val onContainer = MiuixTheme.colorScheme.onTertiaryContainer
    val containerGap = kotlin.math.abs(container.luminance() - face.luminance())
    val onContainerGap = kotlin.math.abs(onContainer.luminance() - face.luminance())
    return if (containerGap >= onContainerGap) container else onContainer
}

// ---- 7. 气泡 ----

/**
 * 气泡：小圆角底色标签，防御卡详情页「人话解释」每一条的标题用它。
 *
 * 低饱和 tertiaryContainer 底 + 同系深色文字，Monet 与静态色板都跟着主题走。
 * 圆角 6dp、内边距 6/2、footnote1 字号由 `TagLabel` 组件负责。
 */
@Composable
fun bubbleBackgroundColor(): Color = MiuixTheme.colorScheme.tertiaryContainer

/** 气泡的文字色，与 [bubbleBackgroundColor] 成对。 */
@Composable
fun bubbleContentColor(): Color = MiuixTheme.colorScheme.onTertiaryContainer

/**
 * 气泡Card：把气泡配色铺到整张卡片上，内容直达各目录大卡里的入口气泡用它。
 *
 * 底色与文字就是 [bubbleBackgroundColor] / [bubbleContentColor]；圆角由调用方定，
 * 内容直达用 12dp，比大卡轻一档。
 */
@Composable
fun bubbleCardColors(): CardColors = CardDefaults.defaultColors(
    color = bubbleBackgroundColor(),
    contentColor = bubbleContentColor(),
)

// ---- 8. 常规Card ----

/** 常规Card：miuix 标准卡片，surfaceContainer 底 + onSurfaceContainer 文字。 */
@Composable
fun regularCardColors(): CardColors = CardDefaults.defaultColors()

// ---- 9. 常规强调Card ----

/**
 * 常规强调Card：常规Card 只把底色换成 [accentCardBackgroundColor]，内容色保持常规的
 * onSurfaceContainer，强调感只来自底色。
 */
@Composable
fun regularAccentCardColors(): CardColors = CardDefaults.defaultColors(
    color = accentCardBackgroundColor(),
)

// ---- 10. 内嵌Card ----

/**
 * 内嵌Card：常规 Card 里面的按钮 / 小块，取比卡面（surfaceContainer）亮一档的
 * surfaceContainerHigh，才在卡面上分得出边界。
 *
 * 试衣间概览卡里的普通按钮（性别未选中项与随机 / 重置）用它：面板自身就是
 * 常规 Card，按钮若再取常规 Card 底会与面板糊成一片，看不出是个按钮。
 */
@Composable
fun nestedCardColors(): CardColors = CardDefaults.defaultColors(
    color = MiuixTheme.colorScheme.surfaceContainerHigh,
)

// ---- 11. 主按钮Card ----

/**
 * 主按钮Card：沿用 miuix 标准主按钮（`ButtonDefaults.textButtonColorsPrimary`）的配色——
 * primary 底 + onPrimary 文字；禁用时整对换成 disabledPrimaryButton / disabledOnPrimaryButton，
 * 与 miuix 按钮的禁用态一致。试衣间概览卡的「保存到衣橱」用它。
 */
@Composable
fun primaryButtonCardColors(enabled: Boolean = true): CardColors = CardDefaults.defaultColors(
    color = primaryButtonCardBackgroundColor(enabled),
    contentColor = primaryButtonCardContentColor(enabled),
)

/** 主按钮Card 的底色：miuix 标准主按钮的 primary，禁用时 disabledPrimaryButton。 */
@Composable
fun primaryButtonCardBackgroundColor(enabled: Boolean = true): Color = if (enabled) {
    MiuixTheme.colorScheme.primary
} else {
    MiuixTheme.colorScheme.disabledPrimaryButton
}

/** 主按钮Card 的内容色：miuix 标准主按钮的 onPrimary，禁用时 disabledOnPrimaryButton。 */
@Composable
fun primaryButtonCardContentColor(enabled: Boolean = true): Color = if (enabled) {
    MiuixTheme.colorScheme.onPrimary
} else {
    MiuixTheme.colorScheme.disabledOnPrimaryButton
}
