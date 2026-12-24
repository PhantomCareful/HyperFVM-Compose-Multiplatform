package com.careful.hyperfvm.compose.component.web

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebBackForwardList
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
import com.careful.hyperfvm.compose.platform.findHostActivity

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

/** 网页内容变动通知桥在页面脚本里的对象名。 */
private const val ContentProbeName = "HyperFVMProbe"

/** 页面加载完后延时再取一次色的等待时长：等首帧合成 / SPA 水合把内容渲染出来。 */
private const val SettledSampleDelayMillis = 300L

/**
 * 网页内容变动通知脚本：页面滚动（捕获阶段，内部滚动容器也能收到）与点击后，
 * 节流调用 [ContentProbeName] 桥的 onContentMayChange()，通知原生侧重新取色。
 * 桥只暴露这一个无参函数，不向页面传递任何数据。
 */
private val ContentProbeScript = """
(function(){
  if (window.__hfContentProbe) return;
  window.__hfContentProbe = true;
  function notify(){
    if (window.$ContentProbeName && window.$ContentProbeName.onContentMayChange) {
      window.$ContentProbeName.onContentMayChange();
    }
  }
  var last = 0;
  var timer = 0;
  function throttled(){
    var now = Date.now();
    var wait = 80 - (now - last);
    if (wait <= 0) {
      last = now;
      notify();
    } else if (!timer) {
      timer = setTimeout(function(){
        timer = 0;
        last = Date.now();
        notify();
      }, wait);
    }
  }
  document.addEventListener('scroll', throttled, true);
  // 点击后稍等片刻：SPA 切页、弹层展开等内容变化往往在下一拍才渲染完。
  document.addEventListener('click', function(){ setTimeout(notify, 150); }, true);
  window.addEventListener('load', notify);
})();
""".trimIndent()

/**
 * 网页内容变动通知桥：页面脚本只能调用这个无参函数，只是提醒原生侧重新取色，
 * 不接收参数也不返回任何数据。方法会在 JavaBridge 线程被调用。
 */
private class ContentProbeBridge(private val onSignal: () -> Unit) {
    @JavascriptInterface
    fun onContentMayChange() {
        onSignal()
    }
}

/** 默认 WebView UA 里取不到 Chrome 版本时，桌面 UA 使用的兜底版本。 */
private const val FallbackDesktopChromeVersion = "120.0.0.0"

/** 从默认 WebView UA 中提取 Chrome 版本号（例如 `Chrome/141.0.7390.122`）。 */
private val ChromeVersionRegex = Regex("""Chrome/([\d.]+)""")

/** 电脑模式的桌面布局视口宽度：让带 `width=device-width` 的响应式站点也按电脑宽度排版。 */
private const val DesktopViewportWidth = 1280

/**
 * 手机模式默认 UA（含 Android / Mobile）与电脑模式桌面 UA。桌面 UA 复用默认 UA 的 Chrome
 * 版本，避免站点误判浏览器内核版本而走降级页面。
 */
private class WebViewUserAgents(context: Context) {
    val mobile: String = WebSettings.getDefaultUserAgent(context)
    val desktop: String = buildDesktopUserAgent(mobile)

    fun forMode(desktopMode: Boolean): String = if (desktopMode) desktop else mobile
}

/** 用默认 UA 的 Chrome 版本拼出 Windows 桌面 Chrome UA。 */
private fun buildDesktopUserAgent(mobileUserAgent: String): String {
    val chromeVersion = ChromeVersionRegex.find(mobileUserAgent)?.groupValues?.getOrNull(1)
        ?: FallbackDesktopChromeVersion
    return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/$chromeVersion Safari/537.36"
}

