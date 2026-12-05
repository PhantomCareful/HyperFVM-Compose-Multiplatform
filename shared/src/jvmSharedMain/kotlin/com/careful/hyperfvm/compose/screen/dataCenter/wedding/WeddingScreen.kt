package com.careful.hyperfvm.compose.screen.dataCenter.wedding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.wedding.WeddingDress
import com.careful.hyperfvm.compose.data.wedding.WeddingRepository
import com.careful.hyperfvm.compose.data.wedding.WeddingState
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.naturalGridLayout
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 网格列间距，同时也是卡片之间与页面左右两侧的间距。 */
private val GridSpacing = 12.dp

/** 婚礼卡片内的图片留白：与套装合集预览卡的 6dp 一致。 */
private val CardImageInset = 6.dp

/** 卡内两张预览图之间的间距。 */
private val CardImageGap = 4.dp

/** 手机竖屏的固定列数：两张 142×184 的预览图并排，竖屏正好放两列。 */
private const val PortraitColumns = 2

/** 预览图的宽高比（142×184），卡片按它给图片留位。 */
private const val DressAspect = 142f / 184f

/** 宽屏下一张卡按原始尺寸展示的宽度：两张 142dp 预览图 + 中间 4dp + 两侧各 6dp 留白。 */
private val WeddingCardNaturalWidth = 300.dp

/** 预览卡圆角，与套装合集一致。 */
private val WeddingCardCornerRadius = 16.dp

/** 小节标题的上下留白：网格自身还有 [GridSpacing] 的间距，这里只补一小段。 */
private val TitleVerticalPadding = 4.dp

/** 弹层里两件套装预览图之间的间距。 */
private val PreviewImageGap = 12.dp

/** 弹层预览图的自然宽度（对应图片像素宽度）：宽屏也只按原尺寸排，不放大。 */
private val PreviewImageNaturalWidth = 142.dp

/**
 * 婚礼页：从内容直达「游戏小百科」的「婚礼」气泡进入。
 *
 * 按 `wedding.xml` 的四档婚礼规格分节（简易 / 典雅 / 尊贵 / 豪华），小节标题带
 * 举办该规格婚礼的花费（「豪华婚礼（88888点券）」）；每节列出这一档能选的套装
 * （dressType 不超过 canChooseMaxDress）。一张卡片放男女两件，只放图、长按浮出套装名，
 * 与套装合集的预览卡同一套手感。
 *
 * 点卡片弹出详情：标题是两件道具各自的名字（相同写一个，不同用「·」分开），
 * 内容从上到下依次是两件套装的预览图、「体力+XX」与套装描述（两件描述不同则
 * 分两行，男在上）；文字全部居中。名字、体力与描述都从道具表（card_desc.xml）查，
 * 查不到时回退到套装名。
 *
 * 数据只读官方配置包，进页自动加载一次；失败给错误与重试入口。
 */
