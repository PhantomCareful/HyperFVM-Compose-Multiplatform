package com.careful.hyperfvm.compose.data.announcement

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * 官方账号「美食大战老鼠官方」的数据仓库：图文动态流与搜索、投稿视频分页与搜索、视频详情与播放地址。
 *
 * 列表第一页的原始 JSON 落在 `cacheDir/official/`（与公告正文的 `announcement/` 分开，
 * 互不干扰）：进页面先拿缓存上屏，再静默刷新；加载更多只留在内存里。
 * 投稿视频按排序方式各存一份缓存（按时间 `videos-pubdate`、按播放量 `videos-click`），
 * 视频详情同样落盘，同一支视频再看直接读本地；播放地址带时效，内存里只留 5 分钟。
 *
 * 搜索（图文动态 / 投稿视频）直接调空间搜索接口，在账号发表的全部内容里按键词查找；
 * 搜索结果不落盘，只在内存里保留最近一次关键词的分页状态（换词即作废）。
 */
object OfficialRepository {

    private const val JsonSuffix = ".json"
    private const val DynamicsCacheName = "dynamics-first"

    /** 动态流一页可能没有 opus（全是视频等），加载更多最多连翻这么多页去凑内容。 */
    private const val MaxSkipPages = 4

    private const val PlayInfoTtlMillis = 5 * 60 * 1000L

    /** 动态列表的内存态：当前已合并的条目 + 下一页 offset。 */
    private data class DynamicsState(
        val feed: OfficialFeed<OfficialOpus>,
        val nextOffset: String?,
    )

    /** 视频列表的内存态：当前已合并的条目 + 下一页页码 + 所属排序。 */
    private data class VideosState(
        val feed: OfficialFeed<OfficialVideo>,
        val nextPage: Int,
        val order: OfficialVideoOrder,
    )

    /**
     * 动态搜索的内存态：当前关键词、已合并的条目，以及下一页的 page / offset 游标。
     * 搜索接口同时按 page（递增页码）与 offset（上一页返回的游标）翻页。
     */
    private data class DynamicsSearchState(
        val keyword: String,
        val feed: OfficialFeed<OfficialOpus>,
        val nextPage: Int,
        val nextOffset: String?,
    )

    /** 视频搜索的内存态：带关键词校验，换词后自动作废；两种排序各存一份。 */
    private data class VideoSearchState(
        val keyword: String,
        val feed: OfficialFeed<OfficialVideo>,
        val nextPage: Int,
    )

    private data class CachedPlayInfo(val info: OfficialPlayInfo, val expiresAt: Long)

    @Volatile
    private var dynamicsState: DynamicsState? = null

    /** 两种排序各记一份内存态，切换排序时来回不用重拉已翻过的页。 */
    private val videosStates = ConcurrentHashMap<OfficialVideoOrder, VideosState>()

    @Volatile
    private var dynamicsSearchState: DynamicsSearchState? = null

    /** 视频搜索按排序各记一份内存态。 */
    private val videoSearchStates = ConcurrentHashMap<OfficialVideoOrder, VideoSearchState>()

    private val videoDetails = ConcurrentHashMap<String, OfficialVideoDetail>()

    private val playInfos = ConcurrentHashMap<String, CachedPlayInfo>()

    /** 只读本地（内存 → 磁盘）的首页图文动态，不发起网络请求；没有缓存时返回 null。 */
    suspend fun cachedDynamics(env: AppEnv): OfficialFeed<OfficialOpus>? = withContext(Dispatchers.IO) {
        dynamicsState?.feed?.let { return@withContext it }
        val page = readJsonCache(env, DynamicsCacheName, OfficialAccountApi::parseDynamics)
            ?: return@withContext null
        val state = DynamicsState(
            feed = OfficialFeed(entries = page.items, hasMore = page.hasMore),
            nextOffset = page.nextOffset,
        )
        dynamicsState = state
        state.feed
    }

    /**
     * 加载图文动态首页。[refresh] 为 false 时优先本地缓存；
     * 为 true 时跳过缓存重新请求（页面进入时的静默刷新与下拉刷新都走这里）。
     */
    suspend fun loadDynamics(env: AppEnv, refresh: Boolean = false): OfficialFeed<OfficialOpus> =
        withContext(Dispatchers.IO) {
            if (!refresh) cachedDynamics(env)?.let { return@withContext it }
            val body = OfficialAccountApi.fetchDynamicsJson(offset = null)
            val page = OfficialAccountApi.parseDynamics(body)
            writeCache(env, DynamicsCacheName, body)
            val feed = OfficialFeed(entries = page.items, hasMore = page.hasMore)
            dynamicsState = DynamicsState(feed = feed, nextOffset = page.nextOffset)
            feed
        }

