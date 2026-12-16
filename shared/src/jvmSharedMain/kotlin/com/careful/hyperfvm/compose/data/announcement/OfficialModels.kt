package com.careful.hyperfvm.compose.data.announcement

import androidx.compose.runtime.Immutable
import java.util.Locale

/** 官方账号「美食大战老鼠官方」的哔哩哔哩空间主页：桌面端点击更新公告直接交给浏览器打开。 */
const val OfficialSpaceUrl = "https://space.bilibili.com/61108587"

/** 投稿视频的网页地址前缀：App 内播放失败、桌面端点击列表与顶栏兜底时用它打开浏览器。 */
internal const val VideoWebBaseUrl = "https://www.bilibili.com/video"

/** 请求播放地址时默认请求的最高画质（8K；未登录时接口会自动降级到实际可用档位）。 */
internal const val DefaultPlayQuality = 127

/**
 * 官方号数据拿不到、解析不了或接口明确拒绝时抛出；[message] 直接拿去当界面提示，
 * [url] 是这条内容 / 视频的网页地址（已经知道是哪一条时才有，用来兜底跳浏览器）。
 */
class OfficialException(message: String, val url: String? = null) : Exception(message)

/** 官号列表里一条内容的公共字段：图文动态与投稿视频共用列表与分页骨架。 */
sealed interface OfficialEntry {
    /** 列表项唯一键：图文用 `opus-` 前缀，视频用 `video-` 前缀。 */
    val key: String
    val title: String
    val summary: String
    val coverUrl: String
    val publishedAt: Long
    /** 封面右下角的角标：视频是时长（如 `11:07`），图文为空串。 */
    val badge: String
}

/** 一条图文动态（opus）：点开进公告阅读页，复用现有正文解析与图片查看器。 */
@Immutable
data class OfficialOpus(
    val opusId: String,
    override val title: String,
    override val summary: String,
    override val coverUrl: String,
    override val publishedAt: Long,
) : OfficialEntry {
    override val key: String get() = "opus-$opusId"
    override val badge: String get() = ""
}

/** 一条投稿视频：Android 端点开进 App 内视频播放页。 */
@Immutable
data class OfficialVideo(
    val bvid: String,
    val aid: Long,
    override val title: String,
    override val summary: String,
    override val coverUrl: String,
    override val publishedAt: Long,
    val views: Long,
    val durationText: String,
) : OfficialEntry {
    override val key: String get() = "video-$bvid"
    override val badge: String get() = durationText
}

/** 投稿视频列表的排序方式：按发布时间（最新在前）或按播放量（最多播放）。 */
enum class OfficialVideoOrder(val apiValue: String) {
    PublishTime("pubdate"),
    PlayCount("click"),
}

/** 一页列表结果：条目 + 是否还有下一页。 */
@Immutable
data class OfficialFeed<out T : OfficialEntry>(
    val entries: List<T>,
    val hasMore: Boolean,
)

/** 视频分 P 信息（多 P 视频的选集行）。 */
@Immutable
data class OfficialVideoPart(
    val cid: Long,
    val page: Int,
    val title: String,
    val durationSeconds: Long,
)

/** 视频详情：标题、UP 主、统计与分 P，播放页进入时先拿它。 */
@Immutable
data class OfficialVideoDetail(
    val bvid: String,
    val aid: Long,
    val cid: Long,
    val title: String,
    val description: String,
    val coverUrl: String,
    val publishedAt: Long,
    val durationSeconds: Long,
    val ownerName: String,
    val views: Long,
    val danmaku: Long,
    val likes: Long,
    val coins: Long,
    val favorites: Long,
    val shares: Long,
    val pages: List<OfficialVideoPart>,
)

/**
 * 一次 playurl 的结果：视频轨地址、当前画质、可选画质列表与 DASH 音轨地址。
 *
 * DASH 流里音视频是分开的两条轨道：视频轨在 [url]，音轨在 [audioUrl]（由播放器合并播放）；
 * 回退到单文件渐进 MP4 时音视频合一，[audioUrl] 为 null。
 */
@Immutable
data class OfficialPlayInfo(
    val url: String,
    val quality: Int,
    val acceptQualities: List<Int>,
    /** DASH 音轨地址；渐进 MP4（音视频合一）或没有音轨时为 null。 */
    val audioUrl: String? = null,
)

/** 动态流接口的一页解析结果（仓库内部用，多带一个下一页 offset）。 */
internal data class OfficialDynamicPage(
    val items: List<OfficialOpus>,
    val nextOffset: String?,
    val hasMore: Boolean,
)

/** 投稿视频接口的一页解析结果（仓库内部用，多带页码信息）。 */
internal data class OfficialVideoPage(
    val items: List<OfficialVideo>,
    val page: Int,
    val totalPages: Int,
    val hasMore: Boolean,
)

/** 画质代号 → 界面上的中文标签（对齐 B 站网页 / PiliPlus 的叫法）。 */
internal fun qualityLabel(quality: Int): String = when (quality) {
    16 -> "360P"
    32 -> "480P"
    64 -> "720P"
    74 -> "720P60"
    80 -> "1080P"
    112 -> "1080P+"
    116 -> "1080P60"
    120 -> "4K"
    125 -> "HDR"
    126 -> "杜比视界"
    127 -> "8K"
    0 -> "默认画质"
    else -> "画质 $quality"
}

/** 播放 / 弹幕 / 点赞数的中文缩写：一万起用「万」，一亿起用「亿」，保留一位小数。 */
internal fun formatOfficialCount(count: Long): String = when {
    count >= 100_000_000L -> "${trimOfficialDecimal(count / 100_000_000.0)}亿"
    count >= 10_000L -> "${trimOfficialDecimal(count / 10_000.0)}万"
    else -> count.toString()
}

private fun trimOfficialDecimal(value: Double): String =
    String.format(Locale.US, "%.1f", value).removeSuffix(".0")
