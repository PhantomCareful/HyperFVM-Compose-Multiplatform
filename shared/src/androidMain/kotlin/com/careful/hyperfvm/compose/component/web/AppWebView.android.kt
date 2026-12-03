package com.careful.hyperfvm.compose.component.web

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * 数据站「作者的信」弹窗的兜底：`max-height: 88vh` 依赖 vh，WebView 视口单位失效时
 * 整个弹窗会被压成一条矮缝。样式表里的 vh 已由 [ViewportHeightFixScript] 折算成 px，
 * 这里再按可视视口写一次内联上限，双指缩放改变可视高度时也跟着重算。
 */
private val FixDialogVhScript = """
(function(){
  if (window.__dialogVhFix) return;
  window.__dialogVhFix = true;
  function apply(){
    var d = document.querySelector('.author-letter-dialog');
    if (!d) return false;
    var vv = window.visualViewport;
    var h = vv ? vv.height : (document.documentElement.clientHeight || window.innerHeight);
    if (h > 0) d.style.maxHeight = Math.round(h * 0.88) + 'px';
    return true;
  }
  function bind(){
    if (!apply()) return false;
    // 双指缩放会改变可视视口高度，弹窗上限跟着重算。
    if (window.visualViewport) window.visualViewport.addEventListener('resize', apply);
    window.addEventListener('resize', apply);
    return true;
  }
  // 弹窗节点是静态 HTML，正常首次就能命中；兜底等一会儿再试几轮。
  if (bind()) return;
  var tries = 0;
  var timer = setInterval(function(){
    if (bind() || ++tries > 10) clearInterval(timer);
  }, 300);
})();
""".trimIndent()

/**
 * Android 侧的内嵌网页：系统 WebView + Compose 桥接。
 *
 * 页面脚本要开 JS：数据站的卡片跳转（`SubPage`）与「作者的信」弹窗都是页面内脚本；
 * 文件访问、内容访问一律关掉，页面只浏览 HTTPS 站点，不挂 JS 桥。
 * 回调用 [rememberUpdatedState] 取最新值：WebViewClient 是页面创建时挂上的，
 * 闭包里直接引用 lambda 会一直停留在首次组合的旧引用。
 *
 * 系统深色模式会自动暗化网页（Auto Dark）：页内白底弹窗（数据站「作者的信」）
 * 会被反色成黑底暗字，看起来像一片空白，所以强制关掉、让网页按自己的配色渲染。
 *
 * 网页的 `prefers-color-scheme` 跟着 [darkTheme] 走而不是跟着系统。Chromium 只认
 * 「原始 Application 主题」的 `android:isLightTheme`（`AwDarkMode::IsAppUsingDarkTheme`），
 * WebView 自己上下文的 uiMode 不参与判定；App 的配色又是 Compose 层切的，
 * Activity 的 uiMode 不会变，所以直接建 WebView 时媒体查询永远随系统。做法是给
 * WebView 包一层深浅两套框架主题的 [ContextThemeWrapper]（它不会被
 * `getOriginalApplicationContext` 剥离，isLightTheme 从 Theme/Theme.Light 继承），
 * 再把 [darkTheme] 写进配置上下文的 uiMode；主题切换时整棵子树连上下文一起重建。
 *
 * 重建会丢掉 WebView 的浏览状态，所以重建前后用 [WebView.saveState] / [WebView.restoreState]
 * 把会话（当前页 + 前进后退历史）接力过去：切深浅色时页面不跳回首页。会话在每次页面
 * 加载完成时就提前保存一份：重建时旧实例的 `onDispose` 晚于新实例创建，不能指望它。
 *
 * 视口修补脚本（[ViewportHeightFixScript]）优先在文档起点注入：等进度回调时首次排版
 * 往往已经完成，首帧会先按 vh=0 的塌陷布局画出来。旧内核不支持文档起点脚本时，
 * 退回进度回调注入。
 */
