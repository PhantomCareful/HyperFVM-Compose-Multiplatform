package com.careful.hyperfvm.compose.component.dashboard

import com.careful.hyperfvm.compose.shared.*

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.careful.hyperfvm.compose.ui.AppIcons
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.regularStatusCardColors
import com.careful.hyperfvm.compose.component.card.statusCardAccentColor
import com.careful.hyperfvm.compose.component.card.statusCardColors
import com.careful.hyperfvm.compose.component.card.warningCardColors
import com.careful.hyperfvm.compose.data.dashboard.DashboardCardId
import com.careful.hyperfvm.compose.data.dashboard.DashboardEntry
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.SinkFeedback
import top.yukonga.miuix.kmp.utils.pressable

/** 与项目里其它卡片保持一致的圆角。 */
private val CardCornerRadius = 20.dp

private val CardHorizontalPadding = 16.dp
private val CardVerticalPadding = 14.dp

/** 标题与状态之间的最小距离，状态文案长时靠它兜底。 */
private val TitleStatusGap = 12.dp

/** 顶部四张入口卡之间的缝：2×2 里横竖都是 8dp。 */
private val EntryCardGap = 8.dp

/**
 * 入口卡共用的尺寸与图标位置，照搬添加内容直达之前那对半宽卡。
 *
 * 右下角图标差不多和卡片一样高，从右下角越出边界、被卡片自己裁掉外面那截（KernelSU 的
 * 状态卡就是这么画的）。白底卡上它是水印，盖在文字上也不硌眼。
 */
private val EntryCardHeight = 96.dp
private val EntryIconSize = 90.dp
private val EntryIconOffsetX = 20.dp
private val EntryIconOffsetY = 23.dp

/** 白底卡右下角 Notes 水印在通用位置基础上再向右微调：升级 miuix 后符号版字形比旧版略小，视觉上偏左。 */
private val NotesWatermarkOffsetX = 4.dp

/** 入口卡的文字内边距：左右 14dp，标题上 14dp、摘要下 10dp。 */
private val EntryCardHorizontalPadding = 14.dp
private val EntryCardTitleVerticalPadding = 14.dp
private val EntryCardSummaryVerticalPadding = 10.dp

/** 白底卡右下角图标的水印透明度，与原更新公告卡一致。 */
private const val WatermarkIconAlpha = 0.16f

/** 摘要文字的透明度：对“当前版本”那一档，取内容色的 70%。 */
private const val SummaryAlpha = 0.7f

/** 数据图更新提示卡的文案。 */
private const val DataImageUpdateTitle = "数据图资源有新版本啦"
private const val DataImageUpdateSummary = "点击立即前往数据图合集更新图片"

/** 数据包更新提示卡的文案。 */
private const val DataPackUpdateTitle = "数据包有新版本啦"
private const val DataPackUpdateSummary = "点击更新，获取最新的道具图片、防御卡图片、概率公示等数据"

/**
 * 月末提醒卡的文案，同 Java 版 `text_dashboard_last_day_of_month`。
 */
private const val MonthEndText = "月末了，请注意清空积分和金券"

/** 数据索引重建卡的文案。 */
private const val IndexBuildingTitle = "正在构建数据索引"
private const val IndexBuildingSummary = "游戏数据更新后，App需要重新构建数据索引以保证各项功能正常使用\n构建过程中，主页各功能暂停使用，App可能会出现卡顿，请您耐心等待"

/** 重建卡进度条与上方文字的间距。 */
private val IndexBuildingBarGap = 10.dp

/** 进度条底槽的透明度：取正文色的 15%，与更新页下载进度条同一口径。 */
private const val IndexBuildingTrackAlpha = 0.15f

/** 数据刷新失败、本轮由本地备份模拟时的提示文案。 */
private const val SimulatedDataWarningText =
    "数据刷新失败，已通过上一次获取到的数据进行本地模拟。数据可能不准确，请尽快刷新。"

/** 内容直达卡的标题与摘要：假期特惠、荣誉殿堂、游戏小百科都收在它的目录页里。 */
private const val ContentDirectTitle = "内容直达"
private const val ContentDirectSummary = "获取一手游戏数据"

/** 道具查询卡：从数据中心的「特色功能」搬过来，点一下在仪表盘里弹查询弹层。 */
private const val ItemQueryTitle = "道具查询"
private const val ItemQuerySummary = "查询游戏内的道具"

