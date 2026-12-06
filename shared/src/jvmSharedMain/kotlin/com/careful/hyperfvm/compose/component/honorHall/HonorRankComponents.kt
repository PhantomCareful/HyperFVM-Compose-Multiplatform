package com.careful.hyperfvm.compose.component.honorHall

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.data.honorHall.HonorPlatform
import com.careful.hyperfvm.compose.data.honorHall.HonorRankEntry
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.honorHall.serverLabel
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppCardSummaryAlpha
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.sheetCardColor
import com.careful.hyperfvm.compose.ui.sheetTextFieldColors
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Check
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 搜索框上下留白；与 InputField 最小高度一起构成顶栏 bottomContent 的高度。 */
private val SearchFieldVerticalPadding = 6.dp

/**
 * 弹层内分节小标题的内边距。
 *
 * 弹层内容自带 24dp 左右内边距，这里再加 16dp 正好与卡片内的标题文字对齐；
 * 卡片本身不再额外缩进，与强卡成功率计算器的选择弹层同一版心。
 */
private val SheetSectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 弹层里平台单选卡之间的间距。 */
private val PlatformCardGap = 8.dp

/** 区服输入框与下方范围提示之间的间距。 */
private val ServerHintGap = 6.dp

/**
 * 区服输入只放行数字：键盘类型是 Number 已经挡掉大半，
 * 这里再挡一遍粘贴进来的其他字符。
 */
private val DigitsOnly = InputTransformation {
    val filtered = asCharSequence().filter { it in '0'..'9' }
    if (filtered.length != length) {
        replace(0, length, filtered)
        selection = TextRange(filtered.length)
    }
}

/** 平台-区服标签的固定底色：需求指定，不随深浅色模式与主题变化。 */
private val PlatformTag4399 = Color(0xFFFA8335)
private val PlatformTagQQZone = Color(0xFFFECB06)
private val PlatformTag3366 = Color(0xFF77E710)
private val PlatformTagQQGame = Color(0xFF1DBEE8)
private val PlatformTag7k7k = Color(0xFFEC56DA)

/** 固定底色上的文字统一用深色：黄绿底也能保证对比度，不跟主题走。 */
private val PlatformTagContent = Color(0xFF1A1A1A)

/** 平台 → 标签底色。 */
private fun honorPlatformTagColor(platform: HonorPlatform): Color = when (platform) {
    HonorPlatform.Hl4399 -> PlatformTag4399
    HonorPlatform.QQZone -> PlatformTagQQZone
    HonorPlatform.T3366 -> PlatformTag3366
    HonorPlatform.QQGame -> PlatformTagQQGame
    HonorPlatform.K7K7 -> PlatformTag7k7k
}

/**
 * 榜单里的一条排名：卡片 + BasicComponent。
 *
 * 标题行参照防御卡数据详情页「人话解释」的排版：平台-区服做成带底色的标签
 * （[HonorPlatformServerTag]），角色名（公会榜为公会名）跟在后面占中间，
 * 名次放在行尾右上角、写作「No. XXX」。summary 按榜单字段顺序逐行展示。
 *
 * 整卡走 Sink 按压并保留触摸反馈；[emphasized] 为 true 时换成 强调Card 配色
 * （第一名，与 TipsCard 同一套强调色）。
 *
 * [rank] 是本次展示的名次：大总榜传合并名次，平台总榜传平台内名次，
 * 区服视图传该服的原始排名。
 */
