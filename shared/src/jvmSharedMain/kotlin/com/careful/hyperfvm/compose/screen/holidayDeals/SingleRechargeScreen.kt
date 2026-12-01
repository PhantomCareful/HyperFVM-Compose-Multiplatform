package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.runtime.Composable

/**
 * 单笔特惠页：按档位展示本期单笔充值的奖励。
 *
 * 与周氪数据共用 [RechargeActivityPage]，差别只有标题、档位写法（「单笔充值2000点券」）
 * 和取配置里单笔那套活动。两套档期各自独立，单笔那套整段缺失时按失败态提示。
 */
@Composable
fun SingleRechargeScreen(onBack: () -> Unit) {
    RechargeActivityPage(
        title = "单笔特惠",
        select = { it.single },
        tierTitle = { "单笔充值${it.rechargePoint}点券" },
        missingTips = "配置里没有本期的单笔特惠活动",
        onBack = onBack,
    )
}
