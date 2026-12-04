package com.careful.hyperfvm.compose.data.newYear

import androidx.compose.runtime.Immutable
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem

/**
 * 「幸运转转兑换商店」的整份配置，来自游戏配置 `animals_card.xml`。
 *
 * 游戏里这扇窗分三页，数据都在同一个 XML 里：
 * - `<exchange>`：兑换商店，用生肖宝珠换道具（对应 [exchanges]）；
 * - `<decompose>`：分解，分解防御卡 / 技能书 / 转职凭证换生肖宝珠（对应 [decomposes]）；
 * - `<call>`：召唤，按前置顺序逐步解锁的召唤链（对应 [callSets]）。
 *
 * 三块各管一页，某一块在配置里缺失时只把那一块留成空表，不影响另外两页。
 * [fetchedAtEpochSecond] / [updatedAtEpochSecond] 的含义与
 * [NewYearConfig] 一致：前者是本地取到这份配置的时间，后者是服务器上的更新时间。
 */
@Immutable
data class ExchangeShopConfig(
    val exchanges: List<ShopExchangeEntry>,
    val decomposes: List<ShopDecomposeEntry>,
    val callSets: List<ShopCallSet>,
    val fetchedAtEpochSecond: Long = 0L,
    val updatedAtEpochSecond: Long = 0L,
)

/**
 * 道具在商店里的类别，取自道具 id 的 `0x0F000000` 那几位：1 卡片、2 技能书、3 转职凭证。
 *
 * 游戏里兑换页的分类 Tab 叫「转职 / 防御 / 技能书」，分解页的分堆名称与之一致，
 * 两页共用一份展示名。认不出的类别归到 [Other]，宁可多一个分节，也不把配置里的
 * 条目丢掉。
 */
enum class ShopItemFamily(val title: String) {

    /** `0x11…`：防御卡（配置里的生肖卡片），两个页面都写「防御卡」。 */
    Card("防御卡"),

    /** `0x12…`：技能书。 */
    Skillbook("技能书"),

    /** `0x13…`：转职凭证，游戏兑换页叫「转职」。 */
    Certificate("转职凭证"),

    /** 认不出的类别。 */
    Other("其他"),
    ;

    companion object {

        /** 道具 id 的分类位（`0x0F000000` 右移 24 位）→ 类别。 */
        fun ofType(type: Int): ShopItemFamily = when (type) {
            1 -> Card
            2 -> Skillbook
            3 -> Certificate
            else -> Other
        }
    }
}

/**
 * 一条兑换项，对应 `<exchange>` 下的一个 `<item>`。
 *
 * [needNum] 是兑换需要的生肖宝珠数量（游戏卡片上写「消耗N个」）；
 * [item] 携带有效期（`time` 换算出的天数）与绑定标记（配置里这 500 多条全是绑定）。
 */
@Immutable
data class ShopExchangeEntry(
    val item: RechargeItem,
    val needNum: Int,
    val family: ShopItemFamily,
)

/**
 * 一条分解项，对应 `<decompose>` 下的一个 `<item>`：分解 [item] 可得 [beads] 个生肖宝珠。
 *
 * 分解页在游戏里只列玩家自己背包里能分解的卡，这里把配置里的全部条目按类别排出来，
 * 用来反查「这张卡值多少宝珠」。
 */
@Immutable
data class ShopDecomposeEntry(
    val item: RechargeItem,
    val beads: Int,
    val family: ShopItemFamily,
)

/**
 * 一组召唤链，对应 `<call>` 下的一个 `<set>`。
 *
 * 每组固定 7 步：第 1 步是本体卡，之后分成「转职」与「技能书」两条支线，
 * 第 7 步（究极技能书）要两条支线都走完。游戏里用箭头画成一张树状图，
 * 这里保留 [steps] 的顺序与每一步的 [ShopCallStep.preNeedIds]。
 */
@Immutable
data class ShopCallSet(
    val id: Int,
    val steps: List<ShopCallStep>,
)

/**
 * 召唤链的一步，对应 `<set>` 下的一个 `<item>`。
 *
 * [id] 是这一步在组内的编号（1~7），[preNeedIds] 引用的是同一组里其它步骤的编号：
 * 有前置时游戏会提示「不满足召唤条件」，界面把它翻成前置步骤的名称。
 */
@Immutable
data class ShopCallStep(
    val id: Int,
    val item: RechargeItem,
    val needNum: Int,
    val preNeedIds: List<Int>,
)

/** 一次取数的结果：拿到可展示的配置，或者连缓存都没有。 */
sealed interface ExchangeShopState {

    data class Ready(val config: ExchangeShopConfig) : ExchangeShopState

    data class Failed(val message: String) : ExchangeShopState
}
