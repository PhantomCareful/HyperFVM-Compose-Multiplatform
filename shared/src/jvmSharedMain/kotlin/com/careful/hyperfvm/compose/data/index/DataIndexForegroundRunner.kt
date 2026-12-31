package com.careful.hyperfvm.compose.data.index

/**
 * 数据索引构建期间的前台保活执行者。
 *
 * Android 侧交给 `DataIndexBuildService`（dataSync 前台服务 + 常驻通知），
 * 桌面端没有系统通知，保持 [NoOpDataIndexForegroundRunner] 即可。
 *
 * 执行者只在构建开始（台账从空变成有任务）时被调用一次：通知与收尾由服务自己镜像
 * [DataIndexBuilding.state]——本轮任务全部结束（状态回到 null）后自动撤掉通知并停掉服务。
 */
interface DataIndexForegroundRunner {
    /** 进入新一轮构建时调用。 */
    fun start()
}

/** 桌面端 / 尚未注入时的空实现：没有前台服务，也没有通知栏提示。 */
object NoOpDataIndexForegroundRunner : DataIndexForegroundRunner {
    override fun start() = Unit
}
