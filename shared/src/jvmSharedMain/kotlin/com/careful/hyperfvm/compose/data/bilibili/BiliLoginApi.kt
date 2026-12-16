package com.careful.hyperfvm.compose.data.bilibili

import com.careful.hyperfvm.compose.platform.Logs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * 哔哩哔哩网页端的扫码登录。
 *
 * 走 passport 的网页扫码接口：`qrcode/generate` 拿到一条登录链接与轮询 key，
 * 链接画成二维码，用手机客户端「扫一扫」确认后，`qrcode/poll` 的 `data.url`
 * 查询串里就是整套登录 Cookie。这条路不需要 WebView、不需要极验，也没有
 * safe center 的二次验证，Android 与桌面可以共用同一份实现。
 *
 * 短信验证码登录另见 [BiliSmsLoginApi]：那条路要在 App 请求签名之外过极验
 * WebView（只有 Android 能承载），桌面端退回这里的扫码登录。
 * 两边的 Cookie 统一落到 [BiliAccount]，公告请求在 `AnnouncementSource` 里带上它。
 */
internal object BiliLoginApi {

    /** 一次扫码会话：二维码里画的是 [url]，轮询靠 [key]。 */
    data class Ticket(val url: String, val key: String)

    /** 一次轮询的结果。 */
    sealed interface PollResult {
        /** 还没人扫。 */
        data object Waiting : PollResult

        /** 手机上已扫，等用户确认。 */
        data object Scanned : PollResult

        /** 二维码过期，需要换一张。 */
        data object Expired : PollResult

        /** 登录成功，Cookie 与账号信息已经存进 [BiliAccount]。 */
        data object Success : PollResult

        /** 接口或网络异常；[message] 直接拿去当界面提示。 */
        data class Failed(val message: String) : PollResult
    }

    /** 已有 Cookie 的登录态校验结果。 */
    enum class SessionState {
        /** Cookie 还能用。 */
        Alive,

        /** 账号已在别处退出（接口回 -101）。 */
        Expired,

        /** 问不出来（断网、风控），保持现状最稳妥。 */
        Unknown,
    }

    private const val Tag = "BiliLoginApi"

    private const val GenerateUrl = "https://passport.bilibili.com/x/passport-login/web/qrcode/generate"
    private const val PollUrl = "https://passport.bilibili.com/x/passport-login/web/qrcode/poll"
    private const val NavUrl = "https://api.bilibili.com/x/web-interface/nav"
    private const val LogoutUrl = "https://passport.bilibili.com/x/passport-login/web/logout"

    /** 网页登录页的入口标识；不带它扫码接口也认，但带上与官网请求一致。 */
    private const val Source = "main-fe-header"

    private const val UserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private const val Referer = "https://www.bilibili.com/"

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 15_000

    /** 申请一张新二维码。网络或接口异常时抛出带可读信息的异常。 */
    suspend fun generate(): Ticket = withContext(Dispatchers.IO) {
        val root = jsonOf(request("$GenerateUrl?source=$Source").body)
        val data = root.optJSONObject("data") ?: throw IllegalStateException("扫码接口返回异常。")
        val url = data.optString("url")
        val key = data.optString("qrcode_key")
        if (url.isEmpty() || key.isEmpty()) throw IllegalStateException("二维码生成失败，请稍后重试。")
        Ticket(url = url, key = key)
    }

    /**
     * 问一次扫码结果。
     *
     * 成功时把登录 Cookie 存下来，再顺手拉一次 nav 补上昵称与 UID；
     * 昵称拉不到不影响登录本身。
     */
    suspend fun poll(ticket: Ticket): PollResult = withContext(Dispatchers.IO) {
        val key = URLEncoder.encode(ticket.key, "UTF-8")
        val response = request("$PollUrl?qrcode_key=$key&source=$Source")
        val data = jsonOf(response.body).optJSONObject("data")
            ?: return@withContext PollResult.Failed("扫码接口返回异常。")
        when (val code = data.optInt("code", -1)) {
            0 -> {
                val cookies = loginCookies(response.headerFields, data.optString("url"))
                if (cookies["SESSDATA"].isNullOrEmpty()) {
                    // 只记 Cookie 名，不记值：用于区分「服务端没下发」与「我们没解析到」。
                    val names = response.headerFields.entries.flatMap { (rawName, values) ->
                        // 状态行在 Java 侧挂在 null 键上，类型标注看不出这一点。
                        val name: String? = rawName
                        if (name == null || !name.equals("Set-Cookie", ignoreCase = true)) {
                            emptyList()
                        } else {
                            values.map { raw -> raw.substringBefore('=').trim() }
                        }
                    }
                    Logs.w(Tag, "poll success without SESSDATA, set-cookie names=$names")
                    return@withContext PollResult.Failed("登录信息解析失败，请重试。")
                }
                BiliAccount.saveLogin(cookies, data.optString("refresh_token").takeIf { it.isNotBlank() })
                refreshProfile()
                PollResult.Success
            }

            // 86101 未扫码、86090 已扫码待确认、86038 二维码过期，都是接口约定好的状态码。
            86101 -> PollResult.Waiting
            86090 -> PollResult.Scanned
            86038 -> PollResult.Expired
            else -> PollResult.Failed(
                data.optString("message").ifBlank { "扫码登录失败（$code）。" },
            )
        }
    }

