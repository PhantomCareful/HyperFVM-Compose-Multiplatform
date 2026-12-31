package com.careful.hyperfvm.compose.component.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.data.datapack.PackImages

/**
 * 道具图标：数据包内有图的核心道具直接读包（离线可用、出图更快），
 * 其余按道具 id 从图床取图；数据包与图床都没有时画统一的占位图标。
 *
 * 道具查询、欢乐扭蛋的奖励清单与累计好礼共用这一份取图顺序，
 * 同一个道具在不同页面不会一半读包、一半走图床。
 *
 * 0x14 开头的道具（武器宝石 / 徽章 / 饰品 / 翅膀 / 皮肤 / 套装等）几乎都有 0x24 高清版：
 * 取图策略统一在 [com.careful.hyperfvm.compose.data.catalog.CatalogRepository] 里，
 * 卡面默认先取 0x24 高清，缺图（404）时自动退到 0x14；宝石（0x148…，肤色 0x14800… 除外）
 * 的 0x24 档外圈带一圈留白，卡面改先取 0x14、缺图再退 0x24；其它前缀直接取自身。
 * （套装 14d 在合集页仍取 0x14 原图，见 [CatalogRepository.imageFile]。）
 *
 * 数据包里的 0x14 图分辨率偏低（武器 70×70、宝石与结晶仅 44×44，高清档多为 70×70）：
 * 卡面走高清的道具即便包内有图，也跳过包内图走图床高清；高清还没落盘时
 * 先用包内图垫着（离线也能看），高清就绪后自动替换，不会先闪空白位。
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
    // 卡面优先 0x24 高清的道具不走包内低清图，按高清图床取图；包内图仅作加载期间的兜底。
    // 宝石卡面优先 0x14 原图，包内若已有图（同为 0x14 档）直接读包即可。
    val preferHighRes = remember(id) { id != null && CatalogRepository.prefersHighResInCard(id) }
    if (inPack && !preferHighRes) {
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
            placeholder = if (inPack) {
                { inner ->
                    PackImage(
                        id = id,
                        modifier = inner,
                        contentDescription = contentDescription,
                        contentScale = contentScale,
                        onIntrinsicSize = onIntrinsicSize,
                    )
                }
            } else {
                null
            },
        )
    }
}
