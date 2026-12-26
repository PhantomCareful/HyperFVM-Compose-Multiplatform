package com.careful.hyperfvm.compose.screen.cardCatalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.careful.hyperfvm.compose.data.cardCatalog.CardKind

/**
 * 防御卡目录页的卡片类型筛选状态。
 *
 * 单独提出来提供在应用主框架上，是因为目录页在返回栈里只保留一层：从目录进入详情页后，
 * 目录页的组合已经被销毁，详情页的「上一张 / 下一张」翻页队列需要读到与目录页一致的
 * 筛选条件，才能按目录顺序逐张翻页。
 */
internal class CardCatalogFilterState {

    /** 选中的卡片类型；空集表示「全部卡片」。 */
    var selectedKinds by mutableStateOf(emptySet<CardKind>())
}

/** 按类型名存取筛选集合：枚举名稳定，跨版本恢复也能一一对回。 */
private val CardCatalogFilterSaver: Saver<CardCatalogFilterState, Any> = listSaver(
    save = { state -> state.selectedKinds.map { it.name } },
    restore = { names ->
        val kinds = names.mapNotNull { name -> CardKind.entries.firstOrNull { it.name == name } }.toSet()
        CardCatalogFilterState().apply { selectedKinds = kinds }
    },
)

/** 在主框架里记住目录筛选状态，随 Activity 重建一起恢复。 */
@Composable
internal fun rememberCardCatalogFilterState(): CardCatalogFilterState =
    rememberSaveable(saver = CardCatalogFilterSaver) { CardCatalogFilterState() }

/**
 * 向目录页与详情页提供同一份筛选状态。
 *
 * 默认值给一份空筛选而不是报错：主框架预热（RenderWarmup 的独立组合）不经过提供者，
 * 请求它时仍须安全可组合。
 */
internal val LocalCardCatalogFilter = staticCompositionLocalOf { CardCatalogFilterState() }