/**
 * 仪表盘顶部四张入口卡，2×2 排布：左上温馨礼包、右上更新公告，
 * 左下道具查询、右下内容直达。
 *
 * 四张卡共用同一套排版（[DashboardEntryCard]）：左上标题、左下摘要、右下角一张压出边界的
 * 图标。它们作为整体参与拖动排序与卡片管理，所以这里只负责把四张卡排好。
 *
 * @param noticeModifier 只作用于更新公告卡：它是常驻的跳转入口，「一镜到底」的起点挂在它身上。
 * @param contentDirectModifier 只作用于内容直达卡，同样用来挂转场起点。
 * @param giftModifier 只作用于温馨礼包卡：保护锁关闭（或设备没有验证手段）时
 *   由调用方挂上「一镜到底」起点；开着保护锁时没挂源，入栈自动回退默认转场。
 */
@Composable
internal fun DashboardEntryCards(
    giftStatus: String,
    giftFailed: Boolean,
    onGiftClick: () -> Unit,
    onItemQueryClick: () -> Unit,
    noticeStatus: String,
    onNoticeClick: () -> Unit,
    onContentDirectClick: () -> Unit,
    modifier: Modifier = Modifier,
    noticeModifier: Modifier = Modifier,
    contentDirectModifier: Modifier = Modifier,
    giftModifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            DashboardGiftCard(
                title = DashboardCardId.SweetGift.title,
                status = giftStatus,
                failed = giftFailed,
                onClick = onGiftClick,
                modifier = giftModifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(EntryCardGap))
            DashboardNoticeCard(
                status = noticeStatus,
                onClick = onNoticeClick,
                modifier = noticeModifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(EntryCardGap))
        Row(modifier = Modifier.fillMaxWidth()) {
            // 道具查询就在温馨礼包底下：两张入口卡并排，不用再为高度互相迁就。
            DashboardItemQueryCard(
                onClick = onItemQueryClick,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(EntryCardGap))
            DashboardContentDirectCard(
                onClick = onContentDirectClick,
                modifier = contentDirectModifier.weight(1f),
            )
        }
    }
}

/**
 * 仪表盘的一行状态卡：左侧标题（可带一行副标题），右侧状态。
 *
 * 状态是「12/21」这种进度时，卡片背景按比例铺一层底色；其余状态是纯色卡片。
 * 所有颜色都来自 [dashboardCardPalette]：这里只管排版，不判断场景——
 * 右侧文字只要不是「暂无」或「请等待…」就用该套配色的强调色，无内容状态退回 summary 色。
 * 卡片带按压反馈与水波纹，点击行为由 [onClick] 决定（弹详情，或抢红包的提示）；
 * 长按拖动排序仍由外层手柄接管。带进度底的卡由 [DashboardProgressStatusCard]
 * 负责分层，保证按压反馈盖在进度底上面。
 *
 * @param title 卡面标题，由调用方传入（双爆会覆盖默认标题）。
 * @param progressReveal 进度条的展开系数（0→1 的曲线）：每次刷新后从 0 长到 1，
 *   背景条就会从左侧喷到目标宽度。它由屏幕层持有，卡片被列表回收再滚回来时不会重播。
 */
@Composable
internal fun DashboardStatusCard(
    title: String,
    entry: DashboardEntry,
    progressReveal: Animatable<Float, AnimationVector1D>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val progress = entry.progress
    val palette = dashboardCardPalette(style = entry.style, status = entry.status)
    if (progress == null) {
        // 没有进度底，点击与按压反馈继续交给 miuix Card 自己处理。
        AppCard(
            modifier = modifier.fillMaxWidth(),
            cornerRadius = CardCornerRadius,
            colors = palette.card,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
        ) {
            DashboardStatusCardBody(title = title, entry = entry, palette = palette)
        }
    } else {
        DashboardProgressStatusCard(
            title = title,
            entry = entry,
            palette = palette,
            progress = progress,
            progressReveal = progressReveal,
            modifier = modifier,
            onClick = onClick,
        )
    }
}

/**
 * 带背景进度底的状态卡。
 *
 * miuix 的 Card 把按压底色画在子内容之下：进度底如果也铺在子内容里，左半边的按压反馈
 * 会被不透明的进度色盖住，只剩没铺到的右侧会变暗。这里把卡面让给内容自己画——
 * 底层兄弟节点先铺卡面与进度底，点击层（[combinedClickable] + [LocalIndication]）后画，
 * 按压反馈就落在进度底上面。
 *
 * 缩放反馈用 miuix 的 [pressable] + [SinkFeedback]，参数与普通卡相同；它必须挂在卡片
 * 最外层（超椭圆裁角之内、内容之外，与 miuix Card 自己的结构一致），否则按下时内容
 * 缩小而裁角留在原处，四个角会露出方角。
 */
