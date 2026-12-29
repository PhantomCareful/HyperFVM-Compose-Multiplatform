package com.careful.hyperfvm.compose.screen.tools.avatar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.avatar.AvatarPreview
import com.careful.hyperfvm.compose.component.avatar.rememberAvatarThumbnail
import com.careful.hyperfvm.compose.component.card.regularCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.avatar.AvatarItem
import com.careful.hyperfvm.compose.data.avatar.AvatarOutfit
import com.careful.hyperfvm.compose.data.avatar.AvatarRepository
import com.careful.hyperfvm.compose.data.avatar.AvatarSlot
import com.careful.hyperfvm.compose.data.avatar.WardrobeEntry
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.data.settings.AppSettings
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.ComposableImageRenderer
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.ic_rodent
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_SYSTEM
import com.careful.hyperfvm.compose.ui.theme.HyperFVMTheme
import com.careful.hyperfvm.compose.ui.theme.keyColorFor
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 导出图的像素密度：固定 3x，不随窗口缩放与系统字体大小变化。 */
private const val WardrobeExportDensity = 3f

/** 导出图缓存的子目录名：与 FileProvider 的 `card_exports/` 路径一致（与防御卡 / 武器导出共用）。 */
private const val WardrobeExportCacheDirName = "card_exports"

/** 旧导出图的保留时长：超过 24 小时的缓存文件在下次导出时清理。 */
private const val WardrobeOldExportAgeMillis = 24L * 60 * 60 * 1000

/** 导出图的逻辑宽度：手机竖屏单栏宽度，正好放下两列饰品卡与实际尺寸的头像预览。 */
private val WardrobeExportWidth = 400.dp

/** 导出图左右版心留白：窄栏排版下比宽屏导出图收紧一档。 */
private val WardrobeExportSidePadding = 16.dp

/** 导出图里头像预览的实际尺寸：与头像画布原始尺寸 142×184 一致，不放大。 */
private val WardrobeExportPreviewWidth = 142.dp
private val WardrobeExportPreviewHeight = 184.dp

/** 导出图里单件饰品缩略图的边长：0x24 档 70×70 方图等比缩小，两列卡内给文字留出足够宽度。 */
private val WardrobeExportThumbnailSize = 40.dp

/** 导出图里饰品卡的内边距：比详情弹层收一档，两列卡的文字区才能放下最长饰品名。 */
private val WardrobeExportCardInsideMargin = 10.dp

/** 导出图里饰品缩略图与右侧两行文字之间的间距。 */
private val WardrobeExportThumbnailGap = 8.dp

/** 导出图里饰品卡之间的间距：横纵一致。 */
private val WardrobeExportCardGap = 10.dp

/** 导出图里饰品卡每行显示的件数：除翅膀外的六个槽位两两一行，翅膀单独一行且占满两列。 */
private const val WardrobeExportCardColumns = 2

/** 顶部水印的图标与文字规格：与防御卡 / 武器导出图同一套品牌栏，按 400dp 窄栏收小一档。 */
private val WardrobeWatermarkIconSize = 28.dp
private val WardrobeWatermarkIconCornerRadius = 7.dp
private val WardrobeWatermarkGlyphSize = 18.dp
private val WardrobeWatermarkTitleSize = 18.sp
private val WardrobeWatermarkVerticalPadding = 14.dp

/**
 * 把一套衣橱搭配离屏渲染成一张单栏详情长图：顶部品牌水印、中间实际尺寸的大头像预览、下方两列饰品卡。
 *
 * 主题固定为浅色，但跟随用户设置的主题样式：开了 Monet 的走 Monet 浅色，
 * 否则走 miuix 静态浅色；高斯模糊与界面缩放都关掉，保证不同设备上排版一致。
 * 输出无损 PNG，落在缓存目录的 `card_exports` 下，每次导出顺手清理 24 小时前的旧图。
 *
 * 组合前先把头像合成用的 0x14 原图、饰品列表用的 0x24 缩略图与「不穿戴」占位图（`card_data_x`）
 * 并行预热进图片缓存：`AvatarPreview` / `rememberAvatarThumbnail` / `PackImage` 首次组合只同步取 `peek`，
 * 缓存未命中时会先画空位并异步加载，离屏渲染在首次组合就截图，不预热会得到没有图的导出图。
 *
 * 渲染失败或产物为空时删掉残缺文件并返回 null。
 */
