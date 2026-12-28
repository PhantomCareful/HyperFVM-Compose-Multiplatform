package com.careful.hyperfvm.compose.component.avatar

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.careful.hyperfvm.compose.data.avatar.AvatarOutfit
import com.careful.hyperfvm.compose.data.avatar.AvatarRepository
import com.careful.hyperfvm.compose.data.avatar.AvatarSlot
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.catalog.CatalogSex
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.avatar_boy_base_body
import com.careful.hyperfvm.compose.shared.avatar_boy_base_clothes
import com.careful.hyperfvm.compose.shared.avatar_boy_base_eye
import com.careful.hyperfvm.compose.shared.avatar_boy_base_hair
import com.careful.hyperfvm.compose.shared.avatar_boy_base_head
import com.careful.hyperfvm.compose.shared.avatar_girl_base_body
import com.careful.hyperfvm.compose.shared.avatar_girl_base_clothes
import com.careful.hyperfvm.compose.shared.avatar_girl_base_eye
import com.careful.hyperfvm.compose.shared.avatar_girl_base_hair
import com.careful.hyperfvm.compose.shared.avatar_girl_base_head
import org.jetbrains.compose.resources.imageResource
import kotlin.math.roundToInt

/** 头像逻辑画布：与游戏 `UserSmallAvatar` 一致的 142×184。 */
private const val AvatarCanvasWidth = 142
private const val AvatarCanvasHeight = 184

/** 头发底图宽过一半画布（女款 / 多数发型 284 宽）时左半是后发、右半是前发；否则只有一片前发。 */
private const val HairSplitThreshold = 200

/** 预览图宽高比（142×184）：卡片、面板与详情都按它留位，页面高度才齐整。 */
const val AvatarAspectRatio = 142f / 184f

/** 一套性别的底图：未穿戴的槽位用它们兜底，保证头像始终有身体与五官。 */
private class AvatarBase(
    val body: ImageBitmap,
    val head: ImageBitmap,
    val hair: ImageBitmap,
    val clothes: ImageBitmap,
    val eye: ImageBitmap,
)

/**
 * 按性别取 5 张底图（身体 / 头 / 头发 / 衣服 / 眼睛）。
 *
 * `imageResource` 是 @Composable、不能放进 remember 的 lambda 里，
 * 所以先按性别分支各取一次再统一 remember 打包。
 */
@Composable
private fun rememberAvatarBase(sex: CatalogSex): AvatarBase {
    val body: ImageBitmap
    val head: ImageBitmap
    val hair: ImageBitmap
    val clothes: ImageBitmap
    val eye: ImageBitmap
    when (sex) {
        CatalogSex.Male -> {
            body = imageResource(Res.drawable.avatar_boy_base_body)
            head = imageResource(Res.drawable.avatar_boy_base_head)
            hair = imageResource(Res.drawable.avatar_boy_base_hair)
            clothes = imageResource(Res.drawable.avatar_boy_base_clothes)
            eye = imageResource(Res.drawable.avatar_boy_base_eye)
        }

        CatalogSex.Female -> {
            body = imageResource(Res.drawable.avatar_girl_base_body)
            head = imageResource(Res.drawable.avatar_girl_base_head)
            hair = imageResource(Res.drawable.avatar_girl_base_hair)
            clothes = imageResource(Res.drawable.avatar_girl_base_clothes)
            eye = imageResource(Res.drawable.avatar_girl_base_eye)
        }
    }
    return remember(sex, body, head, hair, clothes, eye) {
        AvatarBase(body = body, head = head, hair = hair, clothes = clothes, eye = eye)
    }
}

/**
 * 按需取一件饰品的 0x14 原图位图（头像合成用）：本地有图先同步命中缓存，没图时下载落盘再解码。
 *
 * 下载失败（断网 / 缺图）返回 null，调用方按底图兜底或留空，不弹错误。
 * 位图状态按文件记住：槽位换到另一件饰品时直接换成新图，不会沿用上一张。
 */
@Composable
fun rememberAvatarItemBitmap(itemId: String?): ImageBitmap? {
    if (itemId == null) return null
    val env = LocalAppEnv.current
    val file = remember(env, itemId) { AvatarRepository.imageFile(env, itemId) }
    var bitmap by remember(file) { mutableStateOf(CatalogImages.peek(file)) }
    LaunchedEffect(file) {
        if (bitmap == null) {
            AvatarRepository.ensureImage(env, itemId)
            bitmap = CatalogImages.load(file)
        }
    }
    return bitmap
}

/**
 * 按需取一件饰品的 0x24 方图缩略图（列表与详情用）：本地有图先同步命中缓存，
 * 没图时下载落盘再解码。
 *
 * 走合集共用的取图链路（[CatalogRepository.imageFile] / [CatalogRepository.ensureImage]）：
 * 0x14 饰品自动换成 0x24 档 70×70 方图，与游戏小百科里的饰品图共用同一份落盘缓存。
 * 下载失败（断网 / 缺图）返回 null，调用方留空位，不弹错误。
 */
