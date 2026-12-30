package com.careful.hyperfvm.compose.data.announcement

import com.careful.hyperfvm.compose.data.bilibili.BiliHttp
import com.careful.hyperfvm.compose.data.bilibili.BiliWbi
import com.careful.hyperfvm.compose.data.web.OfficialSpaceUrl
import org.json.JSONObject

/**
 * 官方账号「美食大战老鼠官方」的数据接口：图文动态流与动态搜索、投稿视频列表（含空间内搜索）、
 * 视频详情与播放地址。
 *
 * 这些接口都要求 WBI 签名（见 [BiliWbi]），请求头还要带空间页 / 视频页的 Referer 与 Origin，
 * 缺了会被风控拦下。解析失败、接口返回错误码统一抛 [OfficialException]，
 * 消息已经写成可以直接展示给用户的中文提示。
 */
internal object OfficialAccountApi {

    /** 官方账号 UID。 */
    const val Mid = "61108587"

    private const val BaseUrl = "https://api.bilibili.com"
    private const val DynamicsUrl = "$BaseUrl/x/polymer/web-dynamic/v1/feed/space"

    /** 空间动态搜索：在账号全部动态里按关键词查找。 */
    private const val DynamicsSearchUrl = "$BaseUrl/x/polymer/web-dynamic/v1/feed/space/search"
    private const val ArcSearchUrl = "$BaseUrl/x/space/wbi/arc/search"
    private const val ViewUrl = "$BaseUrl/x/web-interface/wbi/view"
    private const val PlayUrl = "$BaseUrl/x/player/wbi/playurl"

    private const val SpaceOrigin = "https://space.bilibili.com"
    private const val WebOrigin = "https://www.bilibili.com"

    /**
     * playurl 的 `fnval` 位掩码：DASH(16) + HDR(64) + 4K(128) + 杜比音频(256) +
     * 杜比视界(512) + 8K(1024) + AV1(2048)。高画质（1080P60 / 4K 等）只走 DASH。
     */
    private const val PlayUrlFnval = 4048

    /** 动态流接口要的一套 feature 开关：与网页端请求对齐，开 opus 大图与新版评论卡片。 */
    private const val DynFeatures =
        "itemOpusStyle,listOnlyfans,opusBigCover,onlyfansVote,decorationCard,onlyfansAssetsV2," +
            "forwardListHidden,ugcDelete,onlyfansQaCard,commentsNewVersion,avatarAutoTheme," +
            "sunflowerStyle,cardsEnhance,eva3CardOpus,eva3CardVideo,eva3CardComment,eva3CardVote," +
            "eva3CardUser"

    /** 动态流 / 投稿列表的 WebGL 环境指纹：缺了这些参数接口会多校验一层。 */
    private const val DmImgStr =
        "V2ViR0wgMS4wIChPcGVuR0wgREVSIE1FUzJhIEZpbGwgQnVmZmVyIE9TTyBEaXJlY3Qp"

    private const val DmCoverImgStr =
        "QU5HTEUgKEludGVsLCBJbnRlbChSKSBVSEQgR3JhcGhpY3MgNjMwICgweDAwMDAzRTlCKSBEaXJlY3QzRDExIHZzXzVfMCBwc181XzAsIEQzRDExKUdvb2dsZSBJbmMuIChJbnRlbC"

    private const val DmImgInter = "{\"ds\":[],\"wh\":[0,0,0],\"of\":[0,0,0]}"

    /** 去掉 B 站图片地址上的规格后缀（`@300w.webp` 之类）并换成 https，与公告解析同一口径。 */
    fun cleanImageUrl(url: String): String =
        url.substringBefore('@').replaceFirst("http://", "https://")

    /** 视频网页地址：App 内播放失败、提示里兜底跳浏览器时用。 */
    fun videoUrl(bvid: String): String = "$VideoWebBaseUrl/$bvid"

    /**
     * 拉官方号图文动态流的一页原始 JSON。
     *
     * @param offset 下一页游标；首页传 null（签名时当空串参与）。
     */
    fun fetchDynamicsJson(offset: String?): String {
        val params = linkedMapOf<String, Any?>(
            "offset" to offset.orEmpty(),
            "host_mid" to Mid,
            "timezone_offset" to -480,
            "features" to DynFeatures,
            "platform" to "web",
            "web_location" to "333.1387",
            "dm_img_list" to "[]",
            "dm_img_str" to DmImgStr,
            "dm_cover_img_str" to DmCoverImgStr,
            "dm_img_inter" to DmImgInter,
        )
        val referer = "$OfficialSpaceUrl/dynamic"
        return request("官方动态获取", referer = referer, origin = SpaceOrigin) {
            BiliHttp.getText(BiliWbi.signedUrl(DynamicsUrl, params), referer = referer, origin = SpaceOrigin)
        }
    }

