package com.careful.hyperfvm.compose.data.bilibili

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.KeyValueStore
import java.security.SecureRandom
import java.util.Locale

/**
 * 本机的哔哩哔哩登录态。
 *
 * 扫码登录换来的 Cookie 只存在本机（Android 是 SharedPreferences，桌面是属性文件），
 * 用途是给公告这类接口请求带上账号身份：未登录时它们被 -352 / -509 风控拦下的概率
 * 高得多，登录后同一台设备上基本只剩「请求过快」这一种限制。
 *
 * 落盘只挑需要的几枚（见 [TrackedCookies]）：`SESSDATA` / `bili_jct` 是登录凭证，
 * `DedeUserID*` 与 `sid` 拼登录态。`buvid3` / `buvid4` / `b_nut` 是匿名设备标识，
 * 登录前就会下发，退出登录时保留，请求看起来更像真实浏览器。
 *
 * 状态用 [mutableStateOf] 承载：扫码成功后页面不必手动刷新，读 [isLoggedIn] 的地方
 * 会跟着重组。网络线程写入、界面线程读取，Compose 的快照机制本身就允许跨线程写。
 */
object BiliAccount {

    private const val PrefsName = "hyperfvm_bilibili"
    private const val KeyCookies = "cookies"
    private const val KeyRefreshToken = "refreshToken"
    private const val KeyUserName = "userName"
    private const val KeyMid = "mid"
    private const val KeyAvatar = "avatar"
    private const val KeyBuvid = "buvid"

    /** 登录态相关的 Cookie：只认这几枚，别的（统计、推荐位）一概不存。 */
    private val TrackedCookies = listOf(
        "SESSDATA",
        "bili_jct",
        "DedeUserID",
        "DedeUserID__ckMd5",
        "sid",
    )

    /** 匿名 Cookie：登录前就可能下发，退出登录时保留。 */
    private val AnonymousCookies = listOf("buvid3", "buvid4", "b_nut")

    /** 绑定在第一次 [init] 上；进程内不再更换（AppEnv 在启动时就固定了）。 */
    private var store: KeyValueStore? = null

    /** App 登录接口用的匿名设备标识（buvid），首次使用时生成并落盘，退出登录也不清。 */
    private var buvid = ""

    private val secureRandom = SecureRandom()

    /** 全部 Cookie（登录 + 匿名）。 */
    var cookies by mutableStateOf(emptyMap<String, String>())
        private set

    /** 扫码登录到的昵称；未登录或拉取失败时为空。 */
    var userName by mutableStateOf("")
        private set

    /** 扫码登录到的 UID；未登录或拉取失败时为空。 */
    var mid by mutableStateOf("")
        private set

    /** 扫码登录到的头像地址；未登录或拉取失败时为空，界面回退到默认图标。 */
    var avatar by mutableStateOf("")
        private set

    /**
     * 是否检测到登录态已经失效（账号在别处退出 / Cookie 过期）。
     *
     * 与「从未登录」区分开：公告页 / 合集页据此在顶部亮一张WarningCard提醒重新登录，
     * 而不是重启后又退回未登录的普通提示。重新登录（[saveLogin]）或手动退出
     * （[clear]）都会把它清掉。
     */
    var sessionExpired by mutableStateOf(false)
        private set

    /** 是否持有可用的登录凭证。 */
    val isLoggedIn: Boolean
        get() = !cookies["SESSDATA"].isNullOrEmpty()

    /** 拼进请求头的 Cookie 串；未登录时只剩匿名 Cookie（可能为空串）。 */
    val cookieHeader: String
        get() = cookies.entries.joinToString("; ") { (name, value) -> "$name=$value" }

    /**
     * App 登录接口用的匿名设备标识 `buvid`。
     *
     * 与网页下发的 `buvid3` 不是一回事：按 PiliPlus 的算法本地生成一次
     * （`XY` + 3 个校验位 + 32 位 md5 大写，共 37 位），落盘后固定复用；
     * 它是设备级的匿名标识，退出登录时不清理。
     */
    val anonymousBuvid: String
        get() = ensureBuvid()

    @Synchronized
    private fun ensureBuvid(): String {
        buvid.takeIf { it.isNotEmpty() }?.let { return it }
        val md5 = md5Hex(ByteArray(16).also { secureRandom.nextBytes(it) }).uppercase(Locale.US)
        val generated = "XY${md5[2]}${md5[12]}${md5[22]}$md5"
        buvid = generated
        store?.also { prefs ->
            prefs.putString(KeyBuvid, generated)
            prefs.commit()
        }
        return generated
    }

    /** 首次调用时从磁盘读回登录态；重复调用直接返回，进程内只读一次。 */
    fun init(env: AppEnv) {
        if (store != null) return
        val prefs = env.prefs(PrefsName)
        store = prefs
        cookies = parseCookieHeader(prefs.getString(KeyCookies, null))
        userName = prefs.getString(KeyUserName, "").orEmpty()
        mid = prefs.getString(KeyMid, "").orEmpty()
        avatar = prefs.getString(KeyAvatar, "").orEmpty()
        buvid = prefs.getString(KeyBuvid, "").orEmpty()
    }

    /**
     * 扫码登录成功：换上新的登录 Cookie 并记住续期令牌。
     *
     * 匿名 Cookie 保留原值——它们和账号无关，重新拿一遍反而会让设备指纹漂移。
     */
    fun saveLogin(cookies: Map<String, String>, refreshToken: String?) {
        val keep = this.cookies.filterKeys { it in AnonymousCookies }
        val tracked = cookies.filterKeys { it in TrackedCookies }
        persist(keep + tracked)
        // 新登录凭证进来，「已过期」的提示自动收起。
        sessionExpired = false
        store?.also { prefs ->
            prefs.putString(KeyRefreshToken, refreshToken)
            prefs.commit()
        }
    }

