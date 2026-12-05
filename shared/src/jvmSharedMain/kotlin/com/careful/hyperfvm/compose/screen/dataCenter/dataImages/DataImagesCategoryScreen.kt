package com.careful.hyperfvm.compose.screen.dataCenter.dataImages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewer
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerActionsSheet
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerItem
import com.careful.hyperfvm.compose.component.imageviewer.DataImageViewerState
import com.careful.hyperfvm.compose.data.image.DataImageStore
import com.careful.hyperfvm.compose.data.image.DataImageThumbnails
import com.careful.hyperfvm.compose.data.image.dataImageCollection
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.isTabletLayout
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import java.io.File

/** 瀑布流列间距，同时也是卡片之间与页面左右两侧的间距。 */
private val GridSpacing = 12.dp

/** 没读到真实宽高比时用的占位比例（宽/高），比多数数据图偏方一点。 */
private const val FallbackAspectRatio = 0.5f

/**
 * 数据图的三级分类页：一个分类（或米鼠的图里一个分组）的瀑布流。
 *
 * 入口是内容直达「数据图合集」大卡下的气泡，下载 / 删除 / 更新检查都留在大卡上，
 * 本页只负责浏览：顶栏标题是入口名，若有分类说明先放一张 [TipsCard]，
 * 下面按原顺序铺图；点开图片在看器覆盖层里浏览，长按拉起保存 / 分享面板。
 * Windows 端不打开应用内查看器：点图片直接交给系统默认看图程序。
 *
 * 查看器做成页面内的覆盖层而不是独立页面，是为了让转场（从卡片矩形缩放到全屏）
 * 和返回处理都待在同一棵组合树里。
 */
@Composable
fun DataImageCategoryScreen(
    categoryId: String,
    group: String?,
    onBack: () -> Unit,
) {
    val collection = remember(categoryId, group) { dataImageCollection(categoryId, group) }
    // 查看器与页面内容做兄弟节点，才能盖住顶栏与页面弹层。
    var viewer by remember { mutableStateOf<DataImageViewerState?>(null) }
    Box(modifier = Modifier.fillMaxSize()) {
        DataImageCategoryPage(
            categoryId = categoryId,
            group = group,
            onBack = onBack,
            onOpenViewer = { viewer = it },
        )
        val state = viewer
        if (state != null) {
            DataImageViewer(state = state, onDismiss = { viewer = null })
        }
    }
}

/**
 * 页面本体：可选的一张 tips 卡 + 分类内全部图片的瀑布流。
 *
 * 列数：手机固定双列；PAD 横屏四列、竖屏双列。
 */
