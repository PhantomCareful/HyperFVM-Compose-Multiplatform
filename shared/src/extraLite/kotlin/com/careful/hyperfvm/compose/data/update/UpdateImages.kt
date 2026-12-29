package com.careful.hyperfvm.compose.data.update

import androidx.collection.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.createDataImageDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * 更新日志里的远程图片：下载到 `cacheDir/update_images/` 并解码缓存。
 *
 * 更新日志的图片与版本 JSON 一起放在仓库的 `Update/` 目录下（Gitee raw 直链）。
 * 主域名被 CDN 拦截时自动退回 gitee.com 的 raw 路径重试；解码失败删掉缓存文件，
 * 下次进入页面会重新下载。
 *
 * 内存按像素字节数计上限（取可用堆的 1/8）：更新日志多是整屏截图，一张就上 MB，
 * 上限太小会让图片滑出视口就被淘汰、滑回来又要重新解码。宽高比另外记一份，
 * 即使位图被淘汰，占位块也仍能按成图比例占位，布局不会跳。
 */
object UpdateImages {

    private const val UserAgent = "Mozilla/5.0"
    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    private val decoder = createDataImageDecoder()

    private val memory = object : LruCache<String, ImageBitmap>(cacheSizeBytes()) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            // 解码走 RGB_565 时实际只占 2 字节/像素，按真实配置计费能让缓存多留几张截图。
            val bytesPerPixel = when (value.config) {
                ImageBitmapConfig.Rgb565 -> 2
                ImageBitmapConfig.Alpha8 -> 1
                ImageBitmapConfig.F16 -> 8
                else -> 4
            }
            return value.width * value.height * bytesPerPixel
        }
    }

    /** 缓存上限取可用堆的 1/8，落在 16–64 MB，与数据图缩略图的惯例一致。 */
    private fun cacheSizeBytes(): Int {
        val maxBytes = Runtime.getRuntime().maxMemory() / 8
        return maxBytes.coerceIn(16L * 1024 * 1024, 64L * 1024 * 1024).toInt()
    }

    /** 宽高比缓存（宽/高）：位图被 LRU 淘汰后占位块仍按真实比例撑开，滚动与加载不跳高度。 */
    private val ratios = ConcurrentHashMap<String, Float>()

    /**
     * 更新页打开期间加载过的图片全部常驻在这里，不随 LRU 淘汰：
     * 懒加载列表滑出视口会回收 item，回到原位时位图还在内存里，直接同步出图，
     * 不重新读盘解码。页面全部退出后由 [endSession] 清空释放。
     */
    private val pinned = ConcurrentHashMap<String, ImageBitmap>()
    private val activeSessions = AtomicInteger(0)

    /** 进入更新页时调用：开启常驻，本页加载过的图滑出视口也不会被淘汰。必须与 [endSession] 成对。 */
    fun beginSession() {
        activeSessions.incrementAndGet()
    }

    /** 离开更新页时调用：最后一个会话退了就释放常驻集合（内存 LRU 里仍尽量留着最近用过的图）。 */
    fun endSession() {
        if (activeSessions.decrementAndGet() <= 0) {
            activeSessions.set(0)
            pinned.clear()
        }
    }

    /** 内存里已经解好的图，滚动回来时不用再读盘。更新页打开期间优先从常驻集合取。 */
    fun cached(url: String): ImageBitmap? = pinned[url] ?: memory.get(url)

    /** 已经知道的宽高比（宽/高）；还不知道时返回 null。 */
    fun cachedAspectRatio(url: String): Float? = ratios[url]

    /**
     * 取图片的宽高比（宽/高）：已知直接返回；本地已有缓存文件时只读文件头算出来
     * （不解像素，很快）。还没下载过的图返回 null，等 [load] 解码后补记。
     */
    suspend fun aspectRatio(env: AppEnv, url: String): Float? = withContext(Dispatchers.IO) {
        if (!isRemote(url)) return@withContext null
        ratios[url]?.let { return@withContext it }
        val file = cacheFile(env, url)
        if (file.length() <= 0L) return@withContext null
        val size = decoder.size(file.path) ?: return@withContext null
        if (size.width <= 0 || size.height <= 0) return@withContext null
        val ratio = size.width.toFloat() / size.height
        ratios[url] = ratio
        ratio
    }

    private fun isRemote(url: String): Boolean =
        url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)

    /** 命中内存直接返回；否则读盘或下载。失败返回 null，界面显示占位图标。 */
    suspend fun load(env: AppEnv, url: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (!isRemote(url)) {
            return@withContext null
        }
        pinned[url]?.let { return@withContext it }
        memory.get(url)?.let { cached ->
            ratios[url] = cached.width.toFloat() / cached.height
            if (activeSessions.get() > 0) pinned[url] = cached
            return@withContext cached
        }

        val file = cacheFile(env, url)
        if (file.length() <= 0L) {
            // 先写 .part 再改名：中途被杀掉时不会留下半张图让解码器反复失败。
            val temp = File(file.parentFile, "${file.name}.${System.nanoTime()}.part")
            try {
                file.parentFile?.mkdirs()
                download(url, temp)
                if (!temp.renameTo(file)) {
                    temp.copyTo(file, overwrite = true)
                    temp.delete()
                }
            } catch (_: Exception) {
                temp.delete()
                return@withContext null
            }
        }

        val bitmap = try {
            decoder.decodeFull(file.path)
        } catch (_: Exception) {
            null
        }
        if (bitmap == null) {
            // 下坏了（比如服务器回了错误页）就删掉，下次重新下。
            file.delete()
            ratios.remove(url)
            pinned.remove(url)
        } else {
            memory.put(url, bitmap)
            if (activeSessions.get() > 0) pinned[url] = bitmap
            ratios[url] = bitmap.width.toFloat() / bitmap.height
        }
        bitmap
    }

    /** 先试主域名，失败再退回 gitee.com 的 raw 地址。 */
    private fun download(url: String, target: File) {
        var lastError: Exception? = null
        val candidates = listOfNotNull(url, AppUpdateRepository.fallbackUpdateUrl(url))
        for (candidate in candidates) {
            try {
                downloadOnce(candidate, target)
                return
            } catch (e: Exception) {
                target.delete()
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("图片下载失败")
    }

    private fun downloadOnce(url: String, target: File) {
        val connection = URI.create(url).toURL().openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.setRequestProperty("User-Agent", UserAgent)
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${connection.responseCode}")
            }
            connection.inputStream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }
    }

    /** 缓存文件名：地址哈希 + 安全后的原文件名，同目录下不同地址不会撞名。 */
    private fun cacheFile(env: AppEnv, url: String): File {
        val baseName = url.substringBefore('?').substringAfterLast('/').substringBeforeLast('.')
        val safeName = baseName
            .filter { it.isLetterOrDigit() || it == '-' || it == '_' }
            .take(40)
            .ifEmpty { "image" }
        val hash = Integer.toHexString(url.hashCode())
        return File(directory(env), "${hash}_$safeName")
    }

    private fun directory(env: AppEnv): File = File(env.cacheDir, "update_images")
}
