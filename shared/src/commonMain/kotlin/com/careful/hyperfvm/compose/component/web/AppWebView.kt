package com.careful.hyperfvm.compose.component.web

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * WebView 对一次导航请求的处理结果。
 *
 * 页面发起的导航既有留在页内浏览的地址，也有交给系统 / 外部应用的地址（App scheme、
 * `intent://`、`tel:` 等）；统一由 [AppWebView] 的导航回调返回这里的决定。
 */
sealed interface WebNavigationDecision {
    /** 不拦截：http(s) 与 about:/data:/javascript: 等页面内部地址交给 WebView 自己处理。 */
    data object Allow : WebNavigationDecision

    /** 调用方已接管（交给外部应用 / 系统组件），WebView 不再加载这个地址。 */
    data object Consume : WebNavigationDecision

    /** 不加载原地址，改为加载 [url]（Android `intent://` 目标应用未安装时的降级地址）。 */
    data class Load(val url: String) : WebNavigationDecision
}

/**
 * 平台网页容器：Android 用系统 WebView 内嵌页面；桌面端没有可用的 WebView，只留空白占位。
 *
 * 回调都只在 Android 侧触发（桌面端数据中心整页已去掉，正常走不到这里）：
 * - [onShouldNavigate]：页面发起的导航（主框架与子框架都会回调，[isMainFrame] 区分）。
 *   返回 [WebNavigationDecision.Allow] 让 WebView 自己加载，[WebNavigationDecision.Consume]
 *   表示调用方已接管（比如交给外部应用），[WebNavigationDecision.Load] 改为加载指定地址。
 * - [onTitleChanged]：网页标题变化，二级页顶栏跟着显示。
 * - [onPageStarted]：主框架开始加载，带回目标地址（底栏的「用浏览器打开」跟着它走）。
 * - [onProgressChanged]：主框架加载进度 0..100，页面拿它画顶栏下的细进度条，
 *   并据此在「刷新」与「停止加载」之间切换按钮。
 * - [onCanGoBackChanged]：网页历史能不能后退。页面据此决定底栏后退按钮是否可用。
 * - [onCanGoForwardChanged]：网页历史能不能前进。页面据此决定底栏前进按钮是否可用。
 * - [onContentColorsChanged]：网页当前可视区顶部 / 底部的主色（ARGB，取不到为 null）。
 *   页面拿它给顶栏 / 底栏做动态底色；桌面端没有真实网页，从不回调。
 * - [onMainFrameError]：主框架加载失败，弹出失败覆盖层。失败后 WebView 自带的
 *   错误页说不清原因，覆盖层负责给中文提示与出口。
 * - [darkTheme]：App 当前是否深色。网页的 `prefers-color-scheme` 跟着它走，
 *   站点提供深浅两套皮肤的二级页才能与 App 同步；站点自己固定配色的页面不受影响。
 * - [desktopMode]：电脑模式。切换时换成桌面浏览器 UA 与桌面视口并自动重载当前页；
 *   首次组合按当前模式直接加载，不会多触发一次重载。
 * - [reloadToken]：递增即重新加载。初次组合时与当前值相同，不会多触发一次加载。
 * - [backToken]：递增即后退一页网页历史，同样不会在初次组合时错发。
 * - [forwardToken]：递增即前进一页网页历史，同样不会在初次组合时错发。
 * - [stopToken]：递增即停止当前加载；停止后以进度 100 收尾，页面据此隐藏进度条、
 *   把按钮切回刷新。
 */
@Composable
expect fun AppWebView(
    url: String,
    modifier: Modifier,
    reloadToken: Int,
    backToken: Int = 0,
    darkTheme: Boolean = false,
    desktopMode: Boolean = false,
    onShouldNavigate: (url: String, isMainFrame: Boolean) -> WebNavigationDecision,
    onTitleChanged: (String) -> Unit,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit = {},
    onCanGoBackChanged: (Boolean) -> Unit = {},
    onMainFrameError: (String) -> Unit,
    forwardToken: Int = 0,
    stopToken: Int = 0,
    onCanGoForwardChanged: (Boolean) -> Unit = {},
    onContentColorsChanged: (topColor: Int?, bottomColor: Int?) -> Unit = { _, _ -> },
)
