package com.careful.hyperfvm.compose.platform

import androidx.compose.runtime.Composable

/**
 * 选择文本备份文件的入口：调用返回的函数拉起系统文件选择器，
 * 选中后按 UTF-8 读出全文交给 [onResult]。
 *
 * 取消选择不回调（用户没做决定，不该弹读取失败）；读取文件失败回调 null，
 * 由调用方提示「读取备份文件失败」。平台没有可用的文件选择器时由实现自己提示。
 */
@Composable
expect fun rememberTextFilePicker(onResult: (String?) -> Unit): () -> Unit
