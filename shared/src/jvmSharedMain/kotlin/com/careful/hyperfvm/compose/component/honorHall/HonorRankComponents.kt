package com.careful.hyperfvm.compose.component.honorHall

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.data.honorHall.HonorPlatform
import com.careful.hyperfvm.compose.data.honorHall.HonorRankEntry
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.honorHall.HonorRankRepository
import com.careful.hyperfvm.compose.data.honorHall.HonorServerOption
import com.careful.hyperfvm.compose.data.honorHall.MergedServerGroup
import com.careful.hyperfvm.compose.data.honorHall.honorServerOptions
import com.careful.hyperfvm.compose.data.honorHall.representativeServer
import com.careful.hyperfvm.compose.data.honorHall.serverLabel
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppCardSummaryAlpha
import com.careful.hyperfvm.compose.ui.AppSearchCancelAction
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.anim.folmeSpring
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
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Check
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

/** 弹层里两列卡片（平台 / 区服）之间与卡片块之间的间距。 */
private val SheetCardGap = 8.dp

/** 平台网格按两列排：五个平台切成三行，最后一行右侧补空位。 */
private val PlatformRows = HonorPlatform.entries.chunked(2)

/**
 * 弹层内容高度变化的弹簧：切换或取消平台时，区服候选区从几行长到一屏、或缩回几行，
 * 弹层跟着弹簧过渡而不是瞬间跳变；规格与道具查询、仪表盘详情等弹层一致。
 */
private val SheetResizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)

/** 切换平台时新区服分节各行淡入的弹簧：展开规格，与 miuix 展开动画同一套参数。 */
private val ServerFadeInSpec = folmeSpring<Float>(damping = 1.0f, response = 0.35f)

/** 切换 / 取消平台时旧区服分节各行淡出的弹簧：收起规格，与 miuix 按压退出一致。 */
private val ServerFadeOutSpec = folmeSpring<Float>(damping = 0.95f, response = 0.2f)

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

/** 区服候选为空时的提示文案：4399 的区服上限还没探测到（榜单还没加载完成）时显示。 */
internal fun honorRankServerRangeText(platform: HonorPlatform, maxServer4399: Int?): String {
    val max = honorRankMaxServer(platform, maxServer4399)?.takeIf { it > 0 }
    return if (max != null) {
        "可选择的区服为 1~$max"
    } else {
        "4399 的区服范围会在榜单加载完成后显示"
    }
}

/**
 * 筛选弹层：平台单选（可取消）+ 所选平台直接展开的区服候选卡片。
 *
 * 平台与区服都按两列网格排：选中的卡换成 强调Card 配色并在右侧显示对勾，
 * 未选中用弹层内容卡底色；再点一次已选平台取消选择，列表回到大总榜。
 * 选了平台后直接列出该平台的区服候选：不勾选区服就是看该平台总榜，勾选某个区服
 * （合服组按合服表折叠成一项，如 4399 的 `2~6`）就切到该区服的原始排名；
 * 再点一次已选的区服取消勾选，同样回到平台总榜。
 *
 * 整个弹层只有一个 LazyColumn：平台网格与区服候选在同一个列表里一起滚，平台不固定在上方。
 * 切换平台时旧平台的区服分节 key 消失、新平台的新 key 进入，由 animateItem 各自淡出淡入；
 * 列表高度随候选数量变化，交给外层 animateContentSize 走弹簧。两个分节小标题都直接贴着
 * 各自网格，不额外加垂直间距——[SmallTitle] 自带的 8dp 下内边距就是标题与下方内容的间距，
 * 行间距由每行自己的底部内边距给出。候选很多（4399 约七十项）也保持惰性渲染。
 * [platformOnly] 为 true（图鉴榜）时只有平台一个维度：不渲染区服分节，
 * 弹层标题也相应换成「筛选平台」。
 *
 * [mergedGroups] 是合服表快照，用来把同组区服折叠成一项；[maxServer4399] 还没
 * 探测到（null）时 4399 没有可列的候选，改显示范围提示。
 */
