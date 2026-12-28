package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 桌面侧实现：弹 AWT 原生文件对话框选一个文件，取消不回调，读取失败回调 null。
 *
 * 对话框与「另存为」一样在界面线程直接 show：原生对话框自带事件循环，不会卡住窗口。
 */
@Composable
actual fun rememberTextFilePicker(onResult: (String?) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    // 回调里始终走最新的 onResult。
    val currentOnResult by rememberUpdatedState(onResult)
    return remember {
        {
            val dialog = FileDialog(null as Frame?, "选择备份文件", FileDialog.LOAD)
            dialog.isVisible = true
            val fileName = dialog.file
            if (fileName != null) {
                val file = File(dialog.directory, fileName)
                scope.launch {
                    val text = withContext(Dispatchers.IO) {
                        runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
                    }
                    currentOnResult(text)
                }
            }
        }
    }
}
