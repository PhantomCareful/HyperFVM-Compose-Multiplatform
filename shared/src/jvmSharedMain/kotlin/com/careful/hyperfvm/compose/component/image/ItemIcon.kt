package com.careful.hyperfvm.compose.component.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import com.careful.hyperfvm.compose.data.datapack.PackImages

/**
 * 道具图标：数据包内有图的核心道具直接读包（离线可用、出图更快），
 * 其余按道具 id 从图床取图；数据包与图床都没有时画统一的占位图标。
 *
 * 道具查询、欢乐扭蛋的奖励清单与累计好礼共用这一份取图顺序，
 * 同一个道具在不同页面不会一半读包、一半走图床。
 *
 * 0x14 开头的道具（武器宝石 / 徽章 / 饰品 / 皮肤等）几乎都有 0x24 高清版：
 * 取图策略统一在 [com.careful.hyperfvm.compose.data.catalog.CatalogRepository] 里，
 * 一律先取高清，缺图（404）时自动退到 0x14；套装（14d）与翅膀（14b）的 0x24
 * 反而更糊，仍取 0x14；其它前缀直接取自身。
 *
 * [onIntrinsicSize] 把实际出图的像素尺寸报给调用方（两路加载方式都支持），
 * 叠加角标时按图片绘制后的矩形定位。
 */
@Composable
fun ItemIcon(
    id: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    onIntrinsicSize: ((IntSize) -> Unit)? = null,
) {
    // 数据包安装 / 替换后重新判断：缺包时先走了图床的图标，包装好后要改回读包。
    val packVersion by PackImages.version.collectAsState()
    val inPack = remember(id, packVersion) { id != null && PackImages.file(id) != null }
    if (inPack) {
        PackImage(
            id = id,
            modifier = modifier,
            contentDescription = contentDescription,
            contentScale = contentScale,
            onIntrinsicSize = onIntrinsicSize,
        )
    } else {
        RemoteItemImage(
            id = id,
            modifier = modifier,
            contentDescription = contentDescription,
            contentScale = contentScale,
            onIntrinsicSize = onIntrinsicSize,
        )
    }
}
