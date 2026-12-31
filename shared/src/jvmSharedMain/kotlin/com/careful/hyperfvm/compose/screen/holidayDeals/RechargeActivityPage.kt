package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.card.warningCardColors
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
// 生成资源的访问器（Res.drawable.xxx）是包级扩展属性，必须通配导入才全部可见。
import com.careful.hyperfvm.compose.shared.*
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalRowWidth
import com.careful.hyperfvm.compose.ui.sheetCardColor
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 手机竖屏每行固定四张卡：档位里多出来的道具自然换到下一行。 */
private const val PortraitColumns = 4

/**
 * 宽屏下奖品卡按原始尺寸展示时的宽度。
 *
 * 道具图原图是 44×44：左右各 10dp 内边距下，图宽要到 64dp 才不放大；卡高 = 宽 /
 * [RewardCardAspectRatio]，扣掉上下留白 16dp 与数量行（body2，约 16dp）后仍需 44dp，
 * 所以卡宽取 65dp——图按原始大小刚好放下，数量行也留着。
 */
internal val RewardCardNaturalWidth = 65.dp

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

/**
 * 道具图左上角星级角标的边长。
 *
 * 角标原图 17~18px，游戏里约占道具图四分之一宽；卡宽 65dp 时图约 44dp，
 * 取 16dp 与游戏内的比例接近，两位数的星级也认得出。
 *
 * 这是「图宽 = [StarBadgeReferenceWidth]」时的尺寸；实际绘制按图片绘制宽度等比缩放。
 */
private val StarBadgeSize = 16.dp

/**
 * 星级角标随道具图等比缩放的基准图宽。
 *
 * 道具图原图 44×44，[StarBadgeSize] 就是按 44dp 的图宽校准的。竖屏四列时卡片
 * 可能比自然尺寸宽、图被放大，角标要按同一比例跟着放大，否则在放大的图上会显小。
 */
private val StarBadgeReferenceWidth = 44.dp

/**
 * 13 张星级角标，顺序与 `TDTotalPayUI.swf` 里 DefCard 的 defStar 剪辑一致：第 n 张就是 n 级。
 *
 * 游戏里就是在道具图的左上角叠这张图；配置里出现超过 13 级的道具时不叠角标。
 * 累计充值、周氪、兑换清单、日氪等铺道具卡的页面共用这一份。
 */
private val StarBadges: List<DrawableResource> = listOf(
    Res.drawable.star_level_01,
    Res.drawable.star_level_02,
    Res.drawable.star_level_03,
    Res.drawable.star_level_04,
    Res.drawable.star_level_05,
    Res.drawable.star_level_06,
    Res.drawable.star_level_07,
    Res.drawable.star_level_08,
    Res.drawable.star_level_09,
    Res.drawable.star_level_10,
    Res.drawable.star_level_11,
    Res.drawable.star_level_12,
    Res.drawable.star_level_13,
)