/**
 * 电脑模式的视口修补脚本：桌面 UA 只改变服务端下发的页面，很多响应式站点仍带
 * `width=device-width, initial-scale=1`，还常把 `minimum-scale` 锁在 1，只换 UA 排版
 * 还是手机版；仅把 width 改成桌面宽度又会让页面按旧的初始缩放裁到屏幕外、缩不回去。
 *
 * 这里把所有 viewport 标签统一改成桌面宽度，按屏幕宽度算好刚好铺满的初始缩放，
 * 同时放开最小 / 最大缩放与手势缩放：页面按电脑版布局渲染，能一屏看全，也能正常
 * 双指缩放与拖动。页面没有 viewport 标签时不主动新建，交给 WebView 的宽视口 +
 * loadWithOverviewMode 按默认 980px 概览，避免多出重复标签。
 * 脚本只对桌面 UA 生效：切回手机模式重新加载后 UA 回到 Android / Mobile，脚本自动跳过。
 */
private val DesktopViewportScript = """
(function(){
  if (window.__hfDesktopViewport) return;
  window.__hfDesktopViewport = true;
  if (/Android|Mobile/i.test(navigator.userAgent || '')) return;
  var layoutWidth = $DesktopViewportWidth;
  var screenWidth = (window.screen && window.screen.width) || window.innerWidth || layoutWidth;
  var fitScale = Math.max(0.1, Math.min(1, screenWidth / layoutWidth));
  fitScale = Math.round(fitScale * 1000) / 1000;
  var content = 'width=' + layoutWidth +
    ', initial-scale=' + fitScale +
    ', minimum-scale=0.1, maximum-scale=5, user-scalable=yes';
  function apply(){
    var metas = document.querySelectorAll('meta[name="viewport"]');
    for (var i = 0; i < metas.length; i++) {
      if (metas[i].getAttribute('content') !== content) {
        metas[i].setAttribute('content', content);
      }
    }
  }
  try {
    new MutationObserver(apply).observe(document, {
      childList: true,
      subtree: true,
      attributes: true,
      attributeFilter: ['content']
    });
  } catch (e) {}
  document.addEventListener('DOMContentLoaded', apply);
  window.addEventListener('load', apply);
  apply();
})();
""".trimIndent()

/**
 * Android 侧的内嵌网页：系统 WebView + Compose 桥接。
 *
 * 页面脚本要开 JS：数据站的卡片跳转（`SubPage`）与「作者的信」弹窗都是页面内脚本；
 * 文件访问、内容访问一律关掉，页面只浏览 HTTPS 站点；JS 桥只挂一个无参的内容变动
 * 通知（[ContentProbeBridge]），用于滚动时触发网页取色。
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
 * 电脑模式（[desktopMode]）：User-Agent 换成桌面 Chrome（[WebViewUserAgents.desktop]），
 * 并由 [DesktopViewportScript] 把视口固定为桌面宽度；切换后自动重载当前页，首次建页则按
 * 当前模式直接以对应 UA 加载。
 *
 * 下载请求（附件、安装包、blob / data 下载等）一律静默拦截：内置浏览器用于在网页内
 * 完成操作，不弹下载确认、不交给外部浏览器、不弹失败提示，页面停留在原页面。
 *
 * 视口修补脚本（[ViewportHeightFixScript]）优先在文档起点注入：等进度回调时首次排版
 * 往往已经完成，首帧会先按 vh=0 的塌陷布局画出来。旧内核不支持文档起点脚本时，
 * 退回进度回调注入。
 *
 * 停止加载（[stopToken]）：挂起导航尚未提交显示（onPageCommitVisible 之前）时，旧文档
 * 已被导航掏空，屏幕停在旧页残影却不能交互，WebView 当前地址也已指向没加载出来的目标页。
 * 停止时取消导航并按历史锚点退回发起前的页面，恢复可交互状态与正确的刷新目标；
 * 新页面已经提交显示后停止则停在新页面，与浏览器一致。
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
    desktopMode: Boolean,
    onShouldNavigate: (url: String, isMainFrame: Boolean) -> WebNavigationDecision,
    onTitleChanged: (String) -> Unit,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onMainFrameError: (String) -> Unit,
    forwardToken: Int,
    stopToken: Int,
    onCanGoForwardChanged: (Boolean) -> Unit,
    onContentColorsChanged: (topColor: Int?, bottomColor: Int?) -> Unit,
) {
    val context = LocalContext.current
    val userAgents = remember(context) { WebViewUserAgents(context) }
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
            desktopMode = desktopMode,
            userAgents = userAgents,
            session = session,
            onShouldNavigate = onShouldNavigate,
            onTitleChanged = onTitleChanged,
            onPageStarted = onPageStarted,
            onProgressChanged = onProgressChanged,
            onCanGoBackChanged = onCanGoBackChanged,
            onMainFrameError = onMainFrameError,
            forwardToken = forwardToken,
            stopToken = stopToken,
            onCanGoForwardChanged = onCanGoForwardChanged,
            onContentColorsChanged = onContentColorsChanged,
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

    /** 最近一次已经提交并显示的页面地址：停止未显示的挂起导航时，据此退回原页面。 */
    var lastCommittedUrl: String? = null

    /** 挂起导航的目标地址（onPageStarted 记下，onPageFinished 清空）。 */
    var pendingUrl: String? = null

    /** 挂起导航是否已经提交并开始绘制（onPageCommitVisible / onPageFinished）。 */
    var navigationCommitted = true

    /** 发起当前导航前的历史索引：停止时按它把历史位置拨回原页面。 */
    var anchorIndex = -1

    /** [anchorIndex] 是否对进行中的导航有效（导航结束时复位）。 */
    var anchorValid = false

    /** 最近接管会话的实例：旧实例的 onDispose 晚于新实例创建，不能让旧状态覆盖会话。 */
    var owner: Any? = null
}