@Composable
private fun DashboardProgressStatusCard(
    title: String,
    entry: DashboardEntry,
    palette: DashboardCardPalette,
    progress: Float,
    progressReveal: Animatable<Float, AnimationVector1D>,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val sinkFeedback = remember { SinkFeedback() }
    AppCard(
        // 缩放挂在卡片最外层：裁角与内容落在同一个缩放层里，按下时圆角跟着一起缩。
        modifier = modifier
            .fillMaxWidth()
            .pressable(
                interactionSource = interactionSource,
                indication = sinkFeedback,
                delay = null,
            ),
        cornerRadius = CardCornerRadius,
        // 卡面透明：底色与进度底由下面的底层兄弟节点铺，Card 只保留超椭圆裁角。
        colors = palette.card.copy(color = Color.Transparent),
        pressFeedbackType = PressFeedbackType.None,
        showIndication = false,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 底层：卡面 + 进度底。卡片本身会把子内容裁成超椭圆，矩形不用自己处理圆角。
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        drawRect(color = palette.card.color)
                        val width = size.width * progress * progressReveal.value.coerceIn(0f, 1f)
                        if (width > 0f) {
                            drawRect(color = palette.progress, size = Size(width, size.height))
                        }
                    },
            )
            // 点击层：画在进度底之后，水波纹与按压底色才能盖住整张卡。
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = onClick,
                    ),
            ) {
                DashboardStatusCardBody(title = title, entry = entry, palette = palette)
            }
        }
    }
}

/** 状态卡的正文排版：标题、副标题与右侧状态，进度卡与普通卡共用。 */
@Composable
private fun DashboardStatusCardBody(
    title: String,
    entry: DashboardEntry,
    palette: DashboardCardPalette,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardHorizontalPadding, vertical = CardVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = palette.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.detail.isNotEmpty()) {
                Text(
                    text = entry.detail,
                    style = MiuixTheme.textStyles.body2,
                    color = palette.detail,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(TitleStatusGap))
        // 不给状态层权重：它按自身宽度测量后贴在行尾，标题列吃剩下的全部宽度，
        // 状态文案因此真正右对齐，而不是浮在中线右侧。
        Text(
            text = entry.status,
            style = MiuixTheme.textStyles.body1,
            fontWeight = FontWeight.Medium,
            color = palette.status,
            textAlign = TextAlign.End,
        )
    }
}

/**
 * 温馨礼包卡：照搬 KernelSU 的 miuix 运行状态卡。
 *
 * 排版与另三张入口卡共用 [DashboardEntryCard]：左上标题、左下状态、右下角一张压出边界的
 * 大对勾（Material 的 Rounded CheckCircleOutline，与 KernelSU 同款），只是换了一套状态卡底色。
 *
 * 文字配色对齐防御卡目录的版本卡：标题取卡片内容色（同版本号），
 * 左下那句状态取它的 70% 透明度（同「当前版本」）。
 *
 * [PressFeedbackType.Tilt] 也是 KernelSU 原样的按压倾斜反馈：`pressable` 自己解析按压手势，
 * 不依赖 `onClick`，点击与长按拖动的分工互不干扰。
 *
 * [failed] 为 true 时（这一轮领取出错）整卡换成 WarningCard 那套配色（淡粉底 + 亮红字），
 * 右下角的图标同时换成错误态，与左下那句状态文案保持一致。
 */
@Composable
internal fun DashboardGiftCard(
    title: String,
    status: String,
    failed: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = if (failed) {
        warningCardColors()
    } else {
        statusCardColors()
    }
    DashboardEntryCard(
        title = title,
        summary = status,
        // 点击进温馨礼包链接管理页（进页前已做过保护锁验证）。
        onClick = onClick,
        modifier = modifier,
        colors = colors,
        icon = { iconModifier ->
            Icon(
                painter = painterResource(
                    if (failed) Res.drawable.ic_error_circle_outline else Res.drawable.ic_check_circle_outline,
                ),
                contentDescription = null,
                modifier = iconModifier,
                tint = if (failed) colors.contentColor else statusCardAccentColor(),
            )
        },
    )
}

/**
 * 道具查询卡：点一下在仪表盘里弹道具查询弹层。
 *
 * 图标与更新公告、内容直达同款（[AppIcons.Notes]）且同样是右下角水印：三张白底卡共用一套
 * 视觉，只有标题与摘要不同。
 */
@Composable
internal fun DashboardItemQueryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardPlainEntryCard(
        title = ItemQueryTitle,
        summary = ItemQuerySummary,
        onClick = onClick,
        icon = AppIcons.Notes,
        modifier = modifier,
    )
}

