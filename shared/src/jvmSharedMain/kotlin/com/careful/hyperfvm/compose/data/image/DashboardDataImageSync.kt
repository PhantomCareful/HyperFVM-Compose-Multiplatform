package com.careful.hyperfvm.compose.data.image

import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.Logs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 仪表盘专用数据图的动态同步：[DashboardDataImages] 里的三岛兑换图与营地任务解谜图。
 *
 * 这两张图对时效性要求高，不参与数据图合集的整包更新（[AllDataImages] 里没有它们），
 * 而是每次仪表盘刷新时单独拉一次云端清单：云端版本与本地记录不同、或本地文件缺失，
 * 就立刻下载覆盖。同步在后台线程跑，不阻塞仪表盘；失败只记日志，下次刷新再试。
 */
internal object DashboardDataImageSync {

    private const val Tag = "DashboardDataImageSync"

    /** 单独一份偏好文件，与数据图整包更新的版本号互不影响。 */
    private const val PrefsName = "dashboard_data_images"

    private const val ConnectTimeoutMs = 15_000
    private const val ReadTimeoutMs = 20_000

    private const val ReadBufferSize = 32 * 1024

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 已有同步在跑时直接跳过：仪表盘连续刷新不必叠加任务。 */
    private val running = AtomicBoolean(false)

    /** 请求一次同步；立即返回，实际下载在后台线程。 */
    fun requestSync(env: AppEnv) {
        if (!running.compareAndSet(false, true)) return
        scope.launch {
            try {
                sync(env)
            } catch (e: Exception) {
                Logs.w(Tag, "仪表盘数据图同步失败", e)
            } finally {
                running.set(false)
            }
        }
    }

    private fun sync(env: AppEnv) {
        // 整包更新会按目录过滤掉这两张图，这里要全量清单再自己筛。
        val remote = DataImageStore.fetchRemoteList(filterToCatalog = false)
            .filter { info ->
                DashboardDataImages.any { DataImageStore.matchesBase(info.fileName, it.name) }
            }
        if (remote.isEmpty()) return

        val prefs = env.prefs(PrefsName)
        var changed = false
        remote.forEach { info ->
            val localVersion = prefs.getLong(versionKey(info.fileName), DataImageStore.VersionNeverDownloaded)
            if (localVersion == info.version && DataImageStore.exists(env, info.fileName)) return@forEach
            if (download(env, info)) {
                prefs.putLong(versionKey(info.fileName), info.version)
                changed = true
            }
        }
        if (changed) {
            prefs.commit()
            DataImageStore.notifyFilesChanged()
        }
    }

    /**
     * 下载一张图到正式文件。
     *
     * 先写 `.tmp` 再改名，失败时只删临时文件、保留本地旧图：这样界面上永远不会出现半截图。
     */
    private fun download(env: AppEnv, info: DataImageRemoteInfo): Boolean {
        val dir = DataImageStore.directory(env)
        if (!dir.exists() && !dir.mkdirs()) return false
        val temp = File(dir, info.fileName + ".tmp")
        val target = File(dir, info.fileName + ".png")
        var connection: HttpURLConnection? = null
        var renamed = false
        try {
            connection = (URI.create(info.url).toURL().openConnection() as HttpURLConnection).apply {
                connectTimeout = ConnectTimeoutMs
                readTimeout = ReadTimeoutMs
                requestMethod = "GET"
                connect()
            }
            if (connection.responseCode !in 200..299) return false

            val expected = connection.contentLengthLong
            var downloaded = 0L
            FileOutputStream(temp, false).use { output ->
                connection.inputStream.use { input ->
                    val buffer = ByteArray(ReadBufferSize)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                    }
                }
            }
            // 大小对不上（连接被中途掐断）按失败处理，避免把半截文件改名成正式图。
            if (expected > 0 && downloaded != expected) return false
            if (target.exists() && !target.delete()) return false
            renamed = temp.renameTo(target)
            return renamed
        } catch (e: Exception) {
            Logs.w(Tag, "下载失败：${info.fileName}", e)
            return false
        } finally {
            connection?.disconnect()
            if (!renamed) temp.delete()
        }
    }

    private fun versionKey(fileName: String) = "version_$fileName"
}
