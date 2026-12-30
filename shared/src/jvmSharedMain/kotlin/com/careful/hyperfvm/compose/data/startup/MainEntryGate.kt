package com.careful.hyperfvm.compose.data.startup

import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

/**
 * 进入主界面的转场闸门：OOBE / 数据包一切就绪页向主界面转场期间，主界面的刷新与预加载
 * 一律等闸门打开后再跑。
 *
 * 首次进入主界面时数据包刚装好，仪表盘的刷新、内容直达的解析预热与索引构建会同时启动；
 * 如果这些重活和转场动画抢主线程，转场就会掉帧。这里用计数锁把这段工作挂起：
 * 转场开始时 [hold]，转场动画完全结束后 [release]；期间 [awaitOpen] / [awaitOpened]
 * 的调用方全部挂起等待。不在转场流程里的普通进入不受影响（默认是打开的）。
 */
object MainEntryGate {

    private val lock = Any()

    /** 当前持有挂起的转场数：嵌套或连续转场时全部释放才开门。 */
    private var holds = 0

    private val open = MutableStateFlow(true)

    /** 开始一段转场：挂起所有 [awaitOpen]，直到对应的 [release]。 */
    fun hold() {
        synchronized(lock) {
            holds++
            open.value = false
        }
    }

    /** 一段转场结束：计数归零后开门。 */
    fun release() {
        synchronized(lock) {
            if (holds > 0) holds--
            if (holds == 0) open.value = true
        }
    }

    /** 兜底：界面销毁时强制清掉所有挂起，避免闸门永远关着。 */
    fun forceRelease() {
        synchronized(lock) {
            holds = 0
            open.value = true
        }
    }

    /**
     * 只等闸门打开，不额外等帧。
     *
     * 给没有 Compose 帧时钟的后台协程用（如数据包的索引准备）：它们拿到放行后
     * 立刻把重活排到 IO / 解析线程上，不需要也不能调用 [withFrameNanos]。
     */
    suspend fun awaitOpened() {
        if (open.value) return
        open.first { it }
    }

    /** 等闸门打开，并让过当前帧后返回：转场动画的最后一帧已经提交，再开始重活。 */
    suspend fun awaitOpen() {
        // 闸门本来开着（日常启动、手动刷新）直接返回，不额外等帧。
        if (open.value) return
        awaitOpened()
        withFrameNanos { }
    }
}
