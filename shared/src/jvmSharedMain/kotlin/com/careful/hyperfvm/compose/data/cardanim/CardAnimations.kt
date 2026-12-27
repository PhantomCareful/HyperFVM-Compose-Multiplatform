package com.careful.hyperfvm.compose.data.cardanim

import androidx.collection.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.createDataImageDecoder
import com.careful.hyperfvm.compose.platform.createDataImageEncoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

/** 动图帧在公共画布里的归一化位置（单位：公共画布宽/高，落在 0..1 范围内）。 */
internal data class FrameBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val isEmpty: Boolean get() = right <= left || bottom <= top

    fun isFinite(): Boolean =
        left.isFinite() && top.isFinite() && right.isFinite() && bottom.isFinite()

    companion object {
        val Empty = FrameBox(0f, 0f, 0f, 0f)
    }
}

/**
 * 一张防御卡形态的动图数据。
 *
 * 帧图片按顺序存放在 [framesDir] 下的 `f_000.png` 起；所有帧都用同一套全局变换渲染，
 * [canvasWidth] × [canvasHeight] 是所有帧可见像素并集大小的公共画布，每帧只保留 alpha
 * 非空的裁剪区域，显示时按 [boxes] 里对应的归一化位置贴回公共画布。
 */
internal class CardAnimation(
    val formId: String,
    /** 版本标识：形态 id + 缓存版本目录名，换版本后帧缓存自动失效。 */
    val versionKey: String,
    val versionDirName: String,
    val framesDir: File,
    val frameRate: Float,
    val canvasWidth: Int,
    val canvasHeight: Int,
    val boxes: List<FrameBox>,
    /**
     * 根角色时间轴上的帧标签（帧号已换算成从本动画第 0 帧起的下标，只保留落在本次渲染
     * 区间内的）。导出静态海报帧时按「待机 / 攻击 / …爆炸」等标签挑代表帧（见
     * [selectPosterFrame]）；防御卡与旧格式缓存没有该信息，为空。
     */
    val labels: List<Pair<Int, String>> = emptyList(),
) {
    val frameCount: Int get() = boxes.size
}

/** 动图加载状态：加载中显示进度占位，失败回退静态图。 */
internal sealed interface CardAnimState {
    data object Loading : CardAnimState
    data class Ready(val animation: CardAnimation) : CardAnimState
    data object Unavailable : CardAnimState
}

/**
 * 动图的静态海报帧：导出长图这类不能播放动图的场景拿它代替循环播放。
 *
 * [frameBox] 是该帧在公共画布里的归一化位置，与播放时同一套定位口径，
 * 因此静态图里的子弹/形态与页面看到的大小、位置完全一致。
 */
internal class CardAnimPoster(
    val animation: CardAnimation,
    val frameIndex: Int,
    val frameBox: FrameBox,
    val bitmap: ImageBitmap,
)

/**
 * 防御卡动态形象的下载、渲染缓存与帧解码。
 *
 * 流程：按形态小图 id 拼出 CDN 上的 SWF 地址 → 带随机 query 破 CDN 长期缓存并附
 * `If-Modified-Since` 感知内容更新 → 后台解析 SWF、把每帧渲染成 PNG 落到缓存目录的
 * 版本子目录 → 写出 `state.bin` 后对界面发布 [CardAnimState.Ready]。
 *
 * 布局：整段动画使用同一套全局变换（统一缩放与原点），各帧按自身可见区域裁剪保存，
 * 公共画布取所有帧可见像素并集；界面按公共画布宽高比 Fit 居中显示，任意一帧都不会
 * 被裁切，也不会因为与静态图尺寸不同而错位。
 *
 * 所有网络、渲染、磁盘操作都在后台 dispatcher 上执行；界面主线程只读取状态与解码好的帧。
 */
internal object CardAnimations {

    private const val Tag = "CardAnimations"

    private const val CacheDirName = "card_anim"
    private const val StateFileName = "state.bin"
    private const val FramesDirName = "frames"
    private const val VersionDirPrefix = "v_"
    private const val FrameFilePrefix = "f_"

    private const val StateMagic = 0x48464131
    /**
     * 缓存格式版本。
     *
     * 支持 DefineBitsLossless2 的 format 3（8-bit 调色板）位图；state 记录 SWF 渲染修复位
     * （features / appliedFixes），读取时按位判断是否需要重建；帧图为有损 WebP（扩展名 .webp）。
     */
    private const val StateSchema = 7

    /** schema 6：没有渲染修复位字段，读取时按 [LegacyPaletteHexIds] 判断是否受 format 3 修复影响。 */
    private const val LegacySchema = 6

    /**
     * 公共画布（几何包围盒）最长边的目标像素数，决定动图清晰度。
     *
     * 详情页动图最宽 180dp（4x 屏约 720px），常见形态的公共画布可见区域约占场景 7 成，
     * 960 渲染出约 700px，在 4x 屏上仍接近 1:1 不会放大（场景占满全幅时也有 960px）；
     * 相比 1280 每帧内存降到约 56%，多个形态同时播放时可常驻帧缓存、不再反复读盘解码，
     * 纹理上传量也更低。
     */
    private const val TargetOutputDimPx = 960f

    /** 输出像素 / twip 的上限，避免极小的画面被过度放大。 */
    private const val MaxOutputPxPerTwip = 0.5f

    /** 输出帧裁剪时保留一切非全透明像素（阈值 0）。 */
    private const val CropAlphaThreshold = 0

    private const val CanvasPaddingPx = 4f
    private const val MaxOutputDim = 2048
    private const val MaxOutputArea = 4_000_000L
    private const val MaxFrameCount = 512
    private const val FrameBoxEpsilon = 1e-4f
    /** 帧图编码为有损 WebP 的质量：实测体积约为原 PNG 的 1/6，动图尺寸下画质差异不可察。 */
    private const val FrameWebpQuality = 85
    private const val DefaultFrameRate = 24f
    private const val MinFrameRate = 1f
    private const val MaxFrameRate = 60f

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 20_000
    private const val OldVersionDeleteDelayMs = 2_000L
    private const val SwfUrlPrefix = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/resource/"

    /**
     * 子弹动图的 id 前缀：`shot:<SWF 裸十六进制 id>:<SymbolClass 根角色名>`，
     * 需要只播放根角色时间轴上其中一段时额外追加 `#<起始帧标签>[~<结束帧标签>]`
     * （如 `shot:0xF00001:AvatarSuperExplosivesShotMovie#路径1~路径2`：从「路径1」所在帧起、
     * 到「路径2」所在帧前止，不给结束标签则播到片尾）。
     *
     * 子弹 SWF 里塞着几十个 `...ShotMovie` 角色，同一份 SWF 的不同星级子弹也并存其中，
     * 要按角色名指定根；前缀与防御卡形态 id（纯十六进制）区分开，缓存目录也随之分开，
     * 同一角色的不同帧区间各自占一份缓存。
     */
    private const val ShotIdPrefix = "shot:"