    /**
     * 搜索官方号图文动态的一页原始 JSON：在账号发表的**全部**动态里搜 [keyword]（不是只搜已加载的列表）。
     *
     * 走空间搜索接口 `feed/space/search`，返回结构与动态流完全一致，
     * 解析直接复用 [parseDynamics]。
     *
     * @param page 页码，首页传 1，翻页时递增。
     * @param offset 下一页游标；首页传 null（签名时当空串参与），后续用上一页返回的 offset。
     */
    fun fetchDynamicsSearchJson(keyword: String, page: Int, offset: String?): String {
        val params = linkedMapOf<String, Any?>(
            "host_mid" to Mid,
            "page" to page,
            "offset" to offset.orEmpty(),
            "keyword" to keyword,
            "timezone_offset" to -480,
            "features" to DynFeatures,
            "platform" to "web",
            "web_location" to "333.1387",
            "dm_img_list" to "[]",
            "dm_img_str" to DmImgStr,
            "dm_cover_img_str" to DmCoverImgStr,
            "dm_img_inter" to DmImgInter,
        )
        val referer = "$OfficialSpaceUrl/dynamic"
        return request("官方动态搜索", referer = referer, origin = SpaceOrigin) {
            BiliHttp.getText(
                BiliWbi.signedUrl(DynamicsSearchUrl, params),
                referer = referer,
                origin = SpaceOrigin,
            )
        }
    }

