package com.careful.hyperfvm.compose.component.web

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 平台网页容器：Android 用系统 WebView 内嵌页面；桌面端没有可用的 WebView，只留空白占位。
 *
 * 回调都只在 Android 侧触发（桌面端数据中心整页已去掉，正常走不到这里）：
 * - [onShouldNavigate]：用户点击 / 脚本发起的主框架导航。返回 true 表示调用方已接管
 *   （比如交给外部浏览器），WebView 不再自己跳转；留在本页浏览的返回 false。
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
    onShouldNavigate: (String) -> Boolean,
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