    /**
     * 子弹动图按 400% 导出：输出像素 = SWF 原生像素 × 4。SWF 1 px = 20 twip，
     * 即每 twip 输出 0.2 px（防御卡仍走 [TargetOutputDimPx] 的目标尺寸启发式，不受此限）。
     */
    private const val ShotOutputPxPerTwip = 0.2f

    /** 帧标签：形态稳定展示段（超级武器器灵的「待机」）。 */
    private const val PosterStandbyLabel = "待机"

    /** 帧标签：登场 / 召唤前缀段，画面只是光效或远景小形态，不能当海报帧。 */
    private val PosterPrefixLabels = setOf("出现", "出生", "待机")

    /** 帧标签后缀：投掷物的爆炸段（爆破专家按 4 条投掷路径切出的卡片）。 */
    private const val PosterBlastLabelSuffix = "爆炸"

    /**
     * 待机段最大画面占到全片最大画面的这个比例以上，才认为待机就是正常大小的展示形态；
     * 否则待机只是远景 / 小形态，改挑后续「攻击 / 施法 / 射击」等主段落里画面最大的一帧。
     */
    private const val PosterStandbyMinAreaRatio = 0.5f

    /** 子弹动图缓存目录名前缀（[formDirName] 把 `shot:` 的冒号换成了下划线）。 */
    private const val ShotCacheDirPrefix = "shot_"

    private val SafeDirName = Regex("[A-Za-z0-9_.-]+")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val renderDispatcher = Dispatchers.Default.limitedParallelism(1)
    private val decodeDispatcher = Dispatchers.IO.limitedParallelism(2)

    /**
     * 帧渲染并行度：帧与帧之间互相独立，可按 worker 数并行。每个 worker 需要一整套离屏画布
     * 与滤镜中间缓冲（峰值约 100MB），按 CPU 核数和可用堆上限裁剪，最多 4 路。
     */
    private val renderWorkers: Int = run {
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val byHeap = (Runtime.getRuntime().maxMemory() / (128L * 1024 * 1024)).coerceIn(1L, 4L).toInt()
        min(min(cores, 4), byHeap)
    }
    private val renderWorkerDispatcher = Dispatchers.Default.limitedParallelism(renderWorkers)

    private val states = ConcurrentHashMap<String, MutableStateFlow<CardAnimState>>()

    private val jobLock = Any()
    private val jobs = HashMap<String, Job>()

    private val decoder = createDataImageDecoder()
    private val encoder = createDataImageEncoder()
    /** 旧格式缓存的全盘清理每进程只跑一次。 */
    private val legacyPruneStarted = AtomicBoolean(false)