@Composable
fun HonorRankCard(
    entry: HonorRankEntry,
    kind: HonorRankKind,
    rank: Int,
    emphasized: Boolean,
    modifier: Modifier = Modifier,
) {
    // 强调色整卡换底，标题与 summary 都跟着卡片配套色走（summary 取六成透明度）。
    val colors = if (emphasized) accentCardColors() else CardDefaults.defaultColors()
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 榜单条目没有跳转目标，但要挂一个空 onClick 才能让 Card 显示按压反馈。
        onClick = {},
    ) {
        // 不传 onClick：点击域与按压反馈留在整卡上，BasicComponent 只负责版心与排版。
        BasicComponent {
            // 顶部对齐：名字折行时，平台标签与名次仍然贴在卡片左右上角。
            Row(verticalAlignment = Alignment.Top) {
                // 图鉴榜的条目同样带平台区服（从 XML 的 plat / serverID 解析），照样显示标签。
                HonorPlatformServerTag(
                    text = entry.serverLabel(),
                    background = honorPlatformTagColor(entry.platform),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.name,
                    modifier = Modifier.weight(1f),
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.contentColor,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "No. $rank",
                    fontSize = MiuixTheme.textStyles.body1.fontSize,
                    fontWeight = FontWeight.Medium,
                    // 第一名用卡片配套色；其余用 primary，让名次在卡片里自然突出。
                    color = if (emphasized) colors.contentColor else MiuixTheme.colorScheme.primary,
                )
            }
            Text(
                text = honorRankSummary(entry, kind),
                modifier = Modifier.padding(top = 4.dp),
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                color = colors.contentColor.copy(alpha = AppCardSummaryAlpha),
            )
        }
    }
}

/**
 * 平台-区服标签：与「人话解释」的 TagLabel 同一套形状与字号（小圆角、footnote1），
 * 底色换成各平台的固定色，文字用深色保证对比度。
 */
@Composable
private fun HonorPlatformServerTag(text: String, background: Color) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MiuixTheme.textStyles.footnote1,
        color = PlatformTagContent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * 卡片的 summary：按需求里的字段顺序逐行展示，每项占一行。
 *
 * 普通榜 = 数值 / 所属公会；公会榜 = 公会等级 / 数值 / 会长。
 * 名次固定在标题行右上角（No. XXX），名字在标题行里，两处都不再重复。
 */
private fun honorRankSummary(entry: HonorRankEntry, kind: HonorRankKind): String = buildList {
    if (kind.isConsortia) {
        add("公会等级：${entry.guildLevel}")
        add("${kind.valueLabel}：${entry.value}")
        add("会长：${entry.unionName.ifEmpty { "无" }}")
    } else {
        add("${kind.valueLabel}：${entry.value}")
        add("所属公会：${entry.unionName.ifEmpty { "无" }}")
    }
}.joinToString("\n")

/** 区服号上限：QQ空间与 3366 是固定值，4399 取本轮探测结果（还没探测到时为 null）。 */
internal fun honorRankMaxServer(platform: HonorPlatform, maxServer4399: Int?): Int? =
    platform.fixedMaxServer ?: maxServer4399

/** 区服输入框下方的范围提示文案。 */
internal fun honorRankServerRangeText(platform: HonorPlatform, maxServer4399: Int?): String {
    val max = honorRankMaxServer(platform, maxServer4399)
    return if (max != null) {
        "可输入 1~$max"
    } else {
        "4399 的区服上限会在榜单加载完成后显示"
    }
}

/**
 * 筛选弹层：平台单选（可取消）+ 「是否查询具体区服榜单」开关 + 区服号码输入框。
 *
 * 平台单选卡与强卡成功率计算器的选择弹层同款：选中整卡换 强调Card 配色并带对勾，
 * 未选中用弹层内容卡底色；再点一次已选平台取消选择，列表回到大总榜。
 * 区服开关只在选了平台后出现：关闭显示所选平台总榜，开启后输入框出现，
 * 输入的号码由调用方做范围校验并实时切换列表。
 *
 * [platformOnly] 为 true（图鉴榜）时只有平台一个维度：不渲染区服开关与输入框，
 * 弹层标题也相应换成「筛选平台」。
 */
