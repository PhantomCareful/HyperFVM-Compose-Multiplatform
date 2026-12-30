package com.careful.hyperfvm.compose.data.datapack

import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 数据包下载 / 安装期间的前台保活执行者。
 *
 * Android 侧交给 `DataPackDownloadService`（dataSync 前台服务 + 通知栏进度），
 * 桌面端没有系统通知，保持 [NoOpDataPackForegroundRunner] 即可。
 *
 * 执行者只在进入下载 / 安装阶段时被调用一次：通知的进度与收尾由服务自己镜像
 * [DataPackRepository.state]——状态离开下载 / 安装（成功、失败、取消）后
 * 自动撤掉通知并停掉服务，不把结果留在通知栏等用户自己划掉。
 */
interface DataPackForegroundRunner {
    /** 进入下载或解压阶段时调用；[env] 与其它执行者保持一致，Android 实现不用它。 */
    fun start(env: AppEnv)
}

/** 桌面端 / 尚未注入时的空实现：没有前台服务，也没有通知栏进度。 */
object NoOpDataPackForegroundRunner : DataPackForegroundRunner {
    override fun start(env: AppEnv) = Unit
}
