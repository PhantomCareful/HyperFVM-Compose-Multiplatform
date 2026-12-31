package com.careful.hyperfvm.compose.data.index

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 重建中：[progress] 为整轮构建的累计进度（0..1），只增不减。 */
data class DataIndexBuildState(val progress: Float)

/**
 * 「正在重建数据索引」的进程级台账。
 *
 * 所有「要等它解析完」的游戏配置都登记在这里：道具表与合集条目
 * （[com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository]、
 * [com.careful.hyperfvm.compose.data.catalog.CatalogRepository]）会解析五六 MB 的
 * card_desc / market_item；内容直达的假期特惠、累计充值、年活动、兑换商店、
 * 欢乐扭蛋、婚礼与美食大赛也在启动预热或换包后首次解析。
 * 解析期间仪表盘顶部要挂一张进度卡、并暂时锁住卡片点击（见 DashboardScreen）；
 * 内容直达页里依赖游戏配置的版块也按同一份汇总暂停使用（见 ToolsScreen）。
 * 各数据源各自把进度报到这里，两处界面只看这一份汇总。
 *
 * 进度按「已完成任务 + 在跑任务的当前进度」占「本轮全部已登记任务」的加权比例累计：
 * 任务完成时它的权重连进度一起并入累计，不会从分母里悄悄消失，进度条就不会
 * 出现「算一次反而回落」的跳变；同一轮里临时加入新任务时也只进不退。
 * 任务通过 [start] 登记、[Session.finish] 注销，全部注销后状态回到 null，进度卡随之收起。
 * 读盘命中（来源没换、走磁盘缓存）不算重建，不登记任务，也就不弹卡。
 */
object DataIndexBuilding {

    /** 权重换算的比例：约 100 万字符的解析量算 1 份权重。 */
    private const val CharsPerWeight = 1_000_000f

    /** 再小的配置也要占一点权重，否则进度条对它完全无感。 */
    private const val MinWeight = 0.02f

    /**
     * 进度更新后重新发布状态的最小间隔。
     *
     * 解析循环每隔几百条报一次进度，每次都发 StateFlow 会把仪表盘 / 内容直达页
     * 的重组排满；节流后进度条仍以肉眼连续的速度推进，但不会把主线程刷爆。
     */
    private const val PublishIntervalNanos = 100_000_000L

    /**
     * 按待解析正文的字符数换算任务权重。
     *
     * 各任务的权重不拍脑袋定常数，而是与真正读进来的数据量成正比：
     * 5 MB 的道具表自然比十几 KB 的小配置占更多分量，进度条的推进速度
     * 也就与实际解析工作量一致。
     */
    fun weightOf(chars: Int): Float = (chars.toFloat() / CharsPerWeight).coerceAtLeast(MinWeight)

    /** 一个在跑的任务：权重决定它在平均值里占多大分量；[token] 区分同一 key 的先后两次登记。 */
    private class Task(val token: Long, val weight: Float) {
        var progress = 0f
    }

    private val lock = Any()

    /** 在跑的任务：key 用于重复登记时覆盖，正常流程不会重名。 */
    private val tasks = LinkedHashMap<String, Task>()

    /** 本轮构建里已完成任务累计的权重：做完的部分留在分母里，进度才只会往前。 */
    private var completedWeight = 0f

    /** 本轮构建已发布过的最高进度：构建途中临时加入任务时也不往回退。 */
    private var highWater = 0f

    /** 登记序号：同一 key 被后一次 start 覆盖后，旧句柄的 finish / progress 不再影响新任务。 */
    private var nextToken = 0L

    /** 上一次发布状态的时间戳（[System.nanoTime]），用于节流高频进度上报。 */
    private var lastPublishNanos = 0L

    private val _state = MutableStateFlow<DataIndexBuildState?>(null)
    val state: StateFlow<DataIndexBuildState?> = _state.asStateFlow()

    /**
     * 构建期间的前台保活执行者：Android 在 MainActivity 启动时注入前台服务，
     * 桌面端保持空实现（没有系统通知）。
     *
     * App 退到后台后系统会冻结进程的 CPU，不走前台服务时构建会停在那里；
     * 这里在构建开始时拉起前台服务，让解析照常跑完。
     */
    @Volatile
    var foregroundRunner: DataIndexForegroundRunner = NoOpDataIndexForegroundRunner

    /**
     * 登记一个重建任务，返回的句柄用来报进度、结束时注销。
     *
     * 台账从空变成有任务时算新一轮构建开始，顺便让前台服务接手保活（只在开始这一刻
     * 调一次，服务自己在状态回到 null 时收尾）。启动服务放在锁外：跨进程调用不占台账的锁。
     */
    fun start(key: String, weight: Float = 1f): Session {
        var began = false
        val session = synchronized(lock) {
            val token = ++nextToken
            began = tasks.isEmpty()
            tasks[key] = Task(token, weight)
            publish()
            Session(key, token)
        }
        if (began) foregroundRunner.start()
        return session
    }

    private fun update(key: String, token: Long, value: Float) {
        synchronized(lock) {
            val task = tasks[key] ?: return
            // 同一 key 已被更晚的登记覆盖：旧会话的进度上报直接忽略。
            if (task.token != token) return
            task.progress = maxOf(task.progress, value.coerceIn(0f, 1f))
            // 高频报进度只改内存里的值，隔 [PublishIntervalNanos] 才真正发布一次；
            // start / finish 不受节流影响，会立刻带上最新进度发布。
            val now = System.nanoTime()
            if (now - lastPublishNanos >= PublishIntervalNanos) publish(now)
        }
    }

    private fun finish(key: String, token: Long) {
        synchronized(lock) {
            val task = tasks[key] ?: return
            // 只注销自己这一条：旧任务完成时不能把覆盖它的新任务一起删掉，否则进度卡会提前收起。
            if (task.token != token) return
            tasks.remove(key)
            completedWeight += task.weight
            publish()
        }
    }

    /** 重算加权平均并发布；没有任务时发 null，仪表盘据此收起进度卡。 */
    private fun publish(now: Long = System.nanoTime()) {
        lastPublishNanos = now
        if (tasks.isEmpty()) {
            // 一轮结束：累计量与水位一起清零，下一轮（换包后的再次构建）从 0 重新开始。
            completedWeight = 0f
            highWater = 0f
            _state.value = null
            return
        }
        var weighted = completedWeight
        var total = completedWeight
        tasks.values.forEach { task ->
            weighted += task.progress * task.weight
            total += task.weight
        }
        val progress = if (total > 0f) (weighted / total).coerceIn(0f, 1f) else 0f
        highWater = maxOf(highWater, progress)
        _state.value = DataIndexBuildState(highWater)
    }

    /**
     * 一次重建任务的句柄：解析过程中调用 [progress] 报进度（0..1），结束时必须调用 [finish]。
     *
     * 用法固定为 `try { … } finally { session.finish() }`：解析抛异常（文件缺失、被取消）
     * 时也要把任务注销，否则进度卡会永远挂在仪表盘上。
     */
    class Session internal constructor(private val key: String, private val token: Long) {

        fun progress(value: Float) = DataIndexBuilding.update(key, token, value)

        fun finish() = DataIndexBuilding.finish(key, token)
    }
}
