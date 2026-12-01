package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.runtime.Composable

/**
 * 周氪数据页：按档位展示本期累计充值的全部奖励。
 *
 * 页面主体与单笔特惠共用 [RechargeActivityPage]，这里只交代标题、档位写法（「2000档」）
 * 和取哪一套活动。周氪那套在配置里必然存在（仓库按它判断配置可用），[missingTips] 只是兜底。
 */
@Composable
fun WeeklyRechargeScreen(onBack: () -> Unit) {
    RechargeActivityPage(
        title = "周氪数据",
        select = { it.weekly },
        tierTitle = { "${it.rechargePoint}档" },
        missingTips = "配置里没有累计充值（周氪）活动",
        onBack = onBack,
    )
}