    /**
     * 翻下一页图文动态并合并进内存列表。
     *
     * 一页全是非 opus 时 items 为空：继续用下一页 offset 翻，最多连翻 [MaxSkipPages] 页；
     * 合并按 opusId 去重，保留原有顺序。下一页 offset 不再变化时判定没有更多。
     */
    suspend fun loadMoreDynamics(env: AppEnv): OfficialFeed<OfficialOpus> = withContext(Dispatchers.IO) {
        var state = dynamicsState ?: throw OfficialException("请先加载动态列表。")
        if (!state.feed.hasMore) return@withContext state.feed
        var attempts = 0
        while (attempts < MaxSkipPages) {
            val offset = state.nextOffset ?: break
            attempts += 1
            val body = OfficialAccountApi.fetchDynamicsJson(offset = offset)
            val page = OfficialAccountApi.parseDynamics(body)
            val merged = (state.feed.entries + page.items).distinctBy { it.opusId }
            val stillMore = page.hasMore && page.nextOffset != null && page.nextOffset != offset
            state = DynamicsState(
                feed = OfficialFeed(entries = merged, hasMore = stillMore),
                nextOffset = page.nextOffset,
            )
            if (page.items.isNotEmpty() || !stillMore || attempts >= MaxSkipPages) break
        }
        dynamicsState = state
        state.feed
    }

    /** 只读内存里同关键词的动态搜索结果，不发起网络请求；没有或已换词时返回 null。 */
    fun cachedDynamicsSearch(keyword: String): OfficialFeed<OfficialOpus>? =
        dynamicsSearchState?.takeIf { it.keyword == keyword }?.feed

    /**
     * 搜索图文动态首页：调用空间动态搜索接口在账号发表的**全部**动态里搜 [keyword]，
     * 不是只搜当前已加载的列表。返回结构与动态流一致，首页同样可能整页没有 opus，
     * 最多连翻 [MaxSkipPages] 页去凑内容。
     */
    suspend fun searchDynamics(keyword: String): OfficialFeed<OfficialOpus> = withContext(Dispatchers.IO) {
        if (keyword.isEmpty()) throw OfficialException("请输入搜索关键词。")
        var state: DynamicsSearchState? = null
        var page = 1
        var offset: String? = null
        var merged = emptyList<OfficialOpus>()
        var attempts = 0
        while (attempts < MaxSkipPages) {
            attempts += 1
            val body = OfficialAccountApi.fetchDynamicsSearchJson(keyword, page = page, offset = offset)
            val parsed = OfficialAccountApi.parseDynamics(body)
            merged = (merged + parsed.items).distinctBy { it.opusId }
            val stillMore = parsed.hasMore && parsed.nextOffset != null && parsed.nextOffset != offset
            state = DynamicsSearchState(
                keyword = keyword,
                feed = OfficialFeed(entries = merged, hasMore = stillMore),
                nextPage = page + 1,
                nextOffset = parsed.nextOffset,
            )
            if (parsed.items.isNotEmpty() || !stillMore || attempts >= MaxSkipPages) break
            page += 1
            offset = parsed.nextOffset
        }
        val result = state ?: throw OfficialException("官方动态为空。")
        dynamicsSearchState = result
        result.feed
    }

    /**
     * 翻下一页动态搜索并合并进内存列表。
     *
     * 一页全是非 opus 时继续用下一页 page / offset 翻，最多连翻 [MaxSkipPages] 页；
     * 合并按 opusId 去重，保留原有顺序；offset 不再变化时判定没有更多。
     */
    suspend fun loadMoreDynamicsSearch(keyword: String): OfficialFeed<OfficialOpus> =
        withContext(Dispatchers.IO) {
            var state = dynamicsSearchState?.takeIf { it.keyword == keyword }
                ?: throw OfficialException("请先搜索动态。")
            if (!state.feed.hasMore) return@withContext state.feed
            var attempts = 0
            while (attempts < MaxSkipPages) {
                val offset = state.nextOffset ?: break
                attempts += 1
                val body = OfficialAccountApi.fetchDynamicsSearchJson(
                    keyword,
                    page = state.nextPage,
                    offset = offset,
                )
                val page = OfficialAccountApi.parseDynamics(body)
                val merged = (state.feed.entries + page.items).distinctBy { it.opusId }
                val stillMore = page.hasMore && page.nextOffset != null && page.nextOffset != offset
                state = DynamicsSearchState(
                    keyword = keyword,
                    feed = OfficialFeed(entries = merged, hasMore = stillMore),
                    nextPage = state.nextPage + 1,
                    nextOffset = page.nextOffset,
                )
                if (page.items.isNotEmpty() || !stillMore || attempts >= MaxSkipPages) break
            }
            dynamicsSearchState = state
            state.feed
        }

