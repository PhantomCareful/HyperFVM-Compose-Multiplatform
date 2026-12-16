package com.careful.hyperfvm.compose.component.bilibili

import androidx.compose.runtime.Composable
import com.careful.hyperfvm.compose.data.bilibili.GeetestChallenge
import com.careful.hyperfvm.compose.data.bilibili.GeetestProof

/**
 * 极验（Geetest）验证弹窗：短信发码被风控拦下要求人机验证时弹出。
 *
 * 参考 PiliPlus 的做法：在 WebView 里加载极验的 fullpage 脚本，验证通过后把
 * `geetest_challenge` / `geetest_validate` / `geetest_seccode` 回传出来。
 * Android 用系统 WebView 承载，桌面没有 WebView，只弹一个提示让用户改用扫码登录。
 */
@Composable
expect fun GeetestDialog(
    challenge: GeetestChallenge,
    onSuccess: (GeetestProof) -> Unit,
    onFailed: (String) -> Unit,
    onDismissRequest: () -> Unit,
)

/** 极验的 fullpage 脚本地址；PiliPlus 用同一份脚本。 */
private const val GeetestScriptUrl = "https://static.geetest.com/static/js/fullpage.0.0.0.js"

/** 极验的初始化配置接口：用 JSONP 回调把 gt 对应的验证形态交回来。 */
private const val GeetestConfigUrl = "https://api.geetest.com/gettype.php"

/**
 * 拼出极验验证页的 HTML。
 *
 * 流程照搬 PiliPlus 的极验 WebView：先调 `gettype.php`（JSONP 回调里合并配置），
 * 等 `fullpage` 脚本也加载完，再 `new Geetest(config)` 绑定回调并 `verify()`；
 * 两个信号谁先到都行（`createGeetest` 等两个都就绪才创建实例）。
 *
 * 结果通过 `window.HyperFVMBridge.postMessage(name, payload)` 交给原生侧：
 * - `success`：payload 是 `getValidate()` 的 JSON 串（含三项极验结果）；
 * - `load_error`：脚本加载失败或配置无效，原生侧据此提示并关掉弹窗；
 * - `verify_error`：单次验证请求出错，验证界面留在原地让用户重试；
 * - `close`：用户在验证界面里点了关闭。
 */
internal fun geetestHtml(gt: String, challenge: String): String {
    val callback = "geetestCallback"
    val safeGt = jsStringLiteral(gt)
    val safeChallenge = jsStringLiteral(challenge)
    val configUrl = "$GeetestConfigUrl?gt=${encodeQueryComponent(gt)}&callback=$callback"
    return """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
<style>
html,body{margin:0;padding:0;background:#ffffff;}
#geetest-error{position:fixed;inset:0;display:flex;align-items:center;justify-content:center;color:#e53935;font-size:15px;}
</style>
</head>
<body>
<div id="geetest-error"></div>
<script>
var geetestConfig = null;
var geetestScriptReady = false;
var geetestInstance = null;
function R(name, payload) {
  var text = typeof payload === "string" ? payload : JSON.stringify(payload || {});
  try {
    window.HyperFVMBridge.postMessage(name, text);
  } catch (e) {}
}
function createGeetest() {
  if (!geetestConfig || !geetestScriptReady || geetestInstance) return;
  geetestInstance = Geetest(geetestConfig);
  geetestInstance.onSuccess(function () { R("success", geetestInstance.getValidate()); });
  geetestInstance.onError(function (o) { R("verify_error", o || ""); });
  geetestInstance.onClose(function () { R("close", ""); });
  geetestInstance.onReady(function () { geetestInstance.verify(); });
}
function $callback(d) {
  if (!d || d.status !== "success") { R("load_error", JSON.stringify(d || {})); return; }
  geetestConfig = Object.assign({gt: $safeGt, challenge: $safeChallenge, offline: false, new_captcha: true, product: "bind", width: "100%", https: true, protocol: "https://"}, d.data);
  createGeetest();
}
function geetestScriptReady() { geetestScriptReady = true; createGeetest(); }
function geetestScriptFailed() {
  document.getElementById("geetest-error").textContent = "验证码加载失败";
  R("load_error", "geetest script load failed");
}
</script>
<script src="$GeetestScriptUrl" onload="geetestScriptReady()" onerror="geetestScriptFailed()"></script>
<script src="$configUrl" onerror="geetestScriptFailed()"></script>
</body>
</html>
""".trimIndent()
}

/** 把任意字符串转成可以安全嵌进双引号 JS 字符串字面量的形式。 */
private fun jsStringLiteral(value: String): String = buildString(value.length + 8) {
    append('"')
    for (ch in value) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\'' -> append("\\'")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '<' -> append("\\u003c")
            '>' -> append("\\u003e")
            '&' -> append("\\u0026")
            else -> append(ch)
        }
    }
    append('"')
}

/** 极验 `gt` 放进 URL 查询串用的百分号编码：只保留 RFC 3986 的非保留字符。 */
private fun encodeQueryComponent(value: String): String = buildString {
    for (byte in value.encodeToByteArray()) {
        val code = byte.toInt() and 0xFF
        val ch = code.toChar()
        if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch in "-_.~") {
            append(ch)
        } else {
            append('%')
            append("0123456789ABCDEF"[code shr 4])
            append("0123456789ABCDEF"[code and 0x0F])
        }
    }
}
