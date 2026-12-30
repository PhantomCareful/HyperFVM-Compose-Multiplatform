package com.careful.hyperfvm.compose.data.index

import com.careful.hyperfvm.compose.platform.lowerCurrentThreadPriority
import com.careful.hyperfvm.compose.platform.restoreThreadPriority
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

/**
 * 数据索引解析的专用调度器：单线程 + 后台优先级。
 *
 * 首次拿到配置包 / 换包后，道具表、合集与内容直达各配置会同时要解析几份几 MB 的 XML。
 * 以前它们在 IO 线程池里并发跑、按正常优先级抢 CPU，转场动画和列表滚动都会被拖卡。
 * 这里统一收口到一条后台优先级线程上串行执行：解析一个接一个来、不和界面线程抢时间片；
 * 解析内部仍会用 yield 定期让出，保证取消（换包 / 退出）能及时生效。
 */
object IndexParse {

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "hyperfvm-index-parse").apply {
            isDaemon = true
            priority = Thread.MIN_PRIORITY
        }
    }

    private val dispatcher = executor.asCoroutineDispatcher()

    /** 在解析线程上执行一段重解析；Android 上顺带把线程降到后台优先级。 */
    suspend fun <T> run(block: suspend () -> T): T = withContext(dispatcher) {
        lowerCurrentThreadPriority()
        try {
            block()
        } finally {
            restoreThreadPriority()
        }
    }
}
