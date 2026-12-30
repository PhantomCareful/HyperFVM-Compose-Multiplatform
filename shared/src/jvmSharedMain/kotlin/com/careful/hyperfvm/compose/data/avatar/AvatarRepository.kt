package com.careful.hyperfvm.compose.data.avatar

import com.careful.hyperfvm.compose.data.catalog.CatalogSex
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

/** 试衣间的加载状态。 */
sealed interface AvatarState {

    /** 饰品清单就位：[items] 是全途径可获得、7 个槽位里的全部可穿戴饰品，按 id 排序。 */
    data class Ready(val items: List<AvatarItem>) : AvatarState

    /** 配置包不可用或配置里没有可穿戴饰品：[message] 直接展示给用户。 */
    data class Missing(val message: String) : AvatarState
}

/**
 * 试衣间的数据源：`card_desc.xml` 里的全部可穿戴饰品与它们的预览图。
 *
 * 配置只读官方包 `config.data`（与合集页同一来源），不打进 App 数据包：
 * 0x14 段里槽位编码属于帽子 / 眼镜 / 头发 / 脸饰 / 衣服 / 眼睛 / 翅膀的道具全部收录，
 * 因此通过活动、成就等途径获得、商城里买不到的饰品也能试穿。
 *
 * 解析结果按来源标记落盘（[AvatarCache]）：后续启动读盘命中，不再重新解析；
 * 只有换包后的第一次真解析登记到 [DataIndexBuilding]，与道具表、合集共用
 * 仪表盘顶部的「正在构建数据索引」卡。启动预热与主界面刷新都会调 [warmUp]。
 *
 * 头像合成用道具 CDN 的 0x14 原图（与底图同尺寸 142×184，直接叠画不放大失真），
 * 按需单张下载到 `filesDir/avatar/images`，不整批预下载；列表与详情里的饰品缩略图
 * 用 0x24 档 70×70 方图，走合集共用的取图缓存（见 `CatalogRepository`），解码见 `CatalogImages`。
 */
object AvatarRepository {

    private const val FileName = "card_desc.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "avatar"

    /** 解析循环的进度上报间隔（扫过的条目数）：5 MB 的表大约报十几次。 */
    private const val ParseProgressInterval = 500

    /** 解析循环每这么多条让出一次 CPU：换包 / 退出时能及时取消，也不长时间占满线程。 */
    private const val ParseYieldInterval = 2_000

    private const val ImageUrlBase = "https://cdn-qq-ms.123u.com/cdn.qq.123u.com/images"

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 30_000

    /** 图片按需下载的并发：一次最多同时刷出几个槽位的图，各自不互相抢 IO。 */
    private const val ImageConcurrency = 6

    /** 配置包不可用时的默认提示。 */
    const val DefaultMissingTips = "没有找到饰品配置，请检查网络后重试"

    /** 解析不出任何饰品时的提示。 */
    const val ParseFailedTips = "饰品数据解析失败，请稍后重试"

    /**
     * 排除集：默认 / 隐藏款，游戏内不可获得或只是占位。
     *
     * 0x14204010 是男性初始皮肤（无发无衣的底模），其余是试衣间里画不出来的占位条目。
     */
    private val ExcludedIds = setOf(
        "0x14204010",
        "0x14402b10",
        "0x14600110",
        "0x14600120",
        "0x14500010",
    )

    private val ItemTagRegex = Regex("""<item\b[^>]*>""")
    private val AttrRegex = Regex("(\\w+)=\"([^\"]*)\"")

    /** 上一次读取的结果：试衣间与衣橱共用一份，来源变了重新读。 */
    @Volatile
    private var cache: AvatarState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val mutex = Mutex()

    /** 按需下载共用的调度器：受同一个并发上限约束，进页面刷图不会把 IO 占满。 */
    private val ImageDispatcher = Dispatchers.IO.limitedParallelism(ImageConcurrency)

    /** 单张按需下载的去重表：同一张图只下一次（衣橱详情会与试衣间同时引用同一件）。 */
    private val pendingImageJobs = ConcurrentHashMap<String, Deferred<Unit>>()

    private val imageScope = CoroutineScope(SupervisorJob() + ImageDispatcher)

    fun cached(): AvatarState? = cache

    /** 预览图落盘路径：`filesDir/avatar/images/<id>.png`。 */
    fun imageFile(env: AppEnv, id: String): File = File(env.filesDir, "avatar/images/$id.png")

    /**
     * 读并解析饰品清单，结果同时写进 [cache]。
     *
     * 先只算来源标记：包没换时直接返回上次的解析结果，不读正文；再依次看
     * 磁盘缓存与真解析。包加载失败时把原因带进 [AvatarState.Missing]，
     * 界面据此给错误与重试入口。
     */
    suspend fun load(env: AppEnv): AvatarState = withContext(Dispatchers.IO) {
        val packageState = ConfigPackageRepository.load(env)
        if (packageState !is ConfigPackageState.Ready) {
            val message = (packageState as? ConfigPackageState.Failed)?.message?.takeIf { it.isNotBlank() }
                ?: DefaultMissingTips
            return@withContext AvatarState.Missing(message).also {
                cache = it
                cacheStamp = null
            }
        }
        GameConfigSource.stamp(packageState, FileName)?.let { stamp ->
            cache?.let { if (cacheStamp == stamp) return@withContext it }
        }
        resolve(env, packageState)
    }

