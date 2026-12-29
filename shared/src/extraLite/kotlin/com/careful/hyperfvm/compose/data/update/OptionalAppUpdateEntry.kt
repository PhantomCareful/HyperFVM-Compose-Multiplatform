package com.careful.hyperfvm.compose.data.update

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.careful.hyperfvm.compose.component.dashboard.DashboardAppUpdateCard
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.screen.update.AppUpdateScreen

/** 条件出现的提示卡展开 / 收起时长，与仪表盘上的条件卡同一量级。 */
private const val UpdateCardRevealMillis = 220
private const val UpdateCardHideMillis = 160

/**
 * 通用版（hyperfvm.extraFeature=false）：包含 App 自更新。
 *
 * 与 src/extraFull 里的同名文件二选一编译（见 shared/build.gradle.kts）：
 * 自更新全部实现（仓储、更新页、下载服务）都放在 extraLite / extraLiteAndroid 下，
 * Consortia 特供版不编译这些源码，入口为 null。
 */
internal val OptionalAppUpdateEntry: OptionalAppUpdate? = object : OptionalAppUpdate {

    override suspend fun check(env: AppEnv) {
        AppUpdateRepository.check(env)
    }

    @Composable
    override fun DashboardCard(onClick: () -> Unit, modifier: Modifier) {
        val info by AppUpdateRepository.info.collectAsState()
        AnimatedVisibility(
            visible = info != null,
            enter = expandVertically(animationSpec = tween(UpdateCardRevealMillis)) +
                fadeIn(animationSpec = tween(UpdateCardRevealMillis)),
            exit = shrinkVertically(animationSpec = tween(UpdateCardHideMillis)) +
                fadeOut(animationSpec = tween(UpdateCardHideMillis)),
        ) {
            DashboardAppUpdateCard(onClick = onClick, modifier = modifier)
        }
    }

    @Composable
    override fun Screen(onBack: () -> Unit) {
        AppUpdateScreen(onBack = onBack)
    }
}