@Composable
fun rememberAvatarThumbnail(itemId: String?): ImageBitmap? {
    if (itemId == null) return null
    val env = LocalAppEnv.current
    val key = remember(itemId) { itemId.lowercase() }
    val file = remember(env, key) { CatalogRepository.imageFile(env, key) }
    var bitmap by remember(file) { mutableStateOf(CatalogImages.peek(file)) }
    LaunchedEffect(file) {
        if (bitmap == null) {
            CatalogRepository.ensureImage(env, key)
            bitmap = CatalogImages.load(file)
        }
    }
    return bitmap
}

/** 画布上的落位：按 142×184 等比缩放后居中。 */
private data class LayerPlacement(val offset: IntOffset, val size: IntSize)

private fun avatarPlacement(width: Int, height: Int): LayerPlacement {
    if (width <= 0 || height <= 0) return LayerPlacement(IntOffset.Zero, IntSize.Zero)
    val scale = minOf(width.toFloat() / AvatarCanvasWidth, height.toFloat() / AvatarCanvasHeight)
    val drawWidth = (AvatarCanvasWidth * scale).roundToInt().coerceAtLeast(1)
    val drawHeight = (AvatarCanvasHeight * scale).roundToInt().coerceAtLeast(1)
    return LayerPlacement(
        offset = IntOffset((width - drawWidth) / 2, (height - drawHeight) / 2),
        size = IntSize(drawWidth, drawHeight),
    )
}

/**
 * 把一张多片横排的道具图取其中一片，整幅画到画布上。
 *
 * 衣服是 4 片横排、头发是 2 片横排：游戏里这些片都叠画在同一张画布上，
 * 这里按片号取源区域、等比铺满画布，与 `UserSmallAvatar` 的 scrollRect 口径一致。
 */
private fun DrawScope.drawSlice(bitmap: ImageBitmap, placement: LayerPlacement, index: Int, count: Int) {
    if (bitmap.width <= 0 || bitmap.height <= 0) return
    if (placement.size.width <= 0 || placement.size.height <= 0) return
    val sliceWidth = bitmap.width / count
    if (sliceWidth <= 0 || index !in 0 until count) return
    drawImage(
        image = bitmap,
        srcOffset = IntOffset(index * sliceWidth, 0),
        srcSize = IntSize(sliceWidth, bitmap.height),
        dstOffset = placement.offset,
        dstSize = placement.size,
        filterQuality = FilterQuality.High,
    )
}

/** 整图绘制：帽子、眼镜、脸饰、眼睛、翅膀与身体 / 头部底图都是单张完整素材。 */
private fun DrawScope.drawWhole(bitmap: ImageBitmap, placement: LayerPlacement) {
    drawSlice(bitmap, placement, index = 0, count = 1)
}

/** 衣服底图与衣服饰品都是 4 片横排，同一画布上依次叠画。 */
private fun DrawScope.drawClothes(bitmap: ImageBitmap, placement: LayerPlacement) {
    for (index in 0 until 4) drawSlice(bitmap, placement, index, 4)
}

/**
 * 头发的两片画法：[back] 为 true 画后发，否则画前发。
 *
 * 宽图（> [HairSplitThreshold]）左半是后发、右半是前发；窄图整幅只有一片，
 * 只在画前发时画一次，避免前后发调用把它叠两遍。
 */
private fun DrawScope.drawHairLayer(bitmap: ImageBitmap, placement: LayerPlacement, back: Boolean) {
    if (bitmap.width > HairSplitThreshold) {
        drawSlice(bitmap, placement, index = if (back) 0 else 1, count = 2)
    } else if (!back) {
        drawSlice(bitmap, placement, index = 0, count = 1)
    }
}

/**
 * 试衣间头像预览：底图 + 已穿戴的 7 个槽位，按游戏 `UserSmallAvatar` 的顺序合成。
 *
 * 绘制顺序：后发 → 翅膀 → 身体底图 → 衣服 → 头部底图 → 眼睛 → 脸饰 → 前发 → 帽子 → 眼镜。
 * 没穿（或图片还在下载）的槽位用对应性别的底图兜底：眼睛、头发、衣服都有底图；
 * 帽子、眼镜、脸饰、翅膀没有底图，直接跳过。
 */
@Composable
fun AvatarPreview(
    outfit: AvatarOutfit,
    modifier: Modifier = Modifier,
) {
    val base = rememberAvatarBase(outfit.sex)
    val hair = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Hair))
    val wing = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Wing))
    val clothes = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Clothes))
    val eye = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Eye))
    val face = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Face))
    val hat = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Hat))
    val glasses = rememberAvatarItemBitmap(outfit.itemId(AvatarSlot.Glasses))
    Canvas(modifier) {
        val placement = avatarPlacement(size.width.toInt(), size.height.toInt())
        if (placement.size.width <= 0 || placement.size.height <= 0) return@Canvas
        val hairBitmap = hair ?: base.hair
        drawHairLayer(hairBitmap, placement, back = true)
        wing?.let { drawWhole(it, placement) }
        drawWhole(base.body, placement)
        drawClothes(clothes ?: base.clothes, placement)
        drawWhole(base.head, placement)
        drawWhole(eye ?: base.eye, placement)
        face?.let { drawWhole(it, placement) }
        drawHairLayer(hairBitmap, placement, back = false)
        hat?.let { drawWhole(it, placement) }
        glasses?.let { drawWhole(it, placement) }
    }
}