/** 取某件道具的星级角标：等级从 1 起，0 表示没有等级概念（[List.getOrNull] 会直接返回 null）。 */
private fun starBadge(level: Int): DrawableResource? = StarBadges.getOrNull(level - 1)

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
 * 周氪数据与单笔特惠只有标题、档位写法与「取哪一套活动」不同，说明卡、奖品网格、
 * 道具详情弹层与失败态完全一致，所以收在这一个页面里。
 *
 * 数据从游戏的配置包在线获取（见 [RechargeActivityRepository]），失败时回退本地缓存。
 * 刷新不在这三页：配置换新由主界面刷新带动，三页共用那份配置，
 * 从这里进入时内存里已有数据就直接渲染；进程被回收过才读到磁盘 / 联网兜底。
 *
 * 每个档位一个横线分节标题，标题下是道具卡：长按显示名称（带等级与有效期的括号），
 * 单击弹出道具详情。
 *
 * 列数：手机竖屏固定四列；手机横屏、平板与桌面窗口按道具图的原始尺寸（44×44）
 * 排卡——每档道具作为一个居中的换行块，档位标题的横线也收在块内、不横跨整行，
 * 整块居中后两侧留白对称，而不是贴着左边排、右边空出一大片。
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

    // 内存里已有这份配置就先渲染；进程被回收过才重新联网 / 读缓存。
    var activity by remember { mutableStateOf(RechargeActivityRepository.cached()?.config?.let(select)) }

    // 名称补丁：活动配置与道具表都来自同一份配置包，活动里刚出的新道具也能拿到名字；
    // 道具图仍以数据包与图床为准。
    var itemNames by remember {
        mutableStateOf(RechargeActivityRepository.cached()?.config?.itemNames.orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(activity == null) }
    var reloadToken by remember { mutableIntStateOf(0) }
    // 失败页的「重新加载」要绕过磁盘缓存重新探测；首次进入则走 load 的缓存优先路径。
    var retryRequested by remember { mutableStateOf(false) }

    // 三个版块来自同一次下载：任一页刷新成功后，这里也跟着换成同一份新数据，
    // 不会出现「周氪刚刷新、单笔还是上一次」的情况。
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collect { ready ->
            val picked = ready?.config?.let(select)
            if (picked != null) activity = picked
            ready?.config?.itemNames?.let { itemNames = it }
        }
    }

    // 停留在页面上跨过切换点时，仓库按新时间重挑期次，这里跟着换成新一期。
    RechargePeriodSwitchEffect()

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    // 数据包缺失时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching { ItemQueryRepository.index(env) }.getOrDefault(emptyMap())
    }

    // 失败页的「重新加载」：跳过磁盘缓存的保鲜期，重新核对一次服务器版本。
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            retryRequested = true
            reloadToken += 1
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = activity != null
        if (!hasData) loading = true
        // 进入时内存里已有全量结果的话，load 只按当前时间重挑期次、不会联网；
        // 只有进程被回收、内存为空时才走磁盘缓存 / 联网兜底。
        val result = if (retryRequested) {
            RechargeActivityRepository.reload(env)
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
        retryRequested = false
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
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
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
                        ItemDetailCard(entry = entry, itemsById = itemsById)
                    } else {
                        // 配置里有、道具表里没有：多半是游戏配置比活动配置旧。
                        TipsCard(
                            tips = "道具表里没有找到这件道具（${item?.itemId.orEmpty()}），" +
                                "可能是游戏配置还没有更新。",
                            outerPadding = PaddingValues(0.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * 档位网格：说明卡占一整行，每档一个分节标题加一组道具卡。
 *
 * 道具卡的排法分两种：手机竖屏固定四列，卡片由网格均分宽度（保持原体验）；
 * 手机横屏与宽屏改为每档一个居中的换行块（[FlowRow]），卡片按原始尺寸
 * [RewardCardNaturalWidth] 定宽——档位里的道具本来就不多，整块居中后
 * 两侧留白对称；道具超过一行时自动换行，每行仍然居中。
 *
 * 宽屏下档位标题也收进同一块宽（[naturalRowWidth]）：两侧横线延伸到道具卡
 * 就停，不横跨整行。
 */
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
        // 宽屏不拉满整行：每档道具不多，按原始尺寸排成居中一块。
        val wide = isWideGridLayout()
        // 居中块的可用宽度：标题与道具共用一个上限，超出一行时卡片自动换行。
        val usableWidth = (maxWidth - GridSpacing * 2).coerceAtLeast(RewardCardNaturalWidth)
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 1 else PortraitColumns),
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = GridSpacing,
                end = GridSpacing,
                // 顶栏到首张卡只留一小段：说明卡自带一圈内边距，再垫一层会显得空。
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
                    colors = warningCardColors(),
                )
            }
            activity.tiers.forEach { tier ->
                if (wide) {
                    // 标题与道具共用同一块宽：横线延伸到道具卡就停，整块在页内居中。
                    val blockWidth = naturalRowWidth(
                        count = tier.items.size,
                        cardWidth = RewardCardNaturalWidth,
                        spacing = GridSpacing,
                        availableWidth = usableWidth,
                    )
                    item(key = "tier/${tier.posId}", span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            LineSectionTitle(
                                text = tierTitle(tier),
                                modifier = Modifier.width(blockWidth),
                                verticalPadding = TierTitleVerticalPadding,
                            )
                        }
                    }
                    item(key = "items/${tier.posId}", span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // FlowRow 不固定宽度、由父列居中：卡片宽度 dp→px 取整后会比
                            // 「自然宽度」多出零点几像素，按自然宽度卡死会把最后一张挤到
                            // 下一行（PAD 上 4 张卡也会两行）。不设宽时换行判断基于整行
                            // 可用宽度，取整误差不再影响行数。
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(
                                    space = GridSpacing,
                                    alignment = Alignment.CenterHorizontally,
                                ),
                                verticalArrangement = Arrangement.spacedBy(GridSpacing),
                            ) {
                                tier.items.forEach { item ->
                                    RechargeRewardCard(
                                        item = item,
                                        displayName = itemDisplayName(item, itemsById, itemNames),
                                        starLevel = item.level,
                                        onClick = { onItemClick(item) },
                                        modifier = Modifier.width(RewardCardNaturalWidth),
                                    )
                                }
                            }
                        }
                    }
                } else {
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
                            starLevel = item.level,
                            onClick = { onItemClick(item) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 长按提示里的文案：道具名 + 等级 / 有效期的括号；
 * 名称先查道具表（card_desc.xml），查不到再用配置包补丁，都没有才退回道具 id。
 *
 * 累计充值页没有配置包的名称补丁，[itemNames] 传空表即可，只查道具表。
 */
internal fun itemDisplayName(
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
 * 带星级角标的道具图：图按 Fit 铺满分配到的区域，等级角标叠在图片绘制矩形的左上角。
 *
 * 游戏里带等级的道具（宝石、套装、卡牌等）都在图标左上角叠「星 + 等级」；
 * 累计充值、周氪、兑换清单、日氪等所有铺道具卡的地方共用这一份，角标观感一致。
 *
 * 角标对的是**图片绘制后的矩形**的左上角：道具图大多不是正方形，按 Fit 缩放后
 * 两侧或上下会留白，贴着盒子角摆会悬在留白里。图片异步加载，拿到像素尺寸前
 * 先不叠角标，不会先在盒子角上闪一下再跳过去；[starLevel] 为 0 或超过 13 级时不叠。
 */
@Composable
internal fun StarBadgedItemIcon(
    itemId: String,
    starLevel: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    // 道具图的像素尺寸：角标按图片实际绘制的矩形定位要用到。
    var iconSize by remember(itemId) { mutableStateOf<IntSize?>(null) }
    val badge = starBadge(starLevel)
    BoxWithConstraints(modifier = modifier) {
        ItemIcon(
            id = itemId,
            modifier = Modifier.fillMaxSize(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            // 没有角标的道具不挂回调，不白跑一遍状态更新。
            onIntrinsicSize = if (badge != null) {
                { size -> iconSize = size }
            } else {
                null
            },
        )
        val size = iconSize
        if (badge != null && size != null && size.width > 0 && size.height > 0) {
            // Fit：容器更宽就按高度贴满、左右留白，反之按宽度贴满、上下留白。
            val imageAspect = size.width.toFloat() / size.height
            val drawnWidth: Dp
            val drawnHeight: Dp
            if (maxWidth / maxHeight >= imageAspect) {
                drawnHeight = maxHeight
                drawnWidth = maxHeight * imageAspect
            } else {
                drawnWidth = maxWidth
                drawnHeight = maxWidth / imageAspect
            }
            val left = (maxWidth - drawnWidth) / 2
            val top = (maxHeight - drawnHeight) / 2
            // 角标跟图片等比缩放：卡片比自然尺寸宽时图被放大，固定 16dp 的角标会显小。
            val badgeSize = drawnWidth * (StarBadgeSize / StarBadgeReferenceWidth)
            Image(
                painter = painterResource(badge),
                contentDescription = "${starLevel}级",
                modifier = Modifier
                    // 角标自己的左上角对准图片绘制矩形的左上角。
                    .offset(x = left, y = top)
                    .size(badgeSize),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/**
 * 一张奖品卡：上面一张道具图，下面一行居中写数量（×1 也写）。
 *
 * 配色默认跟绑定与否走：绑定道具（isBind = 1）整卡换成勘误警告那套淡粉底 + 亮红字，
 * 不绑定的用 [accentCardColors]（与 TipsCard 同源），不另画锁图标；
 * [emphasized] 为 false 时改用常规 [CardDefaults.defaultColors]，与普通内容卡片一致。
 *
 * [sheetBackground] 为 true 时改用弹层卡底色（[sheetCardColor]），优先于 [emphasized]：
 * 弹层面板不是页面背景，常规 Card 底色在面板上会和背景糊成一片；
 * 美食悬赏弹层的声望奖励就传 true。
 *
 * 长按与单击并存：提示卡只负责显示（[AppTooltipBox]），长按由卡片手动触发提示，
 * 单击则打开详情弹层——两者都在同一张卡上，互不抢手势。
 *
 * [modifier] 用于宽屏居中块里按原始尺寸定宽（`width(RewardCardNaturalWidth)`）；
 * 竖屏网格单元里不传，卡片铺满单元宽度。
 *
 * [starLevel] 是道具的等级：大于 0 时在图标左上角叠「星 + 等级」角标，
 * 为 0 或超过 13 级时不叠（见 [StarBadgedItemIcon]）。
 */
@Composable
internal fun RechargeRewardCard(
    item: RechargeItem,
    displayName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    starLevel: Int = 0,
    emphasized: Boolean = true,
    sheetBackground: Boolean = false,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    val colors = when {
        // 弹层里的卡跟其它弹层内容卡同底色，跟面板拉开层次。
        sheetBackground -> CardDefaults.defaultColors(color = sheetCardColor())
        !emphasized -> CardDefaults.defaultColors()
        item.bound -> warningCardColors()
        else -> accentCardColors()
    }
    AppTooltipBox(
        text = displayName,
        state = tooltipState,
    ) {
        AppCard(
            modifier = modifier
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
                StarBadgedItemIcon(
                    itemId = item.itemId,
                    starLevel = starLevel,
                    contentDescription = displayName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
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
            text = "也可以返回上一级，稍后重新进入",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            textAlign = TextAlign.Center,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}