    /** 登录后从 nav 接口拿到的昵称、UID 与头像地址。 */
    fun saveProfile(name: String, uid: String, avatarUrl: String = "") {
        if (name.isNotBlank()) userName = name
        if (uid.isNotBlank()) mid = uid
        // 头像地址服务端没给（拉取失败 / 账号没设头像）时保留旧值，不把已有头像抹掉。
        if (avatarUrl.isNotBlank()) avatar = avatarUrl
        if (userName.isBlank() && mid.isBlank() && avatar.isBlank()) return
        store?.also { prefs ->
            prefs.putString(KeyUserName, userName)
            prefs.putString(KeyMid, mid)
            prefs.putString(KeyAvatar, avatar)
            prefs.commit()
        }
    }

    /**
     * 从响应头里捡匿名 Cookie。
     *
     * 哔哩哔哩的接口第一次被访问时会下发 `buvid3` / `buvid4`，之后请求都带着它们；
     * 我们不开 WebView，拿不到浏览器的这套标识，只能从响应头里补。
     *
     * @param headerFields [java.net.HttpURLConnection.getHeaderFields]，状态行的键是 null。
     */
    fun harvestAnonymous(headerFields: Map<String, List<String>>) {
        val merged = cookies.toMutableMap()
        var changed = false
        eachSetCookie(headerFields) { raw ->
            for (tracked in AnonymousCookies) {
                val value = cookieValueOf(raw, tracked) ?: continue
                if (merged[tracked] != value) {
                    merged[tracked] = value
                    changed = true
                }
            }
        }
        if (changed) persist(merged)
    }

    /**
     * 从响应头里摘出登录 Cookie。
     *
     * 扫码确认后，`SESSDATA` / `bili_jct` / `DedeUserID` 这批登录态就随 poll 的响应头下发
     * （与网页端跳转登录链接后浏览器收到的 Set-Cookie 同源），`data.url` 的查询串反而可能
     * 什么都不带。这里只认 [TrackedCookies]，取到之后由调用方交给 [saveLogin] 落盘。
     * 必须在读 body 之前调用（HttpURLConnection 关流后头字段就没了）。
     *
     * @param headerFields [java.net.HttpURLConnection.getHeaderFields]，状态行的键是 null。
     */
    fun loginCookiesFrom(headerFields: Map<String, List<String>>): Map<String, String> = buildMap {
        eachSetCookie(headerFields) { raw ->
            for (tracked in TrackedCookies) {
                cookieValueOf(raw, tracked)?.let { put(tracked, it) }
            }
        }
    }

    /** 退出登录 / 登录失效：抹掉登录 Cookie 与昵称，匿名 Cookie 留着继续用。 */
    fun clear() {
        persist(cookies.filterKeys { it in AnonymousCookies })
        userName = ""
        mid = ""
        avatar = ""
        // 手动退出不算「过期」，不该在公告页留下提醒。
        sessionExpired = false
        store?.also { prefs ->
            prefs.remove(KeyRefreshToken)
            prefs.putString(KeyUserName, null)
            prefs.putString(KeyMid, null)
            prefs.putString(KeyAvatar, null)
            prefs.commit()
        }
    }

    /**
     * 服务端判定登录态失效：清掉登录信息，并留下「刚过期」的标记。
     *
     * 公告页 / 合集页读 [sessionExpired] 在顶部亮一张WarningCard，提醒用户重新登录；
     * 重新扫码成功后 [saveLogin] 会把标记清掉。
     */
    fun markExpired() {
        clear()
        sessionExpired = true
    }

    /** 状态与磁盘一起换，避免两处不一致。 */
    private fun persist(value: Map<String, String>) {
        cookies = value
        store?.also { prefs ->
            prefs.putString(
                KeyCookies,
                value.entries.joinToString("; ") { (name, cookie) -> "$name=$cookie" },
            )
            prefs.commit()
        }
    }

    /** 遍历响应头里每一条 `Set-Cookie` 的值。 */
    private inline fun eachSetCookie(
        headerFields: Map<String, List<String>>,
        action: (raw: String) -> Unit,
    ) {
        headerFields.forEach { (rawName, values) ->
            // 头字段里的状态行（`HTTP/1.1 200 OK`）在 Java 侧是挂在 null 键上的，
            // 类型标注看不出这一点，只能按可空处理。
            val name: String? = rawName
            if (name == null || !name.equals("Set-Cookie", ignoreCase = true)) return@forEach
            values.forEach(action)
        }
    }

    /**
     * 从一条 `Set-Cookie` 里取出某个 Cookie 的值；没有这一条时返回 null。
     *
     * 值只按分号截断，不把逗号当分隔符：`SESSDATA` 是「base64,timestamp,校验」三段拼的，
     * 服务端偶尔会下发裸逗号，按逗号截断只会拿到半截值。
     */
    private fun cookieValueOf(rawHeader: String, name: String): String? {
        val match = Regex("(?:^|[;,]\\s*)${Regex.escape(name)}=([^;]*)").find(rawHeader)
            ?: return null
        return match.groupValues[1].trim().takeIf { it.isNotEmpty() }
    }

    /** `name=value; name=value` 形式的落盘串；坏掉的段落直接跳过。 */
    private fun parseCookieHeader(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return buildMap {
            raw.split(';').forEach { pair ->
                val name = pair.substringBefore('=', "").trim()
                val value = pair.substringAfter('=', "").trim()
                if (name.isNotEmpty() && value.isNotEmpty()) put(name, value)
            }
        }
    }
}
