package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.errataCardColors
import com.careful.hyperfvm.compose.component.card.importantCardColors
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.component.itemQuery.ItemDetailCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivity
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityState
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeConfig
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeTier
import com.careful.hyperfvm.compose.data.rechargeActivity.descriptionText
import com.careful.hyperfvm.compose.data.rechargeActivity.nameSuffix
import com.careful.hyperfvm.compose.data.rechargeActivity.timeRangeText
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 每行固定四张卡：档位里多出来的道具自然换到下一行。 */
private const val Columns = 4

/** 内容栏最大宽度：与更新公告一致，宽屏两侧直接留空，卡片不会跟着拉大。 */
private val ContentMaxWidth = 600.dp

/** 网格的列间距，同时也是内容栏与左右边缘的距离。 */
private val GridSpacing = 12.dp

/**
 * 奖品卡的圆角：比大卡片小一档，密排时不显得笨重。
 *
 * 兑换清单里的道具卡也复用这一套尺寸，同一件道具换页面看不会变样。
 */
internal val RewardCardCornerRadius = 16.dp

/**
 * 卡内留白。左右与顶部 10dp，底部收到 6dp：
 * 数量那行文字自带一行下行余量，底部再给 10dp 图像+数量就会显得整体靠上。
 *
 * 四边都是这一档：左右若收得比顶部紧（例如 6dp），接近正方形的高清图在窄卡里
 * 左右几乎贴边、顶部却仍是 10dp，看上去上边距就比其它三边都大。
 */
internal val RewardCardInsideMargin = PaddingValues(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 6.dp)

/** 奖品卡的高宽比：比正方形高出一行，给图片下方的数量留位置，道具图不会被压小。 */
internal const val RewardCardAspectRatio = 0.85f

/** 档位标题上下的呼吸位：比默认的 8dp 稍大，与网格间距合起来形成版块分隔。 */
private val TierTitleVerticalPadding = 10.dp

/** 配置里没有活动说明时的兜底前缀，后面接结构化出的本期时间。 */
private const val TipsFallbackPrefix = "本期活动时间："

/** 奖品卡配色的说明：红色底是绑定的道具。兑换清单页复用同一句话。 */
internal const val BoundTips = "红色卡片表示道具绑定"

/** 两套活动共用的副标题：手势说明与活动类型无关。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 已有数据时配置取不到的轻提示。 */
internal const val RefreshFailedTips = "刷新失败，当前为上次获取的数据"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
internal const val DefaultErrorTips = "获取假期特惠配置失败，请检查网络后重试。"

/**
 * 「假期特惠」里两套充值活动共用的页面。
 *
 * 周氪数据与单笔特惠只有标题、档位写法与「取哪一套活动」不同，说明卡、四列奖品网格、
 * 道具详情弹层与失败态完全一致，所以收在这一个页面里。
 *
 * 数据从游戏的配置包在线获取（见 [RechargeActivityRepository]），失败时回退本地缓存。
 * 下拉（桌面端为顶栏刷新按钮）在这一页直接刷新：一次下载同时带回周氪、单笔与兑换清单，
 * 三页共用同一份配置，刷新哪一页其它页跟着换新。
 *
 * 每个档位一个横线分节标题，标题下是固定的四列道具卡：长按显示名称（带等级与有效期的括号），
 * 单击弹出道具详情。
 *
 * 宽屏不增加列数，而是把内容栏收窄到 [ContentMaxWidth] 居中，卡片尺寸与手机上一致。
 *
 * @param title 顶栏标题。
 * @param select 从三个版块里取本页要展示的那一套活动；返回 null 表示配置里没有这套活动。
 * @param tierTitle 档位分节标题的写法，例如「2000档」「单笔充值2000点券」。
 * @param missingTips [select] 取不到活动时的提示文案（如单笔那套整个缺失）。
 * @param onBack 顶栏返回。
 */
