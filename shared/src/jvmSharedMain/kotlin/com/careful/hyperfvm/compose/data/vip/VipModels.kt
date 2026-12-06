package com.careful.hyperfvm.compose.data.vip

import androidx.compose.runtime.Immutable

/**
 * 一个 VIP 等级的全部内容：官方配置包 `activity_award.xml` 里 `<vip_award>` 下的一条 `<vip_level>`。
 *
 * 配置当前有 16 级，之后还会继续加；页面按 [VipConfig.levels] 的顺序生成 Tab，
 * 不把级数写死。
 */
@Immutable
data class VipLevel(
    /** VIP 等级：配置里的 `level`。 */
    val level: Int,
    /** 升到这一级所需的成长值（`growValue`）：配置里带 `.0`，解析时截成整数。 */
    val requiredGrowth: Long,
    /** 每日签到可获取的成长值：从 content 的「每日签到可获取 XX 成长值」里取；没写这一句时为 null。 */
    val dailyGrowth: Int?,
    /** 每日工资的道具 id（`day_libao_id`，已统一成数据包用的 `x…` 写法）。 */
    val salaryItemId: String,
    /** 等级礼包的道具 id（`vip_libao_id`，已统一成 `x…` 写法）。 */
    val giftItemId: String,
    /**
     * 福利详细信息逐条：content 按 `<br>` 分行、去 HTML 标签与行首序号，
     * 行内的加成再拆成单条（见 [VipBenefit]）。
     *
     * 其中「每日签到可获取 XX 成长值」与「可获得 VIPX 级大礼包」两条已剔除：
     * 前者与每日成长值、后者与等级礼包在页面上都单独展示。
     */
    val benefits: List<VipBenefit>,
)

/**
 * VIP 福利里的一条内容。
 *
 * content 里的加成写法并不统一：有的一行挤着几条（「通关经验+5% 物品掉率+5%」），
 * 有的用逗号分隔（「通关经验+40%，物品掉率+35%」），有的各占一行。
 * 解析时统一拆成单条，属性名与数值分开存，页面才能把属性名装进气泡、数值跟在右边。
 */
sealed interface VipBenefit {

    /** 一条普通说明（不带数值加成的福利）。 */
    data class Text(val text: String) : VipBenefit

    /**
     * 一条加成：属性名进气泡，[value] 是带正号的数值。
     * 配置在数值后再跟「(共300%)」这种补充时，整个后缀算进 [value]。
     */
    data class Stat(val label: String, val value: String) : VipBenefit
}

/** 整份 VIP 配置：按等级升序排列的全部等级。 */
@Immutable
data class VipConfig(val levels: List<VipLevel>)

/** VIP 页的数据状态：只有「有配置」与「暂无配置」两档。 */
sealed interface VipState {

    /** 配置已就绪。 */
    data class Ready(val config: VipConfig) : VipState

    /** 包里没有这份配置，或读包失败：界面提示并给重试入口。 */
    data object Missing : VipState
}
