package com.careful.hyperfvm.compose.data.update

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * App 自更新的可选挂载接口：只有通用版包含自更新（检查更新、仪表盘提示卡、发现新版本页），
 * Consortia 特供版不跟随通用版更新，入口为 null，相关源码不参与编译。
 *
 * 实现由 jvmSharedMain 的变体源集目录（shared/src/extraLite、shared/src/extraFull）里的同名
 * OptionalAppUpdateEntry.kt 二选一提供，机制同 navigation/OptionalMainTab（见 shared/build.gradle.kts）。
 */
internal interface OptionalAppUpdate {

    /** 检查云端是否发布了比本地更新的 App；网络或解析失败原样抛出，由调用方决定要不要保留上一次的结果。 */
    suspend fun check(env: AppEnv)

    /** 仪表盘上的「App 有新版本」提示卡：云端版本号比本地大时展开。 */
    @Composable
    fun DashboardCard(onClick: () -> Unit, modifier: Modifier = Modifier)

    /** 「发现新版本」更新页。 */
    @Composable
    fun Screen(onBack: () -> Unit)
}