@Composable
internal fun RechargeActivityPage(
    title: String,
    select: (RechargeConfig) -> RechargeActivity?,
    tierTitle: (RechargeTier) -> String,
    missingTips: String,
    onBack: () -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val scrollBehavior = MiuixScrollBehavior()
    val pullToRefreshState = rememberPullToRefreshState()

    // 内存里已有这份配置就先渲染；进程被回收过才重新联网 / 读缓存。
    var activity by remember { mutableStateOf(RechargeActivityRepository.cached()?.config?.let(select)) }

    // 名称补丁：数据包的道具表由维护者定期打包，新道具常常晚一步进包，
    // 这里用配置包自带的道具表把名字补上（详情仍以数据包为准）。
    var itemNames by remember {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.itemNames.orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(activity == null) }
    var refreshing by remember { mutableStateOf(false) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var forceRefresh by remember { mutableStateOf(false) }

    // 三个版块来自同一次下载：任一页刷新成功后，这里也跟着换成同一份新数据，
    // 不会出现「周氪刚刷新、单笔还是上一次」的情况。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            val picked = ready?.config?.let(select)
            if (picked != null) activity = picked
            ready?.config?.itemNames?.let { itemNames = it }
        }
    }

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    // 数据包缺失时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 同一份回调喂两处：Android 端管触摸下拉，桌面端管顶栏上的刷新按钮。
    val requestRefresh: () -> Unit = {
        if (!refreshing) {
            refreshing = true
            forceRefresh = true
            reloadToken += 1
        }
    }

    // 失败页的「重新加载」不是下拉刷新，但同样要跳过缓存重新抓。
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            forceRefresh = true
            reloadToken += 1
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = activity != null
        if (!hasData) loading = true
        val result = if (forceRefresh) {
            RechargeActivityRepository.refresh(env)
        } else {
            RechargeActivityRepository.load(env)
        }
        when (result) {
            is RechargeActivityState.Ready -> {
                val picked = select(result.config)
                when {
                    picked != null -> {
                        activity = picked
                        error = null
                        // stale = true：这次没拉到新配置（手里还是上次那份），下拉刷新得告知失败。
                        if (forceRefresh && result.stale) toaster.show(RefreshFailedTips)
                    }

                    hasData -> toaster.show(RefreshFailedTips)
                    // 配置里根本没有这套活动（如单笔那套整段缺失）：当失败态处理。
                    else -> error = missingTips
                }
                itemNames = result.config.itemNames
            }

            is RechargeActivityState.Failed -> if (hasData) {
                toaster.show(RefreshFailedTips)
            } else {
                error = result.message
            }
        }
        loading = false
        refreshing = false
        forceRefresh = false
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = title,
        subtitle = PageSubtitle,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        // 顶栏的滚动连接交给 PullToRefresh 统一编排。
        attachScrollBehavior = false,
        onRefresh = requestRefresh,
        refreshing = refreshing,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefresh(
                isRefreshing = refreshing,
                onRefresh = requestRefresh,
                modifier = Modifier.fillMaxSize(),
                pullToRefreshState = pullToRefreshState,
                topAppBarScrollBehavior = scrollBehavior,
                // 指示器避开折叠顶栏：内容顶部内边距正好就是顶栏高度。
                contentPadding = PaddingValues(top = padding.calculateTopPadding()),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                refreshTexts = listOf(
                    "下拉刷新数据",
                    "松开立即刷新",
                    "正在刷新",
                    "刷新完成",
                ),
            ) {
                val current = activity
                when {
                    current != null -> RechargeGrid(
                        activity = current,
                        itemsById = itemsById,
                        itemNames = itemNames,
                        padding = padding,
                        tierTitle = tierTitle,
                        onItemClick = { item ->
                            detailItem = item
                            showDetail = true
                        },
                    )

                    loading -> RechargeLoadingState(padding)
                    else -> RechargeFailedState(
                        padding = padding,
                        message = error.orEmpty().ifEmpty { DefaultErrorTips },
                        onRetry = retry,
                    )
                }
            }

            // 弹层必须放在 Scaffold 的 content 里：miuix 的弹窗宿主由 Scaffold 提供。
            AppBottomSheet(
                show = showDetail,
                title = "道具详情",
                onDismissRequest = { showDetail = false },
                onDismissFinished = { detailItem = null },
            ) {
                val item = detailItem
                // 弹层面板底部不另给内容留白，这里自己补：卡片贴着屏幕底边会被裁掉一截。
                // 礼包类道具的详情卡很高，超出面板时要在弹层里能滚，否则上面的内容就被切掉了。
                val navigationBarBottom =
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp + navigationBarBottom),
                ) {
                    val entry = item?.let { itemsById[it.itemId.lowercase()] }
                    if (entry != null) {
                        ItemDetailCard(entry = entry)
                    } else {
                        // 配置里有、道具表里没有：多半是数据包比活动配置旧。
                        TipsCard(
                            tips = "道具表里没有找到这件道具（${item?.itemId.orEmpty()}），" +
                                "可能是数据包还没有更新。",
                            outerPadding = PaddingValues(0.dp),
                        )
                    }
                }
            }
        }
    }
}

