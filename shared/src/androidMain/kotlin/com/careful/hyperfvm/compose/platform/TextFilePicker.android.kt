package com.careful.hyperfvm.compose.platform

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Android 侧实现：优先尝试 HyperOS「安全访问」文档选择器（金标联盟通用规范在
 * HyperOS 的落地组件），不可用时回退标准 SAF 文档选择器。
 *
 * 清单里没有 `<queries>` 声明，不能用 resolveActivity 预判自定义 action，
 * 沿用旧版的 try/catch 思路：launcher.launch 抛异常时自己会清掉登记，
 * 同一个 launcher 还能接着发标准 Intent。
 */
@Composable
actual fun rememberTextFilePicker(onResult: (String?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    // launcher 注册一次，回调里始终走最新的 onResult。
    val currentOnResult by rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val uri = result.data?.data ?: return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                }.getOrNull()
            }
            currentOnResult(text)
        }
    }
    return remember(context, launcher) {
        {
            val launched = runCatching {
                launcher.launch(
                    Intent("hyper.intent.action.OPEN_DOCUMENT")
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("*/*"),
                )
            }.isSuccess
            if (!launched) {
                val fallback = runCatching {
                    launcher.launch(
                        Intent(Intent.ACTION_OPEN_DOCUMENT)
                            .addCategory(Intent.CATEGORY_OPENABLE)
                            .setType("*/*")
                            .putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("*/*")),
                    )
                }.isSuccess
                if (!fallback) toaster.show("系统缺少可用的文件选择器")
            }
        }
    }
}