@Composable
fun HonorRankFilterSheet(
    show: Boolean,
    platform: HonorPlatform?,
    serverMode: Boolean,
    serverInput: String,
    maxServer4399: Int?,
    platformOnly: Boolean = false,
    onPlatformChange: (HonorPlatform?) -> Unit,
    onServerModeChange: (Boolean) -> Unit,
    onServerInputChange: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val maxServer = platform?.let { honorRankMaxServer(it, maxServer4399) }
    // 取消勾选平台后 platform 立刻变 null；退出动画期间若按 null 判空，整块内容会瞬间塌掉。
    // 留一份最后选中的平台，让开关与输入框按原样收起。
    val lastPlatform = remember { mutableStateOf<HonorPlatform?>(null) }
    SideEffect { if (platform != null) lastPlatform.value = platform }
    val shownPlatform = platform ?: lastPlatform.value
    // 只输数字：解析不出来（超长数字）按越界处理；超上限才算错误，空值交给提示文案引导。
    val serverOverRange = serverMode && serverInput.isNotEmpty() &&
        (serverInput.toIntOrNull() ?: Int.MAX_VALUE) > (maxServer ?: Int.MAX_VALUE)
    // 区服输入框改用 TextFieldState（String 版已弃用）：输入实时回传给页面。
    val serverFieldState = rememberTextFieldState(initialText = serverInput)
    LaunchedEffect(serverFieldState) {
        snapshotFlow { serverFieldState.text.toString() }
            .collect { onServerInputChange(it) }
    }
    LaunchedEffect(serverInput) {
        // 只有外部真的改了值（如打开开关时预填 "1"）才回灌；内容一致时不动，避免光标乱跳。
        if (serverFieldState.text.toString() != serverInput) {
            serverFieldState.setTextAndPlaceCursorAtEnd(serverInput)
        }
    }

    AppBottomSheet(
        show = show,
        title = if (platformOnly) "筛选平台" else "筛选平台区服",
        onDismissRequest = onDismissRequest,
        // 内容不长，但键盘弹出后仍以滚动手势为准；下滑只拖输入区，不误关弹层。
        enableNestedScroll = false,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SmallTitle(text = "选择平台（不选则看大总榜）", insideMargin = SheetSectionTitleMargin)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(PlatformCardGap),
            ) {
                HonorPlatform.entries.forEach { candidate ->
                    HonorPlatformCard(
                        platform = candidate,
                        selected = candidate == platform,
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                            // 再点一次已选平台取消选择，列表回到大总榜。
                            onPlatformChange(if (candidate == platform) null else candidate)
                        },
                    )
                }
            }
            // 区服开关只在选了平台后才有意义：大总榜状态下整块隐藏；
            // 图鉴榜没有区服维度，根本不挂这块。
            AnimatedVisibility(visible = platform != null && !platformOnly) {
                if (shownPlatform != null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.size(PlatformCardGap))
                        AppCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            colors = CardDefaults.defaultColors(color = sheetCardColor()),
                        ) {
                            SwitchPreference(
                                title = "是否查询具体区服榜单",
                                summary = "关闭则显示所选平台总榜",
                                checked = serverMode,
                                onCheckedChange = onServerModeChange,
                            )
                        }
                        AnimatedVisibility(visible = serverMode) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.size(PlatformCardGap))
                                TextField(
                                    state = serverFieldState,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = sheetTextFieldColors(),
                                    label = "区服号码",
                                    useLabelAsPlaceholder = true,
                                    inputTransformation = DigitsOnly,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done,
                                    ),
                                    onKeyboardAction = KeyboardActionHandler { focusManager.clearFocus() },
                                    lineLimits = TextFieldLineLimits.SingleLine,
                                )
                                Spacer(modifier = Modifier.size(ServerHintGap))
                                Text(
                                    text = if (serverOverRange) {
                                        "区服号码超出范围，${honorRankServerRangeText(shownPlatform, maxServer4399)}"
                                    } else {
                                        honorRankServerRangeText(shownPlatform, maxServer4399)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                                    color = if (serverOverRange) {
                                        MiuixTheme.colorScheme.error
                                    } else {
                                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    },
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.size(16.dp + navigationBarBottom))
        }
    }
}

/**
 * 平台单选卡：只有标题，没有 summary。
 *
 * 选中态整卡换成 强调Card 配色，标题用 contentColor；未选中用弹层内容卡底色，
 * 与强卡成功率计算器的选择行是同一套视觉。
 */