/** 档位网格：说明卡与档位标题各占一整行，道具备注卡每行四张。 */
@Composable
private fun RechargeGrid(
    activity: RechargeActivity,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
    padding: PaddingValues,
    tierTitle: (RechargeTier) -> String,
    onItemClick: (RechargeItem) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 宽屏只收窄内容栏，不增加列数：卡片尺寸与手机上保持一致。
        val sideGutter = if (maxWidth > ContentMaxWidth) (maxWidth - ContentMaxWidth) / 2 else 0.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(Columns),
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠与下拉才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = sideGutter + GridSpacing,
                end = sideGutter + GridSpacing,
                // 顶栏到首张卡只留一小段：下拉刷新指示器展开时自带高度，再垫一层 12dp 会显得空。
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
            verticalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            item(key = "tips", span = { GridItemSpan(maxLineSpan) }) {
                TipsCard(
                    // 说明文案直接用配置里的 acticityDesc（`|` 分段换行），没配才回退到时间。
                    tips = activity.descriptionText ?: (TipsFallbackPrefix + activity.timeRangeText),
                    outerPadding = PaddingValues(0.dp),
                )
            }
            // 奖品卡的配色说明单独一张，与活动时间那张分开：绑定与否是看图的规矩，不随活动变。
            // 配色用勘误提醒那套：这张卡本身就在说「什么样子是绑定」，与绑定卡同色最好认。
            item(key = "tipsBind", span = { GridItemSpan(maxLineSpan) }) {
                TipsCard(
                    tips = BoundTips,
                    outerPadding = PaddingValues(0.dp),
                    colors = errataCardColors(),
                )
            }
            activity.tiers.forEach { tier ->
                item(key = "tier/${tier.posId}", span = { GridItemSpan(maxLineSpan) }) {
                    LineSectionTitle(
                        text = tierTitle(tier),
                        verticalPadding = TierTitleVerticalPadding,
                    )
                }
                itemsIndexed(
                    items = tier.items,
                    key = { index, item -> "item/${tier.posId}/$index/${item.itemId}" },
                ) { _, item ->
                    RechargeRewardCard(
                        item = item,
                        displayName = itemDisplayName(item, itemsById, itemNames),
                        onClick = { onItemClick(item) },
                    )
                }
            }
        }
    }
}

/**
 * 长按提示里的文案：道具名 + 等级 / 有效期的括号；
 * 名称先查数据包道具表，查不到再用配置包补丁，都没有才退回道具 id。
 */
private fun itemDisplayName(
    item: RechargeItem,
    itemsById: Map<String, ItemEntry>,
    itemNames: Map<String, String>,
): String {
    val name = itemsById[item.itemId.lowercase()]?.name
        ?: itemNames[item.itemId.lowercase()]
        ?: item.itemId
    return name + item.nameSuffix.orEmpty()
}

/**
 * 一张奖品卡：上面一张道具图，下面一行居中写数量（×1 也写）。
 *
 * 配色跟绑定与否走：绑定道具（isBind = 1）整卡换成勘误警告那套淡粉底 + 亮红字，
 * 不绑定的用 [importantCardColors]（与 TipsCard 同源），不再另画锁图标。
 *
 * 长按与单击并存：提示卡只负责显示（[AppTooltipBox]），长按由卡片手动触发提示，
 * 单击则打开详情弹层——两者都在同一张卡上，互不抢手势。
 */
@Composable
private fun RechargeRewardCard(
    item: RechargeItem,
    displayName: String,
    onClick: () -> Unit,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    val colors = if (item.bound) errataCardColors() else importantCardColors()
    AppTooltipBox(
        text = displayName,
        state = tooltipState,
    ) {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(RewardCardAspectRatio),
            cornerRadius = RewardCardCornerRadius,
            insideMargin = RewardCardInsideMargin,
            colors = colors,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
            onLongPress = { scope.launch { tooltipState.show() } },
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ItemIcon(
                    id = item.itemId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentDescription = displayName,
                    contentScale = ContentScale.Fit,
                )
                // 数量单独占一行：压在图上会盖住道具图；×1 也照写，每张卡格式统一。
                Text(
                    text = "×${item.num}",
                    modifier = Modifier.fillMaxWidth(),
                    style = MiuixTheme.textStyles.body2,
                    color = colors.contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

// ==================== 加载 / 失败状态 ====================

/** 第一次取配置：居中转圈，不提前画空网格。 */
@Composable
internal fun RechargeLoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding()),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator()
            Text(
                text = "正在获取假期特惠配置",
                modifier = Modifier.padding(top = 12.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
            )
        }
    }
}

/** 一次都没加载成功时的失败态：说明卡 + 「重新加载」。 */
@Composable
internal fun RechargeFailedState(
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
        Text(
            text = "也可以下拉刷新或点右上角的刷新按钮重试",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            textAlign = TextAlign.Center,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}
