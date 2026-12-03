package com.careful.hyperfvm.compose.component.web

/**
 * 修补 WebView 视口高度单位失效的注入脚本。
 *
 * 这台设备的 WebView（com.google.android.webview 150）把「CSS 视口高度」算成 0：
 * `1vh`、`100vh`、`100dvh` 全为 0，`@media (max-height: 0px)` 恒为真，根元素
 * 百分比高度也全部塌成 0，而 `innerHeight` / `documentElement.clientHeight` 是正常的。
 * 后果是 VitePress 文档站整页塌陷、金山文档表格区高度 0 画不出来，而且与
 * `useWideViewPort` / `loadWithOverviewMode` / 缩放 / 初始 scale / 上下文主题都无关
 * （逐项实测过，WebView 侧没有开关能改）。
 *
 * 只能从页面侧兜底，两条修补：
 * 1. 把所有样式表与行内样式里的 `vh`（含 `dvh`/`svh`/`lvh`）按当前视口高度折算成 px；
 * 2. 页面根链高度塌成 0 时（`html`/`body` 的百分比高度都参照高度为 0 的初始包含块），
 *    给 `html`/`body` 及 `#root`/`#app` 写入像素高度，让 `height:100%` 链条重新成立。
 *    应用还没挂载内容时的空 body 也会是 0，这种瞬时状态不算塌陷，不写高度。
 *
 * 时序很关键：文档站的大样式表在首屏绘制前一瞬才到位，如果等 DOMContentLoaded
 * 之后再延迟修补，首帧会先按塌陷布局画出来（实测 body 只有 137px、标题在 -112px），
 * 几百毫秒后才跳回正常。所以这里不用延迟调度：
 * - 每帧用 requestAnimationFrame 巡检：样式表数量变化要补，已经出现在
 *   `document.styleSheets` 里但规则表还没就绪的样式表也要逐帧重试，规则一可读就在
 *   同一帧绘制前补上；
 * - MutationObserver 盯着 `<style>`（插入即可读，立即修补）与 `<link>`（监听 load）；
 * - 脚本由 [AppWebView] 在文档起点注入（`DOCUMENT_START_SCRIPT`），赶在首次排版之前。
 *
 * 脚本幂等：重复注入只做一次全量修补；已处理过的样式表与规则用 WeakSet 记住，
 * 后续巡检只处理新增部分。2.5 秒后停止逐帧巡检，晚到的样式表仍由 MutationObserver
 * 和页面结束时的兜底注入覆盖。
 */