/**
 * 记录发起导航前的历史索引：主动导航（后退 / 前进 / 刷新）与放行链接前调用，
 * onPageStarted 兜底脚本跳转 / 重定向。锚点只在一次导航的首个入口记一次，
 * 重定向链里不会覆盖成已移动过的索引。
 */
private fun WebView.markNavigationAnchor(session: WebViewSession) {
    session.anchorIndex = copyBackForwardList().currentIndex
    session.anchorValid = true
}

/**
 * 取消没显示出来的挂起导航后，回到发起导航前的页面，并让页面重新可交互：
 * 历史位置已经移动（后退 / 前进 / 链接新项已入栈）就按 [anchorIndex] 拨回，
 * 历史没动但当前项不是原页面就加载原地址，否则重载当前页（修复旧文档被挂起导航掏空的状态）。
 */
private fun WebView.restorePreviousPage(restoreUrl: String, anchorIndex: Int) {
    val list = copyBackForwardList()
    val currentIndex = list.currentIndex
    val currentUrl = list.urlAt(currentIndex)
    val anchorUrl = list.urlAt(anchorIndex)
    when {
        anchorUrl == restoreUrl && currentIndex != anchorIndex -> goBackOrForward(anchorIndex - currentIndex)
        currentUrl == restoreUrl -> reload()
        else -> loadUrl(restoreUrl)
    }
}

/** 取历史列表里指定索引的地址；越界（如空历史的 -1）返回 null。 */
private fun WebBackForwardList.urlAt(index: Int): String? =
    if (index in 0 until size) getItemAtIndex(index)?.url else null