/** 官方动态卡：点一下进 App 内的官方动态页（图文动态与投稿视频）。 */
@Composable
internal fun DashboardNoticeCard(
    status: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardPlainEntryCard(
        title = DashboardCardId.UpdateNotice.title,
        summary = status,
        onClick = onClick,
        icon = AppIcons.Notes,
        modifier = modifier,
    )
}

/**
 * 内容直达卡：点一下进假期特惠 / 荣誉殿堂 / 游戏小百科的目录页。
 *
 * 图标与更新公告卡同款（[AppIcons.Notes]）且同样是右下角的水印：两张卡都是「去看一样
 * 东西」的入口，认出其中一张就知道另一张怎么点。
 */
@Composable
internal fun DashboardContentDirectCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardPlainEntryCard(
        title = ContentDirectTitle,
        summary = ContentDirectSummary,
        onClick = onClick,
        icon = AppIcons.Notes,
        modifier = modifier,
    )
}

/**
 * 白底入口卡：更新公告原来那套画法——标题取 `onBackground`、摘要取 `onBackgroundVariant`，
 * 右下角一枚 90dp 图标压出边界、只留 16% 透明度当水印。
 *
 * 这就是「常规StatusCard」样式：配色与常规Card 完全相同，只有这套版式。
 * 水印不挡字，所以半宽卡上也照原样排：图标比卡片还高，越出去的部分被卡片自己裁掉。
 */
@Composable
private fun DashboardPlainEntryCard(
    title: String,
    summary: String,
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    DashboardEntryCard(
        title = title,
        summary = summary,
        onClick = onClick,
        modifier = modifier,
        titleColor = MiuixTheme.colorScheme.onBackground,
        summaryColor = MiuixTheme.colorScheme.onBackgroundVariant,
        icon = { iconModifier ->
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = iconModifier.offset(x = NotesWatermarkOffsetX),
                tint = MiuixTheme.colorScheme.onBackgroundVariant.copy(alpha = WatermarkIconAlpha),
            )
        },
    )
}

/**
 * 顶部四张入口卡共用的排版：左上标题、左下摘要、右下角一张压出边界的大图标。
 *
 * 几何与添加假期特惠之前的半宽卡完全一致（卡高 96dp、图标 90dp、溢出 20/23dp）：图标故意
 * 压在卡片边界上，越出去的那截被裁掉；白底卡上它只是水印刷淡，压到摘要上也看不出来。
 *
 * @param titleColor 标题颜色，默认取卡片内容色。
 * @param summaryColor 左下摘要的颜色，默认取内容色的 70%。
 * @param icon 画右下角那张图：调用方拿到已经摆好位置的 modifier，只负责挑图标与颜色。
 */
@Composable
private fun DashboardEntryCard(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: CardColors = regularStatusCardColors(),
    titleColor: Color = colors.contentColor,
    summaryColor: Color = colors.contentColor.copy(alpha = SummaryAlpha),
    icon: @Composable (Modifier) -> Unit,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        colors = colors,
        // KernelSU 原样的按压倾斜反馈：四张卡统一，不因白底/绿底而手感不同。
        pressFeedbackType = PressFeedbackType.Tilt,
        showIndication = true,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(EntryCardHeight)
                // 右下角图标故意溢出卡片边界，靠卡片自己裁。Android 上靠的是图层的矩形边界，
                // 桌面（Skiko）的离屏图层不裁边界，按压倾斜时就会看到溢出的那半截，
                // 所以这里显式裁一次，两端表现才一致。
                .clip(RoundedCornerShape(CardCornerRadius)),
        ) {
            icon(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = EntryIconOffsetX, y = EntryIconOffsetY)
                    .size(EntryIconSize),
            )
            Text(
                text = title,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = EntryCardHorizontalPadding,
                        end = EntryCardHorizontalPadding,
                        top = EntryCardTitleVerticalPadding,
                        bottom = EntryCardTitleVerticalPadding,
                    ),
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = summary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(
                        start = EntryCardHorizontalPadding,
                        end = EntryCardHorizontalPadding,
                        top = EntryCardSummaryVerticalPadding,
                        bottom = EntryCardSummaryVerticalPadding,
                    ),
                style = MiuixTheme.textStyles.body1,
                fontWeight = FontWeight.Medium,
                color = summaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 「数据图资源有新版本」提示卡：左边两句文案、右边一个更新图标，点整卡进数据图合集。
 *
 * 只在云端版本比本地新时由仪表盘显示，显隐与展开动画都在那边控制；
 * 配色跟温馨礼包卡同族，出现时不会像另一套视觉。
 */
