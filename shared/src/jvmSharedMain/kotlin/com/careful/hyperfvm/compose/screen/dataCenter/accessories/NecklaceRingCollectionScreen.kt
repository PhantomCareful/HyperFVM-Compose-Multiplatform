package com.careful.hyperfvm.compose.screen.dataCenter.accessories

import androidx.compose.runtime.Composable
import com.careful.hyperfvm.compose.component.catalog.CatalogCollectionScreen
import com.careful.hyperfvm.compose.data.catalog.CatalogKind

/**
 * 项链戒指合集页：筛选、搜索、网格与详情弹层共用通用组件，条目没有性别，
 * 顶栏不显示筛选，卡片改成只放小图标的方卡；条目与预览图由
 * [com.careful.hyperfvm.compose.data.catalog.CatalogRepository] 在线加载。
 */
@Composable
fun NecklaceRingCollectionScreen(onBack: () -> Unit) {
    CatalogCollectionScreen(kind = CatalogKind.NecklaceRing, onBack = onBack)
}