    /** 用本地 Cookie 问一次 nav，判断登录是否还有效。 */
    suspend fun checkSession(): SessionState = withContext(Dispatchers.IO) {
        try {
            val root = jsonOf(request(NavUrl).body)
            val data = root.optJSONObject("data")
            when {
                root.optInt("code") == -101 -> SessionState.Expired
                data?.optBoolean("isLogin") == true -> {
                    // 活着的会话顺手续一次资料：老版本只存了昵称与 UID，头像靠这里补上。
                    readProfile(data)?.let { profile ->
                        BiliAccount.saveProfile(profile.name, profile.mid, profile.avatar)
                    }
                    SessionState.Alive
                }
                // 风控（-352 / -509）只说明这次请求被拦了，不代表账号失效。
                else -> SessionState.Unknown
            }
        } catch (e: Exception) {
            Logs.w(Tag, "checkSession failed: ${e.message}")
            SessionState.Unknown
        }
    }

    /**
     * 登录（扫码或短信）成功后拉一次 nav 补昵称、UID 与头像。
     *
     * 阻塞 IO，调用方要在 `withContext(Dispatchers.IO)` 里调；拉不到不影响登录本身。
     */
    internal fun refreshProfile() {
        fetchProfile()?.let { profile ->
            BiliAccount.saveProfile(profile.name, profile.mid, profile.avatar)
        }
    }

    /**
     * 退出登录：先尽力通知服务端撤销会话，再清本地。
     *
     * 服务端这一步失败也照常清本地——用户点「退出」首先是不想再让这台设备带着账号。
     */
    suspend fun logout() = withContext(Dispatchers.IO) {
        val csrf = BiliAccount.cookies["bili_jct"].orEmpty()
        try {
            request(
                url = LogoutUrl,
                method = "POST",
                form = "bili_csrf=$csrf",
            )
        } catch (e: Exception) {
            Logs.w(Tag, "logout failed: ${e.message}")
        }
        BiliAccount.clear()
    }

    /**
     * 扫码确认后的登录 Cookie。
     *
     * 主途径是 poll 响应头的 Set-Cookie：新版接口扫码成功后就靠它下发整批登录态，
     * `data.url` 的查询串可能什么都不带（旧版才把 Cookie 塞在查询串里）。
     * 两条都没有时，再按 `data.url` 访问一次，让服务端把 Cookie 补上。
     */
    private fun loginCookies(
        headerFields: Map<String, List<String>>,
        loginUrl: String,
    ): Map<String, String> {
        // 响应头优先：它是服务端这一次请求刚下发的值。
        val direct = parseCookieQuery(loginUrl) + BiliAccount.loginCookiesFrom(headerFields)
        if (!direct["SESSDATA"].isNullOrEmpty()) return direct
        return direct + fetchSetCookies(loginUrl)
    }

    /**
     * 访问一次登录链接，收下它下发的 Set-Cookie。
     *
     * 不自动跟随重定向：登录链接的 Set-Cookie 挂在 302 响应本身，
     * 跟随之后 HttpURLConnection 只剩最终页面的响应头，登录态就丢了。
     */
    private fun fetchSetCookies(url: String): Map<String, String> {
        if (url.isEmpty()) return emptyMap()
        return try {
            val connection = URI.create(url).toURL().openConnection() as HttpURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = ConnectTimeoutMs
                connection.readTimeout = ReadTimeoutMs
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", UserAgent)
                connection.setRequestProperty("Referer", Referer)
                BiliAccount.cookieHeader.takeIf { it.isNotEmpty() }?.let { cookie ->
                    connection.setRequestProperty("Cookie", cookie)
                }
                connection.responseCode
                BiliAccount.loginCookiesFrom(connection.headerFields)
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            Logs.w(Tag, "fetchSetCookies failed: ${e.message}")
            emptyMap()
        }
    }

