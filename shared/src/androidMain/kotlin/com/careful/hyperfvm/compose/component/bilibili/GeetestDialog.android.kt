package com.careful.hyperfvm.compose.component.bilibili

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.careful.hyperfvm.compose.data.bilibili.GeetestChallenge
import com.careful.hyperfvm.compose.data.bilibili.GeetestProof
import org.json.JSONObject
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Close

/** 极验页面按手机形态投放：用移动版 Chrome UA，桌面 UA 会拿到不适配的验证形态。 */
private const val MobileUserAgent =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

/** JS 桥的名字：极验页面里的 `R` 函数往这里回调。 */
private const val BridgeName = "HyperFVMBridge"

/**
 * Android 侧的极验验证弹窗：全屏 [Dialog] + 系统 [WebView]。
 *
 * 页面与原生之间只走一个 JS 桥（[GeetestBridge]）：极验页面白底、关闭缓存与
 * DOM 存储，和 PiliPlus 的 WebView 设置保持一致；页面内的链接跳转留在 WebView 里，
 * 不拉起外部浏览器。验证界面由极验自己提供，左上角的关闭按钮由原生层兜底。
 *
 * 生命周期：Dialog 关闭时 [WebView] 从视图树摘出并销毁，避免渲染进程常驻内存；
 * 一次验证只回调一次（[finished] 守卫），成功后用户再点关闭不会重复触发发码。
 */
@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
@Composable
actual fun GeetestDialog(
    challenge: GeetestChallenge,
    onSuccess: (GeetestProof) -> Unit,
    onFailed: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val currentSuccess = rememberUpdatedState(onSuccess)
    val currentFailed = rememberUpdatedState(onFailed)
    val currentDismiss = rememberUpdatedState(onDismissRequest)
    // JS 桥回调在后台线程里，切回主线程再读写 Compose 状态。
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var finished by remember(challenge) { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    Dialog(
        onDismissRequest = { currentDismiss.value() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(AndroidColor.WHITE)
                        settings.apply {
                            javaScriptEnabled = true
                            // 极验只要 JS 与网络，存储、文件访问一概不给。
                            domStorageEnabled = false
                            databaseEnabled = false
                            allowFileAccess = false
                            allowContentAccess = false
                            javaScriptCanOpenWindowsAutomatically = false
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            cacheMode = WebSettings.LOAD_NO_CACHE
                            forceDark = WebSettings.FORCE_DARK_OFF
                            userAgentString = MobileUserAgent
                        }
                        clearCache(true)
                        // 页面内资源与跳转都留在 WebView 里，不拉起外部浏览器。
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: WebResourceRequest,
                            ): Boolean = false
                        }
                        addJavascriptInterface(
                            GeetestBridge { name, payload ->
                                mainHandler.post {
                                    when (name) {
                                        "success" -> {
                                            if (finished) return@post
                                            finished = true
                                            val proof = parseProof(payload, challenge.token)
                                            if (proof != null) {
                                                currentSuccess.value(proof)
                                            } else {
                                                currentFailed.value("验证结果不完整，请重试")
                                            }
                                        }
                                        "load_error" -> {
                                            if (finished) return@post
                                            finished = true
                                            currentFailed.value("加载验证码失败，请稍后重试或使用扫码登录")
                                        }
                                        "close" -> {
                                            if (!finished) currentDismiss.value()
                                        }
                                        // 单次验证失败（如滑错、网络抖动）：验证界面留在原地可重试。
                                        else -> Unit
                                    }
                                }
                            },
                            BridgeName,
                        )
                        loadDataWithBaseURL(
                            "https://passport.bilibili.com/",
                            geetestHtml(challenge.gt, challenge.challenge),
                            "text/html",
                            "utf-8",
                            null,
                        )
                        webView = this
                    }
                },
            )
            // 左上角关闭按钮：极验页面本身不一定有取消入口，原生层兜底一个。
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0x66000000))
                    .clickable { currentDismiss.value() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MiuixIcons.Basic.Close,
                    contentDescription = "关闭安全验证",
                    modifier = Modifier.size(20.dp),
                    tint = Color.White,
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.let { view ->
                // 与 AppWebView 的销毁同款：先从父容器摘出再 destroy，避免附件状态销毁的警告。
                (view.parent as? ViewGroup)?.removeView(view)
                view.stopLoading()
                view.removeJavascriptInterface(BridgeName)
                view.destroy()
            }
            webView = null
        }
    }
}

/**
 * 极验 JS 桥：WebView 只认 public 的 `@JavascriptInterface` 方法，
 * 单独成类免得匿名对象在个别系统版本上的可见性问题。
 */
private class GeetestBridge(private val onMessage: (String?, String?) -> Unit) {
    @JavascriptInterface
    fun postMessage(name: String?, payload: String?) {
        onMessage(name, payload)
    }
}

/** 解析极验回传的验证结果 JSON；三项缺一不可，缺了返回 null。 */
private fun parseProof(payload: String?, token: String): GeetestProof? {
    if (payload.isNullOrBlank()) return null
    val json = try {
        JSONObject(payload)
    } catch (_: Exception) {
        return null
    }
    val challenge = json.optString("geetest_challenge")
    val validate = json.optString("geetest_validate")
    val seccode = json.optString("geetest_seccode")
    if (challenge.isEmpty() || validate.isEmpty() || seccode.isEmpty()) return null
    return GeetestProof(
        challenge = challenge,
        validate = validate,
        seccode = seccode,
        token = token,
    )
}
