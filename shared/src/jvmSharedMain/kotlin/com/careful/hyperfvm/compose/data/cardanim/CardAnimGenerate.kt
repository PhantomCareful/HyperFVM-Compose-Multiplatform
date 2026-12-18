package com.careful.hyperfvm.compose.data.cardanim

import com.careful.hyperfvm.compose.platform.AppEnv
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

private const val Tag = "CardAnimGenerate"

/** 一次「立即生成全部动态图」任务对外暴露的状态快照。 */
data class CardAnimGenerateState(
    val phase: Phase = Phase.Idle,
    /** 已处理完的形态数（成功 + 失败）。 */
    val completed: Int = 0,
    val total: Int = 0,
    val failedCount: Int = 0,
    /** 全部生成完成后，动图帧缓存在磁盘上的总字节数。 */
    val cacheBytes: Long = 0L,
) {
    enum class Phase { Idle, Running, Done }

    /** 任务是否还在进行。 */
    val isActive: Boolean get() = phase == Phase.Running

    /** 0..100 的总体进度。 */
    val percent: Int get() = if (total > 0) (completed * 100 / total).coerceIn(0, 100) else 0
}

/**
 * 批量生成任务的进程内单例状态：引擎负责写，界面负责读。
 *
 * 任务在后台跑（Android 是前台服务），设置页被销毁后重新进入也能按 [state] 回显进度。
 */
object CardAnimGenerateController {

    private val _state = MutableStateFlow(CardAnimGenerateState())
    val state: StateFlow<CardAnimGenerateState> = _state.asStateFlow()

    internal fun publish(state: CardAnimGenerateState) {
        _state.value = state
    }

    /**
     * 真正干活的人。
     *
     * Android 交给前台服务（要通知栏实时进度），桌面端就地跑 [LocalCardAnimGenerateRunner]。
     * 各端在入口处覆盖，默认值保证桌面端零配置即可用。
     */
    var runner: CardAnimGenerateRunner = LocalCardAnimGenerateRunner()

    /** 发起批量生成；[formIds] 是要生成的全部形态 id。 */
    fun start(env: AppEnv, formIds: List<String>) {
        val ids = formIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (ids.isEmpty()) return
        if (_state.value.isActive) return
        // 先把任务置成进行中：设置页的进度弹窗要立刻出现，不用等服务起来。
        _state.value = CardAnimGenerateState(phase = CardAnimGenerateState.Phase.Running, total = ids.size)
        try {
            runner.start(env, ids)
        } catch (e: Exception) {
            // 起不来（例如系统拒绝启动前台服务）就回到空闲，别让弹窗永远停在进行中。
            _state.value = CardAnimGenerateState()
            env.log(Tag, "start failed: ${e.message}")
        }
    }

    /**
     * 丢弃上一次任务留下的完成态，回到 [CardAnimGenerateState.Phase.Idle]。
     *
     * 点「好的」收起完成弹窗时调用；任务进行中什么都不做，避免把正在跑的进度抹掉。
     */
    fun clearResult() {
        if (!_state.value.isActive) _state.value = CardAnimGenerateState()
    }
}

/** 批量生成任务的执行者，两端实现不同：前台服务 / 进程内协程。 */
interface CardAnimGenerateRunner {
    fun start(env: AppEnv, formIds: List<String>)
}

/** 桌面端：进程内直接跑引擎。没有系统通知，进度只走界面。 */
class LocalCardAnimGenerateRunner : CardAnimGenerateRunner {

    @Volatile
    private var engine: CardAnimGenerateEngine? = null

    override fun start(env: AppEnv, formIds: List<String>) {
        if (engine?.isActive == true) return
        engine = CardAnimGenerateEngine(env).also { it.start(formIds) }
    }
}

/**
 * 批量生成引擎：把每个形态的动图准备好（下载 SWF、渲染帧并写入缓存）。
 *
 * 与数据图下载引擎一样，引擎只管干活与状态，[onProgress] / [onFinished] 由宿主决定要不要
 * 展示（Android 是前台服务通知，桌面端不需要）。已经有完整磁盘缓存的形态直接算完成、
 * 不重复访问网络，所以重复执行能很快结束；要彻底重来可以先清理动态图缓存。
 */
class CardAnimGenerateEngine(
    private val env: AppEnv,
    private val onProgress: (CardAnimGenerateState) -> Unit = {},
    private val onFinished: (CardAnimGenerateState) -> Unit = {},
) {

    private companion object {
        /** 同时在飞的形态数：网络请求可以重叠，SWF 渲染仍由 [CardAnimations] 内部限流。 */
        const val ParallelForms = 3
        const val ProgressPublishIntervalMs = 300L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gate = Semaphore(ParallelForms)
    private val completedCount = AtomicInteger(0)
    private val failedCount = AtomicInteger(0)
    private val lastPublishAt = AtomicLong(0L)

    @Volatile
    private var totalCount = 0

    @Volatile
    private var job: Job? = null

    val isActive: Boolean get() = job?.isActive == true

    fun start(formIds: List<String>) {
        // 已有任务在跑时忽略重复启动（防止连点重复生成）。
        if (job?.isActive == true) return
        val ids = formIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (ids.isEmpty()) {
            publishTerminal(CardAnimGenerateState())
            return
        }
        totalCount = ids.size
        completedCount.set(0)
        failedCount.set(0)
        lastPublishAt.set(0L)
        publishProgress(force = true)
        job = scope.launch { runBatch(ids) }
    }

    /** 宿主销毁时调用：取消在途任务，避免协程泄漏。 */
    fun shutdown() {
        scope.cancel()
    }

    // ==================== 批任务 ====================

    private suspend fun runBatch(ids: List<String>) {
        try {
            coroutineScope {
                for (id in ids) {
                    launch {
                        gate.withPermit {
                            // 单个形态的异常按失败计，不能让整批任务中断。
                            val ok = try {
                                CardAnimations.isCached(env, id) ||
                                    CardAnimations.ensureAndAwait(env, id)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                env.log(Tag, "generate $id failed: ${e.message}")
                                false
                            }
                            if (!ok) failedCount.incrementAndGet()
                            val done = completedCount.incrementAndGet()
                            publishProgress(force = done == totalCount)
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            publishTerminal(CardAnimGenerateState())
            throw e
        }
        val final = CardAnimGenerateState(
            phase = CardAnimGenerateState.Phase.Done,
            completed = totalCount,
            total = totalCount,
            failedCount = failedCount.get(),
            cacheBytes = CardAnimations.cacheSizeBytes(env),
        )
        publishTerminal(final)
    }

    // ==================== 状态 ====================

    private fun publishProgress(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastPublishAt.get() < ProgressPublishIntervalMs) return
        lastPublishAt.set(now)
        val state = CardAnimGenerateState(
            phase = CardAnimGenerateState.Phase.Running,
            completed = completedCount.get(),
            total = totalCount,
            failedCount = failedCount.get(),
        )
        CardAnimGenerateController.publish(state)
        onProgress(state)
    }

    private fun publishTerminal(state: CardAnimGenerateState) {
        CardAnimGenerateController.publish(state)
        onFinished(state)
    }
}