    /**
     * `data.url` 的查询串就是登录 Cookie。
     *
     * 查询串里是百分号编码，而 Cookie 头要的是「解码后、再把 Cookie 不允许的字符转义回去」
     * 的形态：`SESSDATA` 由「base64,timestamp,校验」三段拼成，逗号在 Cookie 里必须写成 `%2C`。
     * 服务端拼这条 URL 时编不编码完全看它心情（有时会把已经编码过的值再编一遍），
     * 所以统一在这里归一，不直接相信查询串的字面形态。
     */
    private fun parseCookieQuery(url: String): Map<String, String> {
        val query = url.substringAfter('?', "").substringBefore('#')
        if (query.isEmpty()) return emptyMap()
        return buildMap {
            query.split('&').forEach { pair ->
                if (pair.isEmpty()) return@forEach
                val name = pair.substringBefore('=')
                val value = normalizeCookieValue(pair.substringAfter('=', ""))
                if (name.isNotEmpty() && value.isNotEmpty()) put(name, value)
            }
        }
    }

    /** Cookie 值：先 URL 解码，再把 Cookie 规范不允许的字符转回去（逗号是最常见的那个）。 */
    private fun normalizeCookieValue(raw: String): String {
        val decoded = try {
            URLDecoder.decode(raw, "UTF-8")
        } catch (_: IllegalArgumentException) {
            // 不是合法的百分号编码（比如值里本来就带 %）：按原样用。
            raw
        }
        return decoded
            .replace(",", "%2C")
            .replace(";", "%3B")
            .replace(" ", "%20")
    }

    /** nav 接口给的账号资料；三项都为空时视为没拿到。 */
    private class Profile(val name: String, val mid: String, val avatar: String)

    /** 拉一次 nav 拿昵称、UID 与头像；失败返回 null（登录本身不依赖它）。 */
    private fun fetchProfile(): Profile? = try {
        val data = jsonOf(request(NavUrl).body).optJSONObject("data")
        if (data == null || !data.optBoolean("isLogin")) null else readProfile(data)
    } catch (e: Exception) {
        Logs.w(Tag, "fetchProfile failed: ${e.message}")
        null
    }

    /** 把 nav 的 `data` 读成 [Profile]；三项都空时返回 null。 */
    private fun readProfile(data: JSONObject): Profile? {
        val profile = Profile(
            name = data.optString("uname"),
            mid = data.optLong("mid").takeIf { it > 0L }?.toString().orEmpty(),
            // 头像地址可能还带 `http://` 与规格后缀，由 `BiliAvatar` 统一归一。
            avatar = data.optString("face"),
        )
        return profile.takeIf {
            it.name.isNotEmpty() || it.mid.isNotEmpty() || it.avatar.isNotEmpty()
        }
    }

    private fun jsonOf(body: String): JSONObject = try {
        JSONObject(body)
    } catch (_: Exception) {
        throw IllegalStateException("接口返回的内容无法解析。")
    }

    /** 一次请求的产物：响应体与响应头。登录态在响应头里，光拿 body 不够用。 */
    internal class Response(
        val body: String,
        val headerFields: Map<String, List<String>>,
    )

    /** 统一的请求入口：带浏览器 UA / Referer / 本地 Cookie，并顺手收下服务端下发的匿名 Cookie。 */
    internal fun request(url: String, method: String = "GET", form: String? = null): Response {
        val connection = URI.create(url).toURL().openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = method
            connection.setRequestProperty("User-Agent", UserAgent)
            connection.setRequestProperty("Referer", Referer)
            BiliAccount.cookieHeader.takeIf { it.isNotEmpty() }?.let { cookie ->
                connection.setRequestProperty("Cookie", cookie)
            }
            if (form != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                connection.outputStream.use { it.write(form.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            // 头字段要在关连接前取：harvestAnonymous 与登录 Cookie 解析都靠它。
            val headers = connection.headerFields
            BiliAccount.harvestAnonymous(headers)
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IllegalStateException("登录接口请求失败（HTTP $status）。")
            Response(body = body, headerFields = headers)
        } finally {
            connection.disconnect()
        }
    }
}
