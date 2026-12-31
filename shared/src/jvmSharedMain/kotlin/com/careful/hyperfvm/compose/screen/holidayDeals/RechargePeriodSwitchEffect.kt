package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * 停留在页面上跨过活动切换点时，让仓库按新时间重新挑期。
 *
 * 仓库里留着全量解析结果，展示的期次按当前时间现挑；这里只在页面停留期间等
 * 下一个切换点（新一期开始、旧一期结束、兑换过期、日氪零点换日）一到就调
 * [RechargeActivityRepository.repick]，周氪 / 单笔 / 兑换清单 / 日氪不必等刷新或重进
 * 就能立即换成新内容。每次状态发布都会取消上一次等待，按新的下一切换点重新计时。
 */
@Composable
internal fun RechargePeriodSwitchEffect() {
    LaunchedEffect(Unit) {
        RechargeActivityRepository.state.collectLatest { ready ->
            if (ready == null) return@collectLatest
            while (true) {
                val now = System.currentTimeMillis() / 1000L
                val next = RechargeActivityRepository.nextSwitchEpochSecond(now) ?: break
                // 多等一秒，确保醒来时已经越过切换点。
                delay((next - now + 1L).coerceAtLeast(1L) * 1000L)
                RechargeActivityRepository.repick()
            }
        }
    }
}
