package com.careful.hyperfvm.compose.screen.dataCenter.badges

import androidx.compose.runtime.Composable
import com.careful.hyperfvm.compose.component.catalog.CatalogCollectionScreen
import com.careful.hyperfvm.compose.data.catalog.CatalogKind

/**
 * 成就徽章合集页：筛选、搜索、网格与详情弹层共用通用组件，徽章没有性别，
 * 顶栏不显示筛选，卡片改成只放小图标的方卡；条目与预览图由
 * [com.careful.hyperfvm.compose.data.catalog.CatalogRepository] 在线加载。
 */
@Composable
fun BadgeCollectionScreen(onBack: () -> Unit) {
    CatalogCollectionScreen(kind = CatalogKind.Badge, onBack = onBack)
}