@Composable
fun HonorRankFilterSheet(
    show: Boolean,
    platform: HonorPlatform?,
    serverInput: String,
    maxServer4399: Int?,
    mergedGroups: List<MergedServerGroup>,
    platformOnly: Boolean = false,
    onPlatformChange: (HonorPlatform?) -> Unit,
    onServerSelect: (HonorServerOption?) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 图鉴榜没有区服维度：区服分节永远不出现。
    val sectionPlatform = if (platform != null && !platformOnly) platform else null

    AppBottomSheet(
        show = show,
        title = if (platformOnly) "筛选平台" else "筛选平台区服",
        onDismissRequest = onDismissRequest,
        // 4399 候选很多，下滑只滚列表，不把弹层拖下去。
        enableNestedScroll = false,
        // 候选最多时占满全屏（顶部安全区由库自己留），内容少时由内容自己撑开。
        maxHeightFraction = 1f,
    ) {
        // 候选按当前平台算一次：未选平台或图鉴榜时为空列表。
        val options = remember(sectionPlatform, maxServer4399, mergedGroups) {
            if (sectionPlatform == null) {
                emptyList()
            } else {
                honorServerOptions(
                    sectionPlatform,
                    honorRankMaxServer(sectionPlatform, maxServer4399),
                    mergedGroups,
                )
            }
        }
        val serverRows = remember(options) { options.chunked(2) }
        // 选中态按合服折算：旧偏好里存的组内任意号码（如 5）归到代表区服（2），
        // 对得上「2~6」那一组。
        val selectedServer = remember(serverInput, sectionPlatform, mergedGroups) {
            if (sectionPlatform == null) {
                null
            } else {
                serverInput.toIntOrNull()?.takeIf { it > 0 }
                    ?.let { representativeServer(sectionPlatform, it, mergedGroups) }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                // 切换 / 取消平台时列表高度变化走弹簧，弹层不会瞬间长高 / 塌陷。
                // clipToBounds 必须写在 animateContentSize 之前（更外层）：动画期间新内容被
                // 裁在动画后的高度里，像从弹层底部「长」出来。
                .clipToBounds()
                .animateContentSize(animationSpec = SheetResizeSpec),
        ) {
            // 平台与区服共用这一个 LazyColumn，整份内容一起滚。也正因为它是一个滚动列表，
            // 不能加 verticalArrangement 之类的垂直间距：那会把 SmallTitle 自带的 8dp 下内边距
            // 叠成 16dp，不符合 miuix 规范；行间距一律由每行自己的底部内边距给出。
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    // 内容不足一屏时贴合内容高度，多了才占满剩余高度并在列表内滚动。
                    .weight(1f, fill = false),
                // 底部安全区放在列表的 contentPadding 里：列表画到底边、内容能滚到导航条后面
                // 才沉浸，滚到底时最后一行又不会被导航条压住；外层 Column 底部不再留空。
                contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
            ) {
                item(key = "platformTitle") {
                    SmallTitle(text = "选择平台（不选则看大总榜）", insideMargin = SheetSectionTitleMargin)
                }
                itemsIndexed(
                    items = PlatformRows,
                    key = { _, rowPlatforms -> rowPlatforms.first().id },
                ) { _, rowPlatforms ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            // 平台网格行距 8dp；最后一行也留 8dp，与下面区服标题自带的 8dp
                            // 上内边距一起构成 16dp 的分节间距。
                            .padding(bottom = SheetCardGap),
                        horizontalArrangement = Arrangement.spacedBy(SheetCardGap),
                    ) {
                        rowPlatforms.forEach { candidate ->
                            HonorChoiceCard(
                                text = candidate.title,
                                selected = candidate == platform,
                                onClick = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                    // 再点一次已选平台取消选择，列表回到大总榜。
                                    onPlatformChange(if (candidate == platform) null else candidate)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        // 平台共五个（奇数）：最后一行右侧补空位，保持左对齐的半宽卡。
                        if (rowPlatforms.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                // 区服分节只在选了平台后出现：切换平台时旧平台的标题与区服行 key 消失、
                // 新平台的新 key 进入，由 honorServerFade 各自淡出 / 淡入。
                if (sectionPlatform != null) {
                    item(key = "serverTitle-${sectionPlatform.id}") {
                        SmallTitle(
                            text = "选择区服（不选则看平台总榜）",
                            modifier = honorServerFade(),
                            insideMargin = SheetSectionTitleMargin,
                        )
                    }
                    if (serverRows.isEmpty()) {
                        item(key = "serverPending-${sectionPlatform.id}") {
                            Text(
                                text = honorRankServerRangeText(sectionPlatform, maxServer4399),
                                modifier = honorServerFade()
                                    .padding(horizontal = 16.dp),
                                fontSize = MiuixTheme.textStyles.body2.fontSize,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = serverRows,
                            key = { _, row -> "server-${sectionPlatform.id}-${row.first().server}" },
                        ) { index, row ->
                            Row(
                                modifier = honorServerFade(Modifier.fillMaxWidth())
                                    // 行间距 8dp 放在每行自己的底部；最后一行不留，底部留白
                                    // 由外层 Column 的 padding 统一给出。
                                    .padding(bottom = if (index < serverRows.lastIndex) SheetCardGap else 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(SheetCardGap),
                            ) {
                                row.forEach { option ->
                                    HonorChoiceCard(
                                        text = option.label,
                                        selected = option.server == selectedServer,
                                        onClick = {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                            // 再点一次已选中的区服即取消勾选：回到所选平台总榜。
                                            onServerSelect(if (option.server == selectedServer) null else option)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                // 候选项为奇数时最后一行右侧补空位，与平台网格同款。
                                if (row.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 区服分节的行级过渡：切换 / 取消平台时旧平台的 key 消失、新平台的 key 进入，
 * 各自按淡出 / 淡入弹簧播放；只做透明度，不做位移动画（placementSpec = null）。
 */
private fun LazyItemScope.honorServerFade(base: Modifier = Modifier): Modifier = base.animateItem(
    fadeInSpec = ServerFadeInSpec,
    placementSpec = null,
    fadeOutSpec = ServerFadeOutSpec,
)

/**
 * 弹层网格里的一张单选卡：左侧文字（平台名或区服号码），选中时右侧显示对勾。
 *
 * 选中态整卡换成 强调Card 配色，文字用 contentColor；未选中用弹层内容卡底色，
 * 与强卡成功率计算器的选择行是同一套视觉。
 */
@Composable
private fun HonorChoiceCard(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = if (selected) accentCardColors() else CardDefaults.defaultColors(color = sheetCardColor())
    val titleFontSize = MiuixTheme.textStyles.headline1.fontSize
    val titleAutoSize = remember(titleFontSize) {
        TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = titleFontSize, stepSize = 0.5.sp)
    }
    AppCard(
        modifier = modifier.fillMaxWidth(),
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
                text = text,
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
