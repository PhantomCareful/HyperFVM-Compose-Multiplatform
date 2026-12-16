package com.careful.hyperfvm.compose.data.bilibili

import com.careful.hyperfvm.compose.platform.Logs
import com.careful.hyperfvm.compose.platform.loginDeviceName
import com.careful.hyperfvm.compose.platform.loginDevicePlatform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLDecoder
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.RSAPublicKeySpec
import java.security.spec.X509EncodedKeySpec
import java.time.LocalDateTime
import java.util.Base64
import javax.crypto.Cipher

/**
 * 哔哩哔哩 App 端的手机短信验证码登录（参考 PiliPlus 的实现）。
 *
 * 走 passport 的短信接口：`sms/send` 发验证码、`login/sms` 提交验证码登录。
 * 与网页扫码不同，短信接口要求 App 请求签名（appkey + 参数按 key 排序后拼 appsec 取 md5）
 * 与一整套 App 请求头（app-key / buvid / trace-id 等）；服务端风控要求人机验证时，
 * 发码接口会返回极验参数，需要在 WebView 里过极验后带验证结果重发。
 *
 * 密码与验证码都不碰：发码与登录都只发给 bilibili 官方接口，登录成功后拿到的
 * Cookie 统一交给 [BiliAccount] 保存。
 */
internal object BiliSmsLoginApi {

    /** 一次发码请求的结果。 */
    sealed interface SendResult {
        /** 发码成功；[captchaKey] 提交验证码登录时要原样带上。 */
        data class Sent(val captchaKey: String) : SendResult

        /** 服务端要求先过极验：弹出验证界面，通过后带 [GeetestProof] 重新发码。 */
        data class NeedsCaptcha(val challenge: GeetestChallenge) : SendResult

        /** 接口或网络异常；[message] 直接拿去当界面提示。 */
        data class Failed(val message: String) : SendResult
    }

    /** 短信验证码登录的结果。 */
    sealed interface LoginResult {
        /** 登录成功，Cookie 与账号资料已经存进 [BiliAccount]。 */
        data object Success : LoginResult

        /** 接口或网络异常；[message] 直接拿去当界面提示。 */
        data class Failed(val message: String) : LoginResult
    }

    private const val Tag = "BiliSmsLoginApi"

    private const val SendUrl = "https://passport.bilibili.com/x/passport-login/sms/send"
    private const val LoginUrl = "https://passport.bilibili.com/x/passport-login/login/sms"
    private const val WebKeyUrl = "https://passport.bilibili.com/x/passport-login/web/key"
    private const val PreCaptureUrl = "https://passport.bilibili.com/x/safecenter/captcha/pre"

    /** App 接口的固定签名参数与请求头（Android HD 版），与 PiliPlus 保持一致；设备名取本机实际设备。 */
    private const val AppKey = "dfca71928277209b"
    private const val AppSec = "b5475a8825547a4fc26c7d518eaaa02e"
    private const val Statistics = "{\"appId\":5,\"platform\":3,\"version\":\"2.0.1\",\"abtest\":\"\"}"
    private const val AppKeyHeader = "android_hd"
    private const val AppBuild = "2001100"
    private const val TraceId = "11111111111111111111111111111111:1111111111111111:0:0"
    private const val AppUserAgent =
        "Mozilla/5.0 BiliDroid/2.0.1 (bbcallen@gmail.com) os/android model/android_hd " +
            "mobi_app/android_hd build/2001100 channel/master innerVer/2001100 osVer/15 network/2"
    private const val FromPv = "main.my-information.my-login.0.click"
    private const val FromUrl = "bilibili://user_center/mine"

    private const val ConnectTimeoutMs = 10_000
    private const val ReadTimeoutMs = 15_000

    private val random = SecureRandom()

    /** 设备标识：进程内生成一次即可，与 PiliPlus 的静态 `deviceId` 同语义。 */
    private val deviceId: String by lazy { generateDeviceId() }