@Composable
private fun HonorPlatformCard(
    platform: HonorPlatform,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = if (selected) accentCardColors() else CardDefaults.defaultColors(color = sheetCardColor())
    val titleFontSize = MiuixTheme.textStyles.headline1.fontSize
    val titleAutoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = titleFontSize, stepSize = 0.5.sp)
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
        cornerRadius = 20.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = platform.title,
                modifier = Modifier.weight(1f),
                fontSize = titleFontSize,
                autoSize = titleAutoSize,
                maxLines = 1,
                fontWeight = FontWeight.Medium,
                color = if (selected) colors.contentColor else MiuixTheme.colorScheme.onSurfaceContainer,
            )
            if (selected) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = MiuixIcons.Basic.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colors.contentColor,
                )
            }
        }
    }
}

/**
 * 顶栏里的搜索框：输入框 + 展开时从右侧滑出的取消动作，与查黑名单页同款。
 *
 * [label] 按榜单区分：普通榜搜角色名，公会榜搜公会名。
 */
@Composable
fun HonorRankSearchBar(
    query: String,
    expanded: Boolean,
    label: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = SearchBarDefaults.InsideMargin.width,
                    vertical = SearchFieldVerticalPadding,
                ),
        ) {
            InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = { onSearch() },
                // 不把搜索态喂给输入框：展开态从保存状态恢复时，miuix 会主动抢焦点弹键盘。
                expanded = false,
                onExpandedChange = onExpandedChange,
                label = label,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
            exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
        ) {
            AppSearchCancelAction(
                onCancel = onCancel,
                modifier = Modifier.padding(end = 16.dp),
            )
        }
    }
}

/**
 * 首次加载的加载态：无限指示器 + 进度文案。
 *
 * 分区服抓取的榜要把五个平台的区服拉一遍（合服组只抓代表区服），进度按已完成区服数展示，
 * 4399 区服上限还在探测时给单独的文案；[global] 为 true（图鉴榜）时只有一份文件，
 * 不展示区服进度。
 */
@Composable
fun HonorRankLoading(
    padding: PaddingValues,
    progress: HonorRankRepository.Progress?,
    global: Boolean = false,
) {
    val text = when {
        global -> "正在加载榜单"
        progress == null -> "正在加载榜单"
        progress.probing -> "正在探测 4399 区服范围"
        else -> "正在加载区服 ${progress.finished}/${progress.total}"
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Text(
                text = text,
                modifier = Modifier.padding(top = 12.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
            Text(
                text = if (global) {
                    "榜单只有一份全服数据，请稍候"
                } else {
                    "首次加载需要逐个抓取区服榜单，请稍候"
                },
                modifier = Modifier.padding(top = 6.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
        }
    }
}

/** 一次都没加载成功时的失败态：说明卡 + 「重新加载」。 */
@Composable
fun HonorRankFailed(
    padding: PaddingValues,
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding() + 24.dp)
            .padding(horizontal = 12.dp),
    ) {
        TipsCard(tips = message, outerPadding = PaddingValues(0.dp))
        TextButton(
            text = "重新加载",
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = ButtonDefaults.textButtonColorsPrimary(),
        )
    }
}

/** 列表里的一条说明（未输入区服、号码越界、搜索无结果）：居中的次要文字。 */
@Composable
fun HonorRankHint(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        color = MiuixTheme.colorScheme.onBackgroundVariant,
        fontSize = MiuixTheme.textStyles.body2.fontSize,
        textAlign = TextAlign.Center,
    )
}

/** 列表尾部的加载行：还有下一页时显示，追加完成后由外层换成「已显示全部」。 */
@Composable
fun HonorRankLoadMoreRow(loading: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            InfiniteProgressIndicator(size = 20.dp)
            Text(
                text = "正在加载更多…",
                modifier = Modifier.padding(start = 8.dp),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        } else {
            Text(
                text = "上滑加载更多",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
    }
}

/** 全部条目都已展示时的收尾行。 */
@Composable
fun HonorRankAllLoadedRow(count: Int) {
    Text(
        text = "已显示全部 $count 条",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        textAlign = TextAlign.Center,
        style = MiuixTheme.textStyles.body2,
        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
    )
}