    /** 只读本地（内存 → 磁盘）的首页投稿视频，不发起网络请求；没有缓存时返回 null。 */
    suspend fun cachedVideos(
        env: AppEnv,
        order: OfficialVideoOrder = OfficialVideoOrder.PublishTime,
    ): OfficialFeed<OfficialVideo>? = withContext(Dispatchers.IO) {
        videosStates[order]?.feed?.let { return@withContext it }
        val page = readJsonCache(env, videosCacheName(order), OfficialAccountApi::parseVideos)
            ?: return@withContext null
        val state = VideosState(
            feed = OfficialFeed(entries = page.items, hasMore = page.hasMore),
            nextPage = if (page.hasMore) page.page + 1 else page.page,
            order = order,
        )
        videosStates[order] = state
        state.feed
    }

    /** 加载投稿视频首页（每页 30 条，按 [order] 排序），缓存与刷新语义同 [loadDynamics]。 */
    suspend fun loadVideos(
        env: AppEnv,
        order: OfficialVideoOrder = OfficialVideoOrder.PublishTime,
        refresh: Boolean = false,
    ): OfficialFeed<OfficialVideo> = withContext(Dispatchers.IO) {
        if (!refresh) cachedVideos(env, order)?.let { return@withContext it }
        val body = OfficialAccountApi.fetchVideosJson(page = 1, order = order)
        val page = OfficialAccountApi.parseVideos(body)
        writeCache(env, videosCacheName(order), body)
        val feed = OfficialFeed(entries = page.items, hasMore = page.hasMore)
        videosStates[order] = VideosState(
            feed = feed,
            nextPage = if (page.hasMore) page.page + 1 else page.page,
            order = order,
        )
        feed
    }

    /**
     * 翻下一页投稿视频并合并进内存列表。
     *
     * 接口按 `pn` 翻页，排序由 [order] 决定；返回空页时判定没有更多，避免空转。
     */
    suspend fun loadMoreVideos(
        env: AppEnv,
        order: OfficialVideoOrder = OfficialVideoOrder.PublishTime,
    ): OfficialFeed<OfficialVideo> = withContext(Dispatchers.IO) {
        val current = videosStates[order] ?: throw OfficialException("请先加载视频列表。")
        if (!current.feed.hasMore) return@withContext current.feed
        val body = OfficialAccountApi.fetchVideosJson(page = current.nextPage, order = order)
        val page = OfficialAccountApi.parseVideos(body)
        val merged = (current.feed.entries + page.items).distinctBy { it.bvid }
        val hasMore = page.hasMore && page.items.isNotEmpty()
        val state = VideosState(
            feed = OfficialFeed(entries = merged, hasMore = hasMore),
            nextPage = if (hasMore) page.page + 1 else page.page,
            order = order,
        )
        videosStates[order] = state
        state.feed
    }

    /** 只读内存里同关键词的投稿视频搜索结果，不发起网络请求；没有或已换词时返回 null。 */
    fun cachedVideosSearch(
        order: OfficialVideoOrder,
        keyword: String,
    ): OfficialFeed<OfficialVideo>? = videoSearchStates[order]?.takeIf { it.keyword == keyword }?.feed

    /**
     * 搜索投稿视频首页：调用空间投稿接口的 `keyword` 参数，在账号的**全部**投稿里搜 [keyword]；
     * 排序由 [order] 决定，与普通列表一致（按发布时间或按播放量）。
     */
    suspend fun searchVideos(
        keyword: String,
        order: OfficialVideoOrder = OfficialVideoOrder.PublishTime,
    ): OfficialFeed<OfficialVideo> = withContext(Dispatchers.IO) {
        if (keyword.isEmpty()) throw OfficialException("请输入搜索关键词。")
        val body = OfficialAccountApi.fetchVideosJson(page = 1, order = order, keyword = keyword)
        val page = OfficialAccountApi.parseVideos(body)
        val feed = OfficialFeed(entries = page.items, hasMore = page.hasMore)
        videoSearchStates[order] = VideoSearchState(
            keyword = keyword,
            feed = feed,
            nextPage = if (page.hasMore) page.page + 1 else page.page,
        )
        feed
    }

