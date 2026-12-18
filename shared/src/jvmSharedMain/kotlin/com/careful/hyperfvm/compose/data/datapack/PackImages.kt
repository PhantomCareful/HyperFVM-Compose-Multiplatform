package com.careful.hyperfvm.compose.data.datapack

import androidx.collection.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import com.careful.hyperfvm.compose.platform.createDataImageDecoder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * 数据包内图片的解码与缓存。
 *
 * 数据包里的图以 WebP / PNG 存储，尺寸都不大（44×44、40×50、200×175 等），
 * 统一按内存字节解码：Android 走 `BitmapFactory`，桌面走 Skia——JDK 自带的 ImageIO
 * 没有 WebP 读器，不能用 `decodeRegion` 那条按文件路径走的通道。
 *
 * 缓存上限按像素字节数算；数据包安装 / 卸载时调用 [install] 整体替换索引并清空缓存。
 */
object PackImages {

    private val decoder = createDataImageDecoder()

    private const val CacheBytes = 8 * 1024 * 1024

    private val cache = object : LruCache<String, ImageBitmap>(CacheBytes) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }

    /** androidx.collection.LruCache 非线程安全：界面线程查缓存、解码线程写缓存与释放统一加锁。 */
    private val cacheLock = Any()

    /** 图片 id（文件名去扩展名）→ 文件。数据包未就绪时为空表。 */
    private val files = AtomicReference<Map<String, File>>(emptyMap())

    /** 索引换代计数：install / clearCache 时递增，换代前开始的解码任务不再把结果写回新缓存。 */
    private val generation = AtomicLong(0L)

    private val _version = MutableStateFlow(0)

    /** 图片索引的版本号：每次 [install] 递增，界面据此重新判断 / 重新取图。 */
    val version: StateFlow<Int> = _version.asStateFlow()

    /** 解码任务表：同一张图只解一次。 */
    private val jobs = ConcurrentHashMap<String, Deferred<ImageBitmap?>>()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(4))

    /** 安装（或替换）图片索引并清空旧缓存；随后所有 PackImage 立即改读新文件。 */
    fun install(index: Map<String, File>) {
        files.set(index)
        clearCache()
        _version.update { it + 1 }
    }

    /**
     * 清空已解码的图片缓存（详情页关闭时调用，释放内存）。
     *
     * 磁盘上的数据包文件保留，下次用到时按需重新解码；同时递增换代计数，
     * 让还没解完的在途任务不再写回，避免刚释放又被填回内存。
     */
    fun clearCache() {
        generation.incrementAndGet()
        synchronized(cacheLock) { cache.evictAll() }
        jobs.clear()
    }

    private fun cacheGet(id: String): ImageBitmap? = synchronized(cacheLock) { cache.get(id) }

    private fun cachePut(id: String, bitmap: ImageBitmap) {
        synchronized(cacheLock) { cache.put(id, bitmap) }
    }

    /** 数据包未安装时返回 false，界面据此提示「先下载数据包」。 */
    fun isInstalled(): Boolean = files.get().isNotEmpty()

    fun file(id: String): File? = files.get()[id]

    /** 同步取已解码的图，不解码；没命中返回 null。 */
    fun peek(id: String): ImageBitmap? = cacheGet(id)

    /** 读取一张数据包图片；失败返回 null，由界面显示空位。 */
    suspend fun load(id: String): ImageBitmap? {
        cacheGet(id)?.let { return it }
        val target = file(id) ?: return null
        val installedAt = generation.get()
        val job = jobs.computeIfAbsent(id) {
            scope.async {
                val self = coroutineContext[Job]
                try {
                    cacheGet(id) ?: runCatching { decoder.decodeBytes(target.readBytes()) }
                        .getOrNull()?.let { bitmap ->
                            // 解码期间数据包换了或缓存被清：旧图不写回新缓存（同名文件内容可能已变）。
                            if (generation.get() == installedAt) cachePut(id, bitmap)
                            bitmap
                        }
                } finally {
                    // 只移除自己：清缓存后新建的同 id 任务不能被先结束的旧任务移除。
                    if (self != null) jobs.values.remove(self)
                }
            }
        }
        return job.await()
    }
}