internal suspend fun exportWardrobeImage(
    renderer: ComposableImageRenderer,
    env: AppEnv,
    settings: AppSettings,
    entry: WardrobeEntry,
    itemsById: Map<String, AvatarItem>,
): File? {
    warmUpWardrobeExportImages(env, entry.outfit)
    val monet = settings.colorMode in COLOR_MODE_MONET_SYSTEM..COLOR_MODE_MONET_DARK
    val exportColorMode = if (monet) COLOR_MODE_MONET_LIGHT else COLOR_MODE_LIGHT
    // 导出图不开模糊（画面上没有可模糊的底层），界面缩放归 1 保证单栏排版稳定。
    val exportSettings = settings.copy(
        colorMode = exportColorMode,
        enableBlur = false,
        uiScale = 1f,
    )
    val now = System.currentTimeMillis()
    val outputDir = File(env.cacheDir, WardrobeExportCacheDirName)
    val output = File(outputDir, "wardrobe_${entry.id}_$now.png")
    withContext(Dispatchers.IO) {
        outputDir.mkdirs()
        val expireBefore = now - WardrobeOldExportAgeMillis
        outputDir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < expireBefore) file.delete()
        }
    }
    val ok = renderer.render(
        widthPx = (WardrobeExportWidth.value * WardrobeExportDensity).toInt(),
        density = WardrobeExportDensity,
        outputPath = output.absolutePath,
    ) {
        HyperFVMTheme(
            colorMode = exportColorMode,
            keyColor = keyColorFor(settings.keyColorIndex),
            paletteStyle = settings.paletteStyle,
            colorSpec = settings.colorSpec,
        ) {
            CompositionLocalProvider(
                LocalAppSettings provides exportSettings,
                LocalAppEnv provides env,
                // 离屏渲染走软件 Canvas，Android 的软件 Canvas 不支持 squircle 的 AGSL RuntimeShader，
                // 导出图改用普通圆角矩形（几何样式与屏幕基本一致）。
                LocalSquircleEnabled provides false,
            ) {
                WardrobeExportContent(
                    entry = entry,
                    itemsById = itemsById,
                )
            }
        }
    }
    val success = ok && output.exists() && output.length() > 0
    if (!success) {
        env.log(
            "WardrobeExport",
            "export failed: ok=$ok, exists=${output.exists()}, length=${output.length()}",
        )
        output.delete()
    }
    return if (success) output else null
}

/**
 * 预热导出图里用到的全部图片：
 * - 头像合成走 [AvatarRepository] 的 0x14 原图，落盘后解码进 [CatalogImages]；
 * - 饰品卡缩略图走 [CatalogRepository] 的 0x24 方图（0x14 且非套装自动换档），同样解码进 [CatalogImages]；
 * - 没穿戴的槽位卡用数据包占位图 `card_data_x`，解码进 [PackImages]。
 * 单张失败只是卡内留空，不阻断整张导出图。
 */
private suspend fun warmUpWardrobeExportImages(env: AppEnv, outfit: AvatarOutfit) {
    val itemIds = AvatarSlot.entries.mapNotNull { slot -> outfit.itemId(slot) }.distinct()
    coroutineScope {
        launch { PackImages.load(NoItemImageId) }
        itemIds.flatMap { itemId ->
            listOf(
                async {
                    runCatching {
                        AvatarRepository.ensureImage(env, itemId)
                        CatalogImages.load(AvatarRepository.imageFile(env, itemId))
                    }
                },
                async {
                    runCatching {
                        val key = itemId.lowercase()
                        CatalogRepository.ensureImage(env, key)
                        CatalogImages.load(CatalogRepository.imageFile(env, key))
                    }
                },
            )
        }.awaitAll()
    }
}

/**
 * 导出长图的完整内容：顶部品牌水印（左侧图标与「HyperFVM - 试衣间」）、
 * 中间按头像画布原始尺寸（142×184）显示的预览、下方全部七个槽位的饰品卡（左缩略图，右槽位名 + 饰品名）。
 * 除翅膀外的六个槽位固定两两一行，没穿戴的槽位不缺席：图用数据包占位图 `card_data_x`，标题显「不穿戴」；
 * 翅膀单独一行并占满两张卡的位置。
 *
 * 与详情弹层不同，这里不使用滚动容器、不读取窗口尺寸，也不挂任何交互：
 * 内容一次性铺开，由离屏渲染器按实际高度测量后画到一张 PNG 上。
 * 卡片用常规页面的 [regularCardColors]（而非弹层的 [com.careful.hyperfvm.compose.ui.sheetCardColor]），
 * 导出图是独立一张不透明画布，按常规卡片与页面底色区分边界即可。
 */