    /**
     * 解析动态流（与动态搜索共用）：只留图文动态（`MAJOR_TYPE_OPUS`），投稿视频、转发之类的卡片直接跳过。
     * 一页可能全是非 opus，此时 items 为空但 hasMore 仍可能为 true，由仓库翻下一页。
     */
    fun parseDynamics(body: String): OfficialDynamicPage {
        val root = parseRoot(body, "官方动态解析失败。")
        val code = root.optInt("code")
        if (code != 0) throw apiError(root, "官方动态获取")
        val data = root.optJSONObject("data") ?: throw OfficialException("官方动态为空。")
        val items = buildList {
            val array = data.optJSONArray("items") ?: return@buildList
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val modules = item.optJSONObject("modules")
                val major = modules?.optJSONObject("module_dynamic")?.optJSONObject("major")
                    ?: continue
                if (major.optString("type") != "MAJOR_TYPE_OPUS") continue
                val opus = major.optJSONObject("opus") ?: continue
                val id = item.optString("id_str").takeIf { it.isNotEmpty() } ?: continue
                // 有的动态没有标题：保留空标题，卡片直接显示正文；正文里的 `[图片]` 占位不属于文字。
                val summary = opus.optJSONObject("summary")?.optString("text").orEmpty()
                    .replace("[图片]", "")
                    .trim()
                val title = opus.optString("title").trim()
                val coverUrl = cleanImageUrl(
                    opus.optJSONArray("pics")?.optJSONObject(0)?.optString("url").orEmpty(),
                )
                val publishedAt = modules.optJSONObject("module_author")?.optLong("pub_ts") ?: 0L
                add(
                    OfficialOpus(
                        opusId = id,
                        title = title,
                        summary = summary,
                        coverUrl = coverUrl,
                        publishedAt = publishedAt,
                    ),
                )
            }
        }
        val nextOffset = (data.opt("offset") as? String)?.takeIf { it.isNotEmpty() && it != "null" }
        val hasMore = data.optBoolean("has_more") && nextOffset != null
        return OfficialDynamicPage(items = items, nextOffset = nextOffset, hasMore = hasMore)
    }

    /**
     * 拉官方号投稿视频列表的一页原始 JSON（每页 30 条，按 [order] 排序）。
     *
     * [keyword] 非空时接口在账号的**全部**投稿里按关键词搜索（空间内搜索视频走的就是这个参数），
     * 分页与返回结构不变。
     */
    fun fetchVideosJson(
        page: Int,
        order: OfficialVideoOrder = OfficialVideoOrder.PublishTime,
        keyword: String = "",
    ): String {
        val params = linkedMapOf<String, Any?>(
            "mid" to Mid,
            "ps" to 30,
            "tid" to 0,
            "pn" to page,
            "keyword" to keyword,
            "order" to order.apiValue,
            "platform" to "web",
            "web_location" to "333.1387",
            "order_avoided" to true,
            "dm_img_list" to "[]",
            "dm_img_str" to DmImgStr,
            "dm_cover_img_str" to DmCoverImgStr,
            "dm_img_inter" to DmImgInter,
        )
        val referer = "$OfficialSpaceUrl/video"
        return request("投稿视频获取", referer = referer, origin = SpaceOrigin) {
            BiliHttp.getText(BiliWbi.signedUrl(ArcSearchUrl, params), referer = referer, origin = SpaceOrigin)
        }
    }

    /** 解析投稿视频列表：`data.list.vlist` 是当前页，`data.page` 给总页数。 */
    fun parseVideos(body: String): OfficialVideoPage {
        val root = parseRoot(body, "投稿视频解析失败。")
        val code = root.optInt("code")
        if (code != 0) throw apiError(root, "投稿视频获取")
        val data = root.optJSONObject("data") ?: throw OfficialException("投稿视频为空。")
        val vlist = data.optJSONObject("list")?.optJSONArray("vlist")
        val items = buildList {
            if (vlist == null) return@buildList
            for (index in 0 until vlist.length()) {
                val item = vlist.optJSONObject(index) ?: continue
                val bvid = item.optString("bvid").takeIf { it.isNotEmpty() } ?: continue
                add(
                    OfficialVideo(
                        bvid = bvid,
                        aid = item.optLong("aid"),
                        title = item.optString("title").trim().ifEmpty { "无标题视频" },
                        summary = item.optString("description").trim(),
                        coverUrl = cleanImageUrl(item.optString("pic")),
                        publishedAt = item.optLong("created"),
                        views = item.optJSONObject("stat")?.optLong("view") ?: 0L,
                        durationText = item.optString("length"),
                    ),
                )
            }
        }
        val pageObj = data.optJSONObject("page")
        val page = pageObj?.optInt("pn", 1)?.takeIf { it > 0 } ?: 1
        val pageSize = pageObj?.optInt("ps", 30)?.takeIf { it > 0 } ?: 30
        val count = pageObj?.optInt("count", 0) ?: 0
        val totalPages = if (count > 0) (count + pageSize - 1) / pageSize else 0
        val hasMore = items.isNotEmpty() && page < totalPages
        return OfficialVideoPage(items = items, page = page, totalPages = totalPages, hasMore = hasMore)
    }

    /** 拉视频详情原始 JSON（标题、UP 主、统计与分 P）。 */
    fun fetchVideoViewJson(bvid: String): String {
        val referer = videoUrl(bvid)
        val params = linkedMapOf<String, Any?>("bvid" to bvid)
        return request("视频详情获取", referer = referer, origin = WebOrigin, url = referer) {
            BiliHttp.getText(BiliWbi.signedUrl(ViewUrl, params), referer = referer, origin = WebOrigin)
        }
    }

    /** 解析视频详情；`pages` 为空时兜底成单 P（正片），多 P 视频给选集用。 */
    fun parseVideoView(body: String, bvid: String): OfficialVideoDetail {
        val url = videoUrl(bvid)
        val root = parseRoot(body, "视频详情解析失败。", url)
        val code = root.optInt("code")
        if (code != 0) throw apiError(root, "视频详情获取", url, notFound = "视频不存在或已被删除。")
        val data = root.optJSONObject("data") ?: throw OfficialException("视频详情为空。", url)
        val cid = data.optLong("cid")
        if (cid <= 0L) throw OfficialException("视频详情为空。", url)
        val duration = data.optLong("duration")
        val stat = data.optJSONObject("stat")
        val pages = buildList {
            val array = data.optJSONArray("pages")
            if (array != null) {
                for (index in 0 until array.length()) {
                    val part = array.optJSONObject(index) ?: continue
                    val partCid = part.optLong("cid")
                    if (partCid <= 0L) continue
                    add(
                        OfficialVideoPart(
                            cid = partCid,
                            page = part.optInt("page", index + 1),
                            title = part.optString("part").trim().ifEmpty { "正片" },
                            durationSeconds = part.optLong("duration"),
                        ),
                    )
                }
            }
        }.ifEmpty {
            listOf(OfficialVideoPart(cid = cid, page = 1, title = "正片", durationSeconds = duration))
        }
        return OfficialVideoDetail(
            bvid = data.optString("bvid").takeIf { it.isNotEmpty() } ?: bvid,
            aid = data.optLong("aid"),
            cid = cid,
            title = data.optString("title").trim().ifEmpty { "无标题视频" },
            description = data.optString("desc").trim(),
            coverUrl = cleanImageUrl(data.optString("pic")),
            publishedAt = data.optLong("pubdate"),
            durationSeconds = duration,
            ownerName = data.optJSONObject("owner")?.optString("name").orEmpty(),
            views = stat?.optLong("view") ?: 0L,
            danmaku = stat?.optLong("danmaku") ?: 0L,
            likes = stat?.optLong("like") ?: 0L,
            coins = stat?.optLong("coin") ?: 0L,
            favorites = stat?.optLong("favorite") ?: 0L,
            shares = stat?.optLong("share") ?: 0L,
            pages = pages,
        )
    }

    /**
     * 拉播放地址原始 JSON。
     *
     * 用 `fnval=4048` 要 DASH 音视频分离流：B 站的高画质（1080P60 / 4K 等）只在这里给出，
     * `fnval=1` 的单文件渐进 MP4 画质上限很低，登录后也常被压到 720P。登录普通账号可到
     * 1080P，1080P60 / 4K 需要大会员；个别旧视频接口仍可能只给渐进 MP4，解析里保留 durl 兜底。
     */
    fun fetchPlayUrlJson(bvid: String, cid: Long, qn: Int): String {
        val referer = videoUrl(bvid)
        val params = linkedMapOf<String, Any?>(
            "bvid" to bvid,
            "cid" to cid,
            "qn" to qn,
            "fnval" to PlayUrlFnval,
            "fnver" to 0,
            "fourk" to 1,
            "try_look" to 1,
            "voice_balance" to 1,
            "gaia_source" to "pre-load",
            "isGaiaAvoided" to true,
            "web_location" to "1315873",
        )
        return request("播放地址获取", referer = referer, origin = WebOrigin, url = referer) {
            BiliHttp.getText(BiliWbi.signedUrl(PlayUrl, params), referer = referer, origin = WebOrigin)
        }
    }

    /**
     * 解析播放地址：优先取 DASH 音视频分离流（高画质只在这里给出），没有 dash 时回退
     * 单文件渐进 MP4；分段 / 空地址抛给页面提示去浏览器看。
     *
     * DASH 的视频轨按本次实际授予的画质（`data.quality`）选，同画质里优先 AVC（兼容性最好）、
     * 再取码率高的那条；音频轨取 `dash.audio` 里码率最高的一条。
     */
    fun parsePlayUrl(body: String, bvid: String): OfficialPlayInfo {
        val url = videoUrl(bvid)
        val root = parseRoot(body, "播放地址解析失败。", url)
        val code = root.optInt("code")
        if (code != 0) throw apiError(root, "播放地址获取", url, notFound = "视频不存在或已被删除。")
        val data = root.optJSONObject("data") ?: throw OfficialException("播放地址为空。", url)
        val quality = data.optInt("quality", 0)
        val qualities = parseAcceptQualities(data, quality)

        val dash = data.optJSONObject("dash")
        if (dash != null) {
            val video = pickDashVideo(dash, quality)
            if (video != null) {
                return OfficialPlayInfo(
                    url = video.first,
                    quality = video.second.takeIf { it > 0 } ?: quality,
                    acceptQualities = qualities,
                    audioUrl = pickDashAudio(dash),
                )
            }
        }

        val durl = data.optJSONArray("durl")
        if (durl == null || durl.length() == 0) {
            throw OfficialException("该视频暂不支持在 App 内播放，请在哔哩哔哩中观看。", url)
        }
        if (durl.length() > 1) {
            throw OfficialException("该视频分段较多，请在哔哩哔哩中观看。", url)
        }
        val playUrl = durl.optJSONObject(0)?.optString("url").orEmpty()
        if (!playUrl.startsWith("http")) throw OfficialException("播放地址为空。", url)
        return OfficialPlayInfo(url = playUrl, quality = quality, acceptQualities = qualities)
    }

    /** 解析 `accept_quality`：去重降序；本次实际画质不在列表里时补到最前。 */
    private fun parseAcceptQualities(data: JSONObject, quality: Int): List<Int> {
        val qualities = buildList {
            val array = data.optJSONArray("accept_quality")
            if (array != null) {
                for (index in 0 until array.length()) {
                    val item = array.optInt(index, 0)
                    if (item > 0) add(item)
                }
            }
        }.distinct().sortedDescending().toMutableList()
        if (quality > 0 && quality !in qualities) qualities.add(0, quality)
        return qualities
    }

    /** DASH 视频轨候选：画质代号、编码（codecid）、码率与播放地址。 */
    private data class DashVideoTrack(
        val url: String,
        val quality: Int,
        val codecId: Int,
        val bandwidth: Long,
    )

    /** 视频轨的编码优先级：AVC(7) 兼容性最好，其次 HEVC(12)、AV1(13)，未知垫底。 */
    private val DashVideoTrack.codecRank: Int
        get() = when (codecId) {
            7 -> 0
            12 -> 1
            13 -> 2
            else -> 3
        }

    /**
     * 从 `dash.video` 里选一条视频轨：先按本次授予画质 [targetQuality] 匹配（没有同画质就取
     * 不超过它的最高画质），再按编码优先级与码率挑；没有可用轨道时返回 null，交给 durl 兜底。
     */
    private fun pickDashVideo(dash: JSONObject, targetQuality: Int): Pair<String, Int>? {
        val tracks = buildList {
            val array = dash.optJSONArray("video") ?: return@buildList
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val trackUrl = item.dashBaseUrl() ?: continue
                add(
                    DashVideoTrack(
                        url = trackUrl,
                        quality = item.optInt("id", 0),
                        codecId = item.optInt("codecid", 0),
                        bandwidth = item.optLong("bandwidth", 0L),
                    ),
                )
            }
        }
        if (tracks.isEmpty()) return null
        val pool = if (targetQuality > 0) {
            tracks.filter { it.quality == targetQuality }
                .ifEmpty { tracks.filter { it.quality <= targetQuality } }
                .ifEmpty { tracks }
        } else {
            tracks
        }
        val bestQuality = pool.maxOf { it.quality }
        val pick = pool.filter { it.quality == bestQuality }
            .minWithOrNull(compareBy<DashVideoTrack> { it.codecRank }.thenByDescending { it.bandwidth })
        return pick?.let { it.url to it.quality }
    }

    /** 从 `dash.audio` 里取码率最高的一条音轨地址；没有可用音轨时返回 null。 */
    private fun pickDashAudio(dash: JSONObject): String? {
        val array = dash.optJSONArray("audio") ?: return null
        var bestUrl: String? = null
        var bestBandwidth = -1L
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val audioUrl = item.dashBaseUrl() ?: continue
            val bandwidth = item.optLong("bandwidth", 0L)
            if (bandwidth > bestBandwidth) {
                bestBandwidth = bandwidth
                bestUrl = audioUrl
            }
        }
        return bestUrl
    }

    /** DASH 轨道的播放地址：字段名可能是 `baseUrl` 或 `base_url`，只接受 http(s)。 */
    private fun JSONObject.dashBaseUrl(): String? {
        val raw = optString("baseUrl").ifEmpty { optString("base_url") }
        return raw.takeIf { it.startsWith("http") }
    }

    /** 统一的请求包装：把签名 / 网络异常收成带动作名的 [OfficialException]。 */
    private inline fun request(
        action: String,
        referer: String,
        origin: String,
        url: String? = null,
        block: () -> String,
    ): String = try {
        block()
    } catch (e: OfficialException) {
        throw e
    } catch (e: Exception) {
        throw OfficialException("$action 失败：${e.message ?: "网络异常"}", url)
    }

    private fun parseRoot(body: String, errorMessage: String, url: String? = null): JSONObject = try {
        JSONObject(body)
    } catch (_: Exception) {
        throw OfficialException(errorMessage, url)
    }

    /** 把 B 站接口的 `code` 翻成中文提示；[url] 带上网页地址方便页面给「在浏览器中打开」。 */
    private fun apiError(
        root: JSONObject,
        action: String,
        url: String? = null,
        notFound: String = "$action：内容不存在或已被删除。",
    ): OfficialException {
        val code = root.optInt("code")
        val message = root.optString("message").trim()
        val text = when (code) {
            -404 -> notFound
            87008 -> "该视频为充电专属内容，暂时无法在 App 内播放。"
            -352, -509 -> "请求过于频繁，请稍后再试。"
            -101 -> "账号登录已失效，请重新登录。"
            else -> if (message.isNotEmpty()) "$action 失败：$message（$code）" else "$action 失败（$code）"
        }
        return OfficialException(text, url)
    }
}
