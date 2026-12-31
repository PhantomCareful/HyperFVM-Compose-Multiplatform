package com.careful.hyperfvm.compose.data.cardimage

import androidx.collection.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.createDataImageDecoder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

/**
 * 游戏内卡图的实时下载与缓存（官方 CDN），不经 App 数据包。
 *
 * 用于「本期新卡」这类必须第一时间看到内容的场景：App 数据包更新滞后，
 * 新卡图片还没打进数据包，这里按游戏内固定链接直接取：
 * - 小图（40×50）：`images/{d0}/{d1}/0x{rid}.png`
 * - 大图（200×175）：`images/{d0}/5/0x{rid}.png`
 *
 * 动态图不在这里：SWF 走 [com.careful.hyperfvm.compose.data.cardanim.CardAnimations]，
 * 本来就直连同一官方 CDN。
 *
 * id 与数据包图片 id 同口径（如 `x11123040` / `x11123040_big`），按 `_big` 后缀区分大小图。
 * 图片下载到 `cacheDir/game_card_images`，解码结果进内存 LruCache；下载 / 解码失败返回 null，
 * 由界面兜底到本地数据包图片。
 */
object GameCardImages {

    private const val ImageUrlBase = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/images"

    private const val CacheDirName = "game_card_images"

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    /** 数据包大图 id 的后缀（`x11123040_big`）。 */
    private const val LargeSuffix = "_big"

    /** 大图在 CDN 上的目录档位：小图是 `{d0}/{d1}`，大图固定换到第 [LargeImageDir] 档。 */
    private const val LargeImageDir = "5"

    private val decoder = createDataImageDecoder()

    private const val CacheBytes = 8 * 1024 * 1024

    private val cache = object : LruCache<String, ImageBitmap>(CacheBytes) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }

    /** androidx.collection.LruCache 非线程安全：界面线程查缓存、下载线程写缓存统一加锁。 */
    private val cacheLock = Any()

    /** 下载解码任务表：同一张图只下一次、只解一次。 */
    private val jobs = ConcurrentHashMap<String, Deferred<ImageBitmap?>>()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(4))

    /** 同步取已解码的图，不触发下载；没命中返回 null。 */
    fun peek(env: AppEnv, id: String): ImageBitmap? = synchronized(cacheLock) { cache.get(cacheKey(env, id)) }

    /**
     * 读取一张游戏卡图：本地缓存命中就直接解码，没有就先下载再解码。
     *
     * 下载 / 解码失败返回 null（不抛异常），由界面回退到本地数据包图片或空位。
     */
    suspend fun load(env: AppEnv, id: String): ImageBitmap? {
        val key = cacheKey(env, id)
        synchronized(cacheLock) { cache.get(key) }?.let { return it }
        val job = jobs.computeIfAbsent(key) {
            scope.async {
                val self = coroutineContext[Job]
                try {
                    synchronized(cacheLock) { cache.get(key) } ?: loadBitmap(env, id)?.also { bitmap ->
                        synchronized(cacheLock) { cache.put(key, bitmap) }
                    }
                } finally {
                    // 只移除自己：避免先结束的旧任务把同 key 的新任务移除。
                    if (self != null) jobs.values.remove(self)
                }
            }
        }
        return job.await()
    }

    private fun loadBitmap(env: AppEnv, id: String): ImageBitmap? {
        val target = file(env, id)
        if (!target.isFile || target.length() == 0L) {
            val downloaded = runCatching { downloadToFile(imageUrl(id), target) }.isSuccess
            if (!downloaded) return null
        }
        return runCatching { decoder.decodeBytes(target.readBytes()) }
            .getOrNull()
            ?: run {
                // 坏文件删掉，下次重新下载；不删的话会一直解码失败。
                if (target.exists()) target.delete()
                null
            }
    }

    /** 落盘路径：`cacheDir/game_card_images/{small|large}/0x{rid}.png`。 */
    fun file(env: AppEnv, id: String): File {
        val large = id.lowercase().endsWith(LargeSuffix)
        val dir = if (large) "large" else "small"
        return File(env.cacheDir, "$CacheDirName/$dir/0x${rawId(id)}.png")
    }

    /** 拼官方 CDN 地址：小图 `images/{d0}/{d1}/0x{rid}.png`，大图 `images/{d0}/5/0x{rid}.png`。 */
    private fun imageUrl(id: String): String {
        val large = id.lowercase().endsWith(LargeSuffix)
        val rid = rawId(id)
        require(rid.length >= 2) { "非法的卡图 id：$id" }
        val dir = if (large) "${rid[0]}/$LargeImageDir" else "${rid[0]}/${rid[1]}"
        return "$ImageUrlBase/$dir/0x$rid.png"
    }

    /** 裸十六进制 id（小写、不带 `x` / `0x` 前缀与 `_big` 后缀）：静态图路径必须小写。 */
    private fun rawId(id: String): String {
        val base = id.lowercase().removeSuffix(LargeSuffix)
        return base.removePrefix("0x").removePrefix("x")
    }

    private fun cacheKey(env: AppEnv, id: String): String = file(env, id).absolutePath

    /** 下载单个文件：先写 .part 再改名，中途被杀掉不会留下半张图。 */
    private fun downloadToFile(url: String, target: File) {
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "${target.name}.part")
        val connection = (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
            connectTimeout = ConnectTimeoutMs
            readTimeout = ReadTimeoutMs
            setRequestProperty("User-Agent", "Mozilla/5.0")
        }
        try {
            if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
            connection.inputStream.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
            }
        } finally {
            connection.disconnect()
            if (temp.exists()) temp.delete()
        }
    }
}