    /**
     * 启动预热：按已就绪的包把饰品清单解析好，进页面直接读内存。
     *
     * 数据包就绪后的后台准备与主界面刷新都会带上这一步；只读手里的包，不联网。
     * 读盘命中（来源没换、磁盘缓存还能用）不算重建，不登记任务、不弹进度卡。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) {
        withContext(Dispatchers.IO) {
            GameConfigSource.stamp(packageState, FileName)?.let { stamp ->
                cache?.let { if (cacheStamp == stamp) return@withContext }
            }
            resolve(env, packageState)
        }
    }

    /**
     * 用一份已就绪的包解析：内存 / 读盘命中直接返回，真解析才登记重建任务。
     *
     * 磁盘缓存按来源标记校验（[AvatarCache]）；只有解析成功才落盘，
     * 失败按来源标记缓存到内存，换包后才会重读。
     */
    private suspend fun resolve(env: AppEnv, packageState: ConfigPackageState.Ready): AvatarState =
        mutex.withLock {
            val stamp = GameConfigSource.stamp(packageState, FileName)
                ?: return@withLock AvatarState.Missing(DefaultMissingTips).also {
                    cache = it
                    cacheStamp = null
                }
            cache?.let { if (cacheStamp == stamp) return@withLock it }
            AvatarCache.read(env, stamp)?.let { items ->
                return@withLock AvatarState.Ready(items).also {
                    cache = it
                    cacheStamp = stamp
                }
            }
            val body = GameConfigSource.read(packageState, FileName)?.body
                ?: return@withLock AvatarState.Missing(DefaultMissingTips)
            val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(body.length))
            val state = try {
                val items = IndexParse.run { parse(body) { build.progress(it) } }
                if (items.isEmpty()) {
                    AvatarState.Missing(ParseFailedTips)
                } else {
                    AvatarCache.write(env, stamp, items)
                    AvatarState.Ready(items)
                }
            } finally {
                build.finish()
            }
            cache = state
            cacheStamp = stamp
            state
        }

    /**
     * 解析 card_desc.xml 里的可穿戴饰品。
     *
     * 口径：0x14 段道具、排除 [ExcludedIds]、name 非空；槽位取 id 第 20~23 位的编码，
     * 性别取 id 第 4~7 位（1 男 / 2 女），不在 7 个槽位或性别编码之外的条目一律跳过。
     * 同名重复条目按 id 去重（后出现覆盖先出现），最终按 id 排序。
     *
     * [onProgress] 按已扫过的字符位置报进度（0..1）：整表 5 MB，扫完整份才算解析完。
     */
    internal suspend fun parse(body: String, onProgress: (Float) -> Unit = {}): List<AvatarItem> {
        val items = LinkedHashMap<String, AvatarItem>()
        val length = body.length.coerceAtLeast(1)
        var scanned = 0
        for (match in ItemTagRegex.findAll(body)) {
            if (scanned % ParseYieldInterval == 0) yield()
            if (scanned++ % ParseProgressInterval == 0) {
                onProgress(match.range.last.toFloat() / length)
            }
            val attrs = parseAttrs(match.value)
            val id = attrs["id"]?.trim()?.lowercase() ?: continue
            if (!id.startsWith("0x14") || id in ExcludedIds) continue
            val name = attrs["name"]?.trim().orEmpty()
            if (name.isEmpty()) continue
            val value = id.removePrefix("0x").toLongOrNull(16) ?: continue
            val slot = AvatarSlot.fromNibble(((value shr 20) and 0xF).toInt()) ?: continue
            val sex = when (((value shr 4) and 0xF).toInt()) {
                1 -> CatalogSex.Male
                2 -> CatalogSex.Female
                else -> continue
            }
            val normalized = "x" + id.removePrefix("0x")
            items[normalized] = AvatarItem(id = normalized, name = name, slot = slot, sex = sex)
        }
        onProgress(1f)
        return items.values.sortedBy { it.id }
    }

    private fun parseAttrs(tag: String): Map<String, String> =
        AttrRegex.findAll(tag).associate { it.groupValues[1] to it.groupValues[2] }

    /**
     * 按需确保一张饰品预览图落盘。
     *
     * 本地已有就直接返回；下载失败不抛异常——界面按没有图标展示，不弹错误。
     * 同一张图的并发请求由 [pendingImageJobs] 去重，只下一次。
     */
    suspend fun ensureImage(env: AppEnv, id: String) {
        val target = imageFile(env, id)
        if (target.isFile) return
        pendingImageJobs.computeIfAbsent(id) { key ->
            imageScope.async {
                try {
                    if (!target.isFile) {
                        try {
                            downloadToFile(imageUrl(id), target)
                        } catch (_: Exception) {
                            // 下载失败不抛异常：界面按没有图标展示，不弹错误。
                        }
                    }
                } finally {
                    pendingImageJobs.remove(key)
                }
            }
        }.await()
    }

    /** 头像合成固定取 0x14 原图：0x24 档是 70×70 小方图，叠画进头像会糊。 */
    private fun imageUrl(id: String): String {
        val rid = id.removePrefix("x")
        require(rid.length >= 2) { "非法的道具 id：$id" }
        return "$ImageUrlBase/${rid[0]}/${rid[1]}/0x$rid.png"
    }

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
