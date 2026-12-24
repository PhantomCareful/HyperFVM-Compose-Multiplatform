package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 荣誉殿堂六个榜单的后台刷新协调器。
 *
 * 自动核对的入口在主界面：打开 App 进入仪表盘时就调用 [ensureFresh]，切回前台、回到主界面
 * 以及仪表盘手动刷新时再核对一次；本期（最近一个 08:00 后）已经成功刷过就一个请求都不发。
 * 这样榜单在后台提前预取，不依赖进入「内容直达」页才开始抓取。
 *
 * 刷新跑在独立作用域里，离开页面或主界面不会打断正在进行的抓取；
 * 「内容直达」页的荣誉殿堂大卡订阅 [state] 展示刷新进度 / 失败 / 更新时间，
 * 手动刷新也走 [refresh]，因此启动时的自动刷新在该卡上同样可见。
 */
internal object HonorRankRefresher {

    /**
     * 一次刷新周期的共享状态。
     *
     * [updatedAtEpochSecond] 为 0 表示本进程里还没刷新完成过，界面回退读本地缓存里的时间。
     */
    data class State(
        val refreshing: Boolean = false,
        val failed: Boolean = false,
        val updatedAtEpochSecond: Long = 0L,
        val progress: HonorRankRepository.BatchProgress? = null,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val startLock = Any()

    /**
     * 自动核对：本期已成功刷过且当前没有刷新任务时直接返回（不联网）；
     * 已有刷新任务在跑时也不重复启动。
     */
    fun ensureFresh(env: AppEnv) {
        if (_state.value.refreshing) return
        if (HonorRankRepository.isFreshThisPeriod(env)) return
        start(env = env, force = false)
    }

    /** 手动刷新：无视本期判定，全量重抓六个榜单。 */
    fun refresh(env: AppEnv) {
        start(env = env, force = true)
    }

    private fun start(env: AppEnv, force: Boolean) {
        synchronized(startLock) {
            if (_state.value.refreshing) return
            _state.value = _state.value.copy(
                refreshing = true,
                failed = false,
                progress = null,
            )
        }
        scope.launch {
            try {
                val result = HonorRankRepository.refreshAll(env, force = force) { progress ->
                    _state.update { it.copy(progress = progress) }
                }
                _state.update {
                    it.copy(
                        refreshing = false,
                        failed = result.failedKinds.isNotEmpty(),
                        updatedAtEpochSecond = result.updatedAtEpochSecond,
                        progress = null,
                    )
                }
            } catch (e: CancellationException) {
                _state.update { it.copy(refreshing = false, progress = null) }
                throw e
            } catch (_: Exception) {
                // refreshAll 已按榜单兜底，这里只防意料之外的异常把界面卡在刷新态。
                _state.update { it.copy(refreshing = false, failed = true, progress = null) }
            }
        }
    }
}