@Composable
internal fun WardrobeExportContent(
    entry: WardrobeEntry,
    itemsById: Map<String, AvatarItem>,
) {
    val outfit = entry.outfit
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surface)
            .padding(bottom = 16.dp),
    ) {
        WardrobeExportBrandBar()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            AvatarPreview(
                outfit = outfit,
                modifier = Modifier.size(WardrobeExportPreviewWidth, WardrobeExportPreviewHeight),
            )
        }
        val gridSlots = AvatarSlot.entries.filter { it != AvatarSlot.Wing }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WardrobeExportSidePadding),
            verticalArrangement = Arrangement.spacedBy(WardrobeExportCardGap),
        ) {
            // 六个槽位固定两两一行（三行），没穿戴的槽位也占位显示「不穿戴」卡。
            gridSlots.chunked(WardrobeExportCardColumns).forEach { rowSlots ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(WardrobeExportCardGap),
                ) {
                    rowSlots.forEach { slot ->
                        WardrobeExportSlotCard(
                            slot = slot,
                            itemId = outfit.itemId(slot),
                            itemsById = itemsById,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            // 翅膀占上面两张卡的位置：单独一行铺满整行，没穿戴时同样显示「不穿戴」卡。
            WardrobeExportSlotCard(
                slot = AvatarSlot.Wing,
                itemId = outfit.itemId(AvatarSlot.Wing),
                itemsById = itemsById,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * 导出图顶部的品牌水印：左侧是 App 图标与「HyperFVM - 试衣间」，
 * 右侧不再附性别与已穿戴件数信息。
 */
@Composable
private fun WardrobeExportBrandBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = WardrobeExportSidePadding, vertical = WardrobeWatermarkVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(WardrobeWatermarkIconSize)
                .clip(RoundedCornerShape(WardrobeWatermarkIconCornerRadius))
                .background(MiuixTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier.size(WardrobeWatermarkGlyphSize),
                painter = painterResource(Res.drawable.ic_rodent),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
            )
        }
        Text(
            text = "HyperFVM - 试衣间",
            modifier = Modifier.padding(start = 10.dp),
            color = MiuixTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            fontSize = WardrobeWatermarkTitleSize,
            maxLines = 1,
        )
    }
}

/**
 * 导出图里一个槽位的卡：穿戴了传对应饰品 id，没穿戴传 null。
 *
 * 没穿戴时标题显示「不穿戴」，图片走数据包占位图 `card_data_x`；
 * 穿戴了则查名字，查不到退回「未知饰品」。
 */
@Composable
private fun WardrobeExportSlotCard(
    slot: AvatarSlot,
    itemId: String?,
    itemsById: Map<String, AvatarItem>,
    modifier: Modifier = Modifier,
) {
    WardrobeExportItemCard(
        slot = slot,
        itemId = itemId,
        name = when {
            itemId == null -> NoItemLabel
            else -> itemsById[itemId]?.name ?: "未知饰品"
        },
        modifier = modifier,
    )
}

/**
 * 导出图里的一件饰品卡：左侧缩略图，右侧槽位名 + 饰品名。
 *
 * 两列排布下每张卡宽 179dp，内边距 10dp、缩略图 40dp、间距 8dp 后文字区还剩 111dp，
 * 最长饰品名（7 个字）按 body2（14sp）计 98dp，不换行也不打省略号。
 * [itemId] 为 null 表示该槽位没穿戴：图用占位图 `card_data_x`。
 */
@Composable
private fun WardrobeExportItemCard(
    slot: AvatarSlot,
    itemId: String?,
    name: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = PreviewCardCornerRadius,
        insideMargin = PaddingValues(WardrobeExportCardInsideMargin),
        colors = regularCardColors(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (itemId == null) {
                PackImage(
                    id = NoItemImageId,
                    modifier = Modifier.size(WardrobeExportThumbnailSize),
                    contentDescription = name,
                )
            } else {
                val thumbnail = rememberAvatarThumbnail(itemId)
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail,
                        contentDescription = name,
                        modifier = Modifier.size(WardrobeExportThumbnailSize),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Spacer(modifier = Modifier.size(WardrobeExportThumbnailSize))
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = WardrobeExportThumbnailGap),
            ) {
                Text(
                    text = slot.label,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    maxLines = 1,
                )
                Text(
                    text = name,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    maxLines = 1,
                )
            }
        }
    }
}