    /** 帧缓存预算：取可用堆的 1/4（32~96MB），尽量容纳同时播放的多个形态，避免 LRU 抖动反复解码。 */
    private val frameCacheBytes: Int = run {
        val heap = Runtime.getRuntime().maxMemory()
        (heap / 4).coerceIn(32L * 1024 * 1024, 96L * 1024 * 1024).toInt()
    }
    private val frameCacheLock = Any()
    private val frameCache = object : LruCache<String, ImageBitmap>(frameCacheBytes) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }
    private val inFlightFrames = ConcurrentHashMap<String, Deferred<ImageBitmap?>>()
    private val failedFrames = ConcurrentHashMap.newKeySet<String>()

    /** 各形态的帧缓存换代计数：页面关闭释放缓存后递增，在此之前的在途解码不再写回。 */
    private val frameCacheGenerations = ConcurrentHashMap<String, AtomicLong>()

    // androidx.collection.LruCache 非线程安全：界面线程查缓存、解码线程写缓存与释放统一加锁
    private fun cacheGet(key: String): ImageBitmap? = synchronized(frameCacheLock) { frameCache.get(key) }

    private fun cachePut(key: String, bitmap: ImageBitmap) {
        synchronized(frameCacheLock) { frameCache.put(key, bitmap) }
    }

    private fun frameCacheGeneration(formId: String): Long = frameCacheGenerations[formId]?.get() ?: 0L

    // ==================== 界面接口 ====================

    fun stateFlow(formId: String): StateFlow<CardAnimState> =
        stateFlowInternal(formId.trim()).asStateFlow()

    /**
     * 确保某个形态的动图可用：首次调用开始下载 / 渲染，已有缓存时立即发布并顺带检查 CDN 更新。
     * 非阻塞，任务在后台执行；同一形态并发调用只保留一个任务。
     */
    fun ensure(env: AppEnv, formId: String) {
        val id = formId.trim()
        if (id.isEmpty()) {
            fallbackToUnavailable(stateFlowInternal(id))
            return
        }
        pruneLegacyCacheOnce(env, formDirName(id))
        synchronized(jobLock) {
            if (jobs[id]?.isActive == true) return
            val job = createSyncJob(env, id)
            jobs[id] = job
            job.start()
        }
    }

    /**
     * 确保某个形态的动图可用并挂起等待任务结束；返回 true 表示已就绪（可播放）。
     *
     * 与 [ensure] 共用同一张在途任务表：同一形态已有任务在跑时直接等它，不会重复下载渲染。
     */
    suspend fun ensureAndAwait(env: AppEnv, formId: String): Boolean {
        val id = formId.trim()
        if (id.isEmpty()) return false
        pruneLegacyCacheOnce(env, formDirName(id))
        val job = synchronized(jobLock) {
            val existing = jobs[id]
            if (existing?.isActive == true) {
                existing
            } else {
                createSyncJob(env, id).also {
                    jobs[id] = it
                    it.start()
                }
            }
        }
        job.join()
        return stateFlowInternal(id).value is CardAnimState.Ready
    }

    /** 某个形态是否已有当前格式的完整磁盘缓存（只查本地文件，不访问网络）。 */
    suspend fun isCached(env: AppEnv, formId: String): Boolean {
        val id = formId.trim()
        if (id.isEmpty()) return false
        return withContext(Dispatchers.IO) { readDiskState(formDir(env, id)) != null }
    }

    /** 创建一个尚未启动的同步任务；调用方负责登记到 [jobs] 并 start。 */
    private fun createSyncJob(env: AppEnv, id: String): Job =
        scope.launch(start = CoroutineStart.LAZY) {
            try {
                syncForm(env, id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                env.log(Tag, "sync $id failed: ${e.message}")
                fallbackToUnavailable(stateFlowInternal(id))
            } finally {
                val current = coroutineContext[Job]
                synchronized(jobLock) {
                    if (jobs[id] === current) jobs.remove(id)
                }
            }
        }

    /** 同步取已解码的帧；没命中或该帧为空帧时返回 null。 */
    fun peekFrame(animation: CardAnimation, index: Int): ImageBitmap? {
        if (index !in animation.boxes.indices) return null
        if (animation.boxes[index].isEmpty) return null
        return cacheGet(frameKey(animation, index))
    }

    /** 读取并解码一帧；空帧、文件缺失或解码失败返回 null。同一帧并发请求只解码一次。 */
    suspend fun loadFrame(animation: CardAnimation, index: Int): ImageBitmap? {
        if (index !in animation.boxes.indices) return null
        if (animation.boxes[index].isEmpty) return null
        val key = frameKey(animation, index)
        cacheGet(key)?.let { return it }
        if (key in failedFrames) return null
        val deferred = inFlightFrames.computeIfAbsent(key) {
            val generation = frameCacheGeneration(animation.formId)
            scope.async(decodeDispatcher) {
                try {
                    val file = File(animation.framesDir, frameFileName(index))
                    val bytes = runCatching { if (file.isFile) file.readBytes() else null }.getOrNull()
                    val bitmap = bytes?.let { decoder.decodeBytes(it) }
                    if (bitmap == null) {
                        failedFrames.add(key)
                        null
                    } else {
                        // 解码期间页面关闭释放过缓存：结果不再写回，避免刚释放又被填回内存
                        if (frameCacheGeneration(animation.formId) == generation) cachePut(key, bitmap)
                        bitmap
                    }
                } finally {
                    inFlightFrames.remove(key)
                }
            }
        }
        return deferred.await()
    }

    /** 从 [from] 起顺序预取接下来 [window] 帧，跳过空帧、已缓存与解码失败的帧。 */
    suspend fun prefetch(animation: CardAnimation, from: Int, window: Int) {
        val count = animation.frameCount
        if (count <= 0 || window <= 0) return
        for (offset in 0 until window) {
            val index = Math.floorMod(from + offset, count)
            if (animation.boxes[index].isEmpty) continue
            val key = frameKey(animation, index)
            if (cacheGet(key) != null || key in failedFrames) continue
            loadFrame(animation, index) ?: continue
        }
    }

    /**
     * 确保动图可用并挑一张代表帧作为静态海报帧，供导出长图这类不能播放动画的场景使用。
     *
     * 取哪一帧交给 [selectPosterFrame]：超级武器的器灵与子弹动画多带「出现」「出生」等召唤/
     * 等待前缀，第 0 帧往往只是登场光效或远景小形态，会改取待机段、后续主段落或爆炸段里
     * 画面最大的一帧；没有这类标签的动画（普通武器子弹、防御卡）仍取第 0 帧。
     *
     * 与 [ensureAndAwait] 共用同一张在途任务表：页面正在加载或已就绪时直接复用。
     * 动图不可用、该帧为空或取帧失败时返回 null，由调用方留空白。
     */
    suspend fun loadPoster(env: AppEnv, formId: String): CardAnimPoster? {
        val id = formId.trim()
        if (id.isEmpty()) return null
        if (!ensureAndAwait(env, id)) return null
        val animation = (stateFlowInternal(id).value as? CardAnimState.Ready)?.animation ?: return null
        var index = selectPosterFrame(animation.frameCount, animation.boxes, animation.labels)
        var box = animation.boxes.getOrNull(index) ?: FrameBox.Empty
        if (box.isEmpty) {
            // 标签指到了空帧（理论上不会）：退回第 0 帧的既有行为
            index = 0
            box = animation.boxes.firstOrNull() ?: return null
            if (box.isEmpty) return null
        }
        val bitmap = loadFrame(animation, index) ?: return null
        return CardAnimPoster(
            animation = animation,
            frameIndex = index,
            frameBox = box,
            bitmap = bitmap,
        )
    }

    private class PosterSegment(val label: String, val start: Int, val end: Int)

    /**
     * 为静态导出挑选动画的代表帧（[loadPoster] 用）。
     *
     * 普通动图从第 0 帧就是完整画面；超级武器的器灵与子弹动画不同，时间轴上带「出现」「出生」
     * 等召唤 / 等待前缀，第 0 帧往往只是登场光效或还没成形的远景，看不到需要的形象。按帧标签选帧：
     * 1. 有「待机」段且整段动画不只是待机循环时：待机是形态的稳定展示段——画面占到全片最大画面
     *    的一半以上（[PosterStandbyMinAreaRatio]）就取待机段中点；若待机只是远景小形态
     *    （如爆破专家、许愿精灵），改取「攻击 / 施法 / 射击」等后续主段落里画面最大的一帧。
     * 2. 没有「待机」但有「…爆炸」段（爆破专家按 4 条投掷路径切出的卡片）：取爆炸段里画面最大
     *    的一帧，而不是切片起点近乎空白的首帧。
     * 3. 其余情况（「开始」「动画」等普通子弹、整段待机循环、无标签动画）保持第 0 帧。
     *
     * 画面大小用每帧可见像素裁剪框（[FrameBox]）的面积近似。
     */
    internal fun selectPosterFrame(
        frameCount: Int,
        boxes: List<FrameBox>,
        labels: List<Pair<Int, String>>,
    ): Int {
        if (frameCount <= 0) return 0
        val sorted = labels.filter { it.first in 0 until frameCount }.sortedBy { it.first }
        if (sorted.isEmpty()) return 0
        val areas = FloatArray(frameCount) { index ->
            val box = boxes.getOrNull(index) ?: return@FloatArray 0f
            if (box.isEmpty) 0f else (box.right - box.left) * (box.bottom - box.top)
        }
        val maxArea = areas.maxOrNull() ?: 0f
        if (maxArea <= 0f) return 0
        val segments = ArrayList<PosterSegment>(sorted.size)
        for (i in sorted.indices) {
            val start = sorted[i].first
            val end = sorted.getOrNull(i + 1)?.first ?: frameCount
            if (end > start) segments.add(PosterSegment(sorted[i].second, start, end))
        }
        if (segments.isEmpty()) return 0

        fun peakIn(ranges: List<PosterSegment>): Int {
            var best = -1
            var bestArea = 0f
            for (segment in ranges) {
                for (frame in segment.start until segment.end) {
                    if (areas[frame] > bestArea) {
                        bestArea = areas[frame]
                        best = frame
                    }
                }
            }
            return best
        }

        fun middleNonEmpty(segment: PosterSegment): Int {
            val middle = (segment.start + segment.end) / 2
            if (areas[middle] > 0f) return middle
            val span = maxOf(middle - segment.start, segment.end - 1 - middle)
            for (offset in 1..span) {
                val left = middle - offset
                if (left >= segment.start && areas[left] > 0f) return left
                val right = middle + offset
                if (right < segment.end && areas[right] > 0f) return right
            }
            return middle
        }

        // 1. 待机段：整段只有待机（纯待机循环动画）时第 0 帧本来就是待机画面，保持原样
        val standby = segments.firstOrNull { it.label == PosterStandbyLabel }
        if (standby != null) {
            val standbyOnly = segments.size == 1 && standby.start == 0 && standby.end == frameCount
            if (!standbyOnly) {
                val standbyPeak = (standby.start until standby.end).maxOf { areas[it] }
                if (standbyPeak >= maxArea * PosterStandbyMinAreaRatio) return middleNonEmpty(standby)
                val main = segments.filter { it.label !in PosterPrefixLabels }
                val best = peakIn(main)
                if (best >= 0) return best
                return middleNonEmpty(standby)
            }
        }

        // 2. 「…爆炸」段：爆破专家的每张卡取爆炸段里画面最大的一帧
        val blast = segments.filter { it.label.endsWith(PosterBlastLabelSuffix) }
        if (blast.isNotEmpty()) {
            val best = peakIn(blast)
            if (best >= 0) return best
        }

        // 3. 其余动画保持第 0 帧
        return 0
    }

    /**
     * 释放指定形态已解码的帧内存缓存（详情页关闭时调用）。
     *
     * 只清内存里的解码帧，磁盘上的渲染结果保留，下次进入页面按需重新解码；
     * 同时递增换代计数，让还没解完的在途任务不再写回，避免刚释放又被填回。
     */
    fun release(formIds: Collection<String>) {
        for (raw in formIds) {
            val id = raw.trim()
            if (id.isEmpty()) continue
            releaseFrames(id)
        }
    }

    private fun releaseFrames(formId: String) {
        frameCacheGenerations.computeIfAbsent(formId) { AtomicLong() }.incrementAndGet()
        val animation = (states[formId]?.value as? CardAnimState.Ready)?.animation ?: return
        val prefix = "${animation.versionKey}#"
        synchronized(frameCacheLock) {
            for (index in 0 until animation.frameCount) {
                frameCache.remove(prefix + index)
            }
        }
    }

    // ==================== 缓存管理 ====================

    /** 统计磁盘上动图帧缓存的总字节数（设置页展示占用用）。 */
    suspend fun cacheSizeBytes(env: AppEnv): Long = withContext(Dispatchers.IO) {
        directorySize(File(env.cacheDir, CacheDirName))
    }

    /**
     * 清空全部动图帧缓存：取消在途任务并等它们退出，释放内存帧、把已就绪的状态落回不可用，
     * 最后删除磁盘目录。清完后再次查看会重新下载并生成。
     */
    suspend fun clearCache(env: AppEnv) {
        // 放到对象自己的 scope 里执行：调用方（设置页）退出时协程被取消也不会打断清盘。
        scope.async {
            val running = synchronized(jobLock) { jobs.values.toList() }
            running.forEach { it.cancel() }
            running.forEach { runCatching { it.join() } }
            for ((id, flow) in states) {
                // 递增换代计数，让还在途的解码结果不再写回内存缓存
                frameCacheGenerations.computeIfAbsent(id) { AtomicLong() }.incrementAndGet()
                if (flow.value !is CardAnimState.Unavailable) flow.value = CardAnimState.Unavailable
            }
            synchronized(frameCacheLock) { frameCache.evictAll() }
            failedFrames.clear()
            File(env.cacheDir, CacheDirName).deleteRecursively()
        }.await()
    }

    private fun directorySize(file: File): Long {
        if (!file.exists()) return 0L
        if (!file.isDirectory) return file.length()
        var total = 0L
        file.listFiles()?.forEach { total += directorySize(it) }
        return total
    }

    // ==================== 同步主流程 ====================

    private fun stateFlowInternal(formId: String): MutableStateFlow<CardAnimState> =
        states.computeIfAbsent(formId) { MutableStateFlow(CardAnimState.Loading) }

    private fun fallbackToUnavailable(flow: MutableStateFlow<CardAnimState>) {
        if (flow.value !is CardAnimState.Ready) flow.value = CardAnimState.Unavailable
    }

    private fun publishReady(flow: MutableStateFlow<CardAnimState>, animation: CardAnimation) {
        val current = flow.value
        if (current is CardAnimState.Ready) {
            if (current.animation.versionKey == animation.versionKey) return
            // 帧版本更新：原版本的帧不再使用，连同在途解码一起作废，避免继续占内存缓存
            releaseFrames(animation.formId)
        }
        flow.value = CardAnimState.Ready(animation)
    }

    private suspend fun syncForm(env: AppEnv, formId: String) {
        val flow = stateFlowInternal(formId)
        val rootDir = formDir(env, formId)
        val disk = withContext(Dispatchers.IO) { readDiskState(rootDir) }
        if (disk == null) {
            // 旧格式或已损坏的缓存读不出来：先清掉占磁盘的旧文件，再按新格式重新生成
            withContext(Dispatchers.IO) { clearUnreadableCache(rootDir) }
        }
        if (disk != null) {
            if (disk.legacySchema) {
                // schema 6 的缓存已确认不受新修复影响：顺手升级成当前格式，避免每次重复查清单
                withContext(Dispatchers.IO) {
                    runCatching { writeDiskState(rootDir, disk.copy(legacySchema = false)) }
                }
            }
            // 已有当前格式的缓存：先立即出图，再在后台检查 CDN 是否有更新
            publishReady(flow, disk.toAnimation(formId, rootDir))
            schedulePrune(env, formId, rootDir)
        }
        val url = swfUrl(formId)
        if (url == null) {
            if (disk == null) fallbackToUnavailable(flow)
            return
        }
        when (val result = fetchSwf(url, disk?.lastModified)) {
            FetchResult.NotModified -> {
                if (disk == null) fallbackToUnavailable(flow)
            }
            is FetchResult.Fetched -> handleFetched(env, flow, formId, rootDir, disk, result)
            FetchResult.Failed -> {
                env.log(Tag, "fetch $formId failed, cached=${disk != null}")
                if (disk == null) fallbackToUnavailable(flow)
            }
        }
    }

    private suspend fun handleFetched(
        env: AppEnv,
        flow: MutableStateFlow<CardAnimState>,
        formId: String,
        rootDir: File,
        disk: DiskState?,
        result: FetchResult.Fetched,
    ) {
        val body = result.body
        val hash = sha256Hex(body)
        if (disk != null && disk.sourceHash == hash) {
            // 源文件没变，只更新 Last-Modified（供下次 If-Modified-Since 使用）
            val updated = disk.copy(lastModified = result.lastModified)
            if (updated != disk) {
                withContext(Dispatchers.IO) { writeDiskState(rootDir, updated) }
            }
            return
        }
        if (!renderAndCommit(env, flow, formId, rootDir, body, result.lastModified)) {
            fallbackToUnavailable(flow)
        }
    }

    // ==================== 下载 ====================

    private sealed interface FetchResult {
        data object NotModified : FetchResult
        class Fetched(val body: ByteArray, val lastModified: String?) : FetchResult
        data object Failed : FetchResult
    }

    /**
     * 把 SWF id 与 SymbolClass 根角色名拼成子弹动图 id（格式见 [ShotIdPrefix]）。
     * [swfId] 可带 `0x` 前缀，[rootSymbol] 为简单类名或全名；
     * [frameStartLabel] / [frameEndLabel] 是根角色时间轴上的帧标签，用于只播放其中一段
     * （[frameStartLabel] 为 null 时忽略 [frameEndLabel]，播放整段）。
     */
    internal fun shotFormId(
        swfId: String,
        rootSymbol: String,
        frameStartLabel: String? = null,
        frameEndLabel: String? = null,
    ): String {
        val base = ShotIdPrefix + swfId.trim() + ":" + rootSymbol.trim()
        val start = frameStartLabel?.trim()?.takeIf { it.isNotEmpty() } ?: return base
        val end = frameEndLabel?.trim()?.takeIf { it.isNotEmpty() }
        return if (end != null) "$base#$start~$end" else "$base#$start"
    }

    /** 子弹动图 id 的解析结果：SWF 裸十六进制 id、按名选中的根角色与可选的帧标签区间。 */
    private class ShotSpec(
        val swfHexId: String,
        val rootSymbol: String,
        /** 起始帧标签（含该标签所在帧）；null 表示从根角色第一帧开始。 */
        val frameStartLabel: String? = null,
        /** 结束帧标签（不含该标签所在帧）；null 表示播到根角色片尾。 */
        val frameEndLabel: String? = null,
    )

    private fun shotSpec(formId: String): ShotSpec? {
        val trimmed = formId.trim()
        if (!trimmed.startsWith(ShotIdPrefix, ignoreCase = true)) return null
        val rest = trimmed.substring(ShotIdPrefix.length)
        val separator = rest.indexOf(':')
        if (separator <= 0 || separator >= rest.length - 1) return null
        val swfHex = swfHexId(rest.substring(0, separator)) ?: return null
        val body = rest.substring(separator + 1)
        val hash = body.indexOf('#')
        val symbol = (if (hash >= 0) body.substring(0, hash) else body).trim()
        if (symbol.isEmpty() || symbol.any { it == ':' || it == '#' || it.isWhitespace() }) return null
        if (hash < 0) return ShotSpec(swfHex, symbol)
        val rangeText = body.substring(hash + 1)
        val tilde = rangeText.indexOf('~')
        val startLabel = (if (tilde >= 0) rangeText.substring(0, tilde) else rangeText).trim()
        val endLabel = if (tilde >= 0) rangeText.substring(tilde + 1).trim() else null
        if (!isFrameLabelText(startLabel)) return null
        if (endLabel != null && !isFrameLabelText(endLabel)) return null
        return ShotSpec(swfHex, symbol, startLabel, endLabel)
    }

    /** 帧标签文本：非空且不含与 id 编码冲突的分隔符（`:` / `#` / `~`）与空白。 */
    private fun isFrameLabelText(label: String): Boolean =
        label.isNotEmpty() && label.none { it == ':' || it == '#' || it == '~' || it.isWhitespace() }

    /** 子弹动图实际要渲染的根时间轴帧区间 [firstFrame, endExclusive)。 */
    private class ShotClip(val firstFrame: Int, val endExclusive: Int)

    /**
     * 解析子弹动图的帧区间：未指定帧标签时取整段 [0, frameCount)；标签按根角色时间轴的
     * 帧标签定位（起始标签含其所在帧，结束标签不含其所在帧），标签不存在或区间为空返回 null。
     */
    private fun resolveShotClip(movie: SwfMovie, shot: ShotSpec?): ShotClip? {
        val total = movie.frameCount
        val startLabel = shot?.frameStartLabel ?: return ShotClip(0, total)
        val labels = movie.root?.labels ?: return null
        val first = labels.firstOrNull { it.second == startLabel }?.first ?: return null
        val endExclusive = shot.frameEndLabel?.let { endLabel ->
            labels.firstOrNull { it.second == endLabel }?.first ?: return null
        } ?: total
        if (first !in 0 until total || endExclusive !in (first + 1)..total) return null
        return ShotClip(first, endExclusive)
    }

    /** 形态 id → CDN 上的 SWF 地址；id 里的十六进制字母统一转大写。 */
    private fun swfUrl(formId: String): String? {
        val shot = shotSpec(formId)
        if (shot != null) return SwfUrlPrefix + "0x" + shot.swfHexId.uppercase() + ".swf"
        val raw = swfHexId(formId) ?: return null
        return SwfUrlPrefix + "0x" + raw.uppercase() + ".swf"
    }

    /** 形态 id 去掉可选前缀后的裸十六进制串（保持原大小写）；非法 id 返回 null。 */
    private fun swfHexId(formId: String): String? {
        val trimmed = formId.trim()
        val raw = when {
            trimmed.startsWith("0x", ignoreCase = true) -> trimmed.substring(2)
            trimmed.startsWith("x", ignoreCase = true) -> trimmed.substring(1)
            else -> trimmed
        }
        if (raw.isEmpty() || raw.length > 16 || raw.any { !it.isHexDigit() }) return null
        return raw
    }

    private fun Char.isHexDigit(): Boolean =
        this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'

    /**
     * 请求 SWF。CDN 对无 query 的地址会缓存十年，所以必须每次带随机 query 打回源站，
     * 再靠 `If-Modified-Since` 让源站回答 304 省下重复下载。
     */
    private suspend fun fetchSwf(url: String, ifModifiedSince: String?): FetchResult = withContext(Dispatchers.IO) {
        val separator = if (url.contains('?')) '&' else '?'
        val requestUrl = "$url${separator}t=${Random.nextInt(1, 1_000_000_000)}"
        var connection: HttpURLConnection? = null
        try {
            connection = (URI.create(requestUrl).toURL().openConnection() as HttpURLConnection).apply {
                connectTimeout = ConnectTimeoutMs
                readTimeout = ReadTimeoutMs
                requestMethod = "GET"
                instanceFollowRedirects = true
                useCaches = false
                setRequestProperty("Accept", "*/*")
                setRequestProperty("User-Agent", "Mozilla/5.0")
                if (!ifModifiedSince.isNullOrBlank()) {
                    setRequestProperty("If-Modified-Since", ifModifiedSince)
                }
            }
            when (connection.responseCode) {
                HttpURLConnection.HTTP_NOT_MODIFIED -> FetchResult.NotModified
                in 200..299 -> {
                    val body = connection.inputStream.use { it.readBytes() }
                    val lastModified = connection.getHeaderField("Last-Modified")?.takeIf { it.isNotBlank() }
                    FetchResult.Fetched(body, lastModified)
                }
                else -> FetchResult.Failed
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            FetchResult.Failed
        } finally {
            connection?.disconnect()
        }
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    // ==================== 渲染与写入 ====================

    private suspend fun renderAndCommit(
        env: AppEnv,
        flow: MutableStateFlow<CardAnimState>,
        formId: String,
        rootDir: File,
        source: ByteArray,
        lastModified: String?,
    ): Boolean {
        val versionName = withContext(Dispatchers.IO) { createVersionName(rootDir) }
        val versionDir = File(rootDir, versionName)
        val framesDir = File(versionDir, FramesDirName)
        var committed = false
        try {
            withContext(Dispatchers.IO) { framesDir.mkdirs() }
            val rendered = withContext(renderDispatcher) {
                renderFrames(source, framesDir, shotSpec(formId))
            } ?: return false
            val state = DiskState(
                lastModified = lastModified,
                sourceHash = sha256Hex(source),
                versionDirName = versionName,
                frameRate = rendered.frameRate,
                frameCount = rendered.boxes.size,
                canvasWidth = rendered.canvasWidth,
                canvasHeight = rendered.canvasHeight,
                features = rendered.features,
                appliedFixes = RenderFix.Current,
                boxes = rendered.boxes,
                labels = rendered.labels,
            )
            withContext(Dispatchers.IO) { writeDiskState(rootDir, state) }
            committed = true
            publishReady(flow, state.toAnimation(formId, rootDir))
            schedulePrune(env, formId, rootDir)
            return true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            env.log(Tag, "render $formId failed: ${e.message}")
            return false
        } finally {
            if (!committed) {
                // 未提交的版本目录（半成品帧）在后台清掉，不占调用线程
                scope.launch { runCatching { versionDir.deleteRecursively() } }
            }
        }
    }

    private suspend fun renderFrames(
        source: ByteArray,
        framesDir: File,
        shot: ShotSpec? = null,
    ): RenderedFrames? {
        // 子弹按 SymbolClass 指定根角色解析，防御卡按后缀打分自动挑根
        val movie = SwfParser.parse(source, rootClassName = shot?.rootSymbol)
        if (movie.frameCount !in 1..MaxFrameCount) return null
        // 子弹可按帧标签只取一段（如爆破专家的 4 条投掷路径共用一条 128 帧时间轴），
        // 输出帧与缓存只覆盖这一段，画布包围盒也只按本段统计
        val clip = resolveShotClip(movie, shot) ?: return null
        val frameCount = clip.endExclusive - clip.firstFrame
        if (frameCount !in 1..MaxFrameCount) return null
        // 子弹动图保留本次渲染区间内的帧标签（换算成 clip 内相对帧号），导出海报帧时按标签挑代表帧；
        // 防御卡不导静态海报帧，不存标签
        val clipLabels = if (shot != null) {
            movie.root?.labels.orEmpty()
                .filter { it.first in clip.firstFrame until clip.endExclusive }
                .map { (frame, label) -> (frame - clip.firstFrame) to label }
        } else {
            emptyList()
        }
        val renderer = SwfMovieRenderer(movie)
        val features = swfRenderFixes(movie)
        val frameRate = movie.frameRate.takeIf { it.isFinite() && it in MinFrameRate..MaxFrameRate }
            ?: DefaultFrameRate

        // 1. 全局统一变换：以本段动画所有帧的几何包围盒（含描边、滤镜外扩）为基准，
        // 取对所有帧都相同的缩放与原点，保证帧与帧之间逐像素对齐、不发生错位。
        val scene = renderer.computeSceneBounds(clip.firstFrame, clip.endExclusive) ?: return null
        if (!scene.width.isFinite() || !scene.height.isFinite() || scene.width <= 0f || scene.height <= 0f) return null
        val sceneArea = scene.width.toDouble() * scene.height.toDouble()
        if (!sceneArea.isFinite() || sceneArea <= 0.0) return null
        // 子弹固定按 400% 原生像素（0.2 px/twip）渲染；防御卡按目标尺寸与面积上限自适应
        var scale = if (shot != null) {
            ShotOutputPxPerTwip
        } else {
            min(
                TargetOutputDimPx / max(scene.width, scene.height),
                sqrt(MaxOutputArea.toDouble() / sceneArea).toFloat(),
            )
        }
        scale = min(scale, MaxOutputPxPerTwip)
        if (!scale.isFinite() || scale <= 0f) return null
        var width = 0
        var height = 0
        var attempts = 0
        while (true) {
            width = ceil(scene.width * scale + CanvasPaddingPx * 2f).toInt()
            height = ceil(scene.height * scale + CanvasPaddingPx * 2f).toInt()
            if (width <= 0 || height <= 0) return null
            if (fitsOutputCanvas(width, height)) break
            if (++attempts > 8) return null
            val dimFactor = min(
                MaxOutputDim.toFloat() / max(width, height),
                sqrt(MaxOutputArea.toDouble() / (width.toLong() * height)).toFloat(),
            )
            scale *= min(0.95f, dimFactor)
            if (!scale.isFinite() || scale <= 0f) return null
        }
        val baseTx = CanvasPaddingPx - scene.xMin * scale
        val baseTy = CanvasPaddingPx - scene.yMin * scale
        if (!baseTx.isFinite() || !baseTy.isFinite()) return null
        val base = SwfMatrix(a = scale, d = scale, tx = baseTx, ty = baseTy)

        // 2. 逐帧用同一变换渲染，按实际可见像素（alpha > 0）裁剪保存，并记录在公共画布里的位置。
        //    帧与帧之间互不依赖：按 worker 数并行渲染，每个 worker 持有独立的渲染器实例
        //    （形状/位图/画刷缓存互不共享），并复用同一组离屏画布与像素缓冲，各自写不同的帧文件。
        if (!framesDir.isDirectory && !framesDir.mkdirs()) return null
        val crops = arrayOfNulls<PixelBox>(frameCount)
        val workerCount = min(frameCount, renderWorkers)
        if (workerCount <= 1) {
            val bitmap = ImageBitmap(width, height)
            val pixels = IntArray(width * height)
            for (frame in 0 until frameCount) {
                currentCoroutineContext().ensureActive()
                renderer.renderFrameInto(clip.firstFrame + frame, width, height, base, bitmap, pixels)
                crops[frame] = cropAndWriteFrame(pixels, width, height, frame, framesDir)
            }
        } else {
            val nextFrame = AtomicInteger(0)
            coroutineScope {
                val jobs = ArrayList<Deferred<Unit>>(workerCount)
                for (worker in 0 until workerCount) {
                    // 主渲染器已经算过场景包围盒并缓存了快照，交给 0 号 worker 复用
                    val workerRenderer = if (worker == 0) renderer else SwfMovieRenderer(movie)
                    jobs.add(
                        async(renderWorkerDispatcher) {
                            val bitmap = ImageBitmap(width, height)
                            val pixels = IntArray(width * height)
                            while (true) {
                                val frame = nextFrame.getAndIncrement()
                                if (frame >= frameCount) break
                                currentCoroutineContext().ensureActive()
                                workerRenderer.renderFrameInto(clip.firstFrame + frame, width, height, base, bitmap, pixels)
                                crops[frame] = cropAndWriteFrame(pixels, width, height, frame, framesDir)
                            }
                        },
                    )
                }
                jobs.awaitAll()
            }
        }

        // 3. 公共画布取所有帧可见区域的并集：帧坐标全部相对这块公共画布归一化
        var unionLeft = Int.MAX_VALUE
        var unionTop = Int.MAX_VALUE
        var unionRight = -1
        var unionBottom = -1
        for (box in crops) {
            if (box == null) continue
            if (box.left < unionLeft) unionLeft = box.left
            if (box.top < unionTop) unionTop = box.top
            if (box.right > unionRight) unionRight = box.right
            if (box.bottom > unionBottom) unionBottom = box.bottom
        }
        if (unionRight <= unionLeft || unionBottom <= unionTop) return null
        val unionWidth = unionRight - unionLeft
        val unionHeight = unionBottom - unionTop
        val boxes = ArrayList<FrameBox>(frameCount)
        for (box in crops) {
            if (box == null) {
                boxes.add(FrameBox.Empty)
                continue
            }
            boxes.add(
                FrameBox(
                    left = (box.left - unionLeft).toFloat() / unionWidth,
                    top = (box.top - unionTop).toFloat() / unionHeight,
                    right = (box.right - unionLeft).toFloat() / unionWidth,
                    bottom = (box.bottom - unionTop).toFloat() / unionHeight,
                ),
            )
        }
        return RenderedFrames(frameRate, unionWidth, unionHeight, features, boxes, clipLabels)
    }

    private fun fitsOutputCanvas(width: Int, height: Int): Boolean =
        width in 1..MaxOutputDim && height in 1..MaxOutputDim && width.toLong() * height <= MaxOutputArea

    /** 把一帧像素按实际可见范围（alpha > 阈值）裁剪并写成 PNG，返回裁剪框；空帧返回 null。 */
    private fun cropAndWriteFrame(
        pixels: IntArray,
        width: Int,
        height: Int,
        frame: Int,
        framesDir: File,
    ): PixelBox? {
        val box = alphaBBox(pixels, width, height, CropAlphaThreshold) ?: return null
        val cropWidth = box.right - box.left
        val cropHeight = box.bottom - box.top
        val cropped = IntArray(cropWidth * cropHeight)
        for (row in 0 until cropHeight) {
            System.arraycopy(
                pixels,
                (box.top + row) * width + box.left,
                cropped,
                row * cropWidth,
                cropWidth,
            )
        }
        // 帧图用有损 WebP 存盘：体积约为无滤波 PNG 的 1/6；编码失败时回退 PNG 字节
        // （解码器按内容识别格式，与扩展名无关）。
        val encoded = encoder.encodeWebpArgb(cropWidth, cropHeight, cropped, FrameWebpQuality)
            ?: PngEncoder.encodeArgb(cropWidth, cropHeight, cropped)
        File(framesDir, frameFileName(frame)).writeBytes(encoded)
        return box
    }

    private fun frameFileName(index: Int): String = FrameFilePrefix + index.toString().padStart(3, '0') + ".webp"

    // ==================== 像素范围工具 ====================

    /** [right] / [bottom] 为开区间（最大可见像素 + 1）。 */
    private class PixelBox(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
    )

    private fun alphaBBox(argb: IntArray, width: Int, height: Int, threshold: Int): PixelBox? {
        var minX = Int.MAX_VALUE
        var minY = Int.MAX_VALUE
        var maxX = -1
        var maxY = -1
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val alpha = argb[row + x] ushr 24
                if (alpha > threshold) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX < 0) return null
        return PixelBox(minX, minY, maxX + 1, maxY + 1)
    }

    // ==================== 磁盘缓存 ====================

    private data class DiskState(
        val lastModified: String?,
        val sourceHash: String,
        val versionDirName: String,
        val frameRate: Float,
        val frameCount: Int,
        val canvasWidth: Int,
        val canvasHeight: Int,
        /** 该 SWF 涉及的渲染修复位，见 [RenderFix]。 */
        val features: Int,
        /** 生成这份缓存时渲染器已包含的修复位。 */
        val appliedFixes: Int,
        /** 读自 schema 6 的旧缓存：确认不受新修复影响后可升级成当前格式。 */
        val legacySchema: Boolean = false,
        val boxes: List<FrameBox>,
        /** clip 内帧标签（帧号相对 clip 起点）；旧缓存没有该字段，读出来为空。 */
        val labels: List<Pair<Int, String>> = emptyList(),
        /** 读出的 state 是否来自带标签字段的新格式（写盘时总为 true，读盘时旧缓存为 false）。 */
        val hasLabels: Boolean = false,
    ) {
        fun toAnimation(formId: String, rootDir: File): CardAnimation = CardAnimation(
            formId = formId,
            versionKey = "$formId/$versionDirName",
            versionDirName = versionDirName,
            framesDir = File(File(rootDir, versionDirName), FramesDirName),
            frameRate = frameRate,
            canvasWidth = canvasWidth,
            canvasHeight = canvasHeight,
            boxes = boxes,
            labels = labels,
        )
    }

    private class RenderedFrames(
        val frameRate: Float,
        val canvasWidth: Int,
        val canvasHeight: Int,
        val features: Int,
        val boxes: List<FrameBox>,
        val labels: List<Pair<Int, String>>,
    )

    private fun formDirName(formId: String): String = formId.lowercase().map { ch ->
        if (ch.isLetterOrDigit() || ch == '_' || ch == '-') ch else '_'
    }.joinToString("").ifEmpty { "_" }

    private fun formDir(env: AppEnv, formId: String): File =
        File(File(env.cacheDir, CacheDirName), formDirName(formId))

    /** 删除 [rootDir] 下当前格式读不出来的旧格式目录与 state（格式升级或缓存损坏时）。 */
    private fun clearUnreadableCache(rootDir: File) {
        rootDir.listFiles { f -> f.isDirectory && f.name.startsWith(VersionDirPrefix) }
            ?.forEach { it.deleteRecursively() }
        File(rootDir, StateFileName).delete()
    }

    private fun createVersionName(rootDir: File): String {
        val base = System.currentTimeMillis()
        var candidate = "$VersionDirPrefix$base"
        var suffix = 1
        while (File(rootDir, candidate).exists()) {
            candidate = "${VersionDirPrefix}${base}_$suffix"
            suffix++
        }
        return candidate
    }

    private fun writeDiskState(rootDir: File, state: DiskState) {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { data ->
            data.writeInt(StateMagic)
            data.writeInt(StateSchema)
            val lastModified = state.lastModified
            data.writeBoolean(lastModified != null)
            if (lastModified != null) data.writeUTF(lastModified)
            data.writeUTF(state.sourceHash)
            data.writeUTF(state.versionDirName)
            data.writeFloat(state.frameRate)
            data.writeInt(state.frameCount)
            data.writeInt(state.canvasWidth)
            data.writeInt(state.canvasHeight)
            data.writeInt(state.features)
            data.writeInt(state.appliedFixes)
            for (box in state.boxes) {
                data.writeFloat(box.left)
                data.writeFloat(box.top)
                data.writeFloat(box.right)
                data.writeFloat(box.bottom)
            }
            // 帧标签追加在 boxes 之后：旧版本读到 boxes 为止看不到这段，新版本按剩余字节判断有无
            data.writeBoolean(true)
            data.writeInt(state.labels.size)
            for ((frame, label) in state.labels) {
                data.writeInt(frame)
                data.writeUTF(label)
            }
        }
        rootDir.mkdirs()
        val target = File(rootDir, StateFileName)
        val temp = File(rootDir, "$StateFileName.tmp")
        try {
            temp.writeBytes(buffer.toByteArray())
            moveFile(temp, target)
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    private fun moveFile(source: File, target: File) {
        try {
            Files.move(
                source.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } catch (_: IOException) {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun readDiskState(rootDir: File): DiskState? {
        val file = File(rootDir, StateFileName)
        if (!file.isFile) return null
        return try {
            DataInputStream(BufferedInputStream(file.inputStream())).use { data ->
                if (data.readInt() != StateMagic) return null
                val schema = data.readInt()
                if (schema != StateSchema && schema != LegacySchema) return null
                val lastModified = if (data.readBoolean()) data.readUTF() else null
                val sourceHash = data.readUTF()
                val versionDirName = data.readUTF()
                val frameRate = data.readFloat()
                val frameCount = data.readInt()
                val canvasWidth = data.readInt()
                val canvasHeight = data.readInt()
                val features: Int
                val appliedFixes: Int
                if (schema == StateSchema) {
                    features = data.readInt()
                    appliedFixes = data.readInt()
                    // schema 7 早期缓存未合成 ReplaceEffectMovie 效果精灵：按形态清单一次性重建
                    val id = swfHexId(rootDir.name)?.lowercase()
                    if (id != null && id in LegacyEffectMovieHexIds && (features and RenderFix.EffectMovie) == 0) return null
                    // schema 7 早期缓存未合成 BacksideMovie 背层精灵：按护罩类形态清单一次性重建
                    if (id != null && id in LegacyBacksideMovieHexIds && (features and RenderFix.BacksideMovie) == 0) return null
                    // schema 7 早期缓存带背层渲染：处女座精灵不转形态改为去掉背层只画主体
                    if (id != null && id in LegacyDropBacksideHexIds && (features and RenderFix.DropBackside) == 0) return null
                    // 含当前渲染器不认识的修复位：缓存来自更新的版本，保守重建
                    if ((features and RenderFix.Current.inv()) != 0) return null
                    // 涉及这份缓存生成时尚未应用的修复：重建
                    if ((features and appliedFixes.inv()) != 0) return null
                } else {
                    // schema 6 旧缓存没有修复位：只有确认 SWF 不含 format 3 位图、也不属于缺效果 / 背层 / 去掉背层的形态能沿用
                    val id = swfHexId(rootDir.name)?.lowercase()
                    if (id != null && (id in LegacyPaletteHexIds || id in LegacyEffectMovieHexIds ||
                            id in LegacyBacksideMovieHexIds || id in LegacyDropBacksideHexIds)) return null
                    features = 0
                    appliedFixes = RenderFix.Current
                }
                if (!isSafeDirName(versionDirName)) return null
                if (sourceHash.isEmpty()) return null
                if (frameCount !in 1..MaxFrameCount) return null
                if (!frameRate.isFinite() || frameRate !in MinFrameRate..MaxFrameRate) return null
                if (canvasWidth !in 1..MaxOutputDim || canvasHeight !in 1..MaxOutputDim) return null
                if (canvasWidth.toLong() * canvasHeight > MaxOutputArea) return null
                val boxes = ArrayList<FrameBox>(frameCount)
                repeat(frameCount) {
                    val box = FrameBox(data.readFloat(), data.readFloat(), data.readFloat(), data.readFloat())
                    if (!box.isFinite()) return null
                    if (!box.isEmpty && (box.left < -FrameBoxEpsilon || box.top < -FrameBoxEpsilon ||
                            box.right > 1f + FrameBoxEpsilon || box.bottom > 1f + FrameBoxEpsilon)
                    ) {
                        return null
                    }
                    boxes.add(box)
                }
                // boxes 之后是否有帧标签字段：旧缓存没有这段，读不到时按空处理
                val hasLabels = data.available() > 0 && data.readBoolean()
                val labels: List<Pair<Int, String>> = if (hasLabels) {
                    val count = data.readInt()
                    if (count !in 0..frameCount * 4) return null
                    ArrayList<Pair<Int, String>>(count).also { list ->
                        repeat(count) {
                            val frame = data.readInt()
                            val label = data.readUTF()
                            if (frame !in 0 until frameCount) return null
                            list.add(frame to label)
                        }
                    }
                } else {
                    emptyList()
                }
                // 旧 shot 缓存（武器外显动图）没有帧标签：返回 null 让该目录重建一次补上标签，
                // 导出海报帧才能按「待机 / …爆炸」等标签挑帧；防御卡的旧缓存照旧沿用
                if (!hasLabels && rootDir.name.startsWith(ShotCacheDirPrefix)) return null
                val framesDir = File(File(rootDir, versionDirName), FramesDirName)
                if (!framesDir.isDirectory) return null
                for (index in 0 until frameCount) {
                    if (!boxes[index].isEmpty && !File(framesDir, frameFileName(index)).isFile) return null
                }
                DiskState(
                    lastModified = lastModified?.takeIf { it.isNotBlank() },
                    sourceHash = sourceHash,
                    versionDirName = versionDirName,
                    frameRate = frameRate,
                    frameCount = frameCount,
                    canvasWidth = canvasWidth,
                    canvasHeight = canvasHeight,
                    features = features,
                    appliedFixes = appliedFixes,
                    legacySchema = schema != StateSchema,
                    boxes = boxes,
                    labels = labels,
                    hasLabels = hasLabels,
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun isSafeDirName(name: String): Boolean =
        name.isNotEmpty() && name != "." && name != ".." && SafeDirName.matches(name)

    /** 延迟清理残留版本目录：等界面切到新版本后再删，避免正在显示的帧文件被提前删掉。 */
    private fun schedulePrune(env: AppEnv, formId: String, rootDir: File) {
        scope.launch {
            delay(OldVersionDeleteDelayMs)
            val active = (stateFlowInternal(formId).value as? CardAnimState.Ready)?.animation?.versionDirName
            val keep = active ?: readDiskState(rootDir)?.versionDirName ?: return@launch
            val versions = rootDir.listFiles { f -> f.isDirectory && f.name.startsWith(VersionDirPrefix) } ?: return@launch
            for (dir in versions) {
                if (dir.name == keep) continue
                if (!dir.deleteRecursively()) {
                    env.log(Tag, "delete old version ${dir.name} failed for $formId")
                }
            }
            val temp = File(rootDir, "$StateFileName.tmp")
            if (temp.exists()) temp.delete()
        }
    }

    /**
     * 首次使用动图时清理无法读取的旧格式缓存：格式或 [StateSchema] 变化后旧缓存读不出来，
     * 若等各自重新打开再删，未访问的形态会一直占着磁盘。这里统一扫一遍；本次 ensure 的形态
     * 除外（它会在 syncForm 里自行清掉旧文件并重新生成），正在加载中的形态目录也跳过。
     */
    private fun pruneLegacyCacheOnce(env: AppEnv, activeDirName: String) {
        if (!legacyPruneStarted.compareAndSet(false, true)) return
        scope.launch {
            val root = File(env.cacheDir, CacheDirName)
            val dirs = root.listFiles { f -> f.isDirectory } ?: return@launch
            for (dir in dirs) {
                if (dir.name == activeDirName) continue
                if (dirNameBusy(dir.name)) continue
                if (readDiskState(dir) != null) continue
                runCatching { dir.deleteRecursively() }
            }
        }
    }

    private fun dirNameBusy(dirName: String): Boolean = synchronized(jobLock) {
        jobs.keys.any { formDirName(it) == dirName }
    }

    private fun frameKey(animation: CardAnimation, index: Int): String = "${animation.versionKey}#$index"
}
