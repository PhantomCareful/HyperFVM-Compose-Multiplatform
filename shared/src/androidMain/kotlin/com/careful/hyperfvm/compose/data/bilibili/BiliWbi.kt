package com.careful.hyperfvm.compose.data.bilibili

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * 哔哩哔哩 Web 端接口的 WBI 签名。
 *
 * 动态流、投稿列表、视频详情与 playurl 都要求带 `w_rid` / `wts`：先从 nav 接口拿
 * 两张图片文件名拼成原始 key，按固定混淆表取 32 位得到 mixin key，再对按参数名
 * 排序后的查询串取 md5。mixin key 每天轮换，按北京时间当天缓存，同一天只请求一次。
 */
internal object BiliWbi {

    private const val NavUrl = "https://api.bilibili.com/x/web-interface/nav"

    /** B 站前端写死的混淆表：按这些下标从 64 位原始 key 里挑出 32 位 mixin key。 */
    private val MixinTable = intArrayOf(
        46, 47, 18, 2, 53, 8, 23, 32, 15, 50, 10, 31, 58, 3, 45, 35,
        27, 43, 5, 49, 33, 9, 42, 19, 29, 28, 14, 39, 12, 38, 41, 13,
    )

    /** 签名前要从参数值里过滤掉的字符（与 B 站前端一致）。 */
    private val UnsafeChars = Regex("[!'()*]")

    @Volatile
    private var cachedDay: String = ""

    @Volatile
    private var cachedKey: String = ""

    /**
     * 给 [base] 拼上参数与 WBI 签名。
     *
     * 注意只跳过 null 值：首页动态流的 `offset` 是空串，它必须原样进入签名，
     * 过滤掉空串会直接对不上。
     */
    fun signedUrl(base: String, params: Map<String, Any?>): String {
        val queryParams = LinkedHashMap<String, String>()
        for ((key, value) in params) {
            if (value != null) queryParams[key] = value.toString()
        }
        queryParams["wts"] = (System.currentTimeMillis() / 1000L).toString()
        val query = queryParams.toSortedMap().entries.joinToString("&") { (key, value) ->
            "${BiliHttp.percentEncode(key)}=${BiliHttp.percentEncode(UnsafeChars.replace(value, ""))}"
        }
        val wRid = BiliHttp.md5(query + mixinKey())
        return "$base?$query&w_rid=$wRid"
    }

    /** 取当天的 mixin key；同一天命中内存缓存，跨天后重新从 nav 接口拿。 */
    @Synchronized
    private fun mixinKey(): String {
        val day = currentDay()
        if (cachedDay == day && cachedKey.isNotEmpty()) return cachedKey
        val root = try {
            JSONObject(BiliHttp.getText(NavUrl))
        } catch (e: Exception) {
            throw IllegalStateException("签名参数获取失败：${e.message ?: "网络异常"}")
        }
        // 未登录时 nav 返回 code -101，但 data.wbi_img 仍然会给，所以不检查 code。
        val wbi = root.optJSONObject("data")?.optJSONObject("wbi_img")
        val imgUrl = wbi?.optString("img_url").orEmpty()
        val subUrl = wbi?.optString("sub_url").orEmpty()
        if (imgUrl.isEmpty() || subUrl.isEmpty()) {
            throw IllegalStateException("签名参数获取失败。")
        }
        val raw = fileNameOf(imgUrl) + fileNameOf(subUrl)
        val key = buildString {
            for (index in MixinTable) {
                if (index in raw.indices) append(raw[index])
            }
        }.take(32)
        if (key.length < 32) {
            throw IllegalStateException("签名参数获取失败。")
        }
        cachedDay = day
        cachedKey = key
        return key
    }

    /** 从 `https://.../xxx.png` 里取文件名（去掉扩展名）。 */
    private fun fileNameOf(url: String): String =
        url.substringAfterLast('/').substringBefore('.')

    /** 北京时间当天日期：mixin key 按自然日轮换，用 UTC 会在早上 8 点切错。 */
    private fun currentDay(): String =
        SimpleDateFormat("yyyyMMdd", Locale.CHINA).apply {
            timeZone = TimeZone.getTimeZone("Asia/Shanghai")
        }.format(Date())
}