@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
@Composable
actual fun AppWebView(
    url: String,
    modifier: Modifier,
    reloadToken: Int,
    backToken: Int,
    darkTheme: Boolean,
    onShouldNavigate: (String) -> Boolean,
    onTitleChanged: (String) -> Unit,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onMainFrameError: (String) -> Unit,
) {
    // 会话状态放在 key 外：主题切换时子树重建，但当前页与历史要接力给新实例。
    val session = remember { WebViewSession() }
    // 每次主题切换都换一棵子树：旧 WebView 在 key 内被 DisposableEffect 正常销毁，
    // 新 WebView 用新的配置上下文创建，prefers-color-scheme 立刻反映 App 当前明暗。
    key(darkTheme) {
        AppWebViewContent(
            url = url,
            modifier = modifier,
            reloadToken = reloadToken,
            backToken = backToken,
            darkTheme = darkTheme,
            session = session,
            onShouldNavigate = onShouldNavigate,
            onTitleChanged = onTitleChanged,
            onPageStarted = onPageStarted,
            onProgressChanged = onProgressChanged,
            onCanGoBackChanged = onCanGoBackChanged,
            onMainFrameError = onMainFrameError,
        )
    }
}

/** WebView 重建前后接力的会话状态：只在组合里存活，跟着本页一起销毁。 */
private class WebViewSession {
    var bundle: Bundle? = null

    /** [bundle] 对应的地址：只有它跟当前地址一致时才值得恢复，否则直接用 [lastUrl]。 */
    var bundleUrl: String? = null

    /** 最近一次提交的地址：会话恢复失败时至少回到用户看的那一页，而不是首页。 */
    var lastUrl: String? = null

    /** 最近接管会话的实例：旧实例的 onDispose 晚于新实例创建，不能让旧状态覆盖会话。 */
    var owner: Any? = null
}