    /**
     * 发送短信验证码。
     *
     * [proof] 为 null 时是第一次请求：服务端若要求人机验证会返回 [SendResult.NeedsCaptcha]；
     * 用户过完极验后把拿到的 [GeetestProof] 传进来重发一次，这次会带上极验结果。
     */
    suspend fun sendCode(tel: String, cid: Int, proof: GeetestProof? = null): SendResult =
        withContext(Dispatchers.IO) {
            try {
                val buvid = BiliAccount.anonymousBuvid
                val nowMillis = System.currentTimeMillis()
                val params = mutableMapOf(
                    "build" to AppBuild,
                    "buvid" to buvid,
                    "c_locale" to "zh_CN",
                    "channel" to "master",
                    "cid" to cid.toString(),
                    "disable_rcmd" to "0",
                    // 会话标识：buvid + 毫秒时间戳的 md5，与 PiliPlus 同算法。
                    "login_session_id" to md5Hex(buvid + nowMillis.toString()),
                    "local_id" to buvid,
                    "mobi_app" to AppKeyHeader,
                    "platform" to "android",
                    "s_locale" to "zh_CN",
                    "statistics" to Statistics,
                    "tel" to tel,
                    "ts" to (nowMillis / 1000L).toString(),
                )
                if (proof != null) {
                    params["gee_challenge"] = proof.challenge
                    params["gee_seccode"] = proof.seccode
                    params["gee_validate"] = proof.validate
                    params["recaptcha_token"] = proof.token
                }
                sign(params)
                val root = jsonOf(request(SendUrl, method = "POST", form = params).body)
                val code = root.optInt("code", -1)
                val data = root.optJSONObject("data")
                val recaptchaUrl = data?.optString("recaptcha_url").orEmpty()
                if (code == 0 && recaptchaUrl.isEmpty()) {
                    val captchaKey = data?.optString("captcha_key").orEmpty()
                    if (captchaKey.isEmpty()) {
                        SendResult.Failed("验证码接口未返回会话标识，请稍后重试。")
                    } else {
                        SendResult.Sent(captchaKey)
                    }
                } else if (code == 0 || code == -105) {
                    // 风控要求人机验证：极验参数一般在 recaptcha_url 的查询串里，
                    // 解析不出来（或已失效）再去 safecenter 的 preCapture 接口要一次。
                    val challenge = challengeOf(recaptchaUrl) ?: preCapture()
                    if (challenge != null) {
                        SendResult.NeedsCaptcha(challenge)
                    } else {
                        SendResult.Failed("获取验证码失败，请稍后重试或使用扫码登录。")
                    }
                } else {
                    SendResult.Failed(rootMessage(root, "发送验证码失败，请稍后重试。"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logs.w(Tag, "sendCode failed: ${e.message}")
                SendResult.Failed(e.message ?: "发送验证码失败，请稍后重试。")
            }
        }

    /**
     * 用收到的短信验证码登录。
     *
     * 先用 web/key 拿 RSA 公钥，把随机字符串加密成 `dt` 参数（设备指纹），
     * 再带上发码时拿到的 [captchaKey] 提交；成功后 Cookie 存进 [BiliAccount]
     * 并拉一次 nav 补齐昵称与头像。
     */
    suspend fun login(tel: String, cid: Int, code: String, captchaKey: String): LoginResult =
        withContext(Dispatchers.IO) {
            try {
                val buvid = BiliAccount.anonymousBuvid
                val publicKey = fetchWebKey()
                val params = mutableMapOf(
                    "bili_local_id" to deviceId,
                    "build" to AppBuild,
                    "buvid" to buvid,
                    "c_locale" to "zh_CN",
                    "captcha_key" to captchaKey,
                    "channel" to "master",
                    "cid" to cid.toString(),
                    "code" to code,
                    "device" to "phone",
                    "device_id" to deviceId,
                    "device_name" to loginDeviceName,
                    "device_platform" to loginDevicePlatform,
                    "disable_rcmd" to "0",
                    // dt 是 RSA 加密后的 base64；与 PiliPlus 一样先 encodeComponent 再进表单，
                    // 表单编解码往返后服务端拿到的仍是 base64 原文。
                    "dt" to encodeComponent(rsaEncrypt(publicKey)),
                    "from_pv" to FromPv,
                    "from_url" to encodeComponent(FromUrl),
                    "local_id" to buvid,
                    "mobi_app" to AppKeyHeader,
                    "platform" to "android",
                    "s_locale" to "zh_CN",
                    "statistics" to Statistics,
                    "tel" to tel,
                )
                sign(params)
                val root = jsonOf(request(LoginUrl, method = "POST", form = params).body)
                val data = root.optJSONObject("data")
                if (root.optInt("code", -1) != 0 || data == null) {
                    return@withContext LoginResult.Failed(rootFailureMessage(root, data))
                }
                val tokenInfo = data.optJSONObject("token_info")
                val cookieInfo = data.optJSONObject("cookie_info")
                if (tokenInfo == null || cookieInfo == null) {
                    // 登录环境有风险时接口回 code=0 但 token/cookie 为空，附带具体原因。
                    return@withContext LoginResult.Failed(rootFailureMessage(root, data))
                }
                val cookies = readLoginCookies(cookieInfo)
                if (cookies["SESSDATA"].isNullOrEmpty()) {
                    Logs.w(Tag, "login success without SESSDATA")
                    return@withContext LoginResult.Failed("登录信息解析失败，请重试。")
                }
                BiliAccount.saveLogin(
                    cookies = cookies,
                    refreshToken = tokenInfo.optString("refresh_token").takeIf { it.isNotBlank() },
                )
                BiliLoginApi.refreshProfile()
                LoginResult.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logs.w(Tag, "login failed: ${e.message}")
                LoginResult.Failed(e.message ?: "登录失败，请稍后重试。")
            }
        }

    /**
     * App 请求签名：补上 appkey 与当前秒级时间戳，按 key 字典序拼成查询串，
     * 末尾拼 appsec 取 md5（小写十六进制）。
     *
     * 查询串里的百分号编码必须和 Dart 的 `Uri.encodeComponent` 一样用大写十六进制
     * （`%7B` 而不是 `%7b`），否则服务端验签不过，直接回「签名错误」。
     */
    private fun sign(params: MutableMap<String, String>) {
        params["appkey"] = AppKey
        params["ts"] = (System.currentTimeMillis() / 1000L).toString()
        val query = params.entries
            .sortedBy { it.key }
            .joinToString("&") { (key, value) -> "${encodeComponent(key)}=${encodeComponent(value)}" }
        params["sign"] = md5Hex(query + AppSec)
    }

    /** 取登录用的 RSA 公钥（web/key 返回的 PEM），失败抛带可读信息的异常。 */
    private fun fetchWebKey(): PublicKey {
        val root = jsonOf(BiliLoginApi.request(WebKeyUrl).body)
        if (root.optInt("code") != 0) {
            throw IllegalStateException(rootMessage(root, "获取加密公钥失败，请稍后重试。"))
        }
        val pem = root.optJSONObject("data")?.optString("key").orEmpty()
        val key = if (pem.isBlank()) null else parsePublicKey(pem)
        return key ?: throw IllegalStateException("获取加密公钥失败，请稍后重试。")
    }

    /** 解析公钥 PEM：兼容 X.509 `BEGIN PUBLIC KEY` 与 PKCS#1 `BEGIN RSA PUBLIC KEY` 两种格式。 */
    private fun parsePublicKey(pem: String): PublicKey? {
        val base64 = pem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("-----BEGIN RSA PUBLIC KEY-----", "")
            .replace("-----END RSA PUBLIC KEY-----", "")
            .replace(Regex("\\s"), "")
        val der = try {
            Base64.getDecoder().decode(base64)
        } catch (_: IllegalArgumentException) {
            return null
        }
        val factory = KeyFactory.getInstance("RSA")
        return try {
            factory.generatePublic(X509EncodedKeySpec(der))
        } catch (_: Exception) {
            val pkcs1 = parsePkcs1Key(der) ?: return null
            try {
                factory.generatePublic(pkcs1)
            } catch (_: Exception) {
                null
            }
        }
    }

    /** 从 PKCS#1 公钥 DER（SEQUENCE { INTEGER n, INTEGER e }）里读出 [RSAPublicKeySpec]。 */
    private fun parsePkcs1Key(der: ByteArray): RSAPublicKeySpec? {
        if (der.isEmpty() || der[0].toInt() != 0x30) return null
        val (_, sequenceStart) = readDerLength(der, 1) ?: return null
        var pos = sequenceStart
        if (pos >= der.size || der[pos].toInt() != 0x02) return null
        val (modulusLength, modulusStart) = readDerLength(der, pos + 1) ?: return null
        if (modulusStart + modulusLength > der.size) return null
        val modulus = java.math.BigInteger(1, der.copyOfRange(modulusStart, modulusStart + modulusLength))
        pos = modulusStart + modulusLength
        if (pos >= der.size || der[pos].toInt() != 0x02) return null
        val (exponentLength, exponentStart) = readDerLength(der, pos + 1) ?: return null
        if (exponentStart + exponentLength > der.size) return null
        val exponent = java.math.BigInteger(1, der.copyOfRange(exponentStart, exponentStart + exponentLength))
        return RSAPublicKeySpec(modulus, exponent)
    }

    /** 读 DER 的长度字段：返回（长度, 内容起始下标），格式不对返回 null。 */
    private fun readDerLength(der: ByteArray, offset: Int): Pair<Int, Int>? {
        if (offset >= der.size) return null
        val first = der[offset].toInt() and 0xFF
        if (first < 0x80) return first to (offset + 1)
        val count = first and 0x7F
        if (count == 0 || count > 4 || offset + count >= der.size) return null
        var length = 0
        for (index in 0 until count) {
            length = (length shl 8) or (der[offset + 1 + index].toInt() and 0xFF)
        }
        if (offset + 1 + count > der.size) return null
        return length to (offset + 1 + count)
    }

    /** 随机 16 位字母数字串用 RSA 公钥加密后转 Base64（`dt` 参数）。 */
    private fun rsaEncrypt(publicKey: PublicKey): String {
        val plain = randomString(16)
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        return Base64.getEncoder().encodeToString(cipher.doFinal(plain.toByteArray(Charsets.UTF_8)))
    }

    /** 16 位随机字母数字串（PiliPlus 的 `generateRandomString(16)`）。 */
    private fun randomString(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return buildString(length) {
            repeat(length) { append(chars[random.nextInt(chars.length)]) }
        }
    }

    /**
     * 生成 34 位设备标识（PiliPlus 的 `genDeviceId`）：
     * 16 随机字节 + 7 个时间 BCD 字节（年/100、年%100、月、日、时、分、秒）+ 8 随机字节，
     * 再把 31 字节的 md5 与两字节校验和（各字节之和的低 8 位）拼在一起。
     */
    private fun generateDeviceId(): String {
        val bytes = ByteArray(31)
        val head = ByteArray(16).also { random.nextBytes(it) }
        head.copyInto(bytes, 0)
        val now = LocalDateTime.now()
        val timeValues = intArrayOf(
            now.year / 100,
            now.year % 100,
            now.monthValue,
            now.dayOfMonth,
            now.hour,
            now.minute,
            now.second,
        )
        for ((index, value) in timeValues.withIndex()) {
            bytes[16 + index] = (((value / 10) shl 4) or (value % 10)).toByte()
        }
        val tail = ByteArray(8).also { random.nextBytes(it) }
        tail.copyInto(bytes, 23)
        val check = (bytes.sumOf { it.toInt() and 0xFF } and 0xFF).toString(16).padStart(2, '0')
        return md5Hex(bytes) + check
    }

    /**
     * 从 `recaptcha_url` 的查询串里解析极验参数。
     *
     * 三项（gt / challenge / token）缺一不可；缺了返回 null，由调用方走 preCapture 兜底。
     */
    private fun challengeOf(url: String): GeetestChallenge? {
        if (url.isBlank()) return null
        val query = url.substringAfter('?', "").substringBefore('#')
        if (query.isEmpty()) return null
        val params = mutableMapOf<String, String>()
        query.split('&').forEach { pair ->
            if (pair.isEmpty()) return@forEach
            val key = decodeComponent(pair.substringBefore('='))
            val value = decodeComponent(pair.substringAfter('=', ""))
            if (key.isNotEmpty()) params[key] = value
        }
        val gt = params["gee_gt"].orEmpty()
        val challenge = params["gee_challenge"].orEmpty()
        val token = params["recaptcha_token"].orEmpty()
        if (gt.isEmpty() || challenge.isEmpty() || token.isEmpty()) return null
        return GeetestChallenge(gt = gt, challenge = challenge, token = token)
    }

    /**
     * safecenter 的兜底接口：发码接口没给出有效的极验参数时，再要一次。
     *
     * 这是网页侧接口（PiliPlus 用默认的网页请求调它），所以走 [BiliLoginApi.request]
     * 带着浏览器 UA 与本地 Cookie；失败返回 null，由调用方给出统一提示。
     */
    private fun preCapture(): GeetestChallenge? = try {
        val root = jsonOf(BiliLoginApi.request(PreCaptureUrl, method = "POST").body)
        if (root.optInt("code") != 0) {
            Logs.w(Tag, "preCapture failed: ${root.optString("message")}")
            null
        } else {
            val data = root.optJSONObject("data")
            val gt = data?.optString("gee_gt").orEmpty()
            val challenge = data?.optString("gee_challenge").orEmpty()
            val token = data?.optString("recaptcha_token").orEmpty()
            if (gt.isEmpty() || challenge.isEmpty() || token.isEmpty()) {
                null
            } else {
                GeetestChallenge(gt = gt, challenge = challenge, token = token)
            }
        }
    } catch (e: Exception) {
        Logs.w(Tag, "preCapture failed: ${e.message}")
        null
    }

    /** 把登录接口返回的 `cookie_info.cookies` 数组读成 name → value 映射。 */
    private fun readLoginCookies(cookieInfo: JSONObject): Map<String, String> = buildMap {
        val array = cookieInfo.optJSONArray("cookies") ?: return@buildMap
        for (index in 0 until array.length()) {
            val cookie = array.optJSONObject(index) ?: continue
            val name = cookie.optString("name")
            val value = cookie.optString("value")
            if (name.isNotEmpty() && value.isNotEmpty()) put(name, value)
        }
    }

    /** 响应根对象里的可读错误：`message` 为空或是 "0" 时用兜底文案。 */
    private fun rootMessage(root: JSONObject, fallback: String): String =
        root.optString("message").takeUnless { it.isBlank() || it == "0" } ?: fallback

    /** 登录失败提示：优先用 `data.message`（风控 / 验证码错误的具体原因），再退到根 message。 */
    private fun rootFailureMessage(root: JSONObject, data: JSONObject?): String {
        val dataMessage = data?.optString("message").orEmpty()
        if (dataMessage.isNotBlank() && dataMessage != "0") return dataMessage
        return rootMessage(root, "登录失败，请稍后重试。")
    }

    private fun jsonOf(body: String): JSONObject = try {
        JSONObject(body)
    } catch (_: Exception) {
        throw IllegalStateException("接口返回的内容无法解析。")
    }

    private fun decodeComponent(value: String): String = try {
        URLDecoder.decode(value, "UTF-8")
    } catch (_: IllegalArgumentException) {
        value
    }

    /** 一次请求的产物：登录 Cookie 在响应体里，只需要 body。 */
    private class Response(val body: String)

    /**
     * App 接口的请求入口：带一整套 App 请求头与表单 body。
     *
     * 与网页请求（[BiliLoginApi]）的区别：不附带网页 Cookie，`buvid` 走请求头；
     * 表单 body 按 App 的规则重新编码（[encodeFormValue]）。
     */
    private fun request(url: String, method: String = "GET", form: Map<String, String>? = null): Response {
        val connection = URI.create(url).toURL().openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = ConnectTimeoutMs
            connection.readTimeout = ReadTimeoutMs
            connection.requestMethod = method
            connection.setRequestProperty("buvid", BiliAccount.anonymousBuvid)
            connection.setRequestProperty("env", "prod")
            connection.setRequestProperty("app-key", AppKeyHeader)
            connection.setRequestProperty("User-Agent", AppUserAgent)
            connection.setRequestProperty("x-bili-trace-id", TraceId)
            connection.setRequestProperty("x-bili-aurora-eid", "")
            connection.setRequestProperty("x-bili-aurora-zone", "")
            connection.setRequestProperty("bili-http-engine", "cronet")
            if (form != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=utf-8")
                val body = form.entries.joinToString("&") { (key, value) ->
                    "${encodeFormValue(key)}=${encodeFormValue(value)}"
                }
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IllegalStateException("登录接口请求失败（HTTP $status）。")
            Response(body)
        } finally {
            connection.disconnect()
        }
    }
}

/** MD5 的十六进制小写串：签名、设备标识与登录会话 id 都从这里算。 */
internal fun md5Hex(input: ByteArray): String {
    val digest = MessageDigest.getInstance("MD5").digest(input)
    return buildString(digest.size * 2) {
        for (byte in digest) {
            val value = byte.toInt() and 0xFF
            append(HexDigits[value shr 4])
            append(HexDigits[value and 0x0F])
        }
    }
}

/** MD5 的十六进制小写串（输入按 UTF-8 编码）。 */
internal fun md5Hex(input: String): String = md5Hex(input.toByteArray(Charsets.UTF_8))

private const val HexDigits = "0123456789abcdef"

/** 百分号编码用的十六进制：与 Dart 的 `Uri.encodeComponent` 一致用大写；MD5 签名仍是小写。 */
private const val UpperHexDigits = "0123456789ABCDEF"

/**
 * 按 Dart `Uri.encodeComponent` 的规则编码：空格是 `%20`，
 * 非保留字符与 Dart 一致保留 `A-Za-z0-9-_.!~*'()`，其余 UTF-8 字节写成 `%XX` 大写。
 */
private fun encodeComponent(value: String): String = buildString {
    for (byte in value.toByteArray(Charsets.UTF_8)) {
        val code = byte.toInt() and 0xFF
        val ch = code.toChar()
        if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch in "-_.!~*'()") {
            append(ch)
        } else {
            append('%')
            append(UpperHexDigits[code shr 4])
            append(UpperHexDigits[code and 0x0F])
        }
    }
}

/**
 * 表单 body 里的编码：与 Dart `Uri.encodeQueryComponent` 一致，
 * 比 [encodeComponent] 只多一条「空格写成 `+`」。
 */
private fun encodeFormValue(value: String): String = buildString {
    for (byte in value.toByteArray(Charsets.UTF_8)) {
        val code = byte.toInt() and 0xFF
        val ch = code.toChar()
        when {
            ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch in "-_.!~*'()" -> append(ch)
            ch == ' ' -> append('+')
            else -> {
                append('%')
                append(UpperHexDigits[code shr 4])
                append(UpperHexDigits[code and 0x0F])
            }
        }
    }
}
