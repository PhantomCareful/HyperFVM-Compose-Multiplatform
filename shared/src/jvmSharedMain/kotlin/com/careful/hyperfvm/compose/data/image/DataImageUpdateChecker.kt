package com.careful.hyperfvm.compose.data.image

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * 「数据图有没有新版本」的检查，供一级导航「内容直达」上的红点角标使用。
 *
 * 只比版本号、不看文件缺失：云端清单里的最大版本比本地记录的版本新，
 * 就说明有一批图可以更新（从没下载过时本地版本是 0，同样会提示）。
 * 结果存在 [hasNewVersion] 里供导航栏订阅；网络或解析失败保留上一次的结果，
 * 不为一次抖动把已经亮着的红点熄掉。
 */
internal object DataImageUpdateChecker {

    private val _hasNewVersion = MutableStateFlow(false)
    val hasNewVersion: StateFlow<Boolean> = _hasNewVersion.asStateFlow()

    suspend fun refresh(env: AppEnv) {
        val hasNew = try {
            withContext(Dispatchers.IO) {
                val remote = DataImageStore.fetchRemoteList()
                DataImageStore.newestVersion(remote) > DataImageStore.localVersion(env)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return
        }
        _hasNewVersion.value = hasNew
    }
}