@Composable
fun WeddingScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val scrollBehavior = MiuixScrollBehavior()
    val scope = rememberCoroutineScope()

    // 内存里有上次的结果就先铺出来，再在后台按来源标记核对一次。
    var state by remember { mutableStateOf(WeddingRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    // 道具表：卡面不需要，详情弹层的名字 / 体力 / 描述从它取；失败时弹层回退到套装名。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }

    suspend fun loadConfig() {
        loading = true
        state = WeddingRepository.load(env)
        loading = false
    }

    LaunchedEffect(Unit) {
        if (state == null) loadConfig() else state = WeddingRepository.load(env)
    }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层的两段状态分开存：收起动画期间条目仍需有值，内容会先被清空。
    var detailDress by remember { mutableStateOf<WeddingDress?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = "婚礼",
        subtitle = (state as? WeddingState.Ready)?.let { "共 ${it.config.dresses.size} 套" } ?: "",
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        overlay = {
            WeddingDetailSheet(
                dress = detailDress,
                show = showDetail,
                itemsById = itemsById,
                onDismissRequest = { showDetail = false },
            )
        },
    ) { padding ->
        val current = state
        when {
            loading -> WeddingLoadingView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )

            current is WeddingState.Failed -> WeddingErrorView(
                message = current.message,
                onRetry = { scope.launch { loadConfig() } },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )

            current is WeddingState.Ready -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val config = current.config
                // 宽屏按两张预览图的原始尺寸现算每行放几张；手机竖屏固定两列。
                val layout = if (isWideGridLayout()) {
                    naturalGridLayout(
                        availableWidth = maxWidth,
                        cardWidth = WeddingCardNaturalWidth,
                        spacing = GridSpacing,
                        minGutter = GridSpacing,
                    )
                } else {
                    null
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(layout?.columns ?: PortraitColumns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = layout?.sideGutter ?: GridSpacing,
                        end = layout?.sideGutter ?: GridSpacing,
                        top = padding.calculateTopPadding() + GridSpacing,
                        bottom = padding.calculateBottomPadding() + 32.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(GridSpacing),
                    horizontalArrangement = Arrangement.spacedBy(GridSpacing),
                ) {
                    config.levels.forEach { level ->
                        // 小节标题横跨整行：格式「XX婚礼（needMoney点券）」，左右带横线。
                        item(key = "level/${level.level}", span = { GridItemSpan(maxLineSpan) }) {
                            LineSectionTitle(
                                text = "${level.name}（${level.needMoney}点券）",
                                verticalPadding = TitleVerticalPadding,
                            )
                        }
                        // 同一套套装会出现在多档里，key 带上规格号才全局唯一。
                        items(
                            items = config.dressesOf(level),
                            key = { dress -> "${level.level}/${dress.type}" },
                        ) { dress ->
                            WeddingDressCard(
                                dress = dress,
                                onClick = {
                                    detailDress = dress
                                    showDetail = true
                                },
                            )
                        }
                    }
                }
            }

            else -> WeddingLoadingView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
        }
    }
}

/**
 * 一张婚礼套装卡：男女两件预览图并排，卡内只有图。
 *
 * 与套装合集的预览卡同一套手感：单击开详情，长按浮出套装名（[AppTooltipBox]）。
 * 图片来自本地缓存（数据包装好后已按需下载），罕见缺图时保持空白占位，下次进页会补。
 */
@Composable
private fun WeddingDressCard(
    dress: WeddingDress,
    onClick: () -> Unit,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    AppTooltipBox(
        text = dress.name,
        state = tooltipState,
    ) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = WeddingCardCornerRadius,
            // 图片要贴到卡片边缘，内边距由内容自己加。
            insideMargin = PaddingValues(CardImageInset),
            colors = CardDefaults.defaultColors(),
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = onClick,
            onLongPress = { scope.launch { tooltipState.show() } },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(CardImageGap)) {
                DressImage(
                    itemId = dress.maleItemId,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(DressAspect),
                )
                DressImage(
                    itemId = dress.femaleItemId,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(DressAspect),
                )
            }
        }
    }
}