@Composable
internal fun DashboardDataImageUpdateCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardUpdateCard(
        title = DataImageUpdateTitle,
        summary = DataImageUpdateSummary,
        onClick = onClick,
        modifier = modifier,
    )
}

/**
 * 「数据包有新版本」提示卡：与数据图那张同款，点整卡直接进更新页（首次更新那套界面）。
 *
 * 只在云端数据包版本比本地新时出现；进页后下载完成回到本页，卡会随下一轮检查自行收起。
 */
@Composable
internal fun DashboardDataPackUpdateCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardUpdateCard(
        title = DataPackUpdateTitle,
        summary = DataPackUpdateSummary,
        onClick = onClick,
        modifier = modifier,
    )
}

/** 两张「有新版本」提示卡共用的排版：左边标题与摘要，右边一个更新图标。 */
@Composable
private fun DashboardUpdateCard(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = statusCardColors().contentColor
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        colors = statusCardColors(),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CardHorizontalPadding, vertical = CardVerticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MiuixTheme.textStyles.title3,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                )
                Text(
                    text = summary,
                    style = MiuixTheme.textStyles.body1,
                    color = contentColor.copy(alpha = SummaryAlpha),
                )
            }
            Spacer(modifier = Modifier.width(TitleStatusGap))
            Icon(
                imageVector = AppIcons.Update,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = statusCardAccentColor(),
            )
        }
    }
}

/**
 * 「正在构建数据索引」进度卡：沿用两张更新提示卡的底色与文字排版，摘要下面多一条线性进度条。
 *
 * 只在配置包更新后首次解析游戏配置时出现（见 DataIndexBuilding）：道具表、四个合集、
 * 假期特惠、累计充值、年活动、兑换商店、欢乐扭蛋、婚礼与美食大赛都会把解析进度
 * 报到这里。解析完成自动收起；构建期间整页卡片的点击由仪表盘统一锁掉，这张卡自己不可点。
 * 进度一段一段报上来，进度条用补间动画推进，不会一跳一跳。
 */
@Composable
internal fun DashboardIndexBuildingCard(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = statusCardColors()
    val contentColor = colors.contentColor
    val accent = statusCardAccentColor()
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320, easing = LinearEasing),
        label = "dashboardIndexBuildProgress",
    )
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        colors = colors,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CardHorizontalPadding, vertical = CardVerticalPadding),
        ) {
            Text(
                text = IndexBuildingTitle,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
            Text(
                text = IndexBuildingSummary,
                style = MiuixTheme.textStyles.body1,
                color = contentColor.copy(alpha = SummaryAlpha),
            )
            Spacer(modifier = Modifier.height(IndexBuildingBarGap))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                progress = animated,
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = accent,
                    backgroundColor = contentColor.copy(alpha = IndexBuildingTrackAlpha),
                ),
            )
        }
    }
}

/**
 * 月末提醒卡：整卡一句提醒，配色同WarningCard（Java 版用的是 `colorErrorContainer`）。
 *
 * 对应 Java 版 `card_dashboard_last_day_of_month`：没有标题与状态之分，
 * 整段 20sp 粗体红字，这里用 headline2 那档字号还原。
 * 文案是固定的，不随任何数据源变化，也不再落到「获取失败」。
 */
@Composable
internal fun DashboardMonthEndCard(modifier: Modifier = Modifier) {
    val colors = warningCardColors()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 这张卡没有点击行为，但仍给一个空 onClick 才能拿到按压反馈。
        onClick = {},
    ) {
        Text(
            text = MonthEndText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CardHorizontalPadding, vertical = CardVerticalPadding),
            style = MiuixTheme.textStyles.headline2,
            fontWeight = FontWeight.Bold,
            color = colors.contentColor,
        )
    }
}

/**
 * 「本轮数据由本地备份模拟」警示卡：配色同WarningCard，内容是一整段提醒。
 *
 * 只要有数据源没连上、本轮启用了本地备份，它就出现在仪表盘最顶部；
 * 一次都没成功获取过数据时没有备份可用，卡片们照旧显示「获取失败」，这张卡不出现。
 */
@Composable
internal fun DashboardSimulationWarningCard(modifier: Modifier = Modifier) {
    val colors = warningCardColors()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = CardCornerRadius,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 纯提示，没有点击行为，但仍给一个空 onClick 才能拿到按压反馈。
        onClick = {},
    ) {
        Text(
            text = SimulatedDataWarningText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CardHorizontalPadding, vertical = CardVerticalPadding),
            style = MiuixTheme.textStyles.body2,
            color = colors.contentColor,
        )
    }
}