@Composable
private fun DataImageCategoryPage(
    categoryId: String,
    group: String?,
    onBack: () -> Unit,
    onOpenViewer: (DataImageViewerState) -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val dark = isInDarkTheme()
    val revision by DataImageStore.revision.collectAsState()
    val collection = remember(categoryId, group) { dataImageCollection(categoryId, group) }
    val images = collection?.images.orEmpty()

    val windowSize = LocalWindowInfo.current.containerSize
    val isTablet = isTabletLayout()
    val columns = if (isTablet && windowSize.width > windowSize.height) 4 else 2

    // 深浅色切换与下载/删除都会改文件集合，这两件事任一变化都要重新扫一遍目录。
    val localFiles by produceState(
        initialValue = emptyMap<String, File?>(),
        dark,
        revision,
    ) {
        value = withContext(Dispatchers.IO) {
            images.associate { it.name to DataImageStore.resolveFile(env, it.name, dark) }
        }
    }

    // 缩略图缓存按文件路径与修改时间做 key，图片被覆盖后旧条目会残留，整批清掉最省心。
    LaunchedEffect(revision) { DataImageThumbnails.clear() }

    // 瀑布流要按真实宽高比算预览高度；只读文件头，几十张图批量跑也很快。
    // 每算好十几张就发布一次：下载完成后这里会重算，如果攒到最后一次性提交，
    // 那段时间里刚下载的图查不到比例，查看器转场只能退化成淡入。
    val ratios by produceState(
        initialValue = emptyMap<String, Float>(),
        localFiles,
        revision,
    ) {
        withContext(Dispatchers.IO) {
            val accumulator = mutableMapOf<String, Float>()
            var pending = 0
            localFiles.forEach { (name, file) ->
                if (file != null) {
                    val ratio = DataImageThumbnails.ratioOf(file) ?: return@forEach
                    accumulator[name] = ratio
                    if (++pending >= 8) {
                        pending = 0
                        withContext(Dispatchers.Main.immediate) { value = accumulator.toMap() }
                    }
                }
            }
            withContext(Dispatchers.Main.immediate) { value = accumulator.toMap() }
        }
    }

    // 查看器只能翻「已下载」的图，所以这里先按瀑布流顺序过滤出一份独立的列表。
    // 点击卡片时再换算成它在其中的下标（未下载的卡片根本不会调起查看器）。
    val viewerEntries = remember(localFiles) {
        buildList {
            images.forEach { entry ->
                localFiles[entry.name]?.let { file ->
                    add(
                        entry.name to DataImageViewerItem(
                            file = file,
                            title = entry.title,
                            name = entry.name,
                        ),
                    )
                }
            }
        }
    }
    val viewerIndexByName = remember(viewerEntries) {
        viewerEntries.withIndex().associate { (index, entry) -> entry.first to index }
    }
    val viewerItems = remember(viewerEntries) { viewerEntries.map { it.second } }

    // 卡片预览区的窗口矩形，按文件名收集。用普通 Map 而不是状态：只有打开查看器的那一刻
    // 读一次并快照，滚动过程中的写入不应该触发任何重组。
    val previewBoundsByName = remember { mutableMapOf<String, Rect>() }
    // 卡片正在显示的缩略图，同样按文件名收集。查看器用它当转场首帧内容。
    val previewBitmapByName = remember { mutableMapOf<String, ImageBitmap>() }

    // 长按预览卡弹出的保存 / 分享面板：只对这张图做事，不进查看器。
    var actionsItem by remember { mutableStateOf<DataImageViewerItem?>(null) }

    val scrollBehavior = MiuixScrollBehavior()

    ScreenScaffold(
        title = collection?.title ?: "数据图合集",
        subtitle = collection?.category?.author.orEmpty(),
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
    ) { padding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(columns),
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = GridSpacing,
                end = GridSpacing,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
            verticalItemSpacing = GridSpacing,
            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        ) {
            val tips = collection?.category?.tips
            if (!tips.isNullOrEmpty()) {
                item(key = "tips", span = StaggeredGridItemSpan.FullLine) {
                    // 瀑布流自身已有 12dp 内容边距，这里把 TipsCard 的外边距清零，避免双重缩进。
                    TipsCard(tips = tips, outerPadding = PaddingValues(0.dp))
                }
            }
            items(items = images, key = { it.name }) { entry ->
                val name = entry.name
                val file = localFiles[name]
                DataImageCard(
                    entry = entry,
                    file = file,
                    ratio = ratios[name] ?: FallbackAspectRatio,
                    fileRevision = revision,
                    onPreviewBounds = { cardName, bounds ->
                        if (bounds == null) {
                            previewBoundsByName.remove(cardName)
                        } else {
                            previewBoundsByName[cardName] = bounds
                        }
                    },
                    onPreviewBitmap = { cardName, bitmap ->
                        if (bitmap == null) {
                            previewBitmapByName.remove(cardName)
                        } else {
                            previewBitmapByName[cardName] = bitmap
                        }
                    },
                    onClick = { bounds ->
                        // 查看器只能翻「已下载」的图，下标要换算到过滤后的列表里。
                        val index = viewerIndexByName[name]
                        if (file == null || index == null) {
                            toaster.show("请先下载图片资源")
                        } else if (!env.openImageExternally(file, entry.title)) {
                            // Android 端或 Windows 缺文件关联时才会走到这里：回退到应用内查看器。
                            // 系统看图程序那边用卡片标题当文件名，不暴露原始文件名。
                            // 快照所有可见卡片的位置：翻页后退出时要飞回当前那张的位置。
                            val boundsByIndex = buildMap {
                                previewBoundsByName.forEach { (cardName, rect) ->
                                    viewerIndexByName[cardName]?.let { put(it, rect) }
                                }
                                if (bounds != null) put(index, bounds)
                            }
                            // 比例表缺这一张时（刚下载完、还没算到）补上卡片当前
                            // 使用的比例，转场至少能跑，不会直接退化成淡入。
                            val viewerRatios = if (ratios.containsKey(name)) {
                                ratios
                            } else {
                                ratios + (name to FallbackAspectRatio)
                            }
                            onOpenViewer(
                                DataImageViewerState(
                                    items = viewerItems,
                                    startIndex = index,
                                    boundsByIndex = boundsByIndex,
                                    ratios = viewerRatios,
                                    preview = previewBitmapByName[name],
                                    // 卡片稳定显示时已预热好的整图低清图：命中则转。
                                    // 全程都是完整画面（包括卡片外裁掉的部分）。
                                    fullPreview = DataImageThumbnails.peekViewerPreview(file),
                                ),
                            )
                        }
                    },
                    onLongClick = {
                        // 保存 / 分享面板直接用查看器那份条目：标题、文件名与查看器完全一致。
                        // 长按振动由 AppCard 统一给出，这里不再重复调用。
                        val index = viewerIndexByName[name]
                        if (index == null) {
                            toaster.show("请先下载图片资源")
                        } else {
                            actionsItem = viewerItems[index]
                        }
                    },
                )
            }
        }

        // 长按预览卡只弹保存 / 分享面板，不进查看器：与公告正文里的配图共用同一个弹层。
        DataImageViewerActionsSheet(
            item = actionsItem,
            show = actionsItem != null,
            onDismiss = { actionsItem = null },
        )
    }
}