/** 一张套装预览图：先同步取缓存，没下载过的按需拉一次；失败保持空白占位。 */
@Composable
private fun DressImage(
    itemId: String,
    modifier: Modifier = Modifier,
) {
    val env = LocalAppEnv.current
    val imageFile = remember(itemId) { CatalogRepository.imageFile(env, itemId) }
    var bitmap by remember(imageFile) {
        mutableStateOf<ImageBitmap?>(CatalogImages.peek(imageFile))
    }
    LaunchedEffect(imageFile) {
        // 本地没有就先按需下载一次；下载失败不阻断卡片，下次进页再补。
        if (!imageFile.exists()) CatalogRepository.ensureImage(env, itemId)
        bitmap = CatalogImages.load(imageFile)
    }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/**
 * 婚礼套装详情弹层。
 *
 * 标题是两件道具各自的名字：相同写一个，不同用「·」分开；道具表里查不到时回退到套装名。
 * 内容从上到下：两件套装的预览图、「体力+XX」（title 样式）、套装描述（summary 样式）；
 * 文字居中，两件描述不同则分两行全部展示（男在上、女在下），相同只写一行。
 */
@Composable
private fun WeddingDetailSheet(
    dress: WeddingDress?,
    show: Boolean,
    itemsById: Map<String, ItemEntry>,
    onDismissRequest: () -> Unit,
) {
    if (dress == null) return
    val male = itemsById[dress.maleItemId]
    val female = itemsById[dress.femaleItemId]
    AppBottomSheet(
        show = show,
        title = weddingDressTitle(dress = dress, male = male, female = female),
        onDismissRequest = onDismissRequest,
    ) {
        WeddingDetailContent(dress = dress, male = male, female = female)
    }
}

/** 弹层标题：两件道具名相同写一个，不同用「·」分开；缺失时回退到套装名。 */
private fun weddingDressTitle(
    dress: WeddingDress,
    male: ItemEntry?,
    female: ItemEntry?,
): String {
    val maleName = male?.name
    val femaleName = female?.name
    return when {
        maleName != null && femaleName != null && maleName != femaleName -> "$maleName·$femaleName"
        maleName != null -> maleName
        femaleName != null -> femaleName
        else -> dress.name
    }
}

/** 弹层内容：顶部两件套装的预览图，下面是居中的体力与描述；描述不同则男上女下各占一行。 */
@Composable
private fun WeddingDetailContent(
    dress: WeddingDress,
    male: ItemEntry?,
    female: ItemEntry?,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 两件套装的体力实测一致，取先拿到的那个；描述可能不同，相同只留一行。
    val hp = male?.hp ?: female?.hp
    val descriptions = listOfNotNull(
        male?.description?.takeIf { it.isNotBlank() },
        female?.description?.takeIf { it.isNotBlank() },
    ).distinct()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp + navigationBarBottom),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WeddingPreviewImages(dress)
        if (hp != null) {
            Text(
                text = "体力+$hp",
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
                textAlign = TextAlign.Center,
            )
        }
        if (descriptions.isEmpty()) {
            if (hp == null) {
                Text(
                    text = "暂无描述",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            descriptions.forEach { line ->
                Text(
                    text = line,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * 弹层顶部的两件套装预览图：男左女右、整体居中。
 *
 * 每张最多按原始宽度 [PreviewImageNaturalWidth] 展示（宽屏不放大），窄屏时两张
 * 平分弹层可用宽度。图片与列表卡共用同一份解码缓存，刚看过的套装打开弹层即同步出图。
 */
@Composable
private fun WeddingPreviewImages(dress: WeddingDress) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val imageWidth = ((maxWidth - PreviewImageGap) / 2)
            .coerceAtMost(PreviewImageNaturalWidth)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PreviewImageGap, Alignment.CenterHorizontally),
        ) {
            DressImage(
                itemId = dress.maleItemId,
                modifier = Modifier
                    .width(imageWidth)
                    .aspectRatio(DressAspect),
            )
            DressImage(
                itemId = dress.femaleItemId,
                modifier = Modifier
                    .width(imageWidth)
                    .aspectRatio(DressAspect),
            )
        }
    }
}

/** 加载中：环形进度 + 一句说明，与合集页的首次加载同一造型。 */
@Composable
private fun WeddingLoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            progress = null,
            modifier = Modifier
                .width(40.dp)
                .height(40.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "正在读取婚礼配置，请稍候",
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            textAlign = TextAlign.Center,
        )
    }
}

/** 加载失败：错误说明 + 重新加载入口。 */
@Composable
private fun WeddingErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = MiuixTheme.textStyles.body1.fontSize,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            text = "重新加载",
            onClick = onRetry,
            colors = ButtonDefaults.textButtonColorsPrimary(),
        )
    }
}