    /** 翻下一页视频搜索并合并进内存列表；分页、排序与空页判定同 [loadMoreVideos]。 */
    suspend fun loadMoreVideosSearch(
        keyword: String,
        order: OfficialVideoOrder = OfficialVideoOrder.PublishTime,
    ): OfficialFeed<OfficialVideo> = withContext(Dispatchers.IO) {
        val current = videoSearchStates[order]?.takeIf { it.keyword == keyword }
            ?: throw OfficialException("请先搜索视频。")
        if (!current.feed.hasMore) return@withContext current.feed
        val body = OfficialAccountApi.fetchVideosJson(
            page = current.nextPage,
            order = order,
            keyword = keyword,
        )
        val page = OfficialAccountApi.parseVideos(body)
        val merged = (current.feed.entries + page.items).distinctBy { it.bvid }
        val hasMore = page.hasMore && page.items.isNotEmpty()
        val state = VideoSearchState(
            keyword = keyword,
            feed = OfficialFeed(entries = merged, hasMore = hasMore),
            nextPage = if (hasMore) page.page + 1 else page.page,
        )
        videoSearchStates[order] = state
        state.feed
    }

    /**
     * 加载视频详情：内存 → 磁盘（首页 JSON 缓存）→ 网络。
     * 进播放页时先拿它（标题、UP 主、统计与分 P），再按选中的 cid 取播放地址。
     */
    suspend fun loadVideoDetail(env: AppEnv, bvid: String, refresh: Boolean = false): OfficialVideoDetail =
        withContext(Dispatchers.IO) {
            if (!refresh) {
                videoDetails[bvid]?.let { return@withContext it }
                readJsonCache(env, videoCacheName(bvid)) { body ->
                    OfficialAccountApi.parseVideoView(body, bvid)
                }?.let { detail ->
                    videoDetails[bvid] = detail
                    return@withContext detail
                }
            }
            val body = OfficialAccountApi.fetchVideoViewJson(bvid)
            val detail = OfficialAccountApi.parseVideoView(body, bvid)
            writeCache(env, videoCacheName(bvid), body)
            videoDetails[bvid] = detail
            detail
        }

    /**
     * 取视频的实际播放地址（DASH 音视频分离流；接口降级时回退单文件渐进 MP4）。
     *
     * 同一个 `bvid + cid + 画质` 的内存结果保留 5 分钟：视频地址带签名时效，
     * 短时间内切画质 / 重进页面不必重复打接口；不落盘，过期的链接冷启动也放不了。
     */
    suspend fun loadPlayInfo(
        bvid: String,
        cid: Long,
        qn: Int = DefaultPlayQuality,
    ): OfficialPlayInfo = withContext(Dispatchers.IO) {
        val key = "$bvid-$cid-$qn"
        val now = System.currentTimeMillis()
        playInfos[key]?.takeIf { it.expiresAt > now }?.let { return@withContext it.info }
        val body = OfficialAccountApi.fetchPlayUrlJson(bvid, cid, qn)
        val info = OfficialAccountApi.parsePlayUrl(body, bvid)
        playInfos.entries.removeAll { it.value.expiresAt <= now }
        playInfos[key] = CachedPlayInfo(info = info, expiresAt = now + PlayInfoTtlMillis)
        info
    }

    private fun directory(env: AppEnv): File = File(env.cacheDir, "official")

    private fun cacheFile(env: AppEnv, name: String): File = File(directory(env), "$name$JsonSuffix")

    private fun videosCacheName(order: OfficialVideoOrder): String = "videos-${order.apiValue}"

    private fun videoCacheName(bvid: String): String =
        "video-${bvid.replace(Regex("[^A-Za-z0-9_-]"), "_")}"

    /** 读一份原始 JSON 缓存并解析；文件不存在或解析失败（缓存坏了）返回 null，坏文件顺手删掉。 */
    private fun <T> readJsonCache(env: AppEnv, name: String, parse: (String) -> T): T? {
        val file = cacheFile(env, name)
        if (!file.isFile) return null
        return try {
            parse(file.readText())
        } catch (_: Exception) {
            file.delete()
            null
        }
    }

    private fun writeCache(env: AppEnv, name: String, body: String) {
        val file = cacheFile(env, name)
        val temp = File(file.parentFile, "${file.name}.part")
        try {
            file.parentFile?.mkdirs()
            temp.writeText(body)
            if (!temp.renameTo(file)) {
                temp.copyTo(file, overwrite = true)
                temp.delete()
            }
        } catch (_: Exception) {
            temp.delete()
        }
    }
}
