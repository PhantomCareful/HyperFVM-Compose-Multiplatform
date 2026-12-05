package com.careful.hyperfvm.compose.data.wedding

import androidx.compose.runtime.Immutable

/**
 * 一套婚礼套装，对应 `wedding.xml` 里 `<dress>` 的一项。
 *
 * 每套都成对出现：男性角色用 [maleItemId]、女性角色用 [femaleItemId]；
 * 图片 id 统一是 `x` + 十六进制（与数据包 / 图床同一套写法）。
 * [name] 是套装名（如「青青子衿」），卡片长按提示用它；弹层标题优先用两件道具
 * 各自的名字（名字可能不同，如「新郎官·俏新娘」）。
 */
@Immutable
data class WeddingDress(
    val type: Int,
    val name: String,
    val maleItemId: String,
    val femaleItemId: String,
)

/**
 * 一档婚礼规格，对应 `wedding.xml` 里 `<weddingLevel>` 的一项。
 *
 * [needMoney] 是举办该规格婚礼需要花费的点券；
 * [maxDressType] 规定了可选套装的范围（dressType 从 1 到它）。
 */
@Immutable
data class WeddingLevel(
    val level: Int,
    val name: String,
    val needMoney: Int,
    val maxDressType: Int,
)

/** 整份婚礼配置：套装表 + 四档规格。 */
@Immutable
data class WeddingConfig(
    val dresses: List<WeddingDress>,
    val levels: List<WeddingLevel>,
) {

    /** 某一档婚礼能选的套装：dressType 不超过该档的 canChooseMaxDress。 */
    fun dressesOf(level: WeddingLevel): List<WeddingDress> =
        dresses.filter { it.type <= level.maxDressType }
}

/** 婚礼配置的读取结果：拿到配置，或读取失败时给界面的一句说明。 */
sealed interface WeddingState {

    data class Ready(val config: WeddingConfig) : WeddingState

    data class Failed(val message: String) : WeddingState
}