@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
@Composable
private fun AppWebViewContent(
    url: String,
    modifier: Modifier,
    reloadToken: Int,
    backToken: Int,
    darkTheme: Boolean,
    session: WebViewSession,
    onShouldNavigate: (String) -> Boolean,
    onTitleChanged: (String) -> Unit,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onMainFrameError: (String) -> Unit,
) {
    val currentNavigate = rememberUpdatedState(onShouldNavigate)
    val currentTitle = rememberUpdatedState(onTitleChanged)
    val currentStarted = rememberUpdatedState(onPageStarted)
    val currentProgress = rememberUpdatedState(onProgressChanged)
    val currentCanGoBack = rememberUpdatedState(onCanGoBackChanged)
    val currentError = rememberUpdatedState(onMainFrameError)
    val context = LocalContext.current
    // 这个 WebView 独有的上下文：uiMode 与主题明暗都跟着 [darkTheme]，
    // 与 Activity 的系统栏、Compose 主题无关。
    val webContext = remember(context, darkTheme) {
        val base = context.resources.configuration
        val config = Configuration(base).apply {
            uiMode = (base.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                if (darkTheme) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        }
        // 框架的 isLightTheme 只声明在 Theme（false）与 Theme.Light（true）上，
        // 对应继承链的 Material / Material.Light 两套无 ActionBar 主题。
        ContextThemeWrapper(
            context.createConfigurationContext(config),
            if (darkTheme) {
                android.R.style.Theme_Material_NoActionBar
            } else {
                android.R.style.Theme_Material_Light_NoActionBar
            },
        )
    }
    var webView by remember { mutableStateOf<WebView?>(null) }
    // 当前实例的代号：旧实例被重建时 onDispose 晚于新实例创建，不能让它用旧状态覆盖会话。
    val instanceToken = remember { Any() }
    // 视口修补脚本每个文档只需注入一次；新文档在 onPageStarted 里复位。
    var viewportFixInjected = false
    // 记下第一次组合时的 token：首次 LaunchedEffect 与它相等，不会在建页时多刷一次。
    var lastReloadToken by remember { mutableIntStateOf(reloadToken) }
    var lastBackToken by remember { mutableIntStateOf(backToken) }

    AndroidView(
        modifier = modifier,
        factory = {
            WebView(webContext).apply {
                // 兜底色跟着 App 明暗走：不少页面（计算器等）html/body 背景是透明的，
                // WebView 底板就是页面底色；写死黑色会让浅色页面变成黑底黑字。
                setBackgroundColor(
                    if (darkTheme) android.graphics.Color.BLACK else android.graphics.Color.WHITE,
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    // 尊重网页自己的 viewport，宽屏内容按页面宽度排版而不是缩成一小块。
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    // 双指缩放交给用户；自带缩放按钮会把网页挤变形，关掉只留手势。
                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false
                    allowFileAccess = false
                    allowContentAccess = false
                    javaScriptCanOpenWindowsAutomatically = false
                    mediaPlaybackRequiresUserGesture = true
                    // 关闭系统自动暗化：页内弹窗是白底深字，暗化后会变成一片空白。
                    // 深浅皮肤交给网页自己的 prefers-color-scheme（由 [webContext] 控制）。
                    forceDark = WebSettings.FORCE_DARK_OFF
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest,
                    ): Boolean {
                        // 只接管主框架导航：页面里的 iframe / 资源请求照常加载。
                        if (!request.isForMainFrame) return false
                        return currentNavigate.value(request.url.toString())
                    }

                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        currentStarted.value(url.orEmpty())
                        // 新文档从头开始：允许再注入一次视口修补脚本。
                        viewportFixInjected = false
                        // 页面一提交就记下地址：切主题时就算会话恢复不了，也回到用户看的这一页。
                        if (!url.isNullOrEmpty()) session.lastUrl = url
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        // 历史栈在页面提交后才稳定：后退按钮的可用性以这里为准。
                        currentCanGoBack.value(view.canGoBack())
                        // 提前存一份会话：主题切换重建时，旧实例的 onDispose 晚于新实例创建，
                        // 等它来存就来不及了，新实例会拿到空会话退回旧地址。
                        session.bundle = Bundle().apply { view.saveState(this) }
                        session.bundleUrl = view.url
                        session.lastUrl = view.url ?: session.lastUrl
                        // 兜底再应用一轮：晚到的样式表、水合后的重排都在脚本里自己消化。
                        view.evaluateJavascript(ViewportHeightFixScript, null)
                        view.evaluateJavascript(FixDialogVhScript, null)
                    }

                    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                        // 前进 / 后退 / 新链接都会走到这里，及时同步历史深度。
                        currentCanGoBack.value(view.canGoBack())
                        if (!url.isNullOrEmpty()) session.lastUrl = url
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceError,
                    ) {
                        // 子资源（图片、脚本）失败不弹失败层，只有主框架打不开才算页面失败。
                        if (!request.isForMainFrame) return
                        val message = error.description?.toString()?.takeIf { it.isNotBlank() }
                        currentError.value(message ?: "网页加载失败")
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onReceivedTitle(view: WebView, title: String?) {
                        if (!title.isNullOrBlank()) currentTitle.value(title)
                    }

                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        currentProgress.value(newProgress)
                        // 兜底注入：支持文档起点脚本的内核已在建页时注入过，这里只是重跑一轮；
                        // 旧内核靠这一轮赶到首屏之前。
                        if (!viewportFixInjected && newProgress in 1..99) {
                            viewportFixInjected = true
                            view?.evaluateJavascript(ViewportHeightFixScript, null)
                        }
                    }
                }
                // 视口修补脚本赶在首次排版之前就位：文档起点注入，不等进度回调。
                if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        ViewportHeightFixScript,
                        setOf("*"),
                    )
                }
                // 从上一实例接力过来的会话：恢复当前页与历史；首建仍是首页。
                // 只有保存时的地址仍是当前地址才恢复，否则直接用 lastUrl。
                // restoreState 失败（比如存的时候页面还在加载）时退回最近一次提交的地址，
                // 不把用户丢回首页。
                session.owner = instanceToken
                val restored = session.bundle?.takeIf { session.bundleUrl == session.lastUrl }?.let { state ->
                    session.bundle = null
                    restoreState(state)
                }
                if (restored == null) loadUrl(session.lastUrl ?: url)
                webView = this
            }
        },
    )

    LaunchedEffect(reloadToken) {
        if (reloadToken == lastReloadToken) return@LaunchedEffect
        lastReloadToken = reloadToken
        webView?.reload()
    }

    LaunchedEffect(backToken) {
        if (backToken == lastBackToken) return@LaunchedEffect
        lastBackToken = backToken
        webView?.takeIf { it.canGoBack() }?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            // 页面离开组合（切 tab / 退出二级页）时彻底销毁：WebView 持有独立的渲染进程，
            // 只从视图树移除而不 destroy 会一直占着内存。destroy 前先摘出父容器，
            // 避免个别系统版本上「仍在附件状态下销毁」的警告与闪退。
            webView?.let { view ->
                // 销毁前存下会话：仅当本实例仍是会话主人时；已被新实例接管就别覆盖它。
                if (session.owner === instanceToken) {
                    session.bundle = Bundle().apply { view.saveState(this) }
                    session.bundleUrl = view.url
                    session.lastUrl = view.url ?: session.lastUrl
                }
                (view.parent as? ViewGroup)?.removeView(view)
                view.stopLoading()
                view.destroy()
            }
            webView = null
        }
    }
}
