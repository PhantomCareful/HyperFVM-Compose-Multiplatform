package com.careful.hyperfvm.compose.data.bilibili

import com.careful.hyperfvm.compose.platform.Logs
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * 哔哩哔哩接口的共用 HTTP 层：官方号动态、投稿视频与视频播放地址都走这里。
 *
 * 与公告解析（[com.careful.hyperfvm.compose.data.announcement.AnnouncementSource]）分开：
 * 公告那边失败时返回 null 交给上层兜底，这边失败直接抛带中文提示的异常，
 * 页面只需要把 message 原样展示给用户。
 */
internal object BiliHttp {

    /** 与公告请求同一套桌面 Chrome 标识：缺 UA 时 B 站接口会直接回 412。 */
    const val UserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    const val Referer = "https://www.bilibili.com/"

    /** 登录 Cookie 只发给这个域名及其子域，别的站点不能顺手把登录态带走。 */
    private const val BilibiliDomain = "bilibili.com"

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 15_000

    private const val Tag = "BiliHttp"

    /**
     * 发起 GET 请求并返回响应体。
     *
     * 非 2xx 统一抛 [IllegalStateException]，消息已经拼好 HTTP 状态码；
     * 断网 / 超时之类的底层异常也收成同一类异常，调用方按 message 直接提示。
     */
    fun getText(
        url: String,
        referer: String = Referer,
        origin: String? = null,
    ): String {
        val connection = try {
            URI.create(url).toURL().openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw IllegalStateException("网络请求失败：${e.message ?: "地址格式不正确"}。")
        }
        return try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", UserAgent)
            connection.setRequestProperty("Referer", referer)
            connection.setRequestProperty("Accept", "application/json, text/plain, */*")
            if (!origin.isNullOrEmpty()) {
                connection.setRequestProperty("Origin", origin)
            }
            // 登录过哔哩哔哩就带上账号 Cookie：未登录时接口被风控拦下的概率高得多。
            if (isBilibiliHost(url)) {
                BiliAccount.cookieHeader.takeIf { it.isNotEmpty() }?.let { cookie ->
                    connection.setRequestProperty("Cookie", cookie)
                }
            }
            val code = connection.responseCode
            // 顺带收下 buvid3 这类匿名 Cookie：后续请求带上它们，更像真实浏览器。
            BiliAccount.harvestAnonymous(connection.headerFields)
            if (code !in 200..299) {
                Logs.w(Tag, "http $code <- $url")
                throw IllegalStateException("接口请求失败（HTTP $code）。")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException("网络请求失败：${e.message ?: "请检查网络后重试"}。")
        } finally {
            connection.disconnect()
        }
    }

    /** 请求是不是发给哔哩哔哩（含子域）；是才允许附上登录 Cookie。 */
    fun isBilibiliHost(url: String): Boolean = try {
        val host = URI.create(url).host.orEmpty().lowercase()
        host == BilibiliDomain || host.endsWith(".$BilibiliDomain")
    } catch (_: Exception) {
        false
    }

    /** 签名用的小写 md5 十六进制串。 */
    fun md5(text: String): String =
        MessageDigest.getInstance("MD5").digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }

    /**
     * WBI 签名要求的 percent-encode 口径：空格编成 `%20`、`*` 编成 `%2A`、
     * `~` 保持原样，与 B 站网页端 JS 的 encodeURIComponent 对齐。
     */
    fun percentEncode(text: String): String =
        URLEncoder.encode(text, "UTF-8")
            .replace("+", "%20")
            .replace("*", "%2A")
            .replace("%7E", "~")
}