@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
@Composable
private fun AppWebViewContent(
    url: String,
    modifier: Modifier,
    reloadToken: Int,
    backToken: Int,
    darkTheme: Boolean,
    desktopMode: Boolean,
    userAgents: WebViewUserAgents,
    session: WebViewSession,
    onShouldNavigate: (url: String, isMainFrame: Boolean) -> WebNavigationDecision,
    onTitleChanged: (String) -> Unit,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onCanGoBackChanged: (Boolean) -> Unit,
    onMainFrameError: (String) -> Unit,
    forwardToken: Int,
    stopToken: Int,
    onCanGoForwardChanged: (Boolean) -> Unit,
    onContentColorsChanged: (topColor: Int?, bottomColor: Int?) -> Unit,
) {
    val currentNavigate = rememberUpdatedState(onShouldNavigate)
    val currentTitle = rememberUpdatedState(onTitleChanged)
    val currentStarted = rememberUpdatedState(onPageStarted)
    val currentProgress = rememberUpdatedState(onProgressChanged)
    val currentCanGoBack = rememberUpdatedState(onCanGoBackChanged)
    val currentCanGoForward = rememberUpdatedState(onCanGoForwardChanged)
    val currentError = rememberUpdatedState(onMainFrameError)
    val currentColors = rememberUpdatedState(onContentColorsChanged)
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
    // 首次组合按建页时的电脑模式加载，不等同于一次模式切换，避免建页后立刻重载。
    var lastDesktopMode by remember { mutableStateOf(desktopMode) }
    var lastBackToken by remember { mutableIntStateOf(backToken) }
    var lastForwardToken by remember { mutableIntStateOf(forwardToken) }
    var lastStopToken by remember { mutableIntStateOf(stopToken) }
    // 用户主动停止加载后，WebView 可能还会补发在途的进度回调；这期间一律忽略，
    // 由停止动作统一把进度收尾到 100，界面才不会停在半截进度、按钮也不会翻回「停止」。
    val loadStopped = remember { mutableStateOf(false) }
    // 网页内容取色：主线程调度，PixelCopy 截 WebView 可视区顶部 / 底部窄带取主色。
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val colorSampler = remember {
        WebContentColorSampler(mainHandler) { top, bottom -> currentColors.value(top, bottom) }
    }
    // 页面脚本通过 JS 桥 / 加载完成事件通知后，在这里发起一轮采样。
    val requestContentColorSample: () -> Unit = {
        val view = webView
        val window = context.findHostActivity()?.window
        if (view != null && window != null) colorSampler.sample(view, window)
    }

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
                    // 电脑模式换成桌面 Chrome UA；手机模式用 WebView 默认 UA。
                    userAgentString = userAgents.forMode(desktopMode)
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
                        val url = request.url.toString()
                        return when (val decision = currentNavigate.value(url, request.isForMainFrame)) {
                            WebNavigationDecision.Allow -> {
                                // 放行前记下历史锚点：导航中途停止时据此退回发起前的页面。
                                if (request.isForMainFrame && !session.anchorValid) {
                                    view.markNavigationAnchor(session)
                                }
                                false
                            }
                            WebNavigationDecision.Consume -> true
                            is WebNavigationDecision.Load -> {
                                // 原地址（如未安装应用的 intent://）不加载，改为在当前 WebView
                                // 打开网页给出的降级地址；锚点先记好，停止时能退回原页面。
                                if (!session.anchorValid) view.markNavigationAnchor(session)
                                view.post { view.loadUrl(decision.url) }
                                true
                            }
                        }
                    }

                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        currentStarted.value(url.orEmpty())
                        // 新文档从头开始：允许再注入一次视口修补脚本。
                        viewportFixInjected = false
                        // 新文档真正开始加载，之前的「已停止」标记作废。
                        loadStopped.value = false
                        // 页面开始加载就记下地址：切主题时就算会话恢复不了，也回到用户看的这一页；
                        // 同时记作挂起目标，停止加载时据此判断是否要退回原页面。
                        if (!url.isNullOrEmpty()) {
                            session.lastUrl = url
                            session.pendingUrl = url
                        }
                        // 脚本跳转 / 重定向没经过主动入口：在这里补记锚点。
                        if (!session.anchorValid) view.markNavigationAnchor(session)
                        session.navigationCommitted = false
                    }

                    override fun onPageCommitVisible(view: WebView, url: String?) {
                        // 新文档已提交并开始绘制，屏幕不再是上一页：从这里起停止就停在新页面上，
                        // 与浏览器的停止行为一致。
                        session.navigationCommitted = true
                        if (!url.isNullOrEmpty()) {
                            session.lastCommittedUrl = url
                            session.lastUrl = url
                        }
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        // 历史栈在页面提交后才稳定：后退 / 前进按钮的可用性以这里为准。
                        currentCanGoBack.value(view.canGoBack())
                        currentCanGoForward.value(view.canGoForward())
                        // 导航收尾：挂起状态清掉，最终地址记为已显示页面。
                        session.navigationCommitted = true
                        session.pendingUrl = null
                        session.anchorValid = false
                        val finishedUrl = url ?: view.url
                        if (!finishedUrl.isNullOrEmpty()) session.lastCommittedUrl = finishedUrl
                        // 提前存一份会话：主题切换重建时，旧实例的 onDispose 晚于新实例创建，
                        // 等它来存就来不及了，新实例会拿到空会话退回旧地址。
                        session.bundle = Bundle().apply { view.saveState(this) }
                        session.bundleUrl = view.url
                        session.lastUrl = view.url ?: session.lastUrl
                        // 兜底再应用一轮：晚到的样式表、水合后的重排都在脚本里自己消化。
                        view.evaluateJavascript(DesktopViewportScript, null)
                        view.evaluateJavascript(ViewportHeightFixScript, null)
                        view.evaluateJavascript(FixDialogVhScript, null)
                        // 新文档渲染完成：补装内容变动监听（幂等）并立即取一次顶 / 底主色。
                        view.evaluateJavascript(ContentProbeScript, null)
                        requestContentColorSample()
                        // DOM 就绪时首帧合成 / SPA 水合可能还没完成：稍等一拍再取一次兜底。
                        mainHandler.postDelayed({ requestContentColorSample() }, SettledSampleDelayMillis)
                    }

                    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                        // 前进 / 后退 / 新链接都会走到这里，及时同步历史深度。
                        currentCanGoBack.value(view.canGoBack())
                        currentCanGoForward.value(view.canGoForward())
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
                // 下载请求一律静默拦截：空实现吞掉下载，WebView 不会跳出页面，也不弹提示。
                setDownloadListener { _, _, _, _, _ ->
                    // 部分内核会先把下载链接当成主框架导航回调 onPageStarted，下载被接管后
                    // 不会再回调 onPageFinished：把这次没提交的导航收尾，收起进度条、
                    // 当前地址回到仍显示在屏幕上的页面，界面不会卡在加载中。
                    if (!session.navigationCommitted && session.pendingUrl != null) {
                        val visibleUrl = session.lastCommittedUrl
                        session.pendingUrl = null
                        session.navigationCommitted = true
                        session.anchorValid = false
                        if (!visibleUrl.isNullOrEmpty()) session.lastUrl = visibleUrl
                        // 丢弃这次中断导航后续补发的进度回调，由这里统一收尾到 100。
                        loadStopped.value = true
                        currentStarted.value(visibleUrl.orEmpty())
                        currentProgress.value(100)
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onReceivedTitle(view: WebView, title: String?) {
                        if (!title.isNullOrBlank()) currentTitle.value(title)
                    }

                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        if (!loadStopped.value) currentProgress.value(newProgress)
                        // 兜底注入：支持文档起点脚本的内核已在建页时注入过，这里只是重跑一轮；
                        // 不支持该特性的内核靠这一轮赶到首屏之前。
                        if (!viewportFixInjected && newProgress in 1..99) {
                            viewportFixInjected = true
                            view?.evaluateJavascript(DesktopViewportScript, null)
                            view?.evaluateJavascript(ViewportHeightFixScript, null)
                            // 不支持文档起点脚本的内核：尽早装上内容变动监听。
                            view?.evaluateJavascript(ContentProbeScript, null)
                        }
                    }
                }
                // 内容变动通知桥：页面滚动 / 点击后提醒重新取色；只暴露一个无参函数。
                addJavascriptInterface(
                    ContentProbeBridge {
                        // JS 桥回调跑在 JavaBridge 线程，切回主线程再发起采样。
                        mainHandler.post { requestContentColorSample() }
                    },
                    ContentProbeName,
                )
                // 视口修补脚本赶在首次排版之前就位：文档起点注入，不等进度回调。
                if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        DesktopViewportScript,
                        setOf("*"),
                    )
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        ViewportHeightFixScript,
                        setOf("*"),
                    )
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        ContentProbeScript,
                        setOf("*"),
                    )
                }
                // 从上一实例接力过来的会话：恢复当前页与历史；首建仍是首页。
                // 只有保存时的地址仍是当前地址才恢复，否则直接用 lastUrl。
                // restoreState 失败（比如存的时候页面还在加载）时退回最近一次提交的地址，
                // 不把用户丢回首页。
                session.owner = instanceToken
                // 新实例接管会话：上一实例留下的挂起导航作废，恢复 / 首页加载重新建立状态。
                session.pendingUrl = null
                session.navigationCommitted = true
                session.anchorValid = false
                val restored = session.bundle?.takeIf { session.bundleUrl == session.lastUrl }?.let { state ->
                    session.bundle = null
                    restoreState(state)
                }
                if (restored == null) {
                    markNavigationAnchor(session)
                    loadUrl(session.lastUrl ?: url)
                }
                webView = this
            }
        },
    )

    LaunchedEffect(reloadToken) {
        if (reloadToken == lastReloadToken) return@LaunchedEffect
        lastReloadToken = reloadToken
        webView?.let { view ->
            view.markNavigationAnchor(session)
            view.reload()
        }
    }

    LaunchedEffect(desktopMode) {
        if (desktopMode == lastDesktopMode) return@LaunchedEffect
        lastDesktopMode = desktopMode
        webView?.let { view ->
            // 先换 UA 再重载：页面按新 UA 重新请求，视口脚本也随之生效或跳过。
            view.settings.userAgentString = userAgents.forMode(desktopMode)
            view.markNavigationAnchor(session)
            view.reload()
        }
    }

    LaunchedEffect(backToken) {
        if (backToken == lastBackToken) return@LaunchedEffect
        lastBackToken = backToken
        webView?.takeIf { it.canGoBack() }?.let { view ->
            view.markNavigationAnchor(session)
            view.goBack()
        }
    }

    LaunchedEffect(forwardToken) {
        if (forwardToken == lastForwardToken) return@LaunchedEffect
        lastForwardToken = forwardToken
        webView?.takeIf { it.canGoForward() }?.let { view ->
            view.markNavigationAnchor(session)
            view.goForward()
        }
    }

    LaunchedEffect(stopToken) {
        if (stopToken == lastStopToken) return@LaunchedEffect
        lastStopToken = stopToken
        loadStopped.value = true
        val view = webView
        var restoreUrl: String? = null
        if (view != null) {
            // 先判断停止边界：挂起导航尚未提交显示时，屏幕仍停在上一页的画面，
            // 旧文档却已被导航掏空（点不动），刷新地址也指向没加载出来的目标页。
            val interruptedUrl = session.pendingUrl
            val lastCommittedUrl = session.lastCommittedUrl
            val pageCommitted = session.navigationCommitted
            session.pendingUrl = null
            session.anchorValid = false
            view.stopLoading()
            if (!pageCommitted && interruptedUrl != null && lastCommittedUrl != null &&
                interruptedUrl != lastCommittedUrl
            ) {
                restoreUrl = lastCommittedUrl
            }
        }
        // 停止后 WebView 不会再补发 100：由这里统一收尾，进度条淡出、按钮切回刷新。
        currentProgress.value(100)
        // 没显示出来的导航被取消：退回发起前的页面，恢复可交互状态，刷新也指向看到的那一页。
        if (view != null && restoreUrl != null) view.restorePreviousPage(restoreUrl, session.anchorIndex)
        // 页面停在一半也可能已经换了内容：收尾后再取一次底色。
        requestContentColorSample()
    }

    DisposableEffect(Unit) {
        onDispose {
            // 先停掉取色器：丢弃在途的 PixelCopy 结果与排队的补采，不再回调已离开的页面。
            colorSampler.release()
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