internal val ViewportHeightFixScript = """
(function(){
  if (window.__hfvFix) { window.__hfvFix(); return 'again'; }
  var startedAt = window.performance ? performance.now() : Date.now();
  var MAX_MS = 2500;
  var doneRules = new WeakSet();
  var doneSheets = new WeakSet();
  var lastSheetCount = -1;
  var lastRootTry = 0;

  function now(){ return window.performance ? performance.now() : Date.now(); }
  function viewportH(){
    var de = document.documentElement;
    if (!de) return 0;
    return Math.round(de.clientHeight || window.innerHeight || 0);
  }
  function fixText(css, h){
    return css.replace(/(-?\d*\.?\d+)(?:d|s|l)?vh\b/g, function(m, n){
      return (parseFloat(n) * h / 100).toFixed(2) + 'px';
    });
  }
  function walk(rules, h){
    for (var i = 0; i < rules.length; i++){
      var r = rules[i];
      try {
        if (r.style && r.style.length && !doneRules.has(r)){
          var txt = r.style.cssText;
          if (txt.indexOf('vh') >= 0){
            doneRules.add(r);
            r.style.cssText = fixText(txt, h);
          }
        }
        if (r.cssRules && r.cssRules.length) walk(r.cssRules, h);
      } catch (e) {}
    }
  }
  function rootReady(b){
    var root = document.getElementById('root') || document.getElementById('app');
    if (root) return root.childElementCount > 0;
    var kids = b.children, i;
    for (i = 0; i < kids.length; i++){
      var tag = kids[i].tagName;
      if (tag !== 'SCRIPT' && tag !== 'STYLE' && tag !== 'LINK' && tag !== 'NOSCRIPT' &&
          kids[i].getBoundingClientRect().width > 0) return true;
    }
    return false;
  }
  function fixRoot(h){
    var b = document.body, de = document.documentElement;
    if (!b) return false;
    if (Math.round(b.getBoundingClientRect().height) !== 0) return false;
    // 真正塌陷（金山文档）：html/body/#root 整条链的矩形高度都是 0，且根节点已挂载内容。
    // 应用还没挂载内容时 html 会有 8px 的 margin 塌陷高度，这种瞬时状态不算。
    if (Math.round(de.getBoundingClientRect().height) !== 0) return false;
    if (!rootReady(b)) return false;
    de.style.height = h + 'px';
    b.style.height = h + 'px';
    var root = document.getElementById('root') || document.getElementById('app');
    if (root && Math.round(root.getBoundingClientRect().height) === 0) {
      root.style.height = h + 'px';
    }
    return true;
  }
  function apply(){
    var h = viewportH();
    if (!h) return false;
    var fresh = false, sheets = document.styleSheets, i;
    for (i = 0; i < (sheets ? sheets.length : 0); i++){
      var s = sheets[i];
      if (doneSheets.has(s)) continue;
      try {
        var rules = s.cssRules;
        // 还在下载的样式表规则表为空，留给下一帧，别提前标记成已处理。
        if (!rules || !rules.length) continue;
        walk(rules, h);
        doneSheets.add(s);
        fresh = true;
      } catch (e) { doneSheets.add(s); }
    }
    var els = document.querySelectorAll('[style*="vh"]');
    for (i = 0; i < els.length; i++){
      var st = els[i].getAttribute('style');
      var fx = fixText(st, h);
      if (fx !== st){ els[i].setAttribute('style', fx); fresh = true; }
    }
    if (fixRoot(h)) fresh = true;
    return fresh;
  }
  function tick(){
    var sheets = document.styleSheets;
    var n = sheets ? sheets.length : 0;
    var need = n !== lastSheetCount;
    if (need) lastSheetCount = n;
    // 样式表可能先出现在 styleSheets 里、规则表稍后才就绪（下载/解析中）：只要还有
    // 没处理过的表就逐帧重试，否则规则就绪的那一帧不会修补，首帧仍按塌陷布局绘制。
    for (var i = 0; !need && sheets && i < n; i++){
      if (!doneSheets.has(sheets[i])) need = true;
    }
    var b = document.body;
    // 根链塌陷时低频重试，避免每帧全量遍历样式表。
    if (!need && b && Math.round(b.getBoundingClientRect().height) === 0 && now() - lastRootTry > 250){
      need = true;
      lastRootTry = now();
    }
    if (need) apply();
    if (now() - startedAt < MAX_MS) requestAnimationFrame(tick);
  }
  window.__hfvFix = function(){ lastSheetCount = -1; apply(); };
  if (document.readyState === 'loading'){
    document.addEventListener('DOMContentLoaded', apply);
  } else {
    apply();
  }
  try {
    new MutationObserver(function(muts){
      for (var i = 0; i < muts.length; i++){
        var nodes = muts[i].addedNodes;
        for (var j = 0; j < nodes.length; j++){
          var n = nodes[j];
          if (n.nodeType !== 1) continue;
          if (n.tagName === 'STYLE'){ apply(); return; }
          if (n.tagName === 'LINK'){
            n.addEventListener('load', function(){ lastSheetCount = -1; apply(); });
            return;
          }
        }
      }
    }).observe(document.documentElement || document, {childList: true, subtree: true});
  } catch (e) {}
  if (window.requestAnimationFrame) requestAnimationFrame(tick);
  return 'installed';
})();
""".trimIndent()
